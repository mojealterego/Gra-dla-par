// Punkt 96 — kontrakt weryfikacji zakupu i nadawania planu (backend).
//
// Zasada: plan nadaje TYLKO backend po weryfikacji tokenu zakupu
// w Google Play Developer API. Klient nigdy sam sobie nie nadaje planu.
// Teraz: weryfikator jest wstrzykiwany; w testach mock, docelowo
// wywołanie Play Developer API (wymaga konta Play Console + service
// account — checklista w docs/MONETIZATION.md). Zero prawdziwych
// transakcji, koszt 0 zł.
//
// Punkt 131: weryfikacja TYLKO dla zalogowanego konta (sesja z punktów
// 116-118, nagłówek Authorization: Bearer <token konta>). Plan jest
// przypisywany do konta w bazie (accounts.plan + plan_expires_at, zakupy
// w billing_purchases — db.js migracja 005), a ten sam token zakupu
// (trzymany tylko jako hash SHA-256) nie może nadać planu drugiemu kontu.
// Bez autoryzacji / token invite / cudze konto = odmowa, plan bez zmian.
//
// Endpoint (server/src/index.js):
//   POST /billing/verify   { productId, purchaseToken }  + Bearer konta
//     -> 200 { plan, state, expiresAtMillis, graceUntilMillis, account }
//     -> 401 { error: "UNAUTHENTICATED" }   brak/zła sesja konta
//     -> 403 { error: "ACCOUNT_MISMATCH" }  body wskazuje cudze konto
//     -> 409 { error: "purchase_owned_by_other_account" }
//     -> 400 { error }  zły produkt/token
//     -> 402 { error }  zakup nieaktywny/zwrócony (plan przeliczony)
//   POST /billing/restore  { purchases: [...] }          + Bearer konta
//     -> 200 { plan, purchases: [...], account }  najwyższy aktywny plan
import { createHash } from "node:crypto";
import { bearerToken, effectivePlan, publicAccount } from "./accounts.js";

export const purchaseTokenHash = (purchaseToken) =>
  createHash("sha256").update(String(purchaseToken)).digest("hex");

export const PRODUCT_PLANS = {
  "plan.basic.monthly": "BASIC",
  "plan.basic.yearly": "BASIC",
  "plan.pro.monthly": "PRO",
  "plan.pro.yearly": "PRO",
  "plan.ultra.monthly": "ULTRA",
  "plan.ultra.yearly": "ULTRA",
  "plan.max.monthly": "MAX",
  "plan.max.yearly": "MAX",
};

export const PLAN_RANK = { FREE: 0, BASIC: 1, PRO: 2, ULTRA: 3, MAX: 4 };
export const GRACE_PERIOD_DAYS = 7;
const DAY_MS = 24 * 60 * 60 * 1000;

/**
 * Weryfikator mock do testów/dev. Tokeny MOCK-<plan> udają aktywny zakup.
 * W produkcji NIGDY nie używać — patrz createBillingService({production}).
 */
export function mockVerifier(now = () => Date.now()) {
  return async ({ productId, purchaseToken }) => {
    const plan = Object.hasOwn(PRODUCT_PLANS, productId) ? PRODUCT_PLANS[productId] : null;
    if (!plan) return { ok: false, reason: "unknown_product" };
    if (typeof purchaseToken !== "string" || !purchaseToken.startsWith("MOCK-")) {
      return { ok: false, reason: "bad_token" };
    }
    if (purchaseToken.includes("revoked")) {
      return { ok: true, state: "REVOKED", expiresAtMillis: now() - DAY_MS };
    }
    if (purchaseToken.includes("grace")) {
      // Okres skończył się wczoraj, płatność nie przeszła -> grace period.
      return { ok: true, state: "GRACE_PERIOD", expiresAtMillis: now() - DAY_MS };
    }
    if (purchaseToken.includes("expired")) {
      return { ok: true, state: "EXPIRED", expiresAtMillis: now() - 30 * DAY_MS };
    }
    if (purchaseToken.includes("pending")) {
      return { ok: true, state: "PENDING", expiresAtMillis: now() + 30 * DAY_MS };
    }
    return { ok: true, state: "ACTIVE", expiresAtMillis: now() + 30 * DAY_MS };
  };
}

