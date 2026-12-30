// Punkt 150: audyt atrap/mocków — fail-closed w produkcji.
// Wygasły/bezterminowy plan płatny nie nadaje uprawnień, mock
// moderacji nie przepuszcza, mock 18+ i tokeny MOCK- zamknięte
// w produkcji (istniejące kontrakty przypięte w jednym miejscu).
import assert from "node:assert/strict";
import test from "node:test";
import { effectivePlan, publicAccount } from "../src/accounts.js";
import { createAgeAdapter } from "../src/ageVerification.js";
import { createBillingService, mockVerifier } from "../src/billing.js";
import { LlmRouter } from "../src/llmRouter.js";

const NOW = 1_800_000_000_000;

test("effectivePlan: płatny tylko z ważnym terminem", () => {
  assert.equal(effectivePlan({ plan: "pro", planExpiresAt: NOW + 1 }, NOW), "pro");
  assert.equal(effectivePlan({ plan: "pro", planExpiresAt: NOW - 1 }, NOW), "free");
  assert.equal(effectivePlan({ plan: "pro", planExpiresAt: null }, NOW), "free");
  assert.equal(effectivePlan({ plan: "free", planExpiresAt: null }, NOW), "free");
  assert.equal(effectivePlan(null, NOW), "free");
  const pub = publicAccount(
    { id: "a", email: "a@example.com", plan: "max", planExpiresAt: NOW - 1, status: "active" },
    NOW
  );
  assert.equal(pub.plan, "free");
});

test("mock moderacji LLM jest fail-closed (block, nie allow)", async () => {
  const r = new LlmRouter({ env: {}, fetchFn: async () => { throw new Error("nie wolno"); } });
  const mod = await r.complete({ task: "moderation", prompt: "x", accountId: "a" });
  assert.equal(mod.mock, true);
  assert.equal(JSON.parse(mod.text).action, "block");
  assert.equal(JSON.parse(mod.text).reason, "moderation_unavailable");
});

test("mock LLM bot_chat oznacza się jako mock (klient robi fallback)", async () => {
  const r = new LlmRouter({ env: {}, fetchFn: async () => { throw new Error("nie wolno"); } });
  const out = await r.complete({ task: "bot_chat", prompt: "cześć", accountId: "a" });
  assert.equal(out.mock, true);
  assert.equal(out.provider, "mock");
});

test("produkcja: token MOCK- i mock 18+ odrzucone", async () => {
  const billing = createBillingService({ verifier: mockVerifier(), production: true });
  const out = await billing.verifyPurchase({
    productId: "plan.pro.monthly",
    purchaseToken: "MOCK-1-pro",
  });
  assert.equal(out.status, 400);
  assert.equal(out.body.error, "mock_token_in_production");

  const age = createAgeAdapter({ AGE_PROVIDER: "mock", NODE_ENV: "production" });
  assert.equal(age.mode, "closed");
  assert.equal((await age.verify("acc-1", "mock-adult")).verified, false);
});
