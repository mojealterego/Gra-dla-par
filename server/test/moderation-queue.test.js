// Punkt 117: kolejka zgłoszeń, akcje warn/block/ban/dismiss, audyt bez
// treści czatu, retencja 90 dni, dostęp tylko moderatora (fail-closed),
// ban egzekwowany przy logowaniu i AUTH WS (e2e na prawdziwym serwerze).
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import test from "node:test";
import { createAccountsService } from "../src/accounts.js";
import { MemoryDb } from "../src/db.js";
import {
  Moderation,
  handleModerationRequest,
  normalizeReasonCategory,
} from "../src/moderation.js";
import { MockAgeAdapter } from "../src/ageVerification.js";

const SECRET = "moderation-test-secret-at-least-32-chars";
const MOD_TOKEN = "moderator-token-test-at-least-32-characters";
const PORT = 18117;

function setup() {
  const db = new MemoryDb();
  const moderation = new Moderation(90, { db });
  const accounts = createAccountsService({
    db,
    secret: SECRET,
    ageAdapter: new MockAgeAdapter(),
    moderatorEmails: new Set(["mod@example.com"]),
  });
  return { db, moderation, accounts };
}

const register = async (accounts, email) => {
  const res = await accounts.register({ email, password: "dlugie-haslo-123" });
  assert.equal(res.status, 201);
  return res.body;
};

test("kategorie powodów: whitelist, wolny tekst nie trafia do kolejki", async () => {
  assert.equal(normalizeReasonCategory("harassment"), "harassment");
  assert.equal(normalizeReasonCategory("treść czatu intymna..."), "other");
  const { moderation, accounts } = setup();
  const reporter = await register(accounts, "rep@example.com");
  const victim = await register(accounts, "vic@example.com");
  const report = await moderation.submitReport({
    reporterId: reporter.account.id,
    reportedId: victim.account.id,
    sessionId: "room1",
    reasonCategory: "jakis wolny tekst z czatu",
  });
  assert.equal(report.reasonCategory, "other");
  assert.ok(!JSON.stringify(report).includes("wolny tekst"));
  assert.equal(moderation.isBlocked(reporter.account.id, victim.account.id), true);
});

test("akcje moderatora: warn/block/ban/dismiss, sesje i audyt", async () => {
  const { db, moderation, accounts } = setup();
  const reporter = await register(accounts, "rep@example.com");
  const target = await register(accounts, "target@example.com");
  const mkReport = () =>
    moderation.submitReport({
      reporterId: reporter.account.id,
      reportedId: target.account.id,
      sessionId: "room1",
      reasonCategory: "harassment",
    });

  const r1 = await mkReport();
  const warned = await moderation.actOnReport({
    reportId: r1.id,
    action: "warn",
    actorId: "mod-1",
    reasonCategory: "harassment",
  });
  assert.equal(warned.report.status, "WARNED");
  assert.equal(warned.accountStatus, "warned");
  // Ostrzeżenie nie wyrzuca z sesji.
  assert.equal((await accounts.me(target.token)).status, 200);

  const r2 = await mkReport();
  const blocked = await moderation.actOnReport({
    reportId: r2.id,
    action: "block",
    actorId: "mod-1",
    reasonCategory: "harassment",
    blockDays: 3,
  });
  assert.equal(blocked.accountStatus, "blocked");
  assert.equal((await accounts.me(target.token)).status, 401); // sesja skasowana
  const loginBlocked = await accounts.login({
    email: "target@example.com",
    password: "dlugie-haslo-123",
  });
  assert.equal(loginBlocked.status, 403);
  assert.equal(loginBlocked.body.error, "ACCOUNT_SUSPENDED");

  // Blokada czasowa wygasa sama (punkt 128: konto i zawieszenie id).
  await db.updateAccount(target.account.id, { blockedUntil: Date.now() - 1 });
  await db.suspendId(target.account.id, Date.now() - 1, "harassment");
  const loginAfter = await accounts.login({
    email: "target@example.com",
    password: "dlugie-haslo-123",
  });
  assert.equal(loginAfter.status, 200);

  const r3 = await mkReport();
  const banned = await moderation.actOnReport({
    reportId: r3.id,
    action: "ban",
    actorId: "mod-1",
    reasonCategory: "minor_safety",
  });
  assert.equal(banned.accountStatus, "banned");
  assert.equal(await accounts.isAccountSuspended(target.account.id), true);
  assert.equal(
    (await accounts.login({ email: "target@example.com", password: "dlugie-haslo-123" })).status,
    403
  );

  const r4 = await mkReport();
  const dismissed = await moderation.actOnReport({
    reportId: r4.id,
    action: "dismiss",
    actorId: "mod-1",
    reasonCategory: "other",
  });
  assert.equal(dismissed.report.status, "DISMISSED");
  assert.equal(dismissed.accountStatus, null);

  assert.equal(
    await moderation.actOnReport({ reportId: "brak", action: "ban", actorId: "m" }),
    null
  );
  await assert.rejects(
    moderation.actOnReport({ reportId: r4.id, action: "usun", actorId: "m" }),
    (err) => err.code === "BAD_ACTION"
  );

  const audit = await moderation.listAudit();
  assert.equal(audit.length, 4);
  assert.deepEqual(
    audit.map((a) => a.action).sort(),
    ["ban", "block", "dismiss", "warn"]
  );
  for (const entry of audit) {
    assert.equal(entry.actorId, "mod-1");
    assert.equal(entry.targetAccountId, target.account.id);
    assert.ok(entry.createdAt > 0);
    assert.ok(!("text" in entry) && !("reason" in entry));
  }
  // Kolejka OPEN pusta po rozpatrzeniu wszystkich.
  assert.equal((await moderation.listQueue()).length, 0);
  assert.equal((await moderation.listQueue({ status: null })).length, 4);
});

