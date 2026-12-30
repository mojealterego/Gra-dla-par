# Pakiet końcowy AAA — Gra dla Par (punkty 1–60)

Stan na 24.12.2026. Wszystkie punkty 1–60 są przygotowane lokalnie
(katalogi `punkt1` … `punkt60`, ścieżki plików jak w repozytorium)
i czekają na zapis na gałąź `main` repozytorium `mojealterego/Gra-dla-par`
(HEAD `4322e92` wg ostatnich weryfikacji). Nic z tego pakietu nie jest
jeszcze na `main`. Schemat zapisu gry v9, id kart i nagrody finałowe
bez zmian we wszystkich punktach. Treści subtelne, dobrowolne, z prawem
pominięcia; cele dotykowe UI min. 48 dp, opisy TalkBack.

Liczby końcowe (audyt tekstowy punktu 60): katalog 144 karty
(po 24 na kategorię, id unikalne 144/144), rejestr online 22 gry,
Biblioteka 39 gier, panele UI 26 (każdy 1 definicja + 1 wywołanie),
GameScreen 1307 linii, klucze GameStrings 69 PL + 69 EN, kopia
`server-ultra/` 372/372 plików zweryfikowanych git blob SHA-1.
Nowe testy: 339 (327 Kotlin `@Test` w najnowszych wersjach plików
testowych + 12 testów Node serwera), wszystkie napisane, żaden
nieuruchomiony (brak JDK/Android SDK w środowisku przygotowania).
Uwaga audytu: wcześniejsze sumy (319/342) wliczały 3 testy wycofanego
punktu 39 — po jego wycofaniu poprawna suma to 339.

## Lista punktów w kolejności zapisu

Zapisuj ściśle w kolejności 1 → 60, każdy punkt osobnym commitem
(wyjątek: punkt 41, patrz plan commitów). Pliki kumulatywne
(GameScreen, README, CHANGELOG, ROADMAP, AAA_CHECKLIST i inne
nadpisywane) w nowszym punkcie zawierają zmiany wcześniejszych —
nie wolno zmieniać kolejności ani pomijać punktów. Punkt 39 jest
wycofany: jego plików NIE zapisujemy (repozytorium Server zostaje
bez zmian), przechodzimy z 38 prosto do 40.

