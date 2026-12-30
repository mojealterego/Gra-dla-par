# Changelog — Gra dla Par

## Nieopublikowane / przygotowane lokalnie (oczekują na zapis na main)
- Punkty 156-158 AAA: zarządzanie sesjami konta (GET /auth/sessions:
  id i daty utworzenia/wygasnięcia, flaga bieżącej, bez hasha tokenu,
  IP i urządzenia; DELETE /auth/sessions/:id tylko własna niebieżąca,
  cudza/nieistniejąca ten sam 404 SESSION_NOT_FOUND, bieżąca 400
  CURRENT_SESSION; POST /auth/sessions/revoke-others; panel konta
  PL/EN T730-T742/T751, domena fail-closed — dokładnie jedna bieżąca,
  sukces tylko przy revoked:true); zmiana adresu e-mail
  POST /auth/email (obecne hasło scrypt sprawdzane przed zajętością
  adresu, INVALID_EMAIL/EMAIL_UNCHANGED/CURRENT_PASSWORD_WRONG/
  EMAIL_TAKEN, unieważnia wszystkie sesje, świeża tylko temu
  urządzeniu, rola moderatora przeliczana, logowanie od razu nowym
  adresem; bez maila potwierdzającego — brak dostawcy poczty, UI
  mówi wprost, adres wpisywany dwukrotnie); dokumenty prawne 1.3
  (DPIA/polityka/regulamin, zapis 1.2 zachowany); integracja: Gradle
  BUILD SUCCESSFUL (debug+release Kotlin, unit+androidTest compile,
  offline), testy domeny 593/593, serwera 131/131, pakiety
  Oracle/Render 158 i backup 1-158. Bez APK, nic na main.
  Szczegóły: docs/PUNKTY156-158.md.
- Punkty 153-155 AAA: interfejs eksportu/usunięcia konta w aplikacji
  (panel konta PL/EN T700-T729: GET /auth/export z podglądem JSON,
  kopiowaniem i udostępnianiem, eksport bez hasła/tokenów — klient
  odrzuca klucze wrażliwe; DELETE /auth/me po przepisaniu frazy
  USUŃ/DELETE, sukces tylko przy deleted:true, czyszczenie lokalnej
  sesji i planu, 401 bez udawania usunięcia; wylogowanie też czyści
  plan); zmiana hasła POST /auth/password (obecne weryfikowane
  scrypt, nowe 10-128 i inne niż obecne, unieważnia wszystkie sesje
  konta, świeża sesja tylko temu urządzeniu); dokumenty prawne 1.2
  (DPIA/polityka/regulamin); integracja: Gradle BUILD SUCCESSFUL
  (debug+release Kotlin, unit+androidTest compile, offline), testy
  domeny 586/586, serwera 124/124, pakiety Oracle/Render 155
  i backup 1-155. Bez APK, nic na main.
  Szczegóły: docs/PUNKTY153-155.md.
- Punkty 150-152 AAA: audyt atrap/mocków/placeholderów fail-closed
  (cache planu tylko z terminem serwera, legacy plan_mock
  ignorowany w release, wygasły plan free na serwerze i kliencie,
  mock LLM nieudawany jako model Céleste, mock moderacji block,
  SafeChat/gadżet demo/deklaracja 18+ uczciwie oznaczone PL/EN,
  testy NoFake150 i audit150); aktualizacja nieaktualnych zapisów
  (DPIA/polityka/regulamin 1.1, banery historyczne AAA_LUKI/
  STORE_*/PRIVACY, checklisty sklepowe); integracja: Gradle
  BUILD SUCCESSFUL (debug+release Kotlin, unit+androidTest
  compile, offline), testy domeny 578/578, serwera 120/120,
  pakiety Oracle/Render 152 i backup 1-152. Bez APK, nic na
  main. Szczegóły: docs/PUNKTY150-152.md.
