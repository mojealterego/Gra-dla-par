// Punkt 131: billing tylko dla zalogowanego konta — plan przypisany do
// konta w bazie, odrzucenie bez autoryzacji i dla cudzego konta,
// ten sam zakup nie nadaje planu drugiemu kontu.
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import test from "node:test";
import { createAccountsService } from "../src/accounts.js";
import { MockAgeAdapter } from "../src/ageVerification.js";
import { signSession } from "../src/auth.js";
import {
  createBillingService,
  handleBillingRequest,
  mockVerifier,
  purchaseTokenHash,
} from "../src/billing.js";
import { MIGRATIONS, MemoryDb, PostgresDb } from "../src/db.js";

const SECRET = "billing-auth-test-secret-at-least-32!!";
const NOW = 1_700_000_000_000;

async function makeWorld() {
  const db = new MemoryDb(() => NOW);
  const accounts = createAccountsService({
    db,
    secret: SECRET,
    ageAdapter: new MockAgeAdapter(() => NOW),
    now: () => NOW,
  });
  const billing = createBillingService({
    verifier: mockVerifier(() => NOW),
    now: () => NOW,
    accounts,
    db,
  });
  const anna = (await accounts.register({
    email: "anna@example.com",
    password: "dlugie-haslo-anny-1",
  })).body;
  const bartek = (await accounts.register({
    email: "bartek@example.com",
    password: "dlugie-haslo-bartka-1",
  })).body;
  return { db, accounts, billing, anna, bartek };
}

test("bez autoryzacji / zły token / token invite = 401, plan bez zmian", async () => {
  const { db, billing, anna } = await makeWorld();
  const body = { productId: "plan.pro.monthly", purchaseToken: "MOCK-1-pro" };
  assert.equal((await billing.verifyPurchaseForAccount("", body)).status, 401);
  assert.equal((await billing.verifyPurchaseForAccount("nie-token", body)).status, 401);
  // Token invite etap 1 (bez sid) nie jest sesją konta.
  const invite = signSession(anna.account.id, SECRET, 3600, NOW, {
    ageVerified: true,
    authMethod: "invite",
  });
  const out = await billing.verifyPurchaseForAccount(invite, body);
  assert.equal(out.status, 401);
  assert.equal(out.body.error, "UNAUTHENTICATED");
  assert.equal((await db.getAccountById(anna.account.id)).plan, "free");
  assert.equal((await db.listPurchasesForAccount(anna.account.id)).length, 0);
});

test("zalogowane konto: plan zapisany na koncie, zakup tylko jako hash", async () => {
  const { db, accounts, billing, anna } = await makeWorld();
  const out = await billing.verifyPurchaseForAccount(anna.token, {
    productId: "plan.pro.monthly",
    purchaseToken: "MOCK-1-pro",
  });
  assert.equal(out.status, 200);
  assert.equal(out.body.plan, "PRO");
  assert.equal(out.body.account.plan, "pro");
  assert.ok(out.body.planExpiresAtMillis > NOW);
  const stored = await db.getAccountById(anna.account.id);
  assert.equal(stored.plan, "pro");
  assert.equal(stored.planExpiresAt, out.body.planExpiresAtMillis);
  // /auth/me widzi plan z bazy, nie ze starego claimu tokenu.
  assert.equal((await accounts.me(anna.token)).body.account.plan, "pro");
  const purchases = await db.listPurchasesForAccount(anna.account.id);
  assert.equal(purchases.length, 1);
  assert.equal(purchases[0].purchaseTokenHash, purchaseTokenHash("MOCK-1-pro"));
  assert.ok(!JSON.stringify(purchases).includes("MOCK-1-pro"));
  // Ponowna weryfikacja tego samego zakupu przez właściciela: idempotentna.
  assert.equal((await billing.verifyPurchaseForAccount(anna.token, {
    productId: "plan.pro.monthly",
    purchaseToken: "MOCK-1-pro",
  })).status, 200);
  assert.equal((await db.listPurchasesForAccount(anna.account.id)).length, 1);
});

