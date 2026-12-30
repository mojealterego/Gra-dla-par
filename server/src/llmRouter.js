// Punkt 89: dynamiczny router LLM po stronie backendu (koszt 0 zł).
//
// Wybór modelu: zadanie (bot_chat/moderation/card_generation/summary),
// plan abonamentowy (Free/Basic/Pro/Ultra/Max — wyższy plan = lepsze
// modele i wyższy limit wywołań/dzień), język PL/EN, koszt (tylko
// darmowe modele z katalogu punkt 88), dostępność (klucz w env,
// cooldown po 429/5xx). Błąd/limit providera => fallback na następny
// model z listy kandydatów; gdy żaden nie działa albo brak kluczy =>
// tryb mock (gra działa bez LLM, odpowiedzi szablonowe PL/EN).
//
// Prywatność: logi wyłącznie metadane (zadanie, model, status, czas,
// plan, język, cache) — NIGDY treść promptu/odpowiedzi. Cache tylko
// w pamięci procesu, klucz = SHA-256 (promptu nie przechowujemy).
import { createHash } from "node:crypto";
import { MODELS, PROVIDERS, modelOverrides, providerAvailable } from "./llmProviders.js";

export const TASKS = ["bot_chat", "moderation", "card_generation", "summary"];

// Limity wywołań LLM / dzień / konto (cache i mock nie zużywają limitu).
// Uwaga uczciwie: darmowe kwoty providerów są globalne dla organizacji
// (np. Groq ~100 RPD/model, OpenRouter 50 RPD), więc przy wielu graczach
// to one, a nie plan, będą wąskim gardłem — wtedy działa fallback+mock.
// Punkt 97: JEDNA macierz limitow LLM, uzgodniona z punktem 94
// (docs/INTEGRACJA_97.md). Free ma 0 wywolan modelu: bot CELESTE dziala
// wtedy offline regulowo na urzadzeniu; +3 za kazda reklame rewarded
// (max 5/dobe => bonus max 15) tylko przez podpisany claim llmBonus
// tokenu, nigdy z body klienta. Cache i mock limitu nie zuzywaja.
export const PLANS = {
  free:  { rank: 0, dailyLimit: 0,    maxQuality: 2 },
  basic: { rank: 1, dailyLimit: 10,   maxQuality: 2 },
  pro:   { rank: 2, dailyLimit: 50,   maxQuality: 3 },
  ultra: { rank: 3, dailyLimit: 200,  maxQuality: 3 },
  max:   { rank: 4, dailyLimit: 1000, maxQuality: 3 },
};
export const MAX_REWARDED_LLM_BONUS = 15; // 5 rewarded x +3 (punkt 95)

/** Bonus rewarded: tylko Free/Basic, 0..15, z podpisanego claimu. */
export function sanitizeBonus(plan, bonus) {
  if (PLANS[normalizePlan(plan)].rank > 1) return 0;
  const n = Number(bonus);
  if (!Number.isFinite(n)) return 0;
  return Math.min(MAX_REWARDED_LLM_BONUS, Math.max(0, Math.floor(n)));
}

const TASK_CONFIG = {
  bot_chat:        { temperature: 0.8, maxTokens: 300, cacheTtlMs: 5 * 60_000 },
  moderation:      { temperature: 0.1, maxTokens: 120, cacheTtlMs: 60 * 60_000 },
  card_generation: { temperature: 0.9, maxTokens: 400, cacheTtlMs: 24 * 60 * 60_000 },
  summary:         { temperature: 0.3, maxTokens: 400, cacheTtlMs: 60 * 60_000 },
};

