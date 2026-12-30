// Punkt 90: testy routera LLM na mockach providerów (bez sieci, bez kluczy).
import assert from "node:assert/strict";
import test from "node:test";
import { LlmRouter, PLANS, rankCandidates } from "../src/llmRouter.js";
import { handleLlmRequest } from "../src/llmHttp.js";
import { AgeVerification, signSession } from "../src/auth.js";

const ENV = { GROQ_API_KEY: "test-groq", OPENROUTER_API_KEY: "test-or" };
const SECRET = "test-secret-at-least-32-characters-long";

function okFetch(text = "odpowiedź modelu") {
  const calls = [];
  const fn = async (url, opts) => {
    calls.push({ url, body: JSON.parse(opts.body) });
    return { ok: true, status: 200, json: async () => ({ choices: [{ message: { content: text } }] }) };
  };
  fn.calls = calls;
  return fn;
}
function statusFetch(statuses) {
  const calls = [];
  const fn = async (url, opts) => {
    calls.push({ url, body: JSON.parse(opts.body) });
    const status = statuses[Math.min(calls.length - 1, statuses.length - 1)];
    if (status === 200) return { ok: true, status, json: async () => ({ choices: [{ message: { content: "po fallbacku" } }] }) };
    return { ok: false, status, json: async () => ({}) };
  };
  fn.calls = calls;
  return fn;
}

test("wybór wg zadania: moderacja idzie do modelu safeguard", () => {
  const c = rankCandidates({ task: "moderation", plan: "max", lang: "pl", env: ENV });
  assert.equal(c[0].model, "openai/gpt-oss-safeguard-20b");
});

test("wybór wg planu: free = szybki model, pro/max = najlepsza jakość", () => {
  const free = rankCandidates({ task: "card_generation", plan: "free", lang: "pl", env: ENV });
  assert.ok(free.every((m) => m.quality <= 2));
  assert.equal(free[0].model, "openai/gpt-oss-20b");
  const pro = rankCandidates({ task: "card_generation", plan: "pro", lang: "pl", env: ENV });
  assert.equal(pro[0].model, "openai/gpt-oss-120b");
  const max = rankCandidates({ task: "bot_chat", plan: "max", lang: "en", env: ENV });
  assert.equal(max[0].quality, 3);
});

test("język PL/EN trafia do system promptu; nieznany język = pl", async () => {
  const fetchFn = okFetch();
  const r = new LlmRouter({ env: ENV, fetchFn });
  await r.complete({ task: "bot_chat", prompt: "hello", lang: "en", plan: "basic", accountId: "a" });
  assert.match(fetchFn.calls[0].body.messages[0].content, /Reply in English/);
  await r.complete({ task: "bot_chat", prompt: "cześć inaczej", lang: "de", plan: "basic", accountId: "a" });
  assert.match(fetchFn.calls[1].body.messages[0].content, /po polsku/);
});

test("tylko darmowe modele i tylko providerzy z kluczem w env", () => {
  const c = rankCandidates({ task: "bot_chat", plan: "max", lang: "pl", env: { OPENROUTER_API_KEY: "x" } });
  assert.deepEqual(c.map((m) => m.provider), ["openrouter"]);
  assert.ok(c.every((m) => m.costUsdPer1k === 0));
  // Gemini/Cerebras bez jawnego włączenia są pomijane mimo klucza.
  const c2 = rankCandidates({ task: "bot_chat", plan: "max", lang: "pl",
    env: { GEMINI_API_KEY: "x", CEREBRAS_API_KEY: "x" } });
  assert.equal(c2.length, 0);
  const c3 = rankCandidates({ task: "bot_chat", plan: "max", lang: "pl",
    env: { GEMINI_API_KEY: "x", LLM_GEMINI_ENABLED: "1" } });
  assert.ok(c3.length > 0 && c3.every((m) => m.provider === "gemini"));
});

test("fallback przy 429: następny model odpowiada, pierwszy w cooldownie", async () => {
  const fetchFn = statusFetch([429, 200]);
  const r = new LlmRouter({ env: ENV, fetchFn });
  const out = await r.complete({ task: "bot_chat", prompt: "hej", plan: "basic", accountId: "a" });
  assert.equal(out.text, "po fallbacku");
  assert.equal(out.mock, false);
  assert.equal(fetchFn.calls.length, 2);
  assert.notEqual(fetchFn.calls[0].body.model, fetchFn.calls[1].body.model);
  // Kolejne zapytanie omija model w cooldownie.
  const fetch2 = okFetch("druga");
  r.fetchFn = fetch2;
  await r.complete({ task: "bot_chat", prompt: "inne pytanie", plan: "basic", accountId: "a" });
  assert.notEqual(fetch2.calls[0].body.model, fetchFn.calls[0].body.model);
});