test("cudze konto: body.accountId innego konta = 403, zakup innego konta = 409", async () => {
  const { db, billing, anna, bartek } = await makeWorld();
  const mismatch = await billing.verifyPurchaseForAccount(anna.token, {
    productId: "plan.max.monthly",
    purchaseToken: "MOCK-9-max",
    accountId: bartek.account.id,
  });
  assert.equal(mismatch.status, 403);
  assert.equal(mismatch.body.error, "ACCOUNT_MISMATCH");
  assert.equal((await db.getAccountById(bartek.account.id)).plan, "free");

  await billing.verifyPurchaseForAccount(anna.token, {
    productId: "plan.pro.monthly",
    purchaseToken: "MOCK-wspolny-pro",
  });
  const conflict = await billing.verifyPurchaseForAccount(bartek.token, {
    productId: "plan.pro.monthly",
    purchaseToken: "MOCK-wspolny-pro",
  });
  assert.equal(conflict.status, 409);
  assert.equal(conflict.body.error, "purchase_owned_by_other_account");
  assert.equal((await db.getAccountById(bartek.account.id)).plan, "free");
  assert.equal((await db.getAccountById(anna.account.id)).plan, "pro");
});

test("restore: najwyższy plan na koncie, cudze zakupy pomijane, pusta lista nie kasuje", async () => {
  const { db, billing, anna, bartek } = await makeWorld();
  await billing.verifyPurchaseForAccount(bartek.token, {
    productId: "plan.max.monthly",
    purchaseToken: "MOCK-bartka-max",
  });
  const out = await billing.restorePurchasesForAccount(anna.token, {
    purchases: [
      { productId: "plan.basic.monthly", purchaseToken: "MOCK-anny-basic" },
      { productId: "plan.ultra.yearly", purchaseToken: "MOCK-anny-ultra" },
      { productId: "plan.max.monthly", purchaseToken: "MOCK-bartka-max" },
    ],
  });
  assert.equal(out.status, 200);
  assert.equal(out.body.plan, "ULTRA");
  assert.equal(out.body.skipped, 1);
  assert.equal((await db.getAccountById(anna.account.id)).plan, "ultra");
  const empty = await billing.restorePurchasesForAccount(anna.token, { purchases: [] });
  assert.equal(empty.body.plan, "ULTRA");
  assert.equal((await billing.restorePurchasesForAccount("", { purchases: [] })).status, 401);
});

test("zakup wygasły/zwrócony obniża plan konta do free", async () => {
  const { db, anna } = await makeWorld();
  // Ten sam token najpierw aktywny, potem verifier raportuje revoked:
  // mock rozpoznaje "revoked" w tokenie, więc używamy osobnego serwisu
  // z verifierem zmieniającym stan jak Play po zwrocie.
  let state = "ACTIVE";
  const accounts = createAccountsService({
    db, secret: SECRET, ageAdapter: new MockAgeAdapter(() => NOW), now: () => NOW,
  });
  const svc = createBillingService({
    verifier: async () => ({
      ok: true,
      state,
      expiresAtMillis: NOW + 30 * 24 * 3600_000,
    }),
    now: () => NOW,
    accounts,
    db,
  });
  const body = { productId: "plan.pro.monthly", purchaseToken: "token-zakupu-123" };
  assert.equal((await svc.verifyPurchaseForAccount(anna.token, body)).status, 200);
  assert.equal((await db.getAccountById(anna.account.id)).plan, "pro");
  state = "REVOKED";
  const out = await svc.verifyPurchaseForAccount(anna.token, body);
  assert.equal(out.status, 402);
  assert.equal((await db.getAccountById(anna.account.id)).plan, "free");
  assert.equal((await db.getAccountById(anna.account.id)).planExpiresAt, null);
});

test("wylogowanie unieważnia billing; eksport RODO zawiera zakupy bez hasha", async () => {
  const { accounts, billing, anna } = await makeWorld();
  await billing.verifyPurchaseForAccount(anna.token, {
    productId: "plan.basic.monthly",
    purchaseToken: "MOCK-eksport-basic",
  });
  const exported = await accounts.exportAccount(anna.token);
  assert.equal(exported.body.purchases.length, 1);
  assert.equal(exported.body.purchases[0].productId, "plan.basic.monthly");
  assert.ok(!JSON.stringify(exported.body).includes(purchaseTokenHash("MOCK-eksport-basic")));
  await accounts.logout(anna.token);
  assert.equal((await billing.verifyPurchaseForAccount(anna.token, {
    productId: "plan.pro.monthly",
    purchaseToken: "MOCK-po-wylogowaniu",
  })).status, 401);
});

