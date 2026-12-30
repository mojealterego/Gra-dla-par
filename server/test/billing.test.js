// Punkt 96 — testy kontraktu weryfikacji zakupu (mock, bez sieci).
import { test } from "node:test";
import assert from "node:assert/strict";
import {
  createBillingService,
  mockVerifier,
  grantsPlan,
  GRACE_PERIOD_DAYS,
  handleBillingRequest,
} from "../src/billing.js";

const NOW = 1_700_000_000_000;
const service = (production = false) =>
  createBillingService({ verifier: mockVerifier(() => NOW), production, now: () => NOW });

test("aktywny zakup nadaje plan", async () => {
  const out = await service().verifyPurchase({
    productId: "plan.pro.monthly",
    purchaseToken: "MOCK-1-pro",
  });
  assert.equal(out.status, 200);
  assert.equal(out.body.plan, "PRO");
  assert.equal(out.body.state, "ACTIVE");
});

test("nieznany produkt i zły token odrzucane", async () => {
  assert.equal(
    (await service().verifyPurchase({ productId: "plan.free", purchaseToken: "MOCK-1" })).status,
    400
  );
  assert.equal(
    (await service().verifyPurchase({ productId: "plan.pro.monthly", purchaseToken: "x" })).status,
    400
  );
});

test("token MOCK odrzucany w produkcji", async () => {
  const out = await service(true).verifyPurchase({
    productId: "plan.max.yearly",
    purchaseToken: "MOCK-1-max",
  });
  assert.equal(out.status, 400);
  assert.equal(out.body.error, "mock_token_in_production");
});

test("grace period: plan działa jeszcze 7 dni po końcu okresu", async () => {
  const out = await service().verifyPurchase({
    productId: "plan.ultra.monthly",
    purchaseToken: "MOCK-grace-ultra",
  });
  assert.equal(out.status, 200);
  assert.equal(out.body.plan, "ULTRA");
  assert.equal(out.body.state, "GRACE_PERIOD");
  assert.ok(out.body.graceUntilMillis > NOW);
  const day = 24 * 60 * 60 * 1000;
  assert.equal(grantsPlan("GRACE_PERIOD", NOW - day, NOW + 5 * day), true);
  assert.equal(
    grantsPlan("GRACE_PERIOD", NOW - day, NOW + (GRACE_PERIOD_DAYS + 1) * day),
    false
  );
});

test("pending/expired/revoked nie nadają planu (402, plan FREE)", async () => {
  for (const kind of ["pending", "expired", "revoked"]) {
    const out = await service().verifyPurchase({
      productId: "plan.basic.monthly",
      purchaseToken: `MOCK-${kind}-basic`,
    });
    assert.equal(out.status, 402, kind);
    assert.equal(out.body.plan, "FREE");
  }
});

test("restore: najwyższy aktywny plan, wygasłe pomijane", async () => {
  const out = await service().restorePurchases([
    { productId: "plan.basic.monthly", purchaseToken: "MOCK-1-basic" },
    { productId: "plan.ultra.yearly", purchaseToken: "MOCK-2-ultra" },
    { productId: "plan.max.monthly", purchaseToken: "MOCK-expired-max" },
  ]);
  assert.equal(out.status, 200);
  assert.equal(out.body.plan, "ULTRA");
  assert.equal(out.body.purchases.length, 2);
});

test("restore bez zakupów = FREE", async () => {
  const out = await service().restorePurchases([]);
  assert.equal(out.body.plan, "FREE");
  assert.deepEqual(out.body.purchases, []);
});

test("punkt 97: handler HTTP /billing/verify i /billing/restore", async () => {
  const svc = service();
  const call = async (url, body) => {
    let status = 0; let text = "";
    const res = { writeHead: (s) => { status = s; }, end: (x) => { text = x; } };
    const handled = await handleBillingRequest(svc, { method: "POST", url }, res, async () => body);
    return { handled, status, json: JSON.parse(text || "{}") };
  };
  const verify = await call("/billing/verify",
    { productId: "plan.pro.monthly", purchaseToken: "MOCK-1-pro" });
  assert.equal(verify.handled, true);
  assert.equal(verify.status, 200);
  assert.equal(verify.json.plan, "PRO");
  const restore = await call("/billing/restore",
    { purchases: [{ productId: "plan.basic.monthly", purchaseToken: "MOCK-1-basic" }] });
  assert.equal(restore.json.plan, "BASIC");
  const other = await call("/llm", {});
  assert.equal(other.handled, false);
});
