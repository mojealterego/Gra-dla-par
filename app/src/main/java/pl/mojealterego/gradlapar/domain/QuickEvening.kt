package pl.mojealterego.gradlapar.domain

import kotlin.random.Random

// Punkt 52 AAA: „Wieczór w 15 minut" — szybki start dla zapracowanych par.
// Trzy krótkie kroki po 3/7/5 minut: wdzięczność, karta katalogu w klimacie
// wieczoru i karta zmysłu. Deterministyczny wg daty i klimatu; każdy krok
// można pominąć bez kary. Czysta domena, bez zmiany schematu v9.

data class QuickStep(val minutes: Int, val title: String, val text: String)

data class QuickEveningPlan(
    val epochDay: Long,
    val mood: Mood,
    val steps: List<QuickStep>
) {
    val totalMinutes: Int get() = steps.sumOf { it.minutes }
}

object QuickEvening {
    const val TOTAL_MINUTES = 15
    val stepMinutes: List<Int> = listOf(3, 7, 5)

    fun plan(
        epochDay: Long,
        mood: Mood,
        catalog: List<GameCard> = CardCatalog.cards,
        english: Boolean = false
    ): QuickEveningPlan {
        val random = Random(epochDay * 31_337L + mood.ordinal * 131L + 7L)
        val moodCards = catalog.filter {
            mood == Mood.MIXED || it.mood == Mood.MIXED || it.mood == mood
        }
        val card = moodCards.ifEmpty { catalog }.shuffled(random).firstOrNull()
        val sense = Sense.values()[random.nextInt(Sense.values().size)]
        // Punkt 58: wersja EN kroków (ten sam losowy wybór, inny język).
        val senseIndex = random.nextInt(60)
        val steps = if (english) listOf(
            QuickStep(stepMinutes[0], "💛 Gratitude to start",
                PanelTranslations.gratitudePrompt(epochDay, true) +
                    " Answer each other, one sentence each."),
            QuickStep(stepMinutes[1], "🃏 Evening card" +
                (card?.let { ": " + CatalogTranslations.title(it, true) } ?: ""),
                card?.let { CatalogTranslations.text(it, true) }
                    ?: "Choose any catalog card together — or skip this step."),
            QuickStep(stepMinutes[2], sense.icon + " Senses: " +
                PanelTranslations.senseLabel(sense, true),
                PanelTranslations.senseCard(sense, senseIndex, true))
        ) else listOf(
            QuickStep(stepMinutes[0], "💛 Wdzięczność na start",
                GratitudeJournal.promptFor(epochDay) +
                    " Odpowiedzcie sobie nawzajem, po jednym zdaniu."),
            QuickStep(stepMinutes[1], "🃏 Karta wieczoru" +
                (card?.let { ": " + it.title } ?: ""),
                card?.text ?: "Wybierzcie razem dowolną kartę z katalogu — albo pomińcie ten krok."),
            QuickStep(stepMinutes[2], sense.icon + " Zmysły: " + sense.label,
                FiveSenses.card(sense, senseIndex))
        )
        return QuickEveningPlan(epochDay, mood, steps)
    }
}

data class QuickEveningSession(
    val done: Set<Int> = emptySet(),
    val skipped: Set<Int> = emptySet()
) {
    init {
        require(done.all { it in 0..2 } && skipped.all { it in 0..2 })
        require(done.intersect(skipped).isEmpty())
    }

    val resolved: Int get() = done.size + skipped.size
    val finished: Boolean get() = resolved >= 3
    val currentIndex: Int? get() = (0..2).firstOrNull { it !in done && it !in skipped }

    fun complete(index: Int): QuickEveningSession =
        if (index !in 0..2 || index in done || index in skipped) this
        else copy(done = done + index)

    fun skip(index: Int): QuickEveningSession =
        if (index !in 0..2 || index in done || index in skipped) this
        else copy(skipped = skipped + index)

    fun reset(): QuickEveningSession = QuickEveningSession()
}
