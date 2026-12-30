// Moderacja serwerowa (punkt 35 + 117): blokady, zgłoszenia, retencja,
// kolejka moderacji z akcjami warn/block/ban/dismiss i audytem.
// Zgłoszenie nie przechowuje treści czatu ani zdjęć — tylko kontekst sesji
// (gra, czas, uczestnicy) i kategorię powodu do przeglądu ręcznego;
// treści nielegalne mają osobną procedurę prawną poza tym modułem
// (docs/SERVER_ROADMAP.md). Retencja zgłoszeń: 90 dni (privacy.js).
//
// Punkt 117: zgłoszenia i audyt trafiają do repozytorium db.js (Postgres
// albo pamięć). Ban/blokada zmienia status konta i kasuje jego sesje;
// egzekwowanie przy logowaniu i AUTH WS jest w accounts.js/index.js.
// Dostęp do kolejki tylko dla roli moderator (claim role w tokenie konta)
// albo nagłówka x-moderator-token równego MODERATOR_TOKEN z env
// (min. 32 znaki); brak obu = fail-closed.
import { randomUUID, timingSafeEqual } from "node:crypto";
import { bearerToken, effectiveStatus } from "./accounts.js";

export const REASON_CATEGORIES = new Set([
  "spam",
  "harassment",
  "hate",
  "sexual_content",
  "minor_safety",
  "fraud",
  "other",
]);

export function normalizeReasonCategory(value) {
  const category = String(value ?? "").trim().toLowerCase();
  return REASON_CATEGORIES.has(category) ? category : "other";
}

export const MODERATION_ACTIONS = {
  warn: "WARNED",
  block: "BLOCKED",
  ban: "BANNED",
  dismiss: "DISMISSED",
};

export class Moderation {
  constructor(reportRetentionDays = 90, { db = null, now = () => Date.now() } = {}) {
    if (typeof reportRetentionDays === "object") {
      ({ db = null, now = () => Date.now() } = reportRetentionDays);
      reportRetentionDays = reportRetentionDays.reportRetentionDays ?? 90;
    }
    this.blocks = new Map(); // playerId -> Set<blockedId>
    this.reports = [];
    this.reportRetentionMillis = reportRetentionDays * 24 * 3600_000;
    this.db = db;
    this.now = now;
  }

  /**
   * Punkt 138: wczytuje trwałe blokady z bazy do cache w pamięci
   * (start serwera). Bez bazy cache jest jedynym źródłem, jak dotąd.
   * Zwraca liczbę wczytanych blokad.
   */
  async hydrateBlocks() {
    if (!this.db?.listPlayerBlocks) return 0;
    const rows = await this.db.listPlayerBlocks();
    let loaded = 0;
    for (const { blockerId, blockedId } of rows) {
      if (blockerId === blockedId) continue;
      if (!this.blocks.has(blockerId)) {
        if (this.blocks.size >= 10_000) break;
        this.blocks.set(blockerId, new Set());
      }
      const set = this.blocks.get(blockerId);
      if (set.size < 1000 && !set.has(blockedId)) { set.add(blockedId); loaded++; }
    }
    return loaded;
  }

  /** Audyt block/unblock bez treści czatu (kto, co, kogo, kiedy). */
  async auditBlockAction(action, actorId, targetId) {
    if (this.db?.addAudit) {
      await this.db.addAudit({
        actorId, action, targetAccountId: targetId,
        reportId: null, reasonCategory: null,
      });
    }
  }

  block(playerId, blockedId) {
    if (!this.blocks.has(playerId)) {
      // Punkt 128: limit mapy blokad (klucz per gracz) jak w rate limiterze.
      if (this.blocks.size >= 10_000) {
        this.blocks.delete(this.blocks.keys().next().value);
      }
      this.blocks.set(playerId, new Set());
    }
    const set = this.blocks.get(playerId);
    // Limit listy blokad per gracz; najstarsze wypadają (Set = kolejność).
    let evicted = null;
    if (!set.has(blockedId) && set.size >= 1000) {
      evicted = set.values().next().value;
      set.delete(evicted);
    }
    const isNew = !set.has(blockedId);
    set.add(blockedId);
    // Punkt 138: zapis trwały (write-through). Błąd bazy nie cofa
    // blokady w cache — egzekwowanie na tym węźle działa od razu,
    // a audyt/zapis ponowi się przy następnej akcji; wołający z WS
    // czeka na persistBlock() przed odpowiedzią (patrz index.js).
    if (isNew && this.db?.addPlayerBlock) {
      this.pendingBlockWrites = (this.pendingBlockWrites ?? Promise.resolve())
        .then(async () => {
          if (evicted) await this.db.removePlayerBlock(playerId, evicted);
          await this.db.addPlayerBlock(playerId, blockedId);
        })
        .catch(() => {});
    }
    return isNew;
  }

