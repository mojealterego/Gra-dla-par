# Polityka prywatności — Gra dla Par

> **Aktualizacja punktu 151 (29.12.2026) — NIE PUBLIKOWAĆ tej wersji.**
> Zapis „100% offline, brak sieci/kamery" jest nieaktualny: aplikacja ma
> warstwę online (konto, pokoje, WebRTC, BLE, AdMob/UMP, Play Billing),
> wyłączoną do czasu kont/konfiguracji właściciela. Obowiązujący projekt:
> docs/PRIVACY_POLICY_PL_EN.md (1.1) i docs/DPIA_THE_DATING_GAME.md (1.1).

Ostatnia aktualizacja: 23 grudnia 2026 (wersja przygotowana, oczekuje na zapis na main).

## Najważniejsze w jednym zdaniu
Gra dla Par działa w 100% offline: nie zbiera, nie wysyła i nie udostępnia żadnych danych.

## Jakie dane przechowuje aplikacja
Wyłącznie lokalnie, w prywatnej pamięci aplikacji na urządzeniu (SharedPreferences):
- imiona graczy wpisane przez użytkowników,
- własne karty dodane przez użytkowników,
- bieżący stan rozgrywki (automatyczny zapis, schemat v9),
- historia ostatnich 100 zakończonych sesji (tryb, imiona, wynik, nagroda, czas),
- preferencje: dźwięk/wibracje oraz ograniczenie animacji.

## Czego aplikacja nie robi
- Brak konta, logowania i backendu.
- Brak uprawnień sieciowych — aplikacja nie łączy się z internetem.
- Brak analityki, reklam, trackerów i SDK firm trzecich zbierających dane.
- Brak dostępu do kontaktów, zdjęć, lokalizacji, mikrofonu i aparatu.
- Dane nie opuszczają urządzenia; odinstalowanie aplikacji usuwa je bezpowrotnie.

## Treści dla dorosłych
Gra jest przeznaczona wyłącznie dla osób pełnoletnich. Zadania mają charakter
dobrowolny: każde można pominąć, zmienić lub przerwać w każdej chwili.

## Kontakt
Pytania o prywatność: przez stronę projektu na GitHubie
(https://github.com/mojealterego/Gra-dla-par).

## Dopisek (punkt 20, na podstawie raportu rynkowego)
Aplikacja nie używa Bluetooth, kont, chmury ani API zewnętrznych — w przeciwieństwie
do smart toys i usług online nie ma więc powierzchni ataku sieciowego ani profilowania.
Nowe gry panelowe (Most Zrozumienia, Nigdy Przenigdy, Royal Truth, CHEMIA) działają
wyłącznie w pamięci sesji i niczego nie zapisują ani nie wysyłają.

## Dopisek (punkty 25–28): planowana warstwa online
Obecna aplikacja nadal nie ma konta, sieci, kamery, mikrofonu, lokalizacji
ani Bluetooth. Przygotowane panele online/gadżetów/datingu/czatu działają
lokalnie i niczego nie wysyłają. Uruchomienie online będzie wymagać osobnej
polityki prywatności: konta, weryfikacji 18+, przybliżonej lokalizacji,
zdjęć weryfikacyjnych tylko dla bota/moderacji, kamery bez nagrywania,
zgód odwoływalnych i praw RODO. Szczegóły: docs/ONLINE_ARCHITECTURE.md.
