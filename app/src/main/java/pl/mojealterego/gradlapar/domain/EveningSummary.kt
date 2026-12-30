package pl.mojealterego.gradlapar.domain

// Punkt 53 AAA: podsumowanie wieczoru do skopiowania — krótki tekst PL
// z sercami, wpisami wdzięczności i kuponem, do wklejenia np. w notatki
// pary. Bez szczegółów intymnych i bez sieci: tekst powstaje lokalnie
// i nigdzie nie jest wysyłany. Czysta domena, bez zmiany schematu v9.

object EveningSummary {
    const val MAX_NAME_LENGTH = 24

    fun format(
        playerNames: List<String>,
        epochDay: Long,
        hearts: List<Int> = emptyList(),
        gratitude: List<GratitudeEntry> = emptyList(),
        couponTitle: String? = null,
        quickStepsDone: Int = 0,
        english: Boolean = false
    ): String {
        val names = (0..1).map { index ->
            playerNames.getOrNull(index)?.trim()?.take(MAX_NAME_LENGTH)
                ?.ifEmpty { null } ?: (if (english) "Player ${index + 1}" else "Gracz ${index + 1}")
        }
        val lines = mutableListOf<String>()
        lines += if (english) "💛 An evening for two — day $epochDay" else "💛 Wieczór we dwoje — dzień $epochDay"
        lines += if (english) "${names[0]} and ${names[1]}" else "${names[0]} i ${names[1]}"
        if (hearts.size >= 2) {
            lines += (if (english) "❤️ Hearts: " else "❤️ Serca: ") +
                "${names[0]} ${hearts[0].coerceAtLeast(0)}" +
                " • ${names[1]} ${hearts[1].coerceAtLeast(0)}"
        }
        gratitude.filter { it.epochDay == epochDay && it.player in 0..1 }
            .sortedBy { it.player }
            .forEach { lines += "💛 ${names[it.player]}: ${it.text.trim()}" }
        couponTitle?.trim()?.takeIf { it.isNotEmpty() }?.let {
            lines += if (english) "🎟️ Date coupon: $it" else "🎟️ Kupon randkowy: $it"
        }
        if (quickStepsDone > 0) {
            lines += if (english) "⏱️ Evening in 15 minutes: steps done ${quickStepsDone.coerceAtMost(3)}/3" else "⏱️ Wieczór w 15 minut: kroki wykonane ${quickStepsDone.coerceAtMost(3)}/3"
        }
        lines += if (english) "— Game for Couples (local summary, never sent)" else "— Gra dla Par (podsumowanie lokalne, bez wysyłania)"
        return lines.joinToString("\n")
    }
}
