# System designu „Prestige" — Gra dla Par (punkty 62–67)

Profesjonalna, elegancka i prestiżowa szata graficzna całego UI.
Jedno źródło prawdy: tokeny domenowe `PrestigeDesign`
(`domain/PrestigeDesign.kt`, testy kontrastu w `PrestigeDesignTest`);
warstwa UI mapuje je w `GameTheme` + `PrestigeColorScheme`,
`PrestigeTypography` i `PrestigeShapes` (Material3) w `GameScreen.kt`.
Offline: wyłącznie kroje systemowe (Serif dla tytułu i nagłówków kart,
Sans dla reszty), żadnych fontów ani zasobów z sieci.

## Paleta

| Token | Hex | Rola |
|---|---|---|
| background | `#0D0614` | śliwkowa czerń, tło |
| backgroundMid / Glow | `#1B0B26` / `#2E123D` | gradient wieczorny |
| surface / raised / sunken | `#21102E` / `#2B1738` / `#150A20` | panele, karta aktywna, wnęki |
| gold / goldBright / goldDeep | `#E3C27A` / `#F2D492` / `#B98A3E` | złoto szampańskie: akcent, nagłówki, hairline |
| onGold | `#241203` | tekst na złocie |
| rosePearl / roseDeep | `#F0B4C0` / `#D98AA0` | róż perłowy: tekst drugorzędny, ghost |
| ivory | `#F7EFE3` | kość słoniowa: tekst główny |
| textMuted / textFaint | `#D8C7D9` / `#BFA9C2` | tekst drugorzędny i podpisy |
| selected / unselected | `#5A2545` / `#1B0F26` | wybór i stan neutralny |
| playerOne / playerTwo | `#F2A0B5` / `#B7A6F2` | gracze: róż i fiolet |
| success / warning / danger | `#8FD0A8` / `#F2C879` / `#F2A3A3` | stany |

Każda para tekst/tło używana w UI spełnia WCAG AA (tekst zwykły
≥ 4,5:1) — lista par `PrestigeDesign.TEXT_PAIRS` jest sprawdzana
testami z obliczanymi współczynnikami kontrastu. Pola plansz i osiem
pól koła to przygaszone „klejnoty" z tej samej rodziny kolorów.

## Typografia

Skala: display 34 sp (Serif, tytuł), headline 22 sp (Serif, tytuł
karty), title 17 sp, body 15 sp (interlinia 1,45), body small 13 sp,
caption 12 sp, overline 11 sp z trackingiem 3 sp (tagline, kategorie,
finał). Nagłówki sekcji: złoto, bold, tracking 0,5 sp. Przyciski:
bold, tracking 0,8 sp. Minimum czytelne 11 sp; podpisy 12 sp.

## Kształt, rytm, elevacja

Promienie: panel 24 dp, karta 20 dp, kontrolki 16 dp, pola plansz
10 dp. Złota linia hairline 1 dp (goldDeep, alpha 0,55) obramowuje
panele, wiersze wyboru, plansze i kostkę. Elevacja panelu 6 dp,
wyniesiona 10 dp. Siatka 8 pt: padding ekranu i paneli 20 dp,
odstępy paneli 16 dp. Cele dotykowe minimum 48 dp.

## Komponenty

- `PanelCard` — wspólny panel wszystkich 26 paneli: hairline,
  elevacja, padding 20 dp.
- `ChoiceRow` — wiersz wyboru: wybrany ze złotą obwódką 1,5 dp
  i elevacją, niewybrany przygaszony.
- `PrestigeOrnament` — hairline — romb — hairline pod tytułem
  i w finale.
- `PrestigeProgress` — złoty pasek 6 dp, zaokrąglone końce,
  wnękowy tor.
- Material3 przez `PrestigeColorScheme`: przycisk primary złoty
  (tekst onGold), secondary z złotym obrysem, ghost różowy,
  chipy wybrane na `selected`, pola tekstowe z złotą ramką
  fokusu, przełączniki i paski w złocie. Stan disabled przycisku
  primary też spełnia AA.

## Animacje

Delikatne i spokojne: gradient tła 16 s, wejście karty 600 ms
(flip + fade), wyróżnienie gracza 350 ms, puls trofeum finału
1,1 s w złotym pierścieniu. Tryb ograniczonych animacji wyłącza
ruch tła, flip karty i puls finału (zachowane z punktów 5–7).

## Zasady

1. Zero hardkodowanych kolorów poza `GameTheme`/tokenami
   (punkt 63: 34 → 0 wystąpień `Color(0x…)` w GameScreen,
   `Color.White` 51 → 0 na rzecz kości słoniowej).
2. Nowy kolor = nowy token w `PrestigeDesign` + para w
   `TEXT_PAIRS`, jeśli niesie tekst.
3. Złoto jest akcentem, nie tłem dużych powierzchni (poza
   przyciskiem primary); róż niesie tekst drugorzędny.
4. Podgląd: `preview/prestige-ui-preview-1080x1920.png`
   (mockup rysowany programowo, generator obok).

## Poza ekranem gry (punkty 65–67)

- Grafiki sklepowe Prestige (punkt 65, `store-assets/`): ikona
  512×512, grafika promocyjna 1024×500 i 3 ramki 1080×1920
  w tokenach Prestige, serifowe tytuły, ornament
  hairline–romb–hairline; zastępują grafiki punktu 61 (stara
  paleta) — starych PNG nie zapisujemy.
- Ikona launchera (punkt 66): adaptive icon z wektorów
  (`res/drawable/ic_launcher_background.xml`,
  `ic_launcher_foreground.xml`, `ic_launcher_monochrome.xml`
  dla themed icons), `res/mipmap-anydpi-v26/ic_launcher*.xml`,
  manifest z `android:icon`/`roundIcon` i motywem
  `Theme.GraDlaPar.Prestige`.
- Splash (punkt 66): `res/values/themes.xml` (windowBackground,
  paski systemowe w tokenach) + `res/values-v31/themes.xml`
  (Android 12+ splash API), bez zależności; kolory zasobów
  w `res/values/colors.xml` odwzorowują tokeny 1:1.
- Audyt punktu 67: zero hardkodowanych kolorów w przygotowanym
  UI (GameScreen punktu 64 i MainActivity punktu 66) poza
  tokenami PrestigeDesign/GameTheme i `res/values/colors.xml`.
