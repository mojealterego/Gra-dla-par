# Gra dla Par — Android

Natywna aplikacja Android w Kotlinie i Jetpack Compose, rozwijana na bazie projektu „Podróż we Dwoje – Zestaw Gier dla Par”.

## Założenia
- Android natywny: Kotlin + Jetpack Compose (bez WebView i zależności od CDN).
- Warstwy: domain, data, ui.
- Offline-first: nazwy graczy, własne karty i pełny stan rozgrywki zapisywane lokalnie.
- Pięć trybów: Podróż we Dwoje, Chińczyk dla Par, Klasyczny Chińczyk, Koło Namiętności, Architektura Intymności (fazy 1–3, automatyczny 180-sekundowy Bypass, re-inicjacja i podsumowanie sesji).
- Testy jednostkowe logiki domenowej, reguł trybów, nagród i migracji zapisów.
- Efekty kart-niespodzianek w trybie Journey, zapisywane i odtwarzane razem z kartą.
- Animowane znaczniki pionków na planszach Journey i Ludo, animowana kostka oraz ochrona przed duplikatami akcji.
- Lokalne sygnały dźwiękowe, wibracje i powiadomienie końca timera, sterowane wspólnym przełącznikiem.
- Wizualny metronom 6/6 i prowadnica ruchu w trybie Architektury Intymności.
- Animowane Koło Namiętności z zatrzymaniem na wylosowanym sektorze i zapisem wyniku.
- Historia ostatnich 100 sesji na urządzeniu, z wynikami i nagrodami; aktualizacja po sessionId nie tworzy duplikatów.
- Ekran zwycięstwa z punktacją oraz wyborem jednej z czterech nagród źródłowych.
- Brak backendu, kont i wymaganej sieci.

## Wznowienie rozgrywki
Stan gry (schemat v9) jest automatycznie zapisywany po każdej zmianie; zapis obejmuje także zwycięzcę, wybraną nagrodę finałową i preferencję dźwięku/wibracji. Po ponownym uruchomieniu aplikacja odtwarza graczy, wybrany tryb, pozycje, pionki, postęp koła, fazę protokołu, karty wraz z efektami, kupony i status rundy. Zapis ma jawny numer schematu; nieznany albo uszkodzony zapis jest odrzucany z bezpiecznym powrotem do nowej sesji.

## Uruchomienie
Wymagania: JDK 17+, Android SDK Platform 35 oraz skonfigurowany emulator lub urządzenie z Androidem 8.0+.

Linux/macOS:
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

Windows:
```bat
gradlew.bat :app:testDebugUnitTest
gradlew.bat :app:assembleDebug
```

Gotowy debug APK, po udanym buildzie, znajdzie się w `app/build/outputs/apk/debug/app-debug.apk`. Projekt zawiera Gradle Wrapper 8.9 z przypiętym SHA-256 dystrybucji. Otwierając repo w Android Studio, użyj JDK 17 i konfiguracji Gradle Wrapper.

## Stan
Fundament Android i lokalny zapis postępu zostały dodane na gałęzi main. Projekt nadal nie jest wydaniem produkcyjnym ani potwierdzonym APK. Pełny zakres brakujący opisano w docs/ROADMAP.md oraz docs/PORTING_AUDIT.md.
