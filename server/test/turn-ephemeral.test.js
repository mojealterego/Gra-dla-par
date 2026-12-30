// Punkt 132: efemeryczne poświadczenia TURN (HMAC-SHA1, TTL, coturn
// use-auth-secret) zamiast statycznych TURN_USERNAME/TURN_CREDENTIAL.
// Brak/krótki sekret albo brak zalogowanego = brak TURN (fail-closed).
import assert from "node:assert/strict";
import { createHmac } from "node:crypto";
import { readFileSync } from "node:fs";
import test from "node:test";
import {
  ephemeralTurnCredentials,
  iceServersFromEnv,
  turnConfigured,
  turnTtlSeconds,
  verifyTurnCredential,
} from "../src/rtc.js";

const SECRET = "sekret-turn-testowy-123456";
const NOW = 1_700_000_000_000;

test("username = expiry:userId, credential = base64 HMAC-SHA1 sekretu", () => {
  const cred = ephemeralTurnCredentials({
    secret: SECRET,
    userId: "acc-anna",
    ttlSeconds: 3600,
    now: NOW,
  });
  const expiry = Math.floor(NOW / 1000) + 3600;
  assert.equal(cred.username, `${expiry}:acc-anna`);
  assert.equal(cred.expiresAt, expiry);
  const expected = createHmac("sha1", SECRET)
    .update(cred.username)
    .digest("base64");
  assert.equal(cred.credential, expected);
  assert.ok(!cred.credential.includes(SECRET));
});

test("TTL przycinane do 60..86400, env TURN_TTL_SECONDS walidowane", () => {
  const short = ephemeralTurnCredentials({
    secret: SECRET, userId: "a", ttlSeconds: 5, now: NOW,
  });
  assert.equal(short.expiresAt, Math.floor(NOW / 1000) + 60);
  const long = ephemeralTurnCredentials({
    secret: SECRET, userId: "a", ttlSeconds: 999_999, now: NOW,
  });
  assert.equal(long.expiresAt, Math.floor(NOW / 1000) + 86_400);
  assert.equal(turnTtlSeconds({}), 3600);
  assert.equal(turnTtlSeconds({ TURN_TTL_SECONDS: "600" }), 600);
  assert.equal(turnTtlSeconds({ TURN_TTL_SECONDS: "nie-liczba" }), 3600);
  assert.equal(turnTtlSeconds({ TURN_TTL_SECONDS: "1" }), 60);
});

test("weryfikacja jak coturn: zły sekret / po TTL / zły format = false", () => {
  const cred = ephemeralTurnCredentials({
    secret: SECRET, userId: "acc-anna", ttlSeconds: 600, now: NOW,
  });
  assert.equal(verifyTurnCredential({
    secret: SECRET, username: cred.username,
    credential: cred.credential, now: NOW + 1000,
  }), true);
  assert.equal(verifyTurnCredential({
    secret: "inny-sekret-turn-123456", username: cred.username,
    credential: cred.credential, now: NOW,
  }), false);
  assert.equal(verifyTurnCredential({
    secret: SECRET, username: cred.username,
    credential: cred.credential, now: NOW + 601_000,
  }), false);
  // Podmiana userId w username unieważnia HMAC.
  assert.equal(verifyTurnCredential({
    secret: SECRET,
    username: cred.username.replace("acc-anna", "acc-bartek"),
    credential: cred.credential, now: NOW,
  }), false);
  for (const username of ["", "anna", "abc:anna", ":anna", "123:"]) {
    assert.equal(verifyTurnCredential({
      secret: SECRET, username, credential: cred.credential, now: NOW,
    }), false, username);
  }
});

test("fail-closed: brak/krótki sekret, brak userId, zły userId = brak TURN", () => {
  assert.equal(ephemeralTurnCredentials({ secret: "", userId: "a", now: NOW }), null);
  assert.equal(ephemeralTurnCredentials({ secret: "krotki", userId: "a", now: NOW }), null);
  assert.equal(ephemeralTurnCredentials({ secret: SECRET, userId: "", now: NOW }), null);
  assert.equal(ephemeralTurnCredentials({
    secret: SECRET, userId: "a:b", now: NOW,
  }), null);
  assert.equal(ephemeralTurnCredentials({
    secret: SECRET, userId: "a\nb", now: NOW,
  }), null);

  const env = { TURN_URL: "turn:t.example:3478", TURN_SECRET: SECRET };
  assert.equal(turnConfigured(env), true);
  assert.equal(turnConfigured({ TURN_URL: env.TURN_URL }), false);
  assert.equal(turnConfigured({ TURN_SECRET: SECRET }), false);
  assert.equal(turnConfigured({
    TURN_URL: env.TURN_URL, TURN_SECRET: "krotki",
  }), false);
  // Bez zalogowanego: sam STUN, sekret/poświadczenia nie wyciekają.
  const anon = iceServersFromEnv(env, { now: NOW });
  assert.equal(anon.length, 1);
  assert.ok(!JSON.stringify(anon).includes(SECRET));
  // Brak sekretu: zalogowany też dostaje sam STUN.
  assert.equal(iceServersFromEnv(
    { TURN_URL: env.TURN_URL }, { userId: "anna", now: NOW }
  ).length, 1);
  // Statyczne poświadczenia z dawnej konfiguracji nie działają.
  assert.equal(iceServersFromEnv({
    TURN_URL: env.TURN_URL,
    TURN_USERNAME: "u",
    TURN_CREDENTIAL: "p",
  }, { userId: "anna", now: NOW }).length, 1);
});

test("różni użytkownicy i różne expiry = różne poświadczenia", () => {
  const anna = ephemeralTurnCredentials({
    secret: SECRET, userId: "anna", ttlSeconds: 600, now: NOW,
  });
  const bartek = ephemeralTurnCredentials({
    secret: SECRET, userId: "bartek", ttlSeconds: 600, now: NOW,
  });
  const annaLater = ephemeralTurnCredentials({
    secret: SECRET, userId: "anna", ttlSeconds: 600, now: NOW + 60_000,
  });
  assert.notEqual(anna.credential, bartek.credential);
  assert.notEqual(anna.credential, annaLater.credential);
});

test("coturn config: use-auth-secret, bez statycznych kont i sekretów", () => {
  const conf = readFileSync(
    new URL("../deploy/coturn.conf.example", import.meta.url),
    "utf8"
  );
  assert.match(conf, /^use-auth-secret$/m);
  assert.match(conf, /^static-auth-secret=ZASTAP_/m);
  assert.match(conf, /^denied-peer-ip=169\.254\./m);
  assert.doesNotMatch(conf, /^user=/m);
});
