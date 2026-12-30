# Materiały sklepowe — brief (do wykonania)

Stan: brief z punktu 12 AAA; grafiki WYKONANE w punkcie 65 AAA
w systemie Prestige (2026-12-24, lokalnie, oczekują na zapis na
main): store-assets/icon-512.png (512×512 RGBA),
feature-graphic-1024x500.png (1024×500),
screenshot-frame-1/2/3-1080x1920.png (1080×1920, makiety paneli
z hasłami PL — do podmiany prawdziwymi zrzutami po buildzie).
Generator: store-assets/generate_store_assets_prestige.py (PIL,
tokeny Prestige: śliwkowa czerń #0D0614, złoto #E3C27A, róż
perłowy #F0B4C0, kość słoniowa #F7EFE3, serifowe tytuły, ornament
hairline–romb–hairline). Wymiary zweryfikowane, grafiki obejrzane
wizualnie i poprawione. Grafiki punktu 61 (stara paleta) są
ZASTĄPIONE przez punkt 65 — nie zapisujemy ich na main.
Rozmiary zgodne z wymaganiami Google Play na dzień przygotowania —
przed publikacją zweryfikować aktualne wytyczne sklepu.

## Ikona aplikacji
- 512×512 px, PNG 32-bit z alfą, bez zaokrąglonych rogów (sklep maskuje sam).
- Motyw: dwa serca w złotym pierścieniu na śliwkowej czerni Prestige (#0D0614, złoto #E3C27A, róż #F0B4C0).
- Czytelna w 48×48 px: jeden mocny kształt, bez drobnego tekstu.
- Ikona adaptacyjna Androida wykonana w punkcie 66 (wektory foreground/background/monochrome, strefa bezpieczna, splash Prestige).

## Grafika promocyjna (feature graphic)
- 1024×500 px, PNG/JPG bez alfą.
- Tytuł „Podróż we Dwoje / Gra dla Par", podtytuł „Gry na wspólny wieczór. Offline."
  + plakietka „144 karty • 22 gry" (wykonane, punkt 65; 18+ w overline).
- Bez zrzutów interfejsu w grafice; bez obietnic medycznych; oznaczenie 18+ poza grafiką.

## Zrzuty ekranu (telefon, min. 2, zalecane 6–8)
- Proporcje 9:16 lub 16:9, min. 1080 px dłuższy bok, PNG/JPG.
- Kadry w kolejności: 1) menu wyboru gry, 2) plansza Journey z kartą,
  3) Koło Namiętności, 4) plansza Chińczyka, 5) plan wieczoru i osiągnięcia,
  6) ekran finału z nagrodą główną.
- Dane na zrzutach: fikcyjne imiona (np. „Ona"/„On"), brak prawdziwych danych.
- Hasła PL na ramkach (wykonane, punkt 65): „22 gry na wspólny wieczór",
  „144 karty PL i EN", „100% offline / Bez konta i reklam".

## Teksty
- Nazwa, opisy i słowa kluczowe: docs/STORE_LISTING.md.
- Polityka prywatności (URL wymagany przez sklep): docs/PRIVACY.md — opublikować
  pod publicznym adresem przed zgłoszeniem aplikacji.
