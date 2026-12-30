// Punkt 142 — weryfikator Play Developer API z fałszywym transportem
// HTTP: bez sieci i bez prawdziwych sekretów (klucz RSA generowany
// w teście). Aktywna / wygasła / anulowana-ale-aktywna / grace /
// on hold / zły produkt / błąd API / brak konfiguracji / MOCK-.
import assert from "node:assert/strict";
import { generateKeyPairSync, createVerify } from "node:crypto";
import test from "node:test";
import {
  accountIdHash,
  createPlayVerifier,
  mapSubscriptionV2,
  playConfigFromEnv,
} from "../src/playVerifier.js";
import { createBillingService } from "../src/billing.js";

const NOW = Date.parse("2026-12-28T12:00:00Z");
const DAY = 24 * 60 * 60 * 1000;
const { privateKey, publicKey } = generateKeyPairSync("rsa", {
  modulusLength: 2048,
});
const privatePem = privateKey.export({ type: "pkcs8", format: "pem" });

const CONFIG = {
  packageName: "pl.mojealterego.gradlapar",
  clientEmail: "play-verifier@test.invalid",
  privateKey: privatePem,
  tokenUri: "https://oauth2.googleapis.com/token",
};

function subscriptionBody(state, expiryMillis, extra = {}) {
  return {
    kind: "androidpublisher#subscriptionPurchaseV2",
    subscriptionState: state,
    acknowledgementState: "ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED",
    lineItems: [
      {
        productId: "plan.pro.monthly",
        expiryTime: new Date(expiryMillis).toISOString(),
      },
    ],
    ...extra,
  };
}

/** Fałszywy transport: OAuth + subscriptionsv2, zapisuje wywołania. */
function fakeTransport(apiBody, { apiStatus = 200, oauthStatus = 200 } = {}) {
  const calls = [];
  const fetchImpl = async (url, options = {}) => {
    calls.push({ url: String(url), options });
    if (String(url).includes("oauth2.googleapis.com")) {
      return {
        ok: oauthStatus === 200,
        status: oauthStatus,
        json: async () => ({ access_token: "test-access-token", expires_in: 3600 }),
      };
    }
    return {
      ok: apiStatus === 200,
      status: apiStatus,
      json: async () => apiBody,
    };
  };
  return { calls, fetchImpl };
}

const makeVerifier = (fetchImpl) =>
  createPlayVerifier({ config: CONFIG, fetchImpl, now: () => NOW });

test("142 aktywna subskrypcja: ACTIVE, expiry, acknowledge, OAuth JWT RS256", async () => {
  const { calls, fetchImpl } = fakeTransport(
    subscriptionBody("SUBSCRIPTION_STATE_ACTIVE", NOW + 30 * DAY)
  );
  const { configured, verifier } = makeVerifier(fetchImpl);
  assert.equal(configured, true);
  const result = await verifier({
    productId: "plan.pro.monthly",
    purchaseToken: "real-play-token-123",
  });
  assert.equal(result.ok, true);
  assert.equal(result.state, "ACTIVE");
  assert.equal(result.expiresAtMillis, NOW + 30 * DAY);
  assert.equal(result.acknowledged, true);
  // Wywołanie API: właściwy package/token, Bearer z OAuth.
  const apiCall = calls.find((c) => c.url.includes("subscriptionsv2"));
  assert.ok(apiCall.url.includes("/applications/pl.mojealterego.gradlapar/"));
  assert.ok(apiCall.url.includes("/tokens/real-play-token-123"));
  assert.equal(apiCall.options.headers.authorization, "Bearer test-access-token");
  // JWT service account: podpis RS256 weryfikowalny kluczem publicznym.
  const oauthCall = calls.find((c) => c.url.includes("oauth2"));
  const assertion = new URLSearchParams(oauthCall.options.body).get("assertion");
  const [header, claims, signature] = assertion.split(".");
  const verify = createVerify("RSA-SHA256");
  verify.update(`${header}.${claims}`);
  assert.equal(verify.verify(publicKey, Buffer.from(signature, "base64url")), true);
  const parsedClaims = JSON.parse(Buffer.from(claims, "base64url").toString());
  assert.equal(parsedClaims.iss, CONFIG.clientEmail);
  assert.match(parsedClaims.scope, /androidpublisher/);
});