- Punkty 147-149 AAA: usunięty martwy placeholder reklam po
  punkcie 144 (PlaceholderAdAdapter/AdPlaceholder/AdStrings
  i „(placeholder)" z PlanStrings rewarded; nagroda wyłącznie
  po callbacku SDK AdMob, release bez ID właściciela = reklamy
  wyłączone, test NoPlaceholder147); audyt talii ClassicGames
  (klasyki 36/48, Biblioteka 13x36, PDF 70x48, katalog 216 —
  nie są krótkie; 5 krótkich par naprawił punkt 139) i rozbudowa
  najkrótszych talii RoyalTruth 12+12 -> 24+24 oraz Aksamitnej
  Sieci 12 -> 24 oryginalnymi kartami PL/EN; integracja: Gradle
  BUILD SUCCESSFUL (debug+release Kotlin, unit+androidTest
  compile, offline), testy domeny 572/572, serwera 116/116,
  pakiety Oracle/Render 149 i backup 1-149. Bez APK, nic na
  main. Szczegóły: docs/PUNKTY147-149.md.
- Punkty 144-146 AAA: prawdziwy klient Google Mobile Ads (AdMob)
  24.4.0 + UMP 4.0.0 (najnowsza 25.6.0 wymaga metadanych Kotlina
  2.4, projekt kompiluje 2.0.21); konfiguracja z meta-data
  manifestu (debug: testowe ID Google, release: ID właściciela
  z właściwości Gradle admob* spoza repo, brak = reklamy wyłączone
  fail-closed, SDK nieinicjalizowane, UI Prestige PL/EN T689-T698
  uczciwie pokazuje brak konta AdMob); zgoda UMP przed
  personalizacją (npa=1 bez zgody), baner menu, interstitial
  między sesjami z limitami AdPolicy, rewarded wyłącznie po
  callbacku nagrody SDK, plany od Pro bez reklam; serwerowa
  walidacja ADMOB_* z env (health ads=admob|disabled,
  GET /config/ads bez ID, testowe ID w produkcji odrzucane);
  integracja: Gradle BUILD SUCCESSFUL (debug+release Kotlin,
  unit+androidTest compile), testy domeny 565/565, serwera
  116/116, pakiety Oracle/Render 146 i backup 1-146. Bez APK,
  nic na main. Szczegóły: docs/PUNKTY144-146.md.
- Punkty 141-143 AAA: prawdziwy klient Google Play Billing 9.2.1
  (queryProductDetails dla produktów Basic/Pro/Ultra/Max,
  launchBillingFlow, queryPurchasesAsync, acknowledge po
  potwierdzeniu serwera, PURCHASED/PENDING, ponawianie połączenia;
  mock wyłącznie jawny tryb dev src/debug, UI Prestige PL/EN
  T676-T688 uczciwie pokazuje brak Play Console/produktów);
  serwerowy weryfikator Play Developer API subscriptionsv2.get
  (OAuth2 service account tylko z env PLAY_*, mapowanie
  active/grace/on hold/canceled/expired, fail-closed, MOCK-
  odrzucane); integracja: Gradle BUILD SUCCESSFUL (debug+release
  Kotlin), testy domeny 555/555, serwera 109/109, pakiety
  Oracle/Render 143 i backup 1-143. Bez APK, nic na main.
  Szczegóły: docs/PUNKTY141-143.md.
- Punkty 138-140 AAA: UNBLOCK end-to-end (protokół UNBLOCK/BLOCK_LIST,
  odblokowanie wyłącznie własnej blokady po AUTH, audyt bez treści
  czatu, trwałe blokady w bazie migracja 006_player_blocks,
  egzekwowanie w matchmakingu/relayu, klient Android Prestige PL/EN
  T667-T675 z listą moich blokad); 5 krótkich par ClassicGames
  przepisanych (near-dublety >=0,75 tylko szablon duet-slow,
  4200 kart unikalnych PL/EN); integracja: Gradle BUILD SUCCESSFUL,
  testy domeny 547/547, serwera 100/100, pakiety Oracle/Render 140
  i backup 1-140. Bez APK, nic na main.
  Szczegóły: docs/PUNKTY138-140.md.