test("fallback przy 500 i przy błędzie sieci; wszystkie padają = mock", async () => {
  const r1 = new LlmRouter({ env: ENV, fetchFn: statusFetch([500, 200]) });
  assert.equal((await r1.complete({ task: "summary", prompt: "x", plan: "basic", accountId: "a" })).text, "po fallbacku");
  const r2 = new LlmRouter({ env: ENV, fetchFn: async () => { throw new Error("ECONNRESET"); } });
  const out = await r2.complete({ task: "summary", prompt: "x", plan: "basic", accountId: "a" });
  assert.equal(out.mock, true);
  assert.match(out.text, /offline/);
});

test("cache hit: drugie identyczne zapytanie bez wywołania providera i bez limitu", async () => {
  const fetchFn = okFetch("z cache");
  const r = new LlmRouter({ env: ENV, fetchFn });
  const a = await r.complete({ task: "card_generation", prompt: "romantyczna karta", plan: "basic", accountId: "a" });
  const b = await r.complete({ task: "card_generation", prompt: "  Romantyczna Karta ", plan: "basic", accountId: "a" });
  assert.equal(a.cached, false);
  assert.equal(b.cached, true);
  assert.equal(b.text, "z cache");
  assert.equal(fetchFn.calls.length, 1);
  assert.equal(b.remaining, PLANS.basic.dailyLimit - 1);
});

test("limit planu: po wyczerpaniu PLAN_LIMIT, cache nadal działa", async () => {
  const fetchFn = okFetch("ok");
  const r = new LlmRouter({ env: ENV, fetchFn });
  for (let i = 0; i < PLANS.basic.dailyLimit; i++) {
    await r.complete({ task: "bot_chat", prompt: `pytanie ${i}`, plan: "basic", accountId: "gracz" });
  }
  await assert.rejects(
    r.complete({ task: "bot_chat", prompt: "jeszcze jedno", plan: "basic", accountId: "gracz" }),
    (e) => e.code === "PLAN_LIMIT");
  const cached = await r.complete({ task: "bot_chat", prompt: "pytanie 0", plan: "basic", accountId: "gracz" });
  assert.equal(cached.cached, true);
  // Inne konto ma własny limit; wyższe plany większe.
  assert.equal(r.remainingToday("inny", "basic"), PLANS.basic.dailyLimit);
  assert.ok(PLANS.max.dailyLimit > PLANS.ultra.dailyLimit);
  assert.ok(PLANS.ultra.dailyLimit > PLANS.pro.dailyLimit);
  assert.ok(PLANS.pro.dailyLimit > PLANS.basic.dailyLimit);
});

test("punkt 97: uzgodniona macierz LLM (94) i bonus rewarded z claimu", async () => {
  assert.deepEqual(
    Object.fromEntries(Object.entries(PLANS).map(([k, v]) => [k, v.dailyLimit])),
    { free: 0, basic: 10, pro: 50, ultra: 200, max: 1000 });
  const fetchFn = okFetch("ok");
  const r = new LlmRouter({ env: ENV, fetchFn });
  // Free bez bonusu: model niedostępny (bot działa offline w aplikacji).
  await assert.rejects(
    r.complete({ task: "bot_chat", prompt: "hej", plan: "free", accountId: "f" }),
    (e) => e.code === "PLAN_LIMIT");
  // Free + bonus 3 (rewarded): dokładnie 3 wywołania.
  for (let i = 0; i < 3; i++) {
    await r.complete({ task: "bot_chat", prompt: `bonus ${i}`, plan: "free", bonus: 3, accountId: "f" });
  }
  await assert.rejects(
    r.complete({ task: "bot_chat", prompt: "bonus 3", plan: "free", bonus: 3, accountId: "f" }),
    (e) => e.code === "PLAN_LIMIT");
  // Bonus przycięty do 15 i ignorowany od Pro w górę.
  assert.equal(r.remainingToday("x", "free", 999), 15);
  assert.equal(r.remainingToday("x", "pro", 15), PLANS.pro.dailyLimit);
});

test("brak kluczy = mock PL/EN dla każdego zadania, gra działa bez LLM", async () => {
  const r = new LlmRouter({ env: {}, fetchFn: async () => { throw new Error("nie wolno"); } });
  assert.equal(r.hasProviders, false);
  for (const task of ["bot_chat", "moderation", "card_generation", "summary"]) {
    const pl = await r.complete({ task, prompt: "test", lang: "pl", accountId: "a" });
    const en = await r.complete({ task, prompt: "test", lang: "en", accountId: "a" });
    assert.equal(pl.mock, true);
    assert.ok(pl.text.length > 0 && en.text.length > 0);
  }
  const mod = await r.complete({ task: "moderation", prompt: "x", accountId: "a" });
  // Punkt 150: mock moderacji fail-closed (block), nie allow.
  assert.equal(JSON.parse(mod.text).action, "block");
  assert.equal(JSON.parse(mod.text).reason, "moderation_unavailable");
});

