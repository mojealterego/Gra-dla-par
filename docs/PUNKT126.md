# Punkt 126 — integracja rundy 122–125 (27.12.2026)

- Scalenie w `gra-dla-par-build126`: silnik WebRTC 122
  (docs/PUNKT122.md), talie 123 (docs/PUNKT123.md), audyt i sklep
  124–125 (docs/AUDYT_124_125.md). Konflikty GameStrings/
  GameStringsTest rozwiązane; liczby: 113 gier, rejestr online
  100, talie PDF 48, katalog 216. Szczegóły: docs/INTEGRACJA_126.md.
- Testy uruchomione: serwer 69/69, domena kotlinc+JUnit OK (474),
  frontend kotlinc całego kodu głównego bez błędów źródłowych.
  Gradle compileDebugKotlin: daemon zabijany przy współdzielonym
  limicie RAM — ponowić przy wolnej pamięci (jak audyt 124).
- Pakiety lekkie Oracle 126 i Render 126 (tylko backend) do
  ~/workspace/proactivity/, zweryfikowane z czystego
  rozpakowania: npm install + testy serwera 69/69 w każdym.
- Backup punktów 1–126 z manifestem i SHA-256 do
  ~/workspace/proactivity/ (bez punktu 39 i PNG punktu 61).
- Audyt zapisu: docs/PUSH_AUDIT_126.md. Bez APK, nic na main,
  zapis dopiero po „zmienione" Andrzeja (Contents: write).
