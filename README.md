# Gra dla Par — Android + serwer online

Natywna aplikacja Android (Kotlin + Jetpack Compose, bez WebView) z grami
dla par i grup oraz serwer sesji online (`server/`, Node.js). Treści są
oryginalne i subtelne, w wersji polskiej i angielskiej; w każdej grze
obowiązuje zgoda i pominięcie bez kary. Aplikacja działa offline-first:
stan rozgrywki, własne karty i historia sesji zapisują się lokalnie
(schemat zapisu v9).

**Status: punkty 1–158 przygotowane lokalnie, nic z tego zakresu nie jest
jeszcze zapisane na gałęzi main** (zapis czeka na uprawnienie
Contents: write w instalacji GitHub App). Nie jest to wydanie produkcyjne:
brakuje m.in. kont hostingu założonych przez właściciela, kluczy LLM
w środowisku backendu, weryfikacji wieku 18+ u dostawcy, moderacji
ludzkiej, AdMob/Play Console i testów na urządzeniu.

## Liczby (stan faktyczny, punkt 158)

- **Biblioteka gier: 113 pozycji**, w tym **70 gier z PDF-ów** właściciela
  (pokryte wszystkie **134 pozycje** źródłowe: „Sto Gier” 100 +
  „Rynek Pikantnych Gier” 34) pod oryginalnymi nazwami.
- **Rejestr online: 100 gier** (para 2 osoby, grupy do 8; znany gracz
  przez kod zaproszenia albo losowy, zgody na kamerę/mikrofon/grupę).
- **Talie kart: 48 kart PL/EN na każdą z 70 gier PDF** (3360 kart),
  klasyki Prawda/Wyzwanie/Butelka po 36, Kalambury 48, talie Biblioteki
  13 × 36 — razem **3984 karty BiCard**; **katalog kart 216**
  (6 kategorii po 36, pełne tłumaczenie EN). **Karty talii i katalogu
  łącznie: 4200** (policzone skryptem pomiarowym punktu 136; do tego
  324 krótkie opcje/stwierdzenia quizu, „Co wolisz?” i dwóch prawd).
- Punkt 136 usunął near-dublety talii (Jaccard tokenów ≥0,75): długie
  karty z 44 par PL / 80 EN do **0 / 0**, przepisując 131 kart przy
  zachowaniu id, liczby kart i efektów. Zostają wyłącznie udokumentowane
  szablon mechaniki (talia „duet-slow”: stała instrukcja + hasło);
  punkt 139 przepisał ostatnie pięć krótkich par `ClassicGames.kt`,
  więc poza tym szablonem nie ma par ≥0,75, a 4200 kart jest unikalnych
  dokładnie w PL i EN; pilnuje tego `DeckUniqueness136Test`.
- **Testy: domena 593/593, serwer 131/131** (uruchomione w punkcie 158;
  kompilacja Gradle całej aplikacji BUILD SUCCESSFUL, bez APK).

## Zakres punktów 1–158 (w skrócie)

- Tryby podstawowe: Podróż we Dwoje, Chińczyk dla Par i klasyczny, Koło
  Namiętności, Architektura Intymności; plansze, kostka, karty-niespodzianki
  z efektami, historia 100 sesji, statystyki, osiągnięcia, plan wieczoru,
  dziennik wdzięczności, Mapa Granic z filtrem katalogu.
- Gry klasyczne i biblioteczne (Prawda czy Wyzwanie, Butelka, Kalambury,
  quiz dla par, „Co wolisz?”, dwie prawdy, 13 talii Biblioteki) oraz gry
  karciane: poker, oczko/blackjack, wojna, makao, remik (stawki symboliczne).
- THE DATING GAME z botem Céleste podłączonym do modelu LLM (routing
  darmowych modeli Groq/OpenRouter, klucze tylko w środowisku backendu).
- Warstwa online: pokoje, matchmaking znany/losowy, bezpieczny czat
  z filtrem, blokady/zgłoszenia z odblokowaniem własnej blokady
  i listą blokad (UNBLOCK/BLOCK_LIST, punkt 138), gadżety BLE (limit właściciela, STOP),
  sygnalizacja WebRTC ze zgodą, autorytatywny stan serwera z podpisanym
  snapshotem failover.
