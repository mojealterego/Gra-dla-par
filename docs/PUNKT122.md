# Punkt 122 — silnik mediów WebRTC w kliencie (27.12.2026)

Zlecenie Andrzeja z 27.12.2026 13:17 UTC („Pracuj aż ulepszysz
wszystko"). Praca lokalna w drzewie integracyjnym
`gra-dla-par-build126` (kopie plików punktu 122 także w
`gra-dla-par-122-webrtc`). Bez nowego APK, bez zapisu na main,
nazwa Gra dla Par / THE DATING GAME bez zmian, hosting darmowy
Oracle+Render, klucze tylko w env backendu.

## Biblioteka

- `io.github.webrtc-sdk:android:150.7871.10` (pakiet `org.webrtc`,
  licencja BSD-3, Maven Central) — dodana do `app/build.gradle.kts`,
  a `google()` + `mavenCentral()` do `settings.gradle.kts` obok
  lokalnego mirrora. AAR pobrany i zweryfikowany (SHA-256
  a7fce0bd…e343, 48 MB, 4 ABI; `.so` arm64-v8a ~12,3 MB — przy
  publikacji AAB Play dzieli po ABI, APK urośnie o rozmiar `.so`
  dla danej architektury). Do buildu offline w tym środowisku AAR
  wgrany też do lokalnego mirrora Maven.
- Reguły R8: `-keep class org.webrtc.**` (JNI woła Javę po nazwach,
  AAR nie niesie reguł konsumenckich).

## Co działa w kodzie

- `domain/RtcMedia122.kt` (czysta domena, testy JVM):
  parser ICE z JSON `f.iceServers` odpowiedzi RTC_CONFIG
  (odrzuca obce schematy i TURN bez kompletu poświadczeń),
  bramka `canStartMedia` (zgoda obu stron + uprawnienia systemowe
  + znany partner + ICE), deterministyczny inicjator i perfect
  negotiation (rollback strony uprzejmej przy kolizji ofert),
  kolejkowanie kandydatów ICE przed remote SDP.
- Naprawiona niezgodność z punktu 107: klient czytał pola
  `stun/turn`, których serwer nie wysyła — ICE z backendu nigdy
  nie trafiało do klienta. `IceConfig.fromFields` parsuje teraz
  `iceServers` (zgodność wsteczna z polami stun/turn zachowana).
- `data/WebRtcCallClient.kt`: PeerConnectionFactory (Unified Plan,
  MAXBUNDLE, continual gathering), kamera przednia Camera2
  1280×720@30, mikrofon z AEC/NS/AGC, JavaAudioDeviceModule,
  sprzętowe kodeki wideo, oferta/odpowiedź/ICE przez sygnalizację
  107, wyciszenie mikrofonu, wstrzymanie kamery (track off +
  stopCapture), przełączenie kamery, `stop()` gasi media od razu
  i zwalnia tracks/połączenie. **Brak nagrywania**: nie ma
  MediaRecorder ani zapisu klatek/dźwięku.
- `data/OnlineSocketClient.kt`: `sendRtcSdp` i `sendRtcIce`
  z pełnymi polami (candidate+sdpMid+sdpMLineIndex) — wcześniej
  `sendRtc` niosło tylko jedno pole payloadu.
- Serwer: `ROOM_JOIN` zwraca `f.player` (własne id w pokoju) —
  potrzebne do deterministycznej negocjacji i odróżnienia zgody
  partnera od własnej. Test w `rtc-signaling.test.js`.
- UI (`ui/WebRtcCallPanel.kt` + panel Online w GameScreen):
  przełącznik zgody → bramka planu → zgoda w pokoju + RTC_CONFIG
  → uprawnienia systemowe CAMERA/RECORD_AUDIO dopiero po jawnej
  zgodzie → start mediów dopiero przy zgodzie partnera. Obraz
  partnera + lustrzany podgląd własny, status fazy PL/EN
  (PanelText T561–T576), sterowanie: mikrofon/kamera/przełącz/
  zakończ, cele ≥48 dp, opisy TalkBack. Oferta/ICE przed startem
  silnika są kolejkowane. Odwołanie zgody (własne lub partnera)
  kończy rozmowę natychmiast. Podgląd ostatniej wiadomości
  w panelu nie pokazuje już wartości pól (SDP i poświadczenia
  TURN nie trafiają na ekran).
- Manifest: CAMERA, RECORD_AUDIO, MODIFY_AUDIO_SETTINGS;
  `uses-feature` camera/camera.front/microphone `required=false`
  (gra offline działa bez kamery).

## Weryfikacja (uruchomione)

- Testy domeny kotlinc+JUnit: **OK (474 testy)**, w tym 12 nowych
  `RtcMedia122Test` (parser ICE, bramka zgody, perfect negotiation).
- Testy serwera `npm test`: **69/69**, w tym e2e RTC ze zgodą obu
  stron i nowym `f.player` w ROOM_JOIN.
- Cały kod główny (84 pliki: domena+data+UI+MainActivity)
  przeszedł frontend kotlinc 2.0.21 przeciw AndroidX 1.7.6
  i `org.webrtc` bez błędów źródłowych; codegen Compose wymaga
  pluginu (standalone kotlinc go nie ładuje — AbstractMethodError
  registrar), więc pełna kompilacja to Gradle.
- `:app:compileDebugKotlin` przez Gradle: daemon zabijany
  zewnętrznie przy współdzielonym limicie RAM równoległych zadań
  (jak w audycie 124) — do ponowienia przy wolnej pamięci;
  wynik wpisany w docs/INTEGRACJA_126.md.

## Uczciwe luki

- Rozmowa wymaga testu na dwóch prawdziwych urządzeniach
  (kamera/mikrofon/echo, NAT, TURN) — tu nie ma urządzeń.
- Bez TURN z env backendu rozmowa za symetrycznym NAT może się
  nie połączyć (sam STUN); coturn na Oracle jest w pakietach
  deploy-free, ale konto/konfiguracja po stronie Andrzeja.
- Rozmowa 1:1 w pokoju (partner z CAMERA_CONSENT); kamera grupowa
  HD z planów Ultra/Max nadal bez silnika SFU/grupowego.
- Formalna weryfikacja 18+ i moderacja ludzka nadal otwarte
  (jak w punktach 116–118) — zgoda kamery nie zastępuje 18+.
