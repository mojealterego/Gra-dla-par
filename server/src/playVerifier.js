// Punkt 142 — serwerowy weryfikator Google Play Developer API.
//
// Zastępuje wstrzykiwany mock w produkcji: weryfikacja subskrypcji
// przez purchases.subscriptionsv2.get
// (GET /androidpublisher/v3/applications/{package}/purchases/
//  subscriptionsv2/tokens/{purchaseToken}) z OAuth2 service account.
//
// Konfiguracja WYŁĄCZNIE z env backendu (nigdy w repo/logach):
//   PLAY_PACKAGE_NAME            np. pl.mojealterego.gradlapar
//   PLAY_SERVICE_ACCOUNT_JSON    treść klucza JSON service account
//   PLAY_SERVICE_ACCOUNT_FILE    albo ścieżka do pliku z kluczem
//                                (plik tylko przez env, poza repo)
// Brak/niekompletna konfiguracja = fail-closed
// ({ ok:false, reason:"billing_not_configured" }), błąd API/sieci =
// odmowa. Tokeny MOCK- odrzucane zawsze (w produkcji dodatkowo
// w billing.js). Token zakupu i klucze nigdy nie trafiają do logów.
//
// Mapowanie subscriptionState (Play) -> stany billingu (billing.js):
//   ACTIVE          -> ACTIVE (do expiryTime)
//   CANCELED        -> ACTIVE do expiryTime (anulowana, ale opłacona
//                      do końca okresu), potem EXPIRED
//   IN_GRACE_PERIOD -> GRACE_PERIOD (plan działa + GRACE_PERIOD_DAYS)
//   ON_HOLD/PAUSED  -> ON_HOLD/PAUSED (plan nie działa, 402)
//   EXPIRED         -> EXPIRED
//   inny/nieznany   -> odmowa (fail-closed)
import { createHash, createSign } from "node:crypto";
import { readFileSync } from "node:fs";
import { PRODUCT_PLANS } from "./billing.js";

export const PLAY_SCOPE = "https://www.googleapis.com/auth/androidpublisher";
const DEFAULT_TOKEN_URI = "https://oauth2.googleapis.com/token";
const API_BASE = "https://androidpublisher.googleapis.com/androidpublisher/v3";

const base64url = (input) =>
  Buffer.from(input).toString("base64url");

/** JWT service account (RS256) do wymiany na access token OAuth2. */
export function buildServiceAccountJwt({ clientEmail, privateKey, tokenUri }, nowMillis) {
  const iat = Math.floor(nowMillis / 1000);
  const header = base64url(JSON.stringify({ alg: "RS256", typ: "JWT" }));
  const claims = base64url(JSON.stringify({
    iss: clientEmail,
    scope: PLAY_SCOPE,
    aud: tokenUri,
    iat,
    exp: iat + 3600,
  }));
  const signer = createSign("RSA-SHA256");
  signer.update(`${header}.${claims}`);
  signer.end();
  const signature = signer.sign(privateKey).toString("base64url");
  return `${header}.${claims}.${signature}`;
}

/**
 * Konfiguracja z env. Zwraca null przy braku/niekompletności —
 * wołający działa fail-closed. Treść klucza nie jest logowana.
 */
export function playConfigFromEnv(env = process.env, readFile = readFileSync) {
  const packageName = String(env.PLAY_PACKAGE_NAME ?? "").trim();
  if (!packageName) return null;
  let raw = String(env.PLAY_SERVICE_ACCOUNT_JSON ?? "").trim();
  const file = String(env.PLAY_SERVICE_ACCOUNT_FILE ?? "").trim();
  if (!raw && file) {
    try {
      raw = readFile(file, "utf8");
    } catch {
      return null;
    }
  }
  if (!raw) return null;
  let parsed;
  try {
    parsed = JSON.parse(raw);
  } catch {
    return null;
  }
  const clientEmail = String(parsed.client_email ?? "").trim();
  const privateKey = String(parsed.private_key ?? "");
  if (!clientEmail || !privateKey.includes("PRIVATE KEY")) return null;
  return {
    packageName,
    clientEmail,
    privateKey,
    tokenUri: String(parsed.token_uri ?? "").trim() || DEFAULT_TOKEN_URI,
  };
}