/** Czy stan zakupu nadaje plan w danym momencie (grace wliczony). */
export function grantsPlan(state, expiresAtMillis, nowMillis) {
  if (state === "ACTIVE") return nowMillis < expiresAtMillis;
  if (state === "GRACE_PERIOD") {
    return nowMillis < expiresAtMillis + GRACE_PERIOD_DAYS * DAY_MS;
  }
  return false; // PENDING / EXPIRED / REVOKED nie nadają planu
}

/**
 * Serwis billingowy. verifier: async ({productId, purchaseToken}) ->
 *   { ok, state, expiresAtMillis } | { ok:false, reason }
 * Docelowy verifier woła Play Developer API
 * (purchases.subscriptionsv2.get) i mapuje stany Play na nasze.
 */
export function createBillingService({
  verifier,
  production = false,
  now = () => Date.now(),
  // Punkt 131: accounts (authenticate) + db (claimPurchase/updateAccount).
  // Oba ustawione = tryb kontowy: handler HTTP wymaga sesji konta.
  // Bez nich serwis działa jak w punkcie 96 (tylko testy jednostkowe
  // kontraktu) — index.js zawsze wstrzykuje oba (fail-closed w produkcji).
  accounts = null,
  db = null,
  logger = () => {},
}) {
  if (typeof verifier !== "function") throw new Error("verifier required");
  const accountMode = Boolean(accounts?.authenticate && db?.claimPurchase);

  async function verifyPurchase({ productId, purchaseToken } = {}, detail = null) {
    // Punkt 128: hasOwn (productId="constructor" dawał plan=funkcja)
    // i limit długości tokenu zakupu.
    const plan = Object.hasOwn(PRODUCT_PLANS, productId) ? PRODUCT_PLANS[productId] : null;
    if (!plan) return { status: 400, body: { error: "unknown_product" } };
    if (typeof purchaseToken !== "string" || purchaseToken.length < 8 ||
        purchaseToken.length > 4096) {
      return { status: 400, body: { error: "bad_token" } };
    }
    // Tokeny mocka nigdy nie przechodzą w produkcji.
    if (production && purchaseToken.startsWith("MOCK-")) {
      return { status: 400, body: { error: "mock_token_in_production" } };
    }
    const result = await verifier({ productId, purchaseToken });
    if (detail) {
      detail.state = result.state ?? null;
      detail.expiresAtMillis = result.expiresAtMillis ?? null;
      // Play Developer API może zwrócić obfuscatedAccountId zakupu;
      // warstwa kontowa odrzuca zakup przypisany do innego konta.
      detail.accountId = result.accountId ?? null;
      // Punkt 142: klient Play ustawia obfuscatedAccountId = SHA-256(id
      // konta); weryfikator Play zwraca ten hash do porównania poniżej.
      detail.accountIdHash = result.accountIdHash ?? null;
    }
    if (!result.ok) return { status: 400, body: { error: result.reason ?? "verify_failed" } };
    const nowMillis = now();
    const granted = grantsPlan(result.state, result.expiresAtMillis, nowMillis);
    if (!granted) {
      return {
        status: 402,
        body: { error: "purchase_not_active", state: result.state, plan: "FREE" },
      };
    }
    return {
      status: 200,
      body: {
        plan,
        state: result.state,
        expiresAtMillis: result.expiresAtMillis,
        graceUntilMillis:
          result.state === "GRACE_PERIOD"
            ? result.expiresAtMillis + GRACE_PERIOD_DAYS * DAY_MS
            : null,
        // Klient ma potwierdzić zakup (acknowledge) do 3 dni — Play.
        acknowledgeRequired: result.acknowledged === false,
      },
    };
  }

  /** Przywracanie zakupów: najwyższy aktywny plan z listy tokenów. */
  async function restorePurchases(items) {
    if (!Array.isArray(items)) return { status: 400, body: { error: "bad_request" } };
    // Punkt 128: limit listy — każde restore to wywołania Play API.
    if (items.length > 20) return { status: 400, body: { error: "too_many_purchases" } };
    const purchases = [];
    let best = "FREE";
    for (const item of items) {
      const res = await verifyPurchase(item ?? {});
      if (res.status === 200) {
        purchases.push({ productId: item.productId, ...res.body });
        if (PLAN_RANK[res.body.plan] > PLAN_RANK[best]) best = res.body.plan;
      }
    }
    return { status: 200, body: { plan: best, purchases } };
  }

  /**
   * Przelicza plan konta z zapisanych zakupów: najwyższy plan, który
   * faktycznie nadaje uprawnienia teraz (grace wliczony). Brak aktywnych
   * zakupów = free. Zwraca zaktualizowane konto.
   */
  async function recomputeAccountPlan(accountId) {
    const purchases = await db.listPurchasesForAccount(accountId);
    const nowMillis = now();
    let best = "FREE";
    let bestExpiresAt = null;
    for (const purchase of purchases) {
      const plan = String(purchase.plan ?? "free").toUpperCase();
      if (!Object.hasOwn(PLAN_RANK, plan)) continue;
      if (!grantsPlan(purchase.state, purchase.expiresAt, nowMillis)) continue;
      const until =
        purchase.state === "GRACE_PERIOD"
          ? purchase.expiresAt + GRACE_PERIOD_DAYS * DAY_MS
          : purchase.expiresAt;
      if (PLAN_RANK[plan] > PLAN_RANK[best]) {
        best = plan;
        bestExpiresAt = until;
      } else if (plan === best && until > (bestExpiresAt ?? 0)) {
        bestExpiresAt = until;
      }
    }
    return db.updateAccount(accountId, {
      plan: best.toLowerCase(),
      planExpiresAt: best === "FREE" ? null : bestExpiresAt,
    });
  }

  /**
   * Punkt 131: weryfikacja zakupu dla zalogowanego konta.
   * token = token sesji konta (Bearer); body.accountId, jeśli podane,
   * musi być kontem z sesji — cudze konto to 403 bez weryfikacji zakupu.
   */
  async function verifyPurchaseForAccount(token, body = {}) {
    if (!accountMode) {
      return { status: 503, body: { error: "billing_accounts_not_configured" } };
    }
    const auth = await accounts.authenticate(token ?? "");
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    const account = auth.account;
    if (body?.accountId !== undefined && body.accountId !== account.id) {
      logger("billing_account_mismatch", { accountId: account.id });
      return { status: 403, body: { error: "ACCOUNT_MISMATCH" } };
    }
    const detail = {};
    const out = await verifyPurchase(body ?? {}, detail);
    // Błąd walidacji/weryfikatora: nic nie zapisujemy, plan bez zmian.
    if (out.status === 400) return out;
    if (detail.accountIdHash &&
        detail.accountIdHash !== purchaseTokenHash(account.id)) {
      logger("billing_purchase_other_account", { accountId: account.id });
      return { status: 403, body: { error: "ACCOUNT_MISMATCH" } };
    }
    if (detail.accountId && detail.accountId !== account.id) {
      logger("billing_purchase_other_account", { accountId: account.id });
      return { status: 403, body: { error: "ACCOUNT_MISMATCH" } };
    }
    const plan = PRODUCT_PLANS[body.productId];
    const claim = await db.claimPurchase({
      purchaseTokenHash: purchaseTokenHash(body.purchaseToken),
      accountId: account.id,
      productId: body.productId,
      plan: plan.toLowerCase(),
      state: detail.state,
      expiresAt: detail.expiresAtMillis,
    });
    if (!claim.ok) {
      // Ten sam zakup już należy do innego konta: planu nie nadajemy
      // i nie ujawniamy, do kogo należy.
      logger("billing_purchase_conflict", { accountId: account.id });
      return {
        status: 409,
        body: { error: "purchase_owned_by_other_account", plan: "FREE" },
      };
    }
    const updated = await recomputeAccountPlan(account.id);
    logger("billing_verified", {
      accountId: account.id,
      plan: updated.plan,
      state: detail.state,
    });
    return {
      status: out.status,
      body: {
        ...out.body,
        accountId: account.id,
        account: publicAccount(updated, now()),
        planExpiresAtMillis: updated.planExpiresAt ?? null,
      },
    };
  }

  /**
   * Punkt 131: restore tylko dla zalogowanego konta. Każdy zakup jest
   * przypisywany do konta jak w verify; zakupy cudzych kont są pomijane
   * (liczone w skipped), plan konta przeliczany z zapisanych zakupów.
   * Pusta lista nie kasuje planu (brak tokenów != brak subskrypcji).
   */
  async function restorePurchasesForAccount(token, body = {}) {
    if (!accountMode) {
      return { status: 503, body: { error: "billing_accounts_not_configured" } };
    }
    const auth = await accounts.authenticate(token ?? "");
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    const account = auth.account;
    if (body?.accountId !== undefined && body.accountId !== account.id) {
      return { status: 403, body: { error: "ACCOUNT_MISMATCH" } };
    }
    const items = body?.purchases;
    if (!Array.isArray(items)) return { status: 400, body: { error: "bad_request" } };
    if (items.length > 20) return { status: 400, body: { error: "too_many_purchases" } };
    const purchases = [];
    let skipped = 0;
    for (const item of items) {
      const out = await verifyPurchaseForAccount(token, item ?? {});
      if (out.status === 200) {
        purchases.push({ productId: item.productId, ...out.body });
      } else if (out.status === 409 || out.status === 403) {
        skipped++;
      }
    }
    const updated =
      items.length > 0
        ? await db.getAccountById(account.id)
        : account;
    return {
      status: 200,
      body: {
        // Punkt 150: pusta lista restore nie ożywia wygasłego planu.
        plan: effectivePlan(updated, now()).toUpperCase(),
        purchases,
        skipped,
        accountId: account.id,
        account: publicAccount(updated, now()),
        planExpiresAtMillis: updated.planExpiresAt ?? null,
      },
    };
  }

  return {
    verifyPurchase,
    restorePurchases,
    verifyPurchaseForAccount,
    restorePurchasesForAccount,
    recomputeAccountPlan: accountMode ? recomputeAccountPlan : null,
    accountMode,
  };
}

/**
 * Handler HTTP do podpięcia w index.js (bez zależności; body JSON
 * parsuje wołający albo ten helper). Zwraca true, gdy obsłużył ścieżkę.
 */
export async function handleBillingRequest(service, req, res, readJsonBody) {
  if (req.method !== "POST") return false;
  const send = (out) => {
    res.writeHead(out.status, { "content-type": "application/json" });
    res.end(JSON.stringify(out.body));
    return true;
  };
  if (req.url === "/billing/verify") {
    const body = (await readJsonBody(req)) ?? {};
    // Punkt 131: w trybie kontowym (index.js) bez sesji konta = 401.
    return send(
      service.accountMode
        ? await service.verifyPurchaseForAccount(bearerToken(req), body)
        : await service.verifyPurchase(body)
    );
  }
  if (req.url === "/billing/restore") {
    const body = (await readJsonBody(req)) ?? {};
    return send(
      service.accountMode
        ? await service.restorePurchasesForAccount(bearerToken(req), body)
        : await service.restorePurchases(body?.purchases)
    );
  }
  return false;
}
