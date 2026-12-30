# Karta sklepowa PL/EN — punkt 129 (27.12.2026)

> **Aktualizacja punktu 151 (29.12.2026) — dokument historyczny.**
> Poniższy zapis opisuje stan z daty w nagłówku i jest zastąpiony:
> prawdziwy klient Google Play Billing (141) i weryfikator Play
> Developer API (142), prawdziwy klient AdMob + UMP (144) i walidacja
> ADMOB_* na serwerze (145), usunięty placeholder reklam (147),
> audyt atrap fail-closed (150). Bez kont właściciela (Play Console,
> AdMob, Oracle/Render, klucze LLM, dostawca 18+, moderacja, TURN,
> Postgres) funkcje nadal są wyłączone/uczciwie oznaczone — mock
> tylko w debug/dev. Bieżący stan: README.md, docs/PUNKTY150-152.md.

Zastępuje docs/STORE_LISTING_125.md po audycie punktu 129. Poprawki
względem 125: tytuł skrócony do limitu Google Play (30 znaków; było
33 PL / 31 EN), subskrypcje i reklamy oznaczone wprost jako jeszcze
nieaktywne także w treści opisu (nie tylko w deklaracjach), kompletna
lista uprawnień z manifestu, doprecyzowanie „dane na telefonie"
(dotyczy gry offline w planie Free), uczciwy opis weryfikacji wieku
(deklaracja 18+ w onboardingu, bez formalnej weryfikacji tożsamości
w wersji offline).

**Bez fałszywych deklaracji — stan na dziś:** billing i reklamy to
placeholdery (nic się nie pobiera, zakup jest symulowany lokalnie
i oznaczony w aplikacji), online/THE DATING GAME wymaga backendu,
formalnej weryfikacji 18+ i moderacji. Ceny planów są propozycją;
ostateczne pokaże Google Play przed zakupem, po wdrożeniu płatności.
Grafiki: docs/store-assets/ (ikona 512, feature 1024×500 PL/EN,
ramki 1080×1920 PL/EN — makiety, podmienić zrzutami z urządzenia).

## Nazwa / Name (limit Play: 30 znaków)

PL: Gra dla Par: 113 gier (21 znaków)
EN: Gra dla Par: 113 Games (22 znaki)

## Krótki opis (≤80 znaków) / Short description

PL: 113 gier dla par: plansze, karty i klasyki. Offline, 18+, PL i EN. (66)
EN: 113 games for couples: boards, cards and classics. Offline, 18+. (64)

## Pełny opis PL

Gra dla Par to prestiżowy zestaw 113 gier na wspólny wieczór — w szacie
Prestige (śliwkowa czerń i szampańskie złoto), po polsku i angielsku,
wyłącznie dla dorosłych (18+). Plan Free to pełna gra offline: bez
konta, bez limitu czasu, a dane gry offline zostają na telefonie.

W środku m.in.:
• Biblioteka 113 gier — od miękkiej bliskości (Soft) przez Spicy po
  odkrywanie granic (Discovery), z filtrem intensywności i czasu;
• 70 autorskich opracowań gier z kolekcji „Sto Gier" i „Rynek
  Pikantnych Gier" (wszystkie 134 pozycje źródłowe pokryte) —
  oryginalne nazwy i talie PL/EN, pominięcie bez kary;
• plansze: Podróż we Dwoje (30 pól), Chińczyk dla Par i klasyczny,
  Koło Namiętności, Architektura Intymności;
• klasyki: poker, blackjack, wojna, makao, remik, kalambury, quizy;
• Most Zrozumienia (ćwiczenia komunikacji inspirowane Gottmanem i NVC —
  bez obietnic leczniczych), Mapa Granic, Pięć Zmysłów, Kupony randek,
  Dziennik wdzięczności, osiągnięcia pary i plan wieczoru.

Funkcje w przygotowaniu (nie są wymagane do gry offline i nie działają
bez serwera): THE DATING GAME z concierge CÉLESTE oraz gry online
(konta, czat, kamera) będą uruchamiane etapami, po formalnej
weryfikacji 18+ i wdrożeniu moderacji. Plany Free / Basic / Pro /
Ultra / Max i reklamy w planach Free/Basic również nie są jeszcze
aktywne — ceny są propozycją, a ostateczne warunki pokaże Google Play
przed ewentualnym zakupem po ich uruchomieniu.

Zasada nadrzędna: zgoda. Każde zadanie można pominąć, zmienić albo
przerwać w każdej chwili, bez kary. Dostępność: opisy TalkBack,
cele dotykowe przycisków i chipów min. 48 dp, tryb ograniczenia
animacji, dźwięk i haptyka pod jednym przełącznikiem.

