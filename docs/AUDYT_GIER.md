# Punkt 99 — audyt gier (26.12.2026)

Korekta Andrzeja: „Aurelia Royale nie pasuje nazwa The Dating Game zostaje
to nie jest jeszcze klasa AAA i brakuje gier". Audyt bez ukrywania braków:
co jest PEŁNĄ grą (logika + UI + wynik), co było tylko panelem/opisem,
czego brakowało względem źródeł Andrzeja i polecenia „nie pomijaj żadnej
gry, musi być każda".

## Źródła Andrzeja

- Ultimate Edition: 9 gier — CHEMIA, Architektura Intymności, Chińczyk dla
  Par 18+, Podróż we Dwoje, Koło Namiętności, Royal Truth, Nigdy Przenigdy,
  Most Zrozumienia, Klasyczny Chińczyk. **Wszystkie 9 są pełnymi grami.**
- PDF „Sto Gier": raport o 100 tytułach firm trzecich — nazw/treści nie
  kopiujemy; mechaniki generyczne pokryte Biblioteką (po punkcie 103 każda
  pozycja Biblioteki jest grywalna, patrz niżej). Segment hardcore i gry
  wideo świadomie pominięte (ryzyko sklepowe, cudza własność).
- PDF NLP „Aksamitna Sieć": pełna gra kooperacyjna (etyczna adaptacja).
- Online (punkt 25): każda gra para + grupa, znany/losowy, kamera, gadżety,
  THE DATING GAME, bezpieczny czat — rejestr online po punkcie 103: **30 gier**.
- Karciane (punkty 29–32): poker, oczko, wojna, makao, remik — pełne gry.

## Co było tylko opisem (Biblioteka 39) — naprawione w punkcie 103

13 pozycji Biblioteki nie miało grywalnej mechaniki, tylko opis w katalogu:
Wspomnienia we Dwoje, Wieczór Hygge, Listy Miłosne, Duet Słów, Mgła Miłości,
Pytanie Dnia, Słoik Wdzięczności, Apteczka Romantyczna, Ruletka Wieczoru,
Czekoladowe Szepty, Masażowe Szepty, Scenki i Role, Siedem Pragnień.
Punkt 103 daje każdej talię kart PL/EN z turami, sercami, pominięciem bez
kary (panel „Klasyki i Talie Biblioteki", wpis `library_decks` w rejestrze).

Prawda czy Wyzwanie, Butelka i Słowne Iskry były w Bibliotece jako opisy —
punkt 103 robi z nich osobne pełne gry z własną mechaniką.

## Czego brakowało w ogóle — dodane w punktach 100–103

- Prawda czy Wyzwanie (pełna: talie 12+12, tury 2–8, serca, zwycięzca)
- Butelka (obrót, nigdy na kręcącego, zadania, serca)
- Kalambury (24 hasła, czas 60 s, odgadnięcie/pas, serca)
- Quiz dla Par (12 pytań A/B, procent zgodności)
- Co Wolisz? (12 wyborów A/B, procent zgodności)
- Dwie Prawdy, Jedno Kłamstwo (rundy, zgadujący, punktacja)
- Słowne Iskry (łańcuch słów, punkty za długość, odrzucenia)
- 13 talii Biblioteki (wyżej)

Biblioteka: 39 → **43** pozycje. Rejestr online: 22 → **30** gier.
Test `everyLibraryEntryIsPlayableOrHasOwnGame` pilnuje, żeby żadna pozycja
Biblioteki nie wróciła do samego opisu.

## Nadal brakuje / ograniczenia (uczciwie)

- Gry online działają jako rejestr + pokoje WebSocket z relayem zdarzeń;
  pełna synchronizacja stanu każdej gry przez serwer (autorytatywny stan,
  anty-cheat) nie istnieje — pokoje są w pamięci węzła, failover odtwarza
  pokój po kodzie, stanu gry nie synchronizuje.
- Kamera/WebRTC, gadżety BLE, losowe parowanie i THE DATING GAME na żywo
  wymagają hostingu, weryfikacji 18+, moderacji i DPIA (punkt 104).
- Treści domenowe części starszych paneli (osiągnięcia, biblioteka, plan
  wieczoru) nadal tylko PL; nowe gry mają karty PL/EN.
- Journey: układ planszy to rekonstrukcja (źródłowe BOARD_LAYOUT/TILE_STYLES
  nie istniały w plikach Andrzeja).
