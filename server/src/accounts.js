// Punkt 116 — konta użytkowników: rejestracja, logowanie, sesje, RODO.
//
// Sesja = podpisany token w istniejącym formacie auth.js (claimy sub,
// plan, ageVerified, role, sid) + wiersz sesji w bazie z hashem SHA-256
// tokenu. Dzięki wierszowi wylogowanie, usunięcie konta i ban unieważniają
// token od razu, a tokeny invite etap 1 (bez sid) działają bez zmian.
// Hasła wyłącznie hash scrypt (node:crypto) z solą; porównanie
// timingSafeEqual. Logowanie nie ujawnia, czy konto istnieje (ten sam
// błąd i weryfikacja hasła także dla nieistniejącego konta).
import { createHash, randomBytes, randomUUID, scrypt, timingSafeEqual } from "node:crypto";
import { promisify } from "node:util";
import { signSession, verifySessionClaims } from "./auth.js";

const scryptAsync = promisify(scrypt);
const SCRYPT = { N: 16384, r: 8, p: 1, keylen: 64 };
export const SESSION_TTL_SECONDS = 7 * 24 * 3600;

export async function hashPassword(password) {
  const salt = randomBytes(16);
  const derived = await scryptAsync(password, salt, SCRYPT.keylen, SCRYPT);
  return [
    "scrypt",
    SCRYPT.N,
    SCRYPT.r,
    SCRYPT.p,
    salt.toString("base64url"),
    Buffer.from(derived).toString("base64url"),
  ].join("$");
}

export async function verifyPassword(password, stored) {
  try {
    const [scheme, n, r, p, saltB64, hashB64] = String(stored).split("$");
    if (scheme !== "scrypt") return false;
    // Punkt 128: parametry z zapisanego hasha ograniczone — spreparowany
    // wpis w bazie nie może wymusić scrypt o gigabajtach pamięci (DoS).
    const N = Number(n), R = Number(r), P = Number(p);
    if (!Number.isInteger(N) || N < 1024 || N > 131072 || (N & (N - 1)) !== 0) return false;
    if (!Number.isInteger(R) || R < 1 || R > 16) return false;
    if (!Number.isInteger(P) || P < 1 || P > 4) return false;
    const expected = Buffer.from(hashB64 ?? "", "base64url");
    if (expected.length < 16 || expected.length > 128) return false;
    if (Buffer.from(saltB64 ?? "", "base64url").length < 8) return false;
    const derived = Buffer.from(
      await scryptAsync(password, Buffer.from(saltB64, "base64url"), expected.length, {
        N: Number(n),
        r: Number(r),
        p: Number(p),
      })
    );
    return derived.length === expected.length && timingSafeEqual(derived, expected);
  } catch {
    return false;
  }
}

// Hash zastępczy: logowanie na nieistniejące konto kosztuje tyle samo,
// co złe hasło, i zwraca ten sam błąd.
let dummyHashPromise = null;
const dummyHash = () =>
  (dummyHashPromise ??= hashPassword(randomBytes(24).toString("base64url")));

export const normalizeEmail = (email) =>
  typeof email === "string" ? email.trim().toLowerCase() : "";

export function validateEmail(email) {
  return (
    email.length >= 3 &&
    email.length <= 254 &&
    /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email)
  );
}

export function validatePassword(password) {
  return (
    typeof password === "string" &&
    password.length >= 10 &&
    password.length <= 128
  );
}

export const tokenHash = (token) =>
  createHash("sha256").update(String(token)).digest("hex");

/** Status skuteczny: blokada czasowa po terminie sama wygasa. */
export function effectiveStatus(account, now = Date.now()) {
  if (!account) return null;
  if (account.status === "banned") return "banned";
  if (account.status === "blocked" && (account.blockedUntil ?? 0) > now) {
    return "blocked";
  }
  return account.status === "warned" ? "warned" : "active";
}

export const isSuspended = (account, now = Date.now()) =>
  ["banned", "blocked"].includes(effectiveStatus(account, now));

export function ageVerifiedNow(account, now = Date.now()) {
  return (
    account?.ageVerified === true &&
    (account.ageExpiresAt == null || account.ageExpiresAt > now)
  );
}