  /** Czeka na zaległe zapisy blokad (odpowiedź WS dopiero po zapisie). */
  async persistBlocks() {
    await (this.pendingBlockWrites ?? Promise.resolve());
  }

  /**
   * Punkt 138: odblokowanie WYŁĄCZNIE własnej blokady. Usuwa parę
   * (playerId -> blockedId) z cache i bazy; blokada w drugą stronę
   * (blockedId -> playerId) i blokady innych graczy są niedostępne —
   * nie ma parametru, którym dałoby się wskazać cudzą blokadę.
   * Zwraca true, gdy blokada istniała i została zdjęta.
   */
  async unblock(playerId, blockedId) {
    await this.persistBlocks();
    const set = this.blocks.get(playerId);
    const existed = set?.delete(blockedId) ?? false;
    if (set && set.size === 0) this.blocks.delete(playerId);
    let removedFromDb = false;
    if (this.db?.removePlayerBlock) {
      removedFromDb = await this.db.removePlayerBlock(playerId, blockedId);
    }
    return existed || removedFromDb;
  }

  /** Lista własnych blokad (kolejność dodania), do UI odblokowania. */
  blockedList(playerId) {
    return [...(this.blocks.get(playerId) ?? [])];
  }

  /** Punkt 128: usunięcie konta czyści też odwołania do id u innych. */
  forgetAccount(playerId) {
    this.blocks.delete(playerId);
    for (const set of this.blocks.values()) set.delete(playerId);
    // Punkt 138: to samo w bazie trwałej (fire-and-forget jak block()).
    if (this.db?.deletePlayerBlocksForAccount) {
      this.pendingBlockWrites = (this.pendingBlockWrites ?? Promise.resolve())
        .then(() => this.db.deletePlayerBlocksForAccount(playerId))
        .catch(() => {});
    }
  }

  isBlocked(playerId, otherId) {
    return this.blocks.get(playerId)?.has(otherId) ?? false;
  }

  blockedIds(playerId) {
    return this.blocks.get(playerId) ?? new Set();
  }

  report(reporterId, reportedId, sessionId, reason, now = Date.now()) {
    const entry = {
      id: `rep-${this.reports.length + 1}`,
      reporterId,
      reportedId,
      sessionId,
      reason: String(reason ?? "").slice(0, 200),
      createdAt: now,
      status: "OPEN",
    };
    this.reports.push(entry);
    this.block(reporterId, reportedId); // zgłaszający od razu nie widzi zgłoszonego
    return entry;
  }

  /** Usuwa zgłoszenia po okresie retencji; zwraca liczbę usuniętych. */
  purgeExpired(now = Date.now()) {
    const before = this.reports.length;
    this.reports = this.reports.filter((r) => now - r.createdAt < this.reportRetentionMillis);
    return before - this.reports.length;
  }

  // --- Punkt 117: kolejka zgłoszeń na repozytorium db.js ---

  /** Zgłoszenie z gry (WS REPORT): tylko kategoria, bez treści czatu. */
  async submitReport({ reporterId, reportedId, sessionId = null, reasonCategory }) {
    this.block(reporterId, reportedId);
    const category = normalizeReasonCategory(reasonCategory);
    // Punkt 128: duplikat otwartego zgłoszenia tej samej pary zwraca
    // istniejące — flood REPORT nie zalewa kolejki/bazy nowymi wierszami.
    if (this.db?.findOpenReport) {
      const existing = await this.db.findOpenReport(reporterId, reportedId);
      if (existing) return existing;
    } else if (!this.db) {
      const existing = this.reports.find(
        (r) => r.reporterId === reporterId && r.reportedId === reportedId && r.status === "OPEN"
      );
      if (existing) return { ...existing, reasonCategory: normalizeReasonCategory(existing.reason) };
    }
    if (!this.db) {
      const entry = this.report(reporterId, reportedId, sessionId, category, this.now());
      return { ...entry, reasonCategory: category };
    }
    return this.db.createReport({
      id: `rep-${randomUUID()}`,
      reporterId,
      reportedId,
      sessionId,
      reasonCategory: category,
    });
  }

