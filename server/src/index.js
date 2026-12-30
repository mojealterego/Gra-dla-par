// Serwer sesji Gra dla Par (punkt 34 etap 1 + punkt 80: e2e lokalnie).
// Health + WebSocket relay zdarzeń gry w pokojach w pamięci, rate limiting,
// logi bez danych wrażliwych. Bez kont/weryfikacji 18+ online jest zamknięte
// (fail-closed) — patrz auth.js i docs/SERVER_ROADMAP.md.
// Punkt 82: claimy tokenu zaproszenia (etap 1) trafiają do weryfikacji.
// Punkt 80: /health w formacie klucz=wartość (zgodnie z ServerAdapter.kt,
// wcześniej JSON nie pasował do klienta), potwierdzenia AUTH (AGE_VERIFIED)
// i ROOM_JOIN, oraz jawny tryb dev do testów lokalnych (nigdy w produkcji).
// Punkt 106: autorytatywny stan gry (gameState.js) — GAME_EVENT jest
// walidowany (tura/tryb free, expectedVersion, delta wyniku, whitelist
// pól, limity), przyjęty ruch rozsyła GAME_STATE z podpisanym snapshotem
// do wszystkich członków pokoju, też nadawcy; ROOM_JOIN zwraca snapshot,
// a f.snapshot od klienta odtwarza stan po failoverze na drugi węzeł.
// Punkt 107: sygnalizacja WebRTC (rtc.js) — relay RTC_OFFER/RTC_ANSWER/
// RTC_ICE tylko w pokoju i tylko przy aktywnej zgodzie CAMERA_CONSENT
// obu stron; RTC_CONFIG zwraca ICE z env (TURN tylko zalogowanemu).
// Punkt 131: /billing/* tylko z sesją konta, plan zapisywany na koncie.
// Punkt 132: TURN efemeryczny HMAC-SHA1 (TURN_SECRET), bez statycznych
// poświadczeń. Punkt 133: matchmaking losowy QUEUE_JOIN/QUEUE_LEAVE/
// MATCH_FOUND (matchmaking.js) — 18+ z konta/dostawcy, zgody, blokady.
import { createServer } from "node:http";
import { randomUUID } from "node:crypto";
import { WebSocketServer } from "ws";
import { AgeVerification, verifySessionClaims } from "./auth.js";
import { verifySnapshot } from "./gameState.js";
import { log } from "./logger.js";
import { decodeMessage, encodeMessage, errorMessage, PROTOCOL_VERSION } from "./protocol.js";
import { RateLimiter } from "./rateLimit.js";
import { RoomRegistry } from "./rooms.js";
import { iceServersFromEnv, turnConfigured, validateRtcFields } from "./rtc.js";
// Punkt 88-89: darmowe modele LLM + dynamiczny routing (koszt 0 zl).
// Klucze providerow tylko z env backendu; brak kluczy = tryb mock.
import { LlmRouter } from "./llmRouter.js";
import { handleLlmRequest, readBody } from "./llmHttp.js";
// Punkt 97: billing (punkt 96) obok /llm. Produkcja: tokeny MOCK-
// odrzucane, a bez weryfikatora Play Developer API plan NIE jest
// nadawany (fail-closed). Poza produkcja: mock do testow lokalnych.
import { createBillingService, handleBillingRequest, mockVerifier } from "./billing.js";
// Punkt 142: produkcyjny weryfikator Play Developer API
// (subscriptionsv2.get, service account tylko z env, fail-closed).
import { createPlayVerifier } from "./playVerifier.js";
// Punkt 116: konta + Postgres/pamięć (db.js, accounts.js), sesje serwerowe
// z hashem tokenu; punkt 117: kolejka moderacji; punkt 118: adapter 18+.
// Tokeny invite etap 1 działają bez zmian (bez sid, ścieżka w AUTH poniżej).
import { createDb } from "./db.js";
import {
  ageVerifiedNow,
  createAccountsService,
  effectivePlan,
  handleAccountsRequest,
} from "./accounts.js";
import { Moderation, handleModerationRequest } from "./moderation.js";
import { MatchQueue } from "./matchmaking.js";
import { filterChat } from "./chatFilter.js";
import { ageHealthMode, createAgeAdapter } from "./ageVerification.js";
// Punkt 145: walidacja konfiguracji reklam AdMob z env (fail-closed;
// ID tylko w env/manifest aplikacji, health pokazuje tylko status).
import { adsConfigFromEnv, adsPublicConfig } from "./adsConfig.js";

// Punkt 128 (audyt): liczby z env walidowane i przycinane — NaN w limicie
// oznaczał brak limitu, NaN w AUTH_TIMEOUT_MS brak timeoutu AUTH.
const envInt = (name, fallback, min, max) => {
  const n = Math.floor(Number(process.env[name]));
  return Number.isFinite(n) && n >= min && n <= max ? n : fallback;
};
const port = envInt("PORT", 8080, 1, 65535);
// Za proxy (Render/Oracle LB) remoteAddress to proxy — wszyscy gracze
// dzieliliby jeden kubełek rate limitu. TRUST_PROXY=1 włącza X-Forwarded-For;
// włączaj TYLKO gdy serwer stoi za zaufanym proxy, inaczej nagłówek da się
// sfałszować i obejść limit per IP.
const trustProxy = process.env.TRUST_PROXY === "1";
const clientIp = (req) => {
  if (trustProxy) {
    const forwarded = String(req.headers?.["x-forwarded-for"] ?? "")
      .split(",")[0].trim();
    if (forwarded && forwarded.length <= 64) return forwarded;
  }
  return req.socket?.remoteAddress ?? "unknown";
};
const secret = process.env.SESSION_SECRET ?? "";
if (secret.length < 32) {
  log("startup_refused", { reason: "SESSION_SECRET missing or too short" });
  process.exit(1);
}
const devAuth = process.env.ALLOW_DEV_AUTH === "1";
if (devAuth && process.env.NODE_ENV === "production") {
  log("startup_refused", { reason: "ALLOW_DEV_AUTH forbidden in production" });
  process.exit(1);
}
const ageVerification = new AgeVerification(
  process.env.AGE_VERIFICATION_PROVIDER ?? "",
  devAuth
);
const limiter = new RateLimiter(envInt("RATE_LIMIT_PER_MINUTE", 120, 1, 100_000));
// Punkt 87: dwa bezpłatne węzły, jeden system. Oracle = główny (24/7),
// Render = zapasowy (zasypia po 15 min). Klient próbuje główny, przy
// błędzie przełącza na zapasowy i odtwarza pokój po tym samym kodzie.
// Tokeny invite działają na obu, bo SESSION_SECRET jest wspólny (env).
const nodeName = (process.env.NODE_NAME ?? "local").replace(/[^a-z0-9-]/gi, "").slice(0, 32) || "local";
const nodeRole = ["primary", "fallback"].includes(process.env.NODE_ROLE) ? process.env.NODE_ROLE : "local";
const rooms = new RoomRegistry(envInt("MAX_ROOMS", 10_000, 1, 1_000_000));
// Punkt 128: rejestr żywych gniazd per konto — ban/block/usunięcie konta
// zamyka też aktywne połączenie WS, nie tylko sesje HTTP.
const socketsByAccount = new Map(); // accountId -> Set<socket>
const closeAccountSockets = (accountId) => {
  for (const socket of socketsByAccount.get(accountId) ?? []) {
    try { socket.close(4003, "account_suspended"); } catch { /* już zamknięte */ }
  }
};
const llmRouter = new LlmRouter({ logger: log });
const billingProduction = process.env.NODE_ENV === "production";
// Punkt 133: kolejka losowego dopasowania (w pamięci węzła, jak pokoje;
// failover = klient wchodzi do kolejki na drugim węźle od nowa).
const matchQueue = new MatchQueue();
const queueEntries = new Map(); // accountId -> { sendFn, assignRoom, idem }

