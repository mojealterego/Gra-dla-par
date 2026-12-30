package pl.mojealterego.gradlapar.domain

// Punkt 19 AAA: „Royal Truth dla Dwojga" — adaptacja Royal Truth Local
// z Ultimate Edition (ROYAL_TRUTH/ROYAL_DARE po 4 karty z {target}, wariograf,
// rzut serią, przejęcie zadania x2, punktacja +5/-5) do wersji 2-osobowej:
// imiona pochodzą z graczy aplikacji, talie rozbudowane do 12+12 kart.
// Punkt 148: audyt talii — klasyki 36/48 i PDF 48 nie są krótkie
// (5 krótkich par near-dubletów naprawił punkt 139), najkrótsze były
// RoyalTruth 12+12 i Aksamitna Sieć 12; tu RoyalTruth -> 24+24
// autorskich kart PL/EN (zgoda i pominięcie bez kary jak wszędzie).
// Czysta logika, bez zmiany schematu v9. Każde zadanie można pominąć.

enum class RoyalTaskType { TRUTH, DARE }
enum class PolygraphVerdict { TRUTH, LIE }

object RoyalTruth {
    val truthCards: List<String> = listOf(
        "Jaka jest twoja największa fantazja związana z graczem {target}?",
        "Oceń w skali 1–10 atrakcyjność gracza {target} i uzasadnij szczegółowo.",
        "Co najbardziej kręci cię w wyglądzie gracza {target}?",
        "W jakim nietypowym miejscu najchętniej spędziłbyś/abyś noc z graczem {target}?",
        "Jaki komplement od gracza {target} pamiętasz do dziś?",
        "Co gracz {target} robi, przez co najszybciej miękniesz?",
        "Jaki wspólny wieczór z graczem {target} powtórzyłbyś/abyś bez zmian?",
        "Czego najbardziej zazdrościsz graczowi {target} w dobrym tego słowa znaczeniu?",
        "Jaka cecha charakteru gracza {target} najbardziej Ci imponuje?",
        "Gdyby gracz {target} mógł/mogła spełnić jedno Twoje życzenie dziś wieczorem, co by to było?",
        "Co w graczu {target} zaskoczyło Cię najbardziej, odkąd się znacie?",
        "Jaką randkę zaplanowałbyś/abyś dla gracza {target}, gdyby budżet nie grał roli?",
        // Punkt 148: +12 prawd (łagodne -> odważniejsze, bez wulgarności).
        "Który drobiazg w codzienności gracza {target} najbardziej Cię rozczula?",
        "Jaką wspólną tradycję z graczem {target} chciałbyś/abyś zacząć w tym roku?",
        "Co gracz {target} robi, gdy chce Cię pocieszyć, a Ty najbardziej to cenisz?",
        "Które miejsce w domu kojarzy Ci się z graczem {target} najcieplej i dlaczego?",
        "Jaką umiejętność gracza {target} chciałbyś/abyś przejąć na jeden dzień?",
        "Co ostatnio powiedział/a gracz {target}, co wraca do Ciebie przed snem?",
        "Gdybyście z graczem {target} mieli wolny weekend bez telefonów, jak by wyglądał?",
        "Który gest gracza {target} sprawia, że czujesz się wybrany/a na nowo?",
        "Czego o graczu {target} wciąż jesteś ciekawy/a, mimo że znacie się dobrze?",
        "Jaką piosenkę dedykowałbyś/abyś graczowi {target} dziś wieczorem i za co?",
        "Co w uśmiechu gracza {target} działa na Ciebie najmocniej?",
        "Jaką jedną rzecz chciałbyś/abyś usłyszeć od gracza {target} przed końcem wieczoru?"
    )
    val dareCards: List<String> = listOf(
        "Pocałuj gracza {target} w szyję.",
        "Zrób zmysłowy masaż karku gracza {target} przez 30 sekund.",
        "Usiądź na kolanach gracza {target} na następną rundę.",
        "Wyszeptaj do ucha gracza {target} coś bezwstydnego.",
        "Zatańcz z graczem {target} przez minutę do wymyślonej melodii.",
        "Nakarm gracza {target} jedną słodką rzeczą, którą macie pod ręką.",
        "Zrób graczowi {target} masaż dłoni przez minutę.",
        "Powiedz graczowi {target} trzy komplementy, patrząc w oczy.",
        "Przytul gracza {target} na 30 sekund bez słów.",
        "Wymyśl dla gracza {target} czułe przezwisko na ten wieczór i używaj go do końca gry.",
        "Zrób graczowi {target} zdjęcie, na którym wygląda najlepiej, i pokaż mu/jej.",
        "Zaproponuj graczowi {target} kupon na jedną przysługę w tym tygodniu.",
        // Punkt 148: +12 wyzwań (dotyk tylko za zgodą, stop zawsze działa).
        "Zrób graczowi {target} napój dokładnie taki, jaki lubi, i podaj go z ukłonem.",
        "Opowiedz graczowi {target} w minutę, za co jesteś mu/jej dziś wdzięczny/a.",
        "Zatańcz z graczem {target} powoli do jednej piosenki, jeśli się zgadza.",
        "Napisz graczowi {target} krótką kartkę i schowaj ją tam, gdzie znajdzie ją jutro.",
        "Rozmasuj dłonie gracza {target} przez minutę, pytając o nacisk, jeśli się zgadza.",
        "Wymyśl dla gracza {target} tytuł królewski na ten wieczór i zwracaj się tak do końca rundy.",
        "Pokaż graczowi {target} zdjęcie, które kojarzy Ci się z Waszym najlepszym dniem.",
        "Przytul gracza {target} na minutę w ciszy, jeśli się zgadza; stop kończy od razu.",
        "Zaplanuj z graczem {target} jedną małą randkę w tym tygodniu i wpiszcie ją do kalendarza.",
        "Powiedz graczowi {target} komplement, którego jeszcze od Ciebie nie słyszał/a.",
        "Zrób graczowi {target} masaż ramion przez minutę, tylko jeśli wyrazi zgodę.",
        "Wybierz z graczem {target} piosenkę wieczoru i posłuchajcie jej do końca bez telefonów."
    )

