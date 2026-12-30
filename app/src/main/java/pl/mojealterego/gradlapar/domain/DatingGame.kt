package pl.mojealterego.gradlapar.domain

// Punkt 27 AAA: „The Dating Game" dla singli w pobliżu — czysta domena.
// Bot zbiera oczekiwania i losowe zdjęcie weryfikacyjne (nigdy nieudostępniane
// innym graczom), algorytm dobiera parę, randka w ciemno tylko po zgodzie
// obojga. Prawdziwa usługa wymaga backendu, kont, weryfikacji 18+, moderacji
// i przybliżonej lokalizacji (docs/ONLINE_ARCHITECTURE.md). Bez schematu v9.

enum class DatingGoal(val label: String) {
    COFFEE("Coffee"), DATE("Date"), INTIMATE_DATE("Intimate Date")
}
enum class IntimatePlace(val label: String) {
    AT_MY_PLACE("At my place"), NOT_AT_MY_PLACE("Not at my place"), HOTEL("Hotel")
}
enum class PhotoVerification { NOT_STARTED, PENDING, VERIFIED, REJECTED }
enum class DatingBlocker {
    AGE_NOT_VERIFIED, PLACE_REQUIRED, PLACE_NOT_ALLOWED, RADIUS_OUT_OF_RANGE,
    PHOTO_NOT_VERIFIED, GOAL_MISMATCH, PLACE_MISMATCH, TOO_FAR,
    NOT_MUTUALLY_SOUGHT, BLOCKED, NO_CONSENT
}

object DatingBot {
    // Pytania bota o oczekiwania wobec drugiej strony.
    val expectationQuestions: List<String> = listOf(
        "Czego szukasz dziś wieczorem: rozmowy, randki czy bliskości?",
        "Co jest dla Ciebie najważniejsze w drugiej osobie?",
        "Jakie tempo Ci odpowiada: spokojne czy spontaniczne?",
        "Czego na pewno nie chcesz? (granice, które bot uszanuje)",
        "W jakim promieniu od Ciebie ma szukać bot? (tylko przybliżona lokalizacja)"
    )
    // Losowe zdjęcie weryfikacyjne: prompt zmienia się co sesję, zdjęcie
    // widzi tylko bot/moderacja, nigdy inni gracze.
    val photoPrompts: List<String> = listOf(
        "Pokaż kciuk w górę przy twarzy.", "Pokaż dwa palce przy twarzy.",
        "Przyłóż dłoń do policzka.", "Pokaż kartkę z dzisiejszą datą przy twarzy."
    )
    fun photoPrompt(seed: Long): String =
        photoPrompts[(((seed % photoPrompts.size) + photoPrompts.size) % photoPrompts.size).toInt()]
}

data class DatingProfile(
    val id: String,
    val gender: PlayerGender = PlayerGender.UNSPECIFIED,
    val seekingGenders: Set<PlayerGender> = emptySet(),
    val goal: DatingGoal = DatingGoal.COFFEE,
    val place: IntimatePlace? = null,
    val radiusKm: Int = 10,
    val expectations: Set<String> = emptySet(),
    val dealBreakers: Set<String> = emptySet(),
    val ageVerified18: Boolean = false,
    val photoVerification: PhotoVerification = PhotoVerification.NOT_STARTED,
    val consentToBlindDate: Boolean = false,
    val blockedIds: Set<String> = emptySet()
) {
    // Zdjęcie weryfikacyjne nigdy nie trafia do innych graczy.
    val photoSharedWithPlayers: Boolean get() = false

    fun validationBlockers(): List<DatingBlocker> {
        val blockers = mutableListOf<DatingBlocker>()
        if (!ageVerified18) blockers += DatingBlocker.AGE_NOT_VERIFIED
        if (goal == DatingGoal.INTIMATE_DATE && place == null) blockers += DatingBlocker.PLACE_REQUIRED
        if (goal != DatingGoal.INTIMATE_DATE && place != null) blockers += DatingBlocker.PLACE_NOT_ALLOWED
        if (radiusKm !in 1..100) blockers += DatingBlocker.RADIUS_OUT_OF_RANGE
        if (photoVerification != PhotoVerification.VERIFIED) blockers += DatingBlocker.PHOTO_NOT_VERIFIED
        return blockers
    }
    val readyToMatch: Boolean get() = validationBlockers().isEmpty()
}

data class DatingMatch(val firstId: String, val secondId: String, val scorePercent: Int)

object DatingMatcher {
    // Twarde filtry; pusta lista = można dobierać.
    fun pairBlockers(a: DatingProfile, b: DatingProfile, distanceKm: Double): List<DatingBlocker> {
        val blockers = mutableListOf<DatingBlocker>()
        if (!a.readyToMatch || !b.readyToMatch) blockers += DatingBlocker.AGE_NOT_VERIFIED
        if (a.goal != b.goal) blockers += DatingBlocker.GOAL_MISMATCH
        if (a.goal == DatingGoal.INTIMATE_DATE && a.place != b.place)
            blockers += DatingBlocker.PLACE_MISMATCH
        if (distanceKm > minOf(a.radiusKm, b.radiusKm)) blockers += DatingBlocker.TOO_FAR
        if (a.gender !in b.seekingGenders || b.gender !in a.seekingGenders)
            blockers += DatingBlocker.NOT_MUTUALLY_SOUGHT
        if (a.id in b.blockedIds || b.id in a.blockedIds) blockers += DatingBlocker.BLOCKED
        if (a.expectations.any { it in b.dealBreakers } || b.expectations.any { it in a.dealBreakers })
            blockers += DatingBlocker.NOT_MUTUALLY_SOUGHT
        return blockers.distinct()
    }

    // Scoring oczekiwań: część wspólna / suma (Jaccard), 0–100.
    fun score(a: DatingProfile, b: DatingProfile): Int {
        val union = a.expectations union b.expectations
        if (union.isEmpty()) return 50
        val common = a.expectations intersect b.expectations
        return common.size * 100 / union.size
    }

    fun match(a: DatingProfile, b: DatingProfile, distanceKm: Double): DatingMatch? =
        if (pairBlockers(a, b, distanceKm).isNotEmpty()) null
        else DatingMatch(a.id, b.id, score(a, b))

    fun bestMatch(me: DatingProfile, candidates: List<Pair<DatingProfile, Double>>): DatingMatch? =
        candidates.mapNotNull { (candidate, distance) -> match(me, candidate, distance) }
            .maxByOrNull { it.scorePercent }
}

data class BlindDateProposal(
    val match: DatingMatch,
    val goal: DatingGoal,
    val place: IntimatePlace?,
    val firstMeetingPublicPlace: Boolean = true,
    val chatUnlocked: Boolean = false
)

object BlindDate {
    // Randka w ciemno tylko po zgodzie obojga; pierwsze spotkanie zawsze
    // w miejscu publicznym, czat otwiera bot dopiero po akceptacji obojga.
    fun propose(a: DatingProfile, b: DatingProfile, distanceKm: Double): BlindDateProposal? {
        val match = DatingMatcher.match(a, b, distanceKm) ?: return null
        if (!a.consentToBlindDate || !b.consentToBlindDate) return null
        return BlindDateProposal(match, a.goal, a.place)
    }

    fun accept(proposal: BlindDateProposal, firstAccepted: Boolean, secondAccepted: Boolean): BlindDateProposal =
        if (firstAccepted && secondAccepted) proposal.copy(chatUnlocked = true) else proposal
}
