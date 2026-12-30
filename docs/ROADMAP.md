# Roadmap — Gra dla Par (Android)

## Etap 0 — Fundament projektu
- [x] Inicjalizacja repozytorium i gałęzi main.
- [x] Projekt Kotlin + Jetpack Compose, minSdk 26.
- [x] Warstwy domain / data / ui.
- [x] Lokalny zapis nazw graczy i własnych kart.
- [x] Brak WebView, backendu, kont i wymaganej sieci.
- [x] Pierwsze testy jednostkowe logiki domenowej.

## Etap 1 — Pełna zgodność funkcjonalna
- [x] Pięć trybów dostępnych z poziomu menu.
- [x] Uniwersalna obsługa nagród kart: punkty serc, wspólne nagrody, kupony i pomijanie bez nagrody.
- [x] Koło: 8 rodzajów pól źródłowych, nagrody ×1/×2, termometr +10/+15 po wykonaniu zadania, zmiana gracza po rozstrzygnięciu.
- [x] Podstawowy przepływ planszy 30 pól.
- [x] Podstawowe reguły wyjścia pionka w Chińczyku, ruch i zbicie w wersji dla par.
- [x] Losowanie kart według kategorii i nastroju.
- [x] Sześć efektów kart-niespodzianek Journey: ruch naprzód, dodatkowy rzut, bonus serc, dołączenie partnera, ruch wstecz z bonusem i zamiana pozycji.
- [x] Koło z termometrem postępu, animowanym obrotem 8 pól i zatrzymaniem na rzeczywiście wylosowanym sektorze.
- [x] Czterofazowy protokół: fazy 1–3, ręczny Bypass, trzy kroki Bypassu i re-inicjacja fazy 2 w kolejnej pętli.
- [x] Role Architekt/Odbiorca, przełącznik Ciszy Radiowej, pomijanie bez punktów i jawne zakończenie sesji z podsumowaniem.
- [x] Zgodne czasy protokołu: fazy 1–3, Bypass 25+75+80 s (łącznie 180 s) oraz karty re-inicjacji 180+180+150 s.
- [x] Automatyczne uruchomienie i przechodzenie przez trzy kroki Bypassu po upływie timerów.
- [x] Wizualny metronom 6/6 i prowadnica ruchu w fazie 2; bez medycznych deklaracji.
- [x] Kupony, własne karty, nazwy graczy.
- [x] Animowane znaczniki graczy na planszy Journey; płynne przejście między polami, rozdzielenie pionków na jednym polu, wyróżnione START/META.
- [ ] Pełny układ Journey i style pól — źródłowe BOARD_LAYOUT i TILE_STYLES nie występują w dostarczonym HTML.
- [x] Plansza Ludo 11×11 z trasą 40 pól, domkami i bazami zgodnymi ze współrzędnymi źródłowymi.
- [x] Reguły Ludo ze źródła: trzy próby wyjścia z bazy, blokowanie własnych pionków, dodatkowy rzut po 6, zbicia oraz punkty serc.
- [x] Zwycięstwo po wprowadzeniu wszystkich pionków na pola domku (postęp 40–43), zgodnie z oryginalnym HTML.
- [x] Wybór 2 lub 4 pionków na gracza.
- [x] Animowane pionki Ludo: przejście między bazą, torem i domkiem; animacja powrotu do bazy po zbiciu.
- [x] Animowana kostka z losowaniem klatki wyniku; każdemu rzutowi przypisany jest licznik, więc animuje się także powtórzony wynik.
- [ ] Pozostałe efekty planszy.
- [ ] Pełna talia kart i zgodność tekstów z zatwierdzonym źródłem.
- [x] Ekran finału z nazwą zwycięzcy, punktacją i wyborem czterech nagród głównych; nowa gra resetuje wynik.
- [x] Historia zakończonych rozgrywek: tryb, gracze, wynik serc, zwycięzca, nagroda i czas zakończenia; historia offline, idempotentne upsert po sessionId, limit 100 wpisów oraz wersjonowany GameHistoryCodec.
- [x] Minutniki kart z ręcznym startem, pauzą, resetem oraz sygnałem i wibracją po zakończeniu.
- [x] Sygnały zdarzeń i finału przez ToneGenerator oraz haptyka Compose; wspólny przełącznik dźwięku/wibracji, ustawienie zapisywane lokalnie.

