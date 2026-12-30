// Serwerowy filtr czatu — te same zasady co klient SafeChat.kt (punkt 28):
// zakaz numerów, e-maili, linków, mediów społecznościowych, @handle i próśb
// o zdjęcia. Serwer jest ostateczną instancją; klient filtruje tylko wstępnie.
// Punkt 128 (audyt): obejścia — znaki zerowej szerokości, telefon z kropkami/
// nawiasami/kierunkowym, goła domena (example.com), e-mail z [at]/"małpa",
// social z kropkami/spacjami (insta.gram). Normalizacja tylko do wykrywania;
// redactedText budujemy z tekstu po usunięciu znaków zerowej szerokości.
const ZERO_WIDTH = /[\u200b-\u200d\ufeff\u00ad]/g;

// Telefon wykrywamy osobno: kandydat to ciąg cyfr z separatorami,
   // ale liczy się liczba cyfr (9-15) — data 12.05.2027 (8 cyfr) przechodzi.
const PHONE_CANDIDATE = /\+?\(?\d[\d\s.()-]{6,}\d/g;
const isPhone = (candidate) => {
  const digits = candidate.replace(/\D/g, "").length;
  return digits >= 9 && digits <= 15;
};

const PATTERNS = [
  ["EMAIL", /[\w.+-]+@[\w-]+\.[\w.]+/],
  ["EMAIL", /[\w.+-]+\s*(?:\[at\]|\(at\)|\bat\b|małpa|malpa)\s*[\w-]+\s*(?:\.|\bdot\b|\bkropka\b)\s*[a-z]{2,}/i],
  ["LINK", /(https?:\/\/|www\.)\S+/i],
  ["LINK", /\b[\w-]+\.(?:com|pl|net|org|io|me|gg|xyz|info|site|online|eu|de|uk|co|app|link|click|top)\b(?:\/\S*)?/i],
  ["SOCIAL_MEDIA", /\b(instagram|facebook|messenger|whatsapp|telegram|snapchat|tiktok|discord)\b/i],
  ["SOCIAL_MEDIA", /\b(?:insta|face|whats|tele|snap|tik|dis)[\s._-]?(?:gram|book|app|tok|cord|chat)\b/i],
  ["HANDLE", /@[\w.]{3,}/],
  ["PHOTO_REQUEST", /\b(wyślij|wyslij|send)\b[^.]{0,30}\b(zdjęcie|zdjecie|foto|photo|pic)\b/i],
];

export function filterChat(text) {
  const violations = [];
  let redacted = String(text ?? "").replace(ZERO_WIDTH, "");
  if ([...redacted.matchAll(PHONE_CANDIDATE)].some((m) => isPhone(m[0]))) {
    violations.push("PHONE");
    redacted = redacted.replace(PHONE_CANDIDATE, (m) => (isPhone(m) ? "[ukryto]" : m));
  }
  for (const [name, pattern] of PATTERNS) {
    if (pattern.test(redacted)) {
      if (!violations.includes(name)) violations.push(name);
      redacted = redacted.replace(new RegExp(pattern.source, pattern.flags + "g"), "[ukryto]");
    }
  }
  return { allowed: violations.length === 0, violations, redactedText: redacted };
}
