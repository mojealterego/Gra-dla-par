// Punkt 106: autorytatywny stan gry po stronie serwera + podpisany
// snapshot do failoveru (punkt 107 w zakresie stanu).
//
// Serwer trzyma dla pokoju: wersję (seq przyjętych ruchów), kolejność tur,
// wyniki i pola danych z whitelisty. GAME_EVENT jest walidowany, zanim
// zmieni stan; odrzucenie nie zmienia niczego. Po przyjętym ruchu serwer
// rozsyła GAME_STATE z pełnym snapshotem podpisanym HMAC wspólnym
// SESSION_SECRET — ten sam sekret na Oracle (primary) i Render (fallback)
// sprawia, że klient może przenieść snapshot na zapasowy węzeł w
// ROOM_JOIN (f.snapshot) i odtworzyć stan. Podpis jest domenowo oddzielony
// od tokenów sesji ("snapshot:v1:") i ma termin ważności, więc snapshotu
// nie da się użyć jako tokenu ani odtworzyć po latach.
import { createHmac, timingSafeEqual } from "node:crypto";
import { filterChat } from "./chatFilter.js";

export const MAX_SCORE_DELTA = 1000;
export const MAX_SCORE = 100_000;
export const MAX_DATA_FIELDS = 64; // kluczy w stanie pokoju
export const MAX_EVENT_DATA_FIELDS = 16; // kluczy w jednym GAME_EVENT
export const MAX_DATA_VALUE_CHARS = 256;
export const SNAPSHOT_TTL_SECONDS = 72 * 3600;

// Pola danych gry, które wolno zapisać w stanie (f.<klucz> albo
// f.data.<klucz> w GAME_EVENT). Wszystko poza whitelistą i polami
// kontrolnymi jest odrzucane (UNKNOWN_FIELD), żeby klient nie mógł
// dopisywać do stanu dowolnych kluczy. Pusta wartość usuwa pole.
export const DATA_FIELDS = new Set([
  "move", "action", "amount", "bet", "card", "cards", "choice", "answer",
  "question", "round", "phase", "stage", "level", "position", "x", "y",
  "dice", "roll", "result", "winner", "status", "ready", "category",
  "prompt", "response", "guess", "word", "number", "color", "suit", "rank",
  "hand", "board", "cell", "row", "col", "direction", "speed", "duration",
  "target", "item", "label", "value", "option", "selected", "points",
  "note",
]);

// Pola kontrolne GAME_EVENT (nie trafiają do data):
//   f.expectedVersion — wersja stanu, na której klient oparł ruch;
//     niezgodność = STALE_VERSION. Brak pola = klient legacy sprzed
//     punktu 106, ruch przyjmowany bez kontroli wersji (kompatybilność
//     wsteczna formatu), ale nadal z kontrolą tury i limitów.
//   f.scoreDelta — całkowita zmiana wyniku, |delta| <= MAX_SCORE_DELTA.
//   f.scoreFor — czyj wynik zmienić (domyślnie nadawca); musi być graczem
//     pokoju.
//   f.game — jeśli podane, musi zgadzać się z grą pokoju.
const CONTROL_FIELDS = new Set(["expectedVersion", "scoreDelta", "scoreFor", "game"]);

const isIntIn = (n, lo, hi) => Number.isInteger(n) && n >= lo && n <= hi;
const validPlayerId = (id) =>
  typeof id === "string" && id.length >= 1 && id.length <= 64 &&
  !/[\n\r=]/.test(id);

export class GameState {
  constructor(roomId, gameId, mode = "turn") {
    this.roomId = roomId;
    this.gameId = gameId;
    this.mode = mode === "free" ? "free" : "turn";
    this.version = 0; // seq: rośnie tylko na przyjętym GAME_EVENT
    this.turnOrder = []; // kolejność dołączania (też po reconnect)
    this.turnIndex = 0;
    this.present = new Set(); // aktualnie połączeni
    this.scores = new Map(); // playerId -> int
    this.data = new Map(); // klucz z whitelisty -> string
    this.lastBy = null;
  }

  get turn() {
    if (this.mode === "free" || this.turnOrder.length === 0) return null;
    return this.turnOrder[this.turnIndex % this.turnOrder.length];
  }

  /** Dołączenie/reconnect: zachowuje wynik i miejsce w kolejności tur. */
  addPlayer(playerId) {
    if (!this.turnOrder.includes(playerId)) {
      this.turnOrder.push(playerId);
      if (!this.scores.has(playerId)) this.scores.set(playerId, 0);
    }
    this.present.add(playerId);
  }

  /**
   * Rozłączenie/wyjście. Wynik i miejsce w kolejności zostają (reconnect
   * odtwarza stan), ale jeśli wychodzi gracz, którego jest tura, tura
   * przechodzi na następnego obecnego — inaczej pokój by się zawiesił.
   * Zwraca true, gdy tura się zmieniła.
   */
  removePlayer(playerId) {
    const wasTurn = this.turn === playerId;
    this.present.delete(playerId);
    if (wasTurn && this.present.size > 0) {
      this.advanceTurn();
      return true;
    }
    return false;
  }

