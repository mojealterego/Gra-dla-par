// Matchmaking serwerowy (punkt 35): znany gracz przez kod zaproszenia albo
// losowy z kolejki. Spójny z domeną klienta OnlineSession.kt: ta sama gra,
// audience (para/grupa), preferencja płci jako filtr użytkownika, blokady,
// weryfikacja 18+ i zgody jako warunki twarde. FIFO w obrębie zgodnych.
// Punkt 133: kolejka losowa podpięta w src/index.js (QUEUE_JOIN /
// QUEUE_LEAVE / MATCH_FOUND); wiek i zgody ustala serwer, nie klient.
export function genderMatches(preference, mine, theirs) {
  if (preference === "ANY") return true;
  if (mine === "UNSPECIFIED" || theirs === "UNSPECIFIED") return false;
  // Punkt 133: jak OnlineRules.genderMatches w kliencie — "przeciwna"
  // to wyłącznie FEMALE<->MALE, "ta sama" wymaga określonej płci.
  if (preference === "OPPOSITE_GENDER") {
    return (
      (mine === "FEMALE" && theirs === "MALE") ||
      (mine === "MALE" && theirs === "FEMALE")
    );
  }
  if (preference === "SAME_GENDER") return mine === theirs;
  return false;
}

export function ticketBlockers(ticket) {
  const blockers = [];
  if (!ticket.ageVerified) blockers.push("AGE_NOT_VERIFIED");
  if (!ticket.gameId) blockers.push("BAD_REQUEST");
  if (ticket.partnerKind === "RANDOM" && !ticket.consentRandom) blockers.push("CONSENT_REQUIRED");
  if (ticket.audience === "GROUP_SWINGERS" && !ticket.consentGroup) blockers.push("CONSENT_REQUIRED");
  return blockers;
}

export function compatible(a, b) {
  if (a.playerId === b.playerId) return false;
  if (a.gameId !== b.gameId || a.audience !== b.audience) return false;
  // Punkt 133: warunki twarde obu stron także przy dopasowaniu (nie tylko
  // przy wejściu do kolejki) — bilet bez 18+/zgody nigdy nie jest partnerem.
  if (!a.ageVerified || !b.ageVerified) return false;
  if (!a.consentRandom || !b.consentRandom) return false;
  if (a.audience === "GROUP_SWINGERS" && (!a.consentGroup || !b.consentGroup)) {
    return false;
  }
  if (a.blockedIds?.has(b.playerId) || b.blockedIds?.has(a.playerId)) return false;
  return (
    genderMatches(a.genderPreference, a.gender, b.gender) &&
    genderMatches(b.genderPreference, b.gender, a.gender)
  );
}

export class MatchQueue {
  // Punkt 128: bilet wygasa (domyślnie 10 min), ponowne join tego samego
  // gracza zastępuje stary bilet (bez duchów w kolejce), limit rozmiaru.
  constructor({ ttlMillis = 10 * 60_000, maxTickets = 10_000 } = {}) {
    this.tickets = []; // FIFO, każdy z queuedAt
    this.ttlMillis = ttlMillis;
    this.maxTickets = maxTickets;
  }

  #purgeStale(now) {
    this.tickets = this.tickets.filter((t) => now - (t.queuedAt ?? now) < this.ttlMillis);
  }

  /** Dodaje bilet; zwraca dopasowanego partnera albo null (czeka w kolejce). */
  join(ticket, now = Date.now()) {
    if (ticketBlockers(ticket).length > 0) return { error: ticketBlockers(ticket)[0] };
    this.#purgeStale(now);
    this.leave(ticket.playerId); // jeden aktywny bilet per gracz
    const index = this.tickets.findIndex((other) => compatible(ticket, other));
    if (index === -1) {
      if (this.tickets.length >= this.maxTickets) return { error: "QUEUE_FULL" };
      this.tickets.push({ ...ticket, queuedAt: now });
      return { matched: null };
    }
    const [partner] = this.tickets.splice(index, 1);
    return { matched: partner };
  }

  leave(playerId) {
    this.tickets = this.tickets.filter((t) => t.playerId !== playerId);
  }

  get size() {
    return this.tickets.length;
  }
}

/** Kod zaproszenia znanego gracza: krótki, jednorazowy, z terminem ważności. */
export class InviteCodes {
  constructor(ttlMillis = 15 * 60_000) {
    this.ttlMillis = ttlMillis;
    this.codes = new Map(); // code -> {hostId, gameId, expiresAt, used}
  }

  create(code, hostId, gameId, now = Date.now()) {
    // Punkt 128: aktywny kod nie może zostać nadpisany (przejęcie kodu
    // gospodarza), wygasłe/zużyte czyszczone, limit i kształt kodu.
    if (typeof code !== "string" || code.length < 4 || code.length > 64) return null;
    for (const [key, entry] of this.codes) {
      if (entry.used || entry.expiresAt < now) this.codes.delete(key);
    }
    if (this.codes.has(code) || this.codes.size >= 10_000) return null;
    this.codes.set(code, { hostId, gameId, expiresAt: now + this.ttlMillis, used: false });
    return code;
  }

  redeem(code, guestId, now = Date.now()) {
    const entry = this.codes.get(code);
    if (!entry || entry.used || entry.expiresAt < now || entry.hostId === guestId) return null;
    entry.used = true;
    return { hostId: entry.hostId, gameId: entry.gameId };
  }
}
