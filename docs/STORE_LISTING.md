# Karta sklepowa — Gra dla Par (przygotowana, niewdrożona)

> **Aktualizacja punktu 151 (29.12.2026) — dokument historyczny.**
> Poniższy zapis opisuje stan z daty w nagłówku i jest zastąpiony:
> prawdziwy klient Google Play Billing (141) i weryfikator Play
> Developer API (142), prawdziwy klient AdMob + UMP (144) i walidacja
> ADMOB_* na serwerze (145), usunięty placeholder reklam (147),
> audyt atrap fail-closed (150). Bez kont właściciela (Play Console,
> AdMob, Oracle/Render, klucze LLM, dostawca 18+, moderacja, TURN,
> Postgres) funkcje nadal są wyłączone/uczciwie oznaczone — mock
> tylko w debug/dev. Bieżący stan: README.md, docs/PUNKTY150-152.md.

## Nazwa
Gra dla Par — Podróż we Dwoje

## Krótki opis (do 80 znaków)
Pięć gier dla par w jednej aplikacji. Offline, bez konta, tylko dla dorosłych.

## Pełny opis (PL)
Wieczorny zestaw gier dla par, który działa w całości offline — bez konta,
bez reklam i bez wysyłania czegokolwiek z telefonu.

W środku pięć trybów:
• Podróż we Dwoje — plansza 30 pól, karty pytań, czułości, wyzwań i niespodzianek,
• Chińczyk dla Par — klasyczny wyścig pionków z kartami na polach specjalnych,
• Klasyczny Chińczyk — czysta rywalizacja,
• Koło Namiętności — losowane zadania i Termometr Wieczoru,
• Architektura Intymności — spokojny protokół bliskości z timerami i pauzą.

Do tego: 96 kart w trzech klimatach (romantyczny, szalony, gorący), własne karty,
kupony, historia sesji ze statystykami i osiągnięciami pary, automatyczny zapis
rozgrywki, opisy dla TalkBack i tryb ograniczenia animacji.

Zasada nadrzędna: wszystko jest dobrowolne. Każde zadanie można pominąć,
zmienić albo przerwać w każdej chwili.

## Kategoria i oznaczenia
- Kategoria: Gry planszowe / Gry dla dorosłych (według klasyfikacji sklepu).
- Wiek: wyłącznie 18+. Treści o tematyce intymnej, bez nagości i wulgaryzmów;
  nacisk na zgodę, granice i możliwość pauzy.
- Zawiera zakupy w aplikacji: nie. Reklamy: nie. Konto: nie wymagane.
- Prywatność: brak zbierania danych; szczegóły w docs/PRIVACY.md.

## Grafiki do przygotowania (checklista, niewykonane)
- [ ] Ikona 512×512 (motyw: dwa pionki/serce na śliwkowym tle, zgodna z motywem aplikacji).
- [ ] Grafika promocyjna 1024×500.
- [ ] Zrzuty ekranu telefonu: menu trybów, plansza Journey, karta, Koło Namiętności, finał, osiągnięcia.
- [ ] Ewentualny krótki film promocyjny (opcjonalnie).

## Słowa kluczowe
gra dla par, gry dla dwojga, wieczór we dwoje, planszówka, chińczyk, koło fortuny, offline

## Dopisek (punkt 20): nowe gry i pozycjonowanie wellness
Opis powinien wymieniać 9 trybów/paneli: Podróż we Dwoje, Chińczyk dla Par,
Klasyczny Chińczyk, Koło Namiętności, Architektura Intymności, Most Zrozumienia
(ćwiczenia komunikacji inspirowane Gottmanem i NVC — bez obietnic leczniczych),
Nigdy Przenigdy, Royal Truth dla Dwojga oraz CHEMIA: Heat & Chain.
Podkreślić: 100% offline, brak kont i analityki, dane tylko na telefonie.
Kategoria wiekowa 18+ bez zmian.

## Dopisek (punkty 25–28): online
Nie obiecywać w opisie sklepowym gier online, kamery, gadżetów ani datingu,
dopóki backend, weryfikacja 18+ i moderacja nie działają, a polityka Google
Play dla treści 18+/datingu/losowego wideo nie zostanie zweryfikowana.
Obecna wersja: 100% offline, bez kont. Patrz docs/ONLINE_ARCHITECTURE.md.

## Dopisek (punkt 120, 27.12.2026): dokumenty startowe i uczciwe deklaracje
Powstały dokumenty sklepowe: docs/PRIVACY_POLICY_PL_EN.md, docs/TERMS_PL_EN.md
oraz docs/DPIA_THE_DATING_GAME.md. Deklaracje do karty sklepowej na dziś
(bez fałszywych obietnic):
- Wiek: wyłącznie 18+. THE DATING GAME/online dopiero po wdrożeniu
  weryfikacji 18+ i moderacji — nie reklamować przed startem.
- Konto: wymagane tylko dla funkcji online (gdy uruchomione); gra lokalna
  działa offline bez konta.
- Zakupy w aplikacji: plany Free/Basic/Pro/Ultra/Max przygotowane, billing
  to PLACEHOLDER (niewdrożony) — w sklepie deklarować dopiero po wdrożeniu
  Google Play Billing; ceny propozycyjne, nie oferta.
- Reklamy: PLACEHOLDER (AdMob niewdrożony) — deklarować „zawiera reklamy”
  dopiero po wdrożeniu i zgodzie CMP.
- Bluetooth: panel gadżetu BLE (punkt 119) — generyczny zapis, bez
  protokołów producentów; kompatybilność zależy od gadżetu, wymaga testu
  na sprzęcie. Uprawnienia Bluetooth tylko po akcji użytkownika;
  neverForLocation na Androidzie 12+.
- Kamera/mikrofon: tylko rozmowy wideo za zgodą, bez nagrywania
  (po uruchomieniu online; uprawnienia wg punktu 115).
- Lokalizacja: wyłącznie przybliżona w THE DATING GAME (po starcie online);
  dokładna nigdy.
- Data safety (Google Play): wypełnić zgodnie z polityką prywatności
  PL/EN dopiero przy publikacji wersji z funkcjami online.
