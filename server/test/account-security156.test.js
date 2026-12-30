// Punkty 156-157: zarządzanie sesjami konta (lista, unieważnienie
// jednej / wszystkich pozostałych) oraz zmiana adresu e-mail
// z potwierdzeniem hasłem, unieważniająca wszystkie sesje.
import assert from "node:assert/strict";
import test from "node:test";
import {
  createAccountsService,
  handleAccountsRequest,
} from "../src/accounts.js";
import { MemoryDb, PostgresDb } from "../src/db.js";

const SECRET = "account-security156-test-secret-32-chars!";
const makeService = (db = new MemoryDb(), extra = {}) =>
  createAccountsService({ db, secret: SECRET, ...extra });

const register = async (service, email = "anna@example.com") => {
  const out = await service.register({ email, password: "stare-haslo-123" });
  assert.equal(out.status, 201);
  return out.body.token;
};
const login = async (service, email = "anna@example.com", password = "stare-haslo-123") => {
  const out = await service.login({ email, password });
  assert.equal(out.status, 200);
  return out.body.token;
};

test("156: lista sesji bez hashy, z flagą bieżącej, cudze niewidoczne", async () => {
  const service = makeService();
  const token = await register(service);
  const other = await login(service);
  const stranger = await register(service, "obca@example.com");

  assert.equal((await service.listSessions("")).status, 401);
  const out = await service.listSessions(token);
  assert.equal(out.status, 200);
  assert.equal(out.body.sessions.length, 2);
  assert.equal(out.body.sessions.filter((s) => s.current).length, 1);
  const raw = JSON.stringify(out.body);
  for (const key of ["tokenHash", "token_hash", "passwordHash", token, other]) {
    assert.ok(!raw.includes(key), `lista sesji zawiera ${key}`);
  }
  for (const s of out.body.sessions) {
    assert.ok(s.id && s.createdAt && s.expiresAt > s.createdAt);
  }
  // Sesja obcego konta nie pojawia się na liście.
  const strangerList = await service.listSessions(stranger);
  assert.equal(strangerList.body.sessions.length, 1);
});

test("156: unieważnienie jednej sesji; bieżąca i cudza chronione", async () => {
  const service = makeService();
  const token = await register(service);
  const other = await login(service);
  const stranger = await register(service, "obca@example.com");
  const list = (await service.listSessions(token)).body.sessions;
  const otherId = list.find((s) => !s.current).id;
  const currentId = list.find((s) => s.current).id;
  const strangerId = (await service.listSessions(stranger)).body.sessions[0].id;

  // Bieżąca: odmowa (kończy ją wylogowanie), sesja dalej żyje.
  assert.deepEqual(await service.revokeSession(token, currentId), {
    status: 400,
    body: { error: "CURRENT_SESSION" },
  });
  assert.equal((await service.me(token)).status, 200);
  // Cudza i nieistniejąca: ten sam 404, cudza sesja żyje.
  for (const id of [strangerId, "nie-ma-takiej", "", "x".repeat(200)]) {
    assert.deepEqual(await service.revokeSession(token, id), {
      status: 404,
      body: { error: "SESSION_NOT_FOUND" },
    });
  }
  assert.equal((await service.me(stranger)).status, 200);
  assert.equal((await service.revokeSession("", otherId)).status, 401);

  const out = await service.revokeSession(token, otherId);
  assert.deepEqual(out, {
    status: 200,
    body: { revoked: true, sessionsRevoked: 1 },
  });
  assert.equal((await service.me(other)).status, 401);
  assert.equal((await service.me(token)).status, 200);
  // Powtórne unieważnienie nie udaje sukcesu.
  assert.equal((await service.revokeSession(token, otherId)).status, 404);
});

test("156: unieważnienie wszystkich pozostałych sesji", async () => {
  const service = makeService();
  const token = await register(service);
  const second = await login(service);
  const third = await login(service);

  assert.equal((await service.revokeOtherSessions("")).status, 401);
  const out = await service.revokeOtherSessions(token);
  assert.deepEqual(out, {
    status: 200,
    body: { revoked: true, sessionsRevoked: 2 },
  });
  assert.equal((await service.me(second)).status, 401);
  assert.equal((await service.me(third)).status, 401);
  assert.equal((await service.me(token)).status, 200);
  const again = await service.revokeOtherSessions(token);
  assert.equal(again.body.sessionsRevoked, 0);
});

