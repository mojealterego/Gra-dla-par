// Punkt 138: UNBLOCK end-to-end. Odblokowanie wyłącznie własnej
// blokady, tylko po AUTH, audyt bez treści czatu, egzekwowanie w
// matchmakingu i relayu czatu po odblokowaniu, lista własnych blokad,
// trwałość blokad w bazie (MemoryDb + migracja 006 dla Postgresa).
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import test from "node:test";
import { MIGRATIONS, MemoryDb } from "../src/db.js";
import { Moderation } from "../src/moderation.js";
import { decodeMessage, MESSAGE_TYPES } from "../src/protocol.js";

const SECRET = "unblock138-secret-at-least-32-characters";
const PORT = 18138;
let seq = 0;
const idem = () => `u${++seq}`;

test("138 jednostkowo: unblock tylko własnej, audyt, trwałość, migracja", async () => {
  assert.ok(MESSAGE_TYPES.has("UNBLOCK"));
  assert.ok(MESSAGE_TYPES.has("BLOCK_LIST"));
  const sql = MIGRATIONS.map((m) => m.sql).join("\n");
  assert.match(sql, /CREATE TABLE IF NOT EXISTS player_blocks/);
  assert.ok(MIGRATIONS.some((m) => m.id === "006_player_blocks"));

  const db = new MemoryDb();
  const moderation = new Moderation(90, { db });
  assert.equal(moderation.block("anna", "bartek"), true);
  assert.equal(moderation.block("anna", "bartek"), false); // idempotentnie
  moderation.block("bartek", "anna"); // blokada w drugą stronę
  await moderation.persistBlocks();
  assert.deepEqual(moderation.blockedList("anna"), ["bartek"]);
  assert.deepEqual(
    (await db.listPlayerBlocks()).map((b) => `${b.blockerId}>${b.blockedId}`).sort(),
    ["anna>bartek", "bartek>anna"]);

  // Cudza blokada niedostępna: celina nie zdejmie blokady anny.
  assert.equal(await moderation.unblock("celina", "bartek"), false);
  assert.equal(moderation.isBlocked("anna", "bartek"), true);
  // Własna blokada zdjęta; przeciwna zostaje.
  assert.equal(await moderation.unblock("anna", "bartek"), true);
  assert.equal(moderation.isBlocked("anna", "bartek"), false);
  assert.equal(moderation.isBlocked("bartek", "anna"), true);
  assert.equal(await moderation.unblock("anna", "bartek"), false);
  assert.deepEqual(moderation.blockedList("anna"), []);

  // Audyt bez treści czatu: tylko aktor/akcja/cel.
  await moderation.auditBlockAction("block", "anna", "bartek");
  await moderation.auditBlockAction("unblock", "anna", "bartek");
  const audit = await db.listAudit();
  assert.deepEqual(audit.map((a) => a.action), ["unblock", "block"]);
  assert.ok(audit.every((a) => a.actorId === "anna" &&
    a.targetAccountId === "bartek" && a.reportId === null));

  // Hydratacja po restarcie: nowa Moderation na tej samej bazie.
  const restarted = new Moderation(90, { db });
  assert.equal(await restarted.hydrateBlocks(), 1);
  assert.equal(restarted.isBlocked("bartek", "anna"), true);
  // Usunięcie konta czyści blokady w obie strony, też w bazie.
  restarted.forgetAccount("anna");
  await restarted.persistBlocks();
  assert.deepEqual(await db.listPlayerBlocks(), []);
});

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
async function verifiedClient() {
  userSeq++;
  const registered = await post("/auth/register", {
    email: `unblock${userSeq}@example.com`,
    password: "haslo-testowe-138",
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

const queueJoin = (client, gender) =>
  client.send(msg("QUEUE_JOIN", {
    game: "poker",
    audience: "COUPLE",
    gender,
    genderPreference: "OPPOSITE_GENDER",
    consentRandom: "1",
  }));

test("138 e2e: block→brak dopasowania, unblock→dopasowanie, cudza blokada, brak AUTH, relay", async () => {
  const server = startServer();
  const clients = [];
  try {
    await waitHealth();
    const open = async () => {
      const entry = await verifiedClient();
      clients.push(entry.client);
      return entry;
    };

    // Brak autoryzacji: UNBLOCK/BLOCK_LIST bez AUTH = UNAUTHENTICATED.
    const anon = await connect();
    clients.push(anon);
    anon.send(msg("UNBLOCK", { unblocked: "ktokolwiek" }));
    assert.equal(fields(await anon.next()).code, "UNAUTHENTICATED");
    anon.send(msg("BLOCK_LIST"));
    assert.equal(fields(await anon.next()).code, "UNAUTHENTICATED");
    anon.close();

    const anna = await open();
    const bartek = await open();
    const celina = await open();

    // Walidacja: własny id i puste pole odrzucone.
    anna.client.send(msg("UNBLOCK", { unblocked: anna.accountId }));
    assert.equal(fields(await anna.client.next()).code, "VALIDATION");
    anna.client.send(msg("UNBLOCK", {}));
    assert.equal(fields(await anna.client.next()).code, "VALIDATION");

    // BLOCK + lista własnych blokad (tylko własne).
    anna.client.send(msg("BLOCK", { blocked: bartek.accountId }));
    const blocked = fields(await anna.client.next());
    assert.equal(blocked.status, "blocked");
    assert.deepEqual(JSON.parse(blocked.blockedIds), [bartek.accountId]);
    anna.client.send(msg("BLOCK_LIST"));
    const list = fields(await anna.client.next());
    assert.equal(list.count, "1");
    assert.deepEqual(JSON.parse(list.blockedIds), [bartek.accountId]);
    bartek.client.send(msg("BLOCK_LIST"));
    assert.equal(fields(await bartek.client.next()).count, "0");

    // Cudza blokada niedostępna: celina "odblokowuje" bartka — blokada
    // anny zostaje (wasBlocked=0, lista anny bez zmian).
    celina.client.send(msg("UNBLOCK", { unblocked: bartek.accountId }));
    const foreign = fields(await celina.client.next());
    assert.equal(foreign.status, "unblocked");
    assert.equal(foreign.wasBlocked, "0");
    anna.client.send(msg("BLOCK_LIST"));
    assert.deepEqual(
      JSON.parse(fields(await anna.client.next()).blockedIds),
      [bartek.accountId]);

    // Block→brak dopasowania w kolejce.
    queueJoin(anna.client, "FEMALE");
    assert.equal(fields(await anna.client.next()).status, "waiting");
    queueJoin(bartek.client, "MALE");
    assert.equal(fields(await bartek.client.next()).status, "waiting");
    anna.client.send(msg("PING"));
    assert.equal(typeOf(await anna.client.next()), "PONG");

    // UNBLOCK w trakcie czekania: bilet odświeżony, ponowny QUEUE_JOIN
    // bartka dopasowuje parę.
    anna.client.send(msg("UNBLOCK", { unblocked: bartek.accountId }));
    const unblocked = fields(await anna.client.next());
    assert.equal(unblocked.status, "unblocked");
    assert.equal(unblocked.wasBlocked, "1");
    assert.deepEqual(JSON.parse(unblocked.blockedIds), []);
    queueJoin(bartek.client, "MALE");
    const matchB = decodeMessage(await bartek.client.next());
    assert.equal(matchB.type, "MATCH_FOUND");
    assert.equal(matchB.fields.partner, anna.accountId);
    const matchA = decodeMessage(await anna.client.next());
    assert.equal(matchA.type, "MATCH_FOUND");
    assert.equal(matchA.fields.room, matchB.fields.room);
    assert.equal(typeOf(await anna.client.next()), "GAME_STATE");
    assert.equal(typeOf(await bartek.client.next()), "GAME_STATE");
    const room = matchA.fields.room;

    // Relay po odblokowaniu działa; ponowny BLOCK w pokoju go zatrzymuje;
    // UNBLOCK przywraca relay (egzekwowanie bieżącego stanu).
    anna.client.send(msg("CHAT_TEXT", { text: "czesc po odblokowaniu" }, room));
    assert.equal(fields(await bartek.client.next()).text, "czesc po odblokowaniu");
    anna.client.send(msg("BLOCK", { blocked: bartek.accountId }));
    assert.equal(fields(await anna.client.next()).status, "blocked");
    anna.client.send(msg("CHAT_TEXT", { text: "nie przejdzie" }, room));
    assert.equal(fields(await anna.client.next()).code, "BLOCKED");
    anna.client.send(msg("UNBLOCK", { unblocked: bartek.accountId }));
    assert.equal(fields(await anna.client.next()).wasBlocked, "1");
    anna.client.send(msg("CHAT_TEXT", { text: "znowu dziala" }, room));
    assert.equal(fields(await bartek.client.next()).text, "znowu dziala");

    // Idempotentny UNBLOCK bez blokady: status ok, wasBlocked=0.
    anna.client.send(msg("UNBLOCK", { unblocked: bartek.accountId }));
    assert.equal(fields(await anna.client.next()).wasBlocked, "0");
  } finally {
    for (const client of clients) client.close();
    server.kill();
  }
});
