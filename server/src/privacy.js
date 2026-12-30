// RODO etap 1 (punkt 35): kontrakty eksportu i usunięcia konta jako stuby
// na magazynie w pamięci. Docelowo PostgreSQL + kolejka usuwania kopii,
// zdjęcia weryfikacyjne z krótką retencją, DPIA przed produkcją.
export class AccountStore {
  constructor() {
    this.accounts = new Map(); // id -> {id, createdAt, ageVerified, preferences}
  }

  create(id, preferences = {}, now = Date.now()) {
    const account = { id, createdAt: now, ageVerified: false, preferences };
    this.accounts.set(id, account);
    return account;
  }

  /** GET /me/export — wszystko, co serwer wie o koncie, w jednym JSON-ie. */
  exportAccount(id) {
    const account = this.accounts.get(id);
    if (!account) return null;
    // Punkt 128: kopia głęboka — eksport nie może dawać uchwytu do magazynu.
    return { exportedAt: new Date().toISOString(), account: structuredClone(account) };
  }

  /** DELETE /me — usunięcie konta i powiązanych blokad/zgłoszeń zgłaszającego. */
  deleteAccount(id, moderation) {
    const existed = this.accounts.delete(id);
    if (moderation) {
      moderation.blocks.delete(id);
      // Punkt 128: id znika też z list blokad innych graczy.
      for (const set of moderation.blocks.values()) set.delete(id);
      moderation.reports = moderation.reports.filter((r) => r.reporterId !== id);
    }
    return existed;
  }
}

export const RETENTION = {
  sessionLogsDays: 30,
  reportsDays: 90,
  verificationPhotosDays: 7, // tylko bot/moderacja, nigdy inni gracze
  chatContentStored: false, // czat nie jest zapisywany po stronie serwera
};
