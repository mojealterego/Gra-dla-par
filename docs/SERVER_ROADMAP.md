# Roadmapa serwera Gra dla Par (punkt 36, przygotowana, niewdrożona)

Specyfikacja SERVER ULTRA (2026–2032) to platforma AI, nie backend gry —
analiza i odrzucenia: przygotowana lokalnie w ANALIZA-SERWERA.md. Z niej
przejęliśmy zasady: kontrakty, obserwowalność, bezpieczeństwo od początku,
Docker/Coolify/VPS, zero/low-cost, kryteria L1–L5. Poniżej realne kamienie
milowe przełożone na tę grę; daty są planistyczne, nie deklaracją stanu.

## Etap 1 — szkielet (punkty 33–36, przygotowany lokalnie)
Kontrakt API v1 (klient Kotlin + serwer), serwer Node ESM + `ws` w Dockerze:
health, pokoje w pamięci, relay zdarzeń, rate limiting, logi z redakcją,
auth-stub fail-closed, matchmaking znany/losowy, filtr czatu, blokady/
zgłoszenia, eksport/usuwanie konta jako kontrakty, testy logiki.
**Nieuruchomiony i niehostowany; testy nieuruchomione.**

## Etap 2 — konta i znani gracze (2026)
PostgreSQL (konta, sesje, blokady, zgłoszenia), prawdziwe uwierzytelnianie,
dostawca weryfikacji 18+ (tylko status, bez dokumentów), pokoje znanych
graczy kodem zaproszenia dla 18 gier, synchronizacja stanu gry z anty-cheat
po stronie serwera, kopie zapasowe bazy (codzienne, test odtwarzania),
monitoring (health, metryki, alerty), rollback wdrożenia.
Hosting: jeden mały VPS (np. Hetzner) + Coolify + TLS; koszt rzędu
kilku–kilkunastu euro miesięcznie plus domena.

## Etap 3 — kamera i gadżety dla znanych graczy (2026/2027)
WebRTC sygnalizacja + TURN/STUN (TURN to główny koszt ruchu wideo),
kamera/mikrofon tylko za zgodą, bez nagrywania; BLE gadżetów w sesji
znanych graczy (limit właściciela, STOP egzekwowane w aplikacji właściciela);
moderacja zgłoszeń z przeglądem ręcznym i procedurą treści nielegalnych.

## Etap 4 — grupy i losowe dopasowanie (2027, po ocenie ryzyka)
Grupy „Swingers" dla znanych graczy; losowe dopasowanie gier z filtrami,
blokadami i moderacją — dopiero po ocenie polityki Google Play (losowe wideo
i treści 18+ są silnie ograniczone; możliwa wersja sklepowa okrojona albo
dystrybucja poza sklepem). Skalowanie: Redis dla pokoi/kolejek, druga
instancja serwera, limity kosztów TURN.

## Etap 5 — The Dating Game (2027+, osobna ocena prawna)
Bot oczekiwań, zdjęcie weryfikacyjne (szyfrowane, retencja 7 dni, tylko
moderacja), algorytm dopasowania, bezpieczny czat, randka w ciemno.
Wymaga DPIA (lokalizacja, dane szczególnych kategorii), regulaminu,
wsparcia użytkowników i moderacji ludzkiej — to największy koszt stały,
nie technologia.

## Po 2027
Rozwój wg liczby użytkowników: HA/failover (dwie instancje + baza z repliką),
audyt bezpieczeństwa, ewentualna integracja z szerszym ekosystemem Andrzeja
przez stabilne kontrakty — bez wciągania gry w Server Ultra (LLM/storage/
sprzęt neuromorficzny nie są potrzebne rozgrywce i nie blokują jej rozwoju).

## Koszty i zasady
- Stałe: VPS, domena, TURN (rośnie z wideo), weryfikacja wieku (per użytkownik),
  moderacja i wsparcie (ludzie — najdroższe), kopie zapasowe.
- Bezpłatne oprogramowanie nie znaczy bezpłatna infrastruktura (jak w
  specyfikacji źródłowej). Budżet zatwierdza Andrzej przed każdym etapem
  płatnym; etap 1 nie generuje kosztów.
- Security/Release Gates z specyfikacji: brak wydania z krytycznymi
  podatnościami, bez audytu, bez testu odtwarzania kopii, z sekretami w logach.

## Integracja z repo Server (punkty 37–40, przygotowane, niewdrożone)

Audyt mojealterego/Server (HEAD 89f45ac): platforma Server Ultra (Python,
atlas, VPS FTPS/SFTP/media, termux), bez API gry/kont/matchmakingu/czatu/
WebRTC/18+/moderacji. Decyzja: backend gry zostaje w Gra-dla-par (`server/`),
Server dostarcza wzorce infrastruktury i opcjonalny hosting osobnego
kontenera. Szczegóły: `docs/SERVER_INTEGRATION.md`. Punkt 38: adapter klienta
`ServerAdapter` (HTTPS/WSS, wersja protokołu, backoff) + 6 testów. Punkt 39:
pliki hostingowe dla repo Server (compose gry, env example, dokumentacja,
3 testy statyczne). Online nadal wymaga kont, bazy, weryfikacji 18+,
WebRTC/TURN i moderacji ludzkiej.


Punkt 41: kopia mojealterego/Server do `server-ultra/` (oryginał bez zmian, punkt 39 wycofany); 34/372 pliki skopiowane i zweryfikowane, reszta wstrzymana po HTTP 429 — szczegóły `server-ultra/PROVENANCE.md`.