## Etap 2 — Stabilność i offline-first
- [x] Walidacja własnych kart i ograniczenie długości pól.
- [x] Odczyt uszkodzonego zapisu kart z bezpiecznym fallbackiem.
- [x] Wersjonowany zapis całego GameState w lokalnym SharedPreferences.
- [x] Reset serc i pozycji graczy przy rozpoczęciu nowej gry, zgodnie z funkcją startową z HTML.
- [x] Odczyt enumów zapisu jako wartości tekstowych oraz round-trip zapisu z polskimi znakami i emoji.
- [x] Twardy limit 1000 własnych kart oraz odświeżanie tylko użytej kategorii talii.
- [x] Odtwarzanie rozgrywki po ponownym uruchomieniu aplikacji.
- [x] Bezpieczny fallback dla uszkodzonego zapisu i nieznanej wersji schematu.
- [x] Migracja zapisu v1–v8 do v9 z domyślnym identyfikatorem sesji; sessionId jest trwałym kluczem historii.
- [ ] Migracje kolejnych wersji lokalnego schematu (obecnie schemat v9).
- [x] Ochrona rzutów Journey/Ludo i kroków protokołu przed szybkimi duplikatami: ActionDebouncer 300 ms, synchronizacja i test równoległych akcji.
- [x] Ochrona idempotentna pozostałych szybkich akcji UI (punkt 54) i testy ViewModel (punkt 59, przygotowane lokalnie, nieuruchomione).
- [x] Lokalna kompilacja czystej domeny Kotlin/JVM i 53 testy jednostkowe logiki domenowej (stan 21.12.2026; bez Android SDK).
- [x] Dalsze testy brzegowe i testy właściwości silnika (punkt 55, przygotowane lokalnie, nieuruchomione).
- [ ] Testy UI i testy instrumentacyjne na emulatorze.
- [ ] Testy dostępności, TalkBack, kontrastu i rozmiarów ekranu.

## Etap 3 — Wydanie Android
- [x] Dodany Gradle Wrapper 8.9 (skrypty Linux/Windows, JAR z oficjalnego źródła, przypięty SHA-256 dystrybucji).
- [ ] Pełna kompilacja debug/release (oczekuje na Android SDK).
- [ ] Weryfikacja APK na emulatorze i fizycznym urządzeniu.
- [ ] Podpisywanie release (sekrety poza repozytorium).
- [ ] Rozmiar APK i ewentualny podział paczek dystrybucyjnych do 100 MB.
- [x] Instrukcja instalacji (README, sekcja Uruchomienie) i changelog (CHANGELOG.md od punktu 4, aktualizowany kumulatywnie).

## Etap AAA — przygotowane, oczekują na zapis na main
- [ ] Katalog 96 kart (po 16 na kategorię, wszystkie nastroje) + testy kompletności — przygotowane lokalnie, niewdrożone.
- [ ] Statystyki historii sesji (funkcja domenowa, testy, panel w UI) — przygotowane lokalnie, niewdrożone.
- [ ] Ikony kategorii pól Journey i opisy dostępności plansz oraz kostki + testy — przygotowane lokalnie, niewdrożone.
- [ ] Oprawa wizualna AAA (motyw, animowane tło, flip karty, wyróżnienie gracza, finał) — przygotowane lokalnie, niewdrożone.
- [ ] Osiągnięcia pary z historii sesji (domena, testy, panel UI) — przygotowane lokalnie, niewdrożone.
- [ ] „Jak grać" i ograniczenie animacji (reduced motion, persistencja lokalna) — przygotowane lokalnie, niewdrożone.
- [ ] Dokumenty wydawnicze: PRIVACY, STORE_LISTING, RELEASE — przygotowane lokalnie, niewdrożone.
- [ ] Uruchomienie testów jednostkowych nowej logiki (wymaga JDK/Android SDK).
- [ ] Dźwięk i haptyka AAA (polityka domenowa + moduł UI + testy) — przygotowane lokalnie, niewdrożone.
- [ ] Plan wieczoru / wyzwanie dnia (generator deterministyczny, panel UI, testy) — przygotowane lokalnie, niewdrożone.
- [ ] Dostępność i ergonomia (cele 48 dp, kontrast, TalkBack; docs/ACCESSIBILITY.md) — przygotowane lokalnie, niewdrożone; weryfikacja na urządzeniu otwarta.
- [ ] QA i materiały sklepowe (docs/QA_TEST_PLAN.md, docs/STORE_ASSETS.md) — przygotowane lokalnie, niewdrożone; scenariusze i grafiki do wykonania.
- [ ] Talia 144 karty (po 24 na kategorię, nastroje 72/24/24/24) + zaktualizowane testy katalogu — przygotowane lokalnie, niewdrożone.
- [ ] Kopia zapasowa własnych kart i historii (BackupCodec, panel UI, testy) — przygotowane lokalnie, niewdrożone.
- [ ] Lokalizacja EN kluczowych tekstów UI (GameStrings PL/EN, przełącznik języka, testy słowników); karty katalogu na tym etapie nadal PL (EN w punkcie 48) — przygotowane lokalnie, niewdrożone.
- [ ] Finalizacja AAA: docs/AAA_CHECKLIST.md i plan pierwszego wydania — przygotowane lokalnie, niewdrożone.

