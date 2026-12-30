// Punkt 87: dwa węzły (Oracle główny + Render zapasowy), jeden system.
// Ten sam SESSION_SECRET na obu => token invite działa na obu; /health
// zwraca tożsamość węzła; po padnięciu głównego pokój odtwarza się na
// zapasowym po tym samym kodzie (f.recreated=1). Stan gry z pamięci
// węzła się NIE synchronizuje — test tego nie udaje.
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import test from "node:test";
import { signSession } from "../src/auth.js";

const SECRET = "failover-test-secret-at-least-32-chars!!";

function startNode(port, name, role) {
  return spawn(process.execPath, ["src/index.js"], {
    cwd: new URL("..", import.meta.url).pathname,
    env: {
      ...process.env,
      PORT: String(port),
      SESSION_SECRET: SECRET,
      AGE_VERIFICATION_PROVIDER: "invite",
      NODE_ENV: "production",
      NODE_NAME: name,
      NODE_ROLE: role,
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
    } catch { /* jeszcze nie słucha */ }
    await new Promise((r) => setTimeout(r, 50));
  }
  throw new Error("węzeł nie wstał");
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

const msg = (type, idem, fields = {}, session) =>
  [`type=${type}`, "v=1", `idem=${idem}`,
   ...(session ? [`session=${session}`] : []),
   ...Object.entries(fields).map(([k, v]) => `f.${k}=${v}`), ""].join("\n");

const invite = (who) =>
  signSession(who, SECRET, 3600, Date.now(),
    { ageVerified: true, authMethod: "invite" });

test("failover: health z tożsamością, token na obu węzłach, pokój odtworzony", async () => {
  const oracle = startNode(18187, "oracle", "primary");
  const render = startNode(18188, "render", "fallback");
  try {
    const h1 = await waitHealth(18187);
    assert.match(h1, /^node=oracle$/m);
    assert.match(h1, /^role=primary$/m);
    assert.match(h1, /^protocol=1$/m);
    const h2 = await waitHealth(18188);
    assert.match(h2, /^node=render$/m);
    assert.match(h2, /^role=fallback$/m);

    // Ten sam token invite na głównym węźle.
    const a = await connect(18187);
    a.send(msg("AUTH", "a1", { token: invite("anna") }));
    assert.match(await a.next(), /type=AGE_VERIFIED/);
    a.send(msg("ROOM_JOIN", "j1", { game: "poker" }, "pokoj-failover"));
    const joined = await a.next();
    assert.match(joined, /f\.node=oracle/);
    assert.match(joined, /f\.recreated=1/);

    // Główny pada. Klient przełącza na zapasowy, ten sam token i kod pokoju.
    oracle.kill();
    a.close();
    const b = await connect(18188);
    b.send(msg("AUTH", "a2", { token: invite("anna") }));
    assert.match(await b.next(), /type=AGE_VERIFIED/);
    b.send(msg("ROOM_JOIN", "j2", { game: "poker" }, "pokoj-failover"));
    const rejoined = await b.next();
    assert.match(rejoined, /f\.status=joined/);
    assert.match(rejoined, /f\.node=render/);
    assert.match(rejoined, /f\.recreated=1/); // nowy pokój, nie synchronizacja

    // Drugi gracz dołącza do odtworzonego pokoju: recreated=0, players=2.
    const c = await connect(18188);
    c.send(msg("AUTH", "a3", { token: invite("bartek") }));
    assert.match(await c.next(), /type=AGE_VERIFIED/);
    c.send(msg("ROOM_JOIN", "j3", { game: "poker" }, "pokoj-failover"));
    const joinedC = await c.next();
    assert.match(joinedC, /f\.recreated=0/);
    assert.match(joinedC, /f\.players=2/);
    b.close();
    c.close();
  } finally {
    oracle.kill();
    render.kill();
  }
});
