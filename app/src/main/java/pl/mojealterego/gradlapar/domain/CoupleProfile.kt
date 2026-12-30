package pl.mojealterego.gradlapar.domain

import java.time.LocalDate
import java.util.Base64

/**
 * Punkt 72: profil pary i ustawienia wieczorów. Czysta domena,
 * persystencja poza schematem v9 (klucz couple_profile_v1).
 * Rocznica opcjonalna; cel tygodniowy 1–7 wieczorów; notatka maks. 80.
 */
data class CoupleProfile(
    val anniversaryEpochDay: Long? = null,
    val weeklyEveningGoal: Int = 2,
    val preferredMood: Mood = Mood.MIXED,
    val note: String = ""
) {
    init {
        require(weeklyEveningGoal in 1..7)
        require(note.length <= MAX_NOTE)
    }
    companion object { const val MAX_NOTE = 80 }

    fun sanitized(): CoupleProfile = copy(
        weeklyEveningGoal = weeklyEveningGoal.coerceIn(1, 7),
        note = note.trim().take(MAX_NOTE)
    )

    /** Dni razem od rocznicy; null bez daty, 0 dla daty w przyszłości. */
    fun daysTogether(todayEpochDay: Long): Long? =
        anniversaryEpochDay?.let { (todayEpochDay - it).coerceAtLeast(0) }

    /** Dni do najbliższej rocznicy (0 = dziś); null bez daty. */
    fun daysToNextAnniversary(todayEpochDay: Long): Long? {
        val start = anniversaryEpochDay ?: return null
        if (todayEpochDay < start) return start - todayEpochDay
        val startDate = LocalDate.ofEpochDay(start)
        val today = LocalDate.ofEpochDay(todayEpochDay)
        var next = startDate.plusYears((today.year - startDate.year).toLong())
        if (next.isBefore(today)) next = next.plusYears(1)
        return next.toEpochDay() - todayEpochDay
    }

    /** Postęp celu tygodniowego: wieczory w ostatnich 7 dniach / cel. */
    fun weeklyProgress(eveningDays: Collection<Long>, todayEpochDay: Long): Float {
        val count = eveningDays.count { it in (todayEpochDay - 6)..todayEpochDay }
        return (count.toFloat() / weeklyEveningGoal).coerceIn(0f, 1f)
    }
}

object CoupleProfileCodec {
    fun encode(profile: CoupleProfile): String {
        val p = profile.sanitized()
        val note = Base64.getEncoder().encodeToString(p.note.toByteArray(Charsets.UTF_8))
        return listOf(
            "v1", p.anniversaryEpochDay?.toString() ?: "-",
            p.weeklyEveningGoal.toString(), p.preferredMood.name, note
        ).joinToString("|")
    }

    fun decode(raw: String?): CoupleProfile? {
        if (raw.isNullOrBlank() || raw.length > 500) return null
        val parts = raw.split("|")
        if (parts.size != 5 || parts[0] != "v1") return null
        val anniversary = if (parts[1] == "-") null
            else parts[1].toLongOrNull() ?: return null
        val goal = parts[2].toIntOrNull()?.takeIf { it in 1..7 } ?: return null
        val mood = runCatching { Mood.valueOf(parts[3]) }.getOrNull() ?: return null
        val note = runCatching {
            String(Base64.getDecoder().decode(parts[4]), Charsets.UTF_8)
        }.getOrNull() ?: return null
        if (note.length > CoupleProfile.MAX_NOTE) return null
        return CoupleProfile(anniversary, goal, mood, note)
    }

    fun decodeOrDefault(raw: String?): CoupleProfile = decode(raw) ?: CoupleProfile()
}
