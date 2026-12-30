// Punkt 106: autorytatywny stan gry (tura, expectedVersion, delta wyniku,
// whitelist pól, limity) + reconnect odtwarzający stan.
// Punkt 107 (stan): failover — drugi proces serwera z tym samym
// SESSION_SECRET odtwarza stan z podpisanego snapshotu klienta;
// sfałszowany snapshot jest odrzucany.
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import test from "node:test";
import { signSession } from "../src/auth.js";
import { GameState, signSnapshot, verifySnapshot } from "../src/gameState.js";
import { decodeMessage } from "../src/protocol.js";

const SECRET = "authoritative-test-secret-at-least-32-chars";

function startServer(port, extraEnv = {}) {
  return spawn(process.execPath, ["src/index.js"], {
    cwd: new URL("..", import.meta.url).pathname,
    env: {
      ...process.env,
      PORT: String(port),
      SESSION_SECRET: SECRET,
      AGE_VERIFICATION_PROVIDER: "dev-local",
      ALLOW_DEV_AUTH: "1",
      ...extraEnv,
    },
    stdio: ["ignore", "pipe", "pipe"],
  });
}

async function waitHealth(port) {
  const deadline = Date.now() + 5000;
  while (Date.now() < deadline) {
    try {
      const res = await fetch(`http://127.0.0.1:${port}/health`);
      if (res.ok) return await res.text();
    } catch { /* serwer jeszcze nie słucha */ }
    await new Promise((r) => setTimeout(r, 50));
  }
  throw new Error("serwer nie wstał");
}

function connect(port) {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(`ws://127.0.0.1:${port}/ws`);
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
                  setTimeout(() => rej(new Error("timeout")), 3000)),
              ]),
        close: () => ws.close(),
      }));
  });
}

const esc = (v) => String(v)
  .replaceAll("%", "%25").replaceAll("=", "%3D")
  .replaceAll("\n", "%0A").replaceAll("\r", "%0D");
const msg = (type, idem, fields = {}, session) =>
  [`type=${type}`, "v=1", `idem=${idem}`,
   ...(session ? [`session=${session}`] : []),
   ...Object.entries(fields).map(([k, v]) => `f.${k}=${esc(v)}`), ""].join("\n");
const fields = (text) => decodeMessage(text).fields;

async function joinAs(port, who, room, joinFields = {}) {
  const c = await connect(port);
  c.send(msg("AUTH", `auth-${who}`, { token: signSession(who, SECRET) }));
  assert.match(await c.next(), /type=AGE_VERIFIED/);
  c.send(msg("ROOM_JOIN", `join-${who}`, { game: "poker", ...joinFields }, room));
  const joined = await c.next();
  assert.match(joined, /f\.status=joined/);
  return { c, joined };
}

test("unit: GameState waliduje turę, wersję, wynik i whitelistę", () => {
  const s = new GameState("r1", "poker");
  s.addPlayer("anna");
  s.addPlayer("bartek");
  assert.equal(s.turn, "anna");
  assert.deepEqual(s.applyEvent("bartek", { move: "call" }),
    { ok: false, code: "NOT_YOUR_TURN" });
  assert.deepEqual(s.applyEvent("anna", { expectedVersion: "7" }),
    { ok: false, code: "STALE_VERSION" });
  assert.deepEqual(s.applyEvent("anna", { scoreDelta: "1001" }),
    { ok: false, code: "SCORE_OUT_OF_RANGE" });
  assert.deepEqual(s.applyEvent("anna", { hack: "1" }),
    { ok: false, code: "UNKNOWN_FIELD" });
  assert.deepEqual(s.applyEvent("anna", { move: "x".repeat(257) }),
    { ok: false, code: "VALIDATION" });
  assert.equal(s.version, 0); // odrzucenia nie zmieniają stanu
  assert.deepEqual(
    s.applyEvent("anna", { expectedVersion: "0", scoreDelta: "10", move: "raise" }),
    { ok: true, version: 1 });
  assert.equal(s.turn, "bartek");
  assert.equal(s.scores.get("anna"), 10);
  assert.equal(s.data.get("move"), "raise");
  // Pusta wartość usuwa pole danych.
  s.applyEvent("bartek", { expectedVersion: "1", "data.move": "" });
  assert.equal(s.data.has("move"), false);

  const free = new GameState("r2", "quiz", "free");
  free.addPlayer("anna");
  free.addPlayer("bartek");
  assert.equal(free.turn, null);
  assert.equal(free.applyEvent("bartek", { answer: "tak" }).ok, true);
  assert.equal(free.applyEvent("anna", { answer: "nie" }).ok, true);
  // scoreFor: wynik partnera, tylko dla gracza pokoju.
  assert.equal(free.applyEvent("anna",
    { scoreDelta: "3", scoreFor: "bartek" }).ok, true);
  assert.equal(free.scores.get("bartek"), 3);
  assert.deepEqual(free.applyEvent("anna",
    { scoreDelta: "3", scoreFor: "celina" }), { ok: false, code: "VALIDATION" });
});

