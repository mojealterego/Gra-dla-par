# Punkt 76 — pierwsze uruchomienie testów (24.12.2026)

Zainstalowano lokalnie Amazon Corretto JDK 17 i Kotlin 2.0.21, złożono
finalny stan punktów 1–75 (bez 39, bez PNG punktu 61; GameHistoryCodec
i ActionDebouncer pobrane tylko do kompilacji z main, bo lokalna baza
ich nie zawierała) i uruchomiono testy.

## Wynik

- Kotlin/JVM: **369/369** (360 domena + GameStrings, 9 GameViewModel
  ze stubami ViewModel/GameRepository i kotlinx-coroutines).
- Node (server/): **12/12**.
- Razem: **381/381**.

## Błędy znalezione i poprawione w tym punkcie

1. `RummyGame.draw` — precedencja elvisa: karta ze stosu była nullable
   i plik się nie kompilował. Dodane nawiasy.
2. `GameStringsTest.enumTitlesFollowLanguage` — zmienna `pl` zasłaniała
   pakiet `pl.mojealterego...`. Zmienione nazwy na polish/english.
3. `GameHistoryCodec.decode` (plik z main) — `fold(emptyList())` bez
   typu nie kompilował się na Kotlin 2.0. Jawny
   `emptyList<GameHistoryEntry>()`.
4. `PrestigeDesign.TILE_IDLE` miał identyczny kolor jak `UNSELECTED`
   (0xFF1B0F26) — tokeny nie były unikalne. TILE_IDLE = 0xFF20122E.
5. Oczekiwania testów: streak po usunięciu wpisu z dziś to 2, nie 3
   (EveningHistoryTest); OnlineErrorCode ma 12 kodów, nie 11;
   BUTTON_PRIMARY_BG i PROGRESS_FILL celowo dzielą GOLD, więc stany
   mają 5 unikalnych kolorów, nie 6 (PrestigeDesignTest).

## Czego nadal nie zweryfikowano

- Kompilacja Android/Compose (GameScreen, MainActivity,
  LocalGameRepository) i build APK — nadal wymagają Android SDK.
- Testy na urządzeniu, TalkBack, podpis release.

Zapis na main bez zmian: kolejność 1→76 po potwierdzeniu
Contents: write, bez punktu 39 i bez PNG punktu 61.