test("retencja zgłoszeń 90 dni w kolejce", async () => {
  const { db, moderation } = setup();
  await db.createReport({
    id: "rep-old",
    reporterId: "a",
    reportedId: "b",
    sessionId: null,
    reasonCategory: "spam",
    createdAt: Date.now() - 91 * 24 * 3600_000,
  });
  await db.createReport({
    id: "rep-new",
    reporterId: "a",
    reportedId: "b",
    sessionId: null,
    reasonCategory: "spam",
    createdAt: Date.now(),
  });
  const queue = await moderation.listQueue();
  assert.deepEqual(queue.map((r) => r.id), ["rep-new"]);
});

const fakeRes = () => ({
  status: null,
  body: null,
  headersSent: false,
  writeHead(status) {
    this.status = status;
    this.headersSent = true;
  },
  end(body) {
    this.body = JSON.parse(body);
  },
});
const fakeReq = (method, url, headers = {}) => ({ method, url, headers });
const noBody = async () => null;

test("dostęp do kolejki: tylko moderator albo MODERATOR_TOKEN", async () => {
  const { moderation, accounts } = setup();
  const user = await register(accounts, "user@example.com");
  const mod = await register(accounts, "mod@example.com");
  assert.equal(mod.account.role, "moderator");
  const deps = { moderation, accounts, moderatorToken: MOD_TOKEN };

  let res = fakeRes();
  assert.equal(
    await handleModerationRequest(deps, fakeReq("GET", "/moderation/reports"), res, noBody),
    true
  );
  assert.equal(res.status, 401);

  res = fakeRes();
  await handleModerationRequest(
    deps,
    fakeReq("GET", "/moderation/reports", { authorization: `Bearer ${user.token}` }),
    res,
    noBody
  );
  assert.equal(res.status, 403);

  res = fakeRes();
  await handleModerationRequest(
    deps,
    fakeReq("GET", "/moderation/reports", { authorization: `Bearer ${mod.token}` }),
    res,
    noBody
  );
  assert.equal(res.status, 200);
  assert.deepEqual(res.body.reports, []);

  res = fakeRes();
  await handleModerationRequest(
    deps,
    fakeReq("GET", "/moderation/reports", { "x-moderator-token": MOD_TOKEN }),
    res,
    noBody
  );
  assert.equal(res.status, 200);

  // Krótki/brak MODERATOR_TOKEN w env: ścieżka wyłączona (fail-closed).
  res = fakeRes();
  await handleModerationRequest(
    { moderation, accounts, moderatorToken: "krotki" },
    fakeReq("GET", "/moderation/reports", { "x-moderator-token": "krotki" }),
    res,
    noBody
  );
  assert.equal(res.status, 401);
});

