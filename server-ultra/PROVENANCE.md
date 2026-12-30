# Pochodzenie kopii server-ultra/ (punkt 41)

- Źródło: repozytorium `mojealterego/Server`, gałąź `main`,
  HEAD `89f45accaf5cebdb2beec912690e699a23984ed2` (2026-12-23).
- Data kopii: 2026-12-24.
- Decyzja Andrzeja (2026-12-24): repozytorium Server zostaje bez zmian;
  jego zawartość jest kopiowana do projektu Gra-dla-par jako `server-ultra/`
  i dalej rozwijana w tym projekcie. Punkt 39 (pliki zapisywane do repo
  Server) został wycofany — nic nie zapisano do mojealterego/Server.
- Drzewo źródła: 372 pliki, 3 112 691 bajtów (tests 128, docs 73,
  atlas 63, reports 29, tools 26, vps 16, termux 14, catalog 7,
  examples 5, cloud 3, samples 1, scripts 1, pliki w korzeniu 6).
- Skopiowano i zweryfikowano: 372/372 plików, 3 112 691 bajtów
  (34 w pierwszej próbie, +28 we wznowieniu, +310 w delikatnym
  wznowieniu sekwencyjnym 2026-12-24); dla każdego pliku git blob
  SHA-1 kopii jest zgodny z SHA ze źródła (372/372, zweryfikowane
  niezależnie po zakończeniu), a sha256 zapisano w `MANIFEST.md`.
- Historia wstrzymań: HTTP 429 (limit zapytań GitHub API) przerwało
  kopiowanie dwukrotnie; zgodnie z zasadą twardego stopu przy 429
  nie ponawiano innymi kanałami, a treści nie zgadywano. Delikatne
  wznowienie (1 wątek, pauzy, pomijanie zweryfikowanych) dokończyło
  kopię bez kolejnego 429.
- Pominięte celowo: brak. W drzewie źródła nie ma plików o nazwach
  wskazujących na sekrety (.env, *.pem, *.key, credentials itp.).
  Jeden plik binarny `samples/xor-neural.onnx` (1993 B) skopiowano
  binarnie i zweryfikowano SHA jak pozostałe.
- Licencja: w repozytorium źródłowym brak pliku LICENSE. Kopia jest
  wewnętrzną kopią projektu tego samego właściciela; przed ewentualną
  publikacją zewnętrzną należy dodać licencję/wyjaśnić prawa.
- Skopiowanego kodu nie uruchamiano, nie budowano ani nie testowano.
