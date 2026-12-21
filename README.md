# Gra dla Par — Android

Natywna aplikacja Android w Kotlinie i Jetpack Compose, rozwijana na bazie projektu „Podróż we Dwoje – Zestaw Gier dla Par”.

## Założenia

- Android natywny: Kotlin + Jetpack Compose (bez WebView i zależności od CDN).
- Architektura warstwowa: `domain`, `data`, `ui`.
- Działanie offline; dane graczy, własne karty i kupony przechowywane lokalnie.
- Pięć trybów: Podróż we Dwoje, Chińczyk dla Par, Klasyczny Chińczyk, Koło Namiętności, Architektura Intymności.
- Testy jednostkowe logiki gry.

## Uruchomienie

Otwórz projekt w Android Studio (JDK 17), zsynchronizuj Gradle i uruchom konfigurację `app` na emulatorze lub urządzeniu z Androidem 8.0+.

## Status

Repozytorium jest inicjalizowane. Kolejne commity dodają kompletny szkielet aplikacji, silnik reguł, interfejs i testy.
