package pl.mojealterego.gradlapar.domain

import java.util.Base64

/**
 * Punkt 73: historia wieczorów — jeden wpis na dzień (serca, kroki
 * Wieczoru w 15 minut, kupon, krótka notatka). Czysta domena,
 * persystencja poza schematem v9 (klucz evening_history_v1).
 * Bez szczegółów intymnych; notatka maks. 120 znaków.
 */
data class EveningLogEntry(
    val epochDay: Long,
    val heartsOne: Int = 0,
    val heartsTwo: Int = 0,
    val quickStepsDone: Int = 0,
    val couponRedeemed: Boolean = false,
    val note: String = ""
) {
    init {
        require(heartsOne >= 0 && heartsTwo >= 0)
        require(quickStepsDone in 0..3)
        require(note.length <= MAX_NOTE)
    }
    companion object { const val MAX_NOTE = 120 }
    val totalHearts: Int get() = heartsOne + heartsTwo
}

object EveningHistory {
    const val MAX_ENTRIES = 366

    /** Dopisuje lub poprawia wpis dnia; wynik posortowany malejąco. */
    fun upsert(entries: List<EveningLogEntry>, entry: EveningLogEntry): List<EveningLogEntry> =
        (entries.filter { it.epochDay != entry.epochDay } + entry.copy(
            heartsOne = entry.heartsOne.coerceAtLeast(0),
            heartsTwo = entry.heartsTwo.coerceAtLeast(0),
            quickStepsDone = entry.quickStepsDone.coerceIn(0, 3),
            note = entry.note.trim().take(EveningLogEntry.MAX_NOTE)
        )).sortedByDescending { it.epochDay }.take(MAX_ENTRIES)

    fun remove(entries: List<EveningLogEntry>, epochDay: Long): List<EveningLogEntry> =
        entries.filter { it.epochDay != epochDay }

    /** Seria wieczorów z rzędu kończąca się dziś lub wczoraj. */
    fun streak(entries: List<EveningLogEntry>, todayEpochDay: Long): Int {
        val days = entries.map { it.epochDay }.toSet()
        var day = when {
            todayEpochDay in days -> todayEpochDay
            todayEpochDay - 1 in days -> todayEpochDay - 1
            else -> return 0
        }
        var count = 0
        while (day in days) { count++; day-- }
        return count
    }

    fun countInLastDays(entries: List<EveningLogEntry>, todayEpochDay: Long, days: Int): Int =
        entries.count { it.epochDay in (todayEpochDay - days + 1)..todayEpochDay }

    fun totalHearts(entries: List<EveningLogEntry>): Int = entries.sumOf { it.totalHearts }
    fun couponsRedeemed(entries: List<EveningLogEntry>): Int = entries.count { it.couponRedeemed }
    fun quickEveningsCompleted(entries: List<EveningLogEntry>): Int =
        entries.count { it.quickStepsDone >= 3 }
}

object EveningHistoryCodec {
    fun encode(entries: List<EveningLogEntry>): String =
        (listOf("v1") + entries.take(EveningHistory.MAX_ENTRIES).map { e ->
            val note = Base64.getEncoder().encodeToString(e.note.toByteArray(Charsets.UTF_8))
            listOf(e.epochDay, e.heartsOne, e.heartsTwo, e.quickStepsDone,
                if (e.couponRedeemed) 1 else 0, note).joinToString("|")
        }).joinToString("\n")

    fun decode(raw: String?): List<EveningLogEntry>? {
        if (raw.isNullOrBlank() || raw.length > 200_000) return null
        val lines = raw.lines()
        if (lines.firstOrNull() != "v1" || lines.size - 1 > EveningHistory.MAX_ENTRIES) return null
        val result = mutableListOf<EveningLogEntry>()
        val seen = mutableSetOf<Long>()
        for (line in lines.drop(1)) {
            if (line.isBlank()) continue
            val p = line.split("|")
            if (p.size != 6) return null
            val day = p[0].toLongOrNull() ?: return null
            if (!seen.add(day)) return null
            val h1 = p[1].toIntOrNull()?.takeIf { it >= 0 } ?: return null
            val h2 = p[2].toIntOrNull()?.takeIf { it >= 0 } ?: return null
            val steps = p[3].toIntOrNull()?.takeIf { it in 0..3 } ?: return null
            val coupon = when (p[4]) { "0" -> false; "1" -> true; else -> return null }
            val note = runCatching {
                String(Base64.getDecoder().decode(p[5]), Charsets.UTF_8)
            }.getOrNull() ?: return null
            if (note.length > EveningLogEntry.MAX_NOTE) return null
            result += EveningLogEntry(day, h1, h2, steps, coupon, note)
        }
        return result.sortedByDescending { it.epochDay }
    }

    fun decodeOrEmpty(raw: String?): List<EveningLogEntry> = decode(raw) ?: emptyList()
}
