# Audyt źródła HTML i decyzje portowania

## Zakres wejściowy
Plik „Podróż we Dwoje – Zestaw Gier dla Par” opisuje pięć trybów: Podróż we Dwoje (plansza 30 pól), Chińczyk dla Par, Klasyczny Chińczyk, Koło Namiętności i Architektura Intymności (cztery fazy). Zawiera też wybór nastroju, profile graczy, własne karty, kupony, dźwięki, minutniki i ekran finału.

## Wykryte braki w HTML
W skrypcie używane są identyfikatory `BOARD_LAYOUT`, `TILE_STYLES` i `CARDS_DB`, ale w przekazanym pliku nie ma ich definicji. Oryginalny JavaScript odwołuje się więc do niezdefiniowanych struktur. Nie można uznać źródłowej wersji za kompletną ani bezpośrednio przenieść brakującego układu planszy Journey, stylów pól i pełnej talii. Android zawiera jawny, własny katalog kart i deterministycznie opisane reguły zastępcze; nie są one przedstawiane jako wierna kopia brakujących danych źródłowych.

## Decyzja techniczna
- Kotlin + Jetpack Compose; interfejs i logika natywne, bez WebView, CDN i zewnętrznych fontów.
- Warstwy: domain (modele i reguły), data (lokalny zapis), ui (Compose + ViewModel).
- Brak konta, backendu, analityki i uprawnień sieciowych.
- Własne karty, nazwy graczy i pełny stan sesji zapisywane lokalnie.
- Zadania protokołu są dobrowolne; użytkownicy mogą zatrzymać lub pominąć zadanie. Treści nie obiecują efektów medycznych.
- Zapis stanu ma jawny schemat v9 i czyta wersje v1–v9; uszkodzony lub nieznany zapis powoduje bezpieczny fallback.
- Plansza Ludo została odwzorowana jako siatka 11×11 z trasą 40 pól, domkami i bazami; reguły gry znajdują się w domenowym GameEngine.
- Protokół zawiera fazy 1–3, ręczny Bypass z trzema krokami i pętlę re-inicjacji fazy 2.
- Ekran finału prezentuje zwycięzcę, punktację i cztery nagrody główne; wybór nagrody jest walidowany i zapisywany.

## Aktualny status portowania
### Zaimplementowane
- Pięć trybów dostępnych z poziomu menu.
- Plansza Journey 30 pól w układzie serpentynowym 5×6 z animowanymi znacznikami obu graczy, wyróżnionym START/META, animowaną kostką i ruchem obsługiwanym przez silnik domenowy.
- Plansza Ludo 11×11, 40 pól toru, cztery pozycje domku i cztery pola bazy na gracza.
- Wyjście z bazy, do trzech prób uzyskania 6, blokada współdzielenia pola przez własne pionki, zbicia, ruch do domku, dodatkowy rzut po 6 oraz punkty serc.
- Koło Namiętności z ośmioma sektorami, animacją zatrzymującą wskaźnik na wybranym wyniku, nagrodami ×1/×2 i rozliczeniem termometru po wykonaniu zadania.
- Karty-niespodzianki Journey z sześcioma efektami gameplay: MOVE_FORWARD, EXTRA_ROLL, BONUS_HEARTS, PULL_PARTNER, MOVE_BACK_WITH_HEARTS i SWAP_POSITIONS.
- Ochrona przed ponownym rzutem Journey/Ludo, gdy trwa rozstrzygnięcie; ActionDebouncer 300 ms w ViewModel; test równoległych zdarzeń i granicy interwału.
- Architektura Intymności: przełączanie ról, cisza radiowa, pomijanie kroków bez nagrody, jawne zakończenie i punktacja sesji.
- Protokołowe timery faz 1–4, automatyczny 180-sekundowy Bypass z trzema krokami, ręczna re-inicjacja i wizualny rytm oddechowy 6/6 / prowadnica ruchu.
- Karty, kupony, własne wpisy i ekrany podsumowania rozgrywki.
- Zapis offline-first całego stanu sesji w SharedPreferences, migracje schematu v1–v9 z metadanymi efektów kart i trwałym sessionId i testy odtwarzania danych Unicode i efektów kart.
- Ekran finału z wyborem jednej z czterech nagród głównych.
- Historia sesji: tryb, gracze, serca, zwycięzca, nagroda i czas zakończenia, z polityką idempotentnego upsertu.

### Otwarte ograniczenia
- Brak definicji `BOARD_LAYOUT`, `TILE_STYLES` i `CARDS_DB` w dostarczonym HTML oznacza, że nie można potwierdzić zgodności planszy Journey, stylów pól ani pełnej liczby i treści kart z nieobecną bazą źródłową.
- Plansza Journey jest układem zastępczym 5×6 i ma animowane znaczniki; animacje są płynnym przejściem między pozycjami, nie animacją poszczególnych kroków rzutu.
- Pionki Ludo mają płynną animację między bazą, torem i domkiem. Kostka animuje rzut na podstawie zapisywanego licznika i wyniku.
- Timery kart mają kontrolę start/pauza/reset oraz sygnał dźwiękowy i haptyczny na końcu odliczania; sygnały zdarzeń i finału są generowane lokalnie przez ToneGenerator.
- Dźwięk i wibracje mają wspólny przełącznik zapisany w GameState; wibracje korzystają z Compose HapticFeedback bez dodatkowych uprawnień.
- Historia zakończonych sesji jest zapisywana lokalnie w SharedPreferences; wpisy są aktualizowane po sessionId i ograniczone do 100 ostatnich.
- Gradle Wrapper 8.9 jest w repo i zgodny z AGP 8.7.3. Pełny build Androida, testy Compose/instrumentacyjne i test na urządzeniu nadal wymagają dostępnego Android SDK; nie są potwierdzone w tym środowisku.

## Weryfikacja dostępna lokalnie
- Czyste moduły domenowe Kotlin/JVM były kompilowane przez `kotlinc`.
- Testy domenowe uruchamiano przez lekki runner kompatybilny z używanymi asercjami JUnit; nie jest to uruchomienie Gradle/JUnit z projektu.
- Ostatnia weryfikacja obejmuje pełną sekwencję fazy 3, czasy kart, przejście Bypassu i zakończenie sesji.
- Odrębne scenariusze symulacyjne domeny sprawdzają przejścia stanów i reguły.
- Wyniki ostatniego lokalnego uruchomienia: 50/50 metod testowych oraz 21/21 scenariuszy symulacyjnych.
- Kompilacja Android/Compose, generowanie APK, testy na emulatorze i urządzeniu pozostają niezweryfikowane.
