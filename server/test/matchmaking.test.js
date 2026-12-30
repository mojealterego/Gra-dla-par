import assert from "node:assert/strict";
import test from "node:test";
import { filterChat } from "../src/chatFilter.js";
import { InviteCodes, MatchQueue, compatible } from "../src/matchmaking.js";
import { Moderation } from "../src/moderation.js";
import { AccountStore } from "../src/privacy.js";

const ticket = (overrides = {}) => ({
  playerId: "a",
  gameId: "poker",
  audience: "COUPLE",
  partnerKind: "RANDOM",
  gender: "FEMALE",
  genderPreference: "OPPOSITE_GENDER",
  ageVerified: true,
  consentRandom: true,
  consentGroup: true,
  blockedIds: new Set(),
  ...overrides,
});

test("random match respects game, gender preference and blocks", () => {
  const queue = new MatchQueue();
  assert.equal(queue.join(ticket()).matched, null);
  const partner = ticket({ playerId: "b", gender: "MALE" });
  assert.equal(queue.join(partner).matched.playerId, "a");
  assert.equal(queue.size, 0);
  assert.equal(compatible(ticket(), ticket({ playerId: "b", gender: "FEMALE" })), false);
  assert.equal(
    compatible(ticket({ blockedIds: new Set(["b"]) }), ticket({ playerId: "b", gender: "MALE" })),
    false
  );
});

test("queue rejects unverified age and missing consent", () => {
  const queue = new MatchQueue();
  assert.equal(queue.join(ticket({ ageVerified: false })).error, "AGE_NOT_VERIFIED");
  assert.equal(queue.join(ticket({ consentRandom: false })).error, "CONSENT_REQUIRED");
  assert.equal(queue.size, 0);
});

test("invite codes are single-use and expire", () => {
  const invites = new InviteCodes(1000);
  invites.create("KOD123", "host", "makao", 0);
  assert.deepEqual(invites.redeem("KOD123", "guest", 500), { hostId: "host", gameId: "makao" });
  assert.equal(invites.redeem("KOD123", "guest2", 600), null);
  invites.create("KOD999", "host", "makao", 0);
  assert.equal(invites.redeem("KOD999", "guest", 2000), null);
});

test("server chat filter blocks contacts like SafeChat", () => {
  assert.equal(filterChat("Kawa w sobotę o 11?").allowed, true);
  for (const [text, violation] of [
    ["zadzwoń 601 202 303", "PHONE"],
    ["pisz jan@poczta.pl", "EMAIL"],
    ["zobacz https://example.com", "LINK"],
    ["mój instagram to jan", "SOCIAL_MEDIA"],
    ["wyślij zdjęcie", "PHOTO_REQUEST"],
  ]) {
    const result = filterChat(text);
    assert.equal(result.allowed, false, text);
    assert.ok(result.violations.includes(violation), text);
  }
});

test("moderation: report blocks, retention purges", () => {
  const moderation = new Moderation(90);
  const entry = moderation.report("a", "b", "room1", "spam", 0);
  assert.equal(entry.status, "OPEN");
  assert.equal(moderation.isBlocked("a", "b"), true);
  assert.equal(moderation.purgeExpired(91 * 24 * 3600_000), 1);
  assert.equal(moderation.reports.length, 0);
});

test("privacy: export and delete account", () => {
  const store = new AccountStore();
  const moderation = new Moderation();
  store.create("a", { language: "pl" }, 0);
  moderation.report("a", "b", "r", "x", 0);
  assert.equal(store.exportAccount("a").account.preferences.language, "pl");
  assert.equal(store.exportAccount("brak"), null);
  assert.equal(store.deleteAccount("a", moderation), true);
  assert.equal(store.exportAccount("a"), null);
  assert.equal(moderation.reports.length, 0);
});
