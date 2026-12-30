// Logi strukturalne bez danych wrażliwych: nigdy treści czatu, zdjęć,
// tokenów ani dokładnej lokalizacji. Tylko zdarzenie + identyfikatory sesji.
// Punkt 124 (audyt): redakcja rekurencyjna i szersza lista kluczy —
// zagnieżdżone obiekty/tablice też nie mogą wynieść treści intymnych.
// Punkt 128 (audyt): dopasowanie klucza po segmentach (access_token,
// passwordHash, chatText też redagowane), czyszczenie wartości tekstowych
// (Bearer/e-mail w dowolnym polu), odporność na cykle/BigInt/głębokość —
// log() nigdy nie rzuca i nie wywraca handlera.
const SECRET_SEGMENTS = new Set([
  "token", "secret", "password", "passwd", "text", "photo", "email",
  "phone", "authorization", "prompt", "message", "content", "sdp",
  "candidate", "ice", "answer", "offer", "reply", "explanation",
  "note", "reason", "credential", "credentials", "apikey", "hash",
  "proof", "cookie", "chat",
]);

function isSecretKey(key) {
  const segments = String(key)
    .replace(/([a-z0-9])([A-Z])/g, "$1_$2")
    .toLowerCase()
    .split(/[^a-z0-9]+/)
    .filter(Boolean);
  // sessionId/roomId/accountId to identyfikatory, nie sekrety;
  // sessionSecret/sessionToken łapie segment secret/token.
  return segments.some((s) => SECRET_SEGMENTS.has(s));
}

const BEARER = /Bearer\s+[A-Za-z0-9._~+/=-]+/gi;
const EMAIL = /[\w.+-]+@[\w-]+\.[\w.]+/g;

function scrubString(value) {
  return value.replace(BEARER, "Bearer [redacted]").replace(EMAIL, "[redacted]");
}

export function redact(fields = {}, depth = 0, seen = new WeakSet()) {
  if (depth > 6) return "[truncated]";
  if (Array.isArray(fields)) {
    if (seen.has(fields)) return "[circular]";
    seen.add(fields);
    return fields.slice(0, 50).map((v) => redactValue(v, depth + 1, seen));
  }
  if (!fields || typeof fields !== "object") return redactValue(fields, depth, seen);
  if (seen.has(fields)) return "[circular]";
  seen.add(fields);
  const out = {};
  for (const [key, value] of Object.entries(fields).slice(0, 50)) {
    out[key] = isSecretKey(key) ? "[redacted]" : redactValue(value, depth + 1, seen);
  }
  return out;
}

function redactValue(value, depth = 0, seen = new WeakSet()) {
  if (typeof value === "string") return scrubString(value).slice(0, 500);
  if (typeof value === "bigint") return value.toString();
  if (value && typeof value === "object") return redact(value, depth, seen);
  if (typeof value === "function" || typeof value === "symbol") return "[omitted]";
  return value;
}

export function log(event, fields = {}) {
  try {
    const entry = { ts: new Date().toISOString(), event: String(event).slice(0, 64), ...redact(fields) };
    process.stdout.write(JSON.stringify(entry) + "\n");
  } catch {
    // Logowanie nigdy nie może wywrócić obsługi żądania.
    try { process.stdout.write('{"event":"log_failed"}\n'); } catch { /* cisza */ }
  }
}
