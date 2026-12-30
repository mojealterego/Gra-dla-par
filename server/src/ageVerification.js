// Punkt 118 — adapter weryfikacji 18+ (kontrakt dostawcy).
//
// Kontrakt: verify(accountId, proof) ->
//   { verified: boolean, method: string, expiresAt: number|null (ms) }
// `proof` to dowód od dostawcy (np. jednorazowy token/wynik jego flow) —
// wysyłamy go wyłącznie do dostawcy, nigdy nie logujemy ani nie zapisujemy.
// Zapisujemy tylko status, metodę i datę ważności (db.js age_verifications);
// żadnych dokumentów, zdjęć ani danych tożsamości.
//
// Tryby (fail-closed):
//  - provider: AGE_PROVIDER_URL + AGE_PROVIDER_API_KEY (generyczny HTTP),
//  - mock:     AGE_PROVIDER=mock, TYLKO poza produkcją (testy/dev),
//  - closed:   brak dostawcy albo mock w produkcji -> verified=false.
// Tokeny invite etap 1 (auth.js, AGE_VERIFICATION_PROVIDER=invite) działają
// bez zmian niezależnie od tego adaptera; adapter obsługuje konta (116).

export const AGE_MODES = ["provider", "mock", "closed"];

export class ClosedAgeAdapter {
  constructor(reason = "AGE_PROVIDER_NOT_CONFIGURED") {
    this.mode = "closed";
    this.reason = reason;
  }
  async verify() {
    return { verified: false, method: "none", expiresAt: null, reason: this.reason };
  }
}

/** Mock wyłącznie poza produkcją; proof "mock-adult" udaje pełnoletniego. */
export class MockAgeAdapter {
  constructor(now = () => Date.now()) {
    this.mode = "mock";
    this.now = now;
  }
  async verify(_accountId, proof) {
    if (proof === "mock-adult") {
      return {
        verified: true,
        method: "mock",
        expiresAt: this.now() + 365 * 24 * 3600_000,
      };
    }
    return { verified: false, method: "mock", expiresAt: null, reason: "AGE_NOT_VERIFIED" };
  }
}

/**
 * Generyczny adapter HTTP dostawcy. POST {accountId, proof} z nagłówkiem
 * Authorization: Bearer <AGE_PROVIDER_API_KEY>; oczekiwana odpowiedź JSON
 * {verified: boolean, method?: string, expiresAt?: string|number}.
 * Timeout i każdy błąd = verified=false (fail-closed), bez szczegółów
 * dostawcy w odpowiedzi do klienta.
 */
export class HttpAgeAdapter {
  constructor({ url, apiKey, timeoutMs = 5000, fetchImpl = fetch, now = () => Date.now() }) {
    this.mode = "provider";
    this.url = url;
    this.apiKey = apiKey;
    this.timeoutMs = timeoutMs;
    this.fetchImpl = fetchImpl;
    this.now = now;
  }
  async verify(accountId, proof) {
    const fail = (reason) => ({
      verified: false,
      method: "provider",
      expiresAt: null,
      reason,
    });
    if (typeof proof !== "string" || proof.length === 0 || proof.length > 4096) {
      return fail("AGE_PROOF_INVALID");
    }
    let response;
    try {
      response = await this.fetchImpl(this.url, {
        method: "POST",
        headers: {
          "content-type": "application/json",
          authorization: `Bearer ${this.apiKey}`,
        },
        body: JSON.stringify({ accountId, proof }),
        signal: AbortSignal.timeout(this.timeoutMs),
      });
    } catch {
      return fail("AGE_PROVIDER_UNREACHABLE");
    }
    if (!response.ok) return fail("AGE_PROVIDER_REJECTED");
    let body;
    try {
      body = await response.json();
    } catch {
      return fail("AGE_PROVIDER_BAD_RESPONSE");
    }
    if (body?.verified !== true) return fail("AGE_NOT_VERIFIED");
    const expiresAt =
      typeof body.expiresAt === "number"
        ? body.expiresAt
        : typeof body.expiresAt === "string"
          ? Date.parse(body.expiresAt)
          : NaN;
    // Punkt 128: ważność już miniona = brak weryfikacji; daleka przyszłość
    // przycięta do 5 lat (dostawca nie nadaje statusu "na zawsze").
    if (Number.isFinite(expiresAt) && expiresAt <= this.now()) {
      return fail("AGE_NOT_VERIFIED");
    }
    return {
      verified: true,
      method: String(body.method ?? "provider").replace(/[^\w .-]/g, "").slice(0, 64) || "provider",
      // Brak/niepoprawna ważność od dostawcy: domyślnie rok, nie "na zawsze".
      expiresAt: Number.isFinite(expiresAt)
        ? Math.min(expiresAt, this.now() + 5 * 365 * 24 * 3600_000)
        : this.now() + 365 * 24 * 3600_000,
    };
  }
}

/**
 * Wybór adaptera z env. Produkcja bez kompletu URL+klucz = closed
 * (mock w produkcji też closed — nigdy nie udajemy weryfikacji).
 */
export function createAgeAdapter(env = process.env, options = {}) {
  const production = env.NODE_ENV === "production";
  const url = (env.AGE_PROVIDER_URL ?? "").trim();
  const apiKey = (env.AGE_PROVIDER_API_KEY ?? "").trim();
  if (url && apiKey) {
    // Punkt 128: klucz API tylko po https (localhost do testów lokalnych),
    // także poza produkcją — http wysyłał klucz i proof otwartym tekstem.
    const localHttp = /^http:\/\/(localhost|127\.0\.0\.1)(:\d+)?(\/|$)/.test(url);
    if (!url.startsWith("https://") && !localHttp) {
      return new ClosedAgeAdapter("AGE_PROVIDER_URL_MUST_BE_HTTPS");
    }
    return new HttpAgeAdapter({
      url,
      apiKey,
      timeoutMs: Number(env.AGE_PROVIDER_TIMEOUT_MS ?? 5000) || 5000,
      ...options,
    });
  }
  if ((env.AGE_PROVIDER ?? "").trim() === "mock") {
    return production
      ? new ClosedAgeAdapter("AGE_MOCK_FORBIDDEN_IN_PRODUCTION")
      : new MockAgeAdapter(options.now);
  }
  return new ClosedAgeAdapter();
}

/**
 * Tryb do /health (age=mock|provider|closed). Tokeny invite etap 1 to
 * działająca ścieżka wejścia potwierdzona przez właściciela, więc przy
 * AGE_VERIFICATION_PROVIDER=invite raportujemy provider; formalny dostawca
 * z tego punktu ma pierwszeństwo, dev-local to mock.
 */
export function ageHealthMode(adapter, env = process.env) {
  if (adapter && adapter.mode !== "closed") return adapter.mode;
  if (env.AGE_VERIFICATION_PROVIDER === "invite") return "provider";
  if (env.AGE_VERIFICATION_PROVIDER === "dev-local") return "mock";
  return "closed";
}
