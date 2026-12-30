// Punkt 116 — warstwa danych kont: Postgres (DATABASE_URL) albo pamięć.
//
// Bez DATABASE_URL serwer działa jak dotąd (Render Free / Oracle bez bazy):
// konta, sesje, zgłoszenia i audyt żyją w pamięci procesu i znikają przy
// restarcie — to świadomy tryb etapowy, health pokazuje accounts=memory.
// Z DATABASE_URL używany jest klient `pg` ładowany dynamicznie; migracje
// SQL poniżej zakładają schemat i zapisują się w schema_migrations.
// Jeśli DATABASE_URL jest ustawiony, a baza niedostępna, serwer odmawia
// startu (index.js) — ciche przejście na pamięć gubiłoby konta.
//
// Minimalizacja danych: w bazie nie ma treści czatu, zdjęć ani dokumentów
// tożsamości. Hasła tylko jako hash scrypt (accounts.js), tokeny sesji
// tylko jako hash SHA-256, weryfikacja 18+ tylko status/metoda/ważność.

export const MIGRATIONS = [
  {
    id: "001_accounts_sessions",
    sql: `
CREATE TABLE IF NOT EXISTS accounts (
  id TEXT PRIMARY KEY,
  email TEXT NOT NULL UNIQUE CHECK (email = lower(email)),
  password_hash TEXT NOT NULL,
  plan TEXT NOT NULL DEFAULT 'free',
  role TEXT NOT NULL DEFAULT 'user' CHECK (role IN ('user', 'moderator')),
  status TEXT NOT NULL DEFAULT 'active'
    CHECK (status IN ('active', 'warned', 'blocked', 'banned')),
  blocked_until TIMESTAMPTZ,
  age_verified BOOLEAN NOT NULL DEFAULT FALSE,
  age_method TEXT,
  age_expires_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE TABLE IF NOT EXISTS sessions (
  id TEXT PRIMARY KEY,
  account_id TEXT NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
  token_hash TEXT NOT NULL UNIQUE,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  expires_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX IF NOT EXISTS sessions_account_idx ON sessions(account_id);
CREATE INDEX IF NOT EXISTS sessions_expires_idx ON sessions(expires_at);`,
  },
  {
    id: "002_moderation",
    sql: `
CREATE TABLE IF NOT EXISTS reports (
  id TEXT PRIMARY KEY,
  reporter_id TEXT NOT NULL,
  reported_id TEXT NOT NULL,
  session_id TEXT,
  reason_category TEXT NOT NULL DEFAULT 'other',
  status TEXT NOT NULL DEFAULT 'OPEN'
    CHECK (status IN ('OPEN', 'WARNED', 'BLOCKED', 'BANNED', 'DISMISSED')),
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  resolved_at TIMESTAMPTZ,
  resolved_by TEXT
);
CREATE INDEX IF NOT EXISTS reports_status_idx ON reports(status, created_at);
CREATE INDEX IF NOT EXISTS reports_reported_idx ON reports(reported_id);
CREATE TABLE IF NOT EXISTS moderation_audit (
  id BIGSERIAL PRIMARY KEY,
  actor_id TEXT NOT NULL,
  action TEXT NOT NULL,
  target_account_id TEXT,
  report_id TEXT,
  reason_category TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS moderation_audit_created_idx
  ON moderation_audit(created_at);`,
  },
  {
    id: "003_age_verifications",
    sql: `
CREATE TABLE IF NOT EXISTS age_verifications (
  id BIGSERIAL PRIMARY KEY,
  account_id TEXT NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
  status TEXT NOT NULL CHECK (status IN ('verified', 'rejected')),
  method TEXT NOT NULL,
  verified_at TIMESTAMPTZ,
  expires_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS age_verifications_account_idx
  ON age_verifications(account_id, created_at);`,
  },
  {
    // Punkt 128: zawieszenie identyfikatora niezależnie od konta —
    // ban/block musi działać też na tokeny invite etap 1 (bez konta),
    // inaczej zgłoszony gracz wraca tym samym tokenem.
    id: "004_suspended_ids",
    sql: `
CREATE TABLE IF NOT EXISTS suspended_ids (
  id TEXT PRIMARY KEY,
  suspended_until TIMESTAMPTZ,
  reason_category TEXT,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);`,
  },
  {
    // Punkt 131: billing przypisany do konta. Token zakupu Play trzymamy
    // wyłącznie jako hash SHA-256 (jak tokeny sesji) — hash jest kluczem
    // głównym, więc ten sam zakup nie może nadać planu drugiemu kontu.
    // Plan i jego ważność na koncie to wynik przeliczenia zakupów
    // (billing.js), nie deklaracja klienta.
    id: "005_billing_purchases",
    sql: `
ALTER TABLE accounts ADD COLUMN IF NOT EXISTS plan_expires_at TIMESTAMPTZ;
CREATE TABLE IF NOT EXISTS billing_purchases (
  purchase_token_hash TEXT PRIMARY KEY,
  account_id TEXT NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
  product_id TEXT NOT NULL,
  plan TEXT NOT NULL CHECK (plan IN ('free','basic','pro','ultra','max')),
  state TEXT NOT NULL,
  expires_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS billing_purchases_account_idx
  ON billing_purchases(account_id);`,
  },
  {
    // Punkt 138: blokady graczy trwale w bazie (wcześniej tylko pamięć
    // procesu — restart/failover Oracle<->Render gubił blokady i UNBLOCK
    // nie miał czego odblokować na drugim węźle). Tylko para id, bez
    // treści czatu; audyt block/unblock w moderation_audit.
    id: "006_player_blocks",
    sql: `
CREATE TABLE IF NOT EXISTS player_blocks (
  blocker_id TEXT NOT NULL,
  blocked_id TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  PRIMARY KEY (blocker_id, blocked_id),
  CHECK (blocker_id <> blocked_id)
);
CREATE INDEX IF NOT EXISTS player_blocks_blocked_idx
  ON player_blocks(blocked_id);`,
  },
];