## Full description EN

Gra dla Par is a prestige set of 113 games for an evening together —
in the Prestige look (plum black and champagne gold), in Polish and
English, for adults only (18+). The Free plan is a complete offline
game: no account, no time limit, and offline game data stays on
your phone.

Inside, among others:
• A library of 113 games — from soft closeness through Spicy to
  discovering boundaries, with intensity and time filters;
• 70 authored editions of games from the "Sto Gier" and "Rynek
  Pikantnych Gier" collections (all 134 source positions covered) —
  original names and PL/EN decks, skipping without penalty;
• Boards: Journey for Two (30 squares), Ludo for Couples and classic,
  Wheel of Passion, Architecture of Intimacy;
• Classics: poker, blackjack, war, makao, rummy, charades, quizzes;
• Bridge of Understanding (communication exercises inspired by
  Gottman and NVC — no medical promises), Boundary Map, Five Senses,
  date coupons, gratitude journal, couple achievements, evening plan.

Features in preparation (not required for offline play and not working
without a server): THE DATING GAME with concierge CÉLESTE and online
games (accounts, chat, camera) will roll out in stages, after formal
18+ verification and moderation are in place. The Free / Basic / Pro /
Ultra / Max plans and ads on Free/Basic are also not active yet —
prices are a proposal, and Google Play will show the final terms
before any purchase once they launch.

The overriding rule is consent. Every task can be skipped, changed or
stopped at any moment, without penalty. Accessibility: TalkBack
descriptions, button and chip touch targets of at least 48 dp,
reduced-motion mode, sound and haptics under one switch.

## Deklaracje do formularzy sklepu (stan na dziś)

- Wiek: wyłącznie 18+ (treści intymne, bez nagości; nacisk na zgodę).
  W aplikacji: deklaracja 18+ w onboardingu (osobna od zgody na
  zasady, punkt 129) — to nie jest formalna weryfikacja tożsamości;
  ta dotyczy dopiero online i jest fail-closed po stronie serwera.
- Konto: niewymagane do gry offline; wymagane tylko dla online
  (po uruchomieniu).
- Zakupy w aplikacji: **nie deklarować**, dopóki Google Play Billing
  nie jest wdrożony (dziś placeholder/mock oznaczony w aplikacji;
  plany i ceny to propozycja).
- Reklamy: **nie deklarować „zawiera reklamy"**, dopóki AdMob + zgoda
  CMP nie są wdrożone (dziś placeholder, nic się nie pobiera; ekran
  zgody mówi to wprost, punkt 129).
- Dane: gra offline nie zbiera danych i nie wysyła ich z urządzenia;
  kopia zapasowa Androida wyłączona (allowBackup=false), eksport
  tylko jawnie w aplikacji. Po uruchomieniu online Data safety musi
  objąć: konto i token sesji, czat (relay, bez zapisu treści),
  zgłoszenia (retencja 90 dni), prompty CÉLESTE wysyłane przez
  backend do dostawcy modelu (klucze tylko w env backendu) oraz
  przybliżoną lokalizację THE DATING GAME — wg
  docs/PRIVACY_POLICY_PL_EN.md przy publikacji wersji z online.
- Uprawnienia (komplet z AndroidManifest.xml):
  INTERNET (online/LLM dopiero po wpisaniu adresu serwera; domyślnie
  pusto = offline), CAMERA + RECORD_AUDIO + MODIFY_AUDIO_SETTINGS
  (rozmowa wideo WebRTC tylko po zgodzie obu stron i uprawnieniu
  systemowym, bez nagrywania; sprzęt opcjonalny),
  BLUETOOTH_SCAN (neverForLocation) + BLUETOOTH_CONNECT na
  Androidzie 12+, a na starszych (maxSdk 30) BLUETOOTH,
  BLUETOOTH_ADMIN i ACCESS_FINE_LOCATION wymagane wtedy do skanu BLE
  (gadżet tylko po akcji użytkownika; BLE opcjonalne).
- Grafiki: ramki screenshot-frame-* to makiety Prestige — przed
  publikacją podmienić prawdziwymi zrzutami z urządzenia.
- Słowa kluczowe PL: gra dla par, gry dla dwojga, wieczór we dwoje,
  planszówka, chińczyk, prawda czy wyzwanie, offline, 18+
- Keywords EN: couples game, games for two, date night, board game,
  truth or dare, offline, 18+
