// Punkt 118: kontrakt adaptera 18+ — mock tylko poza produkcją,
// fail-closed bez dostawcy, generyczny adapter HTTP (timeout, błędy),
// zapis wyłącznie statusu/metody/ważności (bez dokumentów i proof).
import assert from "node:assert/strict";
import test from "node:test";
import { createAccountsService } from "../src/accounts.js";
import { verifySessionClaims } from "../src/auth.js";
import { MemoryDb } from "../src/db.js";
import {
  HttpAgeAdapter,
  ageHealthMode,
  createAgeAdapter,
} from "../src/ageVerification.js";

const SECRET = "age-test-secret-at-least-32-characters!!";

test("mock działa poza produkcją, w produkcji jest zamknięty", async () => {
  const mock = createAgeAdapter({ AGE_PROVIDER: "mock", NODE_ENV: "test" });
  assert.equal(mock.mode, "mock");
  const ok = await mock.verify("acc-1", "mock-adult");
  assert.equal(ok.verified, true);
  assert.equal(ok.method, "mock");
  assert.ok(ok.expiresAt > Date.now());
  assert.equal((await mock.verify("acc-1", "dziecko")).verified, false);

  const prodMock = createAgeAdapter({ AGE_PROVIDER: "mock", NODE_ENV: "production" });
  assert.equal(prodMock.mode, "closed");
  assert.equal((await prodMock.verify("acc-1", "mock-adult")).verified, false);
});

test("bez dostawcy fail-closed; niepełna konfiguracja też", async () => {
  for (const env of [
    {},
    { NODE_ENV: "production" },
    { AGE_PROVIDER_URL: "https://provider.example/verify" },
    { AGE_PROVIDER_API_KEY: "klucz" },
    {
      NODE_ENV: "production",
      AGE_PROVIDER_URL: "http://provider.example/verify",
      AGE_PROVIDER_API_KEY: "klucz",
    },
  ]) {
    const adapter = createAgeAdapter(env);
    assert.equal(adapter.mode, "closed", JSON.stringify(env));
    assert.equal((await adapter.verify("acc-1", "dowod")).verified, false);
  }
});

test("adapter HTTP: sukces mapuje verified/method/expiresAt", async () => {
  let seen;
  const adapter = new HttpAgeAdapter({
    url: "https://provider.example/verify",
    apiKey: "sekretny-klucz",
    fetchImpl: async (url, init) => {
      seen = { url, init };
      return {
        ok: true,
        json: async () => ({
          verified: true,
          method: "document",
          expiresAt: "2030-01-01T00:00:00.000Z",
        }),
      };
    },
  });
  const result = await adapter.verify("acc-1", "proof-token");
  assert.equal(result.verified, true);
  assert.equal(result.method, "document");
  assert.equal(result.expiresAt, Date.parse("2030-01-01T00:00:00.000Z"));
  assert.equal(seen.init.headers.authorization, "Bearer sekretny-klucz");
  assert.deepEqual(JSON.parse(seen.init.body), {
    accountId: "acc-1",
    proof: "proof-token",
  });
  assert.ok(seen.init.signal instanceof AbortSignal);
});

test("adapter HTTP: każdy błąd to verified=false (fail-closed)", async () => {
  const mk = (fetchImpl) =>
    new HttpAgeAdapter({
      url: "https://provider.example/verify",
      apiKey: "klucz",
      timeoutMs: 50,
      fetchImpl,
    });
  const cases = [
    async () => ({ ok: true, json: async () => ({ verified: false }) }),
    async () => ({ ok: false, status: 500, json: async () => ({}) }),
    async () => {
      throw new Error("network");
    },
    async () => {
      const err = new Error("timeout");
      err.name = "TimeoutError";
      throw err;
    },
    async () => ({
      ok: true,
      json: async () => {
        throw new Error("bad json");
      },
    }),
  ];
  for (const fetchImpl of cases) {
    const result = await mk(fetchImpl).verify("acc-1", "proof");
    assert.equal(result.verified, false);
    assert.equal(result.expiresAt, null);
  }
  // Pusty/za długi proof nie wychodzi nawet do dostawcy.
  let called = false;
  const adapter = mk(async () => {
    called = true;
    return { ok: true, json: async () => ({ verified: true }) };
  });
  assert.equal((await adapter.verify("acc-1", "")).verified, false);
  assert.equal((await adapter.verify("acc-1", "x".repeat(5000))).verified, false);
  assert.equal(called, false);
});

test("health age: provider/mock/closed, invite etap 1 bez zmian", () => {
  assert.equal(
    ageHealthMode(createAgeAdapter({ AGE_PROVIDER: "mock" }), {}),
    "mock"
  );
  assert.equal(
    ageHealthMode(
      createAgeAdapter({
        AGE_PROVIDER_URL: "https://provider.example/verify",
        AGE_PROVIDER_API_KEY: "klucz",
      }),
      {}
    ),
    "provider"
  );
  assert.equal(ageHealthMode(createAgeAdapter({}), {}), "closed");
  assert.equal(
    ageHealthMode(createAgeAdapter({}), { AGE_VERIFICATION_PROVIDER: "invite" }),
    "provider"
  );
  assert.equal(
    ageHealthMode(createAgeAdapter({}), { AGE_VERIFICATION_PROVIDER: "dev-local" }),
    "mock"
  );
});

test("zapis wyniku: tylko status/metoda/ważność, proof nigdzie nie ląduje", async () => {
  const db = new MemoryDb();
  const accounts = createAccountsService({
    db,
    secret: SECRET,
    ageAdapter: createAgeAdapter({ AGE_PROVIDER: "mock", NODE_ENV: "test" }),
  });
  const registered = await accounts.register({
    email: "wiek@example.com",
    password: "dlugie-haslo-123",
  });
  const token = registered.body.token;

  const rejected = await accounts.verifyAge(token, "zly-proof-123");
  assert.equal(rejected.status, 403);
  let stored = await db.latestAgeVerification(registered.body.account.id);
  assert.equal(stored.status, "rejected");
  assert.ok(!JSON.stringify(db.ageVerifications).includes("zly-proof-123"));

  const verified = await accounts.verifyAge(token, "mock-adult");
  assert.equal(verified.status, 200);
  stored = await db.latestAgeVerification(registered.body.account.id);
  assert.equal(stored.status, "verified");
  assert.equal(stored.method, "mock");
  assert.ok(stored.expiresAt > Date.now());
  assert.deepEqual(Object.keys(stored).sort(), [
    "accountId",
    "createdAt",
    "expiresAt",
    "id",
    "method",
    "status",
    "verifiedAt",
  ]);
  // Świeży token niesie claim ageVerified zgodny z formatem auth.js.
  const claims = verifySessionClaims(verified.body.token, SECRET);
  assert.equal(claims.ageVerified, true);
  assert.equal(claims.sub, registered.body.account.id);
  assert.equal(claims.plan, "free");
});

test("zamknięty adapter: konto nie zweryfikuje wieku w produkcji", async () => {
  const db = new MemoryDb();
  const accounts = createAccountsService({
    db,
    secret: SECRET,
    ageAdapter: createAgeAdapter({ NODE_ENV: "production", AGE_PROVIDER: "mock" }),
  });
  const registered = await accounts.register({
    email: "prod@example.com",
    password: "dlugie-haslo-123",
  });
  const result = await accounts.verifyAge(registered.body.token, "mock-adult");
  assert.equal(result.status, 403);
  assert.equal(result.body.ageMode, "closed");
  const account = await db.getAccountById(registered.body.account.id);
  assert.equal(account.ageVerified, false);
});
