// Punkt 124 (audyt AAA): regresje napraw backendu — filtr czatu w relayu,
// walidacja gadżetu i maxPlayers, limity protokołu, redakcja logów,
// czyszczenie rate limitera, nagłówki bezpieczeństwa HTTP.
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import test from "node:test";
import { signSession } from "../src/auth.js";
import { decodeMessage } from "../src/protocol.js";
import { redact } from "../src/logger.js";
import { RateLimiter } from "../src/rateLimit.js";

const SECRET = "audit124-test-secret-at-least-32-characters";

test("protokół: duplikat klucza, obce meta, zły klucz pola, limit pól i idem", () => {
  const base = "type=PING\nv=1\nidem=p1\n";
  assert.ok(decodeMessage(base));
  assert.equal(decodeMessage(base + "idem=p2\n"), null); // duplikat meta
  assert.equal(decodeMessage(base + "f.text=a\nf.text=b\n"), null); // duplikat pola
  assert.equal(decodeMessage(base + "admin=1\n"), null); // obce meta
  assert.equal(decodeMessage(base + "f.__proto__=x\n"), null); // klucz pola
  assert.equal(decodeMessage(base + "f.9zle=x\n"), null);
  const many = base + Array.from({ length: 33 }, (_, i) => `f.k${i}=v`).join("\n") + "\n";
  assert.equal(decodeMessage(many), null); // >32 pól
  assert.equal(decodeMessage(`type=PING\nv=1\nidem=${"x".repeat(129)}\n`), null);
});

test("logger: redakcja zagnieżdżona i szeroka lista kluczy", () => {
  const out = redact({
    accountId: "gracz-a",
    prompt: "intymna treść",
    nested: { text: "czat", ok: 1, deep: [{ token: "abc", keep: "tak" }] },
    authorization: "Bearer xyz",
  });
  assert.equal(out.accountId, "gracz-a");
  assert.equal(out.prompt, "[redacted]");
  assert.equal(out.nested.text, "[redacted]");
  assert.equal(out.nested.ok, 1);
  assert.equal(out.nested.deep[0].token, "[redacted]");
  assert.equal(out.nested.deep[0].keep, "tak");
  assert.equal(out.authorization, "[redacted]");
});

test("rate limiter: mapa kluczy nie rośnie bez końca", () => {
  const limiter = new RateLimiter(120, 50);
  const now = Date.now();
  for (let i = 0; i < 500; i++) limiter.allow(`ip-${i}`, now);
  assert.ok(limiter.hits.size <= 50, `rozmiar ${limiter.hits.size}`);
});

function startServer(port) {
  return spawn(process.execPath, ["src/index.js"], {
    cwd: new URL("..", import.meta.url).pathname,
    env: {
      ...process.env, PORT: String(port), SESSION_SECRET: SECRET,
      AGE_VERIFICATION_PROVIDER: "dev-local", ALLOW_DEV_AUTH: "1",
    },
    stdio: ["ignore", "pipe", "pipe"],
  });
}

async function waitHealth(port) {
  const deadline = Date.now() + 5000;
  while (Date.now() < deadline) {
    try {
      const res = await fetch(`http://127.0.0.1:${port}/health`);
      if (res.ok) return res;
    } catch { /* jeszcze nie słucha */ }
    await new Promise((r) => setTimeout(r, 50));
  }
  throw new Error("serwer nie wstał");
}

function connect(port) {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(`ws://127.0.0.1:${port}/ws`);
    const queue = []; const waiters = [];
    ws.addEventListener("message", (ev) => {
      const text = String(ev.data);
      if (waiters.length) waiters.shift()(text); else queue.push(text);
    });
    ws.addEventListener("error", reject);
    ws.addEventListener("open", () => resolve({
      send: (t) => ws.send(t),
      next: (timeoutMs = 3000) => queue.length
        ? Promise.resolve(queue.shift())
        : Promise.race([
            new Promise((r) => waiters.push(r)),
            new Promise((_, rej) => setTimeout(
              () => rej(new Error("timeout")), timeoutMs)),
          ]),
      close: () => ws.close(),
    }));
  });
}