    fun cards(type: RoyalTaskType): List<String> =
        if (type == RoyalTaskType.TRUTH) truthCards else dareCards

    // Deterministyczny wariograf (w Ultimate losowy): ten sam seed = ten sam werdykt.
    fun polygraph(seed: Long): PolygraphVerdict =
        if ((seed * 1103515245L + 12345L) ushr 16 and 1L == 0L) PolygraphVerdict.TRUTH else PolygraphVerdict.LIE
}

data class RoyalSession(
    val currentPlayer: Int = 0,
    val scores: List<Int> = listOf(0, 0),
    val taskType: RoyalTaskType? = null,
    val taskIndex: Int = 0,
    val verdict: PolygraphVerdict? = null,
    val seriesLeft: Int = 0,
    val takenOver: Boolean = false,
    val rounds: Int = 0
) {
    val targetPlayer: Int get() = 1 - currentPlayer
    val hasTask: Boolean get() = taskType != null

    fun taskText(playerNames: List<String>): String? {
        val type = taskType ?: return null
        val cards = RoyalTruth.cards(type)
        return cards[taskIndex % cards.size].replace("{target}", playerNames[targetPlayer])
    }

    fun draw(type: RoyalTaskType, index: Int): RoyalSession =
        copy(taskType = type, taskIndex = index, verdict = null, takenOver = false)

    // Rzut serią: 6 oznacza serię 3 zadań z rzędu tego samego gracza.
    fun diceSeries(roll: Int): RoyalSession {
        require(roll in 1..6) { "roll must be 1..6" }
        return if (roll == 6) copy(seriesLeft = 3) else this
    }

    fun runPolygraph(seed: Long): RoyalSession =
        if (taskType == RoyalTaskType.TRUTH) copy(verdict = RoyalTruth.polygraph(seed)) else this

    // Przejęcie zadania przez partnera: punkty x2, zadanie przechodzi na niego.
    fun takeover(): RoyalSession =
        if (hasTask && !takenOver) copy(currentPlayer = targetPlayer, takenOver = true, verdict = null) else this

    fun complete(): RoyalSession = finish(points = if (takenOver) 10 else 5)
    fun fail(): RoyalSession = finish(points = -5)

    private fun finish(points: Int): RoyalSession {
        if (!hasTask) return this
        val nextScores = scores.toMutableList().also { it[currentPlayer] += points }
        val series = if (seriesLeft > 0) seriesLeft - 1 else 0
        return copy(
            scores = nextScores,
            taskType = null,
            verdict = null,
            takenOver = false,
            seriesLeft = series,
            currentPlayer = if (series > 0) currentPlayer else targetPlayer,
            rounds = rounds + 1
        )
    }
}
