# Punkt 77 — kompilacja Android/Compose i APK debug (24.12.2026)

Zainstalowano lokalnie Android SDK (platforma 35, build-tools 35.0.0)
i Gradle 8.9, złożono drzewo punktów 1–76 i uruchomiono
`:app:assembleDebug`. **BUILD SUCCESSFUL** — powstał APK debug
17 102 538 B, pakiet `pl.mojealterego.gradlapar`, wersja 1.0.0 (1),
minSdk 26, targetSdk 35, etykieta „Gra dla Par".
Uprawnienia: brak INTERNET; jedynie
`DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` dokładane przez AndroidX.
SHA-256 APK: `24e09fca8a884b44c7d491ad62e00431bc6f982bc5335955f6abdf2451b35dd6`.

## Błędy Compose znalezione i poprawione w tym punkcie (GameScreen.kt)

1. Blok aktywnej karty był zagnieżdżony w itemie rozgrywki
   (`state.activeCard?.let{card->item{...}}` wewnątrz PanelCard) —
   brakowało zamknięć itemu/PanelCard, przez co wszystkie panele
   parsowały się jako funkcje lokalne GameScreen (256 błędów).
   Aktywna karta jest teraz osobnym itemem LazyColumn (`if` + item).
2. `GameTheme.playerOneelse` — brak spacji przed `else` (3 miejsca).
3. Zduplikowane `val strings=...` w 8 panelach (punkt 69 dodał
   deklarację obok istniejącej).

Dodatkowo `app/build.gradle.kts`: `buildToolsVersion = "35.0.0"`
(AGP 8.7.3 domyślnie szuka 34.0.0).

## Testy

- `compileDebugUnitTestKotlin` przechodzi.
- `testDebugUnitTest`: executor testów Gradle nie może połączyć się
  przez socket w tym sandboxie (procesy Java mają zablokowane
  sockety) — to ograniczenie środowiska, nie testów. Same testy
  uruchomiono w punkcie 76 bezpośrednio: 381/381.
- Nadal niezweryfikowane: urządzenie/emulator, TalkBack, podpis release.

Zapis na main bez zmian: kolejność 1→77 po potwierdzeniu
Contents: write, bez punktu 39 i bez PNG punktu 61.