/** Mapowanie odpowiedzi subscriptionsv2 na kontrakt billing.js. */
export function mapSubscriptionV2(body, { productId, nowMillis }) {
  const lineItems = Array.isArray(body?.lineItems) ? body.lineItems : [];
  const item = lineItems.find((entry) => entry?.productId === productId);
  if (!item) return { ok: false, reason: "product_mismatch" };
  const expiry = Date.parse(item.expiryTime ?? "");
  const expiresAtMillis = Number.isFinite(expiry) ? expiry : null;
  const acknowledged =
    body?.acknowledgementState === "ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED";
  // Klient ustawia obfuscatedAccountId = SHA-256(id konta); zwracamy
  // hash do porównania w warstwie kontowej (billing.js), bez surowych id.
  const accountIdHash =
    body?.externalAccountIdentifiers?.obfuscatedExternalAccountId ?? null;
  const base = { ok: true, expiresAtMillis, acknowledged, accountIdHash };
  switch (body?.subscriptionState) {
    case "SUBSCRIPTION_STATE_ACTIVE":
      if (expiresAtMillis === null) return { ok: false, reason: "play_api_error" };
      return { ...base, state: "ACTIVE" };
    case "SUBSCRIPTION_STATE_CANCELED":
      // Anulowana, ale opłacona do końca okresu: plan działa do expiry.
      if (expiresAtMillis === null) return { ok: false, reason: "play_api_error" };
      return { ...base, state: nowMillis < expiresAtMillis ? "ACTIVE" : "EXPIRED" };
    case "SUBSCRIPTION_STATE_IN_GRACE_PERIOD":
      if (expiresAtMillis === null) return { ok: false, reason: "play_api_error" };
      return { ...base, state: "GRACE_PERIOD" };
    case "SUBSCRIPTION_STATE_ON_HOLD":
      return { ...base, state: "ON_HOLD" };
    case "SUBSCRIPTION_STATE_PAUSED":
      return { ...base, state: "PAUSED" };
    case "SUBSCRIPTION_STATE_EXPIRED":
    case "SUBSCRIPTION_STATE_PENDING_PURCHASE_CANCELED":
      return { ...base, state: "EXPIRED" };
    default:
      return { ok: false, reason: "unknown_subscription_state" };
  }
}

/**
 * Tworzy weryfikator zgodny z kontraktem createBillingService.
 * fetchImpl wstrzykiwalny do testów (fałszywy transport HTTP, bez sieci
 * i bez prawdziwych sekretów). Zwraca { verifier, configured }.
 */
export function createPlayVerifier({
  env = process.env,
  config = undefined,
  fetchImpl = globalThis.fetch,
  now = () => Date.now(),
  logger = () => {},
  timeoutMs = 10_000,
} = {}) {
  const resolved = config === undefined ? playConfigFromEnv(env) : config;
  if (!resolved) {
    return {
      configured: false,
      verifier: async () => ({ ok: false, reason: "billing_not_configured" }),
    };
  }

  let cachedToken = null; // { value, expiresAtMillis }

  async function accessToken() {
    if (cachedToken && now() < cachedToken.expiresAtMillis - 60_000) {
      return cachedToken.value;
    }
    const assertion = buildServiceAccountJwt(resolved, now());
    const response = await fetchImpl(resolved.tokenUri, {
      method: "POST",
      headers: { "content-type": "application/x-www-form-urlencoded" },
      body: new URLSearchParams({
        grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
        assertion,
      }).toString(),
      signal: AbortSignal.timeout(timeoutMs),
    });
    if (!response?.ok) throw new Error("oauth_failed");
    const body = await response.json();
    if (!body?.access_token) throw new Error("oauth_failed");
    cachedToken = {
      value: body.access_token,
      expiresAtMillis: now() + (Number(body.expires_in) || 3600) * 1000,
    };
    return cachedToken.value;
  }

  async function verifier({ productId, purchaseToken }) {
    if (!Object.hasOwn(PRODUCT_PLANS, productId)) {
      return { ok: false, reason: "unknown_product" };
    }
    if (typeof purchaseToken !== "string" || purchaseToken.startsWith("MOCK-")) {
      return { ok: false, reason: "bad_token" };
    }
    let token;
    try {
      token = await accessToken();
    } catch {
      logger("play_oauth_failed", {});
      return { ok: false, reason: "play_api_error" };
    }
    const url =
      `${API_BASE}/applications/${encodeURIComponent(resolved.packageName)}` +
      `/purchases/subscriptionsv2/tokens/${encodeURIComponent(purchaseToken)}`;
    let response;
    try {
      response = await fetchImpl(url, {
        method: "GET",
        headers: { authorization: `Bearer ${token}` },
        signal: AbortSignal.timeout(timeoutMs),
      });
    } catch {
      logger("play_api_unreachable", {});
      return { ok: false, reason: "play_api_unreachable" };
    }
    if (!response?.ok) {
      // Bez treści odpowiedzi i bez tokenu w logu — tylko status.
      logger("play_api_error", { status: response?.status ?? null });
      return { ok: false, reason: "play_api_error" };
    }
    let body;
    try {
      body = await response.json();
    } catch {
      return { ok: false, reason: "play_api_error" };
    }
    return mapSubscriptionV2(body, { productId, nowMillis: now() });
  }

  return { configured: true, verifier };
}

/** SHA-256 id konta — ta sama wartość, którą klient daje jako obfuscatedAccountId. */
export const accountIdHash = (accountId) =>
  createHash("sha256").update(String(accountId)).digest("hex");