test("unit: snapshot HMAC — round-trip, fałszerstwo i termin ważności", () => {
  const s = new GameState("pokoj-x", "poker");
  s.addPlayer("anna");
  s.addPlayer("bartek");
  s.applyEvent("anna", { scoreDelta: "10" });
  const token = signSnapshot(s.snapshotPlain(), SECRET);
  const plain = verifySnapshot(token, SECRET);
  assert.equal(plain.version, 1);
  assert.equal(plain.scores.anna, 10);
  assert.equal(plain.turn, "bartek");
  // Inny sekret, podmieniony payload i przeterminowany snapshot: null.
  assert.equal(verifySnapshot(token, "inny-sekret-min-32-znaki-1234567890"), null);
  const [payload, sig] = token.split(".");
  const forged = Buffer.from(JSON.stringify({ ...plain, version: 99 }))
    .toString("base64url");
  assert.equal(verifySnapshot(`${forged}.${sig}`, SECRET), null);
  const expired = signSnapshot(
    { ...s.snapshotPlain(), exp: Math.floor(Date.now() / 1000) - 1 }, SECRET);
  assert.equal(verifySnapshot(expired, SECRET), null);
  assert.equal(payload.length > 0, true);
});

test("e2e: ruch przyjęty/odrzucony, stale version, reconnect odtwarza stan", async () => {
  const port = 18206;
  const server = startServer(port);
  try {
    const health = await waitHealth(port);
    assert.match(health, /^authoritative=1$/m);
    const { c: a, joined: joinedA } = await joinAs(port, "anna", "pokoj-auth");
    assert.equal(fields(joinedA).version, "0");
    assert.equal(fields(joinedA).turn, "anna");
    const { c: b } = await joinAs(port, "bartek", "pokoj-auth");
    assert.match(await a.next(), /type=GAME_STATE/); // bartek dołączył

    // Poza turą: odrzucenie, stan bez zmian.
    b.send(msg("GAME_EVENT", "e-b0", { expectedVersion: "0", move: "call" }, "pokoj-auth"));
    const rejected = await b.next();
    assert.match(rejected, /type=ERROR/);
    assert.equal(fields(rejected).code, "NOT_YOUR_TURN");
    assert.equal(fields(rejected).version, "0");

    // Ruch anny przyjęty: GAME_EVENT do bartka, GAME_STATE do obojga.
    a.send(msg("GAME_EVENT", "e-a1",
      { expectedVersion: "0", scoreDelta: "10", move: "raise" }, "pokoj-auth"));
    assert.match(await b.next(), /type=GAME_EVENT/);
    const stateB = fields(await b.next());
    assert.equal(stateB.version, "1");
    assert.equal(stateB.turn, "bartek");
    assert.deepEqual(JSON.parse(stateB.scores), { anna: 10, bartek: 0 });
    assert.equal(JSON.parse(stateB.data).move, "raise");
    assert.ok(stateB.snapshot);
    assert.equal(fields(await a.next()).version, "1"); // nadawca też

    // Stale version bartka: odrzucenie z bieżącą wersją.
    b.send(msg("GAME_EVENT", "e-b1", { expectedVersion: "0", move: "call" }, "pokoj-auth"));
    const stale = fields(await b.next());
    assert.equal(stale.code, "STALE_VERSION");
    assert.equal(stale.version, "1");

    // Poprawny ruch bartka, potem walidacje pól i wyniku u anny.
    b.send(msg("GAME_EVENT", "e-b2",
      { expectedVersion: "1", scoreDelta: "5", move: "call" }, "pokoj-auth"));
    assert.match(await a.next(), /type=GAME_EVENT/);
    assert.equal(fields(await a.next()).version, "2");
    assert.equal(fields(await b.next()).version, "2");
    a.send(msg("GAME_EVENT", "e-a2", { expectedVersion: "2", hack: "1" }, "pokoj-auth"));
    assert.equal(fields(await a.next()).code, "UNKNOWN_FIELD");
    a.send(msg("GAME_EVENT", "e-a3", { expectedVersion: "2", scoreDelta: "99999" }, "pokoj-auth"));
    assert.equal(fields(await a.next()).code, "SCORE_OUT_OF_RANGE");

    // Reconnect bartka: pokój żyje (anna obecna), stan zachowany.
    b.close();
    await new Promise((r) => setTimeout(r, 150));
    const { c: b2, joined: rejoined } = await joinAs(port, "bartek", "pokoj-auth");
    const rejoinedFields = fields(rejoined);
    assert.equal(rejoinedFields.version, "2");
    assert.equal(rejoinedFields.turn, "anna");
    assert.deepEqual(JSON.parse(rejoinedFields.scores), { anna: 10, bartek: 5 });
    assert.match(await a.next(), /type=GAME_STATE/); // powrót bartka
    a.send(msg("GAME_EVENT", "e-a4", { expectedVersion: "2", move: "bet" }, "pokoj-auth"));
    assert.match(await b2.next(), /type=GAME_EVENT/);
    assert.equal(fields(await b2.next()).version, "3");
    assert.equal(fields(await a.next()).version, "3");
    a.close();
    b2.close();
  } finally {
    server.kill();
  }
});

