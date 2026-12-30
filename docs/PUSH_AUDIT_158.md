# Audyt push do punktu 158 (30.12.2026)

Push w kolejności 1→158, bez punktu 39 i bez PNG punktu 61.
Punkty 135–137 scalone w punkt137, 138–139 w punkt140, 141–142
w punkt143, 144–145 w punkt146, 147–148 w punkt149, 150–151
w punkt152, 153–154 w punkt155, 156–157 w punkt158 (zarządzanie
sesjami konta: lista aktywnych sesji tylko z datami, unieważnianie
pojedynczej albo wszystkich pozostałych; zmiana adresu e-mail
z obecnym hasłem unieważniająca wszystkie sesje, bez maila
potwierdzającego — brak dostawcy poczty; dokumenty prawne 1.3;
integracja, README/CHANGELOG). Uwaga przy pushu punktu 149 (nadal
aktualna): skasować z repo `ui/AdPlaceholder.kt` i `ui/AdStrings.kt`
(backup tar nie niesie usunięć). Nic nie wylądowało na main
(HEAD 4322e92); zapis czeka na „zmienione” Andrzeja (GitHub App
Contents: write), repo https://github.com/mojealterego/Gra-dla-par.
Binaria (.onnx, PNG Prestige) osobnym kanałem, punkt 41 w kilku
commitach po katalogach. Testy: domena 593/593, serwer 131/131,
kompilacja Gradle BUILD SUCCESSFUL (debug i release Kotlin,
unit+androidTest compile, offline). Bez APK.