  // Następny obecny gracz w kolejności; nieobecni są pomijani, żeby gra
  // nie stała po dropoutcie. Gdy obecny jest tylko jeden, tura zostaje
  // przy nim. Po powrocie partnera kolejność idzie dalej od bieżącej tury.
  advanceTurn() {
    if (this.turnOrder.length === 0) return;
    for (let step = 1; step <= this.turnOrder.length; step++) {
      const idx = (this.turnIndex + step) % this.turnOrder.length;
      if (this.present.has(this.turnOrder[idx])) {
        this.turnIndex = idx;
        return;
      }
    }
  }

  /**
   * Waliduje i ewentualnie stosuje GAME_EVENT.
   * Zwraca { ok: true, version } albo { ok: false, code } bez zmiany stanu.
   */
  applyEvent(playerId, fields) {
    const fail = (code) => ({ ok: false, code });
    if (!this.present.has(playerId)) return fail("NOT_IN_ROOM");

    if (fields.game !== undefined && this.gameId !== "unknown" &&
        fields.game !== this.gameId) {
      return fail("GAME_MISMATCH");
    }
    if (this.mode === "turn" && this.turn !== playerId) {
      return fail("NOT_YOUR_TURN");
    }
    if (fields.expectedVersion !== undefined) {
      const expected = Number(fields.expectedVersion);
      if (!isIntIn(expected, 0, Number.MAX_SAFE_INTEGER) ||
          String(expected) !== fields.expectedVersion.trim()) {
        return fail("VALIDATION");
      }
      if (expected !== this.version) return fail("STALE_VERSION");
    }

    let scoreDelta = 0;
    let scoreFor = playerId;
    if (fields.scoreDelta !== undefined) {
      scoreDelta = Number(fields.scoreDelta);
      if (!Number.isInteger(scoreDelta) ||
          String(scoreDelta) !== fields.scoreDelta.trim()) {
        return fail("VALIDATION");
      }
      if (Math.abs(scoreDelta) > MAX_SCORE_DELTA) {
        return fail("SCORE_OUT_OF_RANGE");
      }
    }
    if (fields.scoreFor !== undefined) {
      if (!this.turnOrder.includes(fields.scoreFor)) return fail("VALIDATION");
      scoreFor = fields.scoreFor;
    }
    const newScore = (this.scores.get(scoreFor) ?? 0) + scoreDelta;
    if (!isIntIn(newScore, -MAX_SCORE, MAX_SCORE)) {
      return fail("SCORE_OUT_OF_RANGE");
    }

    const updates = new Map();
    for (const [key, value] of Object.entries(fields)) {
      if (CONTROL_FIELDS.has(key)) continue;
      const dataKey = key.startsWith("data.") ? key.slice(5) : key;
      if (!DATA_FIELDS.has(dataKey)) return fail("UNKNOWN_FIELD");
      if (typeof value !== "string" || value.length > MAX_DATA_VALUE_CHARS ||
          /[\n\r]/.test(value)) {
        return fail("VALIDATION");
      }
      // Punkt 128: pola wolnotekstowe nie omijają SafeChat — kontakt/link
      // w f.answer trafiał do partnera i do snapshotu (72 h) bez filtra.
      const FREE_TEXT = ["answer", "response", "prompt", "note", "word",
        "guess", "question", "label", "choice", "move", "action"];
      if (FREE_TEXT.includes(dataKey) && value && !filterChat(value).allowed) {
        return fail("CONTACT_BLOCKED");
      }
      updates.set(dataKey, value);
    }
    if (updates.size > MAX_EVENT_DATA_FIELDS) return fail("VALIDATION");
    const mergedKeys = new Set([...this.data.keys(), ...updates.keys()]);
    for (const [k, v] of updates) if (v === "") mergedKeys.delete(k);
    if (mergedKeys.size > MAX_DATA_FIELDS) return fail("VALIDATION");

    // Wszystko zwalidowane — dopiero teraz zmiana stanu.
    for (const [k, v] of updates) {
      if (v === "") this.data.delete(k);
      else this.data.set(k, v);
    }
    if (scoreDelta !== 0 || fields.scoreDelta !== undefined) {
      this.scores.set(scoreFor, newScore);
    }
    this.version += 1;
    this.lastBy = playerId;
    if (this.mode === "turn") this.advanceTurn();
    return { ok: true, version: this.version };
  }

  /** Jawny (niepodpisany) snapshot stanu do podpisania / odtworzenia. */
  snapshotPlain(now = Date.now()) {
    return {
      v: 1,
      roomId: this.roomId,
      game: this.gameId,
      mode: this.mode,
      version: this.version,
      turn: this.turn,
      turnOrder: [...this.turnOrder],
      scores: Object.fromEntries(this.scores),
      data: Object.fromEntries(this.data),
      lastBy: this.lastBy,
      iat: Math.floor(now / 1000),
      exp: Math.floor(now / 1000) + SNAPSHOT_TTL_SECONDS,
    };
  }

