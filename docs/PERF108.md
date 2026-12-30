# Punkty 108–109: testy UI + wydajność/rozmiar

Data pomiarów: 2026-12-27. Zgodnie z korektą Andrzeja **nie budowano
żadnego APK** (też release do pomiaru) i nie dostarczano pliku APK.
Pomiary wykonano na istniejącym artefakcie z poprzedniego buildu.

## 1. Testy instrumented Compose (punkt 108)

Zależności dodane w `app/build.gradle.kts` (tylko testowe, wersja
aplikacji bez zmian, versionCode 105):

- `androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))`
- `androidTestImplementation("androidx.compose.ui:ui-test-junit4")` (z BOM: 1.7.6)
- `androidTestImplementation("androidx.test.ext:junit:1.2.1")`
- `androidTestImplementation("androidx.test:runner:1.6.2")`
  (runner był już ustawiony jako `testInstrumentationRunner`)
- `debugImplementation("androidx.compose.ui:ui-test-manifest")`

Testy w `app/src/androidTest/java/pl/mojealterego/gradlapar/ui/`
(9 testów, bez zmiany kodu aplikacji):

- `GameScreenUiTest` — prawdziwy publiczny `GameScreen` z
  `GameViewModel` na `FakeGameRepository` (reduced-motion włączone,
  splash statyczny): tytuł/podtytuł splash, `contentDescription`
  ekranu powitalnego, przycisk „Wejdź" ≥ 48 dp, po kliknięciu
  plansza główna (nagłówek, panel „Plany • Free", przewinięcie do
  sekcji „Wybierz grę").
- `PrestigeComponentsUiTest` — harnessy na publicznych komponentach:
  `PlansScreen` (heading „PLANY", karta Free opisana
  `contentDescription`, przyciski „Przywróć zakupy"/„Wróć do gry"
  ≥ 48 dp, callback wyboru planu i powrotu, wszystkie klikalne
  węzły ≥ 48 dp), `LockedFeatureCard` (opis komunikatu, heading,
  callbacki), `AdPlaceholderBanner` (etykieta + min. wysokość),
  `AdConsentCard` PL/EN (heading, obie opcje ≥ 48 dp, callbacki).
- `MainActivityLaunchTest` — smoke startu prawdziwej `MainActivity`
  przez `ActivityScenario` (stan RESUMED, aktywność się nie kończy).
- `FakeGameRepository` — repozytorium w pamięci do harnessów.

### Kompilacja

Środowisko: lokalne Gradle 8.9 (`~/workspace/tools/android/gradle-8.9`,
wrapper próbuje pobrać dystrybucję z sieci), JDK 17
(`~/workspace/tools/gra-test/jdk`), SDK
`~/workspace/tools/android/sdk`, zależności tylko z lokalnego Maven
(`settings.gradle.kts`). Brakujące artefakty testowe
(ui-test-junit4-android/ui-test-android 1.7.6, androidx.test
ext:junit/runner/core/monitor/annotation, espresso 3.5.0 i przechodnie)
dociągnięto istniejącym `~/workspace/tools/android/fetch.py` do
lokalnego Maven — poza projektem, bez zmian w `settings.gradle.kts`.

Wynik:

- W projekcie `gra-dla-par-build105`:
  `:app:compileDebugAndroidTestKotlin` **nie przechodzi obecnie przez
  kod główny innego, równoległego punktu** (nie przez testy):
  `GameStrings.kt:732` i `:1356` (brak przecinka po
  `PanelText.T540 to ...` w wierszach 731/1355) oraz
  `AuthoritativeOnline.kt:24` (`\d` w stringu Kotlina).
  Tych plików nie ruszano (poza zakresem 108–109) — do poprawy przez
  integratora/właściciela tamtego punktu.
- Weryfikacja w kopii roboczej `/tmp/gra108copy` (te same źródła,
  w kopii poprawione wyłącznie 3 błędy składni powyżej):
  `:app:compileDebugAndroidTestKotlin` — **BUILD SUCCESSFUL**
  (51 s; wcześniej wykryte i poprawione 6 błędnych importów
  ui-test: `assertExists`/`onNode`/`onAllNodes`/`and` są składowymi,
  nie importami).

### Uruchomienie

**Wymaga urządzenia/emulatora** — w tym środowisku `adb devices`
jest puste, więc testów nie uruchomiono. Na urządzeniu:
`./gradlew :app:connectedDebugAndroidTest` (po naprawie kodu
głównego powyżej). `assembleDebugAndroidTest` celowo nie budowano
(korekta: bez APK).

## 2. Rozmiar i skład APK (punkt 109, istniejący artefakt)

Artefakt: `app/build/outputs/apk/release/app-release-unsigned.apk`
z 2026-12-26 22:53 UTC, versionCode 105 / 1.105.0, minSdk 26,
target/compileSdk 35, SHA-256
`b59a551776a0f53be7cee8c7231f2baa8f212980cd33abde934c03eb882fe4fc`.
Narzędzia: `aapt2 dump badging/resources`, `dexdump`, listing ZIP.

| Składnik | Pliki | Nieskompresowane | W APK |
|---|---:|---:|---:|
| `classes.dex` (jeden) | 1 | 2 595 828 B | 1 224 360 B |
| `res/` + `resources.arsc` | 8 | 94 908 B | 91 189 B |
| `lib/` (.so, 4 ABI) | 4 | 37 392 B | 37 392 B |
| `assets/` (baseline.prof/.profm) | 2 | 4 354 B | 4 354 B |
| `META-INF/` | 50 | 452 B | 538 B |
| pozostałe (manifest, kotlin_builtins) | 10 | 37 717 B | 13 124 B |
| **APK razem** | **75** | **2 770 651 B** | **1 421 502 B (1,36 MiB)** |

- Dex dominuje: 86% rozmiaru APK. `dexdump`: 2 799 klas,
  14 430 method_ids, 10 320 field_ids, 14 407 string_ids,
  3 495 type_ids — daleko od limitu 64k metod, jeden dex wystarcza.
- `resources.arsc` 88 412 B, 134 zasoby (głównie biblioteki/locale);
  własne `res/` to tylko ikony/motywy XML po shrinku.
- Natywne `.so` to wyłącznie `libandroidx.graphics.path.so`
  w 4 ABI (7,3–10,8 KB każde). Przy dystrybucji przez Google Play
  AAB i tak dostarczy jedno ABI; przy sideload APK można rozważyć
  `abiFilters` (decyzja integratora, poza zakresem).
- Baseline profile bibliotek już jest w APK:
  `assets/dexopt/baseline.prof` 3 887 B + `baseline.profm` 467 B,
  ProfileInstaller 1.4.0 obecny w manifeście (przechodnio).

## 3. Baseline profile aplikacji

Dodano `app/src/main/baseline-prof.txt` — wąskie reguły HRF ścieżki
zimnego startu: `MainActivity` (`<init>`, `onCreate`),
`LocalGameRepository.<init>`, `GameViewModel.<init>`,
`GameScreenKt.GameScreen`, `MaisonSplash`, `PremiumFlipCard`.
AGP scala plik z profilami bibliotek, a R8 przepisuje nazwy na
zaciemnione (w istniejącym buildzie `combined_art_profile` ma już
nazwy zaciemnione, np. `GameScreenKt -> U1.m2` w mappingu, a
`MainActivity` zachowuje nazwę).

**Nieweryfikowane w tym punkcie:** scalenie nowego pliku do
`baseline.prof` — wymaga buildu release, którego korekta zabroniła.
Do potwierdzenia przy następnym buildzie integratora (rozmiar
`assets/dexopt/baseline.prof` powinien wzrosnąć o reguły aplikacji).
Docelowo profil ręczny zastąpić wygenerowanym na urządzeniu
(Baseline Profile Gradle Plugin / Macrobenchmark na splash +
wejście do gry) — wymaga urządzenia.

## 4. Audyt `proguard-rules.pro` (tylko raport, bez zmian)

- Reguły są minimalne i uzasadnione: coroutines
  (`MainDispatcherFactory`, `CoroutineExceptionHandler`, volatile),
  `SourceFile,LineNumberTable` do stacktrace'ów. Brak szerokich
  `-keep` — słusznie: w `src/main` nie ma refleksji
  (`Class.forName`, `kotlin.reflect`, `ServiceLoader`,
  `Serializable`, `@Keep`, WebView — grep pusty), kodeki zapisów są
  ręczne tekstowe, `org.json` jest z frameworka.
- R8 działa skutecznie: `usage.txt` 55 235 wierszy usuniętych
  elementów; m.in. klasy `material-icons-extended` usunięte
  (w kodzie aplikacji zero użyć `Icons.` — zależność
  `androidx.compose.material:material-icons-extended` jest martwa
  i kandydatem do usunięcia z `implementation`, ale to zmiana poza
  zakresem 108–109; zysk w APK prawdopodobnie ~0, bo R8 już tnie,
  zysk to czas buildu i ryzyko konfliktów).
- Podobnie `ui-tooling-preview` w `implementation` bez użyć
  `@Preview` w `src/main` — kandydat do przeniesienia/usunięcia
  przez integratora.
- Brak oczywistych braków reguł. Jedyna uwaga: przy dodaniu w
  przyszłości serializacji refleksyjnej/JS interfejsu trzeba będzie
  dopisać keepy — dziś niepotrzebne.

## 5. Czas startu

Bez urządzenia **nie da się uczciwie zmierzyć** czasu zimnego startu
(TTID/TTFD), klatek ani wpływu baseline profile. Proxy dostępne
offline: jeden dex 2,48 MiB nieskompresowany / 2 799 klas (mało jak
na Compose + Material3), brak multidex, splash statyczny przy
reduced-motion, baseline profile bibliotek obecny. Pomiar właściwy:
Macrobenchmark `StartupTimingMetric` + `FrameTimingMetric` na
urządzeniu, przed/po profilu z punktu 3.

## 6. Co wymaga urządzenia / integratora

1. Naprawa 3 błędów składni kodu głównego (GameStrings,
   AuthoritativeOnline) — potem kompilacja androidTest w projekcie
   powinna przejść jak w kopii.
2. `connectedDebugAndroidTest` na urządzeniu/emulatorze (9 testów).
3. Następny build release: potwierdzić scalenie
   `baseline-prof.txt` do `baseline.prof`.
4. Macrobenchmark startu i ewentualny generowany baseline profile.
5. Decyzje poza zakresem: usunięcie martwych zależności
   (material-icons-extended, ui-tooling-preview), `abiFilters`/AAB.
