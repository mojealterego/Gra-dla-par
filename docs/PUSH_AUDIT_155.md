# Audyt push do punktu 155 (30.12.2026)

Push w kolejności 1→155, bez punktu 39 i bez PNG punktu 61.
Punkty 135–137 scalone w punkt137, 138–139 w punkt140, 141–142
w punkt143, 144–145 w punkt146, 147–148 w punkt149, 150–151
w punkt152, 153–154 w punkt155 (interfejs eksportu/usunięcia konta
w aplikacji: podgląd/kopiowanie/udostępnianie JSON bez hasła
i tokenów, usunięcie po przepisaniu frazy USUŃ/DELETE, czyszczenie
lokalnej sesji i planu; zmiana hasła POST /auth/password
unieważniająca wszystkie sesje konta; dokumenty prawne 1.2;
integracja, README/CHANGELOG). Uwaga przy pushu punktu 149 (nadal
aktualna): skasować z repo `ui/AdPlaceholder.kt` i `ui/AdStrings.kt`
(backup tar nie niesie usunięć). Nic nie wylądowało na main
(HEAD 4322e92); zapis czeka na „zmienione” Andrzeja (GitHub App
Contents: write), repo https://github.com/mojealterego/Gra-dla-par.
Binaria (.onnx, PNG Prestige) osobnym kanałem, punkt 41 w kilku
commitach po katalogach. Testy: domena 586/586, serwer 124/124,
kompilacja Gradle BUILD SUCCESSFUL (debug i release Kotlin,
unit+androidTest compile, offline). Bez APK.
