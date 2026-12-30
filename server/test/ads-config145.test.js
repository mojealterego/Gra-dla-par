// Punkt 145 — walidacja konfiguracji reklam AdMob z env (fail-closed):
// brak = disabled, komplet prawdziwy = admob, częściowy/błędny/inny
// wydawca = disabled z kodem, testowe ID Google w produkcji odrzucane,
// publiczny opis bez ID.
import assert from "node:assert/strict";
import test from "node:test";
import { adsConfigFromEnv, adsPublicConfig } from "../src/adsConfig.js";

const REAL = {
  ADMOB_APP_ID: "ca-app-pub-1234567890123456~1234567890",
  ADMOB_BANNER_UNIT_ID: "ca-app-pub-1234567890123456/1111111111",
  ADMOB_INTERSTITIAL_UNIT_ID: "ca-app-pub-1234567890123456/2222222222",
  ADMOB_REWARDED_UNIT_ID: "ca-app-pub-1234567890123456/3333333333",
};
const TEST_IDS = {
  ADMOB_APP_ID: "ca-app-pub-3940256099942544~3347511713",
  ADMOB_BANNER_UNIT_ID: "ca-app-pub-3940256099942544/6300978111",
  ADMOB_INTERSTITIAL_UNIT_ID: "ca-app-pub-3940256099942544/1033173712",
  ADMOB_REWARDED_UNIT_ID: "ca-app-pub-3940256099942544/5224354917",
};

test("brak konfiguracji = disabled, gra działa bez reklam", () => {
  const config = adsConfigFromEnv({});
  assert.equal(config.enabled, false);
  assert.equal(config.mode, "disabled");
  assert.equal(config.reason, "ads_not_configured");
});

test("komplet prawdziwych ID = admob", () => {
  const config = adsConfigFromEnv({ ...REAL, NODE_ENV: "production" });
  assert.equal(config.enabled, true);
  assert.equal(config.mode, "admob");
  assert.equal(config.reason, null);
  assert.equal(config.testIds, false);
  assert.deepEqual(config.placements, {
    banner: true,
    interstitial: true,
    rewarded: true,
  });
});

test("częściowa konfiguracja = disabled (fail-closed)", () => {
  const config = adsConfigFromEnv({
    ADMOB_APP_ID: REAL.ADMOB_APP_ID,
    ADMOB_BANNER_UNIT_ID: REAL.ADMOB_BANNER_UNIT_ID,
  });
  assert.equal(config.enabled, false);
  assert.equal(config.reason, "ads_unit_id_invalid");
  assert.equal(config.placements.banner, true);
  assert.equal(config.placements.rewarded, false);
});

test("błędny format App ID i zamienione ID odrzucane", () => {
  assert.equal(
    adsConfigFromEnv({ ...REAL, ADMOB_APP_ID: "ca-app-pub-123~456" }).reason,
    "ads_app_id_invalid"
  );
  // Jednostka w miejscu App ID (ukośnik zamiast tyldy).
  assert.equal(
    adsConfigFromEnv({ ...REAL, ADMOB_APP_ID: REAL.ADMOB_BANNER_UNIT_ID })
      .reason,
    "ads_app_id_invalid"
  );
});

test("inny wydawca jednostki niż App ID odrzucany", () => {
  const config = adsConfigFromEnv({
    ...REAL,
    ADMOB_REWARDED_UNIT_ID: "ca-app-pub-9999999999999999/3333333333",
  });
  assert.equal(config.enabled, false);
  assert.equal(config.reason, "ads_publisher_mismatch");
});

test("testowe ID Google: poza produkcją OK, w produkcji odrzucane", () => {
  const dev = adsConfigFromEnv({ ...TEST_IDS });
  assert.equal(dev.enabled, true);
  assert.equal(dev.testIds, true);
  const prod = adsConfigFromEnv({ ...TEST_IDS, NODE_ENV: "production" });
  assert.equal(prod.enabled, false);
  assert.equal(prod.mode, "disabled");
  assert.equal(prod.reason, "ads_test_ids_in_production");
});

test("publiczny opis nie zawiera ID", () => {
  const pub = adsPublicConfig(
    adsConfigFromEnv({ ...REAL, NODE_ENV: "production" })
  );
  assert.deepEqual(pub, {
    adsEnabled: true,
    mode: "admob",
    placements: { banner: true, interstitial: true, rewarded: true },
  });
  assert.equal(JSON.stringify(pub).includes("ca-app-pub"), false);
});