/**
 * Stosuje zaległe migracje. query(text, params) -> {rows} jak pg.
 * Zwraca listę nowo zastosowanych id. Każda migracja w transakcji.
 */
export async function runMigrations(query) {
  await query(
    `CREATE TABLE IF NOT EXISTS schema_migrations (
       id TEXT PRIMARY KEY,
       applied_at TIMESTAMPTZ NOT NULL DEFAULT now()
     )`
  );
  const done = new Set(
    (await query("SELECT id FROM schema_migrations")).rows.map((r) => r.id)
  );
  const applied = [];
  for (const migration of MIGRATIONS) {
    if (done.has(migration.id)) continue;
    await query("BEGIN");
    try {
      await query(migration.sql);
      await query("INSERT INTO schema_migrations (id) VALUES ($1)", [
        migration.id,
      ]);
      await query("COMMIT");
    } catch (err) {
      await query("ROLLBACK").catch(() => {});
      throw err;
    }
    applied.push(migration.id);
  }
  return applied;
}

// Punkt 128: limity list zawsze w 1..1000 (wewnętrzni wołający też).
export const clampLimit = (limit, fallback = 100) => {
  const n = Math.floor(Number(limit));
  return Number.isFinite(n) && n >= 1 ? Math.min(n, 1000) : fallback;
};

const toMs = (value) =>
  value == null ? null : value instanceof Date ? value.getTime() : Number(value);
const toDate = (ms) => (ms == null ? null : new Date(ms));

function mapAccount(row) {
  if (!row) return null;
  return {
    id: row.id,
    email: row.email,
    passwordHash: row.password_hash,
    plan: row.plan,
    planExpiresAt: toMs(row.plan_expires_at),
    role: row.role,
    status: row.status,
    blockedUntil: toMs(row.blocked_until),
    ageVerified: row.age_verified === true,
    ageMethod: row.age_method ?? null,
    ageExpiresAt: toMs(row.age_expires_at),
    createdAt: toMs(row.created_at),
    updatedAt: toMs(row.updated_at),
  };
}
function mapSession(row) {
  if (!row) return null;
  return {
    id: row.id,
    accountId: row.account_id,
    tokenHash: row.token_hash,
    createdAt: toMs(row.created_at),
    expiresAt: toMs(row.expires_at),
  };
}
function mapReport(row) {
  if (!row) return null;
  return {
    id: row.id,
    reporterId: row.reporter_id,
    reportedId: row.reported_id,
    sessionId: row.session_id ?? null,
    reasonCategory: row.reason_category,
    status: row.status,
    createdAt: toMs(row.created_at),
    resolvedAt: toMs(row.resolved_at),
    resolvedBy: row.resolved_by ?? null,
  };
}
function mapAudit(row) {
  return {
    id: String(row.id),
    actorId: row.actor_id,
    action: row.action,
    targetAccountId: row.target_account_id ?? null,
    reportId: row.report_id ?? null,
    reasonCategory: row.reason_category ?? null,
    createdAt: toMs(row.created_at),
  };
}
function mapAge(row) {
  if (!row) return null;
  return {
    id: String(row.id),
    accountId: row.account_id,
    status: row.status,
    method: row.method,
    verifiedAt: toMs(row.verified_at),
    expiresAt: toMs(row.expires_at),
    createdAt: toMs(row.created_at),
  };
}

