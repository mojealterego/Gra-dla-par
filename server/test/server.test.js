import assert from "node:assert/strict";
import test from "node:test";
import { AgeVerification, signSession, verifySession } from "../src/auth.js";
import { redact } from "../src/logger.js";
import { decodeMessage } from "../src/protocol.js";
import { RateLimiter } from "../src/rateLimit.js";
import { RoomRegistry } from "../src/rooms.js";

const SECRET = "test-secret-at-least-32-characters-long";

test("protocol decode matches Kotlin contract", () => {
  const msg = decodeMessage("type=GAME_EVENT\nv=1\nidem=e1\nsession=r1\nf.game=poker\nf.note=a%3Db%0A100%25\n");
  assert.equal(msg.type, "GAME_EVENT");
  assert.equal(msg.fields.game, "poker");
  assert.equal(msg.fields.note, "a=b\n100%");
  assert.equal(decodeMessage("type=NOPE\nv=1\nidem=x"), null);
  assert.equal(decodeMessage("garbage"), null);
});

test("session token round-trip and expiry", () => {
  const token = signSession("player-a", SECRET, 60, 1_000_000);
  assert.equal(verifySession(token, SECRET, 1_030_000), "player-a");
  assert.equal(verifySession(token, SECRET, 2_000_000), null);
  assert.equal(verifySession(token, "inny-sekret-min-32-znaki-1234567890", 1_030_000), null);
  assert.equal(verifySession("nie-token", SECRET), null);
});

test("age verification stub fails closed", async () => {
  assert.equal((await new AgeVerification("").verify("a")).verified, false);
  assert.equal((await new AgeVerification("provider").verify("a")).verified, false);
});

test("rate limiter windows per key", () => {
  const limiter = new RateLimiter(2);
  assert.equal(limiter.allow("ip", 0), true);
  assert.equal(limiter.allow("ip", 1000), true);
  assert.equal(limiter.allow("ip", 2000), false);
  assert.equal(limiter.allow("inny", 2000), true);
  assert.equal(limiter.allow("ip", 61_000), true);
});

test("rooms relay only to others, idempotent, capacity", () => {
  const rooms = new RoomRegistry();
  const room = rooms.create("r1", "poker", 2);
  const got = [];
  assert.equal(room.join("a", () => {}), true);
  assert.equal(room.join("b", (t) => got.push(t)), true);
  assert.equal(room.join("c", () => {}), false);
  assert.equal(room.relay("a", "e1", "hello"), 1);
  assert.equal(room.relay("a", "e1", "hello"), -1); // duplikat idem
  assert.deepEqual(got, ["hello"]);
  rooms.leave("r1", "a");
  rooms.leave("r1", "b");
  assert.equal(rooms.get("r1"), null);
});

test("logger redacts secrets and chat text", () => {
  const out = redact({ token: "abc", text: "czat", roomId: "r1" });
  assert.equal(out.token, "[redacted]");
  assert.equal(out.text, "[redacted]");
  assert.equal(out.roomId, "r1");
});
