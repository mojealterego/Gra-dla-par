# Gra dla Par — Android

Natywna aplikacja Android w Kotlinie i Jetpack Compose, rozwijana na bazie projektu „Podróż we Dwoje – Zestaw Gier dla Par”.

## Założenia
- Android natywny: Kotlin + Jetpack Compose (bez WebView i zależności od CDN).
- Warstwy: domain, data, ui.
- Offline-first: nazwy graczy, własne karty i pełny stan rozgrywki zapisywane lokalnie.
- Pięć trybów: Podróż we Dwoje, Chińczyk dla Par, Klasyczny Chińczyk, Koło Namiętności, Architektura Intymności (4 fazy, ręczny Bypass i kolejne pętle re-inicjacji).
- Testy jednostkowe logiki domenowej, reguł trybów, nagród i migracji zapisów.
- Efekty kart-niespodzianek w trybie Journey, zapisywane i odtwarzane razem z kartą.
- Animowane znaczniki pionków na planszy Journey oraz blokowanie kolejnego rzutu przy otwartej karcie.
- Ekran zwycięstwa z punktacją oraz wyborem jednej z czterech nagród źródłowych.
- Brak backendu, kont i wymaganej sieci.

## Wznowienie rozgrywki
Stan gry (schemat v6) jest automatycznie zapisywany po każdej zmianie; zapis obejmuje także zwycięzcę i wybraną nagrodę finałową. Po ponownym uruchomieniu aplikacja odtwarza graczy, wybrany tryb, pozycje, pionki, postęp koła, fazę protokołu, karty wraz z efektami, kupony i status rundy. Zapis ma jawny numer schematu; nieznany albo uszkodzony zapis jest odrzucany z bezpiecznym powrotem do nowej sesji.

## Uruchomienie
Otwórz projekt w Android Studio z JDK 17, zsynchronizuj Gradle i uruchom konfigurację app na emulatorze lub urządzeniu z Androidem 8.0+.

## Stan
Fundament Android i lokalny zapis postępu zostały dodane na gałęzi main. Projekt nadal nie jest wydaniem produkcyjnym ani potwierdzonym APK. Pełny zakres brakujący opisano w docs/ROADMAP.md oraz docs/PORTING_AUDIT.md.