const SYSTEM_PROMPTS = {
  bot_chat: {
    pl: "Jesteś ciepłym botem-przewodnikiem gry dla par (dorośli 18+). Odpowiadaj po polsku, krótko i życzliwie. Szanuj granice i zgodę obojga; bez treści graficznie erotycznych; zawsze można przerwać.",
    en: "You are a warm guide bot in a couples game (adults 18+). Reply in English, briefly and kindly. Respect both partners' boundaries and consent; no graphically erotic content; stopping is always allowed.",
  },
  moderation: {
    pl: 'Jesteś moderatorem czatu gry dla dorosłych par. Oceń wiadomość i odpowiedz WYŁĄCZNIE JSON: {"action":"allow|warn|block","reason":"krótki kod"}. Blokuj: groźby, nękanie, dane kontaktowe, treści o nieletnich, brak zgody. Sama tematyka intymna między dorosłymi jest dozwolona.',
    en: 'You moderate chat in an adult couples game. Reply ONLY with JSON: {"action":"allow|warn|block","reason":"short code"}. Block threats, harassment, contact details, content involving minors, non-consent. Intimate topics between adults are allowed.',
  },
  card_generation: {
    pl: "Generujesz jedną kartę gry dla pary dorosłych: tytuł i 1–3 zdania zadania. Po polsku, romantycznie i z szacunkiem do granic, bez treści graficznie erotycznych; zadanie zawsze można pominąć.",
    en: "Generate one game card for an adult couple: a title and a 1-3 sentence task. In English, romantic and boundary-respecting, no graphically erotic content; the task can always be skipped.",
  },
  summary: {
    pl: "Podsumuj po polsku w maks. 5 zdaniach, neutralnie i bez cytowania intymnych szczegółów.",
    en: "Summarize in English in at most 5 sentences, neutrally and without quoting intimate details.",
  },
};

const MOCK = {
  bot_chat: {
    pl: "Jestem tu z Wami. Wybierzcie kartę, która Was ciekawi — każdą możecie pominąć. (tryb offline)",
    en: "I'm here with you. Pick a card that intrigues you — any card can be skipped. (offline mode)",
  },
  // Punkt 150: mock moderacji NIE może przepuszczać (fail-open).
  // Brak providera = block z powodem niedostępności; czat i tak
  // filtruje deterministyczny chatFilter, a ludzka moderacja
  // rozstrzyga zgłoszenia — szablon nie udaje decyzji moderatora.
  moderation: {
    pl: '{"action":"block","reason":"moderation_unavailable"}',
    en: '{"action":"block","reason":"moderation_unavailable"}',
  },
  card_generation: {
    pl: "Karta: Bliskość — Usiądźcie naprzeciw siebie, złapcie się za ręce i przez minutę patrzcie sobie w oczy. Potem każde mówi jedno zdanie, co w tym poczuło. (tryb offline)",
    en: "Card: Closeness — Sit facing each other, hold hands and look into each other's eyes for a minute. Then each of you says one sentence about how it felt. (offline mode)",
  },
  summary: {
    pl: "Podsumowanie niedostępne offline — Wasza sesja jest zapisana lokalnie w grze. (tryb offline)",
    en: "Summary unavailable offline — your session is saved locally in the game. (offline mode)",
  },
};

export function normalizePlan(plan) {
  const key = String(plan ?? "free").toLowerCase();
  // Punkt 128: hasOwn — plan="constructor" dawał funkcję z prototypu
  // i limit NaN (remainingToday NaN <= 0 jest false = brak limitu).
  return Object.hasOwn(PLANS, key) ? key : "free";
}
export function normalizeLang(lang) {
  return String(lang ?? "pl").toLowerCase().startsWith("en") ? "en" : "pl";
}

/**
 * Lista kandydatów w kolejności prób. Czysta funkcja (testowalna):
 * filtruje po zadaniu/języku/jakości planu/dostępności providera,
 * sortuje: moderacja = najszybszy lekki model; reszta = jakość
 * (w granicach planu) potem szybkość. Koszt zawsze 0 (katalog).
 */
export function rankCandidates({ task, plan = "free", lang = "pl", env = process.env, now = Date.now(), cooldowns = new Map() }) {
  const p = PLANS[normalizePlan(plan)];
  const language = normalizeLang(lang);
  return MODELS
    .filter((m) => m.costUsdPer1k === 0)
    .filter((m) => m.tasks.includes(task))
    .filter((m) => m.languages.includes(language))
    .filter((m) => m.quality <= p.maxQuality)
    .filter((m) => providerAvailable(m.provider, env))
    .filter((m) => (cooldowns.get(`${m.provider}/${m.model}`) ?? 0) <= now)
    .sort((a, b) => {
      if (task === "moderation") return a.quality - b.quality || b.speed - a.speed;
      // Wyższe plany: najlepsza jakość najpierw. Free/Basic: szybkość
      // najpierw (oszczędza darmowe limity), jakość jako tie-break.
      if (p.rank >= 2) return b.quality - a.quality || b.speed - a.speed;
      return b.speed - a.speed || b.quality - a.quality;
    });
}

