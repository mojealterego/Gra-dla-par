# Punkt 119 — klient BLE gadżetów

Data: 27.12.2026. Praca lokalna, BEZ APK, bez zapisu na main. Nazwa Gra dla
Par, THE DATING GAME, Prestige, schema v9 bez zmian. GameScreen.kt
nietknięty (równoległy punkt).

## Co powstało
- `domain/BleGadgetLogic.kt` — czysta maszyna stanów połączenia
  (IDLE/SCANNING/CONNECTING/DISCOVERING/READY/DISCONNECTED/ERROR) +
  egzekwowanie GadgetControl przed wysyłką: intensywność tylko przy READY
  i aktywnej zgodzie, zawsze przycięta do limitu właściciela; STOP lokalny
  zawsze działa (też dla nieznanego aktora) i blokuje do nowej zgody;
  tick() po wygaśnięciu zgody = stop + rozłączenie. Generyczny payload
  3 bajty [1, intensywność 0–100, wzorzec]. requiredPermissions(sdk):
  API 31+ BLUETOOTH_SCAN/CONNECT, starsze ACCESS_FINE_LOCATION.
- `data/BleGadgetClient.kt` — Android: BluetoothLeScanner (skan 15 s),
  connectGatt/TRANSPORT_LE, odkrywanie usług, zapis na pierwszą zapisywalną
  charakterystykę spoza usług standardowych SIG (1800/1801/180A/180F),
  GadgetTransport (send ograniczony limitem, stop natychmiastowy),
  rozłączenie ze stopem. BEZ protokołów własnościowych producentów —
  żadnego reverse-engineeringu; gadżet bez generycznej charakterystyki
  zapisywalnej = błąd NO_WRITABLE_CHARACTERISTIC w panelu.
- `ui/BleGadgetPanel.kt` — panel Prestige (tokeny PrestigeDesign):
  skanuj (uprawnienia runtime tylko po kliknięciu), lista urządzeń z RSSI,
  paruj/połącz, suwak limitu właściciela, zgoda 15/30/60 min + status
  z czasem pozostałym, suwak intensywności partnera, wielki STOP zawsze
  aktywny po połączeniu, zegar zgody co 1 s. Stringi PL/EN lokalne
  w panelu (PanelText to wspólny plik edytowany równolegle — świadomie
  nietknięty; do przeniesienia przy integracji).
- Manifest: BLUETOOTH_SCAN (neverForLocation) + BLUETOOTH_CONNECT;
  BLUETOOTH/BLUETOOTH_ADMIN/ACCESS_FINE_LOCATION z maxSdkVersion=30;
  uses-feature bluetooth_le required=false. Dopisane tylko własne linie.
- Testy: `BleGadgetLogicTest` 13 testów — URUCHOMIONE kotlinc+JUnit:
  OK (13 tests). Test wykrył i naprawiono: intensywność w sesji zmieniała
  się mimo braku połączenia (teraz bez READY nic się nie zmienia).
- Kompilacja: `:app:compileDebugKotlin` BUILD SUCCESSFUL (2m25s; tylko
  ostrzeżenia deprecation dla ścieżki zapisu przed API 33 — zamierzone).
  APK nie budowano.

## Podpięcie w GameScreen (jedna linijka)
W miejscu demo-panelu (ok. linii 447) zamienić/dodać:
```kotlin
item { BleGadgetPanel(language) }
```
Panel jest samowystarczalny (własny klient BLE, sprzątanie w onDispose).

## Uczciwe ograniczenia
- WYMAGANY TEST NA PRAWDZIWYM SPRZĘCIE: różne stosy BLE telefonów i gadżetów;
  większość komercyjnych gadżetów używa protokołów własnościowych, których
  świadomie nie implementujemy — zadziałają tylko urządzenia akceptujące
  generyczny zapis charakterystyki.
- Sterowanie „partnera” jest na razie lokalne (ten sam telefon, jak demo);
  zdalne sterowanie przez online wymaga relayu na serwerze i kont.
- Parowanie systemowe (bonding) zależy od gadżetu; klient używa
  connectGatt bez wymuszania bondingu.