// Punkt 116: DATABASE_URL ustawiony, a baza niedostępna = odmowa startu
// (ciche przejście na pamięć gubiłoby konta). Bez DATABASE_URL: pamięć.
let db;
try {
  db = await createDb({
    databaseUrl: process.env.DATABASE_URL ?? "",
    ssl: process.env.DATABASE_SSL === "1",
  });
} catch {
  log("startup_refused", { reason: "DATABASE_URL configured but database unreachable" });
  process.exit(1);
}
const ageAdapter = createAgeAdapter(process.env);
const moderation = new Moderation(90, { db });
// Punkt 138: trwałe blokady z bazy do cache przed przyjęciem połączeń
// (restart/failover nie gubi blokad; bez DATABASE_URL lista jest pusta).
await moderation.hydrateBlocks().catch(() => {
  log("blocks_hydrate_failed", {});
});
const moderatorEmails = new Set(
  (process.env.MODERATOR_EMAILS ?? "")
    .split(",")
    .map((e) => e.trim().toLowerCase())
    .filter(Boolean)
);
const accountsService = createAccountsService({
  db,
  secret,
  ageAdapter,
  moderatorEmails,
  logger: log,
  onAccountDeleted: (accountId) => {
    moderation.forgetAccount(accountId);
    closeAccountSockets(accountId);
  },
});
const authLimiter = new RateLimiter(
  envInt("AUTH_RATE_LIMIT_PER_MINUTE", 30, 1, 100_000)
);
// Punkt 131: billing w trybie kontowym — bez sesji konta handler zwraca
// 401, plan ląduje na koncie w db. Produkcja nadal fail-closed do czasu
// weryfikatora Play Developer API (mock tokeny odrzucane).
const playVerifier = createPlayVerifier({ logger: log });
// Punkt 145: komplet ADMOB_* z env albo reklamy wyłączone; błędna
// konfiguracja logowana kodem powodu (bez wartości ID).
const adsConfig = adsConfigFromEnv(process.env);
log("ads_config", { mode: adsConfig.mode, reason: adsConfig.reason });
const billingService = createBillingService({
  production: billingProduction,
  // Produkcja: tylko Play Developer API (brak konfiguracji = odmowa).
  // Dev: prawdziwy weryfikator, gdy PLAY_* ustawione, inaczej mock.
  verifier: billingProduction || playVerifier.configured
    ? playVerifier.verifier
    : mockVerifier(),
  accounts: accountsService,
  db,
  logger: log,
});
// /llm: token konta weryfikujemy statusem wieku konta (118), token
// invite/dev jak dotąd przez AgeVerification z auth.js.
const llmAgeVerification = {
  async verify(accountId, proof, claims) {
    if (claims?.sid) {
      // Punkt 128: token konta po wylogowaniu/banie/usunięciu nie działa
      // też na /llm — sesja (sid) musi istnieć i należeć do konta.
      const session = db.getSessionById ? await db.getSessionById(claims.sid) : null;
      if (!session || session.accountId !== accountId ||
          session.expiresAt <= Date.now()) {
        return { verified: false, reason: "SESSION_REVOKED" };
      }
      const account = await db.getAccountById(accountId);
      const suspended = await accountsService.isAccountSuspended(accountId);
      return {
        verified:
          !suspended &&
          (ageVerifiedNow(account) ||
            (await ageVerification.verify(accountId, proof, claims)).verified),
      };
    }
    return ageVerification.verify(accountId, proof, claims);
  },
};
const readJsonBody = async (r) => {
  const text = await readBody(r);
  if (text === null) return null;
  try { return JSON.parse(text); } catch { return null; }
};

// Punkt 124 (audyt): nagłówki bezpieczeństwa na każdej odpowiedzi HTTP
// (API nie jest stroną — nosniff/no-store/frame-deny, bez CORS: klientem
// jest aplikacja natywna, nie przeglądarka).
const SECURITY_HEADERS = {
  "x-content-type-options": "nosniff",
  "x-frame-options": "DENY",
  "cache-control": "no-store",
  "referrer-policy": "no-referrer",
  // Punkt 128: API JSON, nie strona — CSP/CORP zamykają osadzanie i odczyt
  // cross-origin; CORS świadomie brak (klient natywny).
  "content-security-policy": "default-src 'none'; frame-ancestors 'none'",
  "cross-origin-resource-policy": "same-origin",
};
// Punkt 128: POST z body tylko jako JSON (proste żądania cross-origin
// text/plain z przeglądarki nie przejdą; klient natywny wysyła JSON).
const isJsonRequest = (req) =>
  String(req.headers?.["content-type"] ?? "")
    .toLowerCase().startsWith("application/json");
const httpServer = createServer(async (req, res) => {
  for (const [k, v] of Object.entries(SECURITY_HEADERS)) res.setHeader(k, v);
  try {
    await handleHttp(req, res);
  } catch {
    // Punkt 128: błąd handlera (np. baza padła w /llm) = 500, nie crash
    // procesu przez unhandled rejection i wiszące żądanie.
    log("http_error", { path: (req.url ?? "").split("?")[0], method: req.method });
    if (!res.headersSent) {
      res.writeHead(500, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "INTERNAL" }));
    } else if (!res.writableEnded) {
      res.end();
    }
  }
});

