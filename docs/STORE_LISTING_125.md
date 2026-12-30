# Karta sklepowa PL/EN — punkt 125 (27.12.2026)

> **Aktualizacja punktu 151 (29.12.2026) — dokument historyczny.**
> Poniższy zapis opisuje stan z daty w nagłówku i jest zastąpiony:
> prawdziwy klient Google Play Billing (141) i weryfikator Play
> Developer API (142), prawdziwy klient AdMob + UMP (144) i walidacja
> ADMOB_* na serwerze (145), usunięty placeholder reklam (147),
> audyt atrap fail-closed (150). Bez kont właściciela (Play Console,
> AdMob, Oracle/Render, klucze LLM, dostawca 18+, moderacja, TURN,
> Postgres) funkcje nadal są wyłączone/uczciwie oznaczone — mock
> tylko w debug/dev. Bieżący stan: README.md, docs/PUNKTY150-152.md.

Aktualizacja docs/STORE_LISTING.md do stanu build121 + audyt 124:
113 gier w bibliotece, 134/134 autorskich opracowań pozycji z PDF-ów
Andrzeja, THE DATING GAME, plany Free/Basic/Pro/Ultra/Max.
**Bez fałszywych deklaracji:** billing i reklamy to placeholdery
(niewdrożone), online/THE DATING GAME wymaga backendu, weryfikacji 18+
i moderacji — w karcie poniżej oznaczone uczciwie. Ceny planów są
propozycją; ostateczne pokaże Google Play przed zakupem.
Grafiki: docs/store-assets/ (ikona 512, feature 1024×500 PL/EN,
ramki 1080×1920 PL/EN — makiety, podmienić zrzutami z urządzenia).

## Nazwa / Name
Gra dla Par — 113 gier dla dwojga
Gra dla Par — 113 Games for Two

## Krótki opis (≤80 znaków) / Short description
PL: 113 gier dla par: plansze, karty i klasyki. Offline, 18+, PL i EN.
EN: 113 games for couples: boards, cards and classics. Offline, 18+.

## Pełny opis PL
Gra dla Par to prestiżowy zestaw 113 gier na wspólny wieczór — w szacie
Prestige (śliwkowa czerń i szampańskie złoto), po polsku i angielsku,
dla dorosłych (18+). Plan Free to pełna gra offline: bez konta, bez
limitu czasu, dane tylko na telefonie.

W środku m.in.:
• Biblioteka 113 gier — od miękkiej bliskości (Soft) przez Spicy po
  odkrywanie granic (Discovery), z filtrem intensywności i czasu;
• 70 autorskich opracowań gier z kolekcji „Sto Gier" i „Rynek
  Pikantnych Gier" — oryginalne nazwy i talie PL/EN, pominięcie bez kary;
• plansze: Podróż we Dwoje (30 pól), Chińczyk dla Par i klasyczny,
  Koło Namiętności, Architektura Intymności;
• klasyki: poker, blackjack, wojna, makao, remik, kalambury, quizy;
• Most Zrozumienia (ćwiczenia komunikacji inspirowane Gottmanem i NVC —
  bez obietnic leczniczych), Mapa Granic, Pięć Zmysłów, Kupony randek,
  Dziennik wdzięczności, osiągnięcia pary i plan wieczoru;
• THE DATING GAME z concierge CÉLESTE — funkcje online (konta, czat,
  kamera) uruchamiane etapami, po weryfikacji 18+ i moderacji;
  nie są wymagane do gry offline;
• plany Free / Basic / Pro / Ultra / Max — płatne plany dokładają
  funkcje online i więcej treści (ceny proponowane, ostateczne w Google
  Play; subskrypcję anulujesz w każdej chwili).

Zasada nadrzędna: zgoda. Każde zadanie można pominąć, zmienić albo
przerwać w każdej chwili, bez kary. Dostępność: opisy TalkBack, cele
dotykowe min. 48 dp, tryb ograniczenia animacji, dźwięk i haptyka pod
jednym przełącznikiem.

## Full description EN
Gra dla Par is a prestige set of 113 games for an evening together —
in the Prestige look (plum black and champagne gold), in Polish and
English, for adults only (18+). The Free plan is a complete offline
game: no account, no time limit, data stays on your phone.

Inside, among others:
• A library of 113 games — from soft closeness through Spicy to
  discovering boundaries, with intensity and time filters;
• 70 authored editions of games from the “Sto Gier” and “Rynek
  Pikantnych Gier” collections — original names and PL/EN decks,
  skipping without penalty;
• Boards: Journey for Two (30 squares), Ludo for Couples and classic,
  Wheel of Passion, Architecture of Intimacy;
• Classics: poker, blackjack, war, makao, rummy, charades, quizzes;
• Bridge of Understanding (communication exercises inspired by
  Gottman and NVC — no medical promises), Boundary Map, Five Senses,
  date coupons, gratitude journal, couple achievements, evening plan;
• THE DATING GAME with concierge CÉLESTE — online features (accounts,
  chat, camera) roll out in stages, after 18+ verification and
  moderation; they are not required for offline play;
• Free / Basic / Pro / Ultra / Max plans — paid plans add online
  features and more content (proposed prices; final prices in Google
  Play; cancel anytime).

The overriding rule is consent. Every task can be skipped, changed or
stopped at any moment, without penalty. Accessibility: TalkBack
descriptions, touch targets of at least 48 dp, reduced-motion mode,
sound and haptics under one switch.

## Deklaracje do formularzy sklepu (stan na dziś)
- Wiek: wyłącznie 18+ (treści intymne, bez nagości; nacisk na zgodę).
- Konto: niewymagane do gry offline; wymagane tylko dla online
  (po uruchomieniu).
- Zakupy w aplikacji: **nie deklarować**, dopóki Google Play Billing
  nie jest wdrożony (dziś placeholder; plany i ceny to propozycja).
- Reklamy: **nie deklarować „zawiera reklamy"**, dopóki AdMob + zgoda
  CMP nie są wdrożone (dziś placeholder, nic się nie pobiera).
- Dane: gra offline nie zbiera danych; kopia zapasowa Androida
  wyłączona (allowBackup=false, audyt 124), eksport tylko jawnie w appce.
  Data safety wypełnić wg docs/PRIVACY_POLICY_PL_EN.md przy publikacji
  wersji z online.
- Uprawnienia: INTERNET (online po wpisaniu adresu serwera), Bluetooth
  (gadżet BLE, tylko po akcji użytkownika; neverForLocation na
  Androidzie 12+). Kamera/mikrofon — tylko rozmowy wideo za zgodą,
  bez nagrywania (po uruchomieniu online).
- Słowa kluczowe PL: gra dla par, gry dla dwojga, wieczór we dwoje,
  planszówka, chińczyk, prawda czy wyzwanie, offline, 18+
- Keywords EN: couples game, games for two, date night, board game,
  truth or dare, offline, 18+