- Punkty 135-137 AAA: klient Android — kolejka losowa QUEUE_JOIN/
  QUEUE_LEAVE/MATCH_FOUND (panel Prestige PL/EN, zgody, blokada
  partnera, anulowanie, grupa 3-8), konto w aplikacji (rejestracja/
  logowanie/wylogowanie, token w Android Keystore AES-GCM, maskowany),
  Bearer konta do /billing/verify i /billing/restore, pokoje
  zaproszeń z kodem; talie: near-dublety Jaccard >=0,75 usunięte
  (długie karty PL 44->0, EN 80->0; 131 kart przepisanych PL/EN,
  wyjątki: szablon duet-slow i 5 krótkich par ClassicGames),
  README do stanu faktycznego; integracja: kompilacja Gradle
  BUILD SUCCESSFUL, testy domeny 543/543, serwer 98/98, pakiety
  Oracle/Render 137 i backup 1-137. Bez APK, nic na main.
  Szczegóły: docs/PUNKTY135-137.md.
- Punkt 129 AAA: audyt aplikacyjny z naprawami (build127, bez Gradle/
  APK) — TalkBack: nagłówki paneli, liveRegion statusu/koła/kostki,
  selected w ChoiceRow, plansze jako jedno podsumowanie, reduced-motion
  kostki i koła, splash tylko przyciskiem, monogram G; PL/EN: figury
  kart J/Q/K, kategorie pokera i akcje Makao/Remika EN, status
  „Pole specjalne", cena planów wg języka, uczciwy tekst zgody
  reklamowej; talie: unikalne teksty katalogu (duble s11/s21 itd.),
  pomysły randek bez dubletów kuponów, 10 near-dubletów PdfCards123
  przepisanych; onboarding: osobna deklaracja 18+ (kodek v2);
  Prestige: tokeny typografii 14/16 sp, fonty UI na tokenach,
  colors.xml kompletne; listing docs/STORE_LISTING_129.md (tytuł
  <=30 zn., bez fałszywych deklaracji). Testy kotlinc+JUnit 511/511.
  Szczegóły: docs/PUNKT129.md.
- Punkt 126 AAA: integracja 122+123+124/125 w jedno drzewo
  (gra-dla-par-build126), liczby zgodne po scaleniu (113 gier,
  rejestr online 100, talie PDF 48 kart, katalog 216), pakiety
  Oracle/Render 126, backup punktów 1-126 z manifestem i SHA-256,
  audyt zapisu docs/PUSH_AUDIT_126.md. Bez APK, nic na main.
- Punkty 124-125 AAA: pełny audyt i sklep — krytyczny filtr czatu
  podpięty w relayu serwera, allowBackup=false, reduced-motion
  bez animacji nieskończonych, tłumaczenia domenowe EN
  (DomainTranslations124), martwe zależności usunięte, grafiki
  sklepowe Prestige PL/EN (docs/store-assets/), listing i checklisty
  Play/AdMob/billing (docs/AUDYT_124_125.md, STORE_LISTING_125.md,
  STORE_CHECKLIST_125.md). Serwer 69/69.
- Punkt 122 AAA: silnik mediów WebRTC w kliencie (org.webrtc
  io.github.webrtc-sdk:android 150.7871.10, BSD-3) pod sygnalizacją
  punktu 107 — kamera przednia + mikrofon tylko za zgodą obu stron
  i uprawnieniami systemowymi, ICE z RTC_CONFIG backendu (naprawiony
  parser iceServers), perfect negotiation, odwołanie zgody gasi
  media natychmiast, bez nagrywania. Manifest CAMERA/RECORD_AUDIO,
  panel wideo PL/EN. docs/PUNKT122.md.
- Punkt 123 AAA: talie do skali komercyjnej — gry PDF 24 -> 48 kart
  PL/EN na grę (70 gier, +1680 nowych autorskich kart, razem 3360,
  unikalne PL/EN także między grami), klasyki +12 na najpłytsze talie
  (Prawdy/Wyzwania/Butelka/Quiz/Co wolisz/Biblioteka 13 talii 24 -> 36,
  Kalambury 36 -> 48, Dwie prawdy 24 -> 36 rund), katalog główny
  144 -> 216 kart (36 na kategorię, tłumaczenia EN 216/216).
  MIN_DECK 48, test DeckScale123Test, docs/PUNKT123.md. Schema v9
  i id kart bez zmian, bez APK.
