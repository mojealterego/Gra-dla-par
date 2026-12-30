# Punkt 123 — talie do skali komercyjnej

Data: 27.12.2026. Praca wyłącznie lokalna w kopii build121
(`gra-dla-par-122-talie`); nic nie kupiono, zapisu na main nie ponawiano,
APK nie budowano. Nazwa Gra dla Par / THE DATING GAME, schema v9 i id
istniejących kart bez zmian. WebRTC, manifest i dokumenty sklepowe
nietknięte.

## Liczby przed / po

| Obszar | Przed | Po | Przyrost |
|---|---|---|---|
| Gry PDF (70 gier) | 24 karty PL/EN na grę, 1680 razem | 48 kart PL/EN na grę, 3360 razem | +1680 nowych kart |
| Prawdy / Wyzwania / Butelka | 24 / 24 / 24 | 36 / 36 / 36 | +12 każda |
| Kalambury | 36 | 48 | +12 |
| Quiz dla par / Co wolisz | 24 / 24 pytań | 36 / 36 pytań | +12 każda |
| Dwie prawdy, jedno kłamstwo | 24 rundy (72 zdania) | 36 rund (108 zdań) | +12 rund, kłamstwo 12/12/12 |
| Talie Biblioteki (13 talii) | 24 każda (312) | 36 każda (468) | +156 |
| Katalog główny | 144 karty (6 kategorii × 24) | 216 kart (6 kategorii × 36) | +72, nastroje 48/48/48 |

Nowe karty PDF: autorskie, dopasowane do mechaniki każdej gry
(kampania, plansza, negocjacje, quiz, siatka, sędzia, pojedynek,
mini-gra, opowieść, swipe, codzienna, talia), subtelne, ze zgodą /
stop / pominięciem bez kary. Katalog: nowe id q25–q36, a24–a35,
c25–c36, t25–t36, k25–k36, s25–s36 z tłumaczeniami EN (pokrycie 100%).

## Pliki

- `app/src/main/java/pl/mojealterego/gradlapar/domain/PdfCards123.kt` (nowy, 1680 kart)
- `app/src/main/java/pl/mojealterego/gradlapar/domain/ClassicCards123.kt` (nowy)
- `.../domain/PdfGames112.kt` (podpięcie PdfCards123, talia 48)
- `.../domain/PdfAuthored114.kt` (MIN_DECK 24 → 48, opisy talii 48)
- `.../domain/ClassicGames.kt` (podpięcie ClassicCards123)
- `.../domain/CardCatalog.kt` (+72 karty), `.../domain/CatalogTranslations.kt` (+72 EN)
- `app/src/main/java/pl/mojealterego/gradlapar/ui/GameStrings.kt` (144 → 216 kart)
- Testy: `DeckScale123Test.kt` (nowy), aktualizacje liczb w
  `PdfAuthored114Test`, `ClassicGamesTest`, `CatalogTranslationsTest`,
  `CardCatalogTest`, `EngineInvariantsTest`, `GameStringsTest`.

## Weryfikacja

- Unikalność: wszystkie karty PDF PL unikalne (3360/3360) i EN unikalne
  (3360/3360), w tym między grami; talie klasyczne unikalne PL/EN
  w obrębie talii; katalog: id i tytuły PL/EN unikalne (216/216).
- Test `DeckScale123Test`: liczby per gra PDF ≥ 48, klasyki 36/48,
  katalog 36 na kategorię i 48 na nastrój, tłumaczenia 216/216.
- Testy domeny (kotlinc + JUnit, 55 klas): **OK (448 testów)**.
  Wyłączono `DatingConciergeTest` i `Integration97Test` (zależności
  pakietu `data`, poza kompilacją domeny).
- Kompilacja `:app:compileDebugKotlin` (Gradle 8.9 offline):
  **BUILD SUCCESSFUL**. APK nie budowano.
