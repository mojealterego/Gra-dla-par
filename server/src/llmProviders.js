// Punkt 88: katalog DARMOWYCH modeli/endpointów LLM (zgodnych z OpenAI API).
// Zweryfikowano 26.12.2026 wyszukiwarką (źródła: docs/LLM_ROUTING.md).
// Zasady twarde:
//  - koszt 0 zł: w katalogu są wyłącznie warstwy darmowe / modele ":free";
//    router nigdy nie wybierze modelu płatnego (costUsdPer1k === 0).
//  - klucze TYLKO z env backendu (envKey), nigdy w kodzie ani w APK.
//  - Gemini i Cerebras są domyślnie WYŁĄCZONE (enabledEnv): Gemini free
//    tier ma ograniczenia EOG dla usług dla użytkowników końcowych,
//    a Cerebras nie ma stałej darmowej warstwy (tylko trial $5/30 dni
//    po dodaniu karty) — włącza je świadomie właściciel serwera.
//  - nazwy modeli darmowych rotują; nadpiszesz je env LLM_MODEL_OVERRIDES
//    (JSON {"provider/model":"nowa-nazwa"}) bez zmiany kodu.

export const PROVIDERS = {
  groq: {
    baseUrl: "https://api.groq.com/openai/v1",
    envKey: "GROQ_API_KEY",
    // Free plan (22–24.12.2026): główne modele 10 RPM / 100 RPD /
    // 8K TPM / 200K TPD na organizację. Limity zmieniają się często.
    freeNote: "Free plan, limity per organizacja",
  },
  openrouter: {
    baseUrl: "https://openrouter.ai/api/v1",
    envKey: "OPENROUTER_API_KEY",
    // Modele ":free": 20 RPM, 50 RPD (1000 RPD po zakupie $10 kredytów
    // kiedykolwiek — my NIE kupujemy, zostaje 50/dzień, koszt 0 zł).
    freeNote: "modele :free, 20 RPM / 50 RPD bez zakupu kredytów",
  },
  gemini: {
    baseUrl: "https://generativelanguage.googleapis.com/v1beta/openai",
    envKey: "GEMINI_API_KEY",
    enabledEnv: "LLM_GEMINI_ENABLED",
    freeNote: "Free tier AI Studio; UWAGA EOG — patrz docs/LLM_ROUTING.md",
  },
  cerebras: {
    baseUrl: "https://api.cerebras.ai/v1",
    envKey: "CEREBRAS_API_KEY",
    enabledEnv: "LLM_CEREBRAS_ENABLED",
    freeNote: "BRAK stałej darmowej warstwy: trial $5/30 dni po karcie",
  },
};

// quality: 1 = szybki/tani (moderacja, podsumowania), 2 = dobry,
// 3 = najlepszy darmowy (wyższe plany). languages: obsługa PL/EN.
// tasks: bot_chat | moderation | card_generation | summary.
export const MODELS = [
  { provider: "groq", model: "openai/gpt-oss-20b", quality: 2, speed: 3,
    languages: ["pl", "en"], tasks: ["bot_chat", "summary", "card_generation"] },
  { provider: "groq", model: "openai/gpt-oss-120b", quality: 3, speed: 2,
    languages: ["pl", "en"], tasks: ["bot_chat", "card_generation", "summary"] },
  { provider: "groq", model: "qwen/qwen3.8-27b", quality: 2, speed: 2,
    languages: ["pl", "en"], tasks: ["bot_chat", "card_generation", "summary"] },
  { provider: "groq", model: "openai/gpt-oss-safeguard-20b", quality: 1, speed: 2,
    languages: ["pl", "en"], tasks: ["moderation"] },
  { provider: "openrouter", model: "openrouter/free", quality: 2, speed: 1,
    languages: ["pl", "en"], tasks: ["bot_chat", "card_generation", "summary", "moderation"] },
  { provider: "gemini", model: "gemini-3.5-flash-lite", quality: 2, speed: 3,
    languages: ["pl", "en"], tasks: ["bot_chat", "summary", "moderation"] },
  { provider: "gemini", model: "gemini-3.8-flash", quality: 3, speed: 2,
    languages: ["pl", "en"], tasks: ["bot_chat", "card_generation", "summary"] },
  { provider: "cerebras", model: "qwen-3.8-27b", quality: 2, speed: 3,
    languages: ["pl", "en"], tasks: ["bot_chat", "summary"] },
  { provider: "cerebras", model: "gpt-oss-120b", quality: 3, speed: 3,
    languages: ["pl", "en"], tasks: ["bot_chat", "card_generation"] },
].map((m) => ({ ...m, costUsdPer1k: 0 }));

export function modelOverrides(env = process.env) {
  try {
    const parsed = JSON.parse(env.LLM_MODEL_OVERRIDES ?? "{}");
    return parsed && typeof parsed === "object" ? parsed : {};
  } catch {
    return {};
  }
}

/** Czy provider ma klucz w env i (jeśli wymaga) jest świadomie włączony. */
export function providerAvailable(name, env = process.env) {
  const p = Object.hasOwn(PROVIDERS, name) ? PROVIDERS[name] : null;
  if (!p) return false;
  if (p.enabledEnv && env[p.enabledEnv] !== "1") return false;
  return typeof env[p.envKey] === "string" && env[p.envKey].length > 0;
}

export function availableProviders(env = process.env) {
  return Object.keys(PROVIDERS).filter((n) => providerAvailable(n, env));
}
