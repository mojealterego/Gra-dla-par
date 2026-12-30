# DPIA — Ocena skutków dla ochrony danych (RODO art. 35)
## Gra dla Par / THE DATING GAME

Data: 29.12.2026. Wersja: 1.1 (aktualizacja punktu 151 do stanu kodu
punktów 141–150; dokument przed uruchomieniem online).
Status: PRZYGOTOWANY, niewdrożony — funkcja online/THE DATING GAME nie jest
jeszcze publicznie dostępna; ocena obowiązuje przed jej uruchomieniem i musi
zostać zweryfikowana przez administratora (Andrzeja) oraz — zalecane —
prawnika/DPO przed startem. Placeholdery oznaczone [DO UZUPEŁNIENIA].

## 1. Administrator i zakres
- Administrator: [DO UZUPEŁNIENIA: imię i nazwisko / firma, adres, e-mail kontaktowy].
- Inspektor ochrony danych (DPO): [DO UZUPEŁNIENIA / „nie powołano — ocena
  obowiązku powołania przed startem”]. Przetwarzanie na dużą skalę danych
  szczególnych kategorii (życie seksualne) może wymagać DPO (art. 37 ust. 1 lit. c).
- Zakres oceny: aplikacja Gra dla Par (tryb lokalny offline + planowana warstwa
  online), w tym THE DATING GAME (poznawanie osób), czat, rozmowy wideo
  (WebRTC), bot Céleste oparty o LLM, gadżety BLE, plany subskrypcyjne i reklamy.

## 2. Dlaczego DPIA jest wymagana
Przetwarzanie prawdopodobnie powoduje wysokie ryzyko: dane szczególnych
kategorii (preferencje/życie seksualne — art. 9 RODO), dane lokalizacyjne,
weryfikacja tożsamości/wieku, profilowanie w matchmakingu, komunikacja między
użytkownikami i treści intymne. DPIA jest obowiązkowa przed uruchomieniem
THE DATING GAME (por. docs/AAA_CHECKLIST.md).

## 3. Kategorie danych, cele i podstawy prawne

| Dane | Cel | Podstawa (art. 6 / art. 9) |
|---|---|---|
| Dane konta: e-mail, pseudonim, hasło (hash) | Konto, logowanie, bezpieczeństwo | art. 6 ust. 1 lit. b (umowa) |
| Wiek / wynik weryfikacji 18+ (tylko wynik: tak/nie + metoda + data) | Dopuszczenie wyłącznie dorosłych | art. 6 ust. 1 lit. c/f; minimalizacja — bez przechowywania dokumentu |
| Zdjęcie weryfikacyjne (jeśli stosowane) | Potwierdzenie, że osoba na profilu to właściciel konta | wyraźna zgoda art. 9 ust. 2 lit. a; NIEUDOSTĘPNIANE innym użytkownikom, niepublikowane |
| Profil datingowy: opis, preferencje, granice, zainteresowania | Matchmaking, bezpieczeństwo dopasowań | wyraźna zgoda art. 9 ust. 2 lit. a (dane o życiu seksualnym) |
| Lokalizacja PRZYBLIŻONA (siatka ~1–5 km, nigdy dokładna) | Pokazywanie osób w okolicy / promień wyszukiwania | zgoda art. 6 ust. 1 lit. a; dokładna lokalizacja nie jest zbierana ani wysyłana |
| Wiadomości czatu, metadane rozmów wideo (bez nagrywania) | Komunikacja użytkowników | art. 6 ust. 1 lit. b; treści intymne — zgoda art. 9 ust. 2 lit. a |
| Sygnalizacja WebRTC (IP, kandydaci ICE) | Połączenie wideo peer-to-peer | art. 6 ust. 1 lit. b/f |
| Rozmowy z botem Céleste (treść promptów) | Odpowiedzi LLM | zgoda; minimalizacja — bez danych identyfikujących w promptach |
| Dane gadżetu BLE (nazwa/adres urządzenia, limit, log zdarzeń bez treści intymnych) | Sterowanie gadżetem właściciela | zgoda; przetwarzanie LOKALNE na telefonie, nie wysyłane na serwer |
| Dane lokalne gry offline (imiona, karty, historia, schema v9) | Rozgrywka | wyłącznie na urządzeniu — poza zakresem przetwarzania serwerowego |
| Płatności/subskrypcje (przez sklep, np. Google Play) | Plany Free/Basic/Pro/Ultra/Max | art. 6 ust. 1 lit. b/c; dane karty nigdy nie trafiają do administratora |
| Reklamy Google AdMob (klient wdrożony, punkt 144; konto właściciela jeszcze nie) | Monetyzacja Free/Basic | zgoda UMP przed personalizacją; release bez ID właściciela = reklamy wyłączone, SDK nieinicjalizowane; nagroda rewarded tylko po callbacku SDK |
| Logi techniczne, adres IP, tokeny sesji | Bezpieczeństwo, anty-abuse | art. 6 ust. 1 lit. f |

