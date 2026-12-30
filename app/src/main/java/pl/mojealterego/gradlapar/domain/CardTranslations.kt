package pl.mojealterego.gradlapar.domain

/**
 * Punkt 44 AAA: angielskie odpowiedniki kart CHEMIA (12) i Royal Truth
 * Prawda/Wyzwanie (12+12), mapowane po indeksie karty w talii (id:
 * chemia-<indeks>, royal-truth-<indeks>, royal-dare-<indeks>). Treść
 * subtelna jak polska; zgoda i prawo pominięcia zachowane w tłumaczeniu.
 * Gdy tłumaczenia brakuje (pusta/krótsza lista), wraca polski oryginał —
 * karta nigdy nie pokazuje pustego tekstu. Język wybiera UI z ustawienia
 * app_language (punkt 15); domena nie zależy od warstwy UI.
 */
object CardTranslations {
    val chemiaEn: List<String> = listOf(
        "A slow back massage for 2 minutes, with eye contact every time you switch sides.",
        "Take the lead: guide your partner for a minute using only your hands and a whisper.",
        "An ice cube along the spine and shoulders for 60 seconds — your partner says \"stop\" whenever they want.",
        "Describe your favourite fantasy for tonight in detail. Your partner just listens.",
        "Each of you removes one item of clothing you choose yourselves, to the rhythm of a favourite song.",
        "Kisses only on the neck and shoulders for 90 seconds. No rushing.",
        "Blindfold your partner with a scarf and touch them only with your fingertips for a minute.",
        "Whisper into your partner's ear what you desire most from them tonight.",
        "Dance close together for one song, without words.",
        "A foot massage with oil for 2 minutes, then swap roles.",
        "Hold hands and look into each other's eyes for 60 seconds in silence.",
        "Choose one spot on your partner's body and cover it with kisses for a minute.",
        "Massage the neck and shoulders for 2 minutes; the person being massaged sets the pace with the words “slower” or “stronger”.",
        "For one minute, describe what you are about to do before you do it. Your partner may say “stop” at any time.",
        "Kiss your partner's hand, wrist and forearm, 20 seconds for each spot.",
        "Dance slowly to one song, forehead to forehead, without words.",
        "Draw a word on your partner's back with your finger for them to guess. Three tries, then swap.",
        "Feed your partner a piece of fruit, looking into their eyes. Then they return the gesture.",
        "Massage your partner's hands for 90 seconds, one at a time, with oil or cream.",
        "Whisper three things you like most about your partner today.",
        "Hug standing up for a full minute, breathing in the same rhythm.",
        "Your partner chooses: a head massage, a foot massage or neck kisses. You deliver for 2 minutes.",
        "Blindfold your partner and give them three scents to guess. A correct guess earns a heart.",
        "At the end of the round ask: “more, less or stop?” and respect the answer without discussion."
    )

    val royalTruthEn: List<String> = listOf(
        "What is your biggest fantasy involving {target}?",
        "Rate how attractive {target} is on a scale of 1–10 and explain in detail.",
        "What do you find most appealing about how {target} looks?",
        "In what unusual place would you most like to spend a night with {target}?",
        "Which compliment from {target} do you still remember today?",
        "What does {target} do that makes you melt the fastest?",
        "Which evening together with {target} would you repeat exactly as it was?",
        "What do you envy {target} for, in the best possible sense?",
        "Which of {target}'s character traits impresses you the most?",
        "If {target} could grant you one wish tonight, what would it be?",
        "What about {target} has surprised you the most since you met?",
        "What date would you plan for {target} if money were no object?",
        // Punkt 148: +12 prawd EN.
        "Which small everyday thing about {target} melts you the most?",
        "What shared tradition with {target} would you like to start this year?",
        "What does {target} do to comfort you that you value the most?",
        "Which place at home reminds you of {target} most warmly, and why?",
        "Which of {target}'s skills would you like to borrow for one day?",
        "What did {target} say recently that comes back to you before sleep?",
        "If you and {target} had a phone-free weekend, what would it look like?",
        "Which gesture of {target}'s makes you feel chosen all over again?",
        "What about {target} are you still curious about, even though you know each other well?",
        "Which song would you dedicate to {target} tonight, and for what?",
        "What about {target}'s smile affects you the most?",
        "What one thing would you like to hear from {target} before the evening ends?"
    )

