# Kontrakt API online — Gra dla Par (punkt 33, przygotowany, niewdrożony)

Wersja protokołu: **1**. Klient: `domain/OnlineProtocol.kt`. Serwer: `server/`
(punkty 34–35). Ten sam kontrakt obowiązuje obie strony; zmiana niekompatybilna
wymaga podbicia wersji i obsługi obu wersji przez okres przejściowy.

## Transport

- HTTPS REST dla konta i metadanych, WSS (WebSocket over TLS) dla sesji gry,
  czatu i sygnalizacji WebRTC. Kamera/mikrofon: WebRTC peer-to-peer lub SFU,
  serwer tylko sygnalizuje; **bez nagrywania** po stronie serwera.
- Format wiadomości WS: linie `klucz=wartość` (escapowanie `%25/%0A/%3D`),
  pola gry jako `f.<nazwa>=<wartość>`. Limit ładunku 8000 znaków pól.
- Każda wiadomość: `type`, `v=1`, `idem` (klucz idempotencji), opcjonalnie
  `session`, `sender`. Serwer odrzuca duplikaty `idem` w obrębie konta
  (zwraca poprzedni wynik, nie wykonuje efektu drugi raz).

## Typy wiadomości

| Typ | Kierunek | Znaczenie |
|---|---|---|
| HELLO / AUTH / AGE_VERIFIED | klient→serwer | powitanie, token, status weryfikacji 18+ |
| QUEUE_JOIN / QUEUE_LEAVE / MATCH_FOUND | obie | kolejka losowego dopasowania (gra, audience, preferencje) |
| ROOM_CREATE / ROOM_JOIN / ROOM_LEAVE | obie | pokój znanych graczy (kod zaproszenia) |
| GAME_EVENT / GAME_STATE | obie | zdarzenie gry / autorytatywny stan z serwera |
| CAMERA_CONSENT | obie | zgoda/odwołanie kamery i mikrofonu, natychmiastowe |
| GADGET_COMMAND / GADGET_STOP | obie | sterowanie gadżetem w limicie właściciela / STOP |
| CHAT_TEXT / CHAT_VOICE_START / CHAT_VOICE_END | obie | czat po dopasowaniu (filtr serwerowy) |
| DATING_PROFILE / DATING_MATCH / DATING_ACCEPT | obie | The Dating Game: profil, dopasowanie, zgoda na randkę |
| BLOCK / UNBLOCK / BLOCK_LIST / REPORT | obie | blokada / odblokowanie własnej blokady / lista własnych blokad / zgłoszenie (moderacja, punkt 138) |
| ERROR / PING / PONG | obie | błąd z kodem / keepalive |

## Kody błędów

`BAD_REQUEST`, `UNSUPPORTED_VERSION`, `UNAUTHENTICATED`, `AGE_NOT_VERIFIED`,
`FORBIDDEN`, `NOT_FOUND`, `CONFLICT`, `RATE_LIMITED`, `PAYLOAD_TOO_LARGE`,
`CONSENT_REQUIRED`, `BLOCKED`, `SERVER_ERROR`. Błąd nie ujawnia danych innych
graczy ani szczegółów wewnętrznych.

## REST (etap 1: stuby kontraktów, punkt 35)

- `GET /health` — status, wersja protokołu.
- `POST /auth/session` — wymiana tokenu dostawcy na sesję (stub).
- `GET /me/export` — eksport danych konta (RODO), `DELETE /me` — usunięcie.
- `POST /reports`, `POST /blocks` — moderacja.
- Rate limiting per konto i IP; logi bez treści czatu, zdjęć i sekretów.

## Zasady bezpieczeństwa kontraktu

- Online, kamera, gadżety i dating tylko po weryfikacji 18+.
- Zgody (kamera, gadżet, grupa, losowanie, randka) jawne i odwoływalne;
  brak zgody = `CONSENT_REQUIRED`, STOP gadżetu działa zawsze.
- Zdjęcia weryfikacyjne Dating Game widzi tylko bot/moderacja.
- Czat: filtr numerów/e-maili/linków/social/zdjęć po stronie serwera
  (spójny z `SafeChat`), wysyłka zdjęć niedostępna z założenia.
- Lokalizacja tylko przybliżona (promień), dokładny adres nigdy w protokole.

## Blokady: BLOCK / UNBLOCK / BLOCK_LIST (punkt 138)

Wszystkie trzy typy wymagają wcześniejszego `AUTH` na tym samym gnieździe
(bez niego `ERROR code=UNAUTHENTICATED`); właściciel blokady to zawsze
uwierzytelnione konto gniazda — klient nie podaje, czyją blokadę zmienia,
więc cudza blokada jest niedostępna z konstrukcji protokołu.

- `BLOCK f.blocked=<id>` → `BLOCK status=blocked, blocked=<id>,
  blockedIds=<JSON lista własnych blokad>`. Id: 1–64 znaki, bez `=`/NL,
  różne od własnego (inaczej `VALIDATION`).
- `UNBLOCK f.unblocked=<id>` → `UNBLOCK status=unblocked,
  unblocked=<id>, wasBlocked=1|0, blockedIds=<JSON>`. Idempotentne:
  brak własnej blokady to `wasBlocked=0`, bez ujawniania, czy cel
  blokuje wywołującego. Blokada w drugą stronę zostaje nietknięta.
- `BLOCK_LIST` (bez pól; dodatkowe pole = `VALIDATION`) →
  `BLOCK_LIST status=ok, count=<n>, blockedIds=<JSON>`. Tylko własne
  blokady, w kolejności dodania.
- Egzekwowanie: blokada wyklucza dopasowanie losowe (bilety kolejki
  odświeżane przy BLOCK/UNBLOCK), dołączenie do pokoju, relay czatu,
  gadżetów i RTC. Po UNBLOCK dopasowanie i relay znów działają od
  następnej wiadomości/wejścia do kolejki.
- Trwałość: blokady w tabeli `player_blocks` (migracja
  `006_player_blocks`), cache w pamięci węzła ładowany przy starcie;
  bez `DATABASE_URL` żyją w pamięci procesu jak reszta trybu etapowego.
  Audyt `block`/`unblock` w `moderation_audit` (aktor, akcja, cel,
  czas) — bez treści czatu. Limit 1000 blokad na gracza.
- `REPORT` jak dotąd automatycznie blokuje zgłoszonego; tę blokadę
  zgłaszający może potem zdjąć przez `UNBLOCK` (zgłoszenie zostaje
  w kolejce moderacji).
