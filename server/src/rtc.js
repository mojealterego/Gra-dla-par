// Punkt 107: sygnalizacja WebRTC — konfiguracja ICE z env i limity
// pól sygnalizacyjnych. Sam relay (tylko w pokoju, tylko przy aktywnej
// zgodzie CAMERA_CONSENT obu stron) jest w src/index.js, stan zgód
// w src/rooms.js. Serwer nie widzi mediów: przekazuje tylko SDP/ICE
// między graczami pokoju, strumień idzie peer-to-peer (albo przez TURN
// operatora, jeśli skonfigurowany).
//
// Punkt 132: poświadczenia TURN są EFEMERYCZNE (TURN REST API, coturn
// use-auth-secret + static-auth-secret, patrz deploy/coturn.conf.example),
// zamiast statycznych TURN_USERNAME/TURN_CREDENTIAL wspólnych dla
// wszystkich zalogowanych (wyciek = TURN otwarty do rotacji hasła):
//   username   = "<expiryUnix>:<userId>"
//   credential = base64(HMAC-SHA1(TURN_SECRET, username))
// coturn weryfikuje HMAC tym samym sekretem i odrzuca po expiry.
// Sekret tylko z env backendu, nigdy w APK/health/logach; poświadczenie
// dostaje tylko zalogowany klient w RTC_CONFIG i tylko dla własnego id.
//
// Env:
//   STUN_URLS — lista po przecinku, domyślnie publiczny STUN Google.
//   TURN_URL — lista turn:/turns: po przecinku (coturn operatora).
//   TURN_SECRET — static-auth-secret coturna (min. 16 znaków; krótszy
//     albo brak = TURN nie jest ogłaszany wcale, fail-closed).
//   TURN_TTL_SECONDS — ważność poświadczenia (domyślnie 3600,
//     przycinane do 60..86400).
// Dawne TURN_USERNAME/TURN_CREDENTIAL nie są już czytane.
import { createHmac, timingSafeEqual } from "node:crypto";

export const DEFAULT_STUN_URLS = ["stun:stun.l.google.com:19302"];
export const MAX_SDP_CHARS = 8000;
export const MAX_ICE_CANDIDATE_CHARS = 1024;
export const TURN_DEFAULT_TTL_SECONDS = 3600;
export const TURN_MIN_SECRET_CHARS = 16;

// Punkt 128: URL ICE bez osadzonych poświadczeń (user:pass@host) —
// TURN credential idzie wyłącznie osobnymi polami username/credential.
const ICE_URL = /^(stun|stuns|turn|turns):[^\s@]+$/;

const parseUrls = (raw) =>
  (raw ?? "")
    .split(",")
    .map((u) => u.trim())
    .filter((u) => ICE_URL.test(u) && u.length <= 256);

const turnUrlsFromEnv = (env) =>
  parseUrls(env.TURN_URL).filter((u) => u.startsWith("turn"));

const turnSecretFromEnv = (env) => {
  const secret = String(env.TURN_SECRET ?? "");
  return secret.length >= TURN_MIN_SECRET_CHARS && secret.length <= 512
    ? secret
    : "";
};

export function turnTtlSeconds(env = process.env) {
  const n = Math.floor(Number(env.TURN_TTL_SECONDS));
  return Number.isFinite(n)
    ? Math.min(86_400, Math.max(60, n))
    : TURN_DEFAULT_TTL_SECONDS;
}

/** Czy TURN da się ogłosić (URL + sekret); bez ujawniania sekretu. */
export function turnConfigured(env = process.env) {
  return turnUrlsFromEnv(env).length > 0 && turnSecretFromEnv(env) !== "";
}

/**
 * Efemeryczne poświadczenie TURN dla zalogowanego użytkownika.
 * Zwraca { username, credential, expiresAt } (expiresAt = unix s)
 * albo null, gdy sekret/userId/TTL nie pozwalają (fail-closed).
 */