export class LlmRouter {
  constructor({ env = process.env, fetchFn = globalThis.fetch, logger = () => {}, now = () => Date.now(), timeoutMs = 15_000, cacheMax = 500, maxAttempts = 3 } = {}) {
    // Punkt 128: maks. prób providerów na żądanie (wcześniej wszystkie
    // kandydatury x 15 s timeoutu mogły trzymać żądanie minutami).
    this.maxAttempts = Math.max(1, Math.min(10, Math.floor(maxAttempts) || 3));
    this.env = env;
    this.fetchFn = fetchFn;
    this.logger = logger;
    this.now = now;
    this.timeoutMs = timeoutMs;
    this.cacheMax = cacheMax;
    this.cache = new Map();      // hash -> {text, provider, model, expires}
    this.cooldowns = new Map();  // provider/model -> timestamp końca cooldownu
    this.usage = new Map();      // account|YYYY-MM-DD -> liczba wywołań
    this.overrides = modelOverrides(env);
  }

  get hasProviders() {
    return Object.keys(PROVIDERS).some((n) => providerAvailable(n, this.env));
  }

  remainingToday(accountId, plan, bonus = 0) {
    const limit = PLANS[normalizePlan(plan)].dailyLimit + sanitizeBonus(plan, bonus);
    return Math.max(0, limit - (this.usage.get(this.#usageKey(accountId)) ?? 0));
  }

  #usageKey(accountId) {
    return `${accountId}|${new Date(this.now()).toISOString().slice(0, 10)}`;
  }

  #cacheKey(task, lang, prompt, accountId) {
    // Punkt 128: bot_chat/summary niosą treść osobistą — cache tylko
    // w obrębie konta, nigdy odpowiedź innego gracza na ten sam prompt.
    const scope = task === "bot_chat" || task === "summary" ? String(accountId) : "";
    return createHash("sha256").update(`${task}|${lang}|${scope}|${prompt.trim().toLowerCase()}`).digest("hex");
  }

  #purgeUsage() {
    // Punkt 128: klucze usage konto|dzień nie rosną bez końca.
    if (this.usage.size < 5000) return;
    const today = new Date(this.now()).toISOString().slice(0, 10);
    for (const key of this.usage.keys()) {
      if (!key.endsWith(`|${today}`)) this.usage.delete(key);
    }
    while (this.usage.size >= 20000) {
      this.usage.delete(this.usage.keys().next().value);
    }
  }

