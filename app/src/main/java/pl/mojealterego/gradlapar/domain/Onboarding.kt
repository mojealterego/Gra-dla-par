package pl.mojealterego.gradlapar.domain

/**
 * Punkt 70: pierwsze uruchomienie (onboarding Prestige).
 * Czysta logika kroków: powitanie -> zgoda i granice -> język i nastrój
 * -> szybki start (Wieczór w 15 minut). Pominięcie możliwe na każdym
 * kroku; przejście dalej z kroku zgody wymaga potwierdzenia zgody
 * ORAZ osobnej deklaracji 18+ (punkt 129: zgoda != wiek; wcześniej
 * rewardedUnlock traktował zgodę/completed jako potwierdzenie 18+).
 * Persystencja poza schematem zapisu gry v9 (osobny klucz, kodek v1).
 */
enum class OnboardingStep { WELCOME, CONSENT, LANGUAGE_MOOD, QUICK_START }

data class OnboardingState(
    val step: OnboardingStep = OnboardingStep.WELCOME,
    val consentAcknowledged: Boolean = false,
    val mood: Mood = Mood.MIXED,
    val completed: Boolean = false,
    val skipped: Boolean = false,
    /** Deklaracja 18+ obojga; osobna od zgody na zasady gry. */
    val ageConfirmed18: Boolean = false
) {
    val isFinished: Boolean get() = completed || skipped
    val stepIndex: Int get() = step.ordinal
    val stepCount: Int get() = OnboardingStep.values().size
    val progress: Float get() = if (isFinished) 1f else (stepIndex + 1).toFloat() / stepCount
    /** Dalej z kroku CONSENT tylko po zgodzie i deklaracji 18+. */
    val canAdvance: Boolean
        get() = !isFinished && (step != OnboardingStep.CONSENT ||
            (consentAcknowledged && ageConfirmed18))
    val isLastStep: Boolean get() = step == OnboardingStep.QUICK_START
}

object OnboardingFlow {
    fun acknowledgeConsent(state: OnboardingState, acknowledged: Boolean): OnboardingState =
        if (state.isFinished) state else state.copy(consentAcknowledged = acknowledged)

    fun confirmAge18(state: OnboardingState, confirmed: Boolean): OnboardingState =
        if (state.isFinished) state else state.copy(ageConfirmed18 = confirmed)

    fun chooseMood(state: OnboardingState, mood: Mood): OnboardingState =
        if (state.isFinished) state else state.copy(mood = mood)

    /** Następny krok; na ostatnim kroku kończy onboarding (completed). */
    fun advance(state: OnboardingState): OnboardingState {
        if (!state.canAdvance) return state
        return if (state.isLastStep) state.copy(completed = true)
        else state.copy(step = OnboardingStep.values()[state.stepIndex + 1])
    }

    fun back(state: OnboardingState): OnboardingState =
        if (state.isFinished || state.stepIndex == 0) state
        else state.copy(step = OnboardingStep.values()[state.stepIndex - 1])

    /** Pominięcie zawsze możliwe, także bez potwierdzenia zgody. */
    fun skip(state: OnboardingState): OnboardingState =
        if (state.isFinished) state else state.copy(skipped = true)

    /** Ponowne pokazanie onboardingu (np. z ustawień) od początku. */
    fun restart(): OnboardingState = OnboardingState()
}

/** Kodek v2: "v2|STEP|consent|MOOD|completed|skipped|age18".
 *  Odczyt wsteczny v1 (bez age18 -> false, wymaga ponownej deklaracji);
 *  uszkodzony = null. Poza schematem zapisu gry v9. */
object OnboardingCodec {
    fun encode(state: OnboardingState): String = listOf(
        "v2", state.step.name, state.consentAcknowledged.toString(),
        state.mood.name, state.completed.toString(), state.skipped.toString(),
        state.ageConfirmed18.toString()
    ).joinToString("|")

    fun decode(raw: String?): OnboardingState? {
        if (raw.isNullOrBlank() || raw.length > 200) return null
        val parts = raw.split("|")
        if (!((parts.size == 6 && parts[0] == "v1") ||
                (parts.size == 7 && parts[0] == "v2"))) return null
        val step = runCatching { OnboardingStep.valueOf(parts[1]) }.getOrNull() ?: return null
        val mood = runCatching { Mood.valueOf(parts[3]) }.getOrNull() ?: return null
        fun bool(value: String): Boolean? = when (value) {
            "true" -> true; "false" -> false; else -> null
        }
        val consent = bool(parts[2]) ?: return null
        val completed = bool(parts[4]) ?: return null
        val skipped = bool(parts[5]) ?: return null
        val age18 = if (parts.size == 7) bool(parts[6]) ?: return null else false
        if (completed && skipped) return null
        return OnboardingState(step, consent, mood, completed, skipped, age18)
    }

    fun decodeOrFresh(raw: String?): OnboardingState = decode(raw) ?: OnboardingState()
}