test("logi tylko metadane: brak promptu i odpowiedzi w logach", async () => {
  const logs = [];
  const r = new LlmRouter({ env: ENV, fetchFn: okFetch("tajna odpowiedź"),
    logger: (event, fields) => logs.push({ event, ...fields }) });
  await r.complete({ task: "bot_chat", prompt: "bardzo intymny prompt", plan: "basic", accountId: "a" });
  const dump = JSON.stringify(logs);
  assert.ok(!dump.includes("intymny"));
  assert.ok(!dump.includes("tajna"));
  assert.equal(logs[0].task, "bot_chat");
  assert.ok("model" in logs[0] && "status" in logs[0] && "ms" in logs[0]);
});

test("endpoint /llm: autoryzacja tokenem invite, plan tylko z claimu", async () => {
  const fetchFn = okFetch("cześć!");
  const router = new LlmRouter({ env: ENV, fetchFn });
  const ageVerification = new AgeVerification("invite");
  const base = { secret: SECRET, ageVerification, router };
  const body = JSON.stringify({ task: "bot_chat", prompt: "hej", lang: "pl", plan: "max" });

  assert.equal((await handleLlmRequest({ ...base, headers: {}, bodyText: body })).status, 401);
  assert.equal((await handleLlmRequest({ ...base, headers: { authorization: "Bearer zly" }, bodyText: body })).status, 401);

  const freeToken = signSession("anna", SECRET, 3600, Date.now(),
    { ageVerified: true, authMethod: "invite", plan: "free" });
  // Punkt 97: Free ma 0 wywołań modelu (macierz 94) => 429, bot offline.
  const freeOut = await handleLlmRequest({ ...base, headers: { authorization: `Bearer ${freeToken}` }, bodyText: body });
  assert.equal(freeOut.status, 429);
  assert.equal(freeOut.json.error, "PLAN_LIMIT");
  const basicToken = signSession("anna", SECRET, 3600, Date.now(),
    { ageVerified: true, authMethod: "invite", plan: "basic" });
  const ok = await handleLlmRequest({ ...base, headers: { authorization: `Bearer ${basicToken}` }, bodyText: body });
  assert.equal(ok.status, 200);
  assert.equal(ok.json.text, "cześć!");
  assert.equal(ok.json.remaining, PLANS.basic.dailyLimit - 1);
  // Klient prosił o plan max w body, ale token ma basic => model jakości <=2.
  assert.equal(fetchFn.calls[0].body.model, "openai/gpt-oss-20b");

  const noAge = signSession("bob", SECRET, 3600, Date.now(), { plan: "max" });
  const denied = await handleLlmRequest({ ...base, headers: { authorization: `Bearer ${noAge}` }, bodyText: body });
  assert.equal(denied.status, 401);
  assert.equal(denied.json.error, "AGE_NOT_VERIFIED");

  const bad = await handleLlmRequest({ ...base, headers: { authorization: `Bearer ${freeToken}` }, bodyText: "nie-json" });
  assert.equal(bad.status, 400);
});

test("punkt 97: adapter dating_bot (CELESTE) na router bot_chat", async () => {
  const fetchFn = okFetch("Bonsoir! Kawa czy spacer?");
  const router = new LlmRouter({ env: ENV, fetchFn });
  const ageVerification = new AgeVerification("invite");
  const token = signSession("anna", SECRET, 3600, Date.now(),
    { ageVerified: true, authMethod: "invite", plan: "pro" });
  const headers = { authorization: `Bearer ${token}` };
  const converse = await handleLlmRequest({ headers, secret: SECRET, ageVerification, router,
    bodyText: JSON.stringify({ task: "dating_bot", mode: "converse", language: "pl",
      history: [{ role: "user", text: "Kawa i rozmowa, 10 km" }],
      draft: { goal: "COFFEE", radiusKm: 10 } }) });
  assert.equal(converse.status, 200);
  assert.equal(converse.json.reply, "Bonsoir! Kawa czy spacer?");
  assert.equal(converse.json.profile.goal, "COFFEE");
  assert.match(fetchFn.calls[0].body.messages[1].content, /Kawa i rozmowa/);
  const explain = await handleLlmRequest({ headers, secret: SECRET, ageVerification, router,
    bodyText: JSON.stringify({ task: "dating_bot", mode: "explain", language: "pl",
      goal: "COFFEE", scorePercent: 86, commonExpectations: ["rozmowa"] }) });
  assert.equal(explain.status, 200);
  assert.ok(explain.json.explanation.length > 0);
  // Free bez bonusu: dating_bot też 429 => aplikacja przechodzi offline.
  const freeToken = signSession("bob", SECRET, 3600, Date.now(),
    { ageVerified: true, authMethod: "invite", plan: "free" });
  const denied = await handleLlmRequest({
    headers: { authorization: `Bearer ${freeToken}` }, secret: SECRET, ageVerification, router,
    bodyText: JSON.stringify({ task: "dating_bot", mode: "converse", language: "pl",
      history: [{ role: "user", text: "hej" }] }) });
  assert.equal(denied.status, 429);
});
