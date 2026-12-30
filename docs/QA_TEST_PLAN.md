# Plan testów QA — Gra dla Par

Stan: dokument przygotowany lokalnie (punkt 12 AAA). Scenariusze do wykonania
na emulatorze i fizycznym urządzeniu po zbudowaniu APK; nic z tej listy
nie zostało jeszcze wykonane.

## Scenariusze ręczne per tryb
### Podróż we Dwoje (Journey)
- [ ] Rzut kostką przesuwa tylko aktywnego gracza; karta odpowiada kategorii pola.
- [ ] Karty-niespodzianki: ruch w przód, dodatkowy rzut, bonus serc, dołączenie
      partnera, krok w tył z sercami, zamiana pozycji; pominięcie karty bez efektu.
- [ ] Meta (pole 30) kończy grę, ekran finału i wybór nagrody głównej.
- [ ] Obaj gracze na jednym polu — znaczniki rozdzielone i czytelne.
### Chińczyk dla Par / Klasyczny
- [ ] Wyjście z bazy tylko na 6; trzy próby, gdy wszystkie pionki w bazie.
- [ ] Zbicie wraca pionek przeciwnika do bazy; własne pionki nie dzielą pola.
- [ ] Dodatkowy rzut po 6; wejście do domku; zwycięstwo przy wszystkich pionkach.
- [ ] Tryb dla par: pola specjalne, kara za zbicie, kupon za domek.
- [ ] Wybór 2 i 4 pionków; ruch przyciskiem „Pionek N" i dotknięciem pionka.
### Koło Namiętności
- [ ] Animacja zatrzymuje się na wylosowanym sektorze; pola ×2 podwajają serca.
- [ ] Termometr rośnie tylko po wykonaniu zadania; 100% kończy grę.
- [ ] Pominięcie zadania bez serc i bez wzrostu termometru.
### Architektura Intymności
- [ ] Fazy 1–3, zamiana ról Architekt/Odbiorca, cisza radiowa.
- [ ] Bypass 180 s (25+75+80) przechodzi automatycznie; re-inicjacja pętli.
- [ ] Pominięcie kroku bez punktu; zakończenie sesji i podsumowanie.
### Wspólne
- [ ] Klimaty kart (mieszany/romantyczny/szalony/gorący) filtrują talię 96 kart.
- [ ] Własne karty: dodanie, limit długości, limit 1000, losowanie z talii.
- [ ] Kupony: zdobycie, lista, brak duplikacji przy odtworzeniu stanu.
- [ ] Statystyki, osiągnięcia i plan wieczoru zgodne z historią sesji.
- [ ] Dźwięk i wibracje: przełącznik wyłącza oba; reduced motion łagodzi feedback.

## Regresja zapisu
- [ ] Migracje schematu v1–v9: stare zapisy odtwarzają grę bez utraty stanu.
- [ ] Uszkodzony/nieznany zapis → bezpieczny powrót do nowej sesji.
- [ ] Zabicie procesu w trakcie karty/timera → odtworzenie stanu po starcie.
- [ ] Historia: limit 100 sesji, brak duplikatów po sessionId, polskie znaki i emoji.

## Dostępność i ergonomia
- [ ] TalkBack: plansze, kostka, panele, przełączniki, plan wieczoru, osiągnięcia.
- [ ] Czcionka 1.3×/2.0×, rotacja, split-screen, mały ekran (≤5,5 cala).
- [ ] Cele dotykowe ≥48 dp (poza pionkami Ludo — patrz docs/ACCESSIBILITY.md).

## Offline i prywatność
- [ ] Tryb samolotowy: pełna rozgrywka bez sieci, brak błędów.
- [ ] Brak uprawnień sieciowych w manifeście; dane tylko w pamięci aplikacji.
- [ ] Odinstalowanie usuwa wszystkie dane (brak kopii w chmurze).

## Wydajność
- [ ] Zimny start, płynność animacji (tło, flip karty, koło, kostka) na słabszym urządzeniu.
- [ ] Długa sesja (100+ rzutów): brak wycieków pamięci i spowolnień.