export function ephemeralTurnCredentials({
  secret,
  userId,
  ttlSeconds = TURN_DEFAULT_TTL_SECONDS,
  now = Date.now(),
} = {}) {
  if (typeof secret !== "string" || secret.length < TURN_MIN_SECRET_CHARS ||
      secret.length > 512) {
    return null;
  }
  // userId trafia do username po dwukropku — bez znaków, które rozbiłyby
  // format "<expiry>:<userId>" albo logi coturna.
  if (typeof userId !== "string" || userId.length < 1 || userId.length > 64 ||
      /[:\s\u0000-\u001f\u007f]/.test(userId)) {
    return null;
  }
  const ttl = Math.floor(Number(ttlSeconds));
  if (!Number.isFinite(ttl)) return null;
  const clampedTtl = Math.min(86_400, Math.max(60, ttl));
  const expiresAt = Math.floor(now / 1000) + clampedTtl;
  const username = `${expiresAt}:${userId}`;
  const credential = createHmac("sha1", secret)
    .update(username)
    .digest("base64");
  return { username, credential, expiresAt };
}

/**
 * Weryfikacja jak w coturn (use-auth-secret): HMAC-SHA1 z sekretu
 * i expiry z username. Do testów i diagnostyki; produkcyjnie weryfikuje
 * coturn. Zły sekret / po terminie / zły format = false.
 */
export function verifyTurnCredential({
  secret,
  username,
  credential,
  now = Date.now(),
} = {}) {
  if (typeof secret !== "string" || secret.length < TURN_MIN_SECRET_CHARS) {
    return false;
  }
  if (typeof username !== "string" || typeof credential !== "string") {
    return false;
  }
  const match = /^(\d{1,12}):([^:\s]{1,64})$/.exec(username);
  if (!match) return false;
  if (Number(match[1]) <= Math.floor(now / 1000)) return false;
  const expected = createHmac("sha1", secret).update(username).digest("base64");
  const a = Buffer.from(credential);
  const b = Buffer.from(expected);
  return a.length === b.length && timingSafeEqual(a, b);
}

/**
 * Lista ICE w formacie RTCIceServer[] (JSON w f.iceServers odpowiedzi
 * RTC_CONFIG). TURN tylko przy komplecie TURN_URL+TURN_SECRET i tylko
 * dla zalogowanego userId (bez userId zwracamy sam STUN — poświadczenia
 * nie wyciekają do niezalogowanych ani do health).
 */
export function iceServersFromEnv(env = process.env, { userId = null, now = Date.now() } = {}) {
  const stun = parseUrls(env.STUN_URLS);
  const servers = [{ urls: stun.length ? stun : [...DEFAULT_STUN_URLS] }];
  const turnUrls = turnUrlsFromEnv(env);
  if (turnUrls.length && userId) {
    const ephemeral = ephemeralTurnCredentials({
      secret: turnSecretFromEnv(env),
      userId,
      ttlSeconds: turnTtlSeconds(env),
      now,
    });
    if (ephemeral) {
      servers.push({
        urls: turnUrls,
        username: ephemeral.username,
        credential: ephemeral.credential,
      });
    }
  }
  return servers;
}

// Dozwolone pola sygnalizacji; f.to = odbiorca w pokoju.
const RTC_FIELDS = new Set(["to", "sdp", "candidate", "sdpMid", "sdpMLineIndex"]);

/**
 * Waliduje pola RTC_OFFER/RTC_ANSWER/RTC_ICE.
 * Zwraca { ok: true } albo { ok: false, code }.
 */
export function validateRtcFields(type, fields) {
  const fail = (code) => ({ ok: false, code });
  for (const key of Object.keys(fields)) {
    if (!RTC_FIELDS.has(key)) return fail("UNKNOWN_FIELD");
  }
  if (!fields.to || fields.to.length > 64 || /[\n\r=]/.test(fields.to)) {
    return fail("VALIDATION");
  }
  if (type === "RTC_OFFER" || type === "RTC_ANSWER") {
    if (!fields.sdp || fields.sdp.length > MAX_SDP_CHARS) return fail("VALIDATION");
    if (fields.candidate !== undefined) return fail("VALIDATION");
  }
  if (type === "RTC_ICE") {
    if (!fields.candidate || fields.candidate.length > MAX_ICE_CANDIDATE_CHARS) {
      return fail("VALIDATION");
    }
    if (fields.sdp !== undefined) return fail("VALIDATION");
    if (fields.sdpMid !== undefined && fields.sdpMid.length > 64) return fail("VALIDATION");
    if (fields.sdpMLineIndex !== undefined &&
        !/^\d{1,3}$/.test(fields.sdpMLineIndex)) {
      return fail("VALIDATION");
    }
  }
  return { ok: true };
}
