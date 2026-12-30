// Punkt 116: konta, hasła scrypt, sesje serwerowe, RODO, migracje SQL
// i e2e HTTP+WS na prawdziwym procesie (tryb pamięci, bez DATABASE_URL).
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import test from "node:test";
import {
  createAccountsService,
  hashPassword,
  validateEmail,
  validatePassword,
  verifyPassword,
} from "../src/accounts.js";
import { signSession } from "../src/auth.js";
import { MIGRATIONS, MemoryDb, PostgresDb, runMigrations } from "../src/db.js";
import { MockAgeAdapter } from "../src/ageVerification.js";

const SECRET = "accounts-test-secret-at-least-32-chars!!";
const PORT = 18116;

const makeService = (db = new MemoryDb()) =>
  createAccountsService({
    db,
    secret: SECRET,
    ageAdapter: new MockAgeAdapter(),
    moderatorEmails: new Set(["mod@example.com"]),
  });

test("hasła: tylko hash scrypt z solą, timingSafeEqual weryfikacja", async () => {
  const hash = await hashPassword("bardzo-tajne-haslo-1");
  assert.match(hash, /^scrypt\$16384\$8\$1\$/);
  assert.ok(!hash.includes("bardzo-tajne"));
  assert.equal(await verifyPassword("bardzo-tajne-haslo-1", hash), true);
  assert.equal(await verifyPassword("zle-haslo-12345", hash), false);
  assert.notEqual(await hashPassword("bardzo-tajne-haslo-1"), hash); // inna sól
  assert.equal(await verifyPassword("x", "nie-hash"), false);
});

test("walidacja email i hasła", () => {
  assert.equal(validateEmail("anna@example.com"), true);
  assert.equal(validateEmail("anna@"), false);
  assert.equal(validateEmail("anna example.com"), false);
  assert.equal(validatePassword("krotkie"), false);
  assert.equal(validatePassword("wystarczajaco-dlugie"), true);
  assert.equal(validatePassword("x".repeat(129)), false);
});

test("migracje: schemat kont/sesji/moderacji/18+ i rejestr migracji", async () => {
  const sql = MIGRATIONS.map((m) => m.sql).join("\n");
  for (const table of [
    "accounts",
    "sessions",
    "reports",
    "moderation_audit",
    "age_verifications",
  ]) {
    assert.match(sql, new RegExp(`CREATE TABLE IF NOT EXISTS ${table}`));
  }
  assert.match(sql, /token_hash TEXT NOT NULL UNIQUE/);
  assert.match(sql, /ON DELETE CASCADE/);
  assert.ok(!/chat|photo|document/i.test(sql.replace(/--.*$/gm, "")));

  const applied = new Set();
  const queries = [];
  const fakeQuery = async (text, params) => {
    queries.push(text);
    if (text.startsWith("SELECT id FROM schema_migrations")) {
      return { rows: [...applied].map((id) => ({ id })) };
    }
    if (text.startsWith("INSERT INTO schema_migrations")) applied.add(params[0]);
    return { rows: [] };
  };
  assert.deepEqual(await runMigrations(fakeQuery), MIGRATIONS.map((m) => m.id));
  assert.deepEqual(await runMigrations(fakeQuery), []); // drugi raz: nic
});

test("PostgresDb: mapowanie wierszy i EMAIL_TAKEN z 23505", async () => {
  const row = {
    id: "acc-1",
    email: "a@example.com",
    password_hash: "scrypt$...",
    plan: "free",
    role: "user",
    status: "active",
    blocked_until: null,
    age_verified: false,
    age_method: null,
    age_expires_at: null,
    created_at: new Date(1000),
    updated_at: new Date(1000),
  };
  const db = new PostgresDb({ query: async () => ({ rows: [row] }) });
  const account = await db.createAccount({
    id: "acc-1",
    email: "a@example.com",
    passwordHash: "scrypt$...",
  });
  assert.equal(account.passwordHash, "scrypt$...");
  assert.equal(account.createdAt, 1000);

  const dup = new PostgresDb({
    query: async () => {
      const err = new Error("duplicate");
      err.code = "23505";
      throw err;
    },
  });
  await assert.rejects(
    dup.createAccount({ id: "x", email: "a@example.com", passwordHash: "h" }),
    (err) => err.code === "EMAIL_TAKEN"
  );
});