- Punkty 65–67 AAA: domknięcie Prestige poza ekranem gry — grafiki
  sklepowe Prestige (punkt 65: ikona 512×512, feature 1024×500,
  3 ramki 1080×1920, serifowe tytuły i ornament; zastępują grafiki
  punktu 61, których nie zapisujemy), ikona launchera adaptive
  z monochrome i splash Prestige (punkt 66: wektory res/, manifest
  z ikoną i motywem, MainActivity bez przestarzałej palety),
  dokumentacja i audyt zero hardkodowanych kolorów w UI (punkt 67).
- Punkty 62–64 AAA: redesign całego UI „Prestige" (profesjonalnie,
  elegancko, prestiżowo) — tokeny domenowe PrestigeDesign z testami
  kontrastu WCAG AA (8 testów), GameTheme/Material3 na tokenach
  (śliwkowa czerń, złoto szampańskie, róż perłowy, kość słoniowa;
  Serif systemowy dla tytułu i kart), wszystkie 26 paneli przez
  wspólne komponenty (PanelCard z złotą hairline, ChoiceRow,
  PrestigeOrnament, PrestigeProgress), zero hardkodowanych kolorów
  w GameScreen (34 → 0, Color.White 51 → 0), delikatne animacje
  i finał w złotym pierścieniu, docs/DESIGN_SYSTEM.md oraz mockup
  preview/prestige-ui-preview-1080x1920.png. Łącznie 347 nowych
  testów punktów 1–64, nieuruchomionych bez JDK/Android SDK.
- Punkt 61 AAA (ZASTĄPIONY przez 65 — nie zapisywać PNG): grafiki sklepowe rysowane programowo (PIL, paleta
  GameTheme) — store-assets/icon-512.png (512×512), feature-graphic
  1024×500, 3 ramki 1080×1920 z hasłami PL (makiety paneli, do
  podmiany prawdziwymi zrzutami po buildzie) + generator
  generate_store_assets.py; docs/STORE_ASSETS.md zaktualizowane.
- Punkty 57–60 AAA (finał pakietu): persystencja sesji paneli
  45–47/50/52 (PanelSessionCodec, zgodność wstecz), EN nagłówków
  i treści paneli 45–53 (GameStrings 69 kluczy + PanelTranslations)
  i zasady wszystkich gier w „Jak grać", testy ViewModel (9),
  audyt jakości całości 1–59 (poprawki: przycisk protokołu 48 dp,
  klucze SKIP/START w użyciu, korekta sumy testów) oraz
  docs/FINAL_PACKAGE.md z listą punktów 1–60, planem commitów
  i instrukcjami zapisu/testów. Łącznie 339 nowych testów punktów
  1–60 (327 Kotlin + 12 Node; wcześniejsze sumy wliczały 3 testy
  wycofanego punktu 39), nieuruchomionych bez JDK/Android SDK.
- Punkty 51–53 AAA: rejestr online 22 gry (Ekipa/Mapa Granic/Pięć
  Zmysłów/Kupony), „Wieczór w 15 minut" (QuickEvening, 8 testów),
  podsumowanie wieczoru do skopiowania (EveningSummary, 7 testów);
  łącznie 301 nowych testów, nieuruchomionych.
- Katalog kart: 30 → 96 kart, po 16 w każdej kategorii, wszystkie nastroje; zachowane dotychczasowe id kart; nowe testy kompletności katalogu (7 testów).
- Statystyki historii sesji: nowa czysta funkcja domenowa `GameStatistics`, testy jednostkowe (6 testów) i panel statystyk w historii rozgrywek.
- Plansza Journey: publiczna stała `GameEngine.journeyTileCategories` (28 pól), ikony kategorii na kafelkach, opisy dostępności (TalkBack) dla plansz Journey i Ludo oraz kostki; testy stałej i zgodności kategorii (4 testy).
- Dokumentacja: README i ROADMAP zaktualizowane o przygotowane zmiany, dodany ten changelog.
- Oprawa wizualna AAA: motyw w jednym miejscu, animowane tło, flip karty, wyróżnienie aktywnego gracza, animacja zwycięstwa.
- Osiągnięcia pary: 12 osiągnięć z historii sesji, testy jednostkowe (9 testów) i panel osiągnięć.
- „Jak grać": zasady pięciu trybów i zgody/pauzy; ograniczenie animacji zapisywane lokalnie poza schematem v9.
- Gotowość wydania: docs/PRIVACY.md, docs/STORE_LISTING.md, docs/RELEASE.md (checklisty, niewykonane).

