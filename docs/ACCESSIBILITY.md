# Dostępność — Gra dla Par

Stan: poprawki przygotowane lokalnie (punkty 11, 124 i 129 AAA), niewdrożone na main.
Audyt wykonano tekstowo na przygotowanym UI; weryfikacja na urządzeniu nadal wymagana.

## Co poprawiono w kodzie
- Cele dotykowe: przyciski pełnej szerokości, przyciski paneli (Zasady/Pokaż/Ukryj),
  chipy klimatu i liczby pionków, przyciski „Pionek N", timera oraz wiersze wyboru gry
  mają minimalną wysokość 48 dp.
- Pionki Ludo powiększone z 20 dp do 32 dp (plansza 11×11 nie pozwala na 48 dp
  bez nakładania pól); równoważną, w pełni dostępną alternatywą są przyciski
  „Pionek 1..4" o wysokości 48 dp, pokazywane przy możliwym ruchu.
- Pola planszy Journey podwyższone z 42 dp do 48 dp, znaczniki graczy 26 dp → 32 dp.
- Kontrast: akcent pomocniczy rozjaśniony (#E89BA8 → #F0B4C0 na panelu #2A1433),
  najmniejszy tekst podniesiony z 10 sp do 11 sp, caption motywu 11 sp → 12 sp.
- TalkBack: opisy plansz Journey i Ludo, pól Journey, kostki, aktywnego gracza,
  osiągnięć, kroków planu wieczoru, zwycięstwa oraz przełączników
  (dźwięk i wibracje, ograniczenie animacji).
- Duża czcionka: brak obcinania etykiet (brak maxLines/TextOverflow w UI);
  treść jest w przewijanej liście, więc rośnie w pionie zamiast znikać.
- Ograniczenie animacji (reduced motion) wyłącza animowane tło, flip karty
  i pulsowanie finału oraz łagodzi dźwięk/haptykę (FeedbackPolicy).

## Co wymaga weryfikacji na urządzeniu (niewykonane)
- [ ] TalkBack: pełny przepływ każdej gry, kolejność fokusu, ogłaszanie statusu.
- [ ] Czcionka systemowa 1.3× i 2.0×: brak nakładania się plansz i paneli.
- [ ] Kontrast w realnym oświetleniu; tryb wysokiego kontrastu systemowego.
- [ ] Cele dotykowe pionków Ludo palcem na małym ekranie.
- [ ] Rotacja ekranu i dzielony ekran (split-screen) w trakcie rozgrywki.
- [ ] Haptyka i tony na fizycznym urządzeniu (głośność, wibracje).

## Punkt 129 (27.12.2026) — audyt z naprawami

- Nagłówki TalkBack: tytuły paneli GameScreen (45 miejsc przez wspólny
  PanelTitle), onboarding, PlansScreen (nazwa planu), panel BLE i wideo
  mają semantics heading() — wcześniej GameScreen miał 0 nagłówków.
- Ogłoszenia zmian (liveRegion Polite): status gry, wynik koła, kostka,
  zwycięstwo, faza rozmowy wideo, stan BLE. Wcześniej 0 liveRegion.
- Wybór: ChoiceRow zgłasza selected; slidery (gadżet, promień) mają
  stateDescription z wartością; karty do gry mają pełną nazwę
  („walet pik" / „jack of spades") zamiast samego symbolu.
- Plansze: siatki Journey (30 pól) i Ludo (121 komórek) są dekoracją
  dla TalkBack — jeden przystanek z podsumowaniem pozycji zamiast
  kilkudziesięciu; ruchome pionki Ludo nadal są przyciskami >= 48 dp.
- Reduced-motion obejmuje też kostkę i koło (wcześniej animowały się
  mimo ustawienia); ProtocolRhythm celowo działa dalej (prowadnica
  oddechu) — do potwierdzenia na urządzeniu.
- Splash: wejście tylko przyciskiem >= 48 dp i auto-zamknięciem;
  usunięte klikalne tło (trzy nakładające się cele TalkBack o tej
  samej akcji). Karta monogramu ma własny opis i literę G.
- Duplikaty TalkBack usunięte: karty planów i LockedFeatureCard nie
  czytają treści dwa razy; baner reklamowy jeden przystanek.
- Token sesji online jest maskowany (PasswordVisualTransformation),
  pola adresu serwera mają klawiaturę URI.
- Nadal otwarte: weryfikacja na urządzeniu (TalkBack, czcionka
  1.3x/2.0x, mały ekran), teksty plansz 6-9 sp (dekoracyjne numery
  pól, treść w podsumowaniu), ProtocolRhythm przy reduced-motion.