// --- e2e: REPORT przez WS, ban przez HTTP, egzekwowanie przy AUTH ---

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
      MODERATOR_TOKEN: MOD_TOKEN,
      MODERATOR_EMAILS: "mod@example.com",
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

const post = async (path, body, headers = {}) => {
  const res = await fetch(`http://127.0.0.1:${PORT}${path}`, {
    method: "POST",
    headers: { "content-type": "application/json", ...headers },
    body: JSON.stringify(body),
  });
  return { status: res.status, json: await res.json() };
};

async function verifiedAccount(email) {
  const registered = await post("/auth/register", {
    email,
    password: "dlugie-haslo-123",
  });
  assert.equal(registered.status, 201);
  const verified = await post(
    "/auth/age/verify",
    { proof: "mock-adult" },
    { authorization: `Bearer ${registered.json.token}` }
  );
  assert.equal(verified.status, 200);
  return { id: registered.json.account.id, token: verified.json.token };
}

test("e2e moderacja: REPORT WS -> kolejka -> ban -> login i AUTH zamknięte", async (t) => {
  const proc = startServer();
  t.after(() => proc.kill());
  const health = await waitHealth();
  assert.match(health, /^moderation=ready$/m);

  const reporter = await verifiedAccount("reporter@example.com");
  const target = await verifiedAccount("target@example.com");

  const ws = await connect();
  ws.send(msg("AUTH", "r1", { token: reporter.token }));
  assert.match(await ws.next(), /type=AGE_VERIFIED/);
  ws.send(msg("REPORT", "r2", { reported: target.id, reasonCategory: "harassment" }));
  const reportReply = await ws.next();
  assert.match(reportReply, /f\.status=received/);
  const reportId = reportReply.match(/f\.reportId=([^\n]+)/)[1];
  ws.close();

  // Bez uprawnień kolejka zamknięta.
  const denied = await fetch(`http://127.0.0.1:${PORT}/moderation/reports`);
  assert.equal(denied.status, 401);

  const queue = await fetch(`http://127.0.0.1:${PORT}/moderation/reports`, {
    headers: { "x-moderator-token": MOD_TOKEN },
  });
  assert.equal(queue.status, 200);
  const queueJson = await queue.json();
  assert.equal(queueJson.reports.length, 1);
  assert.equal(queueJson.reports[0].id, reportId);
  assert.equal(queueJson.reports[0].reasonCategory, "harassment");

  const action = await post(
    `/moderation/reports/${reportId}/action`,
    { action: "ban", reasonCategory: "harassment" },
    { "x-moderator-token": MOD_TOKEN }
  );
  assert.equal(action.status, 200);
  assert.equal(action.json.accountStatus, "banned");

  const login = await post("/auth/login", {
    email: "target@example.com",
    password: "dlugie-haslo-123",
  });
  assert.equal(login.status, 403);

  // Stary token zbanowanego nie wejdzie przez WS (sesja skasowana).
  const ws2 = await connect();
  ws2.send(msg("AUTH", "t1", { token: target.token }));
  assert.match(await ws2.next(), /UNAUTHENTICATED|ACCOUNT_SUSPENDED/);
  ws2.close();

  const audit = await fetch(`http://127.0.0.1:${PORT}/moderation/audit`, {
    headers: { "x-moderator-token": MOD_TOKEN },
  });
  const auditJson = await audit.json();
  assert.equal(auditJson.audit.length, 1);
  assert.equal(auditJson.audit[0].action, "ban");
  assert.equal(auditJson.audit[0].targetAccountId, target.id);
});