test("konto: rejestracja, logowanie, sesja, wylogowanie, RODO", async () => {
  const db = new MemoryDb();
  const service = makeService(db);

  assert.equal(
    (await service.register({ email: "zly", password: "dlugie-haslo-123" })).status,
    400
  );
  assert.equal(
    (await service.register({ email: "a@example.com", password: "krotkie" })).body.error,
    "WEAK_PASSWORD"
  );
  const registered = await service.register({
    email: "Anna@Example.com",
    password: "dlugie-haslo-123",
  });
  assert.equal(registered.status, 201);
  assert.equal(registered.body.account.email, "anna@example.com");
  assert.equal(registered.body.account.ageVerified, false);
  assert.ok(!JSON.stringify(registered.body).includes("scrypt"));
  // W bazie tylko hash hasła i hash tokenu sesji.
  const stored = await db.getAccountByEmail("anna@example.com");
  assert.match(stored.passwordHash, /^scrypt\$/);
  const sessions = await db.listSessionsForAccount(stored.id);
  assert.equal(sessions.length, 1);
  assert.ok(!sessions[0].tokenHash.includes(registered.body.token));

  assert.equal(
    (await service.register({ email: "anna@example.com", password: "inne-haslo-1234" })).status,
    409
  );
  // Logowanie nie ujawnia istnienia konta: ten sam błąd.
  const wrong = await service.login({ email: "anna@example.com", password: "zle-haslo-12345" });
  const missing = await service.login({ email: "brak@example.com", password: "zle-haslo-12345" });
  assert.deepEqual(wrong, missing);
  assert.equal(wrong.status, 401);

  const login = await service.login({
    email: "anna@example.com",
    password: "dlugie-haslo-123",
  });
  assert.equal(login.status, 200);
  const me = await service.me(login.body.token);
  assert.equal(me.body.account.id, stored.id);

  const exported = await service.exportAccount(login.body.token);
  assert.equal(exported.status, 200);
  assert.ok(!JSON.stringify(exported.body).includes("passwordHash"));
  assert.ok(!JSON.stringify(exported.body).includes("tokenHash"));
  assert.equal(exported.body.sessions.length, 2);

  await service.logout(login.body.token);
  assert.equal((await service.me(login.body.token)).status, 401);

  const again = await service.login({
    email: "anna@example.com",
    password: "dlugie-haslo-123",
  });
  assert.equal((await service.deleteMe(again.body.token)).status, 200);
  assert.equal(await db.getAccountById(stored.id), null);
  assert.equal((await service.me(again.body.token)).status, 401);
  assert.equal(
    (await service.login({ email: "anna@example.com", password: "dlugie-haslo-123" })).status,
    401
  );
});

// --- e2e: prawdziwy serwer, HTTP /auth/* + AUTH WS + invite bez zmian ---

function startServer() {
  return spawn(process.execPath, ["src/index.js"], {
    cwd: new URL("..", import.meta.url).pathname,
    env: {
      ...process.env,
      PORT: String(PORT),
      SESSION_SECRET: SECRET,
      NODE_ENV: "test",
      AGE_VERIFICATION_PROVIDER: "invite",
      AGE_PROVIDER: "mock",
      DATABASE_URL: "",
      ALLOW_DEV_AUTH: "",
    },
    stdio: ["ignore", "pipe", "pipe"],
  });
}

async function waitHealth() {
  const deadline = Date.now() + 5000;
  while (Date.now() < deadline) {
    try {
      const res = await fetch(`http://127.0.0.1:${PORT}/health`);
      if (res.ok) return await res.text();
    } catch { /* jeszcze nie słucha */ }
    await new Promise((r) => setTimeout(r, 50));
  }
  throw new Error("serwer nie wstał");
}