## 4. Procesorzy (podmioty przetwarzające) — planowani
| Procesor | Rola | Lokalizacja / transfer | Uwagi |
|---|---|---|---|
| Oracle Cloud (Always Free) | Hosting główny backendu | region UE [DO WYBORU: np. Frankfurt] | umowa powierzenia (DPA) Oracle |
| Render (Free) | Hosting zapasowy (failover) | [DO WERYFIKACJI region; możliwy transfer poza EOG → SCC/DPF] | DPA Render |
| Groq | LLM dla bota Céleste (przez backend) | USA — transfer poza EOG | tylko treść rozmowy, bez identyfikatorów; DPA + SCC |
| OpenRouter | Routing LLM (zapas) | USA — transfer poza EOG | jw.; wybór modeli darmowych |
| Google Play / AdMob | Płatności (klient Play Billing 141 + weryfikator serwera 142), reklamy (klient AdMob/UMP 144) | globalnie | regulaminy Google; konta Play Console i AdMob zakłada właściciel — bez nich zakup/reklamy fail-closed, mock tylko debug/dev |
| Dostawca weryfikacji wieku | 18+ | [DO WYBORU] | tylko wynik weryfikacji wraca do aplikacji |

Klucze API wyłącznie w zmiennych środowiskowych backendu; aplikacja mobilna
nie zawiera sekretów. Tokeny zaproszeń/sesji podpisywane wspólnym sekretem
serwerów (SESSION_SECRET) — nie są danymi osobowymi same w sobie, ale chronią
dostęp do sesji.

## 5. Ryzyka i środki zaradcze
| Ryzyko | Skutek | Środki |
|---|---|---|
| Wyciek danych o życiu seksualnym / profilu intymnego | poważna szkoda, dyskryminacja, szantaż | szyfrowanie TLS + at-rest, minimalizacja, pseudonimizacja, brak dokładnej lokalizacji, zdjęcia weryfikacyjne nieudostępniane, dostęp personelu tylko w zakresie moderacji, logi dostępu |
| Osoba niepełnoletnia w THE DATING GAME | naruszenie prawa, bezpieczeństwo dziecka | weryfikacja 18+ przed dostępem do datingu/czatu/wideo; do czasu wdrożenia — tokeny zaproszeń i brak publicznego startu; blokada i usuwanie kont po zgłoszeniu |
| Nękanie, niechciane treści, grooming | szkoda psychiczna | moderacja: zgłoszenia, blokowanie, filtry granic (BoundaryFilter), ludzką moderację przed startem publicznym [DO OBSADZENIA], zasady społeczności w regulaminie |
| Ujawnienie dokładnej lokalizacji (stalking) | zagrożenie fizyczne | wyłącznie lokalizacja przybliżona (siatka km), brak historii lokalizacji, promień zamiast odległości dokładnej |
| Nagrywanie rozmów wideo przez drugą stronę | ujawnienie intymnych nagrań | aplikacja nie nagrywa; ostrzeżenie w UI; brak funkcji zapisu; świadomość ryzyka resztkowego (zewnętrzne nagrywanie) komunikowana użytkownikom |
| Gadżet BLE sterowany bez zgody | naruszenie integralności cielesnej | limit właściciela, zgoda z wygaśnięciem, STOP lokalny zawsze działa, rozłączenie po wygaśnięciu zgody, log bez treści intymnych, sterowanie tylko wskazanych osób |
| Prompty LLM zawierające dane wrażliwe | transfer do Groq/OpenRouter (USA) | ostrzeżenie w UI, usuwanie identyfikatorów przed wysyłką, brak treningu na danych [DO POTWIERDZENIA w DPA], limity planów |
| Reklamy profilujące | profilowanie intymne przez SDK | zgoda UMP przed personalizacją (bez zgody npa=1), limity częstotliwości, plany od Pro bez reklam, brak konta AdMob = SDK wyłączone; decyzja o personalizacji w kontekście intymnym do potwierdzenia przez administratora przed startem |
| Nadużycia kont (boty, spam) | szkody użytkowników | rate-limiting, tokeny zaproszeń, weryfikacja, moderacja |

## 6. Retencja
- Konto i profil: do usunięcia konta przez użytkownika; po usunięciu — kasacja
  lub anonimizacja w ciągu 30 dni (kopie zapasowe: do 90 dni).
- Wiadomości czatu: serwer ich nie zapisuje (relay w pokoju + filtr);
  zgłoszenia moderacji bez treści czatu, retencja zgłoszeń 90 dni.
- Zdjęcia weryfikacyjne: usuwane po zakończeniu weryfikacji, maks. 30 dni;
  nigdy nieudostępniane innym użytkownikom.