test("157: zmiana e-maila unieważnia sesje, login tylko nowym adresem", async () => {
  const db = new MemoryDb();
  const service = makeService(db);
  const token = await register(service);
  const other = await login(service);
  await register(service, "zajeta@example.com");

  // Błędy: brak sesji, zły format, ten sam adres, złe hasło, zajęty.
  assert.equal((await service.changeEmail("", {
    newEmail: "nowa@example.com", currentPassword: "stare-haslo-123",
  })).status, 401);
  assert.deepEqual(await service.changeEmail(token, {
    newEmail: "nie-email", currentPassword: "stare-haslo-123",
  }), { status: 400, body: { error: "INVALID_EMAIL" } });
  assert.deepEqual(await service.changeEmail(token, {
    newEmail: "ANNA@example.com", currentPassword: "stare-haslo-123",
  }), { status: 400, body: { error: "EMAIL_UNCHANGED" } });
  assert.deepEqual(await service.changeEmail(token, {
    newEmail: "nowa@example.com", currentPassword: "zle-haslo-12345",
  }), { status: 403, body: { error: "CURRENT_PASSWORD_WRONG" } });
  // Zajęty adres bez znajomości hasła: najpierw 403 (bez sondowania).
  assert.equal((await service.changeEmail(token, {
    newEmail: "zajeta@example.com", currentPassword: "zle-haslo-12345",
  })).status, 403);
  assert.deepEqual(await service.changeEmail(token, {
    newEmail: "zajeta@example.com", currentPassword: "stare-haslo-123",
  }), { status: 409, body: { error: "EMAIL_TAKEN" } });
  // Nieudane próby niczego nie zmieniły ani nie unieważniły.
  assert.equal((await service.me(token)).status, 200);
  assert.equal((await service.me(token)).body.account.email, "anna@example.com");

  const out = await service.changeEmail(token, {
    newEmail: " Nowa@Example.com ",
    currentPassword: "stare-haslo-123",
  });
  assert.equal(out.status, 200);
  assert.equal(out.body.account.email, "nowa@example.com");
  assert.equal(out.body.sessionsRevoked, 2);
  assert.ok(out.body.token && out.body.token !== token);
  // Stare sesje martwe, świeża żyje.
  assert.equal((await service.me(token)).status, 401);
  assert.equal((await service.me(other)).status, 401);
  assert.equal((await service.me(out.body.token)).status, 200);
  // Login starym adresem pada, nowym działa; stary adres wolny do rejestracji.
  assert.equal((await service.login({
    email: "anna@example.com", password: "stare-haslo-123",
  })).status, 401);
  await login(service, "nowa@example.com");
  await register(service, "anna@example.com");
});

test("157: rola moderatora przeliczana dla nowego adresu", async () => {
  const service = makeService(new MemoryDb(), {
    moderatorEmails: new Set(["szef@example.com"]),
  });
  const token = await register(service, "szef@example.com");
  assert.equal((await service.me(token)).body.account.role, "moderator");
  const out = await service.changeEmail(token, {
    newEmail: "zwykla@example.com", currentPassword: "stare-haslo-123",
  });
  assert.equal(out.status, 200);
  assert.equal(out.body.account.role, "user");
});

test("156/157: trasy HTTP /auth/sessions i /auth/email", async () => {
  const service = makeService();
  const token = await register(service, "http@example.com");
  const other = await login(service, "http@example.com");
  const call = async (method, url, body, bearer = token) => {
    let status = 0;
    let text = "";
    const res = {
      writeHead: (s) => { status = s; },
      end: (t) => { text = t; },
    };
    const req = { method, url, headers: { authorization: `Bearer ${bearer}` } };
    const handled = await handleAccountsRequest(
      service, req, res, async () => body ?? {}
    );
    return { handled, status, body: JSON.parse(text || "{}") };
  };

  const list = await call("GET", "/auth/sessions");
  assert.equal(list.handled, true);
  assert.equal(list.status, 200);
  assert.equal(list.body.sessions.length, 2);
  const otherId = list.body.sessions.find((s) => !s.current).id;

  const revoked = await call(
    "DELETE", `/auth/sessions/${encodeURIComponent(otherId)}`);
  assert.equal(revoked.status, 200);
  assert.equal((await service.me(other)).status, 401);

  const revokeOthers = await call("POST", "/auth/sessions/revoke-others", {});
  assert.equal(revokeOthers.status, 200);
  assert.equal(revokeOthers.body.sessionsRevoked, 0);

  const changed = await call("POST", "/auth/email", {
    newEmail: "http-nowa@example.com",
    currentPassword: "stare-haslo-123",
  });
  assert.equal(changed.status, 200);
  assert.equal(changed.body.account.email, "http-nowa@example.com");
  // Stary token po zmianie e-maila nie listuje sesji.
  assert.equal((await call("GET", "/auth/sessions")).status, 401);
  assert.equal(
    (await call("GET", "/auth/sessions", null, changed.body.token)).status,
    200
  );
});

test("156/157: PostgresDb — zapytania sesji i EMAIL_TAKEN przy update", async () => {
  const queries = [];
  const db = new PostgresDb({
    query: async (text, params) => {
      queries.push({ text, params });
      return { rows: [], rowCount: 1 };
    },
  });
  assert.equal(await db.deleteSessionForAccount("acc1", "ses1"), true);
  assert.match(queries[0].text, /account_id = \$1 AND id = \$2/);
  assert.deepEqual(queries[0].params, ["acc1", "ses1"]);
  assert.equal(await db.deleteOtherSessionsForAccount("acc1", "ses1"), 1);
  assert.match(queries[1].text, /account_id = \$1 AND id <> \$2/);

  const dup = new PostgresDb({
    query: async () => {
      const err = new Error("unique");
      err.code = "23505";
      throw err;
    },
  });
  await assert.rejects(
    () => dup.updateAccount("acc1", { email: "zajeta@example.com" }),
    (err) => err.code === "EMAIL_TAKEN"
  );
});