async function handleHttp(req, res) {
  if (req.method === "POST" && req.url === "/llm") {
    if (!isJsonRequest(req)) {
      res.writeHead(415, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "UNSUPPORTED_MEDIA_TYPE" }));
      return;
    }
    if (!limiter.allow(clientIp(req))) {
      res.writeHead(429, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "RATE_LIMITED" }));
      return;
    }
    const bodyText = await readBody(req);
    if (bodyText === null) {
      res.writeHead(413, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "PAYLOAD_TOO_LARGE" }));
      return;
    }
    const out = await handleLlmRequest({
      headers: req.headers, bodyText, secret, ageVerification: llmAgeVerification, router: llmRouter,
      // Plan konta z bazy, nie ze starego claimu; invite z claimu.
      resolvePlan: async (claims) => {
        if (!claims?.sid) return claims?.plan ?? "free";
        const account = await db.getAccountById(claims.sub);
        // Punkt 150: wygasły plan nie daje limitów LLM.
        return effectivePlan(account);
      },
    });
    res.writeHead(out.status, { "content-type": "application/json; charset=utf-8" });
    res.end(JSON.stringify(out.json));
    return;
  }
  if (req.method === "POST" && (req.url === "/billing/verify" || req.url === "/billing/restore")) {
    if (!isJsonRequest(req)) {
      res.writeHead(415, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "UNSUPPORTED_MEDIA_TYPE" }));
      return;
    }
    // Punkt 131: endpoint konta — ostrzejszy limit jak /auth/*.
    if (!authLimiter.allow(clientIp(req))) {
      res.writeHead(429, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "RATE_LIMITED" }));
      return;
    }
    if (await handleBillingRequest(billingService, req, res, readJsonBody)) return;
  }
  // Punkt 116/118: konta i weryfikacja 18+ (osobny, ostrzejszy limit).
  if ((req.url ?? "").startsWith("/auth/")) {
    if (req.method === "POST" && !isJsonRequest(req)) {
      res.writeHead(415, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "UNSUPPORTED_MEDIA_TYPE" }));
      return;
    }
    if (!authLimiter.allow(clientIp(req))) {
      res.writeHead(429, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "RATE_LIMITED" }));
      return;
    }
    try {
      if (await handleAccountsRequest(accountsService, req, res, readJsonBody)) return;
    } catch {
      log("accounts_error", { path: (req.url ?? "").split("?")[0] });
      if (!res.headersSent) {
        res.writeHead(500, { "content-type": "application/json" });
        res.end(JSON.stringify({ error: "INTERNAL" }));
      }
      return;
    }
  }
  // Punkt 117: kolejka moderacji (tylko moderator, fail-closed).
  if ((req.url ?? "").startsWith("/moderation/")) {
    if (req.method === "POST" && !isJsonRequest(req)) {
      res.writeHead(415, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "UNSUPPORTED_MEDIA_TYPE" }));
      return;
    }
    if (!limiter.allow(clientIp(req))) {
      res.writeHead(429, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "RATE_LIMITED" }));
      return;
    }
    try {
      const handled = await handleModerationRequest(
        {
          moderation,
          accounts: accountsService,
          moderatorToken: process.env.MODERATOR_TOKEN ?? "",
          logger: log,
          onAction: (result, action) => {
            if (action === "block" || action === "ban") {
              closeAccountSockets(result.report.reportedId);
            }
          },
        },
        req, res, readJsonBody
      );
      if (handled) return;
    } catch {
      log("moderation_error", { path: (req.url ?? "").split("?")[0] });
      if (!res.headersSent) {
        res.writeHead(500, { "content-type": "application/json" });
        res.end(JSON.stringify({ error: "INTERNAL" }));
      }
      return;
    }
  }
  if ((req.method === "GET" || req.method === "HEAD") && req.url === "/health") {
    // Format klucz=wartość: dokładnie to parsuje ServerAdapter.parseHealth.
    res.writeHead(200, { "content-type": "text/plain; charset=utf-8" });
    // Punkty 106-107: dodatkowe pola health (addytywne; poświadczenia
    // TURN nigdy tu nie trafiają, tylko fakt skonfigurowania).
    res.end(`status=ok\nprotocol=${PROTOCOL_VERSION}\nnode=${nodeName}\nrole=${nodeRole}\nrooms=${rooms.rooms.size}\nllm=${llmRouter.hasProviders ? "ready" : "mock"}\nbilling=${playVerifier.configured ? "play" : billingProduction ? "not_configured" : "mock"}\nauthoritative=1\nwebrtc=signaling\nturn=${turnConfigured() ? "configured" : "missing"}\naccounts=${db.mode}\nmoderation=ready\nmatchmaking=ready\nage=${ageHealthMode(ageAdapter, process.env)}\nads=${adsConfig.mode}\n`);
    return;
  }
  // Punkt 145: publiczny status konfiguracji reklam (bez ID).
  if ((req.method === "GET" || req.method === "HEAD") && req.url === "/config/ads") {
    if (!limiter.allow(clientIp(req))) {
      res.writeHead(429, { "content-type": "application/json" });
      res.end(JSON.stringify({ error: "RATE_LIMITED" }));
      return;
    }
    res.writeHead(200, { "content-type": "application/json; charset=utf-8" });
    res.end(req.method === "HEAD" ? "" : JSON.stringify(adsPublicConfig(adsConfig)));
    return;
  }
  res.writeHead(404, { "content-type": "text/plain; charset=utf-8" });
  res.end("error=NOT_FOUND\n");
}

const wss = new WebSocketServer({ server: httpServer, maxPayload: 16_384 });

// Punkt 106: pełny snapshot stanu jako GAME_STATE od serwera.
const gameStateMessage = (room, idempotencyKey) =>
  encodeMessage("GAME_STATE", idempotencyKey, room.state.snapshotFields(secret), {
    session: room.id,
    sender: "server",
  });

let serverSeq = 0;
const serverIdem = () => `srv-${++serverSeq}`;

// Punkt 128: limity połączeń WS — łącznie i per IP (flood gniazd bez AUTH
// trzymał pamięć i miejsca; rate limit wiadomości tego nie łapał).
const MAX_WS_CONNECTIONS = envInt("MAX_WS_CONNECTIONS", 2000, 1, 100_000);
const MAX_WS_PER_IP = envInt("MAX_WS_PER_IP", 20, 1, 10_000);
const wsPerIp = new Map();