test("142 anulowana, ale opłacona do końca okresu: ACTIVE do expiry", async () => {
  const { fetchImpl } = fakeTransport(
    subscriptionBody("SUBSCRIPTION_STATE_CANCELED", NOW + 10 * DAY)
  );
  const result = await makeVerifier(fetchImpl).verifier({
    productId: "plan.pro.monthly",
    purchaseToken: "real-play-token-123",
  });
  assert.equal(result.state, "ACTIVE");
  assert.equal(result.expiresAtMillis, NOW + 10 * DAY);
});

test("142 wygasła i anulowana po okresie: EXPIRED, plan FREE (402)", async () => {
  for (const state of ["SUBSCRIPTION_STATE_EXPIRED", "SUBSCRIPTION_STATE_CANCELED"]) {
    const { fetchImpl } = fakeTransport(subscriptionBody(state, NOW - DAY));
    const { verifier } = makeVerifier(fetchImpl);
    const result = await verifier({
      productId: "plan.pro.monthly",
      purchaseToken: "real-play-token-123",
    });
    assert.equal(result.state, "EXPIRED", state);
    const service = createBillingService({ verifier, production: true, now: () => NOW });
    const out = await service.verifyPurchase({
      productId: "plan.pro.monthly",
      purchaseToken: "real-play-token-123",
    });
    assert.equal(out.status, 402, state);
    assert.equal(out.body.plan, "FREE", state);
  }
});

test("142 grace period i on hold mapowane na stany billingu", async () => {
  const grace = fakeTransport(
    subscriptionBody("SUBSCRIPTION_STATE_IN_GRACE_PERIOD", NOW - DAY)
  );
  const graceResult = await makeVerifier(grace.fetchImpl).verifier({
    productId: "plan.pro.monthly",
    purchaseToken: "real-play-token-123",
  });
  assert.equal(graceResult.state, "GRACE_PERIOD");

  const hold = fakeTransport(
    subscriptionBody("SUBSCRIPTION_STATE_ON_HOLD", NOW - DAY)
  );
  const holdResult = await makeVerifier(hold.fetchImpl).verifier({
    productId: "plan.pro.monthly",
    purchaseToken: "real-play-token-123",
  });
  assert.equal(holdResult.state, "ON_HOLD");
  const service = createBillingService({
    verifier: makeVerifier(hold.fetchImpl).verifier,
    production: true,
    now: () => NOW,
  });
  const out = await service.verifyPurchase({
    productId: "plan.pro.monthly",
    purchaseToken: "real-play-token-123",
  });
  assert.equal(out.status, 402);
});

test("142 zły produkt w odpowiedzi Play: odmowa product_mismatch", async () => {
  const { fetchImpl } = fakeTransport(
    subscriptionBody("SUBSCRIPTION_STATE_ACTIVE", NOW + 30 * DAY)
  );
  const result = await makeVerifier(fetchImpl).verifier({
    productId: "plan.max.monthly", // token jest na plan.pro.monthly
    purchaseToken: "real-play-token-123",
  });
  assert.deepEqual(result, { ok: false, reason: "product_mismatch" });
});

test("142 błąd API i błąd OAuth: odmowa fail-closed, bez planu", async () => {
  const apiError = fakeTransport({}, { apiStatus: 404 });
  assert.deepEqual(
    await makeVerifier(apiError.fetchImpl).verifier({
      productId: "plan.pro.monthly",
      purchaseToken: "real-play-token-123",
    }),
    { ok: false, reason: "play_api_error" }
  );
  const oauthError = fakeTransport(
    subscriptionBody("SUBSCRIPTION_STATE_ACTIVE", NOW + 30 * DAY),
    { oauthStatus: 401 }
  );
  assert.deepEqual(
    await makeVerifier(oauthError.fetchImpl).verifier({
      productId: "plan.pro.monthly",
      purchaseToken: "real-play-token-123",
    }),
    { ok: false, reason: "play_api_error" }
  );
  const networkDown = createPlayVerifier({
    config: CONFIG,
    now: () => NOW,
    fetchImpl: async (url) => {
      if (String(url).includes("oauth2")) {
        return { ok: true, status: 200, json: async () => ({ access_token: "t", expires_in: 3600 }) };
      }
      throw new Error("network down");
    },
  });
  assert.deepEqual(
    await networkDown.verifier({
      productId: "plan.pro.monthly",
      purchaseToken: "real-play-token-123",
    }),
    { ok: false, reason: "play_api_unreachable" }
  );
});

