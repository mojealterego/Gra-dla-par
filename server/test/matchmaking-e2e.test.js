// Punkt 133: matchmaking losowy podpięty w index.js — e2e dwóch
// klientów WS: dopasowanie tworzy pokój, brak dopasowania przy blokadzie,
// braku zgody i braku 18+ (konto bez weryfikacji / token invite).
// Serwer: AGE_PROVIDER=mock (konta), AGE_VERIFICATION_PROVIDER=invite
// (tokeny etap 1 działają w AUTH, ale nie otwierają losowania), bez dev.
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import test from "node:test";
import { signSession } from "../src/auth.js";
import { decodeMessage } from "../src/protocol.js";

const SECRET = "matchmaking-e2e-secret-at-least-32-chars";
const PORT = 18133;
let seq = 0;
const idem = () => `m${++seq}`;

function startServer() {
  return spawn(process.execPath, ["src/index.js"], {
    cwd: new URL("..", import.meta.url).pathname,
    env: {
      ...process.env,
      PORT: String(PORT),
      SESSION_SECRET: SECRET,
      AGE_VERIFICATION_PROVIDER: "invite",
      AGE_PROVIDER: "mock",
      ALLOW_DEV_AUTH: "0",
      NODE_ENV: "test",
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
    } catch { /* serwer jeszcze nie słucha */ }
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
                  setTimeout(() => rej(new Error("timeout")), 3000)),
              ]),
        close: () => ws.close(),
      }));
  });
}

const esc = (v) => String(v)
  .replaceAll("%", "%25").replaceAll("=", "%3D")
  .replaceAll("\n", "%0A").replaceAll("\r", "%0D");
const msg = (type, fields = {}, session) =>
  [`type=${type}`, "v=1", `idem=${idem()}`,
   ...(session ? [`session=${session}`] : []),
   ...Object.entries(fields).map(([k, v]) => `f.${k}=${esc(v)}`), ""].join("\n");
const fields = (text) => decodeMessage(text).fields;
const typeOf = (text) => decodeMessage(text).type;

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

let userSeq = 0;
/** Konto z weryfikacją 18+ (mock) + zalogowane gniazdo WS. */
async function verifiedClient() {
  userSeq++;
  const registered = await post("/auth/register", {
    email: `gracz${userSeq}@example.com`,
    password: `dlugie-haslo-gracza-${userSeq}`,
  });
  assert.equal(registered.status, 201);
  const aged = await post(
    "/auth/age/verify", { proof: "mock-adult" }, registered.json.token);
  assert.equal(aged.status, 200);
  const client = await connect();
  client.send(msg("AUTH", { token: aged.json.token }));
  assert.equal(typeOf(await client.next()), "AGE_VERIFIED");
  return { client, accountId: registered.json.account.id };
}

const queueJoin = (client, overrides = {}) =>
  client.send(msg("QUEUE_JOIN", {
    game: "poker",
    audience: "COUPLE",
    gender: "FEMALE",
    genderPreference: "OPPOSITE_GENDER",
    consentRandom: "1",
    ...overrides,
  }));

/** Brak MATCH_FOUND: następna odpowiedź na PING to PONG. */
async function assertNoMatch(client) {
  client.send(msg("PING"));
  assert.equal(typeOf(await client.next()), "PONG");
}

