# Wydanie — instrukcja instalacji i checklisty release

Stan: checklisty do wykonania z Android SDK. Nic z poniższych kroków
nie zostało jeszcze wykonane ani zweryfikowane (brak JDK/Android SDK
w środowisku przygotowania zmian AAA).

## Instalacja (dla graczy, po wydaniu APK)
1. Pobierz plik APK z oficjalnego źródła projektu.
2. Na telefonie z Androidem 8.0+ otwórz plik i zezwól na instalację
   z tego źródła, jeśli system o to poprosi.
3. Uruchom „Gra dla Par", wpisz imiona graczy i wybierz tryb gry.
   Aplikacja nie wymaga konta ani internetu.

## Budowa ze źródeł (dla dewelopera)
Wymagania: JDK 17+, Android SDK Platform 35.
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
./gradlew :app:assembleRelease
```

## Checklista przed wydaniem
- [ ] Testy jednostkowe przechodzą (w tym nowe: katalog kart, statystyki,
      pola Journey, osiągnięcia).
- [ ] Kompilacja debug i release bez błędów i ostrzeżeń krytycznych.
- [ ] APK/AAB zweryfikowany na emulatorze i fizycznym urządzeniu
      (wszystkie 5 trybów, zapis i wznowienie, historia, osiągnięcia).
- [ ] Testy UI/instrumentacyjne oraz TalkBack na urządzeniu.
- [ ] Podpis release własnym kluczem; sekrety poza repozytorium
      (keystore i hasła nigdy w git).
- [ ] Wersja i kod wersji podbite; CHANGELOG zaktualizowany.
- [ ] Rozmiar paczki sprawdzony (limit sklepu / podział, jeśli potrzebny).
- [ ] Karta sklepowa i grafiki z docs/STORE_LISTING.md gotowe.
- [ ] Polityka prywatności z docs/PRIVACY.md opublikowana pod publicznym URL.
- [ ] Oznaczenie wiekowe 18+ ustawione w formularzu sklepu.