    val royalDareEn: List<String> = listOf(
        "Kiss {target} on the neck.",
        "Give {target} a sensual neck massage for 30 seconds.",
        "Sit on {target}'s lap for the next round.",
        "Whisper something shameless into {target}'s ear.",
        "Dance with {target} for a minute to a melody you make up.",
        "Feed {target} one sweet thing you have at hand.",
        "Give {target} a hand massage for a minute.",
        "Tell {target} three compliments while looking into their eyes.",
        "Hug {target} for 30 seconds without words.",
        "Invent a tender nickname for {target} for tonight and use it until the game ends.",
        "Take a photo of {target} at their best and show it to them.",
        "Offer {target} a coupon for one favour this week.",
        // Punkt 148: +12 wyzwań EN (zgoda/stop jak w PL).
        "Make {target} a drink exactly as they like it and serve it with a bow.",
        "Tell {target} in one minute what you are grateful to them for today.",
        "Slow-dance with {target} to one song, if they agree.",
        "Write {target} a short note and hide it where they will find it tomorrow.",
        "Massage {target}'s hands for a minute, asking about pressure, if they agree.",
        "Invent a royal title for {target} for tonight and use it until the round ends.",
        "Show {target} a photo that reminds you of your best day together.",
        "Hug {target} for a minute in silence, if they agree; stop ends it at once.",
        "Plan one small date with {target} this week and put it in the calendar.",
        "Give {target} a compliment they have never heard from you before.",
        "Give {target} a one-minute shoulder massage, only if they consent.",
        "Choose the song of the evening with {target} and listen to it to the end, phones away."
    )

    fun chemiaCardId(index: Int): String = "chemia-" + Math.floorMod(index, ChemiaGame.cards.size)

    fun royalCardId(type: RoyalTaskType, index: Int): String =
        (if (type == RoyalTaskType.TRUTH) "royal-truth-" else "royal-dare-") +
            Math.floorMod(index, RoyalTruth.cards(type).size)

    /** Karta CHEMIA po indeksie; english=false albo brak tłumaczenia = polski oryginał. */
    fun chemia(index: Int, english: Boolean, translations: List<String> = chemiaEn): String {
        val position = Math.floorMod(index, ChemiaGame.cards.size)
        if (!english) return ChemiaGame.cards[position]
        return translations.getOrNull(position)?.takeIf { it.isNotBlank() }
            ?: ChemiaGame.cards[position]
    }

    /** Karta Royal Truth (z {target} do podstawienia w UI); fallback jak wyżej. */
    fun royal(
        type: RoyalTaskType,
        index: Int,
        english: Boolean,
        translations: List<String> = if (type == RoyalTaskType.TRUTH) royalTruthEn else royalDareEn
    ): String {
        val polish = RoyalTruth.cards(type)
        val position = Math.floorMod(index, polish.size)
        if (!english) return polish[position]
        return translations.getOrNull(position)?.takeIf { it.isNotBlank() } ?: polish[position]
    }

    /** Tekst karty po id; nieznane id zwraca null zamiast zgadywać. */
    fun textForId(id: String, english: Boolean): String? {
        val parts = id.split("-")
        return when {
            parts.size == 2 && parts[0] == "chemia" ->
                parts[1].toIntOrNull()?.let { chemia(it, english) }
            parts.size == 3 && parts[0] == "royal" && parts[1] == "truth" ->
                parts[2].toIntOrNull()?.let { royal(RoyalTaskType.TRUTH, it, english) }
            parts.size == 3 && parts[0] == "royal" && parts[1] == "dare" ->
                parts[2].toIntOrNull()?.let { royal(RoyalTaskType.DARE, it, english) }
            else -> null
        }
    }

    /** Etykieta HEAT w obu językach (progi jak ChemiaGame.heatLabel). */
    fun chemiaHeatLabel(heat: Int, english: Boolean): String {
        if (!english) return ChemiaGame.heatLabel(heat)
        return when {
            heat < 25 -> "Warm-up"
            heat < 50 -> "Sparks"
            heat < 75 -> "Hot"
            heat < 100 -> "Very hot"
            else -> "Maximum 🔥"
        }
    }
}