test("e2e failover: zapasowy węzeł odtwarza stan ze snapshotu, fałsz odrzucony", async () => {
  const primary = startServer(18207, { NODE_NAME: "oracle", NODE_ROLE: "primary" });
  const fallback = startServer(18208, { NODE_NAME: "render", NODE_ROLE: "fallback" });
  try {
    await waitHealth(18207);
    await waitHealth(18208);
    const { c: a } = await joinAs(18207, "anna", "pokoj-fo");
    const { c: b } = await joinAs(18207, "bartek", "pokoj-fo");
    assert.match(await a.next(), /type=GAME_STATE/);
    a.send(msg("GAME_EVENT", "fo-1",
      { expectedVersion: "0", scoreDelta: "10", move: "raise" }, "pokoj-fo"));
    assert.match(await b.next(), /type=GAME_EVENT/);
    await b.next();
    await a.next();
    b.send(msg("GAME_EVENT", "fo-2",
      { expectedVersion: "1", scoreDelta: "5", move: "call" }, "pokoj-fo"));
    assert.match(await a.next(), /type=GAME_EVENT/);
    const lastState = fields(await a.next());
    assert.equal(lastState.version, "2");
    assert.equal(lastState.turn, "anna");
    const snapshot = lastState.snapshot;
    assert.ok(snapshot);
    await b.next();

    // Główny węzeł pada; klienci przełączają się na zapasowy z tym samym
    // sekretem i przynoszą podpisany snapshot.
    primary.kill();
    a.close();
    b.close();
    const { c: a2, joined: restoredJoin } =
      await joinAs(18208, "anna", "pokoj-fo", { snapshot });
    const restored = fields(restoredJoin);
    assert.equal(restored.snapshotRestored, "1");
    assert.equal(restored.recreated, "1");
    assert.equal(restored.version, "2");
    assert.equal(restored.turn, "anna");
    assert.deepEqual(JSON.parse(restored.scores), { anna: 10, bartek: 5 });
    assert.equal(JSON.parse(restored.data).move, "call");

    // Partner z tym samym snapshotem: pokój już odtworzony, snapshot nie
    // jest nowszy — dołączenie przechodzi bez ponownego odtwarzania.
    const { c: b2, joined: partnerJoin } =
      await joinAs(18208, "bartek", "pokoj-fo", { snapshot });
    const partner = fields(partnerJoin);
    assert.equal(partner.snapshotRestored, "0");
    assert.equal(partner.version, "2");
    assert.match(await a2.next(), /type=GAME_STATE/);

    // Gra idzie dalej na zapasowym węźle od odtworzonej wersji.
    a2.send(msg("GAME_EVENT", "fo-3",
      { expectedVersion: "2", scoreDelta: "3", move: "bet" }, "pokoj-fo"));
    assert.match(await b2.next(), /type=GAME_EVENT/);
    const continued = fields(await b2.next());
    assert.equal(continued.version, "3");
    assert.deepEqual(JSON.parse(continued.scores), { anna: 13, bartek: 5 });
    await a2.next();

    // Sfałszowany snapshot: odrzucenie dołączenia, pokój nie powstaje.
    const tampered = snapshot.slice(0, -1) +
      (snapshot.endsWith("A") ? "B" : "A");
    const c = await connect(18208);
    c.send(msg("AUTH", "auth-celina", { token: signSession("celina", SECRET) }));
    assert.match(await c.next(), /type=AGE_VERIFIED/);
    c.send(msg("ROOM_JOIN", "join-zly",
      { game: "poker", snapshot: tampered }, "pokoj-zly"));
    assert.equal(fields(await c.next()).code, "SNAPSHOT_INVALID");
    // Prawdziwy snapshot, ale innego pokoju: też odrzucony.
    c.send(msg("ROOM_JOIN", "join-inny",
      { game: "poker", snapshot }, "pokoj-inny"));
    assert.equal(fields(await c.next()).code, "SNAPSHOT_INVALID");
    // Bez snapshotu dołączenie działa i pokój jest świeży (wersja 0).
    c.send(msg("ROOM_JOIN", "join-ok", { game: "poker" }, "pokoj-zly"));
    const fresh = fields(await c.next());
    assert.equal(fresh.status, "joined");
    assert.equal(fresh.recreated, "1");
    assert.equal(fresh.version, "0");

    // Snapshot o wyższej wersji odtwarza stan także w niepustym pokoju.
    const newer = signSnapshot({
      v: 1, roomId: "pokoj-zly", game: "poker", mode: "turn", version: 5,
      turn: "anna", turnOrder: ["anna", "celina"],
      scores: { anna: 7, celina: 2 }, data: { move: "bet" },
      lastBy: "celina",
      iat: Math.floor(Date.now() / 1000),
      exp: Math.floor(Date.now() / 1000) + 3600,
    }, SECRET);
    const { c: a3, joined: newerJoin } =
      await joinAs(18208, "anna", "pokoj-zly", { snapshot: newer });
    const newerFields = fields(newerJoin);
    assert.equal(newerFields.snapshotRestored, "1");
    assert.equal(newerFields.version, "5");
    assert.deepEqual(JSON.parse(newerFields.scores), { anna: 7, celina: 2 });
    assert.match(await c.next(), /type=GAME_STATE/);
    a3.close();
    a2.close();
    b2.close();
    c.close();
  } finally {
    primary.kill();
    fallback.kill();
  }
});

