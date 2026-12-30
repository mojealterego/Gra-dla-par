// Punkt 80: test integracyjny end-to-end prawdziwego serwera (proces Node,
// prawdziwe gniazda WebSocket, dwóch klientów, pokój, relay ruchu gry).
// Uruchomienie: cd server && npm install && node --test test/e2e.test.js
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import test from "node:test";
import { signSession } from "../src/auth.js";

const SECRET = "e2e-test-secret-at-least-32-characters!!";

function startServer(port, extraEnv = {}) {
  const proc = spawn(process.execPath, ["src/index.js"], {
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
  return proc;
}

async function waitHealth(port, timeoutMs = 5000) {
  const deadline = Date.now() + timeoutMs;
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
        next: (timeoutMs = 3000) =>
          queue.length
            ? Promise.resolve(queue.shift())
            : Promise.race([
                new Promise((r) => waiters.push(r)),
                new Promise((_, rej) =>
                  setTimeout(() => rej(new Error("timeout oczekiwania na wiadomość")), timeoutMs)
                ),
              ]),
        close: () => ws.close(),
      })
    );
  });
}

const msg = (type, idem, fields = {}, session) =>
  [
    `type=${type}`,
    "v=1",
    `idem=${idem}`,
    ...(session ? [`session=${session}`] : []),
    ...Object.entries(fields).map(([k, v]) => `f.${k}=${v}`),
    "",
  ].join("\n");

test("e2e: health, AUTH x2, pokój, relay GAME_EVENT i CHAT, idempotencja", async () => {
  const port = 18099;
  const server = startServer(port);
  try {
    const health = await waitHealth(port);
    assert.match(health, /^status=ok$/m);
    assert.match(health, /^protocol=1$/m);

    const a = await connect(port);
    const b = await connect(port);

    // Bez AUTH: odrzucenie.
    a.send(msg("ROOM_JOIN", "j0", { game: "poker" }, "pokoj-1"));
    assert.match(await a.next(), /f\.code=UNAUTHENTICATED/);

    // AUTH obu graczy (tokeny podpisane sekretem testowym, tryb dev-local).
    a.send(msg("AUTH", "a1", { token: signSession("gracz-a", SECRET) }));
    assert.match(await a.next(), /type=AGE_VERIFIED/);
    b.send(msg("AUTH", "b1", { token: signSession("gracz-b", SECRET) }));
    assert.match(await b.next(), /type=AGE_VERIFIED/);

    // Dołączenie do tego samego pokoju. Punkt 106: ROOM_JOIN zwraca
    // snapshot stanu, a pozostali członkowie dostają GAME_STATE.
    a.send(msg("ROOM_JOIN", "j1", { game: "poker", maxPlayers: "2" }, "pokoj-1"));
    const joinedA = await a.next();
    assert.match(joinedA, /f\.status=joined/);
    assert.match(joinedA, /f\.version=0/);
    assert.match(joinedA, /f\.turn=gracz-a/);
    assert.match(joinedA, /f\.snapshot=/);
    b.send(msg("ROOM_JOIN", "j2", { game: "poker", maxPlayers: "2" }, "pokoj-1"));
    const joinedB = await b.next();
    assert.match(joinedB, /f\.status=joined/);
    assert.match(joinedB, /f\.players=2/);
    assert.match(await a.next(), /type=GAME_STATE/); // B dołączył

    // Ruch gry A -> B (relay GAME_EVENT), punkt 106: po przyjętym ruchu
    // GAME_STATE idzie do wszystkich, też nadawcy.
    a.send(msg("GAME_EVENT", "e1", { game: "poker", move: "raise", amount: "50" }, "pokoj-1"));
    const event = await b.next();
    assert.match(event, /type=GAME_EVENT/);
    assert.match(event, /f\.move=raise/);
    const stateB = await b.next();
    assert.match(stateB, /type=GAME_STATE/);
    assert.match(stateB, /f\.version=1/);
    assert.match(stateB, /f\.turn=gracz-b/);
    const stateA = await a.next();
    assert.match(stateA, /type=GAME_STATE/);
    assert.match(stateA, /f\.version=1/);

    // Czat B -> A.
    b.send(msg("CHAT_TEXT", "c1", { text: "dobra gra" }, "pokoj-1"));
    assert.match(await a.next(), /f\.text=dobra gra/);

    // Duplikat idempotencji nie jest dostarczany drugi raz ani nie
    // stosuje ruchu ponownie; nadawca dostaje bieżący stan (resync).
    a.send(msg("GAME_EVENT", "e1", { game: "poker", move: "raise", amount: "50" }, "pokoj-1"));
    const resync = await a.next();
    assert.match(resync, /type=GAME_STATE/);
    assert.match(resync, /f\.version=1/);
    b.send(msg("PING", "p1"));
    assert.match(await b.next(), /type=PONG/); // pierwsza odpowiedź to PONG, nie duplikat

    a.close();
    b.close();
  } finally {
    server.kill();
  }
});

test("e2e: bez trybu dev weryfikacja 18+ nadal fail-closed", async () => {
  const port = 18100;
  const server = startServer(port, { ALLOW_DEV_AUTH: "0", AGE_VERIFICATION_PROVIDER: "" });
  try {
    await waitHealth(port);
    const a = await connect(port);
    a.send(msg("AUTH", "a1", { token: signSession("gracz-a", SECRET) }));
    assert.match(await a.next(), /f\.code=AGE_NOT_VERIFIED/);
    // Po nieudanym AUTH pokój nadal niedostępny (punkt 80: czyszczenie accountId).
    a.send(msg("ROOM_JOIN", "j1", { game: "poker" }, "pokoj-1"));
    assert.match(await a.next(), /f\.code=UNAUTHENTICATED/);
    a.close();
  } finally {
    server.kill();
  }
});

test("e2e: tryb dev w produkcji = odmowa startu", async () => {
  const server = startServer(18101, { NODE_ENV: "production" });
  const code = await new Promise((r) => server.on("exit", r));
  assert.equal(code, 1);
});