- Dźwięk i haptyka AAA: czysta polityka feedbacku z testami (5 testów) i jeden moduł wykonawczy UI zamiast rozproszonych wywołań.
- Plan wieczoru / wyzwanie dnia: deterministyczny generator trzech kroków z daty, klimatu i historii; testy (8) i panel w UI.
- Dostępność i ergonomia: cele dotykowe 48 dp, kontrast akcentu, opisy TalkBack; docs/ACCESSIBILITY.md.
- QA i materiały sklepowe: docs/QA_TEST_PLAN.md i docs/STORE_ASSETS.md.

- Głębia treści: talia 96 → 144 karty (po 24 na kategorię; nastroje MIXED 72, ROMANTIC/PLAYFUL/SPICY po 24); testy katalogu zaktualizowane do progów 144/24.
- Kopia zapasowa: BackupCodec — eksport/import własnych kart i historii do tekstu z walidacją, limitami i bezpiecznym odrzuceniem uszkodzonych danych; testy (8) i panel w UI.
- Lokalizacja EN: kluczowe teksty UI w słownikach PL/EN (GameStrings), przełącznik języka zapisywany lokalnie, testy kompletności słowników (5); karty katalogu na tym etapie po polsku (EN katalogu w punkcie 48).
- Finalizacja AAA: docs/AAA_CHECKLIST.md — stan przygotowania, wymagania urządzenia/Android SDK/podpisu/grafik i plan pierwszego wydania.

Uwaga: powyższe zmiany nie są jeszcze na gałęzi main, a ich testy nie zostały uruchomione (brak JDK/Android SDK w środowisku przygotowania). Kompilacja debug/release, weryfikacja APK i testy UI nadal oczekują.

## Stan na main (21.12.2026)
- Fundament Android (Kotlin + Jetpack Compose, minSdk 26), pięć trybów gry, zapis offline schemat v9 z migracjami v1–v9.
- Historia ostatnich 100 sesji, kodek historii, 53 testy jednostkowe logiki domenowej.

## Punkty 17–20 AAA (przygotowane lokalnie, niewdrożone na main)
Port gier z Ultimate Edition Andrzeja (2026-12-23): 17 Most Zrozumienia
(3 talie po 12 kart), 18 Nigdy Przenigdy (20 kart), 19 Royal Truth dla Dwojga
(Prawda/Wyzwanie 12+12, wariograf, seria, przejęcie x2), 20 CHEMIA: Heat &
Chain (HEAT/CHAIN, treści subtelne) + docs/MARKET_NOTES.md. Panele w UI,
czysta logika domenowa z testami, bez zmiany schematu v9.

## Przygotowane lokalnie (punkty 21–24, niewdrożone)
- Biblioteka gier (30 pozycji, filtr intensywności/czasu, ulubione).
- Rozmawiaj • Flirtuj • Wyzwij (3 talie po 12 kart).
- Kości Czułości z prawem weta i Randka tygodnia.
- Aksamitna Sieć dla Dwojga (kooperacja, Protokół Zgody, limit rzutów).
- 33 nowe testy jednostkowe (łącznie 119 w punktach 1–24), nieuruchomione.

## Przygotowane lokalnie (punkty 25–28, niewdrożone)
- Rdzeń online: rejestr wszystkich 13 gier (para/grupa Swingers, znany/losowy
  gracz, zgody, matchmaking) z testami kompletności.
- Gadżety typu Lush: limit właściciela, zgoda, STOP, wygaśnięcie; testy.
- The Dating Game: bot, cele Coffee/Date/Intimate Date, dopasowanie, randka
  w ciemno po zgodzie obojga; testy.
- Bezpieczny czat z filtrem kontaktów i docs/ONLINE_ARCHITECTURE.md.
- Online wymaga backendu/kont/moderacji; testy nieuruchomione (brak JDK/SDK).

