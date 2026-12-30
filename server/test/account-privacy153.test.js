// Punkty 153-154: eksport/usunięcie konta bez sekretów oraz zmiana
// hasła unieważniająca wszystkie sesje konta.
import assert from "node:assert/strict";
import test from "node:test";
import {
  createAccountsService,
  handleAccountsRequest,
} from "../src/accounts.js";
import { MemoryDb } from "../src/db.js";

const SECRET = "account-privacy153-test-secret-32-chars!!";
const makeService = (db = new MemoryDb()) =>
  createAccountsService({ db, secret: SECRET });

const register = async (service, email = "anna@example.com") => {
  const out = await service.register({ email, password: "stare-haslo-123" });
  assert.equal(out.status, 201);
  return out.body.token;
};

test("153: eksport nie zawiera hasła, hashy ani tokenów", async () => {
  const db = new MemoryDb();
  const service = makeService(db);
  const token = await register(service);
  const out = await service.exportAccount(token);
  assert.equal(out.status, 200);
  const raw = JSON.stringify(out.body);
  for (const key of [
    "passwordHash",
    "password_hash",
    "tokenHash",
    "token_hash",
    "purchaseToken",
    "purchase_token",
    '"password"',
    "scrypt$",
    token,
  ]) {
    assert.ok(!raw.includes(key), `eksport zawiera ${key}`);
  }
  assert.equal(out.body.account.email, "anna@example.com");
  assert.equal(out.body.sessions.length, 1);
  assert.ok(out.body.exportedAt);
  // Bez sesji: fail-closed.
  assert.equal((await service.exportAccount("")).status, 401);
  assert.equal((await service.exportAccount("zly-token")).status, 401);
});

test("153: usunięcie konta kasuje konto i sesje, login potem pada", async () => {
  const db = new MemoryDb();
  const service = makeService(db);
  const token = await register(service);
  const second = await service.login({
    email: "anna@example.com",
    password: "stare-haslo-123",
  });
  assert.equal(second.status, 200);

  assert.equal((await service.deleteMe("")).status, 401);
  const out = await service.deleteMe(token);
  assert.deepEqual(out, { status: 200, body: { deleted: true } });
  assert.equal((await service.me(token)).status, 401);
  assert.equal((await service.me(second.body.token)).status, 401);
  assert.equal(
    (
      await service.login({
        email: "anna@example.com",
        password: "stare-haslo-123",
      })
    ).status,
    401
  );
  // Ponowne usunięcie tą samą sesją nie udaje sukcesu.
  assert.equal((await service.deleteMe(token)).status, 401);
});

test("154: zmiana hasła unieważnia wszystkie sesje, świeża działa", async () => {
  const db = new MemoryDb();
  const service = makeService(db);
  const token = await register(service);
  const other = await service.login({
    email: "anna@example.com",
    password: "stare-haslo-123",
  });
  assert.equal(other.status, 200);

  // Błędne obecne, słabe nowe, to samo co obecne, brak sesji.
  assert.deepEqual(
    await service.changePassword(token, {
      currentPassword: "zle-haslo-12345",
      newPassword: "nowe-haslo-456",
    }),
    { status: 403, body: { error: "CURRENT_PASSWORD_WRONG" } }
  );
  assert.equal(
    (
      await service.changePassword(token, {
        currentPassword: "stare-haslo-123",
        newPassword: "krotkie",
      })
    ).status,
    400
  );
  assert.deepEqual(
    await service.changePassword(token, {
      currentPassword: "stare-haslo-123",
      newPassword: "stare-haslo-123",
    }),
    { status: 400, body: { error: "PASSWORD_UNCHANGED" } }
  );
  assert.equal(
    (
      await service.changePassword("", {
        currentPassword: "stare-haslo-123",
        newPassword: "nowe-haslo-456",
      })
    ).status,
    401
  );
  // Nieudane próby nie unieważniły sesji.
  assert.equal((await service.me(token)).status, 200);

  const out = await service.changePassword(token, {
    currentPassword: "stare-haslo-123",
    newPassword: "nowe-haslo-456",
  });
  assert.equal(out.status, 200);
  assert.equal(out.body.sessionsRevoked, 2);
  assert.ok(out.body.token && out.body.token !== token);
  assert.equal(out.body.account.email, "anna@example.com");
  // Stara sesja tego i innego urządzenia martwa, świeża żyje.
  assert.equal((await service.me(token)).status, 401);
  assert.equal((await service.me(other.body.token)).status, 401);
  assert.equal((await service.me(out.body.token)).status, 200);
  // Stare hasło nie loguje, nowe tak.
  assert.equal(
    (
      await service.login({
        email: "anna@example.com",
        password: "stare-haslo-123",
      })
    ).status,
    401
  );
  assert.equal(
    (
      await service.login({
        email: "anna@example.com",
        password: "nowe-haslo-456",
      })
    ).status,
    200
  );
});

test("153/154: trasy HTTP /auth/export, DELETE /auth/me, /auth/password", async () => {
  const service = makeService();
  const token = await register(service, "http@example.com");
  const call = async (method, url, body) => {
    let status = 0;
    let text = "";
    const res = {
      writeHead: (s) => { status = s; },
      end: (t) => { text = t; },
    };
    const req = { method, url, headers: { authorization: `Bearer ${token}` } };
    const handled = await handleAccountsRequest(
      service, req, res, async () => body ?? {}
    );
    return { handled, status, body: JSON.parse(text || "{}") };
  };
  const exported = await call("GET", "/auth/export");
  assert.equal(exported.handled, true);
  assert.equal(exported.status, 200);
  assert.equal(exported.body.account.email, "http@example.com");

  const changed = await call("POST", "/auth/password", {
    currentPassword: "stare-haslo-123",
    newPassword: "nowe-haslo-456",
  });
  assert.equal(changed.status, 200);
  assert.ok(changed.body.token);

  // Stary token po zmianie hasła nie usuwa konta.
  const staleDelete = await call("DELETE", "/auth/me");
  assert.equal(staleDelete.status, 401);
});
