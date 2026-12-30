// Punkt 107: sygnalizacja WebRTC. Relay RTC_OFFER/RTC_ANSWER/RTC_ICE
// tylko w pokoju i tylko przy aktywnej zgodzie CAMERA_CONSENT obu stron;
// odwołanie zgody blokuje relay i powiadamia pokój. RTC_CONFIG zwraca
// ICE z env: STUN domyślnie publiczny, TURN tylko zalogowanemu i tylko
// efemerycznie z TURN_URL+TURN_SECRET (punkt 132, HMAC-SHA1).
import assert from "node:assert/strict";
import { spawn } from "node:child_process";
import test from "node:test";
import { signSession } from "../src/auth.js";
import { decodeMessage } from "../src/protocol.js";
import {
  iceServersFromEnv,
  validateRtcFields,
  verifyTurnCredential,
} from "../src/rtc.js";

const SECRET = "rtc-signaling-test-secret-at-least-32-chars";
const PORT = 18209;

function startServer(extraEnv = {}) {
  return spawn(process.execPath, ["src/index.js"], {
    cwd: new URL("..", import.meta.url).pathname,
    env: {
      ...process.env,
      PORT: String(PORT),
      SESSION_SECRET: SECRET,
      AGE_VERIFICATION_PROVIDER: "dev-local",
      ALLOW_DEV_AUTH: "1",
      ...extraEnv,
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
const msg = (type, idem, fields = {}, session) =>
  [`type=${type}`, "v=1", `idem=${idem}`,
   ...(session ? [`session=${session}`] : []),
   ...Object.entries(fields).map(([k, v]) => `f.${k}=${esc(v)}`), ""].join("\n");
const fields = (text) => decodeMessage(text).fields;

async function authAs(who) {
  const c = await connect();
  c.send(msg("AUTH", `auth-${who}`, { token: signSession(who, SECRET) }));
  assert.match(await c.next(), /type=AGE_VERIFIED/);
  return c;
}

test("unit: ICE z env — domyślny STUN, TURN efemeryczny tylko zalogowanemu", () => {
  assert.deepEqual(iceServersFromEnv({}),
    [{ urls: ["stun:stun.l.google.com:19302"] }]);
  assert.deepEqual(
    iceServersFromEnv({ STUN_URLS: "stun:a.example:3478, stun:b.example:3478" }),
    [{ urls: ["stun:a.example:3478", "stun:b.example:3478"] }]);
  const env = {
    TURN_URL: "turn:t.example:3478,turns:t.example:5349",
    TURN_SECRET: "sekret-turn-testowy-123456",
  };
  // Bez zalogowanego userId TURN nie jest ogłaszany (fail-closed).
  assert.equal(iceServersFromEnv(env).length, 1);
  // Dawne statyczne poświadczenia są ignorowane (punkt 132).
  assert.equal(iceServersFromEnv({
    TURN_URL: "turn:t.example:3478",
    TURN_USERNAME: "u", TURN_CREDENTIAL: "p",
  }, { userId: "anna" }).length, 1);
  const turn = iceServersFromEnv(env, { userId: "anna" })[1];
  assert.deepEqual(turn.urls, ["turn:t.example:3478", "turns:t.example:5349"]);
  assert.match(turn.username, /^\d+:anna$/);
  assert.equal(verifyTurnCredential({
    secret: env.TURN_SECRET,
    username: turn.username,
    credential: turn.credential,
  }), true);
  // Złe schematy URL są odfiltrowane.
  assert.deepEqual(iceServersFromEnv({ STUN_URLS: "http://zly.example" }),
    [{ urls: ["stun:stun.l.google.com:19302"] }]);
});

test("unit: limity pól sygnalizacji", () => {
  assert.equal(validateRtcFields("RTC_OFFER", { to: "b", sdp: "v=0" }).ok, true);
  assert.equal(validateRtcFields("RTC_OFFER", { to: "b", sdp: "x".repeat(8001) }).ok, false);
  assert.equal(validateRtcFields("RTC_OFFER", { sdp: "v=0" }).ok, false);
  assert.equal(validateRtcFields("RTC_ICE", { to: "b", candidate: "x".repeat(1025) }).ok, false);
  assert.equal(validateRtcFields("RTC_ICE",
    { to: "b", candidate: "candidate:1", sdpMLineIndex: "0" }).ok, true);
  assert.deepEqual(validateRtcFields("RTC_ICE", { to: "b", candidate: "c", hack: "1" }),
    { ok: false, code: "UNKNOWN_FIELD" });
});

test("e2e: RTC tylko ze zgodą obu stron, odwołanie blokuje, RTC_CONFIG z TURN", async () => {
  const server = startServer({
    TURN_URL: "turn:turn.example.pl:3478",
    TURN_SECRET: "sekret-turn-testowy-123456",
    TURN_TTL_SECONDS: "600",
  });
  try {
    const health = await waitHealth();
    assert.match(health, /^webrtc=signaling$/m);
    assert.match(health, /^turn=configured$/m);
    assert.doesNotMatch(health, /sekret-turn/);

    // RTC_CONFIG bez AUTH: brak poświadczeń TURN dla niezalogowanego.
    const anon = await connect();
    anon.send(msg("RTC_CONFIG", "cfg-0"));
    assert.equal(fields(await anon.next()).code, "UNAUTHENTICATED");
    anon.close();

    const a = await authAs("anna");
    const b = await authAs("bartek");
    // Zalogowany, jeszcze poza pokojem: konfiguracja ICE z TURN z env.
    a.send(msg("RTC_CONFIG", "cfg-1"));
    const config = fields(await a.next());
    assert.equal(config.turnConfigured, "1");
    const ice = JSON.parse(config.iceServers);
    assert.deepEqual(ice[0].urls, ["stun:stun.l.google.com:19302"]);
    assert.deepEqual(ice[1].urls, ["turn:turn.example.pl:3478"]);
    // Punkt 132: username "<expiry>:anna", credential = HMAC-SHA1 sekretu.
    assert.match(ice[1].username, /^\d+:anna$/);
    assert.equal(config.turnExpiresAt, ice[1].username.split(":")[0]);
    const ttlLeft = Number(config.turnExpiresAt) - Math.floor(Date.now() / 1000);
    assert.ok(ttlLeft > 540 && ttlLeft <= 600, `ttl=${ttlLeft}`);
    assert.equal(verifyTurnCredential({
      secret: "sekret-turn-testowy-123456",
      username: ice[1].username,
      credential: ice[1].credential,
    }), true);
    assert.ok(!JSON.stringify(ice).includes("sekret-turn"));

    a.send(msg("ROOM_JOIN", "join-a", { game: "poker" }, "pokoj-rtc"));
    const joinA = await a.next();
    assert.match(joinA, /f\.status=joined/);
    // Punkt 122: ROOM_JOIN zwraca własne id (negocjacja WebRTC klienta).
    assert.equal(fields(joinA).player, "anna");
    b.send(msg("ROOM_JOIN", "join-b", { game: "poker" }, "pokoj-rtc"));
    const joinB = await b.next();
    assert.match(joinB, /f\.status=joined/);
    assert.equal(fields(joinB).player, "bartek");
    assert.match(await a.next(), /type=GAME_STATE/);

    const sdp = "v=0\r\no=- 1 1 IN IP4 127.0.0.1\r\nm=video 9 UDP/TLS/RTP/SAVPF 96";
    // Bez zgód: offer zablokowany, bartek nic nie dostaje.
    a.send(msg("RTC_OFFER", "rtc-1", { to: "bartek", sdp }, "pokoj-rtc"));
    const blocked = fields(await a.next());
    assert.equal(blocked.code, "RTC_NO_CONSENT");
    assert.equal(blocked.selfConsent, "0");
    assert.equal(blocked.peerConsent, "0");
    b.send(msg("PING", "ping-1"));
    assert.match(await b.next(), /type=PONG/);

    // Zgoda tylko anny: powiadomienie do pokoju, relay nadal zablokowany.
    a.send(msg("CAMERA_CONSENT", "consent-a1", { granted: "1" }, "pokoj-rtc"));
    const consentA = fields(await a.next());
    assert.equal(consentA.player, "anna");
    assert.equal(consentA.granted, "1");
    assert.equal(fields(await b.next()).player, "anna");
    a.send(msg("RTC_OFFER", "rtc-2", { to: "bartek", sdp }, "pokoj-rtc"));
    const blocked2 = fields(await a.next());
    assert.equal(blocked2.code, "RTC_NO_CONSENT");
    assert.equal(blocked2.selfConsent, "1");
    assert.equal(blocked2.peerConsent, "0");

    // Zgoda bartka: offer/answer/ICE przechodzą, SDP bez zmian.
    b.send(msg("CAMERA_CONSENT", "consent-b1", { granted: "1" }, "pokoj-rtc"));
    assert.equal(fields(await b.next()).granted, "1");
    assert.equal(fields(await a.next()).player, "bartek");
    a.send(msg("RTC_OFFER", "rtc-3", { to: "bartek", sdp }, "pokoj-rtc"));
    const offer = decodeMessage(await b.next());
    assert.equal(offer.type, "RTC_OFFER");
    assert.equal(offer.senderId, "anna");
    assert.equal(offer.fields.sdp, sdp);
    b.send(msg("RTC_ANSWER", "rtc-4", { to: "anna", sdp }, "pokoj-rtc"));
    assert.equal(decodeMessage(await a.next()).type, "RTC_ANSWER");
    a.send(msg("RTC_ICE", "rtc-5",
      { to: "bartek", candidate: "candidate:1 1 udp 1 192.0.2.1 9 typ host", sdpMid: "0", sdpMLineIndex: "0" },
      "pokoj-rtc"));
    assert.equal(decodeMessage(await b.next()).type, "RTC_ICE");

    // Odbiorca spoza pokoju i nadmiarowe SDP: odrzucenia.
    a.send(msg("RTC_OFFER", "rtc-6", { to: "celina", sdp }, "pokoj-rtc"));
    assert.equal(fields(await a.next()).code, "RTC_PEER_NOT_FOUND");
    a.send(msg("RTC_OFFER", "rtc-7", { to: "bartek", sdp: "x".repeat(9000) }, "pokoj-rtc"));
    assert.equal(fields(await a.next()).code, "VALIDATION");

    // Odwołanie zgody bartka: powiadomienie do pokoju i blokada relayu.
    b.send(msg("CAMERA_CONSENT", "consent-b0", { granted: "0" }, "pokoj-rtc"));
    const revokedB = fields(await b.next());
    assert.equal(revokedB.player, "bartek");
    assert.equal(revokedB.granted, "0");
    assert.equal(fields(await a.next()).granted, "0");
    a.send(msg("RTC_OFFER", "rtc-8", { to: "bartek", sdp }, "pokoj-rtc"));
    const blocked3 = fields(await a.next());
    assert.equal(blocked3.code, "RTC_NO_CONSENT");
    assert.equal(blocked3.peerConsent, "0");
    b.send(msg("PING", "ping-2"));
    assert.match(await b.next(), /type=PONG/);

    // Ponowna zgoda odblokowuje (odwołanie to nie trwały ban).
    b.send(msg("CAMERA_CONSENT", "consent-b2", { granted: "1" }, "pokoj-rtc"));
    await b.next();
    await a.next();
    a.send(msg("RTC_OFFER", "rtc-9", { to: "bartek", sdp }, "pokoj-rtc"));
    assert.equal(decodeMessage(await b.next()).type, "RTC_OFFER");

    // Reconnect kasuje zgodę: po powrocie bartka relay znów zablokowany,
    // dopóki nie wyrazi zgody od nowa.
    b.close();
    await new Promise((r) => setTimeout(r, 150));
    const b2 = await authAs("bartek");
    b2.send(msg("ROOM_JOIN", "join-b2", { game: "poker" }, "pokoj-rtc"));
    assert.match(await b2.next(), /f\.status=joined/);
    assert.match(await a.next(), /type=GAME_STATE/);
    a.send(msg("RTC_OFFER", "rtc-11", { to: "bartek", sdp }, "pokoj-rtc"));
    const blocked4 = fields(await a.next());
    assert.equal(blocked4.code, "RTC_NO_CONSENT");
    assert.equal(blocked4.peerConsent, "0");
    b2.close();

    // Sygnalizacja poza pokojem: odrzucona mimo zalogowania.
    const c = await authAs("celina");
    c.send(msg("RTC_OFFER", "rtc-10", { to: "anna", sdp }, "pokoj-rtc"));
    assert.equal(fields(await c.next()).code, "NOT_IN_ROOM");
    a.close();
    b.close();
    c.close();
  } finally {
    server.kill();
  }
});