## Punkty 17–20 AAA (przygotowane lokalnie, niewdrożone na main)
Port gier z Ultimate Edition Andrzeja (2026-12-23): 17 Most Zrozumienia
(3 talie po 12 kart), 18 Nigdy Przenigdy (20 kart), 19 Royal Truth dla Dwojga
(Prawda/Wyzwanie 12+12, wariograf, seria, przejęcie x2), 20 CHEMIA: Heat &
Chain (HEAT/CHAIN, treści subtelne) + docs/MARKET_NOTES.md. Panele w UI,
czysta logika domenowa z testami, bez zmiany schematu v9.

## Po punktach 21–24
- Kolejne pakiety z analizy PDF: Mapa Granic (tak/może/nie), Pięć Zmysłów,
  kupony i plan randek 52 tygodni, persystencja paneli, EN nowych kart.
- Nadal: zapis 1–24 na main po odblokowaniu GitHub App, testy, build, urządzenie.

## Punkty 25–28 (warstwa online, przygotowane lokalnie, niewdrożone)
- [ ] 25 Rdzeń online każdej gry (para/grupa, znany/losowy, kamera, zgody).
- [ ] 26 Gadżety BLE typu Lush (limit właściciela, STOP, wygaśnięcie zgody).
- [ ] 27 The Dating Game (bot, cele, dopasowanie, randka w ciemno).
- [ ] 28 Bezpieczny czat + docs/ONLINE_ARCHITECTURE.md.
- [ ] Backend, konta, weryfikacja 18+, WebRTC, moderacja, ocena polityki
      Google Play — bez tego online nie działa. Plan etapów w architekturze.

## Punkty 29–32 (gry karciane, przygotowane lokalnie, niewdrożone)
- [ ] 29 Talia 52 + poker Hold'em 2–8 i dobierany dla pary (ewaluacja układów).
- [ ] 30 Oczko/blackjack 2–8 (3:2, krupier stoi na 17) + wojna 2–8.
- [ ] 31 Makao 2–8 (karty funkcyjne) + remik uproszczony 2–6 (meldunki).
- [ ] 32 Rejestr online 18 gier, Biblioteka 35 pozycji, zasady karciane
      w „Jak grać"; stawki symboliczne, online nadal wymaga backendu.

## Punkty 33–36 (backend etap 1, przygotowane lokalnie, niewdrożone)
- [ ] 33 Kontrakt API v1 (docs/API_CONTRACT.md, OnlineProtocol, testy).
- [ ] 34 Szkielet serwera server/ (Node+ws, Docker, health, pokoje, relay,
      rate limiting, auth-stub 18+ fail-closed).
- [ ] 35 Matchmaking/moderacja serwerowa, filtr czatu, retencja/RODO.
- [ ] 36 docs/SERVER_ROADMAP.md (etapy, koszty, hosting, Google Play).
- [ ] Etap 2+: baza, konta, weryfikacja 18+, WebRTC/TURN, moderacja ludzka.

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


Punkt 41: kopia mojealterego/Server do `server-ultra/` (oryginał bez zmian, punkt 39 wycofany); 372/372 plików skopiowanych 1:1 i zweryfikowanych git blob SHA-1 (delikatne wznowienie po dwóch wstrzymaniach HTTP 429) — szczegóły `server-ultra/PROVENANCE.md`.

