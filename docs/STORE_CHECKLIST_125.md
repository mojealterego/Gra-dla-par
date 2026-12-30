# Checklisty sklepowe gotowe do kliknięcia — punkt 125 (27.12.2026)

> **Aktualizacja punktu 151 (29.12.2026) — dokument historyczny.**
> Poniższy zapis opisuje stan z daty w nagłówku i jest zastąpiony:
> prawdziwy klient Google Play Billing (141) i weryfikator Play
> Developer API (142), prawdziwy klient AdMob + UMP (144) i walidacja
> ADMOB_* na serwerze (145), usunięty placeholder reklam (147),
> audyt atrap fail-closed (150). Bez kont właściciela (Play Console,
> AdMob, Oracle/Render, klucze LLM, dostawca 18+, moderacja, TURN,
> Postgres) funkcje nadal są wyłączone/uczciwie oznaczone — mock
> tylko w debug/dev. Bieżący stan: README.md, docs/PUNKTY150-152.md.

Kolejność klikania dla Andrzeja. Nic tu nie jest wykonane — konta,
płatności i klucze zakłada/wprowadza wyłącznie Andrzej. Stan kodu:
klient Play Billing (141), weryfikator Play (142) i klient AdMob/UMP
(144) są w kodzie, ale konta Play Console/AdMob i backend wymagają
założenia przez właściciela (hosting
(Oracle Always Free + Render Free, ten sam SESSION_SECRET).

## A. Google Play Console (konto dewelopera)
- [ ] Konto Play Console (jednorazowa opłata rejestracyjna Google) —
      zweryfikować tożsamość i dane płatności.
- [ ] Utworzyć aplikację: nazwa „Gra dla Par", język domyślny polski,
      typ: gra, bezpłatna.
- [ ] Karta sklepowa PL: docs/STORE_LISTING_125.md (nazwa, krótki i
      pełny opis); dodać tłumaczenie EN z tego samego pliku.
- [ ] Grafiki: docs/store-assets/icon-512.png,
      feature-graphic-1024x500-pl.png / -en.png, ramki
      screenshot-frame-1..4-1080x1920-pl.png / -en.png — **ramki to
      makiety; przed publikacją podmienić prawdziwymi zrzutami
      z urządzenia** (fikcyjne imiona Ona/On, bez prawdziwych danych).
- [ ] Kwestionariusz klasyfikacji treści (IARC): treści seksualne/
      intymne, 18+, brak nagości, czat użytkowników i funkcje online
      dopiero po ich uruchomieniu — odpowiadać zgodnie ze stanem
      wydawanej wersji, nie planem.
- [ ] Grupa docelowa: wyłącznie dorośli 18+; deklaracja „nie dla dzieci".
- [ ] Data safety: wg docs/PRIVACY_POLICY_PL_EN.md; wersja offline =
      brak zbierania danych; po online zaktualizować (konto, czat,
      przybliżona lokalizacja THE DATING GAME, retencja zgłoszeń 90 dni).
- [ ] Polityka prywatności: opublikować docs/PRIVACY_POLICY_PL_EN.md
      pod publicznym URL i wkleić adres w Console.
- [ ] Warunki: docs/TERMS_PL_EN.md pod publicznym URL (opcjonalnie).
- [ ] Podpisywanie: własny klucz uploadu (keystore) — wygenerować
      i zachować poza repo; włączyć Play App Signing.
- [ ] Ścieżka testów zamkniętych: AAB z kompletnego buildu produkcyjnego
      (nie testowy APK), testerzy, feedback, potem produkcja etapami.
- [ ] Deklaracje: zakupy w aplikacji i reklamy zaznaczyć **dopiero**
      po wdrożeniu B i C poniżej.

## B. Google Play Billing (plany Free/Basic/Pro/Ultra/Max)
- [ ] W Console: Monetyzacja → Produkty → Subskrypcje; utworzyć
      produkty basic/pro/ultra/max z cenami proponowanymi
      9,99 / 19,99 / 34,99 / 54,99 zł mies. (roczne 79,99 / 159,99 /
      279,99 / 439,99 zł) — ceny ostateczne ustala Andrzej.
- [ ] Okres próbny / oferty wstępne: decyzja Andrzeja (nie obiecywać
      w karcie przed ustawieniem).
- [ ] Konto testowe licencji (license testers) do zakupów testowych.
- [ ] Po stronie kodu (osobny punkt): Play Billing Library, weryfikacja
      zakupu na backendzie (Play Developer API + konto usługi),
      RTDN (powiadomienia o odnowieniach/zwrotach), przywracanie zakupów.
      Dziś: prawdziwy klient Play + weryfikator serwera; bez Play Console
zakup niedostępny, tokeny MOCK- odrzucane w produkcji, mock tylko debug.
- [ ] Po wdrożeniu: zaktualizować kartę sklepową (deklaracja zakupów)
      i Data safety.

## C. AdMob (reklamy Free/Basic; od Pro bez reklam)
- [ ] Konto AdMob powiązane z Play Console; utworzyć aplikację
      i jednostki: baner + rewarded (limit dzienny wg polityki w kodzie).
- [ ] Zgoda RODO: UMP/CMP Google (formularz zgody UE) — ekran zgody
      w aplikacji już jest (AdConsentCard), podpiąć do UMP.
- [ ] app-ads.txt na domenie dewelopera; identyfikator aplikacji
      AdMob do manifestu (osobny punkt w kodzie, klucze nie do repo).
- [ ] Treści reklam: ograniczyć kategorie wrażliwe, wiek 18+;
      reklamy nigdy w THE DATING GAME / czacie.
- [ ] Po wdrożeniu: deklaracja „zawiera reklamy" w Console + Data safety
      (identyfikator reklamowy).

## D. Backend i online (przed reklamowaniem online)
- [ ] Oracle Always Free (primary) + Render Free (fallback): ten sam
      SESSION_SECRET (min. 32 znaki) w env obu węzłów, adresy wpisać
      w aplikacji; health-check obu węzłów.
- [ ] PostgreSQL (DATABASE_URL) albo świadoma decyzja o pamięci;
      kopie zapasowe bazy.
- [ ] Weryfikacja 18+ u dostawcy (adapter gotowy, fail-closed bez niej)
      i moderacja: konto moderatora, kolejka zgłoszeń, retencja 90 dni.
- [ ] DPIA THE DATING GAME (docs/DPIA_THE_DATING_GAME.md) przed startem.
- [ ] Klucze LLM (Groq/OpenRouter) tylko w env backendu, nigdy w appce.
- [ ] TURN dla WebRTC (TURN_URL/USERNAME/CREDENTIAL w env), test kamery
      na urządzeniach, zgoda obu stron.

## E. Przed kliknięciem „Opublikuj"
- [ ] Kompletny build produkcyjny AAB podpisany własnym kluczem,
      versionCode podbity, R8 + shrinkResources, baseline profile
      zweryfikowany w artefakcie.
- [ ] Testy: jednostkowe domeny, serwera (node), instrumented UI
      na urządzeniu, TalkBack, reduced-motion, offline/online failover.
- [ ] Zrzuty ekranu z urządzenia zamiast makiet; grafiki zgodne
      z aktualnymi wytycznymi Play (wymiary zweryfikować w dniu wysyłki).
- [ ] Karta sklepowa bez obietnic funkcji niewdrożonych (online,
      billing, reklamy) — jak w docs/STORE_LISTING_125.md.
