// Punkt 145 — konfiguracja reklam AdMob po stronie serwera.
//
// Prawdziwe ID reklam żyją w aplikacji Android (manifestPlaceholders
// z właściwości Gradle właściciela, punkt 144) — serwer ich nie
// wydaje klientowi i nie są sekretami. Rola serwera: walidacja
// fail-closed konfiguracji z env backendu (ADMOB_*), żeby właściciel
// widział w /health (ads=admob|disabled) i GET /config/ads, czy
// wdrożenie ma komplet poprawnych ID, ten sam numer wydawcy i czy
// w produkcji nie ma testowych ID Google. ID nigdy nie trafiają
// do odpowiedzi ani logów (tylko status i kod powodu).
//
// Brak konfiguracji = ads=disabled (gra działa, reklamy wyłączone).
// Częściowa/błędna konfiguracja = też disabled + kod powodu w logu
// startowym (fail-closed, bez udawania aktywnych reklam).

const APP_ID_RE = /^ca-app-pub-(\d{16})~(\d{10})$/;
const UNIT_ID_RE = /^ca-app-pub-(\d{16})\/(\d{10})$/;

/** Numer wydawcy oficjalnych testowych ID Google. */
export const ADMOB_TEST_PUBLISHER = "3940256099942544";

const publisherOf = (id) =>
  APP_ID_RE.exec(id)?.[1] ?? UNIT_ID_RE.exec(id)?.[1] ?? null;

/**
 * Walidacja konfiguracji reklam z env.
 * Zwraca { enabled, mode: "admob"|"disabled", reason, placements }
 * reason: null przy poprawnej konfiguracji, inaczej stabilny kod.
 * W produkcji testowe ID Google są odrzucane; poza produkcją
 * komplet testowy jest dozwolony (mode admob, testIds=true).
 */
export function adsConfigFromEnv(env = process.env) {
  const production = env.NODE_ENV === "production";
  const appId = String(env.ADMOB_APP_ID ?? "").trim();
  const units = {
    banner: String(env.ADMOB_BANNER_UNIT_ID ?? "").trim(),
    interstitial: String(env.ADMOB_INTERSTITIAL_UNIT_ID ?? "").trim(),
    rewarded: String(env.ADMOB_REWARDED_UNIT_ID ?? "").trim(),
  };
  const placements = {
    banner: UNIT_ID_RE.test(units.banner),
    interstitial: UNIT_ID_RE.test(units.interstitial),
    rewarded: UNIT_ID_RE.test(units.rewarded),
  };
  const disabled = (reason) => ({
    enabled: false,
    mode: "disabled",
    reason,
    testIds: false,
    placements,
  });

  const anySet = appId !== "" || Object.values(units).some((u) => u !== "");
  if (!anySet) return disabled("ads_not_configured");
  if (!APP_ID_RE.test(appId)) return disabled("ads_app_id_invalid");
  if (Object.values(units).some((u) => !UNIT_ID_RE.test(u))) {
    return disabled("ads_unit_id_invalid");
  }
  const publisher = publisherOf(appId);
  if (Object.values(units).some((u) => publisherOf(u) !== publisher)) {
    return disabled("ads_publisher_mismatch");
  }
  const testIds = publisher === ADMOB_TEST_PUBLISHER;
  if (testIds && production) return disabled("ads_test_ids_in_production");
  return {
    enabled: true,
    mode: "admob",
    reason: null,
    testIds,
    placements,
  };
}

/** Publiczny, bezpieczny opis konfiguracji (bez ID) dla /config/ads. */
export function adsPublicConfig(config) {
  return {
    adsEnabled: config.enabled,
    mode: config.mode,
    placements: config.placements,
  };
}
