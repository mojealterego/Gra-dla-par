# Serwer Gra dla Par (etap 1, punkty 34–35 + 80)

Serwer sesji online: health, WebSocket relay zdarzeń gry w pokojach
w pamięci, rate limiting, logi bez danych wrażliwych, auth z interfejsem
weryfikacji 18+ (fail-closed: bez dostawcy weryfikacji wieku online jest
zamknięte). Kontrakt: `docs/API_CONTRACT.md`. Plan: `docs/SERVER_ROADMAP.md`.
Punkt 80 uruchomił go end-to-end lokalnie — wynik: `docs/ONLINE_E2E.md`.

Punkt 106: autorytatywny stan gry (`src/gameState.js`) — serwer trzyma
wersję (seq), kolejność tur (albo tryb `free` ustawiany przez twórcę
pokoju polem `f.mode` w `ROOM_JOIN`), wyniki i pola danych z whitelisty.
`GAME_EVENT` jest walidowany (`f.expectedVersion`, `f.scoreDelta`,
`f.scoreFor`, limity rozmiarów); odrzucenie to `ERROR` z kodem
(`NOT_YOUR_TURN`, `STALE_VERSION`, `UNKNOWN_FIELD`, `SCORE_OUT_OF_RANGE`,
`GAME_MISMATCH`, `VALIDATION`) bez zmiany stanu. Po przyjętym ruchu
`GAME_STATE` z pełnym snapshotem (`f.version`, `f.turn`, `f.turnOrder`,
`f.scores`, `f.data` jako JSON) idzie do wszystkich członków pokoju,
też nadawcy; `ROOM_JOIN` zwraca ten sam snapshot. Snapshot jest podpisany
HMAC wspólnym `SESSION_SECRET` (`f.snapshot`, ważny 72 h) — po failoverze
klient wysyła go w `ROOM_JOIN` na zapasowy węzeł, a serwer odtwarza stan
tylko do pustego/nowego pokoju albo przy wyższej wersji; sfałszowany
snapshot odrzuca dołączenie (`SNAPSHOT_INVALID`).

Punkt 107: sygnalizacja WebRTC (`src/rtc.js`) — `RTC_OFFER`/`RTC_ANSWER`/
`RTC_ICE` relayowane punkt-do-punktu (`f.to`) tylko w pokoju i tylko przy
aktywnej zgodzie `CAMERA_CONSENT f.granted=1` obu stron; odwołanie
(`granted=0`) blokuje relay i powiadamia pokój, zgoda kasuje się po
rozłączeniu. `RTC_CONFIG` (tylko zalogowany) zwraca `f.iceServers` (JSON):
STUN z `STUN_URLS` (domyślnie `stun:stun.l.google.com:19302`) oraz TURN
efemerycznie z env `TURN_URL`+`TURN_SECRET` (punkt 132).
Limity: SDP 8000 znaków, kandydat ICE 1024 znaki.

## Dlaczego Node.js (a nie Server Ultra / Ktor)

Specyfikacja SERVER ULTRA to platforma AI 2026–2032 (LLM, storage, sprzęt
neuromorficzny) — wielokrotnie za duża na backend sesji gry; przejęliśmy z niej
zasady (kontrakty, obserwowalność, bezpieczeństwo, Docker/Coolify/VPS,
zero/low-cost), nie zakres. Node ESM + `ws` to najmniejszy sensowny stack:
jeden proces, jedna zależność, testy `node --test` bez frameworka. Klient
Kotlin dzieli kontrakt protokołu, nie kod — Ktor nie daje tu przewagi, a
wymagałby JVM i Gradle na serwerze.

## Uruchomienie lokalne (tryb dev, punkt 80)

```sh
npm install
npm test   # w tym test e2e: dwóch klientów, pokój, relay ruchu gry
# Własny serwer do testów z aplikacją (NIE produkcja):
SESSION_SECRET=<min-32-znaki> AGE_VERIFICATION_PROVIDER=dev-local \
  ALLOW_DEV_AUTH=1 PORT=8080 node src/index.js
curl http://127.0.0.1:8080/health   # status=ok / protocol=1 / rooms=0
```

Tryb dev (`ALLOW_DEV_AUTH=1` + `AGE_VERIFICATION_PROVIDER=dev-local`)
omija weryfikację 18+ wyłącznie lokalnie; przy `NODE_ENV=production`
serwer odmawia startu. Token sesji dla aplikacji podpisuje się sekretem
serwera (`signSession` z `src/auth.js`) — docelowo wyda go system kont.

Docker: `docker build -t gra-dla-par-server . && docker run -p 8080:8080
-e SESSION_SECRET=<min-32-znaki> gra-dla-par-server`

## Punkty 116–118: konta, moderacja, weryfikacja 18+