  async listQueue({ status = "OPEN", limit = 100 } = {}) {
    await this.purgeExpiredReports();
    if (!this.db) {
      return this.reports
        .filter((r) => !status || r.status === status)
        .slice(0, limit)
        .map((r) => ({
          id: r.id,
          reporterId: r.reporterId,
          reportedId: r.reportedId,
          sessionId: r.sessionId,
          reasonCategory: normalizeReasonCategory(r.reason),
          status: r.status,
          createdAt: r.createdAt,
        }));
    }
    return this.db.listReports({ status: status || null, limit });
  }

  async purgeExpiredReports() {
    const local = this.purgeExpired(this.now());
    if (!this.db) return local;
    return local + (await this.db.purgeReportsBefore(this.now() - this.reportRetentionMillis));
  }

  /**
   * Akcja moderatora na zgłoszeniu. warn/block/ban zmienia status konta
   * zgłoszonego (jeśli istnieje) i przy block/ban kasuje jego sesje;
   * dismiss zamyka bez konsekwencji. Każda akcja = wpis audytu bez treści
   * czatu (kto, co, kogo, kategoria, kiedy). Zwraca null dla braku
   * zgłoszenia, rzuca {code:"BAD_ACTION"} dla nieznanej akcji.
   */
  async actOnReport({ reportId, action, actorId, reasonCategory, blockDays = 7 }) {
    const reportStatus = MODERATION_ACTIONS[action];
    if (!reportStatus) {
      const err = new Error("bad moderation action");
      err.code = "BAD_ACTION";
      throw err;
    }
    const category = normalizeReasonCategory(reasonCategory);
    const now = this.now();
    let report = null;
    if (this.db) {
      const existing = await this.db.getReport(reportId);
      if (!existing) return null;
      // Punkt 128: rozpatrzone zgłoszenie nie zmienia już statusu konta
      // (dismiss po banie nie zdejmuje bana, drugi ban nie nadpisuje audytu).
      if (existing.status !== "OPEN") {
        const err = new Error("report already resolved");
        err.code = "REPORT_ALREADY_RESOLVED";
        throw err;
      }
      report = await this.db.updateReport(reportId, {
        status: reportStatus,
        resolvedAt: now,
        resolvedBy: actorId,
      });
    } else {
      const entry = this.reports.find((r) => r.id === reportId);
      if (!entry) return null;
      if (entry.status !== "OPEN") {
        const err = new Error("report already resolved");
        err.code = "REPORT_ALREADY_RESOLVED";
        throw err;
      }
      entry.status = reportStatus;
      report = {
        id: entry.id,
        reporterId: entry.reporterId,
        reportedId: entry.reportedId,
        sessionId: entry.sessionId,
        reasonCategory: normalizeReasonCategory(entry.reason),
        status: entry.status,
        createdAt: entry.createdAt,
        resolvedAt: now,
        resolvedBy: actorId,
      };
    }

    let accountStatus = null;
    if (this.db && (action === "block" || action === "ban") && this.db.suspendId) {
      // Punkt 128: zawieszenie id niezależnie od istnienia konta —
      // token invite zgłoszonego przestaje działać (AUTH/LLM/login).
      const days = Math.min(365, Math.max(1, Math.floor(Number(blockDays)) || 7));
      await this.db.suspendId(
        report.reportedId,
        action === "ban" ? null : now + days * 24 * 3600_000,
        category
      );
    }
    if (this.db && action !== "dismiss") {
      const target = await this.db.getAccountById(report.reportedId);
      if (target) {
        const days = Math.min(365, Math.max(1, Math.floor(Number(blockDays)) || 7));
        const patch =
          action === "warn"
            ? { status: "warned" }
            : action === "block"
              ? { status: "blocked", blockedUntil: now + days * 24 * 3600_000 }
              : { status: "banned", blockedUntil: null };
        const updated = await this.db.updateAccount(target.id, patch);
        accountStatus = effectiveStatus(updated, now);
        if (action === "block" || action === "ban") {
          await this.db.deleteSessionsForAccount(target.id);
        }
      }
    }
    const audit = this.db
      ? await this.db.addAudit({
          actorId,
          action,
          targetAccountId: report.reportedId,
          reportId: report.id,
          reasonCategory: category,
        })
      : null;
    return { report, accountStatus, audit };
  }

