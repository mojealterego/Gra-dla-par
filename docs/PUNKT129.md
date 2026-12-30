# Punkt 129 — audyt aplikacyjny z naprawami (27.12.2026)

Zakres: kopia build126 w `gra-dla-par-build127`, część aplikacyjna.
Bez Gradle (kompilację robi koordynator), bez APK, nic na main.
Niezmienione: schema v9, id kart, nagrody, nazwy Gra dla Par /
THE DATING GAME, plany i ceny. Uwaga: w tym samym drzewie równolegle
zmieniał się `server/` (inny punkt) — nie jest częścią punktu 129.

## 1. Dostępność (contentDescription, cele ≥48 dp, TalkBack)

Było dobrze: przyciski/chipy ≥48 dp (268× heightIn 48 w GameScreen),
pionki Ludo z minimumInteractiveComponentSize, przełączniki i slidery
z opisami, kontrast tokenów AA w testach.

Naprawione:
- GameScreen miał 0 `heading()` i 0 `liveRegion` (audyt 124 liczył
  je tylko w Plans/Ad). Teraz: tytuły 45 paneli przez wspólny
  PanelTitle z heading(), nagłówki onboardingu/planów/BLE/wideo;
  liveRegion Polite na statusie gry, wyniku koła, kostce, zwycięstwie,
  fazie wideo i stanie BLE.
- ChoiceRow nie zgłaszał stanu wyboru — dodane semantics selected.
- Slidery (gadżet demo, promień) mają stateDescription z wartością.
- Plansze Journey (30 pól) i Ludo (121 komórek) dawały kilkadziesiąt
  przystanków TalkBack — siatka jest teraz dekoracją, zostaje jedno
  podsumowanie pozycji; ruchome pionki nadal przyciskami ≥48 dp.
- Kostka i koło animowały się mimo reduced-motion — naprawione
  (ProtocolRhythm celowo dalej działa jako prowadnica oddechu).
- Splash: klikalne tło + karta flip + przycisk „Wejdź" = trzy
  nakładające się cele o tej samej akcji. Wejście tylko przyciskiem
  (≥48 dp) i auto-zamknięciem; karta monogramu ma własny opis
  (wcześniej opis splash „dotknij Wejdź") i literę G zamiast A
  (pozostałość po odrzuconej nazwie Aurelia Royale).
- Duplikaty TalkBack: karty planów, LockedFeatureCard i baner
  reklamowy nie czytają treści dwa razy.
- Token sesji online maskowany (PasswordVisualTransformation),
  adresy serwera z klawiaturą URI.
- Panel BLE: STOP był wyłączony bez połączenia wbrew opisowi
  „STOP działa zawsze" — teraz zawsze aktywny (stopLocal bezpieczny
  bez połączenia); stan pokazywany PL/EN zamiast nazwy enuma.

Zostaje: weryfikacja na urządzeniu (TalkBack, czcionka 1.3×/2.0×,
mały ekran), dekoracyjne numery pól plansz 6–9 sp (treść w
podsumowaniu), ProtocolRhythm przy reduced-motion do potwierdzenia.

## 2. Kompletność PL/EN

Było dobrze: GameStrings 645 kluczy × PL/EN bez braków (po punkcie
129: 651), liczby zgodne PL/EN, EN bez polskich diakrytyków poza
nazwą języka.

Naprawione:
- Literały w UI: „do X min" (polskie w EN), „Gracz 3..8", „Reset",
  „Double x2" — nowe klucze PanelText T577–T582.