function mapPurchase(row) {
  if (!row) return null;
  return {
    purchaseTokenHash: row.purchase_token_hash,
    accountId: row.account_id,
    productId: row.product_id,
    plan: row.plan,
    state: row.state,
    expiresAt: toMs(row.expires_at),
    createdAt: toMs(row.created_at),
    updatedAt: toMs(row.updated_at),
  };
}

const ACCOUNT_PATCH_COLUMNS = {
  // Punkt 157: zmiana e-maila konta (unikalność pilnuje UNIQUE w bazie
  // i byEmail w MemoryDb; konflikt -> EMAIL_TAKEN jak przy rejestracji).
  email: "email",
  plan: "plan",
  planExpiresAt: "plan_expires_at",
  role: "role",
  status: "status",
  blockedUntil: "blocked_until",
  ageVerified: "age_verified",
  ageMethod: "age_method",
  ageExpiresAt: "age_expires_at",
  passwordHash: "password_hash",
};

/** Repozytorium Postgres; pool wstrzykiwany (testy mogą dać fake). */
export class PostgresDb {
  constructor(pool) {
    this.mode = "postgres";
    this.pool = pool;
  }
  query(text, params) {
    return this.pool.query(text, params);
  }
  async migrate() {
    return runMigrations((t, p) => this.query(t, p));
  }
  async createAccount(a) {
    try {
      const { rows } = await this.query(
        `INSERT INTO accounts (id, email, password_hash, plan, role)
         VALUES ($1, $2, $3, $4, $5) RETURNING *`,
        [a.id, a.email, a.passwordHash, a.plan ?? "free", a.role ?? "user"]
      );
      return mapAccount(rows[0]);
    } catch (err) {
      if (err.code === "23505") {
        const taken = new Error("email taken");
        taken.code = "EMAIL_TAKEN";
        throw taken;
      }
      throw err;
    }
  }
  async getAccountByEmail(email) {
    const { rows } = await this.query(
      "SELECT * FROM accounts WHERE email = $1",
      [email]
    );
    return mapAccount(rows[0]);
  }
  async getAccountById(id) {
    const { rows } = await this.query("SELECT * FROM accounts WHERE id = $1", [
      id,
    ]);
    return mapAccount(rows[0]);
  }
  async updateAccount(id, patch) {
    const sets = [];
    const params = [id];
    for (const [key, column] of Object.entries(ACCOUNT_PATCH_COLUMNS)) {
      if (!(key in patch)) continue;
      params.push(
        key === "blockedUntil" || key === "ageExpiresAt" || key === "planExpiresAt"
          ? toDate(patch[key])
          : patch[key]
      );
      sets.push(`${column} = $${params.length}`);
    }
    if (sets.length === 0) return this.getAccountById(id);
    try {
      const { rows } = await this.query(
        `UPDATE accounts SET ${sets.join(", ")}, updated_at = now()
         WHERE id = $1 RETURNING *`,
        params
      );
      return mapAccount(rows[0]);
    } catch (err) {
      // Punkt 157: wyścig dwóch zmian e-maila na ten sam adres.
      if (err.code === "23505") {
        const taken = new Error("email taken");
        taken.code = "EMAIL_TAKEN";
        throw taken;
      }
      throw err;
    }
  }
  async deleteAccount(id) {
    // Sesje i weryfikacje wieku kasuje ON DELETE CASCADE. Zgłoszenia
    // złożone przez konto kasujemy (jak privacy.js); zgłoszenia przeciw
    // kontu zostają do moderacji, audyt zostaje bez treści (same id).
    await this.query("DELETE FROM reports WHERE reporter_id = $1", [id]);
    const res = await this.query("DELETE FROM accounts WHERE id = $1", [id]);
    return res.rowCount > 0;
  }
  async createSession(s) {
    const { rows } = await this.query(
      `INSERT INTO sessions (id, account_id, token_hash, expires_at)
       VALUES ($1, $2, $3, $4) RETURNING *`,
      [s.id, s.accountId, s.tokenHash, toDate(s.expiresAt)]
    );
    return mapSession(rows[0]);
  }
  async getSessionByTokenHash(tokenHash) {
    const { rows } = await this.query(
      "SELECT * FROM sessions WHERE token_hash = $1",
      [tokenHash]
    );
    return mapSession(rows[0]);
  }
  async deleteSessionByTokenHash(tokenHash) {
    const res = await this.query(
      "DELETE FROM sessions WHERE token_hash = $1",
      [tokenHash]
    );
    return res.rowCount > 0;
  }
  async deleteSessionsForAccount(accountId) {
    const res = await this.query(
      "DELETE FROM sessions WHERE account_id = $1",
      [accountId]
    );
    return res.rowCount;
  }
  async listSessionsForAccount(accountId) {
    const { rows } = await this.query(
      "SELECT * FROM sessions WHERE account_id = $1 ORDER BY created_at",
      [accountId]
    );
    return rows.map(mapSession);
  }
  // Punkt 156: unieważnienie jednej sesji wyłącznie własnego konta
  // (warunek account_id w zapytaniu — cudze id nic nie kasuje).
  async deleteSessionForAccount(accountId, sessionId) {
    const res = await this.query(
      "DELETE FROM sessions WHERE account_id = $1 AND id = $2",
      [accountId, sessionId]
    );
    return res.rowCount > 0;
  }
  // Punkt 156: unieważnienie wszystkich sesji poza bieżącą.
  async deleteOtherSessionsForAccount(accountId, keepSessionId) {
    const res = await this.query(
      "DELETE FROM sessions WHERE account_id = $1 AND id <> $2",
      [accountId, keepSessionId]
    );
    return res.rowCount;
  }
  async createReport(r) {
    const { rows } = await this.query(
      `INSERT INTO reports (id, reporter_id, reported_id, session_id, reason_category)
       VALUES ($1, $2, $3, $4, $5) RETURNING *`,
      [r.id, r.reporterId, r.reportedId, r.sessionId ?? null, r.reasonCategory]
    );
    return mapReport(rows[0]);
  }
  async getReport(id) {
    const { rows } = await this.query("SELECT * FROM reports WHERE id = $1", [
      id,
    ]);
    return mapReport(rows[0]);
  }
  async listReports({ status = null, limit = 100 } = {}) {
    limit = clampLimit(limit);
    const { rows } = status
      ? await this.query(
          `SELECT * FROM reports WHERE status = $1
           ORDER BY created_at ASC LIMIT $2`,
          [status, limit]
        )
      : await this.query(
          "SELECT * FROM reports ORDER BY created_at ASC LIMIT $1",
          [limit]
        );
    return rows.map(mapReport);
  }
  async updateReport(id, patch) {
    const { rows } = await this.query(
      `UPDATE reports SET status = $2, resolved_at = $3, resolved_by = $4
       WHERE id = $1 RETURNING *`,
      [id, patch.status, toDate(patch.resolvedAt ?? null), patch.resolvedBy ?? null]
    );
    return mapReport(rows[0]);
  }
  async purgeReportsBefore(cutoffMs) {
    const res = await this.query(
      "DELETE FROM reports WHERE created_at < $1",
      [toDate(cutoffMs)]
    );
    return res.rowCount;
  }
  async addAudit(entry) {
    const { rows } = await this.query(
      `INSERT INTO moderation_audit
         (actor_id, action, target_account_id, report_id, reason_category)
       VALUES ($1, $2, $3, $4, $5) RETURNING *`,
      [
        entry.actorId,
        entry.action,
        entry.targetAccountId ?? null,
        entry.reportId ?? null,
        entry.reasonCategory ?? null,
      ]
    );
    return mapAudit(rows[0]);
  }
  async listAudit(limit = 100) {
    const { rows } = await this.query(
      "SELECT * FROM moderation_audit ORDER BY created_at DESC, id DESC LIMIT $1",
      [clampLimit(limit)]
    );
    return rows.map(mapAudit);
  }
  async addAgeVerification(v) {
    const { rows } = await this.query(
      `INSERT INTO age_verifications
         (account_id, status, method, verified_at, expires_at)
       VALUES ($1, $2, $3, $4, $5) RETURNING *`,
      [
        v.accountId,
        v.status,
        v.method,
        toDate(v.verifiedAt ?? null),
        toDate(v.expiresAt ?? null),
      ]
    );
    return mapAge(rows[0]);
  }
  async latestAgeVerification(accountId) {
    const { rows } = await this.query(
      `SELECT * FROM age_verifications WHERE account_id = $1
       ORDER BY created_at DESC, id DESC LIMIT 1`,
      [accountId]
    );
    return mapAge(rows[0]);
  }
  // --- Punkt 128: sesja po sid, zawieszenia id, retencja, RODO ---
  async getSessionById(id) {
    const { rows } = await this.query("SELECT * FROM sessions WHERE id = $1", [id]);
    return mapSession(rows[0]);
  }
  async suspendId(id, untilMs, reasonCategory = null) {
    await this.query(
      `INSERT INTO suspended_ids (id, suspended_until, reason_category)
       VALUES ($1, $2, $3)
       ON CONFLICT (id) DO UPDATE SET suspended_until = EXCLUDED.suspended_until,
         reason_category = EXCLUDED.reason_category`,
      [id, toDate(untilMs ?? null), reasonCategory]
    );
  }
  async getSuspension(id) {
    const { rows } = await this.query(
      "SELECT * FROM suspended_ids WHERE id = $1", [id]
    );
    if (!rows[0]) return null;
    return {
      id: rows[0].id,
      suspendedUntil: toMs(rows[0].suspended_until),
      reasonCategory: rows[0].reason_category ?? null,
      createdAt: toMs(rows[0].created_at),
    };
  }
  async isIdSuspended(id, now = Date.now()) {
    const s = await this.getSuspension(id);
    return !!s && (s.suspendedUntil == null || s.suspendedUntil > now);
  }
  async findOpenReport(reporterId, reportedId) {
    const { rows } = await this.query(
      `SELECT * FROM reports WHERE reporter_id = $1 AND reported_id = $2
       AND status = 'OPEN' ORDER BY created_at ASC LIMIT 1`,
      [reporterId, reportedId]
    );
    return mapReport(rows[0]);
  }
  async listReportsForAccount(accountId, limit = 1000) {
    const { rows } = await this.query(
      `SELECT * FROM reports WHERE reporter_id = $1 OR reported_id = $1
       ORDER BY created_at ASC LIMIT $2`,
      [accountId, clampLimit(limit, 1000)]
    );
    return rows.map(mapReport);
  }
  async purgeExpiredSessions(now = Date.now()) {
    const res = await this.query("DELETE FROM sessions WHERE expires_at <= $1", [toDate(now)]);
    return res.rowCount;
  }
  async purgeAuditBefore(cutoffMs) {
    const res = await this.query("DELETE FROM moderation_audit WHERE created_at < $1", [toDate(cutoffMs)]);
    return res.rowCount;
  }
  async purgeAgeVerificationsBefore(cutoffMs) {
    // Zostaje najnowszy wpis per konto (bieżący status), starsze kasujemy.
    const res = await this.query(
      `DELETE FROM age_verifications WHERE created_at < $1 AND id NOT IN
       (SELECT MAX(id) FROM age_verifications GROUP BY account_id)`,
      [toDate(cutoffMs)]
    );
    return res.rowCount;
  }
  async purgeExpiredSuspensions(now = Date.now()) {
    const res = await this.query(
      "DELETE FROM suspended_ids WHERE suspended_until IS NOT NULL AND suspended_until <= $1",
      [toDate(now)]
    );
    return res.rowCount;
  }
  // --- Punkt 131: zakupy billingowe przypisane do konta ---
  async getPurchaseByTokenHash(purchaseTokenHash) {
    const { rows } = await this.query(
      "SELECT * FROM billing_purchases WHERE purchase_token_hash = $1",
      [purchaseTokenHash]
    );
    return mapPurchase(rows[0]);
  }
  /**
   * Zapisuje/aktualizuje zakup TYLKO dla właściciela. Ten sam hash tokenu
   * na innym koncie = { conflict: true } bez ujawniania właściciela
   * (atomowo: INSERT ... ON CONFLICT DO NOTHING, potem UPDATE warunkowy).
   */
  async claimPurchase(p) {
    const inserted = await this.query(
      `INSERT INTO billing_purchases
         (purchase_token_hash, account_id, product_id, plan, state, expires_at)
       VALUES ($1, $2, $3, $4, $5, $6)
       ON CONFLICT (purchase_token_hash) DO NOTHING RETURNING *`,
      [p.purchaseTokenHash, p.accountId, p.productId, p.plan, p.state,
       toDate(p.expiresAt ?? null)]
    );
    if (inserted.rows[0]) return { ok: true, purchase: mapPurchase(inserted.rows[0]) };
    const updated = await this.query(
      `UPDATE billing_purchases
       SET product_id = $3, plan = $4, state = $5, expires_at = $6,
           updated_at = now()
       WHERE purchase_token_hash = $1 AND account_id = $2 RETURNING *`,
      [p.purchaseTokenHash, p.accountId, p.productId, p.plan, p.state,
       toDate(p.expiresAt ?? null)]
    );
    if (updated.rows[0]) return { ok: true, purchase: mapPurchase(updated.rows[0]) };
    return { ok: false, conflict: true };
  }
  async listPurchasesForAccount(accountId) {
    const { rows } = await this.query(
      `SELECT * FROM billing_purchases WHERE account_id = $1
       ORDER BY created_at ASC`,
      [accountId]
    );
    return rows.map(mapPurchase);
  }
  // --- Punkt 138: blokady graczy (player_blocks) ---
  async addPlayerBlock(blockerId, blockedId) {
    const res = await this.query(
      `INSERT INTO player_blocks (blocker_id, blocked_id) VALUES ($1, $2)
       ON CONFLICT (blocker_id, blocked_id) DO NOTHING`,
      [blockerId, blockedId]
    );
    return res.rowCount > 0;
  }
  async removePlayerBlock(blockerId, blockedId) {
    // Usuwa WYŁĄCZNIE blokadę właściciela (blocker_id = wywołujący);
    // cudza blokada tej samej pary w drugą stronę zostaje nietknięta.
    const res = await this.query(
      "DELETE FROM player_blocks WHERE blocker_id = $1 AND blocked_id = $2",
      [blockerId, blockedId]
    );
    return res.rowCount > 0;
  }
  async listPlayerBlocks(limit = 100_000) {
    const { rows } = await this.query(
      `SELECT blocker_id, blocked_id FROM player_blocks
       ORDER BY created_at ASC, blocker_id ASC, blocked_id ASC LIMIT $1`,
      [Math.min(100_000, Math.max(1, Math.floor(Number(limit)) || 100_000))]
    );
    return rows.map((r) => ({ blockerId: r.blocker_id, blockedId: r.blocked_id }));
  }
  async deletePlayerBlocksForAccount(accountId) {
    const res = await this.query(
      "DELETE FROM player_blocks WHERE blocker_id = $1 OR blocked_id = $1",
      [accountId]
    );
    return res.rowCount;
  }
  async close() {
    await this.pool.end?.();
  }
}