wss.on("connection", (socket, req) => {
  const ip = clientIp(req);
  const ipCount = (wsPerIp.get(ip) ?? 0) + 1;
  if (wss.clients.size > MAX_WS_CONNECTIONS || ipCount > MAX_WS_PER_IP) {
    try { socket.close(1013, "server_busy"); } catch { /* cisza */ }
    return;
  }
  wsPerIp.set(ip, ipCount);
  socket.on("error", () => { /* błąd gniazda nie wywraca procesu */ });
  socket.on("close", () => {
    const left = (wsPerIp.get(ip) ?? 1) - 1;
    if (left <= 0) wsPerIp.delete(ip); else wsPerIp.set(ip, left);
    if (accountId) {
      socketsByAccount.get(accountId)?.delete(socket);
      if (socketsByAccount.get(accountId)?.size === 0) {
        socketsByAccount.delete(accountId);
      }
    }
  });
  let accountId = null;
  let roomId = null;
  // Punkt 133: rodzaj AUTH i 18+ dopuszczające losowe parowanie.
  // Token invite (etap 1) NIE otwiera matchmakingu losowego — do tego
  // trzeba konta z weryfikacją dostawcy (albo lokalnego trybu dev).
  let authKind = null; // "account" | "invite" | "dev"
  let randomAgeVerified = false;
  // Punkt 124 (audyt): gniazdo bez AUTH nie może wisieć bez końca, a martwe
  // połączenie nie może trzymać miejsca w pokoju — timeout AUTH (domyślnie
  // 30 s, env AUTH_TIMEOUT_MS) + heartbeat ping/pong co 30 s.
  socket.isAlive = true;
  socket.on("pong", () => { socket.isAlive = true; });
  const authTimeoutMs = envInt("AUTH_TIMEOUT_MS", 30_000, 0, 600_000);
  const authTimer = authTimeoutMs > 0 ? setTimeout(() => {
    if (!accountId) socket.terminate();
  }, authTimeoutMs) : null;
  authTimer?.unref?.();
  socket.on("close", () => { if (authTimer) clearTimeout(authTimer); });
  // Punkt 128: wysyłka tylko do otwartego gniazda; wolny klient z dużym
  // buforem wychodzącym jest odcinany zamiast zjadać pamięć serwera.
  const sendFn = (text) => {
    if (socket.readyState !== 1) return;
    if (socket.bufferedAmount > 1_000_000) { socket.terminate(); return; }
    try { socket.send(text); } catch { /* gniazdo w zamykaniu */ }
  };

  const leaveRoom = (idem) => {
    if (!roomId || !accountId) return;
    // Reconnect tego samego konta na nowym gnieździe przejmuje członkostwo;
    // późne close starego gniazda nie może wyrzucić gracza z pokoju.
    const current = rooms.get(roomId);
    if (current && current.members.get(accountId) !== sendFn) {
      roomId = null;
      return;
    }
    const { room, turnChanged } = rooms.leave(roomId, accountId);
    roomId = null;
    // Tura przeszła na następnego obecnego: pozostali dostają nowy stan.
    if (room && turnChanged) room.broadcast(gameStateMessage(room, idem));
  };

  // Punkt 128: po BLOCK/REPORT w trakcie gry relay kontaktu też ustaje
  // (zgłoszenie auto-blokuje, ale oboje zostawali w pokoju z czatem).
  const blockedInRoom = (room) => {
    for (const memberId of room.members.keys()) {
      if (memberId !== accountId &&
          (moderation.isBlocked(accountId, memberId) ||
           moderation.isBlocked(memberId, accountId))) return true;
    }
    return false;
  };

  socket.on("message", async (raw) => {
    try {
      await handleMessage(raw);
    } catch {
      // Punkt 128: błąd (np. baza w AUTH/REPORT) = ERROR do klienta,
      // nie unhandled rejection wywracający proces dla wszystkich pokoi.
      log("ws_handler_error", { accountId });
      sendFn(errorMessage("INTERNAL"));
    }
  });

  async function handleMessage(raw) {
    if (!limiter.allow(ip)) {
      sendFn(errorMessage("RATE_LIMITED"));
      return;
    }
    const message = decodeMessage(raw.toString("utf8"));
    if (!message) {
      sendFn(errorMessage("BAD_REQUEST"));
      return;
    }
    if (message.version !== PROTOCOL_VERSION) {
      sendFn(errorMessage("UNSUPPORTED_VERSION", message.idempotencyKey));
      return;
    }
    if (message.type === "PING") {
      sendFn(`type=PONG\nv=${PROTOCOL_VERSION}\nidem=${message.idempotencyKey}\n`);
      return;
    }
    if (message.type === "AUTH") {
      // Punkt 128: AUTH tylko raz na gniazdo. Drugi AUTH zmieniał accountId
      // przy żywym członkostwie pokoju starego konta — relay czatu/gadżetu
      // szedł jako nowe konto bez członkostwa, a stare członkostwo wyciekało.
      if (accountId) {
        sendFn(errorMessage("ALREADY_AUTHENTICATED", message.idempotencyKey));
        return;
      }
      const claims = verifySessionClaims(message.fields.token ?? "", secret);
      accountId = claims?.sub ?? null;
      if (!accountId || typeof accountId !== "string" ||
          accountId.length > 64 || /[\n\r=]/.test(accountId)) {
        accountId = null;
        sendFn(errorMessage("UNAUTHENTICATED", message.idempotencyKey));
        return;
      }
      // Punkt 116/117: token konta (sid) wymaga żywej sesji w bazie i
      // konta bez bana/blokady; wiek bierzemy ze statusu konta (118),
      // nie z samego claimu. Token invite etap 1 (bez sid) jak dotąd,
      // ale ban konta o tym samym id też go zatrzymuje.
      let age;
      if (claims.sid) {
        const auth = await accountsService.authenticate(message.fields.token ?? "");
        if (!auth) {
          accountId = null;
          sendFn(errorMessage("UNAUTHENTICATED", message.idempotencyKey));
          return;
        }
        authKind = "account";
        randomAgeVerified =
          ageVerifiedNow(auth.account) || ageVerification.devMode;
        age = {
          verified:
            ageVerifiedNow(auth.account) ||
            (await ageVerification.verify(accountId, message.fields.ageProof, claims)).verified,
        };
      } else {
        authKind = ageVerification.devMode ? "dev" : "invite";
        randomAgeVerified = ageVerification.devMode;
        if (await accountsService.isAccountSuspended(accountId)) {
          accountId = null;
          sendFn(errorMessage("ACCOUNT_SUSPENDED", message.idempotencyKey));
          return;
        }
        age = await ageVerification.verify(
          accountId, message.fields.ageProof, claims
        );
      }
      if (!age.verified) {
        accountId = null;
        authKind = null;
        randomAgeVerified = false;
        sendFn(errorMessage("AGE_NOT_VERIFIED", message.idempotencyKey));
        return;
      }
      if (!socketsByAccount.has(accountId)) socketsByAccount.set(accountId, new Set());
      socketsByAccount.get(accountId).add(socket);
      log("auth_ok", { accountId });
      // Punkt 80: klient musi wiedzieć, że AUTH przeszło.
      sendFn(
        encodeMessage("AGE_VERIFIED", message.idempotencyKey,
          { account: accountId }, { sender: "server" })
      );
      return;
    }
    if (!accountId) {
      sendFn(errorMessage("UNAUTHENTICATED", message.idempotencyKey));
      return;
    }
    // Punkt 117: zgłoszenie i blokada gracza. Zapisujemy tylko kategorię
    // powodu (bez treści czatu); zgłaszający od razu blokuje zgłoszonego.
    // Punkt 138: UNBLOCK zdejmuje wyłącznie własną blokadę (właściciel =
    // uwierzytelnione konto tego gniazda, jak przy BLOCK; bez AUTH wyżej
    // UNAUTHENTICATED), BLOCK_LIST zwraca tylko własne blokady. Audyt
    // block/unblock bez treści czatu; bilety kolejki odświeżane od razu,
    // więc po UNBLOCK dopasowanie jest możliwe, a relay/pokój egzekwują
    // bieżący stan moderacji przy każdej wiadomości (blockedInRoom).
    if (message.type === "BLOCK_LIST") {
      if (Object.keys(message.fields).length > 0) {
        sendFn(errorMessage("VALIDATION", message.idempotencyKey));
        return;
      }
      const list = moderation.blockedList(accountId);
      sendFn(encodeMessage("BLOCK_LIST", message.idempotencyKey, {
        status: "ok",
        count: String(list.length),
        blockedIds: JSON.stringify(list),
      }, { sender: "server" }));
      return;
    }
    if (message.type === "REPORT" || message.type === "BLOCK" ||
        message.type === "UNBLOCK") {
      const target = message.fields.reported ?? message.fields.blocked ??
        message.fields.unblocked ?? "";
      if (!target || target === accountId || target.length > 64 ||
          /[\n\r=]/.test(target)) {
        sendFn(errorMessage("VALIDATION", message.idempotencyKey));
        return;
      }
      const refreshOwnTickets = () => {
        for (const ticket of matchQueue.tickets) {
          if (ticket.playerId === accountId) {
            ticket.blockedIds = new Set(moderation.blockedIds(accountId));
          }
        }
      };
      if (message.type === "BLOCK") {
        const isNew = moderation.block(accountId, target);
        await moderation.persistBlocks();
        if (isNew) await moderation.auditBlockAction("block", accountId, target);
        refreshOwnTickets();
        log("player_blocked", { accountId, targetId: target });
        sendFn(encodeMessage("BLOCK", message.idempotencyKey,
          { status: "blocked", blocked: target,
            blockedIds: JSON.stringify(moderation.blockedList(accountId)) },
          { sender: "server" }));
        return;
      }
      if (message.type === "UNBLOCK") {
        const removed = await moderation.unblock(accountId, target);
        if (removed) {
          await moderation.auditBlockAction("unblock", accountId, target);
        }
        refreshOwnTickets();
        log("player_unblocked", { accountId, targetId: target, removed });
        // Idempotentnie: brak własnej blokady to też status=unblocked
        // (wasBlocked=0) — nie ujawnia, czy cel blokuje wywołującego.
        sendFn(encodeMessage("UNBLOCK", message.idempotencyKey,
          { status: "unblocked", unblocked: target,
            wasBlocked: removed ? "1" : "0",
            blockedIds: JSON.stringify(moderation.blockedList(accountId)) },
          { sender: "server" }));
        return;
      }
      const report = await moderation.submitReport({
        reporterId: accountId,
        reportedId: target,
        sessionId: roomId,
        reasonCategory: message.fields.reasonCategory ?? message.fields.reason,
      });
      log("report_submitted", { accountId, reportId: report.id });
      sendFn(encodeMessage("REPORT", message.idempotencyKey,
        { status: "received", reportId: report.id }, { sender: "server" }));
      return;
    }
    // Punkt 107/132: konfiguracja ICE tylko dla zalogowanego (AUTH
    // powyżej); TURN efemeryczny (HMAC-SHA1 z TURN_SECRET, username
    // "<expiry>:<accountId>") tylko przy TURN_URL+TURN_SECRET.
    if (message.type === "RTC_CONFIG") {
      const iceServers = iceServersFromEnv(process.env, { userId: accountId });
      const turn = iceServers.find((server) => server.username);
      sendFn(encodeMessage("RTC_CONFIG", message.idempotencyKey, {
        iceServers: JSON.stringify(iceServers),
        turnConfigured: turn ? "1" : "0",
        ...(turn
          ? { turnExpiresAt: turn.username.split(":")[0] }
          : {}),
      }, { session: roomId ?? undefined, sender: "server" }));
      return;
    }

    // Punkt 133: matchmaking losowy. Filtry z biletu (gra, audience,
    // płeć/preferencja), zgody jawne w polach, blokady z moderacji,
    // 18+ wyłącznie ze statusu konta/dostawcy albo lokalnego dev —
    // klient nie deklaruje wieku sam (pole ageVerified = VALIDATION).
    // Dopasowanie tworzy pokój i wysyła MATCH_FOUND obu stronom;
    // klient potwierdza ROOM_JOIN session=<room> (dostaje snapshot).
    if (message.type === "QUEUE_LEAVE") {
      if (queueEntries.get(accountId)?.sendFn === sendFn) {
        queueEntries.delete(accountId);
      }
      matchQueue.leave(accountId);
      sendFn(encodeMessage("QUEUE_LEAVE", message.idempotencyKey, {
        status: "left",
      }, { sender: "server" }));
      return;
    }
    if (message.type === "QUEUE_JOIN") {
      const QUEUE_FIELDS = new Set([
        "game", "gameId", "audience", "gender", "genderPreference",
        "consentRandom", "consentGroup", "desiredPlayers",
      ]);
      const gameId = message.fields.gameId ?? message.fields.game ?? "";
      const audience = message.fields.audience ?? "COUPLE";
      const gender = message.fields.gender ?? "UNSPECIFIED";
      const genderPreference = message.fields.genderPreference ?? "ANY";
      const consent = (value) => value === "1" || value === "true";
      const desiredRaw = message.fields.desiredPlayers;
      const desiredPlayers = desiredRaw === undefined
        ? (audience === "GROUP_SWINGERS" ? 4 : 2)
        : Number(desiredRaw);
      if (
        Object.keys(message.fields).some((k) => !QUEUE_FIELDS.has(k)) ||
        !/^[A-Za-z0-9_-]{1,64}$/.test(gameId) || gameId === "unknown" ||
        !["COUPLE", "GROUP_SWINGERS"].includes(audience) ||
        !["FEMALE", "MALE", "NON_BINARY", "UNSPECIFIED"].includes(gender) ||
        !["ANY", "OPPOSITE_GENDER", "SAME_GENDER"].includes(genderPreference) ||
        !Number.isInteger(desiredPlayers) ||
        (audience === "COUPLE" && desiredPlayers !== 2) ||
        (audience === "GROUP_SWINGERS" &&
          (desiredPlayers < 3 || desiredPlayers > 8))
      ) {
        sendFn(errorMessage("VALIDATION", message.idempotencyKey));
        return;
      }
      if (roomId) {
        sendFn(errorMessage("CONFLICT", message.idempotencyKey));
        return;
      }
      // 18+ fail-closed, świeży status konta (ważność/ban mogły się
      // zmienić po AUTH); invite etap 1 nie otwiera losowania.
      let ageOk = randomAgeVerified;
      if (authKind === "account") {
        const account = await db.getAccountById(accountId);
        ageOk = Boolean(account) &&
          (ageVerifiedNow(account) || ageVerification.devMode) &&
          !(await accountsService.isAccountSuspended(accountId));
      }
      if (!ageOk) {
        sendFn(errorMessage("AGE_NOT_VERIFIED", message.idempotencyKey));
        return;
      }
      // Blokady świeże dla wszystkich biletów (BLOCK w trakcie czekania
      // też działa) i czyszczenie biletów bez żywego gniazda.
      matchQueue.tickets = matchQueue.tickets.filter((ticket) =>
        queueEntries.has(ticket.playerId));
      for (const ticket of matchQueue.tickets) {
        ticket.blockedIds = new Set(moderation.blockedIds(ticket.playerId));
      }
      const ticket = {
        playerId: accountId,
        gameId,
        audience,
        partnerKind: "RANDOM",
        gender,
        genderPreference,
        ageVerified: true,
        consentRandom: consent(message.fields.consentRandom),
        consentGroup: consent(message.fields.consentGroup),
        blockedIds: new Set(moderation.blockedIds(accountId)),
        desiredPlayers,
      };
      const result = matchQueue.join(ticket);
      if (result.error) {
        // AGE_NOT_VERIFIED / CONSENT_REQUIRED / QUEUE_FULL / BAD_REQUEST
        sendFn(errorMessage(result.error, message.idempotencyKey));
        return;
      }
      if (!result.matched) {
        queueEntries.set(accountId, {
          sendFn,
          idem: message.idempotencyKey,
          assignRoom: (id) => { roomId = id; },
        });
        log("queue_join", { accountId, gameId, audience });
        sendFn(encodeMessage("QUEUE_JOIN", message.idempotencyKey, {
          status: "waiting",
          game: gameId,
          audience,
          queueSize: String(matchQueue.size),
        }, { sender: "server" }));
        return;
      }
      const partner = result.matched;
      const partnerEntry = queueEntries.get(partner.playerId);
      queueEntries.delete(partner.playerId);
      queueEntries.delete(accountId);
      if (!partnerEntry) {
        sendFn(errorMessage("SERVER_BUSY", message.idempotencyKey));
        return;
      }
      const maxPlayers = audience === "GROUP_SWINGERS"
        ? Math.min(8, Math.max(3, ticket.desiredPlayers,
            partner.desiredPlayers ?? 3))
        : 2;
      const matchRoomId = `match-${randomUUID()}`;
      const { room, full } = rooms.getOrCreate(
        matchRoomId, gameId, maxPlayers, "turn");
      if (full || !room ||
          !room.join(partner.playerId, partnerEntry.sendFn) ||
          !room.join(accountId, sendFn)) {
        if (room) rooms.rooms.delete(matchRoomId);
        sendFn(errorMessage("SERVER_BUSY", message.idempotencyKey));
        partnerEntry.sendFn(errorMessage("SERVER_BUSY", partnerEntry.idem));
        return;
      }
      partnerEntry.assignRoom(matchRoomId);
      roomId = matchRoomId;
      log("match_found", { accountId, partnerId: partner.playerId, gameId, audience });
      const matchFields = (self, other) => ({
        status: "matched",
        room: matchRoomId,
        game: gameId,
        audience,
        player: self,
        partner: other,
        players: "2",
        maxPlayers: String(maxPlayers),
      });
      partnerEntry.sendFn(encodeMessage(
        "MATCH_FOUND", partnerEntry.idem,
        matchFields(partner.playerId, accountId),
        { session: matchRoomId, sender: "server" }));
      sendFn(encodeMessage(
        "MATCH_FOUND", message.idempotencyKey,
        matchFields(accountId, partner.playerId),
        { session: matchRoomId, sender: "server" }));
      partnerEntry.sendFn(gameStateMessage(room, partnerEntry.idem));
      sendFn(gameStateMessage(room, message.idempotencyKey));
      return;
    }
    if (message.type === "ROOM_JOIN" && message.sessionId) {
      const game = message.fields.game ?? "unknown";
      const mode = message.fields.mode ?? "turn";
      if (message.sessionId.length > 256 || game.length > 128 ||
          /[\n\r=]/.test(message.sessionId) || /[\n\r=]/.test(game) ||
          !["turn", "free"].includes(mode)) {
        sendFn(errorMessage("VALIDATION", message.idempotencyKey));
        return;
      }
      // Punkt 124 (audyt): maxPlayers spoza 2..8 albo nie-liczba = VALIDATION
      // (wcześniej NaN przechodził do pojemności pokoju).
      const maxPlayersRaw = message.fields.maxPlayers;
      const maxPlayers = maxPlayersRaw === undefined ? 8 : Number(maxPlayersRaw);
      if (!Number.isInteger(maxPlayers) || maxPlayers < 2 || maxPlayers > 8) {
        sendFn(errorMessage("VALIDATION", message.idempotencyKey));
        return;
      }
      // Punkt 133: wejście do znanego pokoju kasuje bilet losowy.
      if (queueEntries.get(accountId)?.sendFn === sendFn) {
        queueEntries.delete(accountId);
      }
      matchQueue.leave(accountId);
      // Punkt 128: dołączenie do innego pokoju najpierw opuszcza poprzedni
      // (wcześniej członkostwo/zgoda kamery w starym pokoju wyciekały na zawsze).
      if (roomId && roomId !== message.sessionId) leaveRoom(serverIdem());
      const existing = rooms.get(message.sessionId);
      // Punkt 128: blokada działa też w pokoju — zablokowany (w którąkolwiek
      // stronę) nie dołączy do pokoju blokującego mimo znajomości kodu.
      if (existing) {
        for (const memberId of existing.members.keys()) {
          if (memberId !== accountId &&
              (moderation.isBlocked(accountId, memberId) ||
               moderation.isBlocked(memberId, accountId))) {
            sendFn(errorMessage("BLOCKED", message.idempotencyKey));
            return;
          }
        }
      }
      // Zgodność gry istniejącego pokoju (unknown = klient legacy, wolno).
      if (existing && existing.gameId !== "unknown" && game !== "unknown" &&
          existing.gameId !== game) {
        sendFn(errorMessage("GAME_MISMATCH", message.idempotencyKey));
        return;
      }
      const { room, created, full } = rooms.getOrCreate(message.sessionId, game,
        maxPlayers, mode);
      if (full || !room) {
        sendFn(errorMessage("SERVER_BUSY", message.idempotencyKey));
        return;
      }
      const wasEmpty = room.empty;
      // Punkt 106/107: snapshot z poprzedniego węzła. Podpis i zgodność
      // pokoju/gry muszą się zgadzać, inaczej dołączenie jest odrzucane
      // (sfałszowany snapshot nie wpuszcza do pokoju). Odtworzenie tylko
      // do pustego/nowego pokoju albo gdy wersja snapshotu jest wyższa
      // niż bieżąca; poprawny, ale nie nowszy snapshot (np. partner już
      // odtworzył ten sam stan) nie blokuje dołączenia — klient dostaje
      // bieżący stan i f.snapshotRestored=0.
      let snapshotPlain = null;
      let snapshotRestored = null;
      if (message.fields.snapshot) {
        snapshotPlain = verifySnapshot(message.fields.snapshot, secret);
        // Punkt 128: snapshot odtwarza tylko jego uczestnik (turnOrder) —
        // wycieknięty snapshot + kod pokoju nie nadpisuje cudzej gry.
        if (!snapshotPlain || snapshotPlain.roomId !== message.sessionId ||
            !snapshotPlain.turnOrder.includes(accountId) ||
            (snapshotPlain.game !== game && game !== "unknown")) {
          if (created && room.empty) rooms.rooms.delete(message.sessionId);
          log("snapshot_rejected", { accountId, roomId: message.sessionId });
          sendFn(errorMessage("SNAPSHOT_INVALID", message.idempotencyKey));
          return;
        }
        snapshotRestored =
          wasEmpty || snapshotPlain.version > room.state.version;
      }
      if (!room.join(accountId, sendFn)) {
        if (created && room.empty) rooms.rooms.delete(message.sessionId);
        sendFn(errorMessage("CONFLICT", message.idempotencyKey));
        return;
      }
      if (snapshotRestored) {
        room.state.restorePlain(snapshotPlain);
        room.state.addPlayer(accountId);
        log("snapshot_restored", {
          accountId, roomId: message.sessionId, version: room.state.version,
        });
      }
      roomId = message.sessionId;
      log("room_join", { accountId, roomId });
      // Punkt 80: potwierdzenie dołączenia; punkt 106: z pełnym
      // snapshotem stanu (version/turn/scores/data + podpisany token).
      sendFn(encodeMessage("ROOM_JOIN", message.idempotencyKey, {
        status: "joined",
        // Punkt 122: klient poznaje własne id w pokoju — potrzebne do
        // deterministycznej negocjacji WebRTC (inicjator/uprzejmość
        // przy kolizji ofert) i odróżnienia zgody partnera od własnej.
        player: accountId,
        players: String(room.members.size),
        node: nodeName,
        recreated: created ? "1" : "0",
        ...(snapshotRestored === null
          ? {}
          : { snapshotRestored: snapshotRestored ? "1" : "0" }),
        ...room.state.snapshotFields(secret),
      }, { session: roomId, sender: "server" }));
      // Pozostali członkowie widzą zaktualizowaną kolejność tur/skład.
      if (room.members.size > 1) {
        const stateText = gameStateMessage(room, message.idempotencyKey);
        for (const [playerId, send] of room.members) {
          if (playerId !== accountId) send(stateText);
        }
      }
      return;
    }
    if (message.type === "ROOM_LEAVE" && roomId) {
      leaveRoom(message.idempotencyKey);
      return;
    }
    const room = roomId ? rooms.get(roomId) : null;
    // Punkt 106: ruch gry przez autorytatywny stan. Duplikat idem nie
    // stosuje ruchu drugi raz — nadawca dostaje bieżący stan (resync).
    // Odrzucenie = ERROR z kodem i bieżącą wersją, stan bez zmian.
    // Przyjęty ruch: relay GAME_EVENT do pozostałych (jak dotąd) oraz
    // broadcast GAME_STATE do wszystkich, też nadawcy.
    if (message.type === "GAME_EVENT") {
      if (!room) {
        sendFn(errorMessage("NOT_IN_ROOM", message.idempotencyKey));
        return;
      }
      if (room.seen(accountId, message.idempotencyKey)) {
        sendFn(gameStateMessage(room, message.idempotencyKey));
        return;
      }
      const result = room.state.applyEvent(accountId, message.fields);
      if (!result.ok) {
        sendFn(errorMessage(result.code, message.idempotencyKey, {
          version: String(room.state.version),
          turn: room.state.turn ?? "",
        }));
        return;
      }
      room.markSeen(accountId, message.idempotencyKey);
      const eventText = encodeMessage(
        "GAME_EVENT", message.idempotencyKey, message.fields,
        { session: roomId, sender: accountId });
      for (const [playerId, send] of room.members) {
        if (playerId !== accountId) send(eventText);
      }
      room.broadcast(gameStateMessage(room, message.idempotencyKey));
      return;
    }
    // Punkt 107: zgoda na kamerę. Serwer trzyma stan zgód i rozsyła
    // powiadomienie do całego pokoju (też nadawcy jako potwierdzenie);
    // odwołanie (granted=0) natychmiast blokuje dalszy relay RTC.
    if (message.type === "CAMERA_CONSENT") {
      if (!room) {
        sendFn(errorMessage("NOT_IN_ROOM", message.idempotencyKey));
        return;
      }
      const grantedRaw = message.fields.granted;
      if (!["1", "0", "true", "false"].includes(grantedRaw)) {
        sendFn(errorMessage("VALIDATION", message.idempotencyKey));
        return;
      }
      const granted = grantedRaw === "1" || grantedRaw === "true";
      room.setCameraConsent(accountId, granted);
      room.broadcast(encodeMessage("CAMERA_CONSENT", message.idempotencyKey, {
        player: accountId,
        granted: granted ? "1" : "0",
      }, { session: roomId, sender: "server" }));
      return;
    }
    // Punkt 107: sygnalizacja WebRTC punkt-do-punktu w pokoju, tylko gdy
    // nadawca i odbiorca (f.to) mają aktywną zgodę na kamerę.
    if (["RTC_OFFER", "RTC_ANSWER", "RTC_ICE"].includes(message.type)) {
      if (!room) {
        sendFn(errorMessage("NOT_IN_ROOM", message.idempotencyKey));
        return;
      }
      const valid = validateRtcFields(message.type, message.fields);
      if (!valid.ok) {
        sendFn(errorMessage(valid.code, message.idempotencyKey));
        return;
      }
      const to = message.fields.to;
      if (to === accountId) {
        sendFn(errorMessage("VALIDATION", message.idempotencyKey));
        return;
      }
      if (!room.members.has(to)) {
        sendFn(errorMessage("RTC_PEER_NOT_FOUND", message.idempotencyKey));
        return;
      }
      if (moderation.isBlocked(accountId, to) || moderation.isBlocked(to, accountId)) {
        sendFn(errorMessage("BLOCKED", message.idempotencyKey));
        return;
      }
      if (!room.hasCameraConsent(accountId) || !room.hasCameraConsent(to)) {
        sendFn(errorMessage("RTC_NO_CONSENT", message.idempotencyKey, {
          selfConsent: room.hasCameraConsent(accountId) ? "1" : "0",
          peerConsent: room.hasCameraConsent(to) ? "1" : "0",
        }));
        return;
      }
      const delivered = room.relayTo(accountId, message.idempotencyKey, to,
        encodeMessage(message.type, message.idempotencyKey, message.fields,
          { session: roomId, sender: accountId }));
      if (delivered === -1) {
        sendFn(errorMessage("DUPLICATE", message.idempotencyKey));
      }
      return;
    }
    // Relay czatu/gadżetów tylko wewnątrz pokoju; wiadomość jest kodowana
    // od nowa z uwierzytelnionym sender (klient nie podszyje się pod
    // partnera polem sender).
    // Punkt 124 (audyt): serwerowy filtr czatu (chatFilter.js) był napisany,
    // ale NIGDY nie wołany w relayu — kontakt/link przechodził do partnera
    // mimo SafeChat po stronie klienta. Teraz: tylko f.text (<=1000 zn.),
    // naruszenie = odrzucenie z kodami naruszeń, bez relayu i bez logu treści.
    if (message.type === "CHAT_TEXT") {
      if (!room) {
        sendFn(errorMessage("NOT_IN_ROOM", message.idempotencyKey));
        return;
      }
      const text = message.fields.text ?? "";
      if (!text || text.length > 1000 ||
          Object.keys(message.fields).some((k) => k !== "text")) {
        sendFn(errorMessage("VALIDATION", message.idempotencyKey));
        return;
      }
      if (blockedInRoom(room)) {
        sendFn(errorMessage("BLOCKED", message.idempotencyKey));
        return;
      }
      const filtered = filterChat(text);
      if (!filtered.allowed) {
        sendFn(errorMessage("CHAT_BLOCKED", message.idempotencyKey, {
          violations: filtered.violations.join(","),
        }));
        return;
      }
      room.relay(accountId, message.idempotencyKey, encodeMessage(
        "CHAT_TEXT", message.idempotencyKey, { text },
        { session: roomId, sender: accountId }));
      return;
    }
    // Punkt 124 (audyt): komenda gadżetu walidowana serwerowo — intensywność
    // całkowita 0..100, wzorzec z whitelisty GadgetPattern; STOP zawsze
    // przechodzi (bezpieczeństwo właściciela), bez dodatkowych pól.
    if (message.type === "GADGET_COMMAND" || message.type === "GADGET_STOP") {
      if (!room) {
        sendFn(errorMessage("NOT_IN_ROOM", message.idempotencyKey));
        return;
      }
      if (message.type === "GADGET_STOP") {
        room.relay(accountId, message.idempotencyKey, encodeMessage(
          "GADGET_STOP", message.idempotencyKey, {},
          { session: roomId, sender: accountId }));
        return;
      }
      if (blockedInRoom(room)) {
        sendFn(errorMessage("BLOCKED", message.idempotencyKey));
        return;
      }
      const intensity = Number(message.fields.intensity);
      const pattern = message.fields.pattern ?? "STEADY";
      if (!Number.isInteger(intensity) || intensity < 0 || intensity > 100 ||
          !["STEADY", "PULSE", "WAVE", "ESCALATE"].includes(pattern) ||
          Object.keys(message.fields).some((k) => !["intensity", "pattern"].includes(k))) {
        sendFn(errorMessage("VALIDATION", message.idempotencyKey));
        return;
      }
      room.relay(accountId, message.idempotencyKey, encodeMessage(
        "GADGET_COMMAND", message.idempotencyKey,
        { intensity: String(intensity), pattern },
        { session: roomId, sender: accountId }));
      return;
    }
    sendFn(errorMessage("BAD_REQUEST", message.idempotencyKey));
  }

  socket.on("close", () => {
    // Punkt 133: rozłączenie kasuje bilet losowy tego gniazda.
    if (accountId && queueEntries.get(accountId)?.sendFn === sendFn) {
      queueEntries.delete(accountId);
      matchQueue.leave(accountId);
    }
    leaveRoom(serverIdem());
  });
});