## Punkty 42–44 (przygotowane lokalnie, niewdrożone)
- [x] 42 Royal Truth: Ekipa 3–8 (edycja imion, rotacja, ranking/remis).
- [x] 43 Persystencja sesji panelowych poza schematem v9.
- [x] 44 Karty CHEMIA/Royal EN z fallbackiem PL.
- [ ] Zapis na main po odblokowaniu Contents: write (kolejność 1→44);
      testy i build po uzyskaniu JDK/Android SDK.

## Punkty 45–47 (przygotowane lokalnie, niewdrożone)
- [x] 45 Mapa Granic (negocjowana zgoda, 12 obszarów, przecięcie zgód).
- [x] 46 Pięć Zmysłów (5 talii po 6 kart, rundy, pominięcie bez kary).
- [x] 47 Kupony 52 randek (13 motywów po 4, losowanie bez powtórek).
- [ ] Zapis na main po odblokowaniu Contents: write (kolejność 1→47);
      testy i build po uzyskaniu JDK/Android SDK.

## Punkty 48–50 (przygotowane lokalnie, niewdrożone)
- [x] 48 Angielski katalog 144 kart z fallbackiem PL.
- [x] 49 Filtr Mapy Granic na katalog + rekomendacja klimatu.
- [x] 50 Dziennik wdzięczności + seria wieczorów.
- [ ] Zapis na main po odblokowaniu Contents: write (kolejność 1→50);
      testy i build po uzyskaniu JDK/Android SDK.

## Punkty 51–53 AAA (przygotowane lokalnie, niewdrożone)
51 rejestr online 22 gry; 52 wieczór w 15 minut; 53 podsumowanie
wieczoru. Zapis na main po odblokowaniu Contents: write (1→53).

## Punkty 54–56 AAA (przygotowane lokalnie, niewdrożone)
- [x] 54 Ochrona idempotentna pozostałych szybkich akcji UI (QuickActionGate).
- [x] 55 Testy brzegowe/właściwości silnika (EngineInvariants + panel spójności).
- [x] 56 Biblioteka gier 39 pozycji + weryfikacja liczb rynkowych ze źródłami.
- [ ] Zapis na main po odblokowaniu Contents: write (kolejność 1→56);
      testy i build po uzyskaniu JDK/Android SDK.

## Punkty 57–59 AAA (przygotowane lokalnie, niewdrożone)
- [x] 57 Persystencja sesji paneli 45–47/50/52 w PanelSessionCodec
      (ten sam klucz panel_sessions_v1, zapisy z punktu 43 zgodne).
- [x] 58 EN nagłówków i treści paneli 45–53 (GameStrings +
      PanelTranslations) oraz zasady wszystkich gier w „Jak grać".
- [x] 59 Testy ViewModel (bramka rzutów, mutacje, merge sesji paneli,
      kopia zapasowa) + porządki dokumentacji.
- [ ] Zapis na main po odblokowaniu Contents: write (kolejność 1→59);
      testy i build po uzyskaniu JDK/Android SDK. Łącznie 339 nowych
      testów punktów 1–60 po korekcie audytu (bez wycofanego punktu 39), nieuruchomione.

## Punkt 60 AAA — audyt i pakiet końcowy (przygotowane lokalnie)
- [x] Audyt tekstowy całości 1–59: kumulatywność plików, panele
      26× (1 definicja + 1 wywołanie), bilans nawiasów, rejestr
      online 22 / Biblioteka 39 / „Jak grać" / EN 69 kluczy,
      liczby kart 144 i testów 339; poprawki audytowe w GameScreen.
- [x] docs/FINAL_PACKAGE.md: punkty 1–60 w kolejności zapisu,
      plan commitów (41 w kilku, .onnx osobnym kanałem, bez 39),
      instrukcje Contents: write oraz testów/builda, pozycje
      zewnętrzne z następnym krokiem Andrzeja.
- [ ] Zapis na main po odblokowaniu Contents: write (1→60 bez 39);
      testy/build/urządzenie/podpis/grafiki/hosting wg FINAL_PACKAGE.
      Lokalna checklista AAA jest tym samym wyczerpana.

- Punkty 62–64 AAA: redesign całego UI „Prestige" — tokeny
  PrestigeDesign z testami kontrastu WCAG AA (8 testów), Material3
  na tokenach, wszystkie 26 paneli przez wspólne komponenty, zero
  hardkodowanych kolorów w GameScreen, animacje i finał,
  docs/DESIGN_SYSTEM.md, mockup preview/. Łącznie 347 nowych
  testów punktów 1–64, nieuruchomionych; zapis 1–64 bez 39.