| Punkt | Pliki |
|---|---|
| 1 | app/src/main/java/pl/mojealterego/gradlapar/domain/CardCatalog.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/CardCatalogTest.kt |
| 2 | app/src/main/java/pl/mojealterego/gradlapar/domain/GameStatistics.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/GameStatisticsTest.kt |
| 3 | app/src/main/java/pl/mojealterego/gradlapar/domain/GameEngine.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/JourneyTilesTest.kt |
| 4 | CHANGELOG.md; README.md; docs/ROADMAP.md |
| 5 | app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt |
| 6 | app/src/main/java/pl/mojealterego/gradlapar/domain/Achievements.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/AchievementsTest.kt |
| 7 | app/src/main/java/pl/mojealterego/gradlapar/data/LocalGameRepository.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt |
| 8 | CHANGELOG.md; README.md; docs/PRIVACY.md; docs/RELEASE.md; docs/ROADMAP.md; docs/STORE_LISTING.md |
| 9 | app/src/main/java/pl/mojealterego/gradlapar/domain/FeedbackPolicy.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameFeedback.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/FeedbackPolicyTest.kt |
| 10 | app/src/main/java/pl/mojealterego/gradlapar/domain/EveningPlan.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/EveningPlanTest.kt |
| 11 | app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; docs/ACCESSIBILITY.md |
| 12 | CHANGELOG.md; README.md; docs/QA_TEST_PLAN.md; docs/ROADMAP.md; docs/STORE_ASSETS.md |
| 13 | app/src/main/java/pl/mojealterego/gradlapar/domain/CardCatalog.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/CardCatalogTest.kt |
| 14 | app/src/main/java/pl/mojealterego/gradlapar/data/LocalGameRepository.kt; app/src/main/java/pl/mojealterego/gradlapar/domain/BackupCodec.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/BackupCodecTest.kt |
| 15 | app/src/main/java/pl/mojealterego/gradlapar/data/LocalGameRepository.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameStrings.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt; app/src/test/java/pl/mojealterego/gradlapar/ui/GameStringsTest.kt |
| 16 | CHANGELOG.md; README.md; docs/AAA_CHECKLIST.md; docs/ROADMAP.md |
| 17 | app/src/main/java/pl/mojealterego/gradlapar/domain/TherapyBridge.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/TherapyBridgeTest.kt |
| 18 | app/src/main/java/pl/mojealterego/gradlapar/domain/NeverGame.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/NeverGameTest.kt |
| 19 | app/src/main/java/pl/mojealterego/gradlapar/domain/RoyalTruth.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/RoyalTruthTest.kt |
| 20 | CHANGELOG.md; README.md; app/src/main/java/pl/mojealterego/gradlapar/domain/ChemiaGame.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/ChemiaGameTest.kt; docs/AAA_CHECKLIST.md; docs/MARKET_NOTES.md; docs/PRIVACY.md; docs/ROADMAP.md; docs/STORE_LISTING.md |
| 21 | app/src/main/java/pl/mojealterego/gradlapar/domain/GameLibrary.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/GameLibraryTest.kt |
| 22 | app/src/main/java/pl/mojealterego/gradlapar/domain/TalkFlirtDare.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/TalkFlirtDareTest.kt |
| 23 | app/src/main/java/pl/mojealterego/gradlapar/domain/TendernessDice.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/TendernessDiceTest.kt |
| 24 | CHANGELOG.md; README.md; app/src/main/java/pl/mojealterego/gradlapar/domain/VelvetLattice.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/VelvetLatticeTest.kt; docs/AAA_CHECKLIST.md; docs/ROADMAP.md |
| 25 | app/src/main/java/pl/mojealterego/gradlapar/domain/OnlineSession.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/OnlineSessionTest.kt |
| 26 | app/src/main/java/pl/mojealterego/gradlapar/domain/GadgetControl.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/GadgetControlTest.kt |
| 27 | app/src/main/java/pl/mojealterego/gradlapar/domain/DatingGame.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/DatingGameTest.kt |
| 28 | CHANGELOG.md; README.md; app/src/main/java/pl/mojealterego/gradlapar/domain/SafeChat.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/SafeChatTest.kt; docs/AAA_CHECKLIST.md; docs/ONLINE_ARCHITECTURE.md; docs/PRIVACY.md; docs/ROADMAP.md; docs/STORE_LISTING.md |
| 29 | app/src/main/java/pl/mojealterego/gradlapar/domain/PlayingCards.kt; app/src/main/java/pl/mojealterego/gradlapar/domain/PokerGame.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/PokerGameTest.kt |
| 30 | app/src/main/java/pl/mojealterego/gradlapar/domain/BlackjackGame.kt; app/src/main/java/pl/mojealterego/gradlapar/domain/WarGame.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/BlackjackWarTest.kt |
| 31 | app/src/main/java/pl/mojealterego/gradlapar/domain/MakaoGame.kt; app/src/main/java/pl/mojealterego/gradlapar/domain/RummyGame.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/MakaoRummyTest.kt |
| 32 | CHANGELOG.md; README.md; app/src/main/java/pl/mojealterego/gradlapar/domain/GameLibrary.kt; app/src/main/java/pl/mojealterego/gradlapar/domain/OnlineSession.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/GameLibraryTest.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/OnlineSessionTest.kt; docs/AAA_CHECKLIST.md; docs/ROADMAP.md |
| 33 | app/src/main/java/pl/mojealterego/gradlapar/domain/OnlineProtocol.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/OnlineProtocolTest.kt; docs/API_CONTRACT.md |
| 34 | server/Dockerfile; server/README.md; server/package.json; server/src/auth.js; server/src/index.js; server/src/logger.js; server/src/protocol.js; server/src/rateLimit.js; server/src/rooms.js; server/test/server.test.js |
| 35 | server/src/chatFilter.js; server/src/matchmaking.js; server/src/moderation.js; server/src/privacy.js; server/test/matchmaking.test.js |
| 36 | CHANGELOG.md; README.md; docs/AAA_CHECKLIST.md; docs/ONLINE_ARCHITECTURE.md; docs/ROADMAP.md; docs/SERVER_ROADMAP.md |
| 37 | docs/SERVER_INTEGRATION.md |
| 38 | app/src/main/java/pl/mojealterego/gradlapar/domain/ServerAdapter.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/ServerAdapterTest.kt |
| 39 | WYCOFANY — NIE ZAPISYWAĆ (pliki dla repo Server; decyzja: Server bez zmian): server-repo/docs/GRA_DLA_PAR_GAME_SERVER.md; server-repo/tests/test_game_compose_static.py; server-repo/vps/compose.game.yaml; server-repo/vps/game.env.example |
| 40 | CHANGELOG.md; README.md; docs/AAA_CHECKLIST.md; docs/ROADMAP.md; docs/SERVER_ROADMAP.md |
| 41 | CHANGELOG.md; README.md; docs/AAA_CHECKLIST.md; docs/ROADMAP.md; docs/SERVER_INTEGRATION.md; docs/SERVER_ROADMAP.md; server-ultra/ (374 pliki: 372 kopii 1:1 z mojealterego/Server + MANIFEST.md + PROVENANCE.md; katalogi: tests 128, docs 73, atlas 63, reports 29, tools 26, vps 16, termux 14, catalog 7, examples 5, cloud 3, samples 1, scripts 1, korzeń 6 kopii + 2 pliki manifestu) |
| 42 | app/src/main/java/pl/mojealterego/gradlapar/domain/RoyalParty.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/RoyalPartyTest.kt |
| 43 | app/src/main/java/pl/mojealterego/gradlapar/data/LocalGameRepository.kt; app/src/main/java/pl/mojealterego/gradlapar/domain/PanelSessionCodec.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/PanelSessionCodecTest.kt |
| 44 | CHANGELOG.md; README.md; app/src/main/java/pl/mojealterego/gradlapar/domain/CardTranslations.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/CardTranslationsTest.kt; docs/AAA_CHECKLIST.md; docs/ROADMAP.md |
| 45 | app/src/main/java/pl/mojealterego/gradlapar/domain/BoundaryMap.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/BoundaryMapTest.kt |
| 46 | app/src/main/java/pl/mojealterego/gradlapar/domain/FiveSenses.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/FiveSensesTest.kt |
| 47 | CHANGELOG.md; README.md; app/src/main/java/pl/mojealterego/gradlapar/domain/DateCoupons.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/DateCouponsTest.kt; docs/AAA_CHECKLIST.md; docs/ROADMAP.md |
| 48 | app/src/main/java/pl/mojealterego/gradlapar/domain/CatalogTranslations.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/CatalogTranslationsTest.kt |
| 49 | app/src/main/java/pl/mojealterego/gradlapar/domain/BoundaryFilter.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/BoundaryFilterTest.kt |
| 50 | CHANGELOG.md; README.md; app/src/main/java/pl/mojealterego/gradlapar/domain/GratitudeJournal.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/GratitudeJournalTest.kt; docs/AAA_CHECKLIST.md; docs/ROADMAP.md |
| 51 | app/src/main/java/pl/mojealterego/gradlapar/domain/OnlineSession.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/OnlineSessionTest.kt |
| 52 | app/src/main/java/pl/mojealterego/gradlapar/domain/QuickEvening.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/QuickEveningTest.kt |
| 53 | CHANGELOG.md; README.md; app/src/main/java/pl/mojealterego/gradlapar/domain/EveningSummary.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/EveningSummaryTest.kt; docs/AAA_CHECKLIST.md; docs/ROADMAP.md |
| 54 | app/src/main/java/pl/mojealterego/gradlapar/domain/QuickActionGate.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/QuickActionGateTest.kt |
| 55 | app/src/main/java/pl/mojealterego/gradlapar/domain/EngineInvariants.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/EngineInvariantsTest.kt |
| 56 | CHANGELOG.md; README.md; app/src/main/java/pl/mojealterego/gradlapar/domain/GameLibrary.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/GameLibraryTest.kt; docs/AAA_CHECKLIST.md; docs/MARKET_NOTES.md; docs/ROADMAP.md |
| 57 | app/src/main/java/pl/mojealterego/gradlapar/domain/PanelSessionCodec.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameViewModel.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/PanelSessionCodecTest.kt |
| 58 | app/src/main/java/pl/mojealterego/gradlapar/domain/EveningSummary.kt; app/src/main/java/pl/mojealterego/gradlapar/domain/PanelTranslations.kt; app/src/main/java/pl/mojealterego/gradlapar/domain/QuickEvening.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; app/src/main/java/pl/mojealterego/gradlapar/ui/GameStrings.kt; app/src/test/java/pl/mojealterego/gradlapar/domain/PanelTranslationsTest.kt; app/src/test/java/pl/mojealterego/gradlapar/ui/GameStringsTest.kt |
| 59 | app/src/test/java/pl/mojealterego/gradlapar/ui/GameViewModelTest.kt; docs/AAA_CHECKLIST.md; docs/ROADMAP.md |
| 60 | CHANGELOG.md; README.md; app/src/main/java/pl/mojealterego/gradlapar/ui/GameScreen.kt; docs/AAA_CHECKLIST.md; docs/FINAL_PACKAGE.md; docs/ROADMAP.md |