## Przygotowane lokalnie (punkty 29–32, niewdrożone)
- Gry karciane: talia 52 + poker Hold'em 2–8 i dobierany dla pary z
  ewaluacją układów i testami (9).
- Oczko/blackjack (3:2, krupier stoi na 17) i wojna z dogrywkami; testy (8).
- Makao (karty funkcyjne, makao/po makale) i remik uproszczony (meldunki,
  punktacja); testy (9).
- Integracja: rejestr online rozszerzony do 18 gier (test kompletności),
  Biblioteka gier 35 pozycji z kategorią karcianą, zasady w „Jak grać".
- Stawki symboliczne w sercach; online wymaga backendu; testy nieuruchomione.

## Przygotowane lokalnie (punkty 33–36, niewdrożone)
- Kontrakt API online v1 (docs/API_CONTRACT.md, OnlineProtocol: wiadomości,
  kody błędów, idempotencja) z testami klienta (6).
- Szkielet serwera server/ (Node ESM + ws, Docker): health, pokoje w pamięci,
  relay zdarzeń, rate limiting, logi z redakcją, auth-stub 18+ fail-closed.
- Matchmaking znany/losowy, filtr czatu serwerowy, blokady/zgłoszenia,
  retencja i eksport/usuwanie konta (RODO); testy logiki serwera (12).
- docs/SERVER_ROADMAP.md: etapy wdrożenia, koszty, hosting, skalowanie,
  kopie zapasowe, monitoring, polityka Google Play.
- Serwer nieuruchomiony i niehostowany; online nadal wymaga kont, bazy,
  WebRTC/TURN i moderacji. Testy nieuruchomione.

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

## Punkt 41 (przygotowany, niewdrożony)

Kopia repozytorium mojealterego/Server do `server-ultra/` w Gra-dla-par;
oryginał bez zmian, punkt 39 wycofany. Drzewo: 372 pliki / 3 112 691 B;
skopiowano i zweryfikowano 372/372 plików / 3 112 691 B git blob SHA-1
(delikatne wznowienie sekwencyjne po dwóch wstrzymaniach HTTP 429;
manifest w server-ultra/MANIFEST.md).

## Przygotowane lokalnie (punkty 42–44, niewdrożone)
- Royal Truth: Ekipa 3–8 graczy z edycją imion, rotacją, przejęciem x2,
  wariografem, serią, pominięciem bez kary i rankingiem po N rundach (10 testów).
- Persystencja sesji panelowych: PanelSessionCodec (Properties+Base64 v1,
  walidacja, limity, fallback) pod kluczem panel_sessions_v1 poza v9 (8 testów).
- Karty CHEMIA/Royal w wersji EN z fallbackiem PL; panele wg app_language (6 testów).
- Łącznie 233 testy w punktach 1–44, nieuruchomione; zapis na main zablokowany.

## Przygotowane lokalnie (punkty 45–47, niewdrożone)
- Mapa Granic: negocjowana zgoda dla 12 obszarów (Stop/Może/Tak obojga,
  wspólna mapa = przecięcie, Stop zawsze wygrywa), panel UI (9 testów).
- Pięć Zmysłów: 5 talii po 6 kart uważności, rundy po jednym zmysle,
  pominięcie bez kary, rotacja kart (8 testów).
- Kupony 52 randek: 13 motywów po 4 kupony, losowanie bez powtórek,
  realizacja/pominięcie z powrotem do talii (9 testów).
- Łącznie 259 testów w punktach 1–47, nieuruchomione; zapis na main zablokowany.

## Punkty 48–50 AAA (przygotowane lokalnie, niewdrożone na main)
- 48 Angielski katalog 144 kart (CatalogTranslations, fallback PL, 7 testów);
  aktywna karta i plan wieczoru w języku UI.
- 49 Filtr Mapy Granic (BoundaryFilter): STOP usuwa karty z tagami obszarów,
  MOŻE oznacza do rozmowy, rekomendacja klimatu; panel UI; 9 testów.