Punkt 116 (`src/db.js`, `src/accounts.js`): konta email+hasło (tylko hash
scrypt z solą), sesje jako podpisane tokeny w formacie `auth.js`
(claimy `sub`/`plan`/`ageVerified`/`role`/`sid`) z wierszem sesji w bazie
(hash SHA-256 tokenu — wylogowanie/ban/usunięcie unieważnia od razu).
Endpointy: `POST /auth/register`, `POST /auth/login`, `POST /auth/logout`,
`GET /auth/me`, `GET /auth/export` (RODO), `DELETE /auth/me` (RODO),
`POST /auth/age/verify`, `POST /auth/password` (punkt 154: zmiana hasła
po podaniu obecnego; unieważnia wszystkie sesje konta i wydaje świeżą
tylko temu urządzeniu; błędy CURRENT_PASSWORD_WRONG/WEAK_PASSWORD/
PASSWORD_UNCHANGED), `GET /auth/sessions` + `DELETE /auth/sessions/:id`
+ `POST /auth/sessions/revoke-others` (punkt 156: lista aktywnych sesji
— id i daty, bez hasha tokenu, IP i urządzenia; unieważnienie jednej
niebieżącej albo wszystkich pozostałych; błędy SESSION_NOT_FOUND/
CURRENT_SESSION), `POST /auth/email` (punkt 157: zmiana adresu e-mail
po podaniu obecnego hasła; unieważnia wszystkie sesje i wydaje świeżą
tylko temu urządzeniu; błędy INVALID_EMAIL/EMAIL_UNCHANGED/
CURRENT_PASSWORD_WRONG/EMAIL_TAKEN; bez maila potwierdzającego — brak
dostawcy poczty). Eksport/usunięcie, sesje i zmiana e-maila mają
interfejs w aplikacji (punkty 153, 156–157). Logowanie nie ujawnia, czy konto istnieje;
`/auth/*` ma osobny limit (`AUTH_RATE_LIMIT_PER_MINUTE`, domyślnie 30/IP).
Z `DATABASE_URL` dane trzyma Postgres (klient `pg`, migracje SQL
`accounts`/`sessions`/`reports`/`moderation_audit`/`age_verifications`
+ rejestr `schema_migrations`); baza niedostępna przy ustawionym
`DATABASE_URL` = odmowa startu. Bez `DATABASE_URL` tryb pamięci jak
dotąd (restart gubi konta — health pokazuje `accounts=memory`).

Punkt 117 (`src/moderation.js`): zgłoszenia z gry (`REPORT`/`BLOCK`
przez WS, tylko kategoria powodu z whitelisty, bez treści czatu) trafiają
do kolejki `GET /moderation/reports`; `POST /moderation/reports/:id/action`
z akcją `warn`/`block`/`ban`/`dismiss` zmienia status konta, przy
block/ban kasuje sesje i zapisuje audyt (`GET /moderation/audit`: kto,
co, kogo, kategoria, kiedy — bez treści). Dostęp tylko rola `moderator`
(konto z emaila na liście `MODERATOR_EMAILS`) albo nagłówek
`x-moderator-token` równy `MODERATOR_TOKEN` (min. 32 znaki); brak obu =
401/403. Ban/blokada egzekwowane przy logowaniu i AUTH WS. Retencja
zgłoszeń 90 dni.

Punkt 118 (`src/ageVerification.js`): kontrakt adaptera dostawcy
`verify(accountId, proof) -> {verified, method, expiresAt}`; generyczny
adapter HTTP (`AGE_PROVIDER_URL` + `AGE_PROVIDER_API_KEY`, timeout
`AGE_PROVIDER_TIMEOUT_MS`), mock (`AGE_PROVIDER=mock`, proof
`mock-adult`) tylko poza produkcją, bez dostawcy fail-closed. Zapisujemy
tylko status/metodę/ważność — żadnych dokumentów ani proof. Tokeny
invite etap 1 działają bez zmian. Health dokłada pola addytywne
`accounts=memory|postgres`, `moderation=ready`, `age=mock|provider|closed`
(invite etap 1 raportuje `age=provider`).

Env punktów 116–118 (szczegóły w `.env.example`): `DATABASE_URL`,
`DATABASE_SSL`, `AUTH_RATE_LIMIT_PER_MINUTE`, `MODERATOR_EMAILS`,
`MODERATOR_TOKEN`, `AGE_PROVIDER`, `AGE_PROVIDER_URL`,
`AGE_PROVIDER_API_KEY`, `AGE_PROVIDER_TIMEOUT_MS`.

## Czego tu jeszcze nie ma (świadomie)

Prawdziwego dostawcy weryfikacji 18+ (adapter jest, konto u dostawcy to
decyzja właściciela) i serwera TURN (sygnalizacja WebRTC jest, punkt 107,
poświadczenia efemeryczne punkt 132 — coturn to osobny hosting/env).
Pokoje są
w pamięci jednego procesu — restart gubi sesje pokojów, ale podpisany
snapshot klienta (punkt 106) pozwala odtworzyć stan gry na drugim węźle;
konta/sesje/zgłoszenia przeżywają restart tylko z `DATABASE_URL`.

## Punkt 128: audyt bezpieczeństwa/prywatności/odporności