  /** Odtwarza stan ze zweryfikowanego snapshotu (verifySnapshot). */
  restorePlain(plain) {
    this.gameId = plain.game;
    this.mode = plain.mode;
    this.version = plain.version;
    this.turnOrder = [...plain.turnOrder];
    const turnIdx = plain.turn === null ? 0 : this.turnOrder.indexOf(plain.turn);
    this.turnIndex = turnIdx >= 0 ? turnIdx : 0;
    this.scores = new Map(Object.entries(plain.scores));
    for (const id of this.turnOrder) {
      if (!this.scores.has(id)) this.scores.set(id, 0);
    }
    this.data = new Map(Object.entries(plain.data));
    this.lastBy = plain.lastBy ?? null;
    // present zostaje jak jest: obecność ustala bieżące połączenie,
    // nie snapshot z innego węzła.
  }

  /**
   * Pola f.* pełnego snapshotu do GAME_STATE i odpowiedzi ROOM_JOIN:
   * version, turn, mode, game, turnOrder/scores/data jako JSON oraz
   * podpisany token f.snapshot do przeniesienia na zapasowy węzeł.
   */
  snapshotFields(secret, now = Date.now()) {
    const plain = this.snapshotPlain(now);
    return {
      version: String(plain.version),
      turn: plain.turn ?? "",
      mode: plain.mode,
      game: plain.game,
      turnOrder: JSON.stringify(plain.turnOrder),
      scores: JSON.stringify(plain.scores),
      data: JSON.stringify(plain.data),
      lastBy: plain.lastBy ?? "",
      snapshot: signSnapshot(plain, secret),
    };
  }
}

export function signSnapshot(plain, secret) {
  const payload = Buffer.from(JSON.stringify(plain)).toString("base64url");
  const sig = createHmac("sha256", secret)
    .update(`snapshot:v1:${payload}`)
    .digest("base64url");
  return `${payload}.${sig}`;
}

/**
 * Weryfikuje podpis i strukturę snapshotu. Zwraca plain albo null —
 * sfałszowany, przeterminowany lub strukturalnie zły snapshot jest
 * odrzucany w całości, bez częściowego odtwarzania.
 */
export function verifySnapshot(token, secret, now = Date.now()) {
  if (typeof token !== "string" || token.length > 12_000) return null;
  const dot = token.indexOf(".");
  if (dot <= 0 || dot !== token.lastIndexOf(".")) return null;
  const payload = token.slice(0, dot);
  const sig = token.slice(dot + 1);
  const expected = createHmac("sha256", secret)
    .update(`snapshot:v1:${payload}`)
    .digest("base64url");
  const a = Buffer.from(sig);
  const b = Buffer.from(expected);
  if (a.length !== b.length || !timingSafeEqual(a, b)) return null;
  let plain;
  try {
    plain = JSON.parse(Buffer.from(payload, "base64url").toString("utf8"));
  } catch {
    return null;
  }
  return validSnapshotPlain(plain, now) ? plain : null;
}

function validSnapshotPlain(p, now) {
  if (!p || typeof p !== "object" || Array.isArray(p)) return false;
  if (p.v !== 1) return false;
  if (typeof p.roomId !== "string" || p.roomId.length < 1 || p.roomId.length > 256) return false;
  if (typeof p.game !== "string" || p.game.length < 1 || p.game.length > 128) return false;
  if (p.mode !== "turn" && p.mode !== "free") return false;
  if (!isIntIn(p.version, 0, 1_000_000_000)) return false;
  if (!Array.isArray(p.turnOrder) || p.turnOrder.length < 1 || p.turnOrder.length > 8) return false;
  if (!p.turnOrder.every(validPlayerId)) return false;
  if (new Set(p.turnOrder).size !== p.turnOrder.length) return false;
  if (p.turn !== null && !p.turnOrder.includes(p.turn)) return false;
  if (p.mode === "free" && p.turn !== null) return false;
  if (!p.scores || typeof p.scores !== "object" || Array.isArray(p.scores)) return false;
  for (const [id, score] of Object.entries(p.scores)) {
    if (!p.turnOrder.includes(id) || !isIntIn(score, -MAX_SCORE, MAX_SCORE)) return false;
  }
  if (!p.data || typeof p.data !== "object" || Array.isArray(p.data)) return false;
  const dataEntries = Object.entries(p.data);
  if (dataEntries.length > MAX_DATA_FIELDS) return false;
  for (const [key, value] of dataEntries) {
    if (!DATA_FIELDS.has(key) || typeof value !== "string" ||
        value.length > MAX_DATA_VALUE_CHARS || /[\n\r]/.test(value)) return false;
  }
  if (p.lastBy !== null && p.lastBy !== undefined &&
      !p.turnOrder.includes(p.lastBy)) return false;
  if (!Number.isInteger(p.exp) || p.exp < Math.floor(now / 1000)) return false;
  // Punkt 128: iat spójny z exp (snapshot nie może być "z przyszłości"
  // ani ważny dłużej niż TTL od wystawienia).
  if (!Number.isInteger(p.iat) || p.iat > Math.floor(now / 1000) + 300 ||
      p.exp - p.iat > SNAPSHOT_TTL_SECONDS + 300) return false;
  return true;
}