- Konto: rejestracja/logowanie, eksport i usunięcie danych (RODO),
  zmiana hasła i adresu e-mail (obie unieważniają wszystkie sesje,
  świeża tylko temu urządzeniu; bez maila potwierdzającego — brak
  dostawcy poczty), lista aktywnych sesji z unieważnianiem
  pojedynczej albo wszystkich pozostałych (tylko daty, bez IP
  i urządzenia), panel konta Prestige PL/EN.
- Szata „Prestige”: śliwkowa czerń, złoto szampańskie, róż perłowy, kość
  słoniowa; tokeny i testy kontrastu WCAG AA w `domain/PrestigeDesign.kt`,
  opis w `docs/DESIGN_SYSTEM.md`.
- Języki PL/EN: interfejs, panele, katalog i talie kart.

## Plany i hosting

- Plany **Free / Basic / Pro / Ultra / Max**; proponowane ceny
  0 / 9,99 / 19,99 / 34,99 / 54,99 zł miesięcznie to propozycja do
  walidacji, nie oferta — prawdziwe ceny ustawi Google Play Console.
  Reklamy tylko Free i Basic; prawdziwy klient AdMob 24.4.0 + UMP
  4.0.0 w aplikacji (punkt 144: testowe ID tylko w debug, release
  bez ID właściciela = reklamy wyłączone, zgoda UMP przed
  personalizacją, rewarded tylko po callbacku nagrody) i serwerowa
  walidacja konfiguracji ADMOB_* (punkt 145) — prawdziwe reklamy
  wymagają konta AdMob właściciela; martwy placeholder reklam
  z punktu 95 usunięty w punkcie 147 (żadna reklama/nagroda nie
  jest udawana), a najkrótsze talie RoyalTruth i Aksamitnej Sieci
  rozbudowane do 24+24 i 24 kart PL/EN w punkcie 148 (klasyki
  36/48 i talie PDF 48 bez zmian). Płatności: prawdziwy klient Google Play Billing
  9.2.1 w aplikacji (punkt 141, mock tylko w jawnym trybie dev) i
  serwerowy weryfikator Play Developer API (punkt 142, service
  account tylko w env backendu, fail-closed) — prawdziwy zakup
  wymaga konta Play Console i produktów `plan.*` właściciela.
  Punkt 150 (audyt atrap): cache planu tylko z terminem serwera
  (legacy mock ignorowany w release), wygasły plan = Free na
  serwerze i kliencie, mock LLM nieudawany jako model, mock
  moderacji fail-closed, podgląd czatu/gadżetu i deklaracja 18+
  uczciwie oznaczone PL/EN; punkt 151 zaktualizował DPIA/politykę/
  regulamin do 1.1 i oznaczył historyczne dokumenty sklepowe.
- Hosting wyłącznie darmowy (**0 zł**): **Oracle Always Free** (główny)
  + **Render Free** (zapasowy, failover), ten sam `SESSION_SECRET` na obu.
  Konta zakłada właściciel; adresy serwerów wpisuje się potem w aplikacji.
  Kopia repozytorium Server właściciela jest projektowana dalej jako
  własny serwer gry; oryginał pozostaje bez zmian.

## Uruchomienie

Wymagania: JDK 17+, Android SDK Platform 35, emulator lub urządzenie
z Androidem 8.0+ (minSdk 26, targetSdk 35). Serwer: Node.js 20+.

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
cd server && npm test && npm start
```

Gotowy debug APK po udanym buildzie: `app/build/outputs/apk/debug/app-debug.apk`.
Projekt zawiera Gradle Wrapper 8.9 z przypiętym SHA-256 dystrybucji.

## Dokumentacja

`docs/` zawiera m.in. checklistę AAA i listę luk (`AAA_CHECKLIST.md`,
`AAA_LUKI.md`), architekturę online i kontrakt API (`ONLINE_ARCHITECTURE.md`,
`API_CONTRACT.md`), plan serwera (`SERVER_ROADMAP.md`), prywatność i regulamin
PL/EN, DPIA dla THE DATING GAME oraz plan testów QA. Dokumenty opisują stan
przygotowany lokalnie — pozycje oznaczone jako zewnętrzne (konta, klucze,
sklep, urządzenie) nie są wykonane.