  #log(fields) {
    // Tylko metadane — prompt/odpowiedź/konto nigdy nie trafiają do logów.
    const { task, provider, model, status, ms, plan, lang, cached } = fields;
    this.logger("llm_call", { task, provider, model, status, ms, plan, lang, cached: cached ? 1 : 0 });
  }

  /**
   * Główne wejście. Zwraca {text, provider, model, cached, mock, remaining}
   * albo rzuca {code:"PLAN_LIMIT"} po wyczerpaniu limitu planu.
   */
  async complete({ task, prompt, plan = "free", lang = "pl", accountId = "anon", bonus = 0 }) {
    if (!TASKS.includes(task)) throw Object.assign(new Error("BAD_TASK"), { code: "BAD_TASK" });
    const cleanPrompt = String(prompt ?? "").slice(0, 4000);
    if (!cleanPrompt.trim()) throw Object.assign(new Error("EMPTY_PROMPT"), { code: "EMPTY_PROMPT" });
    const planKey = normalizePlan(plan);
    const language = normalizeLang(lang);
    const started = this.now();

    // 1) Cache (nie zużywa limitu planu ani kwot providerów).
    this.#purgeUsage();
    const key = this.#cacheKey(task, language, cleanPrompt, accountId);
    const hit = this.cache.get(key);
    if (hit && hit.expires > this.now()) {
      this.#log({ task, provider: hit.provider, model: hit.model, status: "cache", ms: 0, plan: planKey, lang: language, cached: true });
      return { text: hit.text, provider: hit.provider, model: hit.model, cached: true, mock: false, remaining: this.remainingToday(accountId, planKey, bonus) };
    }

    // 2) Brak kluczy => mock, gra działa dalej (limit planu nie dotyczy).
    const candidates = rankCandidates({ task, plan: planKey, lang: language, env: this.env, now: this.now(), cooldowns: this.cooldowns });
    if (candidates.length === 0) {
      this.#log({ task, provider: "mock", model: "offline", status: "mock", ms: 0, plan: planKey, lang: language });
      return { text: MOCK[task][language], provider: "mock", model: "offline", cached: false, mock: true, remaining: this.remainingToday(accountId, planKey, bonus) };
    }

    // 3) Limit planu (tylko prawdziwe wywołania providerów).
    if (this.remainingToday(accountId, planKey, bonus) <= 0) {
      this.#log({ task, provider: "none", model: "none", status: "plan_limit", ms: 0, plan: planKey, lang: language });
      throw Object.assign(new Error("PLAN_LIMIT"), { code: "PLAN_LIMIT" });
    }
    this.usage.set(this.#usageKey(accountId), (this.usage.get(this.#usageKey(accountId)) ?? 0) + 1);

    // 4) Próby po kolei: 429/5xx/błąd sieci => cooldown + fallback.
    let lastStatus = "error";
    for (const cand of candidates.slice(0, this.maxAttempts)) {
      const modelName = this.overrides[`${cand.provider}/${cand.model}`] ?? cand.model;
      try {
        const text = await this.#callProvider(cand.provider, modelName, task, language, cleanPrompt);
        this.#storeCache(key, text, cand.provider, modelName, task);
        this.#log({ task, provider: cand.provider, model: modelName, status: "ok", ms: this.now() - started, plan: planKey, lang: language });
        return { text, provider: cand.provider, model: modelName, cached: false, mock: false, remaining: this.remainingToday(accountId, planKey, bonus) };
      } catch (err) {
        lastStatus = String(err.status ?? "network");
        const cooldownMs = err.status === 429 ? 60_000 : err.status === 401 || err.status === 403 ? 3_600_000 : 30_000;
        this.cooldowns.set(`${cand.provider}/${cand.model}`, this.now() + cooldownMs);
        // Punkt 128: zły klucz (401/403) dotyczy całego providera —
        // nie próbuj kolejnych jego modeli tym samym kluczem.
        if (err.status === 401 || err.status === 403) {
          for (const m of MODELS) {
            if (m.provider === cand.provider) {
              this.cooldowns.set(`${m.provider}/${m.model}`, this.now() + cooldownMs);
            }
          }
        }
        this.#log({ task, provider: cand.provider, model: modelName, status: `fallback_${lastStatus}`, ms: this.now() - started, plan: planKey, lang: language });
      }
    }

    // 5) Wszystkie providery padły/w limitach => mock zamiast błędu gry.
    this.#log({ task, provider: "mock", model: "offline", status: `mock_after_${lastStatus}`, ms: this.now() - started, plan: planKey, lang: language });
    return { text: MOCK[task][language], provider: "mock", model: "offline", cached: false, mock: true, remaining: this.remainingToday(accountId, planKey, bonus) };
  }

  #storeCache(key, text, provider, model, task) {
    if (this.cache.size >= this.cacheMax) this.cache.delete(this.cache.keys().next().value);
    this.cache.set(key, { text, provider, model, expires: this.now() + TASK_CONFIG[task].cacheTtlMs });
  }

  async #callProvider(provider, model, task, lang, prompt) {
    const cfg = PROVIDERS[provider];
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), this.timeoutMs);
    try {
      const res = await this.fetchFn(`${cfg.baseUrl}/chat/completions`, {
        method: "POST",
        signal: controller.signal,
        headers: {
          "content-type": "application/json",
          authorization: `Bearer ${this.env[cfg.envKey]}`,
        },
        body: JSON.stringify({
          model,
          messages: [
            { role: "system", content: SYSTEM_PROMPTS[task][lang] },
            { role: "user", content: prompt },
          ],
          temperature: TASK_CONFIG[task].temperature,
          max_tokens: TASK_CONFIG[task].maxTokens,
        }),
      });
      if (!res.ok) throw Object.assign(new Error(`provider ${res.status}`), { status: res.status });
      const data = await res.json();
      const content = data?.choices?.[0]?.message?.content;
      const text = typeof content === "string"
        ? content
        : Array.isArray(content) ? content.map((p) => p?.text ?? "").join("") : "";
      if (!text.trim()) throw Object.assign(new Error("empty response"), { status: 502 });
      // Punkt 128: odpowiedź providera ograniczona (cache/klient nie
      // dostają megabajtów z wadliwego/rogue endpointu).
      return text.trim().slice(0, 4000);
    } finally {
      clearTimeout(timer);
    }
  }
}
