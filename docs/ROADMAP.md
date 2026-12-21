# Roadmap — Gra dla Par (Android)

## Etap 0 — Fundament projektu
- [x] Inicjalizacja repozytorium i gałęzi main.
- [x] Projekt Kotlin + Jetpack Compose, minSdk 26.
- [x] Warstwy domain / data / ui.
- [x] Lokalny zapis nazw graczy i własnych kart.
- [x] Brak WebView, backendu, kont i wymaganej sieci.
- [x] Pierwsze testy jednostkowe logiki domenowej.

## Etap 1 — Pełna zgodność funkcjonalna
- [x] Pięć trybów dostępnych z poziomu menu.
- [x] Podstawowy przepływ planszy 30 pól.
- [x] Podstawowe reguły wyjścia pionka w Chińczyku, ruch i zbicie w wersji dla par.
- [x] Losowanie kart według kategorii i nastroju.
- [x] Koło z termometrem postępu.
- [x] Czterofazowy protokół z kartami operacyjnymi i cyklem.
- [x] Kupony, własne karty, nazwy graczy.
- [ ] Pełna plansza Journey i Ludo z wizualnymi pionkami oraz animacją ruchu.
- [x] Dokładne ukończenie pionka na ostatnim polu domku oraz przyznawanie kuponu dopiero za ukończenie.
- [ ] Pozostałe pełne reguły Ludo: bezpieczne pola, pełna plansza, dodatkowe rzuty i weryfikacja wariantów 2/4 pionki.
- [ ] Pełna talia kart i zgodność tekstów z zatwierdzonym źródłem.
- [ ] Ekran finału, ponowna gra, historia rozgrywek.
- [ ] Minutniki z pauzą/wznowieniem i powiadomieniem dźwiękowym.
- [ ] Efekty dźwiękowe i wibracje z przełącznikiem.

## Etap 2 — Stabilność i offline-first
- [x] Walidacja własnych kart i ograniczenie długości pól.
- [x] Odczyt uszkodzonego zapisu kart z bezpiecznym fallbackiem.
- [x] Wersjonowany zapis całego GameState w lokalnym SharedPreferences.
- [x] Odtwarzanie rozgrywki po ponownym uruchomieniu aplikacji.
- [x] Bezpieczny fallback dla uszkodzonego zapisu i nieznanej wersji schematu.
- [ ] Migracje kolejnych wersji lokalnego schematu (obecnie schemat v1).
- [ ] Idempotentne akcje i ochrona przed wielokrotnym kliknięciem.
- [ ] Testy brzegowe i testy właściwości silnika.
- [ ] Testy UI i testy instrumentacyjne na emulatorze.
- [ ] Testy dostępności, TalkBack, kontrastu i rozmiarów ekranu.

## Etap 3 — Wydanie Android
- [ ] Pełna kompilacja debug/release.
- [ ] Weryfikacja APK na emulatorze i fizycznym urządzeniu.
- [ ] Podpisywanie release (sekrety poza repozytorium).
- [ ] Rozmiar APK i ewentualny podział paczek dystrybucyjnych do 100 MB.
- [ ] Instrukcja instalacji i changelog.