test("e2e matchmaking: dopasowanie, blokada, zgoda, 18+, filtry", async () => {
  const server = startServer();
  const clients = [];
  try {
    const health = await waitHealth();
    assert.match(health, /^matchmaking=ready$/m);
    const open = async () => {
      const entry = await verifiedClient();
      clients.push(entry.client);
      return entry;
    };

    // 1) Dopasowanie: ten sam game/audience, zgodna preferencja.
    const anna = await open();
    const bartek = await open();
    queueJoin(anna.client);
    const waiting = fields(await anna.client.next());
    assert.equal(waiting.status, "waiting");
    assert.equal(waiting.game, "poker");
    queueJoin(bartek.client, { gender: "MALE" });
    const matchB = decodeMessage(await bartek.client.next());
    assert.equal(matchB.type, "MATCH_FOUND");
    assert.equal(matchB.fields.partner, anna.accountId);
    assert.equal(matchB.fields.player, bartek.accountId);
    assert.match(matchB.fields.room, /^match-/);
    const matchA = decodeMessage(await anna.client.next());
    assert.equal(matchA.type, "MATCH_FOUND");
    assert.equal(matchA.fields.room, matchB.fields.room);
    assert.equal(matchA.fields.partner, bartek.accountId);
    // Po MATCH_FOUND obie strony dostają snapshot stanu pokoju.
    assert.equal(typeOf(await anna.client.next()), "GAME_STATE");
    assert.equal(typeOf(await bartek.client.next()), "GAME_STATE");
    // Potwierdzenie ROOM_JOIN tym samym kodem pokoju + czat w pokoju.
    anna.client.send(msg("ROOM_JOIN", { game: "poker" }, matchA.fields.room));
    const joined = fields(await anna.client.next());
    assert.equal(joined.status, "joined");
    assert.equal(joined.players, "2");
    assert.equal(typeOf(await bartek.client.next()), "GAME_STATE");
    anna.client.send(msg("CHAT_TEXT", { text: "czesc" }, matchA.fields.room));
    assert.equal(fields(await bartek.client.next()).text, "czesc");
    anna.client.close();
    bartek.client.close();
    await new Promise((r) => setTimeout(r, 100));

    // 2) Blokada: celina blokuje darka przed kolejką — brak dopasowania.
    const celina = await open();
    const darek = await open();
    celina.client.send(msg("BLOCK", { blocked: darek.accountId }));
    assert.equal(fields(await celina.client.next()).status, "blocked");
    queueJoin(celina.client);
    assert.equal(fields(await celina.client.next()).status, "waiting");
    queueJoin(darek.client, { gender: "MALE" });
    assert.equal(fields(await darek.client.next()).status, "waiting");
    await assertNoMatch(celina.client);
    // Blokada w trakcie czekania też działa (ewa czeka, franek blokuje).
    celina.client.send(msg("QUEUE_LEAVE"));
    assert.equal(fields(await celina.client.next()).status, "left");
    darek.client.send(msg("QUEUE_LEAVE"));
    assert.equal(fields(await darek.client.next()).status, "left");

    // 3) Brak zgody: losowanie i grupa wymagają jawnej zgody.
    const ewa = await open();
    queueJoin(ewa.client, { consentRandom: "0" });
    assert.equal(fields(await ewa.client.next()).code, "CONSENT_REQUIRED");
    queueJoin(ewa.client, { audience: "GROUP_SWINGERS", desiredPlayers: "4" });
    assert.equal(fields(await ewa.client.next()).code, "CONSENT_REQUIRED");
    // Klient nie deklaruje wieku sam.
    queueJoin(ewa.client, { ageVerified: "1" });
    assert.equal(fields(await ewa.client.next()).code, "VALIDATION");
    // Grupa ze zgodami obu stron dopasowuje, pokój ma pojemność grupy.
    queueJoin(ewa.client, {
      audience: "GROUP_SWINGERS", desiredPlayers: "4", consentGroup: "1",
    });
    assert.equal(fields(await ewa.client.next()).status, "waiting");
    const franek = await open();
    queueJoin(franek.client, {
      gender: "MALE",
      audience: "GROUP_SWINGERS",
      desiredPlayers: "3",
      consentGroup: "1",
    });
    const groupMatch = decodeMessage(await franek.client.next());
    assert.equal(groupMatch.type, "MATCH_FOUND");
    assert.equal(groupMatch.fields.audience, "GROUP_SWINGERS");
    assert.equal(groupMatch.fields.maxPlayers, "4");
    assert.equal(typeOf(await ewa.client.next()), "MATCH_FOUND");
    await ewa.client.next(); // GAME_STATE
    await franek.client.next(); // GAME_STATE
    ewa.client.close();
    franek.client.close();
    await new Promise((r) => setTimeout(r, 100));

    // 4) 18+ fail-closed: token invite przechodzi AUTH, nie kolejkę;
    // konto bez weryfikacji wieku nie przechodzi nawet AUTH.
    const invite = await connect();
    clients.push(invite);
    invite.send(msg("AUTH", {
      token: signSession("zaproszony-1", SECRET, 3600, Date.now(), {
        ageVerified: true,
        authMethod: "invite",
      }),
    }));
    assert.equal(typeOf(await invite.next()), "AGE_VERIFIED");
    queueJoin(invite, { gender: "MALE" });
    assert.equal(fields(await invite.next()).code, "AGE_NOT_VERIFIED");
    invite.close();

    userSeq++;
    const unverified = await post("/auth/register", {
      email: `gracz${userSeq}@example.com`,
      password: `dlugie-haslo-gracza-${userSeq}`,
    });
    const noAge = await connect();
    clients.push(noAge);
    noAge.send(msg("AUTH", { token: unverified.json.token }));
    assert.equal(fields(await noAge.next()).code, "AGE_NOT_VERIFIED");
    queueJoin(noAge);
    assert.equal(fields(await noAge.next()).code, "UNAUTHENTICATED");
    noAge.close();

    // 5) Filtry: inna gra i niezgodna preferencja = czekanie, FIFO zgodnych.
    const gosia = await open();
    const henryk = await open();
    const irena = await open();
    queueJoin(gosia.client); // poker, FEMALE, OPPOSITE
    assert.equal(fields(await gosia.client.next()).status, "waiting");
    queueJoin(henryk.client, { game: "makao", gender: "MALE" });
    assert.equal(fields(await henryk.client.next()).status, "waiting");
    await assertNoMatch(gosia.client);
    queueJoin(irena.client); // poker, FEMALE, OPPOSITE — niezgodna z gosią
    assert.equal(fields(await irena.client.next()).status, "waiting");
    await assertNoMatch(gosia.client);
    henryk.client.send(msg("QUEUE_LEAVE"));
    assert.equal(fields(await henryk.client.next()).status, "left");
    queueJoin(henryk.client, { gender: "MALE" }); // poker MALE -> gosia (FIFO)
    const fifoMatch = decodeMessage(await henryk.client.next());
    assert.equal(fifoMatch.type, "MATCH_FOUND");
    assert.equal(fifoMatch.fields.partner, gosia.accountId);
    assert.equal(typeOf(await gosia.client.next()), "MATCH_FOUND");
    await gosia.client.next();
    await henryk.client.next();
    await assertNoMatch(irena.client); // irena nadal czeka
    irena.client.send(msg("QUEUE_LEAVE"));
    assert.equal(fields(await irena.client.next()).status, "left");
  } finally {
    for (const client of clients) client.close();
    server.kill();
  }
});
