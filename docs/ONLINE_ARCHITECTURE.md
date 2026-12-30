# Architektura online — Gra dla Par (punkty 25–28, przygotowane, niewdrożone)

> Stan uczciwie: aplikacja jest dziś **offline**. Punkty 25–28 to warstwa
> domenowa, panele UI i testy zasad bezpieczeństwa. Gry online przez kamerkę,
> sterowanie gadżetami, grupy „Swingers", losowe dopasowanie i The Dating Game
> **nie działają** bez backendu, kont, weryfikacji wieku i moderacji opisanych
> poniżej. Nic z tego nie jest na main (zapis GitHub nadal 403).

## Zakres funkcjonalny

- Każda z 13 gier aplikacji ma tryb online: para (2 graczy) oraz grupa 3–8
  „Swingers" (Chińczyk maks. 4 — plansza 11×11 ma 4 bazy). Rejestr:
  `domain/OnlineSession.kt`, test kompletności pilnuje, by żadna gra nie
  została pominięta.
- Znany gracz: kod zaproszenia. Losowy gracz: kolejka dopasowań z filtrami
  użytkownika (m.in. preferencja płci przeciwnej), blokadami i zgodami.
- Przednia kamerka: WebRTC, jawna zgoda, wskaźnik, natychmiastowe wyłączenie,
  **bez nagrywania** po stronie aplikacji i serwera.
- Gadżety typu Lush i podobne: BLE, właściciel ustawia limit intensywności,
  wskazuje sterujących, zgoda wygasa, STOP zawsze działa
  (`domain/GadgetControl.kt`). Bez protokołu własnościowego producenta —
  integracja wymaga dokumentacji/SDK producenta albo protokołu otwartego.
- The Dating Game: bot zbiera oczekiwania i losowe zdjęcie weryfikacyjne
  (widzi je tylko bot/moderacja, nigdy inni gracze), cel Coffee / Date /
  Intimate Date (miejsce: At my place / Not at my place / Hotel), promień
  przybliżonej lokalizacji, algorytm dopasowania, randka w ciemno tylko po
  zgodzie obojga, pierwsze spotkanie w miejscu publicznym
  (`domain/DatingGame.kt`).
- Bezpieczny czat tekstowy/głosowy po dopasowaniu: zakaz numerów, e-maili,
  linków, mediów społecznościowych i zdjęć, filtr w domenie i na serwerze,
  blokowanie/zgłaszanie (`domain/SafeChat.kt`).

## Backend (do zbudowania)

- Konta i uwierzytelnianie, weryfikacja 18+ przed online/kamerą/gadżetami/
  datingiem (dostawca weryfikacji wieku, minimalizacja danych).
- Serwer sesji i matchmakingu (kolejki per gra/audience, kody zaproszeń),
  synchronizacja stanu gry, anty-cheat po stronie serwera.
- WebRTC: sygnalizacja + TURN/STUN; kamera/mikrofon tylko za zgodą, bez
  nagrywania; raportowanie nadużyć z kontekstem sesji.
- BLE: parowanie gadżetu, kanał sterowania przez sesję online, limity i STOP
  egzekwowane w aplikacji właściciela.
- Lokalizacja: tylko przybliżona (siatka/promień), dokładny adres nigdy przed
  zgodą obojga; zdjęcia weryfikacyjne szyfrowane, krótka retencja, dostęp
  tylko moderacji.
- Moderacja: zgłoszenia, blokady, filtr czatu serwerowy, przegląd ręczny,
  procedury dla treści nielegalnych, kontakt bezpieczeństwa.
- RODO: administrator, podstawy prawne, zgody odwoływalne, eksport/usunięcie
  konta i danych, DPIA dla danych szczególnych kategorii i lokalizacji.

## Koszty i ryzyka

- Koszty stałe: hosting backendu, TURN (ruch wideo), weryfikacja wieku,
  moderacja (ludzie!), wsparcie. Losowe dopasowanie i wideo skalują koszty
  wraz z liczbą użytkowników.
- Google Play: treści 18+, dating i losowe czaty wideo podlegają surowym
  zasadom (m.in. zakaz treści seksualnych z losowymi osobami w wielu
  kategoriach, wymogi moderacji i weryfikacji wieku). Realistycznie: wersja
  sklepowa może wymagać ograniczenia funkcji (np. tylko znani gracze, bez
  losowego wideo) albo dystrybucji poza Google Play. Do zweryfikowania
  z aktualną polityką sklepu przed wdrożeniem.
- Bezpieczeństwo użytkowników: randki w ciemno i grupy wymagają wskazówek
  bezpieczeństwa, opcji miejsca publicznego, szybkiego blokowania/zgłaszania
  i procedur reagowania.

## Plan wdrożenia etapami

1. Konta + weryfikacja 18+ + znany gracz (kod zaproszenia), bez kamery.
2. Kamera WebRTC dla znanych graczy, moderacja zgłoszeń.
3. Gadżety BLE w sesji znanych graczy (limit właściciela, STOP).
4. Grupy „Swingers" dla znanych graczy.
5. Losowe dopasowanie gier (filtry, blokady, moderacja) — po ocenie ryzyka
   sklepowego.
6. The Dating Game (bot, weryfikacja zdjęć, bezpieczny czat, randka w ciemno)
   — osobna ocena prawna, sklepowa i moderacyjna.

## Aktualizacja: backend etap 1 (punkty 33–36, przygotowany, niewdrożony)
- Specyfikacja SERVER ULTRA przysłana przez Andrzeja to platforma AI
  2026–2032, nie backend gry; przejęto zasady (kontrakty, obserwowalność,
  bezpieczeństwo, Docker/Coolify/VPS, low-cost), zakres odrzucono jako
  nadmiarowy (analiza lokalna ANALIZA-SERWERA.md).
- Punkt 33: docs/API_CONTRACT.md + domain/OnlineProtocol.kt (wiadomości,
  wersjonowanie, kody błędów, idempotencja) z testami.
- Punkt 34: server/ Node ESM + ws (health, pokoje w pamięci, relay,
  rate limiting, logi z redakcją, auth-stub 18+ fail-closed, Dockerfile).
- Punkt 35: matchmaking znany/losowy, filtr czatu serwerowy, blokady/
  zgłoszenia, retencja i eksport/usuwanie konta (RODO) jako kontrakty.
- Punkt 36: docs/SERVER_ROADMAP.md — etapy, koszty, hosting, skalowanie,
  kopie zapasowe, monitoring, polityka Google Play.
- Serwer jest szkieletem: nieuruchomiony, niehostowany, bez kont i bazy;
  online nadal nie działa. Rejestr gier online ma 18 pozycji (punkt 32).
