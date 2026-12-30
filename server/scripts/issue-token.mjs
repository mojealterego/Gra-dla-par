#!/usr/bin/env node
// Punkt 82: wydaje token zaproszenia etapu 1 (znani gracze) do wklejenia
// w aplikacji (panel online, pole tokenu sesji). Uruchamia wyłącznie
// właściciel serwera, po osobistym potwierdzeniu, że zapraszana osoba
// jest pełnoletnia — stąd obowiązkowa flaga --confirm-adult.
// To nie jest formalna weryfikacja 18+ (patrz docs/DEPLOY_STAGE1.md).
//
// Użycie (na serwerze, sekret z deploy/.env):
//   SESSION_SECRET=... node scripts/issue-token.mjs \
//     --account anna --days 30 --confirm-adult
import { signSession } from "../src/auth.js";

const args = process.argv.slice(2);
const opt = (name) => {
  const i = args.indexOf(name);
  return i >= 0 ? args[i + 1] : undefined;
};

const secret = process.env.SESSION_SECRET ?? "";
const account = opt("--account") ?? "";
const days = Number(opt("--days") ?? 30);
// Punkt 89: plan abonamentowy w podpisanym claimie tokenu (router LLM
// czyta plan tylko stad; klient nie moze go sam podniesc).
const plan = (opt("--plan") ?? "free").toLowerCase();
// Punkt 97: bonus LLM z reklam rewarded (Free/Basic, +3/rewarded,
// max 15/dobe) w podpisanym claimie; klient sam go nie podniesie.
const llmBonus = Number(opt("--llm-bonus") ?? 0);
if (!Number.isInteger(llmBonus) || llmBonus < 0 || llmBonus > 15) {
  console.error("Blad: --llm-bonus to liczba calkowita 0-15.");
  process.exit(1);
}
if (!["free", "basic", "pro", "ultra", "max"].includes(plan)) {
  console.error("Blad: --plan to free|basic|pro|ultra|max.");
  process.exit(1);
}

if (secret.length < 32) {
  console.error("Błąd: SESSION_SECRET musi mieć min. 32 znaki (ten sam co w deploy/.env).");
  process.exit(1);
}
if (!/^[a-z0-9_-]{2,32}$/.test(account)) {
  console.error("Błąd: --account to 2–32 znaki [a-z0-9_-], np. --account anna.");
  process.exit(1);
}
if (!Number.isInteger(days) || days < 1 || days > 90) {
  console.error("Błąd: --days to liczba całkowita 1–90.");
  process.exit(1);
}
if (!args.includes("--confirm-adult")) {
  console.error(
    "Odmowa: dodaj --confirm-adult tylko, jeśli osobiście potwierdziłeś, " +
      "że zapraszana osoba jest pełnoletnia. Bez tego token nie powstanie."
  );
  process.exit(1);
}

const token = signSession(account, secret, days * 24 * 3600, Date.now(), {
  ageVerified: true,
  authMethod: "invite",
  plan,
  llmBonus,
});
const expires = new Date(Date.now() + days * 24 * 3600 * 1000).toISOString();
console.log(`Konto: ${account} (plan: ${plan})`);
console.log(`Ważny do: ${expires}`);
console.log(`Token (przekaż tylko tej osobie, nie publikuj):`);
console.log(token);
