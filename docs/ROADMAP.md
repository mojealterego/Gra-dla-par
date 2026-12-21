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
- [ ] Ochrona idempotentna pozostałych szybkich akcji UI i testy ViewModel.
- [x] Lokalna kompilacja czystej domeny Kotlin/JVM i 53 testy jednostkowe logiki domenowej (stan 21.12.2026; bez Android SDK).
- [ ] Dalsze testy brzegowe i testy właściwości silnika.
- [ ] Testy UI i testy instrumentacyjne na emulatorze.
- [ ] Testy dostępności, TalkBack, kontrastu i rozmiarów ekranu.

## Etap 3 — Wydanie Android
- [x] Dodany Gradle Wrapper 8.9 (skrypty Linux/Windows, JAR z oficjalnego źródła, przypięty SHA-256 dystrybucji).
- [ ] Pełna kompilacja debug/release (oczekuje na Android SDK).
- [ ] Weryfikacja APK na emulatorze i fizycznym urządzeniu.
- [ ] Podpisywanie release (sekrety poza repozytorium).
- [ ] Rozmiar APK i ewentualny podział paczek dystrybucyjnych do 100 MB.
- [ ] Instrukcja instalacji i changelog.