- 50 Dziennik wdzięczności (GratitudeJournal): wpis dziennie na osobę,
  podpowiedź dnia, seria wieczorów; panel UI; 9 testów.
- Łącznie 284 nowe testy w punktach 1–50, nieuruchomione. Zapis na main
  nadal zablokowany (403 Contents: write).

## Punkty 54–56 AAA (przygotowane lokalnie, niewdrożone)
- 54 QuickActionGate: anty-duplikat szybkich akcji UI (8 testów).
- 55 EngineInvariants + panel spójności + testy właściwości (9 testów).
- 56 Biblioteka 39 gier (Ekipa, Filtr Granic, Dziennik, Wieczór 15; +1 test);
  liczby rynkowe zweryfikowane ze źródłami (MARKET_NOTES).
- Łącznie 319 nowych testów punktów 1–56, nieuruchomionych.


## Punkt 68 (24.12.2026)

Finalny audyt gotowości zapisu: docs/PUSH_AUDIT.md — lista plików punktów 1–68, kolejność, kanały binariów, checklista odblokowania Contents: write. Zapis nadal zablokowany 403 (brak Contents: write); HEAD main 4322e92. Zapisu nie ponawiamy do potwierdzenia zmiany uprawnienia przez Andrzeja.

## Punkty 69–71 (24.12.2026)

- Punkt 69: kompletność PL/EN — audyt GameScreen (punkt 64): 592 wystąpienia
  literałów z literami, w tym 251 z polskimi diakrytykami (217 unikalnych).
  425 unikalnych napisów paneli/ekranu głównego przeniesionych do
  GameStrings jako PanelText (435 kluczy z tytułami trybów/klimatów/
  kategorii), tłumaczenia EN, panele i komponenty pomocnicze przyjmują
  język UI. Po zmianie: 0 literałów z diakrytykami w GameScreen
  (zostają nazwy języków, etykiety techniczne i napisy identyczne PL/EN).
  +3 testy GameStringsTest. Treści kart bez zmian (EN od punktów 44/48);
  treści domenowe (osiągnięcia, biblioteka, plan) nadal PL — poza zakresem
  literałów UI.
- Punkt 70: pierwsze uruchomienie — onboarding Prestige w 4 krokach
  (powitanie, zgoda i granice z potwierdzeniem, język i nastrój, szybki
  start Wieczór w 15 minut), czysta logika OnboardingFlow + kodek v1,
  persystencja osobnym kluczem onboarding_v1 poza schematem v9, panel
  w GameScreen z postępem, TalkBack i pominięciem na każdym kroku,
  ponowne pokazanie przyciskiem. Napisy PL/EN (16 kluczy PanelText,
  łącznie 451). +9 testów OnboardingTest.
- Punkt 71: finalny audyt i dokumentacja do punktów 1–71, odświeżona
  kopia zapasowa 1–71 z manifestem i SHA-256.
- Łącznie 359 nowych testów (347 + 3 + 9), nieuruchomionych
  (brak JDK/Android SDK). Schema v9/id kart/nagrody bez zmian.
  Zapis po potwierdzeniu Contents: write: 1→71 osobnymi commitami,
  BEZ 39 i bez PNG punktu 61 (41 w kilku; binaria osobnym kanałem).
  Zapisu na main nie ponawiano.

## Punkty 72–75 (24.12.2026)

- Punkt 72: profil pary i ustawienia — rocznica (dni razem, dni do
  rocznicy), cel wieczorów w tygodniu z postępem, ulubiony nastrój,
  notatka; czysta domena CoupleProfile + kodek v1, persystencja
  couple_profile_v1 poza v9, panel Prestige PL/EN. +8 testów.
- Punkt 73: historia wieczorów — wpis na dzień (serca, kroki Wieczoru
  w 15 minut, kupon, notatka), seria, okna 7/30 dni, sumy; domena
  EveningHistory + kodek v1, persystencja evening_history_v1 poza v9,
  panel z zapisem dnia i usuwaniem wpisów. +8 testów.
- Punkt 74: eksport podsumowań — profil + historia + wdzięczność
  w jednym tekście PL/EN do skopiowania, lokalnie, bez wysyłania;
  domena SummaryExport, panel z podglądem i kopiowaniem. +6 testów.