/** Ten sam interfejs w pamięci procesu (brak DATABASE_URL). */
export class MemoryDb {
  constructor(now = () => Date.now()) {
    this.mode = "memory";
    this.now = now;
    this.accounts = new Map(); // id -> account
    this.byEmail = new Map(); // email -> id
    this.sessions = new Map(); // tokenHash -> session
    this.reports = new Map(); // id -> report
    this.audit = [];
    this.ageVerifications = [];
    this.suspensions = new Map(); // id -> {id, suspendedUntil, reasonCategory, createdAt}
    this.purchases = new Map(); // purchaseTokenHash -> zakup (punkt 131)
    this.playerBlocks = new Map(); // "blocker\0blocked" -> {blockerId, blockedId, createdAt} (punkt 138)
    this.seq = 0;
  }
  async migrate() {
    return [];
  }
  async createAccount(a) {
    if (this.byEmail.has(a.email)) {
      const taken = new Error("email taken");
      taken.code = "EMAIL_TAKEN";
      throw taken;
    }
    const now = this.now();
    const account = {
      id: a.id,
      email: a.email,
      passwordHash: a.passwordHash,
      plan: a.plan ?? "free",
      planExpiresAt: null,
      role: a.role ?? "user",
      status: "active",
      blockedUntil: null,
      ageVerified: false,
      ageMethod: null,
      ageExpiresAt: null,
      createdAt: now,
      updatedAt: now,
    };
    this.accounts.set(account.id, account);
    this.byEmail.set(account.email, account.id);
    return { ...account };
  }
  async getAccountByEmail(email) {
    const id = this.byEmail.get(email);
    return id ? { ...this.accounts.get(id) } : null;
  }
  async getAccountById(id) {
    const account = this.accounts.get(id);
    return account ? { ...account } : null;
  }
  async updateAccount(id, patch) {
    const account = this.accounts.get(id);
    if (!account) return null;
    // Punkt 157: indeks byEmail musi podążać za zmianą e-maila,
    // a adres zajęty przez inne konto odrzucamy jak w Postgres.
    if ("email" in patch && patch.email !== account.email) {
      const owner = this.byEmail.get(patch.email);
      if (owner && owner !== id) {
        const taken = new Error("email taken");
        taken.code = "EMAIL_TAKEN";
        throw taken;
      }
      this.byEmail.delete(account.email);
      this.byEmail.set(patch.email, id);
    }
    for (const key of Object.keys(ACCOUNT_PATCH_COLUMNS)) {
      if (key in patch) account[key] = patch[key];
    }
    account.updatedAt = this.now();
    return { ...account };
  }
  async deleteAccount(id) {
    const account = this.accounts.get(id);
    if (!account) return false;
    this.accounts.delete(id);
    this.byEmail.delete(account.email);
    for (const [hash, s] of this.sessions) {
      if (s.accountId === id) this.sessions.delete(hash);
    }
    this.ageVerifications = this.ageVerifications.filter(
      (v) => v.accountId !== id
    );
    for (const [hash, purchase] of this.purchases) {
      if (purchase.accountId === id) this.purchases.delete(hash);
    }
    for (const [rid, r] of this.reports) {
      if (r.reporterId === id) this.reports.delete(rid);
    }
    for (const [key, b] of this.playerBlocks) {
      if (b.blockerId === id || b.blockedId === id) this.playerBlocks.delete(key);
    }
    return true;
  }
  async createSession(s) {
    const session = { ...s, createdAt: this.now() };
    this.sessions.set(s.tokenHash, session);
    return { ...session };
  }
  async getSessionByTokenHash(tokenHash) {
    const session = this.sessions.get(tokenHash);
    return session ? { ...session } : null;
  }
  async deleteSessionByTokenHash(tokenHash) {
    return this.sessions.delete(tokenHash);
  }
  async deleteSessionsForAccount(accountId) {
    let removed = 0;
    for (const [hash, s] of this.sessions) {
      if (s.accountId === accountId) {
        this.sessions.delete(hash);
        removed++;
      }
    }
    return removed;
  }
  async listSessionsForAccount(accountId) {
    return [...this.sessions.values()]
      .filter((s) => s.accountId === accountId)
      .map((s) => ({ ...s }));
  }
  // Punkt 156: jak Postgres — tylko sesja własnego konta.
  async deleteSessionForAccount(accountId, sessionId) {
    for (const [hash, s] of this.sessions) {
      if (s.accountId === accountId && s.id === sessionId) {
        this.sessions.delete(hash);
        return true;
      }
    }
    return false;
  }
  async deleteOtherSessionsForAccount(accountId, keepSessionId) {
    let removed = 0;
    for (const [hash, s] of this.sessions) {
      if (s.accountId === accountId && s.id !== keepSessionId) {
        this.sessions.delete(hash);
        removed++;
      }
    }
    return removed;
  }
  async createReport(r) {
    const report = {
      id: r.id,
      reporterId: r.reporterId,
      reportedId: r.reportedId,
      sessionId: r.sessionId ?? null,
      reasonCategory: r.reasonCategory,
      status: "OPEN",
      createdAt: r.createdAt ?? this.now(),
      resolvedAt: null,
      resolvedBy: null,
    };
    this.reports.set(report.id, report);
    return { ...report };
  }
  async getReport(id) {
    const report = this.reports.get(id);
    return report ? { ...report } : null;
  }
  async listReports({ status = null, limit = 100 } = {}) {
    return [...this.reports.values()]
      .filter((r) => !status || r.status === status)
      .sort((a, b) => a.createdAt - b.createdAt)
      .slice(0, clampLimit(limit))
      .map((r) => ({ ...r }));
  }
  async updateReport(id, patch) {
    const report = this.reports.get(id);
    if (!report) return null;
    report.status = patch.status;
    report.resolvedAt = patch.resolvedAt ?? null;
    report.resolvedBy = patch.resolvedBy ?? null;
    return { ...report };
  }
  async purgeReportsBefore(cutoffMs) {
    let removed = 0;
    for (const [id, r] of this.reports) {
      if (r.createdAt < cutoffMs) {
        this.reports.delete(id);
        removed++;
      }
    }
    return removed;
  }
  async addAudit(entry) {
    const row = {
      id: String(++this.seq),
      actorId: entry.actorId,
      action: entry.action,
      targetAccountId: entry.targetAccountId ?? null,
      reportId: entry.reportId ?? null,
      reasonCategory: entry.reasonCategory ?? null,
      createdAt: entry.createdAt ?? this.now(),
    };
    this.audit.push(row);
    return { ...row };
  }
  async listAudit(limit = 100) {
    return [...this.audit].reverse().slice(0, clampLimit(limit)).map((r) => ({ ...r }));
  }
  async addAgeVerification(v) {
    const row = {
      id: String(++this.seq),
      accountId: v.accountId,
      status: v.status,
      method: v.method,
      verifiedAt: v.verifiedAt ?? null,
      expiresAt: v.expiresAt ?? null,
      createdAt: this.now(),
    };
    this.ageVerifications.push(row);
    return { ...row };
  }
  async latestAgeVerification(accountId) {
    const rows = this.ageVerifications.filter((v) => v.accountId === accountId);
    return rows.length ? { ...rows[rows.length - 1] } : null;
  }
  // --- Punkt 128: odpowiedniki metod PostgresDb ---
  async getSessionById(id) {
    const session = [...this.sessions.values()].find((s) => s.id === id);
    return session ? { ...session } : null;
  }
  async suspendId(id, untilMs, reasonCategory = null) {
    this.suspensions.set(id, {
      id,
      suspendedUntil: untilMs ?? null,
      reasonCategory,
      createdAt: this.now(),
    });
  }
  async getSuspension(id) {
    const s = this.suspensions.get(id);
    return s ? { ...s } : null;
  }
  async isIdSuspended(id, now = Date.now()) {
    const s = this.suspensions.get(id);
    return !!s && (s.suspendedUntil == null || s.suspendedUntil > now);
  }
  async findOpenReport(reporterId, reportedId) {
    const report = [...this.reports.values()]
      .filter((r) => r.reporterId === reporterId && r.reportedId === reportedId && r.status === "OPEN")
      .sort((a, b) => a.createdAt - b.createdAt)[0];
    return report ? { ...report } : null;
  }
  async listReportsForAccount(accountId, limit = 1000) {
    return [...this.reports.values()]
      .filter((r) => r.reporterId === accountId || r.reportedId === accountId)
      .sort((a, b) => a.createdAt - b.createdAt)
      .slice(0, clampLimit(limit, 1000))
      .map((r) => ({ ...r }));
  }
  async purgeExpiredSessions(now = Date.now()) {
    let removed = 0;
    for (const [hash, s] of this.sessions) {
      if (s.expiresAt <= now) { this.sessions.delete(hash); removed++; }
    }
    return removed;
  }
  async purgeAuditBefore(cutoffMs) {
    const before = this.audit.length;
    this.audit = this.audit.filter((a) => a.createdAt >= cutoffMs);
    return before - this.audit.length;
  }
  async purgeAgeVerificationsBefore(cutoffMs) {
    const latestByAccount = new Map();
    for (const v of this.ageVerifications) latestByAccount.set(v.accountId, v);
    const keep = new Set(latestByAccount.values());
    const before = this.ageVerifications.length;
    this.ageVerifications = this.ageVerifications.filter(
      (v) => v.createdAt >= cutoffMs || keep.has(v)
    );
    return before - this.ageVerifications.length;
  }
  async purgeExpiredSuspensions(now = Date.now()) {
    let removed = 0;
    for (const [id, s] of this.suspensions) {
      if (s.suspendedUntil != null && s.suspendedUntil <= now) {
        this.suspensions.delete(id); removed++;
      }
    }
    return removed;
  }
  // --- Punkt 131: odpowiedniki metod PostgresDb ---
  async getPurchaseByTokenHash(purchaseTokenHash) {
    const purchase = this.purchases.get(purchaseTokenHash);
    return purchase ? { ...purchase } : null;
  }
  async claimPurchase(p) {
    const existing = this.purchases.get(p.purchaseTokenHash);
    if (existing && existing.accountId !== p.accountId) {
      return { ok: false, conflict: true };
    }
    const now = this.now();
    const purchase = {
      purchaseTokenHash: p.purchaseTokenHash,
      accountId: p.accountId,
      productId: p.productId,
      plan: p.plan,
      state: p.state,
      expiresAt: p.expiresAt ?? null,
      createdAt: existing?.createdAt ?? now,
      updatedAt: now,
    };
    this.purchases.set(p.purchaseTokenHash, purchase);
    return { ok: true, purchase: { ...purchase } };
  }
  // --- Punkt 138: odpowiedniki metod PostgresDb (blokady graczy) ---
  async addPlayerBlock(blockerId, blockedId) {
    const key = blockerId + "\0" + blockedId;
    if (this.playerBlocks.has(key)) return false;
    this.playerBlocks.set(key, { blockerId, blockedId, createdAt: this.now() });
    return true;
  }
  async removePlayerBlock(blockerId, blockedId) {
    return this.playerBlocks.delete(blockerId + "\0" + blockedId);
  }
  async listPlayerBlocks(limit = 100_000) {
    return [...this.playerBlocks.values()]
      .sort((a, b) => a.createdAt - b.createdAt)
      .slice(0, Math.min(100_000, Math.max(1, Math.floor(Number(limit)) || 100_000)))
      .map(({ blockerId, blockedId }) => ({ blockerId, blockedId }));
  }
  async deletePlayerBlocksForAccount(accountId) {
    let removed = 0;
    for (const [key, b] of this.playerBlocks) {
      if (b.blockerId === accountId || b.blockedId === accountId) {
        this.playerBlocks.delete(key);
        removed++;
      }
    }
    return removed;
  }
  async listPurchasesForAccount(accountId) {
    return [...this.purchases.values()]
      .filter((purchase) => purchase.accountId === accountId)
      .map((purchase) => ({ ...purchase }));
  }
  async close() {}
}

/**
 * Fabryka: DATABASE_URL -> Postgres (dynamiczny import pg, migracje),
 * brak -> pamięć. Błąd połączenia/migracji rzuca — wołający (index.js)
 * odmawia startu zamiast po cichu gubić konta.
 */
export async function createDb({ databaseUrl = "", ssl = false } = {}) {
  if (!databaseUrl) return new MemoryDb();
  const pg = await import("pg");
  const Pool = pg.Pool ?? pg.default?.Pool;
  const pool = new Pool({
    connectionString: databaseUrl,
    ...(ssl ? { ssl: { rejectUnauthorized: true } } : {}),
    max: 5,
    connectionTimeoutMillis: 10_000,
  });
  const db = new PostgresDb(pool);
  await db.migrate();
  return db;
}