test("handler HTTP: tryb kontowy wymaga Bearer, migracja 005 istnieje", async () => {
  const { billing, anna } = await makeWorld();
  const call = async (headers, body) => {
    let status = 0; let text = "";
    const res = { writeHead: (s) => { status = s; }, end: (x) => { text = x; } };
    await handleBillingRequest(
      billing,
      { method: "POST", url: "/billing/verify", headers },
      res,
      async () => body
    );
    return { status, json: JSON.parse(text || "{}") };
  };
  const body = { productId: "plan.pro.monthly", purchaseToken: "MOCK-http-pro" };
  assert.equal((await call({}, body)).status, 401);
  const ok = await call({ authorization: `Bearer ${anna.token}` }, body);
  assert.equal(ok.status, 200);
  assert.equal(ok.json.account.plan, "pro");
  const sql = MIGRATIONS.map((m) => m.sql).join("\n");
  assert.match(sql, /CREATE TABLE IF NOT EXISTS billing_purchases/);
  assert.match(sql, /purchase_token_hash TEXT PRIMARY KEY/);
  assert.match(sql, /plan_expires_at/);
});

test("PostgresDb.claimPurchase: konflikt właściciela bez ujawniania", async () => {
  const purchase = {
    purchaseTokenHash: "hash-1",
    accountId: "acc-a",
    productId: "plan.pro.monthly",
    plan: "pro",
    state: "ACTIVE",
    expiresAt: NOW,
  };
  // INSERT trafia w ON CONFLICT (brak wiersza), UPDATE właściciela też
  // pusty => zakup należy do innego konta.
  const conflictDb = new PostgresDb({ query: async () => ({ rows: [] }) });
  assert.deepEqual(await conflictDb.claimPurchase(purchase), {
    ok: false,
    conflict: true,
  });
  const row = {
    purchase_token_hash: "hash-1",
    account_id: "acc-a",
    product_id: "plan.pro.monthly",
    plan: "pro",
    state: "ACTIVE",
    expires_at: new Date(NOW),
    created_at: new Date(NOW),
    updated_at: new Date(NOW),
  };
  const okDb = new PostgresDb({ query: async () => ({ rows: [row] }) });
  const claimed = await okDb.claimPurchase(purchase);
  assert.equal(claimed.ok, true);
  assert.equal(claimed.purchase.accountId, "acc-a");
});

test("e2e HTTP: rejestracja -> billing bez tokenu 401, z tokenem plan na koncie", async () => {
  const port = 18131;
  const server = spawn(process.execPath, ["src/index.js"], {
    cwd: new URL("..", import.meta.url).pathname,
    env: {
      ...process.env,
      PORT: String(port),
      SESSION_SECRET: SECRET,
      AGE_VERIFICATION_PROVIDER: "invite",
      ALLOW_DEV_AUTH: "0",
    },
    stdio: ["ignore", "pipe", "pipe"],
  });
  try {
    const deadline = Date.now() + 5000;
    for (;;) {
      try {
        const res = await fetch(`http://127.0.0.1:${port}/health`);
        if (res.ok) break;
      } catch { /* jeszcze nie słucha */ }
      if (Date.now() > deadline) throw new Error("serwer nie wstał");
      await new Promise((r) => setTimeout(r, 50));
    }
    const post = (path, body, token) => fetch(`http://127.0.0.1:${port}${path}`, {
      method: "POST",
      headers: {
        "content-type": "application/json",
        ...(token ? { authorization: `Bearer ${token}` } : {}),
      },
      body: JSON.stringify(body),
    });
    const registered = await (await post("/auth/register", {
      email: "e2e@example.com",
      password: "dlugie-haslo-e2e-1",
    })).json();
    const body = { productId: "plan.ultra.monthly", purchaseToken: "MOCK-e2e-ultra" };
    assert.equal((await post("/billing/verify", body)).status, 401);
    const verified = await post("/billing/verify", body, registered.token);
    assert.equal(verified.status, 200);
    assert.equal((await verified.json()).account.plan, "ultra");
    const me = await (await fetch(`http://127.0.0.1:${port}/auth/me`, {
      headers: { authorization: `Bearer ${registered.token}` },
    })).json();
    assert.equal(me.account.plan, "ultra");
    // Drugie konto, ten sam zakup: 409 i plan free.
    const other = await (await post("/auth/register", {
      email: "e2e2@example.com",
      password: "dlugie-haslo-e2e-2",
    })).json();
    assert.equal((await post("/billing/verify", body, other.token)).status, 409);
  } finally {
    server.kill();
  }
});
