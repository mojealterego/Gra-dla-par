# Punkt 113 — osiągnięcia podpięte do statystyk + talie PDF pogłębione do 12 kart

Data: 27.12.2026. Praca lokalna, bez nowego APK, bez zapisu na main/GitHub,
koszt 0 zł. Nazwa aplikacji Gra dla Par, THE DATING GAME bez zmian, oryginał
mojealterego/Server nietknięty. Domyka dwa jawnie zgłoszone braki z punktów
110 i 112. Nie jest to kompletny produkt ani klasa AAA; blokery bez zmian
(GitHub „zmienione", konta Oracle/Render, klucze LLM, AdMob/Play Console).

## 1. Osiągnięcia: statystyki klasyków, Biblioteki i gier PDF naprawdę zasilają postęp

Przyczyna braku z punktu 110: panel osiągnięć wołał
`Achievements.evaluate(history)` bez statystyk, a sesje klasyków/Biblioteki
żyły lokalnie w panelach — nowe osiągnięcia zawsze pokazywały postęp 0.

Zmiany:

- `ui/GameScreen.kt`: sesje klasyków (7 gier), talii Biblioteki i gry PDF
  hoistowane do `GameScreen` (state hoisting); panele `ClassicGamesPanel`
  i `PdfGamesPanel` dostają sesje i callbacki. Panel osiągnięć woła
  `Achievements.evaluate(history, classicStats)`. Przełączenie talii
  Biblioteki / gry PDF i restart gry PDF składają bieżącą sesję do bazy
  statystyk (`merge`), więc liczniki rosną zamiast się cofać i nie giną
  przy przewijaniu LazyColumn.
- Suma statystyk zapisywana poza schematem v9 pod osobnym kluczem
  SharedPreferences `classic_stats_v1` (jak monetyzacja), więc postęp
  przetrwa restart aplikacji; zapis gry v9 i istniejące zapisy bez zmian.
- `domain/Achievements.kt`:
  - `ClassicPlayStats` ma nowe pola `pdfCardsDone` i `pdfGamesPlayed`
    (z wartościami domyślnymi — zgodność wstecz).
  - `fromSessions(...)` przyjmuje `pdfSessions`; gra/talia liczy się jako
    „zagrana" dopiero po realnej aktywności (ukończona/pominięta runda),
    nie po samym otwarciu panelu.
  - `merge()` sumuje liczniki i łączy zbiory id.
  - `ClassicStatsCodec` — format v1, uszkodzony zapis dekoduje się do
    pustych statystyk, nigdy nie wyrzuca wyjątku.
  - Karty gier PDF zasilają osiągnięcia Biblioteki (`library_first`,
    `library_cards_50` liczą Bibliotekę + PDF).
  - 4 nowe osiągnięcia PDF dopisane na końcu listy: `pdf_first`,
    `pdf_games_10`, `pdf_games_all` (cel 70), `pdf_cards_50`.
    Istniejące 23 id i ich kolejność bez zmian (łącznie 27 osiągnięć).

## 2. Talie 70 gier z PDF-ów: 6 → 12 unikalnych kart na grę

- Przed: 70 gier × 6 kart = 420 kart, generyczne szablony mechanik
  powtarzane między grami (np. ta sama karta DECK z podmienioną nazwą).
- Po: 70 gier × 12 kart = **840 kart PL/EN**, każda unikalna w obrębie
  gry i między grami (840/840 unikalnych tekstów PL i 840/840 EN),
  napisana pod mechanikę konkretnej gry (sekretne misje kampanii, typy
  kart Arkanów, siatka Sapera, pytania A/B/C quizu wiedzy, zdania z luką
  sędziego itd.). Wszystkie 70 gier osiągnęło 12 kart — żadna nie wymagała
  dublowania treści.
- Treść subtelna/negocjowana jak dotąd: zero explicit, zero alkoholu,
  zgoda i granice, stop/pominięcie bez kary wplecione w część kart
  (i w mechanice sesji). Id, tytuły PL/EN, mechaniki i intensywności gier
  bez zmian; pokrycie PDF (134 pozycje) bez zmian.

## Weryfikacja

- Testy domeny (kotlinc 2.0.21 + JUnit 4.13.2, cała domena + testy domeny,
  54 klasy testów): **444/444 OK**. W tym nowe testy punktu 113:
  kolejność/id osiągnięć z dopisanymi PDF, świeże sesje nie liczą się jako
  zagrane, rozgrywka PDF zasila Bibliotekę i osiągnięcia PDF (postęp rośnie
  po przełączeniu gry), kodek statystyk (round-trip + uszkodzony zapis),
  `merge`, talie ≥12 kart unikalnych globalnie i bez alkoholu.
- Przy okazji naprawione przestarzałe oczekiwanie z punktu 112:
  `OnlineSessionTest.registryCoversEveryGame` oczekiwał 30 gier online,
  rejestr ma 100 po punkcie 112 (test nie był wtedy zaktualizowany).
- Kompilacja całej aplikacji `:app:compileDebugKotlin` (Gradle 8.9,
  bez budowania APK): **BUILD SUCCESSFUL** (3 min, 14 zadań; jedyne ostrzeżenie to wcześniejsza deprecjacja `Divider` w GameScreen, niezwiązana z punktem 113).

## Ograniczenia (wprost)

- Statystyki osiągnięć liczą rozgrywkę w panelach klasyków/Biblioteki/PDF
  na tym urządzeniu; rozgrywka online i inne panele (np. CHEMIA, Royal)
  nadal nie zasilają osiągnięć klasyków.
- Nazwy graczy w sesjach paneli pochodzą z momentu startu aplikacji
  (zachowanie sprzed punktu 113); zmiana imion w trakcie nie odświeża
  sesji paneli.
- Talie mają po 12 kart — głębsze niż 6, ale to nadal nie są talie
  komercyjnej skali; mechaniki specjalne gier (np. siatka Sapera, szachy)
  mają własne silniki w domenie, a karty je opisują/wspierają.
- Brak testów na urządzeniu/TalkBack dla zmienionego UI; zweryfikowana
  jest kompilacja i logika domeny.
