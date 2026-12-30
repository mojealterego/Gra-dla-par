# Punkty 98–105 — korekta nazwy, brakujące gry, luki AAA (26.12.2026)

> **Aktualizacja punktu 151 (29.12.2026) — dokument historyczny.**
> Poniższy zapis opisuje stan z daty w nagłówku i jest zastąpiony:
> prawdziwy klient Google Play Billing (141) i weryfikator Play
> Developer API (142), prawdziwy klient AdMob + UMP (144) i walidacja
> ADMOB_* na serwerze (145), usunięty placeholder reklam (147),
> audyt atrap fail-closed (150). Bez kont właściciela (Play Console,
> AdMob, Oracle/Render, klucze LLM, dostawca 18+, moderacja, TURN,
> Postgres) funkcje nadal są wyłączone/uczciwie oznaczone — mock
> tylko w debug/dev. Bieżący stan: README.md, docs/PUNKTY150-152.md.

## 98 Nazwa
AURELIA ROYALE usunięta z UI, splashu i stringów PL/EN; wraca **Gra dla Par**.
Gra nazywa się **THE DATING GAME** i tak jest wszędzie (nagłówek panelu
„◆ THE DATING GAME"). Decyzja: **CÉLESTE zostaje wyłącznie jako imię
concierge'a wewnątrz The Dating Game** — nie jest marką aplikacji.
Szata premium Prestige bez zmian.

## 99 Audyt gier
`punkt99/docs/AUDYT_GIER.md`: Ultimate 9/9 pełnych gier; 13 pozycji
Biblioteki było tylko opisem; klasyków (kalambury, quiz par, co wolisz,
dwie prawdy) brakowało w ogóle.

## 100–103 Brakujące gry (pełne: domena + UI Prestige + testy + rejestr)
Prawda czy Wyzwanie, Butelka, Kalambury, Quiz dla Par, Co Wolisz?,
Dwie Prawdy Jedno Kłamstwo, Słowne Iskry + 13 talii Biblioteki.
Offline para + grupa pass-and-play, karty PL/EN, pominięcie bez kary.
Biblioteka 39 → 43, rejestr online 22 → 30.

## 104 AAA — domknięte lokalnie za 0 zł
- Pełna grywalność każdej pozycji Biblioteki (test kompletności).
- Nazwa zgodna z korektą Andrzeja; podgląd premium bez Aurelia Royale.
- Testy Kotlin uruchomione (domena + stringi), build release R8, APK
  podpisany tym samym kluczem testowym co 1–80/1–87/1–97.

## 104 AAA — NIE domknięte, wymaga Andrzeja/kont/urządzenia (nie udajemy AAA)
1. Push na main — czeka na „zmienione" (GitHub App Contents: write).
2. Konta Oracle Always Free + Render Free (zakłada Andrzej) — dopiero wtedy
   online działa z telefonu; pakiety z punktu 97 aktualne.
3. Klucze LLM (Groq/OpenRouter) w env backendu; repo Knowledge-projects
   nadal niedostępne (404) — katalog modeli do podmiany po wyborze repo.
4. AdMob + Play Console + prawdziwy Google Play Billing (teraz placeholder/mock).
5. WebRTC/TURN (kamera), BLE gadżetów, formalna weryfikacja 18+,
   moderacja ludzka, DPIA przed THE DATING GAME na żywo i losowym parowaniem.
6. Testy na urządzeniu/TalkBack, prawdziwe screenshoty sklepowe, podpis
   release własnym kluczem sklepowym (teraz klucz testowy).
7. Autorytatywny stan gier online na serwerze (teraz relay zdarzeń,
   pokoje w pamięci węzła, failover bez synchronizacji stanu).

## 105 Integracja
APK 1–105 (versionCode 105), schema v9/id kart/nagrody bez zmian, plany
Free/Basic/Pro/Ultra/Max, routing LLM i failover Oracle+Render zachowane.
Oryginał Server bez zmian, zapisu na main nie ponawiano, nic nie kupiono.
