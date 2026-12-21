# Audyt źródła HTML i decyzje portowania

## Zakres wejściowy
Plik „Podróż we Dwoje – Zestaw Gier dla Par” opisuje pięć trybów: Podróż we Dwoje (plansza 30 pól), Chińczyk dla Par, Klasyczny Chińczyk, Koło Namiętności i Architektura Intymności (cztery fazy). Zawiera też wybór nastroju, profile graczy, własne karty, kupony, dźwięki, minutniki i ekran finału.

## Wykryte braki w HTML
W skrypcie używane są identyfikatory BOARD_LAYOUT, TILE_STYLES i CARDS_DB, ale w przekazanym pliku nie ma ich definicji. Oryginalny JavaScript odwołuje się więc do niezdefiniowanych struktur. Nie można uznać źródłowej wersji za kompletną ani bezpośrednio przenieść brakujących talii i planszy. Android otrzymuje własne, jawne dane kart i reguły.

## Decyzja techniczna
- Kotlin + Jetpack Compose; interfejs i logika natywne, bez WebView, CDN i zewnętrznych fontów.
- Warstwy: domain (modele i reguły), data (lokalny zapis), ui (Compose + ViewModel).
- Brak konta, backendu, analityki i uprawnień sieciowych.
- Własne karty i nazwy graczy zapisywane lokalnie.
- Zadania protokołu są dobrowolne, bez deklarowania efektów medycznych; każde można pominąć lub przerwać.

## Ograniczenia pierwszego przyrostu
Pierwszy przyrost implementuje strukturę aplikacji i podstawowy silnik. Wymaga dalszego dopracowania pełnej planszy Ludo, animacji pionków i kostki, efektów audio, minutników, ekranu zwycięstwa, kompletnej talii oraz testów instrumentacyjnych na urządzeniu.