test("e2e: tryb free ustawiany przez twórcę pokoju, zły tryb odrzucony", async () => {
  const port = 18210;
  const server = startServer(port);
  try {
    await waitHealth(port);
    const bad = await connect(port);
    bad.send(msg("AUTH", "auth-anna", { token: signSession("anna", SECRET) }));
    assert.match(await bad.next(), /type=AGE_VERIFIED/);
    bad.send(msg("ROOM_JOIN", "join-bad", { game: "quiz", mode: "chaos" }, "pokoj-free"));
    assert.equal(fields(await bad.next()).code, "VALIDATION");
    bad.close();

    const { c: a, joined } = await joinAs(port, "anna", "pokoj-free",
      { game: "quiz", mode: "free" });
    assert.equal(fields(joined).mode, "free");
    assert.equal(fields(joined).turn, "");
    const { c: b } = await joinAs(port, "bartek", "pokoj-free", { game: "quiz" });
    assert.match(await a.next(), /type=GAME_STATE/);
    // W trybie free każdy może wykonać ruch, też dwa razy z rzędu.
    b.send(msg("GAME_EVENT", "free-1", { expectedVersion: "0", answer: "tak" }, "pokoj-free"));
    assert.match(await a.next(), /type=GAME_EVENT/);
    assert.equal(fields(await a.next()).version, "1");
    assert.equal(fields(await b.next()).version, "1");
    b.send(msg("GAME_EVENT", "free-2", { expectedVersion: "1", answer: "nie" }, "pokoj-free"));
    assert.match(await a.next(), /type=GAME_EVENT/);
    assert.equal(fields(await a.next()).version, "2");
    assert.equal(fields(await b.next()).version, "2");
    a.close();
    b.close();
  } finally {
    server.kill();
  }
});