- Punkt 75: finalny audyt i dokumentacja do punktów 1–75, odświeżona
  kopia zapasowa 1–75 z manifestem i SHA-256. Audyt: 30 paneli,
  PanelText 477 kluczy kompletnych PL/EN, 0 literałów z diakrytykami
  i 0 hardkodowanych kolorów w GameScreen.
- Łącznie 381 nowych testów (359 + 8 + 8 + 6), nieuruchomionych
  (brak JDK/Android SDK). Schema v9/id kart/nagrody bez zmian.
  Lokalna lista wyczerpana. Zapis po potwierdzeniu Contents: write:
  1→75 osobnymi commitami, BEZ 39 i bez PNG punktu 61 (41 w kilku;
  binaria osobnym kanałem). Zapisu na main nie ponawiano.

## Punkt 76 (24.12.2026)

- Pierwsze uruchomienie testów lokalnie (Corretto JDK 17, Kotlin
  2.0.21, Node): **381/381** — 369 Kotlin (360 domena/GameStrings +
  9 GameViewModel) i 12 Node. Szczegóły: docs/TEST_RUN.md.
- Poprawki: RummyGame (elvis/nullability), GameStringsTest
  (zmienna pl zasłaniała pakiet), GameHistoryCodec (jawny typ fold),
  PrestigeDesign TILE_IDLE unikalny względem UNSELECTED, oczekiwania
  EveningHistory/OnlineProtocol/PrestigeDesign.
- Nadal niezweryfikowane: kompilacja Android/Compose i APK
  (wymaga Android SDK), urządzenie/TalkBack, podpis release.
- Zapis po potwierdzeniu Contents: write: 1→76, BEZ 39 i bez PNG 61.

## Punkt 77 (24.12.2026)

- Kompilacja Android/Compose: assembleDebug przechodzi, APK debug
  17,1 MB (pl.mojealterego.gradlapar 1.0.0, minSdk 26, targetSdk 35,
  brak uprawnienia INTERNET). Poprawki GameScreen: aktywna karta jako
  osobny item LazyColumn, `playerOne else`, zduplikowane deklaracje
  strings w 8 panelach; buildToolsVersion 35.0.0. Szczegóły:
  docs/APK_BUILD.md.
- Zapis po potwierdzeniu Contents: write: 1→77, BEZ 39 i bez PNG 61.

## Punkt 78 (25.12.2026)

- Pełny audyt gotowości zapisu 1–77 przeliczony od zera (docs/PUSH_AUDIT.md):
  740 plików w katalogach punkt1–punkt77, z tego do zapisu 727
  (721 tekstów UTF-8 przez push_files + 6 binariów osobnym kanałem:
  ONNX punktu 41 i 5 PNG punktu 65), wyłączonych 13 (punkt 39: 4,
  PNG punktu 61: 5, preview/ punktów 64 i 66: 4). Każdy plik tekstowy
  zweryfikowano ścisłym dekodowaniem UTF-8 (bez bajtów NUL, bez pustych).
- Poprawione błędy audytu punktu 77: brak sekcji punktu 77, zakres
  1→76 w treści i nieaktualne podsumowanie 669/6/13 z punktu 68
  w środku dokumentu. Listy plików 1–76 były zgodne z katalogami.
- CHANGELOG.md i docs/FINAL_PACKAGE.md przywrócone do pełnych wersji
  kumulatywnych (punkty 75–77 zawierały tylko skróty z ostatnimi
  wpisami; pełna treść z punktu 71 + wpisy 72–78), żeby zapis punktu 78
  nie nadpisał historii dokumentacji skrótem.
- Kopia zapasowa 1–77 zweryfikowana (731 plików, SHA-256 zgodny
  z manifestem, bez punktu 39 i PNG punktu 61; preview/ jest w kopii,
  ale nie idzie do zapisu) i odświeżona do 1–78 z manifestem.
- Bez zmian kodu gry, schematu v9, id kart i nagród. Nadal nic na main;
  zapis 1→78 po potwierdzeniu Contents: write („zmienione").
  Urządzenie/TalkBack i podpis release nadal otwarte.
