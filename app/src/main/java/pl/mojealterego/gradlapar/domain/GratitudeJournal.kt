package pl.mojealterego.gradlapar.domain

// Punkt 50 AAA: „Dziennik wdzięczności" — wieczorny rytuał pary (wellness
// z raportu SexTech: małe codzienne gesty zamiast wielkich deklaracji).
// Każda osoba może dopisać jedną krótką notatkę dziennie; seria wieczorów
// (streak) liczy kolejne dni z co najmniej jednym wpisem. Bez presji:
// pominięcie dnia nie kasuje historii, a seria jest informacją, nie karą.
// Czysta domena, bez zmiany schematu v9; daty jako epochDay (LocalDate).

data class GratitudeEntry(
    val epochDay: Long,
    val player: Int,
    val text: String
)

object GratitudeJournal {
    const val MAX_TEXT_LENGTH = 140
    const val MAX_ENTRIES = 366

    // Podpowiedzi dnia — deterministyczne wg daty, subtelne i dobrowolne.
    val prompts: List<String> = listOf(
        "Za co dziś najbardziej dziękujesz drugiej osobie?",
        "Jaki drobiazg z dziś chcesz zapamiętać?",
        "Kiedy dziś poczułeś(-aś) się naprawdę wysłuchany(-a)?",
        "Co dziś zrobiła druga osoba, co poprawiło Ci humor?",
        "Za jaką wspólną chwilę z tego tygodnia jesteś wdzięczny(-a)?",
        "Co w drugiej osobie dziś szczególnie doceniasz?",
        "Jaki gest czułości z dziś chcesz powtórzyć jutro?",
        "Co dziś poszło Wam lepiej niż zwykle?",
        "Za co możesz podziękować sobie w tym związku?",
        "Jaka rozmowa z dziś zostaje z Tobą na dłużej?",
        "Co dziś sprawiło, że poczułeś(-aś) się bliżej?",
        "Jaki mały plan na jutro cieszy Cię najbardziej?",
        "Za jaką cechę drugiej osoby dziękujesz dziś losowi?",
        "Co dziś było Waszym małym zwycięstwem?"
    )

    fun promptFor(epochDay: Long): String =
        prompts[Math.floorMod(epochDay, prompts.size.toLong()).toInt()]
}

data class GratitudeSession(
    val entries: List<GratitudeEntry> = emptyList()
) {
    init {
        require(entries.size <= GratitudeJournal.MAX_ENTRIES)
        require(entries.all { it.player in 0..1 && it.text.isNotBlank() })
    }

    // Dopisanie wpisu: jeden na osobę dziennie — ponowny wpis tego samego
    // dnia zastępuje poprzedni (poprawka, nie duplikat). Pusty tekst i
    // błędny gracz są ignorowane; tekst przycinany do limitu.
    fun add(epochDay: Long, player: Int, text: String): GratitudeSession {
        val clean = text.trim().take(GratitudeJournal.MAX_TEXT_LENGTH)
        if (player !in 0..1 || clean.isEmpty()) return this
        val without = entries.filterNot { it.epochDay == epochDay && it.player == player }
        val next = (without + GratitudeEntry(epochDay, player, clean))
            .sortedWith(compareBy({ it.epochDay }, { it.player }))
            .takeLast(GratitudeJournal.MAX_ENTRIES)
        return copy(entries = next)
    }

    fun remove(epochDay: Long, player: Int): GratitudeSession =
        copy(entries = entries.filterNot { it.epochDay == epochDay && it.player == player })

    fun entryFor(epochDay: Long, player: Int): GratitudeEntry? =
        entries.firstOrNull { it.epochDay == epochDay && it.player == player }

    fun entriesOn(epochDay: Long): List<GratitudeEntry> =
        entries.filter { it.epochDay == epochDay }

    fun bothWrote(epochDay: Long): Boolean = entriesOn(epochDay).size == 2

    val totalEntries: Int get() = entries.size

    fun entriesBy(player: Int): Int = entries.count { it.player == player }

    val daysWithEntries: Int get() = entries.map { it.epochDay }.toSet().size

    val bothDays: Int
        get() = entries.groupBy { it.epochDay }.values.count { it.size == 2 }

    // Seria wieczorów: kolejne dni z wpisem, kończące się dziś albo wczoraj
    // (dzień bieżący jeszcze trwa — brak wpisu dziś nie zrywa serii).
    fun streak(todayEpochDay: Long): Int {
        val days = entries.map { it.epochDay }.toSet()
        var day = when {
            todayEpochDay in days -> todayEpochDay
            todayEpochDay - 1 in days -> todayEpochDay - 1
            else -> return 0
        }
        var count = 0
        while (day in days) {
            count++
            day--
        }
        return count
    }

    fun longestStreak(): Int {
        val days = entries.map { it.epochDay }.toSet().sorted()
        var best = 0
        var run = 0
        var previous: Long? = null
        for (day in days) {
            run = if (previous != null && day == previous + 1) run + 1 else 1
            if (run > best) best = run
            previous = day
        }
        return best
    }

    fun recent(limit: Int = 7): List<GratitudeEntry> =
        entries.sortedWith(compareByDescending<GratitudeEntry> { it.epochDay }
            .thenBy { it.player }).take(limit.coerceAtLeast(0))

    fun reset(): GratitudeSession = GratitudeSession()
}