  async listAudit(limit = 100) {
    return this.db ? this.db.listAudit(limit) : [];
  }
}

function moderatorTokenOk(req, moderatorToken) {
  if (typeof moderatorToken !== "string" || moderatorToken.length < 32) {
    return false; // brak/krótki token w env = ścieżka wyłączona
  }
  const given = req.headers?.["x-moderator-token"] ?? "";
  const a = Buffer.from(String(given));
  const b = Buffer.from(moderatorToken);
  return a.length === b.length && timingSafeEqual(a, b);
}

/**
 * Handler HTTP /moderation/* (punkt 117). Moderator = konto z rolą
 * moderator (Bearer) albo MODERATOR_TOKEN; inaczej 401/403 fail-closed.
 * true = obsłużone.
 */
export async function handleModerationRequest(
  { moderation, accounts, moderatorToken = "", logger = () => {}, onAction = null },
  req,
  res,
  readJsonBody
) {
  const url = new URL(req.url ?? "/", "http://localhost");
  const path = url.pathname;
  const actionMatch = path.match(/^\/moderation\/reports\/([^/]+)\/action$/);
  const isQueue = req.method === "GET" && path === "/moderation/reports";
  const isAudit = req.method === "GET" && path === "/moderation/audit";
  const isAction = req.method === "POST" && actionMatch;
  if (!isQueue && !isAudit && !isAction) return false;

  const send = (status, body) => {
    res.writeHead(status, { "content-type": "application/json; charset=utf-8" });
    res.end(JSON.stringify(body));
    return true;
  };

  let actorId = null;
  if (moderatorTokenOk(req, moderatorToken)) {
    actorId = "moderator-token";
  } else {
    const token = bearerToken(req);
    const auth = token && accounts ? await accounts.authenticate(token) : null;
    if (!auth) return send(401, { error: "UNAUTHENTICATED" });
    if (auth.account.role !== "moderator") {
      return send(403, { error: "MODERATOR_REQUIRED" });
    }
    actorId = auth.account.id;
  }

  if (isQueue) {
    const status = url.searchParams.get("status") ?? "OPEN";
    if (!["ALL", "OPEN", "WARNED", "BLOCKED", "BANNED", "DISMISSED"].includes(status)) {
      return send(400, { error: "BAD_STATUS" });
    }
    const reports = await moderation.listQueue({
      status: status === "ALL" ? null : status,
    });
    return send(200, { reports });
  }
  if (isAudit) {
    return send(200, { audit: await moderation.listAudit() });
  }
  const body = (await readJsonBody(req)) ?? {};
  try {
    const result = await moderation.actOnReport({
      reportId: decodeURIComponent(actionMatch[1]),
      action: body.action,
      actorId,
      reasonCategory: body.reasonCategory,
      blockDays: body.blockDays,
    });
    if (!result) return send(404, { error: "REPORT_NOT_FOUND" });
    // Punkt 128: index.js zamyka żywe gniazda WS przy block/ban.
    if (onAction) { try { onAction(result, body.action); } catch { /* nie blokuj odpowiedzi */ } }
    logger("moderation_action", {
      actorId,
      action: body.action,
      reportId: result.report.id,
      targetAccountId: result.report.reportedId,
    });
    return send(200, {
      report: result.report,
      accountStatus: result.accountStatus,
    });
  } catch (err) {
    if (err.code === "BAD_ACTION") return send(400, { error: "BAD_ACTION" });
    if (err.code === "REPORT_ALREADY_RESOLVED") {
      return send(409, { error: "REPORT_ALREADY_RESOLVED" });
    }
    throw err;
  }
}