function connect() {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(`ws://127.0.0.1:${PORT}/ws`);
    const queue = [];
    const waiters = [];
    ws.addEventListener("message", (ev) => {
      const text = String(ev.data);
      if (waiters.length) waiters.shift()(text);
      else queue.push(text);
    });
    ws.addEventListener("error", reject);
    ws.addEventListener("open", () =>
      resolve({
        send: (t) => ws.send(t),
        next: () =>
          queue.length
            ? Promise.resolve(queue.shift())
            : Promise.race([
                new Promise((r) => waiters.push(r)),
                new Promise((_, rej) =>
                  setTimeout(() => rej(new Error("timeout")), 3000)
                ),
              ]),
        close: () => ws.close(),
      })
    );
  });
}

const msg = (type, idem, fields = {}, session = "") =>
  [
    `type=${type}`,
    "v=1",
    `idem=${idem}`,
    ...(session ? [`session=${session}`] : []),
    ...Object.entries(fields).map(([k, v]) => `f.${k}=${v}`),
  ].join("\n") + "\n";

const post = async (path, body, token) => {
  const res = await fetch(`http://127.0.0.1:${PORT}${path}`, {
    method: "POST",
    headers: {
      "content-type": "application/json",
      ...(token ? { authorization: `Bearer ${token}` } : {}),
    },
    body: JSON.stringify(body),
  });
  return { status: res.status, json: await res.json() };
};

test("e2e konta: health, rejestracja, 18+ mock, AUTH WS, invite dalej działa", async (t) => {
  const proc = startServer();
  t.after(() => proc.kill());
  const health = await waitHealth();
  assert.match(health, /^accounts=memory$/m);
  assert.match(health, /^moderation=ready$/m);
  assert.match(health, /^age=mock$/m);

  const registered = await post("/auth/register", {
    email: "gracz@example.com",
    password: "dlugie-haslo-123",
  });
  assert.equal(registered.status, 201);
  const tokenBeforeAge = registered.json.token;

  // Bez weryfikacji 18+ konto nie wejdzie do online (fail-closed).
  const a = await connect();
  a.send(msg("AUTH", "a1", { token: tokenBeforeAge }));
  assert.match(await a.next(), /AGE_NOT_VERIFIED/);
  a.close();

  const rejected = await post("/auth/age/verify", { proof: "nie" }, tokenBeforeAge);
  assert.equal(rejected.status, 403);
  const verified = await post(
    "/auth/age/verify",
    { proof: "mock-adult" },
    tokenBeforeAge
  );
  assert.equal(verified.status, 200);
  assert.equal(verified.json.ageVerified, true);
  const token = verified.json.token;
  assert.notEqual(token, tokenBeforeAge);

  // Stara sesja unieważniona, nowa wchodzi do pokoju.
  const meOld = await fetch(`http://127.0.0.1:${PORT}/auth/me`, {
    headers: { authorization: `Bearer ${tokenBeforeAge}` },
  });
  assert.equal(meOld.status, 401);
  const b = await connect();
  b.send(msg("AUTH", "b1", { token }));
  assert.match(await b.next(), /type=AGE_VERIFIED/);
  b.send(msg("ROOM_JOIN", "b2", { game: "online", maxPlayers: "2" }, "pokoj-konta"));
  assert.match(await b.next(), /f\.status=joined/);
  b.close();

  // Token invite etap 1 bez zmian.
  const invite = signSession("anna", SECRET, 3600, Date.now(), {
    ageVerified: true,
    authMethod: "invite",
  });
  const c = await connect();
  c.send(msg("AUTH", "c1", { token: invite }));
  assert.match(await c.next(), /type=AGE_VERIFIED/);
  c.close();

  // Eksport i usunięcie konta (RODO).
  const exported = await fetch(`http://127.0.0.1:${PORT}/auth/export`, {
    headers: { authorization: `Bearer ${token}` },
  });
  assert.equal(exported.status, 200);
  const exportJson = await exported.json();
  assert.equal(exportJson.ageVerification.method, "mock");
  const deleted = await fetch(`http://127.0.0.1:${PORT}/auth/me`, {
    method: "DELETE",
    headers: { authorization: `Bearer ${token}` },
  });
  assert.equal(deleted.status, 200);
  const loginAfter = await post("/auth/login", {
    email: "gracz@example.com",
    password: "dlugie-haslo-123",
  });
  assert.equal(loginAfter.status, 401);
});