test("142 brak konfiguracji: fail-closed billing_not_configured", async () => {
  const { configured, verifier } = createPlayVerifier({ env: {}, now: () => NOW });
  assert.equal(configured, false);
  assert.deepEqual(
    await verifier({ productId: "plan.pro.monthly", purchaseToken: "real-play-token-123" }),
    { ok: false, reason: "billing_not_configured" }
  );
  // Niekompletna/zła konfiguracja też fail-closed.
  assert.equal(playConfigFromEnv({ PLAY_PACKAGE_NAME: "pl.x" }), null);
  assert.equal(
    playConfigFromEnv({
      PLAY_PACKAGE_NAME: "pl.x",
      PLAY_SERVICE_ACCOUNT_JSON: "nie-json",
    }),
    null
  );
  assert.equal(
    playConfigFromEnv({
      PLAY_PACKAGE_NAME: "pl.x",
      PLAY_SERVICE_ACCOUNT_JSON: JSON.stringify({ client_email: "a@b" }),
    }),
    null
  );
  const fromEnv = playConfigFromEnv({
    PLAY_PACKAGE_NAME: "pl.mojealterego.gradlapar",
    PLAY_SERVICE_ACCOUNT_JSON: JSON.stringify({
      client_email: CONFIG.clientEmail,
      private_key: privatePem,
    }),
  });
  assert.equal(fromEnv.packageName, "pl.mojealterego.gradlapar");
  assert.equal(fromEnv.tokenUri, "https://oauth2.googleapis.com/token");
});

test("142 token MOCK- odrzucany przez weryfikator i produkcyjny billing", async () => {
  const { calls, fetchImpl } = fakeTransport(
    subscriptionBody("SUBSCRIPTION_STATE_ACTIVE", NOW + 30 * DAY)
  );
  const { verifier } = makeVerifier(fetchImpl);
  assert.deepEqual(
    await verifier({ productId: "plan.pro.monthly", purchaseToken: "MOCK-1-pro" }),
    { ok: false, reason: "bad_token" }
  );
  assert.equal(calls.length, 0); // mock nie dociera nawet do API
  const service = createBillingService({ verifier, production: true, now: () => NOW });
  const out = await service.verifyPurchase({
    productId: "plan.pro.monthly",
    purchaseToken: "MOCK-1-pro",
  });
  assert.equal(out.status, 400);
  assert.equal(out.body.error, "mock_token_in_production");
});

test("142 acknowledgement pending i hash konta z obfuscatedAccountId", async () => {
  const body = subscriptionBody("SUBSCRIPTION_STATE_ACTIVE", NOW + 30 * DAY, {
    acknowledgementState: "ACKNOWLEDGEMENT_STATE_PENDING",
    externalAccountIdentifiers: {
      obfuscatedExternalAccountId: accountIdHash("konto-1"),
    },
  });
  const mapped = mapSubscriptionV2(body, {
    productId: "plan.pro.monthly",
    nowMillis: NOW,
  });
  assert.equal(mapped.acknowledged, false);
  assert.equal(mapped.accountIdHash, accountIdHash("konto-1"));
  assert.notEqual(mapped.accountIdHash, accountIdHash("konto-2"));
  // Nieznany stan = odmowa (fail-closed).
  assert.deepEqual(
    mapSubscriptionV2(subscriptionBody("SUBSCRIPTION_STATE_FUTURE", NOW + DAY), {
      productId: "plan.pro.monthly",
      nowMillis: NOW,
    }),
    { ok: false, reason: "unknown_subscription_state" }
  );
});