/**
 * Punkt 150 (audyt atrap): plan płatny bez terminu albo po terminie
 * nie nadaje uprawnień. Wcześniej publicAccount/resolvePlan zwracały
 * zapisany plan bez końca (po wygaśnięciu subskrypcji LLM i UI dalej
 * widziały plan płatny, aż ktoś wywołał billing verify/restore).
 */
export function effectivePlan(account, now = Date.now()) {
  const plan = String(account?.plan ?? "free").toLowerCase();
  if (plan === "free") return "free";
  return account?.planExpiresAt != null && account.planExpiresAt > now
    ? plan
    : "free";
}

export function publicAccount(account, now = Date.now()) {
  return {
    id: account.id,
    email: account.email,
    plan: effectivePlan(account, now),
    planExpiresAt: account.planExpiresAt ?? null,
    role: account.role,
    status: effectiveStatus(account, now),
    ageVerified: ageVerifiedNow(account, now),
    ageMethod: account.ageMethod ?? null,
    ageExpiresAt: account.ageExpiresAt ?? null,
    createdAt: account.createdAt,
  };
}

export function createAccountsService({
  db,
  secret,
  ageAdapter = null,
  moderatorEmails = new Set(),
  sessionTtlSeconds = SESSION_TTL_SECONDS,
  now = () => Date.now(),
  logger = () => {},
  onAccountDeleted = null,
}) {
  if (!db || !secret) throw new Error("db and secret required");

  // Punkt 128: maks. 10 żywych sesji per konto; przy wydaniu kasujemy
  // wygasłe i najstarsze ponad limit (wcześniej logowania rosły bez końca).
  const MAX_SESSIONS_PER_ACCOUNT = 10;
  async function pruneSessions(accountId) {
    if (!db.listSessionsForAccount) return;
    const sessions = await db.listSessionsForAccount(accountId);
    const live = sessions.filter((s) => s.expiresAt > now());
    for (const s of sessions) {
      if (s.expiresAt <= now() && s.tokenHash) {
        await db.deleteSessionByTokenHash(s.tokenHash);
      }
    }
    const excess = live
      .sort((a, b) => (a.createdAt ?? 0) - (b.createdAt ?? 0))
      .slice(0, Math.max(0, live.length - (MAX_SESSIONS_PER_ACCOUNT - 1)));
    for (const s of excess) {
      if (s.tokenHash) await db.deleteSessionByTokenHash(s.tokenHash);
    }
  }

  async function issueSession(account) {
    await pruneSessions(account.id);
    const sid = randomUUID();
    const token = signSession(account.id, secret, sessionTtlSeconds, now(), {
      plan: effectivePlan(account, now()),
      ageVerified: ageVerifiedNow(account, now()),
      role: account.role,
      sid,
      authMethod: "account",
    });
    await db.createSession({
      id: sid,
      accountId: account.id,
      tokenHash: tokenHash(token),
      expiresAt: now() + sessionTtlSeconds * 1000,
    });
    return token;
  }

  async function register({ email, password } = {}) {
    const normalized = normalizeEmail(email);
    if (!validateEmail(normalized)) {
      return { status: 400, body: { error: "INVALID_EMAIL" } };
    }
    if (!validatePassword(password)) {
      return { status: 400, body: { error: "WEAK_PASSWORD" } };
    }
    let account;
    try {
      account = await db.createAccount({
        id: `acc-${randomUUID()}`,
        email: normalized,
        passwordHash: await hashPassword(password),
        plan: "free",
        role: moderatorEmails.has(normalized) ? "moderator" : "user",
      });
    } catch (err) {
      if (err.code === "EMAIL_TAKEN") {
        return { status: 409, body: { error: "EMAIL_TAKEN" } };
      }
      throw err;
    }
    logger("account_registered", { accountId: account.id });
    const token = await issueSession(account);
    return {
      status: 201,
      body: { token, account: publicAccount(account, now()) },
    };
  }

  async function login({ email, password } = {}) {
    const normalized = normalizeEmail(email);
    const account =
      validateEmail(normalized) && typeof password === "string"
        ? await db.getAccountByEmail(normalized)
        : null;
    const ok = await verifyPassword(
      typeof password === "string" ? password : "",
      account?.passwordHash ?? (await dummyHash())
    );
    if (!account || !ok) {
      return { status: 401, body: { error: "INVALID_CREDENTIALS" } };
    }
    if (await isAccountSuspended(account.id)) {
      logger("login_suspended", { accountId: account.id });
      return { status: 403, body: { error: "ACCOUNT_SUSPENDED" } };
    }
    // Rola moderatora z env jest źródłem prawdy przy logowaniu (punkt 117).
    const role = moderatorEmails.has(account.email)
      ? "moderator"
      : account.role === "moderator"
        ? "user"
        : account.role;
    const current =
      role !== account.role
        ? await db.updateAccount(account.id, { role })
        : account;
    const token = await issueSession(current);
    logger("account_login", { accountId: account.id });
    return {
      status: 200,
      body: { token, account: publicAccount(current, now()) },
    };
  }

  /** Token konta -> {account, claims} albo null (sesja musi istnieć). */
  async function authenticate(token) {
    const claims = verifySessionClaims(token ?? "", secret, now());
    if (!claims?.sub || !claims.sid) return null;
    const session = await db.getSessionByTokenHash(tokenHash(token));
    if (!session || session.accountId !== claims.sub) return null;
    if (session.expiresAt <= now()) {
      await db.deleteSessionByTokenHash(tokenHash(token));
      return null;
    }
    const account = await db.getAccountById(claims.sub);
    if (!account || (await isAccountSuspended(claims.sub))) return null;
    return { account, claims, session };
  }

  async function logout(token) {
    if (typeof token === "string" && token) {
      await db.deleteSessionByTokenHash(tokenHash(token));
    }
    return { status: 200, body: { ok: true } };
  }

  async function me(token) {
    const auth = await authenticate(token);
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    return { status: 200, body: { account: publicAccount(auth.account, now()) } };
  }

  /** RODO: eksport danych konta (bez hashy haseł i tokenów). */
  async function exportAccount(token) {
    const auth = await authenticate(token);
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    const { account } = auth;
    const sessions = await db.listSessionsForAccount(account.id);
    const age = await db.latestAgeVerification(account.id);
    // Punkt 128: eksport z zapytania o konto (wcześniej pierwsze 1000
    // zgłoszeń systemu i filtr — przy większej kolejce eksport był niepełny).
    // Zgłoszenia przeciw kontu też są danymi o nim, ale bez id zgłaszającego
    // (ochrona zgłaszającego przed odwetem).
    const related = db.listReportsForAccount
      ? await db.listReportsForAccount(account.id, 1000)
      : (await db.listReports({ limit: 1000 })).filter(
          (r) => r.reporterId === account.id || r.reportedId === account.id
        );
    const filed = related.filter((r) => r.reporterId === account.id);
    const aboutMe = related.filter((r) => r.reportedId === account.id);
    const suspension = db.getSuspension
      ? await db.getSuspension(account.id)
      : null;
    // Punkt 131: zakupy przypisane do konta (bez hasha tokenu zakupu).
    const purchases = db.listPurchasesForAccount
      ? await db.listPurchasesForAccount(account.id)
      : [];
    return {
      status: 200,
      body: {
        exportedAt: new Date(now()).toISOString(),
        account: publicAccount(account, now()),
        sessions: sessions.map((s) => ({
          createdAt: s.createdAt,
          expiresAt: s.expiresAt,
        })),
        ageVerification: age
          ? {
              status: age.status,
              method: age.method,
              verifiedAt: age.verifiedAt,
              expiresAt: age.expiresAt,
            }
          : null,
        reportsFiled: filed.map((r) => ({
          id: r.id,
          reasonCategory: r.reasonCategory,
          status: r.status,
          createdAt: r.createdAt,
        })),
        reportsAboutMe: aboutMe.map((r) => ({
          id: r.id,
          reasonCategory: r.reasonCategory,
          status: r.status,
          createdAt: r.createdAt,
        })),
        suspension: suspension
          ? {
              suspendedUntil: suspension.suspendedUntil,
              reasonCategory: suspension.reasonCategory,
            }
          : null,
        purchases: purchases.map((purchase) => ({
          productId: purchase.productId,
          plan: purchase.plan,
          state: purchase.state,
          expiresAt: purchase.expiresAt,
        })),
      },
    };
  }

  /** RODO: usunięcie konta, sesji i weryfikacji wieku. */
  async function deleteMe(token) {
    const auth = await authenticate(token);
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    await db.deleteAccount(auth.account.id);
    await onAccountDeleted?.(auth.account.id);
    logger("account_deleted", { accountId: auth.account.id });
    return { status: 200, body: { deleted: true } };
  }

  /**
   * Punkt 154: zmiana hasła. Wcześniej brakowało jej w ogóle — po
   * przejęciu hasła nie było jak odzyskać kontroli, a żywe sesje
   * (do 10, TTL 7 dni) działały dalej. Po zmianie unieważniamy
   * WSZYSTKIE sesje konta i wydajemy świeżą tylko temu urządzeniu.
   * Błędne obecne hasło: 403 CURRENT_PASSWORD_WRONG (sesja ważna,
   * więc to nie 401); nowe słabe: 400 WEAK_PASSWORD; to samo co
   * obecne: 400 PASSWORD_UNCHANGED.
   */
  async function changePassword(token, { currentPassword, newPassword } = {}) {
    const auth = await authenticate(token);
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    if (!validatePassword(newPassword)) {
      return { status: 400, body: { error: "WEAK_PASSWORD" } };
    }
    const ok =
      typeof currentPassword === "string" &&
      (await verifyPassword(currentPassword, auth.account.passwordHash));
    if (!ok) {
      logger("password_change_rejected", { accountId: auth.account.id });
      return { status: 403, body: { error: "CURRENT_PASSWORD_WRONG" } };
    }
    if (newPassword === currentPassword) {
      return { status: 400, body: { error: "PASSWORD_UNCHANGED" } };
    }
    const updated = await db.updateAccount(auth.account.id, {
      passwordHash: await hashPassword(newPassword),
    });
    const sessionsRevoked = db.deleteSessionsForAccount
      ? await db.deleteSessionsForAccount(auth.account.id)
      : 0;
    const fresh = await issueSession(updated);
    logger("password_changed", {
      accountId: auth.account.id,
      sessionsRevoked,
    });
    return {
      status: 200,
      body: {
        token: fresh,
        account: publicAccount(updated, now()),
        sessionsRevoked,
      },
    };
  }


  /**
   * Punkt 156: zarządzanie sesjami konta. Wcześniej użytkownik nie
   * widział żywych sesji (do 10, TTL 7 dni) i nie mógł unieważnić
   * jednej ani wszystkich pozostałych — tylko wylogować bieżącą albo
   * zmienić hasło (unieważnia też bieżącą i wydaje świeżą). Lista
   * zwraca wyłącznie id sesji i daty utworzenia/wygasnięcia oraz flagę
   * bieżącej; hash tokenu nigdy nie wychodzi, a adresu IP/urządzenia
   * sesje w ogóle nie przechowują (minimalizacja danych).
   */
  async function listSessions(token) {
    const auth = await authenticate(token);
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    const all = db.listSessionsForAccount
      ? await db.listSessionsForAccount(auth.account.id)
      : [];
    const live = [];
    for (const s of all) {
      if (s.expiresAt <= now()) {
        if (s.tokenHash) await db.deleteSessionByTokenHash(s.tokenHash);
      } else {
        live.push(s);
      }
    }
    live.sort((a, b) => (b.createdAt ?? 0) - (a.createdAt ?? 0));
    return {
      status: 200,
      body: {
        sessions: live.map((s) => ({
          id: s.id,
          createdAt: s.createdAt,
          expiresAt: s.expiresAt,
          current: s.id === auth.session.id,
        })),
      },
    };
  }

  /** Punkt 156: unieważnienie jednej, niebieżącej sesji własnego konta. */
  async function revokeSession(token, sessionId) {
    const auth = await authenticate(token);
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    const id = typeof sessionId === "string" ? sessionId.trim() : "";
    if (!id || id.length > 128) {
      return { status: 404, body: { error: "SESSION_NOT_FOUND" } };
    }
    if (id === auth.session.id) {
      // Bieżącą sesję kończy wylogowanie, nie ta operacja — inaczej
      // klient mógłby sam się wyrzucić bez komunikatu o wylogowaniu.
      return { status: 400, body: { error: "CURRENT_SESSION" } };
    }
    const removed = db.deleteSessionForAccount
      ? await db.deleteSessionForAccount(auth.account.id, id)
      : false;
    if (!removed) {
      // Ten sam błąd dla nieistniejącej i cudzej sesji (bez ujawniania).
      return { status: 404, body: { error: "SESSION_NOT_FOUND" } };
    }
    logger("session_revoked", { accountId: auth.account.id });
    return { status: 200, body: { revoked: true, sessionsRevoked: 1 } };
  }

  /** Punkt 156: unieważnienie wszystkich sesji poza bieżącą. */
  async function revokeOtherSessions(token) {
    const auth = await authenticate(token);
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    const sessionsRevoked = db.deleteOtherSessionsForAccount
      ? await db.deleteOtherSessionsForAccount(
          auth.account.id, auth.session.id)
      : 0;
    logger("other_sessions_revoked", {
      accountId: auth.account.id,
      sessionsRevoked,
    });
    return { status: 200, body: { revoked: true, sessionsRevoked } };
  }

  /**
   * Punkt 157: zmiana adresu e-mail konta. Wcześniej adresu nie dało
   * się zmienić w ogóle — utrata skrzynki oznaczała utratę identyfikatora
   * logowania na zawsze. Wymaga ważnej sesji i obecnego hasła (403
   * CURRENT_PASSWORD_WRONG), nowy adres 3–254 i poprawny format (400
   * INVALID_EMAIL), inny niż obecny (400 EMAIL_UNCHANGED), wolny
   * (409 EMAIL_TAKEN; hasło sprawdzane przed zajętością, żeby zalogowane
   * konto nie sondowało cudzych adresów bez znajomości hasła).
   * Po zmianie unieważniamy WSZYSTKIE sesje i wydajemy świeżą tylko
   * temu urządzeniu (jak przy zmianie hasła), a rolę moderatora
   * przeliczamy z env dla nowego adresu (jak przy logowaniu).
   * Uczciwe ograniczenie: serwer nie ma dostawcy poczty, więc NIE
   * wysyła maila potwierdzającego na nowy adres — UI mówi o tym wprost
   * i każe sprawdzić pisownię; logowanie od razu używa nowego adresu.
   */
  async function changeEmail(token, { newEmail, currentPassword } = {}) {
    const auth = await authenticate(token);
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    const normalized = normalizeEmail(newEmail);
    if (!validateEmail(normalized)) {
      return { status: 400, body: { error: "INVALID_EMAIL" } };
    }
    if (normalized === auth.account.email) {
      return { status: 400, body: { error: "EMAIL_UNCHANGED" } };
    }
    const ok =
      typeof currentPassword === "string" &&
      (await verifyPassword(currentPassword, auth.account.passwordHash));
    if (!ok) {
      logger("email_change_rejected", { accountId: auth.account.id });
      return { status: 403, body: { error: "CURRENT_PASSWORD_WRONG" } };
    }
    const owner = await db.getAccountByEmail(normalized);
    if (owner && owner.id !== auth.account.id) {
      return { status: 409, body: { error: "EMAIL_TAKEN" } };
    }
    const role = moderatorEmails.has(normalized)
      ? "moderator"
      : auth.account.role === "moderator"
        ? "user"
        : auth.account.role;
    let updated;
    try {
      updated = await db.updateAccount(auth.account.id, {
        email: normalized,
        role,
      });
    } catch (err) {
      if (err.code === "EMAIL_TAKEN") {
        return { status: 409, body: { error: "EMAIL_TAKEN" } };
      }
      throw err;
    }
    const sessionsRevoked = db.deleteSessionsForAccount
      ? await db.deleteSessionsForAccount(auth.account.id)
      : 0;
    const fresh = await issueSession(updated);
    logger("email_changed", {
      accountId: auth.account.id,
      sessionsRevoked,
    });
    return {
      status: 200,
      body: {
        token: fresh,
        account: publicAccount(updated, now()),
        sessionsRevoked,
      },
    };
  }

  /**
   * Punkt 118: weryfikacja 18+ przez adapter. Zapisujemy tylko status,
   * metodę i ważność; proof nie trafia do bazy ani logów. Po sukcesie
   * wydajemy świeży token z claimem ageVerified (stara sesja kasowana).
   */
  async function verifyAge(token, proof) {
    const auth = await authenticate(token);
    if (!auth) return { status: 401, body: { error: "UNAUTHENTICATED" } };
    if (!ageAdapter) {
      return { status: 503, body: { error: "AGE_PROVIDER_NOT_CONFIGURED" } };
    }
    const result = await ageAdapter.verify(auth.account.id, proof);
    await db.addAgeVerification({
      accountId: auth.account.id,
      status: result.verified ? "verified" : "rejected",
      method: result.method ?? "provider",
      verifiedAt: result.verified ? now() : null,
      expiresAt: result.verified ? result.expiresAt : null,
    });
    if (!result.verified) {
      logger("age_verification_rejected", {
        accountId: auth.account.id,
        method: result.method ?? "provider",
      });
      return {
        status: 403,
        body: { error: "AGE_NOT_VERIFIED", ageMode: ageAdapter.mode },
      };
    }
    const updated = await db.updateAccount(auth.account.id, {
      ageVerified: true,
      ageMethod: result.method,
      ageExpiresAt: result.expiresAt,
    });
    await db.deleteSessionByTokenHash(tokenHash(token));
    const fresh = await issueSession(updated);
    logger("age_verified", { accountId: auth.account.id, method: result.method });
    return {
      status: 200,
      body: {
        ageVerified: true,
        method: result.method,
        expiresAt: result.expiresAt,
        token: fresh,
        account: publicAccount(updated, now()),
      },
    };
  }

  /** Egzekwowanie bana/blokady przy AUTH WS (też dla sub spoza kont). */
  async function isAccountSuspended(accountId) {
    // Punkt 128: zawieszenie id (ban/block z moderacji) działa też dla
    // tokenów invite bez konta i po usunięciu konta (anty-ucieczka od bana).
    if (db.isIdSuspended && (await db.isIdSuspended(accountId, now()))) {
      return true;
    }
    const account = await db.getAccountById(accountId);
    return account ? isSuspended(account, now()) : false;
  }

  return {
    register,
    login,
    logout,
    me,
    exportAccount,
    deleteMe,
    changePassword,
    listSessions,
    revokeSession,
    revokeOtherSessions,
    changeEmail,
    verifyAge,
    authenticate,
    isAccountSuspended,
    issueSession,
  };
}

