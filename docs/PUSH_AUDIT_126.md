# Audyt zapisu — punkt 126 (27.12.2026)

Stan: nic z punktów 1–126 nie jest na main (HEAD 4322e92).
Zapis odrzucany 403 = brak Contents: write; NIE ponawiamy, dopóki
Andrzej nie napisze „zmienione" po poprawie instalacji GitHub App
(konto mojealterego, Gra-dla-par wybrane, Contents: write).

Kolejność: 1 → 126, każdy punkt osobnym commitem, BEZ punktu 39
(wycofany) i bez PNG punktu 61 (zastąpione Prestige 65).
Punkt 41 w kilku commitach wg katalogów server-ultra/.
Binaria osobnym kanałem (push_files tylko UTF-8):
server-ultra/samples/xor-neural.onnx, 5 PNG Prestige punktu 65,
grafiki sklepowe punktu 125 (docs/store-assets/*.png: ikona 512,
feature graphic PL/EN, 8 ramek PL/EN).
Po każdym commicie weryfikacja HEAD; HTTP 429 = twardy stop.
Repo mojealterego/Server bez zmian, nigdy nie zapisujemy.
Oryginał Server nietknięty także w punktach 122–126.

Uwagi do punktów 122–126:
- Punkt 122 dokłada zależność Maven Central
  io.github.webrtc-sdk:android:150.7871.10 i repozytoria
  google()/mavenCentral() w settings.gradle.kts (lokalny mirror
  w ścieżce /home/hatch/... jest specyficzny dla tego środowiska
  i przy zapisie na main należy go usunąć albo zostawić tylko
  google()+mavenCentral()).
- Pliki współdzielone między punktami (GameScreen.kt,
  GameStrings.kt, AndroidManifest.xml, app/build.gradle.kts,
  server/src/index.js, CHANGELOG.md) zapisujemy w wersji
  zintegrowanej 126 przy ostatnim punkcie, który ich dotyka,
  żeby nie cofać zmian równoległych punktów 122/123/124.
- Liczby plików per punkt: patrz MANIFEST backupu 1–126
  (gra-dla-par-aaa-punkty-1-126-2026-12-27-MANIFEST.md).