- Figury kart do gry: EN pokazywało polskie W/D — teraz J/Q/K
  (PlayingCard.label(english)), pełna nazwa dla TalkBack
  („jack of spades"), kategorie pokera PL/EN, ostatnia akcja
  Makao/Remika tłumaczona szablonami.
- Status gry EN: „Pole specjalne. <tytuł>" nie był tłumaczony,
  a tytuł karty po „Pole N." zostawał po polsku — naprawione
  (tytuł własnej karty użytkownika bez zmian).
- Cena planów: EN pokazywało „9,99 PLN" (format PL) — teraz
  PlanStrings.priceText wg języka (PL przecinek, EN kropka).
- Zgoda reklamowa twierdziła „gra darmowa dzięki reklamom" przy
  nieaktywnych reklamach — tekst mówi wprost, że reklamy nie są
  jeszcze aktywne; AdStrings wydzielone do osobnego pliku (testy).

## 3. Jakość i balans talii

Pomiar: 3816 par BiCard (PDF 3360, klasyki 456), katalog 216,
talie panelowe. Długości kart PDF PL: min 62 / mediana 122 / max 244
znaków; katalog 29–106. Balans: katalog 36/kategorię, nastroje
ROMANTIC/PLAYFUL/SPICY po 48, MIXED 72; biblioteka SOFT 42 /
SPICY 51 / DISCOVERY 20; gry PDF intensywność 1/2/3 = 21/36/13.

Naprawione:
- Katalog: teksty niespodzianek powtórzone 2–3× (s4=s11=s21,
  s6=s12=s22, s8=s23, s13=s24) — unikalne teksty PL/EN przy tym
  samym efekcie i nagrodzie; EN t36=s33 rozdzielone.
- „Randka tygodnia": 3 z 12 pomysłów identyczne z kuponami 52 randek
  — zastąpione nowymi pomysłami PL/EN.
- PdfCards123: 10 par near-dubletów (Jaccard ≥0,85, szablon
  „wersja druga" różniący się jednym słowem) przepisanych na odrębne
  zadania PL/EN. Po naprawie: 0 par ≥0,85 w PdfCards123; w całej
  domenie 38 par ≥0,75 (było 48) — reszta to celowe szablony
  (stem „Co wolisz?", prefiksy kalamburów/Nigdy Przenigdy).
- EN z diakrytykami tylko celowo: kwoty w zł i gra słowna
  „małżeństwo".

Pilnują tego testy Audit129Test (unikalność tekstów katalogu PL/EN,
brak dubletów między taliami, długości, balans, efekty bez zmian).

## 4. Onboarding i szata Prestige

- Onboarding: osobna deklaracja 18+ (przełącznik w kroku zgody,
  kodek v2 z odczytem v1). Wcześniej rewardedUnlock traktował
  zgodę/completed jako potwierdzenie 18+ — teraz liczy się tylko
  deklaracja. Przejście dalej z kroku zgody wymaga zgody i 18+;
  pominięcie onboardingu nadal możliwe (decyzja o blokadzie
  pominięcia należy do Andrzeja, jak w audycie 124).
- Tokeny: nowe TYPE_BODY_LARGE_SP (16) i TYPE_BODY_MEDIUM_SP (14);
  251 literałów fontSize 11–16 sp w GameScreen oraz fonty BLE/wideo
  zamienione na tokeny PrestigeDesign (zostają rozmiary display
  i dekoracyjne numery pól plansz). Panel BLE: promień/padding/
  hairline z tokenów zamiast hard-coded 16 dp. Zero hard-coded
  kolorów w UI (jak wcześniej); colors.xml uzupełnione o brakujące
  tokeny (23 kolory, wartości 1:1 z PrestigeDesign).

## 5. Dokumentacja sklepowa

docs/STORE_LISTING_129.md zastępuje STORE_LISTING_125.md:
tytuł do limitu Play 30 znaków (było 33/31), krótki opis 66/64,
pełny opis ~1,7 tys. znaków PL/EN; subskrypcje i reklamy oznaczone
jako nieaktywne także w treści opisu; „dane na telefonie"
doprecyzowane do gry offline; kompletna lista uprawnień z manifestu
(w tym MODIFY_AUDIO_SETTINGS i ACCESS_FINE_LOCATION maxSdk 30);
deklaracja 18+ opisana uczciwie (nie formalna weryfikacja);
makiety zrzutów oznaczone do podmiany. ACCESSIBILITY.md zaktualizowane.

## Testy

- Domena + stringi (kotlinc + JUnit, ~/workspace/tools/gra-test):
  baza build127 przed naprawami 492/492, po naprawach **511/511**
  (62 klasy; +19: Audit129Test 13, PlanStrings129Test 4,
  OnboardingTest +2; zaktualizowane oczekiwanie statusu EN
  i bramki onboardingu).
- Frontend UI bez Gradle: kotlinc przeciw android.jar + AAR-om
  z cache Gradle — 98 błędów brakujących zależności
  (androidx.activity/lifecycle, WebRTC), identycznie jak build126
  tą samą metodą, bez nowych błędów z edycji 129. WebRtcCallPanel
  poza tą kompilacją (brak org.webrtc w cache) — edycje to te same
  wzorce semantics/tokenów co w sprawdzonych plikach.
- androidTest: zaktualizowany opis splash w GameScreenUiTest,
  nieuruchomiony (brak urządzenia/emulatora).
- Gradle/APK: nie uruchamiano (koordynator).

## Zostaje

- Kompilacja Gradle + testy instrumented na urządzeniu (TalkBack,
  czcionka, kamera, BLE) — koordynator/Andrzej.
- Decyzja: czy pominięcie onboardingu ma blokować grę 18+
  (obecnie pominięcie omija deklarację, jak wcześniej zgodę).
- 38 par near-dubletów talii ≥0,75 (szablony celowe) — ewentualne
  dalsze różnicowanie treści to osobny punkt redakcyjny.
- README ma nieaktualne liczby (np. 12 osiągnięć; jest 29) —
  poza zakresem listingu, do odświeżenia przy integracji.
