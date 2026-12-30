# Punkt 126 — integracja 122+123+124/125 (27.12.2026)

Drzewo: `~/workspace/projects/gra-dla-par-build126` (baza build121
+ talie 123 + audyt/sklep 124–125 + silnik WebRTC 122).
Bez nowego APK (decyzja Andrzeja), nic na main (HEAD 4322e92),
zapis dopiero po „zmienione" (Contents: write). Nazwa Gra dla Par
i THE DATING GAME bez zmian. Hosting tylko darmowy Oracle+Render.

## Scalenie i konflikty

- Talie (123) i audyt (124) zmieniały te same pliki:
  `ui/GameStrings.kt` (talie: 216 kart; audyt: 113 gier/100 online)
  i `ui/GameStringsTest.kt` — scalone ręcznie, liczby po scaleniu:
  **113 gier w bibliotece, rejestr online 100, talie PDF 48 kart
  na grę (3360), katalog główny 216 kart**. Onboarding mówi teraz
  „113 gier w bibliotece, 216 kart katalogu PL i EN, pełna gra
  offline w planie Free".
- Punkt 122 dołożony w drzewie integracyjnym (kopie plików także
  w `gra-dla-par-122-webrtc`): silnik org.webrtc, manifest
  CAMERA/RECORD_AUDIO, panel wideo, parser ICE, `f.player`
  w ROOM_JOIN. Szczegóły: docs/PUNKT122.md.
- Audyt 124 w całości: filtr czatu w relayu, allowBackup=false,
  reduced-motion, DomainTranslations124, martwe zależności,
  grafiki sklepowe docs/store-assets/ (feature graphic PL/EN,
  ikona 512, 4 ramki PL/EN — makiety do podmiany zrzutami
  z urządzenia), STORE_LISTING_125.md, STORE_CHECKLIST_125.md.

## Weryfikacja (uruchomione w tym środowisku)

- Serwer: `npm test` **69/69** (65 z punktu 121 + 4 audytowe 124;
  e2e RTC z nowym `f.player`).
- Domena: kotlinc 2.0.21 + JUnit **OK (474 testy)** — 448 talii
  123 + 12 WebRTC 122 + 5 tłumaczeń 124 + 9 GameStrings;
  wyłączone jak wcześniej DatingConciergeTest/Integration97Test
  (zależności pakietu data).
- Cały kod główny (84 pliki Kotlin) przeszedł frontend kotlinc
  przeciw AndroidX 1.7.6 i org.webrtc bez błędów źródłowych.
- `:app:compileDebugKotlin` (Gradle 8.9, offline): daemon
  zabijany zewnętrznie przy współdzielonym limicie RAM
  równoległych zadań (available ~200–900 MB), mimo heap
  512–1536 MB i in-process Kotlin — ten sam objaw co w audycie
  124. Kompilację Gradle należy ponowić przy wolnej pamięci
  przed budową APK; talie 123 miały BUILD SUCCESSFUL na tej
  samej bazie, a frontend całego kodu 126 przechodzi.
- Pakiety Oracle/Render 126 (tylko backend, jak 121):
  zweryfikowane z czystego rozpakowania testami serwera
  (wyniki w raporcie punktu 126 / manifeście backupu).

## Blokery Andrzeja (bez zmian)

GitHub Contents: write + „zmienione"; konta Oracle i Render
(ten sam SESSION_SECRET, adresy do aplikacji); klucze
Groq/OpenRouter w env backendu; TURN/coturn na Oracle;
AdMob + Play Console + własny klucz podpisu; testy na
urządzeniach (w tym rozmowa WebRTC na dwóch telefonach,
TalkBack, kamera, BLE).