- Wynik weryfikacji 18+: przez czas istnienia konta (dowód dopuszczenia).
- Logi bezpieczeństwa: 90 dni. Logi gadżetu: lokalnie na urządzeniu.
- Dane lokalne offline: wyłącznie na urządzeniu; odinstalowanie usuwa je.

## 7. Prawa osób, których dane dotyczą
Dostęp, sprostowanie, usunięcie („prawo do bycia zapomnianym”), ograniczenie,
przenoszenie (eksport danych konta/profilu w formacie maszynowym), sprzeciw,
cofnięcie zgody w każdej chwili (bez wpływu na zgodność wcześniejszego
przetwarzania). Eksport i usunięcie konta: endpointy serwera
(GET /auth/export, DELETE /auth/me) i interfejs w aplikacji wdrożone
(punkt 153: podgląd/kopiowanie/udostępnianie JSON bez hasła i tokenów,
usunięcie po przepisaniu frazy potwierdzającej, czyszczenie lokalnej
sesji i planu); realizacja także przez kontakt administratora.
Zmiana hasła (punkt 154, POST /auth/password) unieważnia wszystkie
sesje konta. Zarządzanie sesjami (punkt 156: GET /auth/sessions,
DELETE /auth/sessions/{id}, POST /auth/sessions/revoke-others) pokazuje
wyłącznie id sesji i daty utworzenia/wygaśnięcia — sesje nie przechowują
adresu IP ani nazwy urządzenia (minimalizacja), hash tokenu nie wychodzi
z serwera, a cudza sesja zwraca ten sam błąd co nieistniejąca. Zmiana
adresu e-mail (punkt 157, POST /auth/email) wymaga obecnego hasła,
unieważnia wszystkie sesje konta i przelicza rolę moderatora dla nowego
adresu; serwer nie ma dostawcy poczty, więc nie wysyła maila
potwierdzającego na nowy adres (ryzyko literówki łagodzi podwójne
wpisanie adresu i ostrzeżenie w UI; mail potwierdzający wymaga konta
u dostawcy poczty właściciela).
Skarga do Prezesa UODO. Kontakt: [DO UZUPEŁNIENIA].

## 8. Środki techniczne i organizacyjne (TOMs)
TLS wszędzie; hasła hashowane scrypt z solą (konta wdrożone, punkt 116);
tokeny sesji krótkotrwałe i podpisywane; sekrety tylko w env backendu;
zasada minimalnych uprawnień; kopie zapasowe szyfrowane; aktualizacje
zależności; testy bezpieczeństwa przed startem; procedura naruszeń
(zgłoszenie do UODO w 72 h, art. 33; powiadomienie użytkowników, art. 34);
rejestr czynności przetwarzania (art. 30) [DO ZAŁOŻENIA].

## 9. Wnioski i warunki startu THE DATING GAME
Ryzyko resztkowe po środkach: ŚREDNIE (dane szczególnych kategorii w usłudze
datingowej zawsze niosą ryzyko). Start publiczny dopiero po: (1) weryfikacji
18+ wdrożonej i przetestowanej, (2) obsadzeniu ludzkiej moderacji,
(3) podpisaniu DPA z procesorami i wyborze regionów UE tam, gdzie możliwe,
(4) teście eksportu/usuwania konta, zmiany hasła i adresu e-mail oraz
unieważniania sesji na urządzeniu z prawdziwym serwerem, (5) akceptacji tej DPIA przez
administratora. Jeśli ryzyko resztkowe pozostanie wysokie — konsultacja
z UODO (art. 36) przed startem.

## 10. Historia wersji
- 1.0 (27.12.2026, punkt 120): wersja startowa przed uruchomieniem online.
- 1.1 (29.12.2026, punkt 151): AdMob/UMP i Play Billing wdrożone w kodzie
  (konta właściciela nadal wymagane), czat bez zapisu na serwerze,
  eksport/usunięcie konta na serwerze (UI do wdrożenia), scrypt,
  mock LLM oznaczony i nieudawany jako model (punkt 150).
- 1.2 (30.12.2026, punkty 153-154): interfejs eksportu/usunięcia konta
  w aplikacji (fraza potwierdzająca, czyszczenie sesji/planu, eksport
  bez hasła/tokenów — klient odrzuca klucze wrażliwe) oraz zmiana
  hasła unieważniająca wszystkie sesje konta.
- 1.3 (30.12.2026, punkty 156-157): lista aktywnych sesji konta
  (tylko daty, bez IP/urządzenia) z unieważnianiem pojedynczej albo
  wszystkich pozostałych sesji oraz zmiana adresu e-mail z obecnym
  hasłem unieważniająca wszystkie sesje (bez maila potwierdzającego —
  brak dostawcy poczty, UI mówi o tym wprost).
