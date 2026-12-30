// Serwerowa strona kontraktu z docs/API_CONTRACT.md (punkt 33):
// format linii klucz=wartość, te same typy i kody błędów co klient Kotlin.
// Punkt 138: UNBLOCK/BLOCK_LIST — odblokowanie wyłącznie własnej blokady
// i lista własnych blokad (docs/API_CONTRACT.md).
// Punkt 107: typy sygnalizacji WebRTC (RTC_OFFER/RTC_ANSWER/RTC_ICE/
// RTC_CONFIG) — dopisane do protokołu v1, bez zmiany istniejących typów.
export const PROTOCOL_VERSION = 1;
export const MAX_PAYLOAD_CHARS = 8000;
// Punkt 124 (audyt): limity struktury wiadomości — liczba pól, kształt
// kluczy i długość idem/session/sender; duplikat klucza = odrzucenie
// (wcześniej późniejsza linia cicho nadpisywała wcześniejszą).
export const MAX_FIELDS = 32;
export const MAX_IDEM_CHARS = 128;
const FIELD_KEY = /^[A-Za-z][A-Za-z0-9_]{0,31}$/;
const META_KEYS = new Set(["type", "v", "idem", "session", "sender"]);

export const MESSAGE_TYPES = new Set([
  "HELLO", "AUTH", "AGE_VERIFIED", "QUEUE_JOIN", "QUEUE_LEAVE", "MATCH_FOUND",
  "ROOM_CREATE", "ROOM_JOIN", "ROOM_LEAVE", "GAME_EVENT", "GAME_STATE",
  "CAMERA_CONSENT", "GADGET_COMMAND", "GADGET_STOP",
  "RTC_OFFER", "RTC_ANSWER", "RTC_ICE", "RTC_CONFIG",
  "CHAT_TEXT", "CHAT_VOICE_START", "CHAT_VOICE_END",
  "DATING_PROFILE", "DATING_MATCH", "DATING_ACCEPT",
  "BLOCK", "UNBLOCK", "BLOCK_LIST", "REPORT", "ERROR", "PING", "PONG",
]);

const unescapeValue = (value) => {
  let out = "";
  for (let i = 0; i < value.length; i++) {
    if (value[i] === "%") {
      const code = value.slice(i + 1, i + 3);
      if (code === "25") out += "%";
      else if (code === "0A") out += "\n";
      else if (code === "0D") out += "\r";
      else if (code === "3D") out += "=";
      else return null;
      i += 2;
    } else out += value[i];
  }
  return out;
};

/** Odwrotność unescapeValue: %, =, \n, \r nie rozbiją formatu linii. */
export function escapeValue(value) {
  return String(value)
    .replaceAll("%", "%25")
    .replaceAll("=", "%3D")
    .replaceAll("\n", "%0A")
    .replaceAll("\r", "%0D");
}

/**
 * Buduje wiadomość protokołu. Serwer zawsze koduje wiadomości od nowa
 * (relay też), więc sender jest uwierzytelnionym nadawcą, a nie tym, co
 * klient wpisał w polu sender, i wartości są poprawnie escapowane.
 */
export function encodeMessage(type, idempotencyKey, fields = {}, { session, sender } = {}) {
  const lines = [`type=${type}`, `v=${PROTOCOL_VERSION}`, `idem=${escapeValue(idempotencyKey)}`];
  if (session) lines.push(`session=${escapeValue(session)}`);
  if (sender) lines.push(`sender=${escapeValue(sender)}`);
  for (const [key, value] of Object.entries(fields)) {
    lines.push(`f.${key}=${escapeValue(value)}`);
  }
  return lines.join("\n") + "\n";
}

/** Zwraca {type, version, idempotencyKey, sessionId, senderId, fields} albo null. */
export function decodeMessage(text) {
  if (typeof text !== "string" || text.length > MAX_PAYLOAD_CHARS * 2) return null;
  const map = {};
  const fields = {};
  let fieldCount = 0;
  for (const line of text.split("\n").filter(Boolean)) {
    const idx = line.indexOf("=");
    if (idx <= 0) return null;
    const key = line.slice(0, idx);
    const value = unescapeValue(line.slice(idx + 1));
    if (value === null) return null;
    if (key.startsWith("f.")) {
      const fieldKey = key.slice(2);
      if (!FIELD_KEY.test(fieldKey)) return null;
      if (fieldKey in fields) return null;
      if (++fieldCount > MAX_FIELDS) return null;
      fields[fieldKey] = value;
    } else {
      if (!META_KEYS.has(key)) return null;
      if (key in map) return null;
      map[key] = value;
    }
  }
  if (!MESSAGE_TYPES.has(map.type)) return null;
  // Punkt 128: v tylko jako zapis calkowity ("1.0"/"01" odrzucane),
  // idem/session/sender bez znakow kontrolnych (te po %0A w wartosci).
  if (!/^(0|[1-9]\d{0,2})$/.test(map.v ?? "")) return null;
  const version = Number(map.v);
  const ctrl = /[\u0000-\u001f\u007f]/;
  if (!map.idem || map.idem.length > MAX_IDEM_CHARS || ctrl.test(map.idem)) return null;
  if ((map.session?.length ?? 0) > 256 || ctrl.test(map.session ?? "")) return null;
  if ((map.sender?.length ?? 0) > 128 || ctrl.test(map.sender ?? "")) return null;
  return {
    type: map.type,
    version,
    idempotencyKey: map.idem,
    sessionId: map.session ?? null,
    senderId: map.sender ?? null,
    fields,
  };
}

export function errorMessage(code, idempotencyKey = "err", extraFields = {}) {
  return encodeMessage("ERROR", idempotencyKey, { code, ...extraFields });
}
