// Punkt 89: endpoint HTTP routera LLM dla klienta gry.
// POST /llm  Authorization: Bearer <token invite jak w WebSocket>
// Body JSON: {"task":"bot_chat|moderation|card_generation|summary",
//             "prompt":"...", "lang":"pl|en"}
// Plan abonamentowy bierzemy WYŁĄCZNIE z claimu "plan" podpisanego
// tokenu (klient nie może sam podnieść planu); brak claimu = free.
// Odpowiedź: {"text","provider","model","cached","mock","remaining"}
// Błędy: 401 UNAUTHENTICATED / AGE_NOT_VERIFIED, 400 BAD_REQUEST,
//        429 PLAN_LIMIT. Klucze providerów nigdy nie wychodzą z backendu.
import { verifySessionClaims } from "./auth.js";

export const MAX_LLM_BODY_BYTES = 16_384;

export async function handleLlmRequest({ headers = {}, bodyText = "", secret, ageVerification, router, resolvePlan = null }) {
  const auth = headers.authorization ?? headers.Authorization ?? "";
  const token = auth.startsWith("Bearer ") ? auth.slice(7).trim() : "";
  const claims = token ? verifySessionClaims(token, secret) : null;
  if (!claims?.sub) return { status: 401, json: { error: "UNAUTHENTICATED" } };
  const age = await ageVerification.verify(claims.sub, undefined, claims);
  if (!age.verified) return { status: 401, json: { error: "AGE_NOT_VERIFIED" } };

  let body;
  try {
    body = JSON.parse(bodyText);
  } catch {
    return { status: 400, json: { error: "BAD_REQUEST" } };
  }
  if (!body || typeof body !== "object" || Array.isArray(body)) {
    return { status: 400, json: { error: "BAD_REQUEST" } };
  }
  // Punkt 128: plan konta z bazy (resolvePlan), nie ze starego claimu
  // tokenu ważnego 7 dni; token invite dalej z claimu.
  const plan = resolvePlan ? await resolvePlan(claims) : (claims.plan ?? "free");
  // Punkt 97: bonus rewarded TYLKO z podpisanego claimu llmBonus.
  const bonus = claims.llmBonus ?? 0;
  try {
    // Punkt 97: adapter kontraktu CELESTE (punkt 91) na router (89):
    // {task:"dating_bot",mode,history|goal...} -> bot_chat z promptem,
    // odpowiedz {reply|explanation, profile: szkic klienta, ...}.
    if (body?.task === "dating_bot") {
      const lang = body.language ?? body.lang ?? "pl";
      // Punkt 128: historia bez znaków nowej linii (klient nie dopisze
      // fałszywej tury "CELESTE: ...") i z łącznym limitem długości.
      const cleanLine = (v, max) => String(v ?? "").replace(/[\r\n]+/g, " ").slice(0, max);
      const history = (Array.isArray(body.history) ? body.history.slice(-24) : [])
        .map((h) => ({ role: h?.role, text: cleanLine(h?.text, 500) }));
      const prompt = body.mode === "explain"
        ? `Wyjasnij dopasowanie ${Math.max(0, Math.min(100, Number(body.scorePercent) || 0))}% (cel: ${cleanLine(body.goal, 32)}; wspolne oczekiwania: ${(Array.isArray(body.commonExpectations) ? body.commonExpectations : []).slice(0, 10).map((x) => cleanLine(x, 60)).join(", ")}). Krotko, cieplo, pierwsze spotkanie w miejscu publicznym, czat dopiero po zgodzie obojga.`
        : history.map((h) => `${h.role === "celeste" ? "CELESTE" : "Uzytkownik"}: ${h.text}`).join("\n") +
          "\nOdpowiedz jako CELESTE, prywatny concierge: zbieraj oczekiwania, szanuj granice, nie wymuszaj.";
      const result = await router.complete({
        task: "bot_chat", prompt, lang,
        plan, accountId: claims.sub, bonus,
      });
      const json = body.mode === "explain"
        ? { explanation: result.text, ...result }
        : { reply: result.text, profile: (body.draft && typeof body.draft === "object") ? body.draft : {}, ...result };
      return { status: 200, json };
    }
    const result = await router.complete({
      task: body?.task,
      prompt: body?.prompt,
      lang: body?.lang,
      plan,
      accountId: claims.sub,
      bonus,
    });
    return { status: 200, json: result };
  } catch (err) {
    if (err.code === "PLAN_LIMIT") return { status: 429, json: { error: "PLAN_LIMIT" } };
    return { status: 400, json: { error: "BAD_REQUEST" } };
  }
}

/** Czyta body żądania z limitem rozmiaru; null = za duże.
 * Punkt 128: po przekroczeniu limitu drenujemy i odrzucamy dane zamiast
 * req.destroy() — destroy zabijał gniazdo przed odpowiedzią 413, a pamięć
 * i tak jest ograniczona (chunki ponad limit nie są trzymane). */
export function readBody(req, limit = MAX_LLM_BODY_BYTES) {
  return new Promise((resolve) => {
    let size = 0;
    let tooLarge = false;
    const chunks = [];
    req.on("data", (chunk) => {
      size += chunk.length;
      if (size > limit) { tooLarge = true; chunks.length = 0; return; }
      if (!tooLarge) chunks.push(chunk);
    });
    req.on("end", () => resolve(tooLarge ? null : Buffer.concat(chunks).toString("utf8")));
    req.on("error", () => resolve(null));
    req.on("aborted", () => resolve(null));
  });
}
