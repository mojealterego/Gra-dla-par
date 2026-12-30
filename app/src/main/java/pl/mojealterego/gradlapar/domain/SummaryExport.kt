package pl.mojealterego.gradlapar.domain

import java.time.LocalDate

/**
 * Punkt 74: eksport podsumowań wieczorów do jednego tekstu PL/EN
 * (profil pary + historia wieczorów + wpisy wdzięczności), do
 * skopiowania w notatki pary. Powstaje lokalnie, nigdzie nie jest
 * wysyłany, bez szczegółów intymnych. Czysta domena, bez v9.
 */
object SummaryExport {
    const val MAX_ENTRIES = 100

    fun formatAll(
        playerNames: List<String>,
        profile: CoupleProfile,
        history: List<EveningLogEntry>,
        gratitude: List<GratitudeEntry> = emptyList(),
        todayEpochDay: Long,
        english: Boolean = false
    ): String {
        val names = (0..1).map { i ->
            playerNames.getOrNull(i)?.trim()?.take(24)?.ifEmpty { null }
                ?: if (english) "Player ${i + 1}" else "Gracz ${i + 1}"
        }
        val lines = mutableListOf<String>()
        lines += if (english) "💛 Our evenings — ${names[0]} & ${names[1]}"
                 else "💛 Nasze wieczory — ${names[0]} i ${names[1]}"
        profile.daysTogether(todayEpochDay)?.let { days ->
            lines += if (english) "Together for $days days" else "Razem od $days dni"
        }
        profile.daysToNextAnniversary(todayEpochDay)?.let { days ->
            lines += if (english) "Next anniversary in $days days"
                     else "Najbliższa rocznica za $days dni"
        }
        if (profile.note.isNotBlank()) lines += "📝 ${profile.note.trim()}"
        val sorted = history.sortedByDescending { it.epochDay }.take(MAX_ENTRIES)
        lines += if (english)
            "Evenings logged: ${history.size} • streak: ${EveningHistory.streak(history, todayEpochDay)} • hearts: ${EveningHistory.totalHearts(history)}"
        else
            "Wieczorów w historii: ${history.size} • seria: ${EveningHistory.streak(history, todayEpochDay)} • serca: ${EveningHistory.totalHearts(history)}"
        sorted.forEach { e ->
            val date = LocalDate.ofEpochDay(e.epochDay).toString()
            val parts = mutableListOf(date, "❤️ ${e.heartsOne}:${e.heartsTwo}")
            if (e.quickStepsDone > 0) parts += "⏱️ ${e.quickStepsDone}/3"
            if (e.couponRedeemed) parts += "🎟️"
            if (e.note.isNotBlank()) parts += e.note.trim()
            lines += "• " + parts.joinToString(" • ")
            gratitude.filter { it.epochDay == e.epochDay && it.player in 0..1 }
                .sortedBy { it.player }
                .forEach { lines += "  💛 ${names[it.player]}: ${it.text.trim()}" }
        }
        lines += if (english) "— Gra dla Par (local export, never sent)"
                 else "— Gra dla Par (eksport lokalny, bez wysyłania)"
        return lines.joinToString("\n")
    }
}