## Plan commitów

1. Punkty 1–38, 40, 42–60: po jednym commicie na punkt, wiadomość
   np. `AAA punkt N: <krótki opis>`; po każdym commicie zweryfikuj,
   że HEAD `main` przesunął się dokładnie o ten commit.
2. Punkt 39: pomiń w całości (wycofany).
3. Punkt 41 (kopia Server, 374 pliki, ok. 3,1 MB): zapisz w kilku
   commitach wg katalogów, np. osobno: pliki korzenia + `catalog/`
   + `cloud/` + `examples/` + `scripts/`; `atlas/`; `docs/`;
   `reports/`; `termux/` + `tools/`; `vps/`; `tests/`; na końcu
   README/CHANGELOG/docs punktu 41. Plik binarny
   `server-ultra/samples/xor-neural.onnx` (1993 B) wymaga osobnego
   kanału zapisu binarnego (push plików tekstowych go nie przyjmie):
   wgraj go przez interfejs GitHuba (Add file → Upload files) albo
   lokalny `git add` + `git push` i zweryfikuj SHA-256 z
   `server-ultra/MANIFEST.md`.
4. Po ostatnim commicie (punkt 60) HEAD ma zawierać wszystkie pliki
   z tabeli; `docs/FINAL_PACKAGE.md` jest częścią punktu 60.

