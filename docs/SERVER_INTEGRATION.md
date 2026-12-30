# Integracja z repozytorium Server (punkt 37, przygotowany, niewdrożony)

## Audyt mojealterego/Server (2026-12-24, HEAD 89f45ac, tylko gałąź main)

- Publiczne repo Python (stdlib + `cryptography`), aktywne: ostatnie commity
  2026-12-23 (M0 scanner, 23 testy regresji). Brak otwartych issues i PR.
  Brak pliku LICENSE.
- Struktura: `atlas/` (~61 modułów platformy Server Ultra: mesh, storage
  SMBv, Super-Brain, scheduler, replikacja, erasure, quota), `catalog/`,
  `docs/` (~70 dokumentów), `tests/` (~130 plików testów), `tools/`,
  `vps/` (compose FTPS/SFTP/media-worker z hardeningiem: no-new-privileges,
  cap_drop, limity, sekrety jako pliki), `termux/` (węzły mobilne),
  `cloud/` (backup/restore).
- Czego NIE ma: API gry, WebSocketów dla graczy, kont użytkowników,
  matchmakingu, czatu, WebRTC, weryfikacji 18+, moderacji, bazy danych
  aplikacji. `http.server` występuje tylko w replica_gateway; brak
  FastAPI/Flask/Postgres/Redis. README wprost: planer Server Ultra
  „nie wykonuje obciążeń" — to platforma AI/storage, nie backend gry.

## Decyzja integracyjna

**Backend gry zostaje w Gra-dla-par (`server/`, punkty 34–35), a repo
Server dostarcza wzorce infrastruktury i opcjonalny hosting na tym samym
VPS jako osobny kontener.** Uzasadnienie:

1. Rozdzielenie danych: dane intymne graczy (sesje, czat, dating) nie
   powinny dzielić procesu ani bazy z platformą AI/storage.
2. Stack: szkielet gry to Node + `ws` z kontraktem protokołu v1; Server to
   Python stdlib bez frameworka webowego — przepisywanie nie daje korzyści.
3. Skala: Server ma ~130 plików testów i własną roadmapę M0/U0; dokładanie
   gry spowolniłoby oba projekty i rozmazało odpowiedzialność za moderację.
4. Z Server przejmujemy: compose z hardeningiem, sekrety jako pliki/env,
   limity zasobów, logi z rotacją, backup/restore, kryteria akceptacji.

## Kontrakt i środowiska

- Klient ↔ serwer gry: `docs/API_CONTRACT.md` (protokół v1), adapter klienta
  `domain/ServerAdapter.kt` (punkt 38): tylko HTTPS/WSS poza localhost,
  weryfikacja wersji protokołu z `/health`, backoff reconnectu.
- Środowiska: dev (localhost), staging (osobna domena + baza testowa),
  prod (domena gry, TLS, TURN dla WebRTC). Sekrety wyłącznie env/pliki
  poza repo; `.env.example` bez wartości.
- Hosting opcjonalny na infrastrukturze Server: `vps/compose.game.yaml`
  przygotowany dla repo Server (punkt 39) — osobny kontener, bind tylko
  localhost za reverse proxy, limity jak w compose FTPS/SFTP.
- Granica odpowiedzialności: Server = infrastruktura/hosting; Gra-dla-par =
  logika gry, konta, moderacja, RODO, weryfikacja 18+.

## Czego nadal brakuje do online

Kont i bazy danych, prawdziwej weryfikacji 18+, WebRTC/TURN, moderacji
ludzkiej, hostingu produkcyjnego. Patrz `docs/SERVER_ROADMAP.md`.

## Aktualizacja punkt 41 (2026-12-24): kopia zamiast modyfikacji Server

Decyzja Andrzeja: repozytorium mojealterego/Server zostaje bez zmian.
Punkt 39 (pliki hostingowe zapisywane do repo Server) jest wycofany.
Zawartość Server (HEAD 89f45ac, 372 pliki, 3 112 691 B) jest kopiowana
do Gra-dla-par jako `server-ultra/`; szczegóły i status w
`server-ultra/PROVENANCE.md` oraz `server-ultra/MANIFEST.md`.
Kopiowanie wstrzymano po HTTP 429 z GitHub API po 34 plikach
(478 371 B, weryfikacja git blob SHA-1 34/34); pozostałe 338 plików
czeka na dokończenie po ustąpieniu limitu zapytań.
