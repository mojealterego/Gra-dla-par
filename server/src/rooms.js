// Pokoje sesji w pamięci (etap 1). Docelowo: Redis/PostgreSQL + wiele
// instancji; interfejs zostaje ten sam. Relay zdarzeń gry tylko do członków
// pokoju, z idempotencją per nadawca.
// Punkt 106: pokój trzyma autorytatywny GameState (src/gameState.js).
// Punkt 107: pokój trzyma zgody na kamerę (CAMERA_CONSENT) — sygnalizacja
// WebRTC przechodzi tylko między graczami z aktywną zgodą. Zgoda znika po
// wyjściu/rozłączeniu; po reconnect trzeba ją wyrazić od nowa.
import { GameState } from "./gameState.js";

export class Room {
  constructor(id, gameId, maxPlayers = 8, mode = "turn") {
    this.id = id;
    this.gameId = gameId;
    this.maxPlayers = maxPlayers;
    this.members = new Map(); // playerId -> send(text)
    this.seenIdempotency = new Set();
    this.state = new GameState(id, gameId, mode);
    this.cameraConsent = new Map(); // playerId -> boolean
  }

  join(playerId, send) {
    if (!this.members.has(playerId) && this.members.size >= this.maxPlayers) return false;
    this.members.set(playerId, send);
    this.state.addPlayer(playerId);
    return true;
  }

  /** Zwraca true, gdy wyjście zmieniło turę (patrz GameState.removePlayer). */
  leave(playerId) {
    this.members.delete(playerId);
    this.cameraConsent.delete(playerId);
    return this.state.removePlayer(playerId);
  }

  get empty() {
    return this.members.size === 0;
  }

  setCameraConsent(playerId, granted) {
    this.cameraConsent.set(playerId, granted === true);
  }

  hasCameraConsent(playerId) {
    return this.cameraConsent.get(playerId) === true;
  }

  /** Czy ten idem nadawcy był już przyjęty (bez oznaczania). */
  seen(senderId, idempotencyKey) {
    return this.seenIdempotency.has(`${senderId}:${idempotencyKey}`);
  }

  markSeen(senderId, idempotencyKey) {
    this.seenIdempotency.add(`${senderId}:${idempotencyKey}`);
    // Punkt 128: ewakuacja FIFO najstarszych, nie clear() wszystkiego —
    // clear pozwalał odtworzyć (replay) dowolny wcześniejszy idem.
    while (this.seenIdempotency.size > 4096) {
      this.seenIdempotency.delete(this.seenIdempotency.values().next().value);
    }
  }

  /** Rozsyła do pozostałych; zwraca liczbę odbiorców, -1 = duplikat idem. */
  relay(senderId, idempotencyKey, text) {
    if (this.seen(senderId, idempotencyKey)) return -1;
    this.markSeen(senderId, idempotencyKey);
    let delivered = 0;
    for (const [playerId, send] of this.members) {
      if (playerId !== senderId) {
        send(text);
        delivered++;
      }
    }
    return delivered;
  }

  /**
   * Punkt 107: relay punkt-do-punktu (sygnalizacja WebRTC).
   * Zwraca 1 = dostarczono, 0 = odbiorcy nie ma w pokoju, -1 = duplikat.
   */
  relayTo(senderId, idempotencyKey, recipientId, text) {
    const send = this.members.get(recipientId);
    if (!send) return 0;
    if (this.seen(senderId, idempotencyKey)) return -1;
    this.markSeen(senderId, idempotencyKey);
    send(text);
    return 1;
  }

  /** Punkt 106: GAME_STATE do wszystkich członków, też nadawcy ruchu. */
  broadcast(text) {
    let delivered = 0;
    for (const send of this.members.values()) {
      send(text);
      delivered++;
    }
    return delivered;
  }

  sendTo(playerId, text) {
    const send = this.members.get(playerId);
    if (!send) return false;
    send(text);
    return true;
  }
}

export class RoomRegistry {
  // Punkt 128: twardy limit pokoi w pamięci (MAX_ROOMS w index.js);
  // bez niego uwierzytelniony klient tworzył pokoje bez końca.
  constructor(maxRooms = 10_000) {
    const n = Math.floor(Number(maxRooms));
    this.maxRooms = Number.isFinite(n) && n >= 1 ? n : 10_000;
    this.rooms = new Map();
  }

  create(id, gameId, maxPlayers, mode) {
    return this.getOrCreate(id, gameId, maxPlayers, mode).room;
  }

  // Punkt 87: created=true znaczy, że pokój powstał na tym węźle teraz —
  // po failoverze klient wie, że to odtworzony pokój, a nie ten sam co
  // na głównym węźle. Punkt 106: stan odtwarza się z podpisanego
  // snapshotu klienta (f.snapshot w ROOM_JOIN), nie z synchronizacji.
  // mode ("turn"|"free") ustala tylko twórca pokoju; dla istniejącego
  // pokoju obowiązuje tryb zapisany w stanie.
  getOrCreate(id, gameId, maxPlayers, mode) {
    const created = !this.rooms.has(id);
    if (created && this.rooms.size >= this.maxRooms) {
      return { room: null, created: false, full: true };
    }
    if (created) this.rooms.set(id, new Room(id, gameId, maxPlayers, mode));
    return { room: this.rooms.get(id), created, full: false };
  }

  get(id) {
    return this.rooms.get(id) ?? null;
  }

  /** Zwraca pokój (jeśli jeszcze istnieje) i czy wyjście zmieniło turę. */
  leave(roomId, playerId) {
    const room = this.rooms.get(roomId);
    if (!room) return { room: null, turnChanged: false };
    const turnChanged = room.leave(playerId);
    if (room.empty) {
      this.rooms.delete(roomId);
      return { room: null, turnChanged: false };
    }
    return { room, turnChanged };
  }
}