## Odblokowanie zapisu (Contents: write) krok po kroku

1. Wejdź na https://github.com/apps/meta-muse-ai/installations/new
   (konto `mojealterego`).
2. Wybierz instalację dla konta `mojealterego` i zaznacz repozytorium
   `Gra-dla-par` (albo „All repositories").
3. Sprawdź uprawnienia aplikacji: `Contents: Read and write`
   (samo Read daje błąd 403 „Resource not accessible by integration").
4. Jeśli GitHub pokaże zmianę uprawnień istniejącej instalacji,
   zaakceptuj ją (Review request / Accept new permissions) — bez tego
   zapis nadal będzie odrzucany.
5. Poczekaj chwilę na propagację i ponów zapis punktu 1; zatwierdź
   kartę akceptacji, gdy się pojawi (wygasła karta = akcja niewykonana,
   trzeba ponowić próbę, to nie jest błąd uprawnień).
6. Jeśli nadal 403: w ustawieniach instalacji sprawdź, czy na liście
   jest dokładnie `mojealterego/Gra-dla-par` (nie inne repo/konto)
   i czy uprawnienie Contents ma wartość write.

## Testy i build po uzyskaniu JDK 17 / Android SDK 35

Wymagania: JDK 17+, Android SDK Platform 35, emulator lub urządzenie
Android 8.0+ (minSdk 26). Gradle Wrapper 8.9 jest w repozytorium.

```bash
./gradlew :app:testDebugUnitTest   # 339 nowych testów + 53 istniejące
./gradlew :app:assembleDebug       # APK: app/build/outputs/apk/debug/
./gradlew :app:assembleRelease     # po skonfigurowaniu podpisu
```

Windows: `gradlew.bat` zamiast `./gradlew`. Testy serwera (Node):
w katalogu `server/` uruchom testy logiki (`node --test`), serwer
wymaga zależności `ws` z `server/package.json`. Po pierwszym
uruchomieniu testów popraw ewentualne błędy kompilacji/testów —
kod był przygotowywany tekstowo, bez kompilacji. Następnie przejdź
scenariusze z `docs/QA_TEST_PLAN.md` na emulatorze i urządzeniu
(w tym TalkBack, duża czcionka, rotacja, offline, regresja zapisu
v1–v9) oraz listę z `docs/ACCESSIBILITY.md`.

## Pozycje zewnętrzne — następny krok Andrzeja

1. Zapis na GitHub: odblokuj Contents: write (instrukcja wyżej),
   zatwierdzaj karty akceptacji i zapisz punkty 1–67 wg planu
   commitów (bez 39; 41 w kilku commitach; `.onnx` osobnym kanałem).
2. Testy/build: zainstaluj JDK 17 + Android SDK 35 (lub Android
   Studio), uruchom testy i build debug wg instrukcji wyżej;
   zgłoś wyniki/błędy do poprawy.
3. Urządzenie/TalkBack: zainstaluj APK na telefonie, przejdź
   `docs/QA_TEST_PLAN.md` i `docs/ACCESSIBILITY.md` (TalkBack,
   48 dp, kontrast, duża czcionka).
4. Podpis: utwórz własny klucz release (keystore poza repozytorium,
   sekrety nie trafiają do gita), skonfiguruj podpisywanie i zbuduj
   paczkę dystrybucyjną wg `docs/RELEASE.md`.
5. Grafiki: wykonane w punkcie 65 w systemie Prestige
   (`store-assets/`: ikona 512×512, grafika 1024×500, 3 ramki
   1080×1920 z hasłami PL; ramki to makiety paneli — po buildzie
   podmień prawdziwymi zrzutami; grafiki punktu 61 zastąpione,
   nie zapisywać); ikona launchera i splash w punkcie 66; opis sklepu
   i polityka prywatności są w `docs/STORE_LISTING.md`
   i `docs/PRIVACY.md`.
6. Hosting online/18+/moderacja: online nie działa bez backendu.
   Następny krok to decyzja o hostingu `server/` (VPS/Coolify wg
   `docs/SERVER_ROADMAP.md`), potem konta, baza, weryfikacja 18+,
   WebRTC/TURN, moderacja ludzka i ocena polityki Google Play
   (`docs/ONLINE_ARCHITECTURE.md`). Do tego czasu panele online
   pokazują zasady i zgody, ale nie łączą graczy.
7. Źródło Journey: układ planszy BOARD_LAYOUT i style pól
   TILE_STYLES nie występowały w dostarczonym HTML — jeśli masz
   oryginalne źródło, dostarcz je do weryfikacji zgodności talii
   i planszy; bez niego obowiązuje obecna plansza 30 pól.
8. Migracje po v9: schemat zapisu zostaje v9; decyzja o v10
   (i migracji v9 → v10) dopiero, gdy pojawi się potrzeba zmiany
   formatu — wtedy dopisać migrację i testy regresji zapisu.

## Aktualizacja: punkty 62–64 (redesign UI „Prestige")
Zapis obejmuje punkty 1–64 osobnymi commitami, BEZ punktu 39
(41 w kilku wg katalogów; binaria .onnx/PNG osobnym kanałem).
Punkt 62: domain/PrestigeDesign.kt + PrestigeDesignTest.kt (8 testów)
+ GameScreen (GameTheme/Material3 na tokenach). Punkt 63: GameScreen
(komponenty i panele, zero hardkodowanych kolorów). Punkt 64:
GameScreen (animacje/finał/Serif) + docs/DESIGN_SYSTEM.md +
README/CHANGELOG/ROADMAP/AAA_CHECKLIST/FINAL_PACKAGE + preview/
(mockup PNG i generator). Łącznie 347 nowych testów, nieuruchomionych.

## Aktualizacja: punkty 65–67 (domknięcie Prestige)
Zapis obejmuje punkty 1–67 osobnymi commitami, BEZ punktu 39
i BEZ grafik PNG punktu 61 (zastąpione przez punkt 65; z punktu 61
zapisujemy tylko dokumentację, jeśli jeszcze nie zapisana — pliki
docs punktu 61 są nadpisane kumulatywnie w punkcie 67).
Punkt 65: store-assets/ (ikona 512×512, feature 1024×500, 3 ramki
1080×1920, generator generate_store_assets_prestige.py; PNG
osobnym kanałem). Punkt 66: AndroidManifest.xml, MainActivity.kt,
res/values/{colors,strings,themes}.xml, res/values-v31/themes.xml,
res/drawable/{ic_launcher_background,ic_launcher_foreground,
ic_launcher_monochrome,splash_background}.xml,
res/mipmap-anydpi-v26/{ic_launcher,ic_launcher_round}.xml,
preview/launcher-splash-preview.png (+ generator). Punkt 67:
README, CHANGELOG, docs/DESIGN_SYSTEM.md, docs/STORE_ASSETS.md,
docs/AAA_CHECKLIST.md, docs/FINAL_PACKAGE.md. Łącznie nadal 347
nowych testów, nieuruchomionych.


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