// Punkt 124 (audyt): jawne timeouty HTTP (slowloris) zamiast domyślnych.
httpServer.headersTimeout = 10_000;
httpServer.requestTimeout = 30_000;
httpServer.keepAliveTimeout = 5_000;
const heartbeat = setInterval(() => {
  for (const socket of wss.clients) {
    if (socket.isAlive === false) { socket.terminate(); continue; }
    socket.isAlive = false;
    try { socket.ping(); } catch { socket.terminate(); }
  }
}, 30_000);
heartbeat.unref?.();

// Punkt 128: retencja egzekwowana okresowo, nie tylko przy otwarciu
// kolejki moderacji: zgłoszenia 90 dni, audyt 365 dni, wygasłe sesje,
// stare wpisy weryfikacji wieku (poza najnowszym per konto), wygasłe
// zawieszenia. Pierwszy przebieg po starcie, potem co godzinę.
const retentionSweep = async () => {
  try {
    const now = Date.now();
    await moderation.purgeExpiredReports();
    await db.purgeExpiredSessions?.(now);
    await db.purgeAuditBefore?.(now - 365 * 24 * 3600_000);
    await db.purgeAgeVerificationsBefore?.(now - 90 * 24 * 3600_000);
    await db.purgeExpiredSuspensions?.(now);
  } catch {
    log("retention_error", {});
  }
};
retentionSweep();
const retentionTimer = setInterval(retentionSweep, 3600_000);
retentionTimer.unref?.();

httpServer.listen(port, () => log("listening", {
  port, protocol: PROTOCOL_VERSION, devAuth, node: nodeName, role: nodeRole,
  accounts: db.mode, age: ageHealthMode(ageAdapter, process.env),
}));
