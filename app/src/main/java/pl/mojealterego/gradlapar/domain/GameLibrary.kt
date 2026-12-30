package pl.mojealterego.gradlapar.domain

// Punkty 21+32 AAA: „Biblioteka gier" — katalog inspirowany strukturą raportu
// „Sto Gier Erotycznych Dla Par" (spektrum soft/spicy/odkrywanie, negocjowana
// intensywność, zgoda i komunikacja), ale z oryginalnymi nazwami i opisami:
// tytuły z raportu to produkty firm trzecich, więc nie kopiujemy ich treści.
// Filtr intensywności i czasu, losowanie deterministyczne z seeda, ulubione
// w obrębie sesji. Czysta logika, bez zmiany schematu v9.

enum class Intensity(val label: String, val level: Int) {
    SOFT("Soft • bliskość", 1),
    SPICY("Spicy • gra wstępna", 2),
    DISCOVERY("Odkrywanie • granice", 3)
}

data class LibraryGame(
    val id: String,
    val title: String,
    val description: String,
    val intensity: Intensity,
    val minutes: Int,
    val mechanic: String
)

object GameLibrary {
    val games: List<LibraryGame> = listOf(
        LibraryGame("wspomnienia","Wspomnienia we Dwoje","Karty wspomnień, fantazji i tu-i-teraz z zasadą głębokiego słuchania bez przerywania.",Intensity.SOFT,15,"karty rozmowy"),
        LibraryGame("hygge","Wieczór Hygge","Przytulne pytania przy herbacie i świecach; bez punktów, liczy się atmosfera.",Intensity.SOFT,20,"karty rozmowy"),
        LibraryGame("listy","Listy Miłosne","Krótkie liściki z dedukcją: zgadnij, co partner napisał o Was.",Intensity.SOFT,10,"dedukcja"),
        LibraryGame("duet-slow","Duet Słów","Kooperacyjne skojarzenia: naprowadzaj partnera jednym słowem.",Intensity.SOFT,15,"kooperacja"),
        LibraryGame("mgla","Mgła Miłości","Scenki z życia związku i wspólne decyzje o ich zakończeniu.",Intensity.SOFT,30,"scenariusze"),
        LibraryGame("pytanie-dnia","Pytanie Dnia","Jedno pytanie dziennie o związek, odpowiedzi porównujecie wieczorem.",Intensity.SOFT,5,"rytuał"),
        LibraryGame("wdziecznosc","Słoik Wdzięczności","Losujecie drobne gesty wdzięczności na cały tydzień.",Intensity.SOFT,5,"rytuał"),
        LibraryGame("randka-52","52 Randki","Pomysł na randkę na każdy tydzień roku, od spaceru po kolację w domu.",Intensity.SOFT,60,"planowanie"),
        LibraryGame("kupony","Kupony Czułości","Kupony na masaż, śniadanie do łóżka i inne drobne przyjemności.",Intensity.SOFT,10,"kupony"),
        LibraryGame("apteczka","Apteczka Romantyczna","Zestaw ratunkowy na gorszy dzień: herbata, koc i karta pocieszenia.",Intensity.SOFT,15,"rytuał"),
        LibraryGame("rozmawiaj-flirtuj","Rozmawiaj • Flirtuj • Wyzwij","Trzy talie o rosnącej intensywności; sami wybieracie tempo.",Intensity.SPICY,20,"trzy talie"),
        LibraryGame("prawda-wyzwanie","Prawda czy Wyzwanie","Klasyk w wersji dla dwojga, z prawem do pominięcia.",Intensity.SPICY,15,"karty"),
        LibraryGame("nigdy","Nigdy Przenigdy","Wyznania „było / nie było” i wspólne odkrycia.",Intensity.SPICY,15,"karty"),
        LibraryGame("kolo","Koło Namiętności","Losowanie pola koła i zadania na wieczór.",Intensity.SPICY,15,"koło"),
        LibraryGame("podroz","Podróż we Dwoje","Plansza 30 pól z kartami kategorii.",Intensity.SPICY,30,"plansza"),
        LibraryGame("chinczyk","Chińczyk dla Par","Wyścig pionków z kartami zadań na polach specjalnych.",Intensity.SPICY,30,"plansza"),
        LibraryGame("kosci","Kości Czułości","Kombinacja: czynność + miejsce uwagi + czas.",Intensity.SPICY,10,"kości"),
        LibraryGame("ruletka","Ruletka Wieczoru","Losowanie jednego zadania z puli ustalonej wspólnie.",Intensity.SPICY,10,"losowanie"),
        LibraryGame("czekolada","Czekoladowe Szepty","Słodkie zadania z degustacją i karmieniem się nawzajem.",Intensity.SPICY,15,"zmysły"),
        LibraryGame("masaz","Masażowe Szepty","Karty masażu z wyborem olejku i czasu.",Intensity.SPICY,20,"zmysły"),
        LibraryGame("butelka","Butelka dla Dwojga","Zakręć butelką — kogo wskaże, ten wybiera zadanie.",Intensity.SPICY,10,"losowanie"),
        LibraryGame("scrabble","Słowne Iskry","Układacie słowa związane z Waszym wieczorem; dłuższe słowo, dłuższy pocałunek.",Intensity.SPICY,20,"słowa"),
        LibraryGame("chemia","CHEMIA: Heat & Chain","Seria zadań podnosi HEAT i mnożnik chain.",Intensity.DISCOVERY,20,"seria"),
        LibraryGame("most","Most Zrozumienia","Talie Gottman, NVC i Naprawa.",Intensity.SOFT,20,"terapia-rozmowa"),
        LibraryGame("protokol","Architektura Intymności","Protokół czterech faz zbliżenia.",Intensity.DISCOVERY,45,"protokół"),
        LibraryGame("granice","Mapa Granic","Karty „tak / może / nie” do spokojnego ustalenia granic.",Intensity.DISCOVERY,20,"zgoda"),
        LibraryGame("role","Scenki i Role","Krótkie scenki z rolami ustalonymi i safeword.",Intensity.DISCOVERY,25,"roleplay"),
        LibraryGame("zmysly","Pięć Zmysłów","Zadania na wzrok, słuch, dotyk, smak i zapach, z opaską na oczy.",Intensity.DISCOVERY,20,"zmysły"),
        LibraryGame("siedem","Siedem Pragnień","Każde z Was wybiera siedem pragnień; wspólne trafiają do planu.",Intensity.DISCOVERY,20,"planowanie"),
        LibraryGame("aksamitna","Aksamitna Sieć dla Dwojga","Kooperacyjne splatanie sieci węzłów z Wieżą Szeptów.",Intensity.SOFT,25,"kooperacja"),
        LibraryGame("poker","Poker dla Par i Grup","Hold'em 2–8 i poker dobierany dla pary; stawki symboliczne w sercach, offline i online.",Intensity.SPICY,30,"karty klasyczne"),
        LibraryGame("oczko","Oczko / Blackjack","2–8 graczy przeciw krupierowi-botowi; blackjack płaci 3:2 w sercach.",Intensity.SOFT,15,"karty klasyczne"),
        LibraryGame("wojna","Wojna Karciana","Bitwy i wojny remisowe dla pary i grupy 2–8, bez stawek.",Intensity.SOFT,15,"karty klasyczne"),
        LibraryGame("makao","Makao","Dokładanie kolorem/figurą i karty funkcyjne 2/3/4/W/A, 2–8 graczy.",Intensity.SOFT,20,"karty klasyczne"),
        LibraryGame("remik","Remik Uproszczony","Meldunki trójek i sekwencji, punktacja rundy, 2–6 graczy.",Intensity.SOFT,30,"karty klasyczne"),
        // Punkt 56: gry z punktów 42/49/50/52 dopisane do Biblioteki (kompletność).
        LibraryGame("royal-ekipa","Royal Truth: Ekipa","Prawda/Wyzwanie dla ekipy 3–8 graczy, przejęcie x2 i ranking; pominięcie bez kary.",Intensity.SPICY,25,"imprezowa"),
        LibraryGame("filtr-granic","Filtr Mapy Granic","Wspólna mapa komfortu filtruje katalog kart; STOP zawsze wygrywa.",Intensity.DISCOVERY,10,"zgoda"),
        LibraryGame("dziennik-wdziecznosci","Dziennik Wdzięczności","Jeden wpis dziennie na osobę i seria wspólnych wieczorów.",Intensity.SOFT,5,"rytuał"),
        LibraryGame("wieczor-15","Wieczór w 15 Minut","Trzy kroki 3+7+5: wdzięczność, karta klimatu i karta zmysłu.",Intensity.SOFT,15,"plan wieczoru"),
        // Punkt 103: klasyki dopisane jako pełne gry.
        LibraryGame("kalambury","Kalambury dla Par i Grup","Hasła pokazywane bez słów, czas rundy, serca za odgadnięcie.",Intensity.SOFT,20,"imprezowa"),
        LibraryGame("quiz-par","Quiz dla Par","Oboje odpowiadacie A/B; wynik to procent zgodności.",Intensity.SOFT,10,"quiz"),
        LibraryGame("co-wolisz","Co Wolisz?","Wybory A/B i rozmowa o powodach; zgodność liczona.",Intensity.SOFT,10,"quiz"),
        // Punkt 112: gry z PDF-ów (Sto Gier + Rynek), oryginalne nazwy.
        LibraryGame("pdf-kampania-sekretow","Kampania Sekretów","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-weekend-we-dwoje","Weekend we Dwoje 48h","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-role-negocjowane","Role Negocjowane","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-miekka-zgoda","Miękka Zgoda","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-talia-rol","Talia Ról","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-scenariusze-rekwizyty","Scenariusze z Rekwizytami","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-siedem-pokus","Siedem Pokus","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-swiateczne-combo","Świąteczne Combo","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-wieza-zrecznosci","Wieża Zręczności","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-usiadz-karty","Usiądź! Karty Humoru","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-talie-inspiracji","Talie Inspiracji","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-zwiaz-wyscig","Zwiąż Mnie: Wyścig Kart","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-plansza-uslug","Plansza Usług","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-kostki-negocjowane","Kostki Negocjowane","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-saper-skarbow","Saper Skarbów","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-arkana-kontrakcji","Arkana Kontrakcji","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-kombinacje-scenariuszy","Kombinacje Scenariuszy","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-ekonomia-wyzwan","Ekonomia Wyzwań","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-plansza-wieczoru","Plansza Wieczoru","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-list-dedukcji","List Dedukcji","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-duet-slow-siatka","Duet Słów: Siatka","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-sceny-zwiazku","Sceny Związku","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-synchronizacja-dwojga","Synchronizacja Dwojga","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-farma-we-dwoje","Farma we Dwoje","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-pytanie-codziennie","Pytanie Codziennie","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-jezyki-milosci","Języki Miłości: Zadania","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-podwojna-zgoda","Podwójna Zgoda","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-wyzwanie-asynchroniczne","Wyzwanie Asynchroniczne","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-miejsca-randek","Miejsca Randek","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-piec-minut","5 Minut Dziennie","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-prywatna-os","Prywatna Oś Czasu","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-atlas-bliskosci","Atlas Bliskości","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-trening-umiejetnosci","Trening Jednej Umiejętności","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-mapa-skarbow","Mapa Skarbów Czułości","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-splot-rownwagi","Splot Równowagi","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-bitwa-kart","Bitwa Kart","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-zbieraj-wisienki","Zbieraj Wisienki","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-gra-21","Gra 21","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-wyznania","Wyznania","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-karty-z-zadaniem","Karty z Zadaniem","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-wybuchowe-serca","Wybuchowe Serca","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-absurd-sedzia","Absurd dla Par","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-zgadnij-partnera","Zgadnij Partnera","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-trudne-pytania","Trudne Pytania","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-pogarszaj-sytuacje","Pogarszaj Sytuacje","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-lyk-herbaty","Łyk Herbaty, Jeśli…","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-slodkie-zetony","Słodkie Żetony","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-szachy-dla-par","Szachy dla Par","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-klub-zarzadzanie","Klub: Zarządzanie","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-pojedynek-czasu","Pojedynek Czasu","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-loch-przygod","Loch Przygód","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-opowiesc-rpg","Opowieść RPG","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-symulator-zycia","Symulator Życia we Dwoje","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-klocki-wiezy","Klocki Wieży","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-randka-symulator","Symulator Randki","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-ukryte-detale","Ukryte Detale","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-glebokie-pytania","Głębokie Pytania","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-quiz-wiedzy","Quiz Wiedzy o Bliskości","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-generator-pomyslow","Generator Pomysłów","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-czas-dla-siebie","Czas dla Siebie","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SOFT,20,"pdf-112"),
        LibraryGame("pdf-ryzyko-nagroda","Ryzyko i Nagroda","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-inkluzywne-talie","Talie dla Każdej Pary","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-atlas-pozycji","Atlas Pozycji Przytulenia","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-zamkniete-drzwi","Za Zamkniętymi Drzwiami","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-flirt-karty","Flirt: Karty","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-ty-i-ja","Ty i Ja","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-uwodzenie","Uwodzenie: Talia","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-gierki-malzenskie","Gierki Małżeńskie po Polsku","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("pdf-ceremonia-ai","Ceremonia AI i Gadżetów","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.DISCOVERY,20,"pdf-112"),
        LibraryGame("pdf-sceny-wyobrazni","Sceny Wyobraźni VR","Mechanika z PDF-ów Andrzeja jako pełna gra: tury, serca, pominięcie bez kary.",Intensity.SPICY,20,"pdf-112"),
        LibraryGame("dwie-prawdy","Dwie Prawdy, Jedno Kłamstwo","Trzy zdania, jedno fałszywe — zgadnij które.",Intensity.SPICY,15,"dedukcja")
    )

    // Negocjowana rozgrywka: para ustala maksymalną intensywność i czas.
    fun filter(maxIntensity: Intensity, maxMinutes: Int): List<LibraryGame> =
        games.filter { it.intensity.level <= maxIntensity.level && it.minutes <= maxMinutes }

    fun pick(seed: Long, maxIntensity: Intensity, maxMinutes: Int, excludedIds: Set<String> = emptySet()): LibraryGame? {
        val pool = filter(maxIntensity, maxMinutes).filter { it.id !in excludedIds }
        if (pool.isEmpty()) return null
        val index = ((seed % pool.size) + pool.size) % pool.size
        return pool[index.toInt()]
    }
}

data class LibrarySession(
    val maxIntensity: Intensity = Intensity.SOFT,
    val maxMinutes: Int = 30,
    val currentId: String? = null,
    val seenIds: Set<String> = emptySet(),
    val favoriteIds: Set<String> = emptySet(),
    val draws: Int = 0
) {
    val available: List<LibraryGame> get() = GameLibrary.filter(maxIntensity, maxMinutes)
    val current: LibraryGame? get() = GameLibrary.games.firstOrNull { it.id == currentId }
    val favorites: List<LibraryGame> get() = GameLibrary.games.filter { it.id in favoriteIds }

    fun withIntensity(value: Intensity): LibrarySession = copy(maxIntensity = value, currentId = null)
    fun withMinutes(value: Int): LibrarySession = copy(maxMinutes = value.coerceIn(5, 120), currentId = null)

    // Losowanie bez powtórek, aż pula się wyczerpie; potem zaczyna od nowa.
    fun draw(seed: Long): LibrarySession {
        val game = GameLibrary.pick(seed, maxIntensity, maxMinutes, seenIds)
            ?: GameLibrary.pick(seed, maxIntensity, maxMinutes)
            ?: return copy(currentId = null)
        val seen = if (game.id in seenIds) setOf(game.id) else seenIds + game.id
        return copy(currentId = game.id, seenIds = seen, draws = draws + 1)
    }

    fun toggleFavorite(id: String): LibrarySession =
        copy(favoriteIds = if (id in favoriteIds) favoriteIds - id else favoriteIds + id)

    fun reset(): LibrarySession = LibrarySession(maxIntensity, maxMinutes)
}
