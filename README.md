# Gra dla Par — Android

Natywna aplikacja Android w Kotlinie i Jetpack Compose, rozwijana na bazie projektu „Podróż we Dwoje – Zestaw Gier dla Par”.

## Założenia
- Android natywny: Kotlin + Jetpack Compose (bez WebView i zależności od CDN).
- Warstwy: domain, data, ui.
- Offline-first: własne karty i nazwy graczy zapisywane lokalnie.
- Pięć trybów: Podróż we Dwoje, Chińczyk dla Par, Klasyczny Chińczyk, Koło Namiętności, Architektura Intymności.
- Testy jednostkowe logiki domenowej.

## Uruchomienie
Otwórz projekt w Android Studio z JDK 17, zsynchronizuj Gradle i uruchom konfigurację app na emulatorze lub urządzeniu z Androidem 8.0+.

## Stan
Pierwszy przyrost został zapisany na gałęzi main: konfiguracja Gradle, natywny interfejs Compose, modele domenowe, podstawowe reguły pięciu trybów, lokalny zapis i testy jednostkowe. Nie jest to jeszcze wydanie produkcyjne ani gotowy APK. Zakres brakujący opisano w docs/PORTING_AUDIT.md.