const msg = (type, idem, fields = {}, session) =>
  [`type=${type}`, "v=1", `idem=${idem}`,
   ...(session ? [`session=${session}`] : []),
   ...Object.entries(fields).map(([k, v]) => `f.${k}=${v}`), ""].join("\n");

test("e2e audyt: nagłówki, czat filtrowany, gadżet i maxPlayers walidowane", async () => {
  const port = 18124;
  const server = startServer(port);
  try {
    const health = await waitHealth(port);
    assert.equal(health.headers.get("x-content-type-options"), "nosniff");
    assert.equal(health.headers.get("x-frame-options"), "DENY");
    assert.equal(health.headers.get("cache-control"), "no-store");

    const a = await connect(port);
    const b = await connect(port);
    a.send(msg("AUTH", "a1", { token: signSession("gracz-a", SECRET) }));
    assert.match(await a.next(), /type=AGE_VERIFIED/);
    b.send(msg("AUTH", "b1", { token: signSession("gracz-b", SECRET) }));
    assert.match(await b.next(), /type=AGE_VERIFIED/);

    // maxPlayers spoza zakresu / nie-liczba: VALIDATION, pokój nie powstaje.
    a.send(msg("ROOM_JOIN", "j0", { game: "poker", maxPlayers: "abc" }, "pokoj-124"));
    assert.match(await a.next(), /f\.code=VALIDATION/);
    a.send(msg("ROOM_JOIN", "j0b", { game: "poker", maxPlayers: "99" }, "pokoj-124"));
    assert.match(await a.next(), /f\.code=VALIDATION/);

    a.send(msg("ROOM_JOIN", "j1", { game: "poker", maxPlayers: "2" }, "pokoj-124"));
    assert.match(await a.next(), /f\.status=joined/);
    b.send(msg("ROOM_JOIN", "j2", { game: "poker", maxPlayers: "2" }, "pokoj-124"));
    assert.match(await b.next(), /f\.status=joined/);
    assert.match(await a.next(), /type=GAME_STATE/); // skład pokoju

    // Czat z kontaktem: odrzucony, partner nic nie dostaje.
    a.send(msg("CHAT_TEXT", "c1", { text: "napisz na instagram" }, "pokoj-124"));
    const blocked = await a.next();
    assert.match(blocked, /f\.code=CHAT_BLOCKED/);
    assert.match(blocked, /f\.violations=SOCIAL_MEDIA/);
    // Czat czysty przechodzi tylko z f.text.
    a.send(msg("CHAT_TEXT", "c2", { text: "Kawa w sobote?" }, "pokoj-124"));
    const chat = await b.next();
    assert.match(chat, /type=CHAT_TEXT/);
    assert.match(chat, /f\.text=Kawa w sobote\?/);
    // Dodatkowe pole czatu = VALIDATION.
    a.send(msg("CHAT_TEXT", "c3", { text: "hej", extra: "x" }, "pokoj-124"));
    assert.match(await a.next(), /f\.code=VALIDATION/);

    // Gadżet: intensywność poza 0..100 i zły wzorzec odrzucone, poprawna przechodzi.
    a.send(msg("GADGET_COMMAND", "g1", { intensity: "150", pattern: "PULSE" }, "pokoj-124"));
    assert.match(await a.next(), /f\.code=VALIDATION/);
    a.send(msg("GADGET_COMMAND", "g2", { intensity: "50", pattern: "TURBO" }, "pokoj-124"));
    assert.match(await a.next(), /f\.code=VALIDATION/);
    a.send(msg("GADGET_COMMAND", "g3", { intensity: "50", pattern: "PULSE" }, "pokoj-124"));
    const gadget = await b.next();
    assert.match(gadget, /type=GADGET_COMMAND/);
    assert.match(gadget, /f\.intensity=50/);
    // STOP zawsze przechodzi.
    b.send(msg("GADGET_STOP", "g4", {}, "pokoj-124"));
    assert.match(await a.next(), /type=GADGET_STOP/);

    a.close(); b.close();
  } finally {
    server.kill();
  }
});