Naprawy z testami regresji (`test/audit128.test.js`): token sesji kanoniczny
z limitami claimów; AUTH tylko raz na gniazdo, zmiana pokoju opuszcza
poprzedni, zgodność gry i blokad w pokoju, snapshot odtwarza tylko jego
uczestnik; limity połączeń WS (łącznie/per IP), pokoi i bufora wysyłki;
błędy handlerów HTTP/WS jako 500/ERROR zamiast crasha procesu; nagłówki
CSP/CORP i wymóg `application/json` dla POST; `TRUST_PROXY=1` tylko za
zaufanym proxy (rate limit per prawdziwe IP); filtr czatu łapie obejścia
(telefon z kropkami, `[at]`, goła domena, znaki zerowej szerokości), pola
tekstowe stanu gry też przechodzą SafeChat; LLM: cache bot_chat/summary
per konto, maks. 3 próby providerów, cooldown providera przy 401/403,
plan konta z bazy, `/llm` po wylogowaniu odrzucane (sesja sid musi istnieć);
moderacja: dedupe zgłoszeń, akcja tylko na OPEN, ban/block działa też na
tokeny invite (tabela `suspended_ids`, migracja 004) i zamyka żywe gniazda
WS; konta: maks. 10 sesji, eksport RODO ze zgłoszeniami przeciw kontu (bez
id zgłaszającego); retencja okresowa (zgłoszenia 90 dni, audyt 365 dni,
wygasłe sesje/zawieszenia, stare wpisy 18+ poza najnowszym); Dockerfile
produkcyjny (`NODE_ENV=production`, `npm ci` z lockfile).

Świadomie nadal otwarte: kod pokoju jako jedyny sekret wejścia (entropia
po stronie klienta), kody zaproszeń (`InviteCodes` w `matchmaking.js`)
niepodpięte w `index.js`, brak TLS/HSTS w aplikacji (terminacja na
proxy/hostingu), weryfikator Play Developer API (billing fail-closed
w produkcji do czasu konta Play Console).

## Punkty 131–133: billing z kontem, TURN efemeryczny, matchmaking losowy

Punkt 131 (`src/billing.js`, migracja `005_billing_purchases` w
`src/db.js`): `POST /billing/verify` i `POST /billing/restore` wymagają
sesji konta (`Authorization: Bearer <token konta>`, punkty 116–118);
bez autoryzacji, token invite i wylogowana sesja = 401, `accountId`
innego konta w body = 403. Plan (Free/Basic/Pro/Ultra/Max) zapisywany
na koncie (`accounts.plan` + `plan_expires_at`, przeliczany z zakupów
z grace period); token zakupu trzymany tylko jako hash SHA-256 i ten
sam zakup nie może nadać planu drugiemu kontu (409). Zakup
zwrócony/wygasły obniża plan do free; puste restore planu nie kasuje.
Eksport RODO zawiera zakupy bez hasha. Produkcja nadal fail-closed do
weryfikatora Play Developer API.

Punkt 132 (`src/rtc.js`, `deploy/coturn.conf.example`): poświadczenia
TURN efemeryczne zamiast statycznych `TURN_USERNAME`/`TURN_CREDENTIAL`
(nie są już czytane). Przy `TURN_URL`+`TURN_SECRET` (min. 16 znaków,
tylko env) zalogowany dostaje w `RTC_CONFIG` username
`<expiryUnix>:<accountId>` i credential `base64(HMAC-SHA1(TURN_SECRET,
username))` (TTL `TURN_TTL_SECONDS`, domyślnie 3600, 60..86400;
`f.turnExpiresAt`); coturn `use-auth-secret` + `static-auth-secret`
weryfikuje i odrzuca po expiry. Brak/krótki sekret albo brak
zalogowania = sam STUN (fail-closed), sekret nigdy w health/logach.

Punkt 133 (`src/matchmaking.js` podpięty w `src/index.js`):
`QUEUE_JOIN` (pola `f.game`, `f.audience=COUPLE|GROUP_SWINGERS`,
`f.gender`, `f.genderPreference`, `f.consentRandom=1`,
`f.consentGroup=1` dla grupy, `f.desiredPlayers`) -> `QUEUE_JOIN
f.status=waiting` albo `MATCH_FOUND` (`f.room`, `f.partner`, `f.game`,
`f.audience`, `f.maxPlayers`) do obu stron + `GAME_STATE`; klient
potwierdza `ROOM_JOIN session=<room>`. `QUEUE_LEAVE` kasuje bilet,
rozłączenie i wejście do znanego pokoju też. Warunki twarde: ta sama
gra/audience, preferencja obu stron, blokady moderacji (świeże przy
dopasowaniu), zgody i 18+ wyłącznie ze statusu konta/dostawcy albo
lokalnego dev — token invite etap 1 nie otwiera losowania
(`AGE_NOT_VERIFIED`), klient nie deklaruje wieku sam. Kolejka żyje
w pamięci węzła jak pokoje (failover Oracle/Render = ponowne
`QUEUE_JOIN` na drugim węźle); grupa startuje od dopasowanej pary
z pojemnością `maxPlayers`, pełne formowanie grupy to kolejny krok.
Health dokłada `matchmaking=ready`.