export function bearerToken(req) {
  const auth = req.headers?.authorization ?? req.headers?.Authorization ?? "";
  return auth.startsWith("Bearer ") ? auth.slice(7).trim() : "";
}

const sendJson = (res, status, body) => {
  res.writeHead(status, { "content-type": "application/json; charset=utf-8" });
  res.end(JSON.stringify(body));
};

/** Handler HTTP /auth/* do podpięcia w index.js. true = obsłużone. */
export async function handleAccountsRequest(service, req, res, readJsonBody) {
  const path = (req.url ?? "").split("?")[0];
  const token = bearerToken(req);
  let out = null;
  if (req.method === "POST" && path === "/auth/register") {
    out = await service.register((await readJsonBody(req)) ?? {});
  } else if (req.method === "POST" && path === "/auth/login") {
    out = await service.login((await readJsonBody(req)) ?? {});
  } else if (req.method === "POST" && path === "/auth/logout") {
    out = await service.logout(token);
  } else if (req.method === "GET" && path === "/auth/me") {
    out = await service.me(token);
  } else if (req.method === "GET" && path === "/auth/export") {
    out = await service.exportAccount(token);
  } else if (req.method === "DELETE" && path === "/auth/me") {
    out = await service.deleteMe(token);
  } else if (req.method === "POST" && path === "/auth/password") {
    out = await service.changePassword(token, (await readJsonBody(req)) ?? {});
  } else if (req.method === "GET" && path === "/auth/sessions") {
    out = await service.listSessions(token);
  } else if (req.method === "POST" && path === "/auth/sessions/revoke-others") {
    out = await service.revokeOtherSessions(token);
  } else if (req.method === "DELETE" && path.startsWith("/auth/sessions/")) {
    let sessionId = "";
    try {
      sessionId = decodeURIComponent(path.slice("/auth/sessions/".length));
    } catch {
      sessionId = "";
    }
    out = await service.revokeSession(token, sessionId);
  } else if (req.method === "POST" && path === "/auth/email") {
    out = await service.changeEmail(token, (await readJsonBody(req)) ?? {});
  } else if (req.method === "POST" && path === "/auth/age/verify") {
    const body = (await readJsonBody(req)) ?? {};
    out = await service.verifyAge(token, body.proof);
  } else {
    return false;
  }
  sendJson(res, out.status, out.body);
  return true;
}
