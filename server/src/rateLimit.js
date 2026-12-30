// Rate limiting oknem przesuwnym per klucz (konto/IP/połączenie).
export class RateLimiter {
  constructor(limitPerMinute = 120, maxKeys = 10_000) {
    // Punkt 128: NaN/0/ujemny limit z env nie moze wylaczyc limitera
    // (list.length >= NaN jest zawsze false = brak limitu).
    const limit = Math.floor(Number(limitPerMinute));
    this.limit = Number.isFinite(limit) && limit >= 1 ? Math.min(limit, 100_000) : 120;
    const keys = Math.floor(Number(maxKeys));
    this.maxKeys = Number.isFinite(keys) && keys >= 1 ? Math.min(keys, 1_000_000) : 10_000;
    this.hits = new Map(); // key -> number[] (timestampy ms)
  }

  // Punkt 124 (audyt): bez czyszczenia mapa rosła bez końca (klucz per IP).
  // Przy przekroczeniu maxKeys usuwamy klucze z pustym oknem, a gdy to nie
  // wystarczy — najstarsze wpisy (Map trzyma kolejność wstawiania).
  #evict(now) {
    if (this.hits.size <= this.maxKeys) return;
    const windowStart = now - 60_000;
    for (const [key, list] of this.hits) {
      if (list.every((t) => t <= windowStart)) this.hits.delete(key);
      if (this.hits.size <= this.maxKeys) return;
    }
    for (const key of this.hits.keys()) {
      if (this.hits.size <= this.maxKeys) return;
      this.hits.delete(key);
    }
  }

  /** true = dozwolone, false = przekroczono limit. */
  allow(key, now = Date.now()) {
    const windowStart = now - 60_000;
    const list = (this.hits.get(key) ?? []).filter((t) => t > windowStart);
    if (list.length >= this.limit) {
      this.hits.set(key, list);
      return false;
    }
    list.push(now);
    this.hits.set(key, list);
    this.#evict(now);
    return true;
  }

  reset(key) {
    this.hits.delete(key);
  }
}
