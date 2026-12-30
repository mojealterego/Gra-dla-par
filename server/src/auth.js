// Auth etap 1: interfejs + stub. Prawdziwe konta i weryfikacja 18+
// (dostawca zewnętrzny, minimalizacja danych) to etap 2 z SERVER_ROADMAP.
// Stub świadomie NIE wpuszcza nikogo do online bez skonfigurowanego
// dostawcy weryfikacji wieku — fail-closed zamiast udawania bezpieczeństwa.
//
// Punkt 80: tryb deweloperski do testów lokalnych. Włącza się WYŁĄCZNIE
// jawnie (ALLOW_DEV_AUTH=1 przy AGE_VERIFICATION_PROVIDER=dev-local) i
// serwer odmawia startu z nim przy NODE_ENV=production (index.js).
// Domyślnie wyłączony; produkcja nadal fail-closed.
//
// Punkt 82: etap 1 hostingu (znani gracze). Dostawca "invite" wpuszcza
// wyłącznie token wydany przez właściciela skryptem scripts/issue-token.mjs
// po osobistym potwierdzeniu pełnoletności zaproszonej osoby (claim
// ageVerified + authMethod=invite w podpisanym tokenie). To NIE jest
// formalna weryfikacja 18+ i nie wolno na tym otwierać losowego parowania;
// do tego nadal potrzebny jest dostawca z punktu 81.
import { createHmac, timingSafeEqual } from "node:crypto";

export class AgeVerification {
  constructor(provider = "", devMode = false) {
    this.provider = provider;
    this.devMode = devMode === true && provider === "dev-local";
  }
  get configured() {
    return this.provider.trim().length > 0;
  }
  /** Zwraca { verified: boolean, reason?: string }. */
  async verify(_accountId, _proof, claims = null) {
    // Tylko lokalny tryb dev (testy e2e / własny serwer w LAN).
    if (this.devMode) return { verified: true, reason: "DEV_LOCAL" };
    // Punkt 82, etap 1: token zaproszenia wydany przez właściciela.
    if (this.provider === "invite") {
      const ok = claims?.ageVerified === true && claims?.authMethod === "invite";
      return ok
        ? { verified: true, reason: "INVITE_OWNER_CONFIRMED" }
        : { verified: false, reason: "AGE_NOT_VERIFIED" };
    }
    if (!this.configured) return { verified: false, reason: "AGE_NOT_VERIFIED" };
    // TODO etap 2: wywołanie dostawcy, zapis tylko statusu i daty, bez dokumentu.
    return { verified: false, reason: "AGE_NOT_VERIFIED" };
  }
}

export function signSession(accountId, secret, ttlSeconds = 3600, now = Date.now(), claims = {}) {
  const payload = Buffer.from(
    JSON.stringify({
      ...claims,
      sub: accountId,
      exp: Math.floor(now / 1000) + ttlSeconds,
    })
  ).toString("base64url");
  const sig = createHmac("sha256", secret).update(payload).digest("base64url");
  return `${payload}.${sig}`;
}

export function verifySession(token, secret, now = Date.now()) {
  return verifySessionClaims(token, secret, now)?.sub ?? null;
}

/** Punkt 82: pełny, zweryfikowany payload tokenu (albo null). */
export const MAX_TOKEN_CHARS = 4096;
// Punkt 128 (audyt): token kanoniczny (dokladnie payload.sig, base64url),
// limit dlugosci i typow claimow. Wczesniej "payload.sig.cokolwiek"
// tez przechodzil, a exp jako string/brak exp dawal token bez terminu.
export function verifySessionClaims(token, secret, now = Date.now()) {
  if (typeof token !== "string" || token.length > MAX_TOKEN_CHARS) return null;
  const parts = token.split(".");
  if (parts.length !== 2) return null;
  const [payload, sig] = parts;
  if (!/^[A-Za-z0-9_-]+$/.test(payload) || !/^[A-Za-z0-9_-]+$/.test(sig)) return null;
  const expected = createHmac("sha256", secret).update(payload).digest("base64url");
  const a = Buffer.from(sig);
  const b = Buffer.from(expected);
  if (a.length !== b.length || !timingSafeEqual(a, b)) return null;
  try {
    const data = JSON.parse(Buffer.from(payload, "base64url").toString("utf8"));
    const nowSec = Math.floor(now / 1000);
    if (!data || typeof data !== "object" || Array.isArray(data)) return null;
    if (typeof data.sub !== "string" || data.sub.length < 1 ||
        data.sub.length > 64 || /[\n\r=]/.test(data.sub)) return null;
    // exp obowiazkowy, calkowity, w przyszlosci i maks. rok do przodu
    // (invite maks. 90 dni, konto 7 dni — dluzszy token to blad wydania).
    if (!Number.isInteger(data.exp) || data.exp <= nowSec ||
        data.exp > nowSec + 366 * 24 * 3600) return null;
    if (data.sid !== undefined &&
        (typeof data.sid !== "string" || data.sid.length > 64)) return null;
    return data;
  } catch {
    return null;
  }
}
