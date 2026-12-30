package pl.mojealterego.gradlapar.domain

// Punkt 58 AAA: angielskie wersje treści paneli z punktów 45-53
// (Mapa Granic, Pięć Zmysłów, Kupony 52 randek, Dziennik
// wdzięczności), wzorem CardTranslations/CatalogTranslations:
// tłumaczenie po indeksie/id, fallback do polskiego oryginału przy
// braku wpisu. Nagłówki paneli i zasady gier są w GameStrings (UI).
// Czysta domena, bez zmiany schematu v9 ani id treści.

object PanelTranslations {

    // --- Mapa Granic (punkt 45): obszary w kolejności BoundaryMap.areas ---
    val boundaryAreasEn: List<String> = listOf(
        "Hugging and holding hands",
        "Kisses",
        "Shoulder and back massage",
        "Dancing together at home",
        "Compliments and tender words",
        "A bath or shower together",
        "Falling asleep cuddled up",
        "Photos just for the two of you",
        "Surprises and small gifts",
        "Talking about fantasies",
        "Dressing up and role play",
        "Going on a date outside the home"
    )

    fun boundaryArea(index: Int, english: Boolean): String =
        if (english) boundaryAreasEn.getOrNull(index)?.takeIf { it.isNotBlank() }
            ?: BoundaryMap.areas.getOrElse(index) { "" }
        else BoundaryMap.areas.getOrElse(index) { "" }

    fun comfortLabel(level: ComfortLevel, english: Boolean): String =
        if (!english) level.label else when (level) {
            ComfortLevel.STOP -> "Stop"
            ComfortLevel.MAYBE -> "Maybe — let's talk"
            ComfortLevel.YES -> "Yes"
        }

    // --- Pięć Zmysłów (punkt 46): etykiety i karty po indeksie talii ---
    fun senseLabel(sense: Sense, english: Boolean): String =
        if (!english) sense.label else when (sense) {
            Sense.SIGHT -> "Sight"
            Sense.HEARING -> "Hearing"
            Sense.TOUCH -> "Touch"
            Sense.TASTE -> "Taste"
            Sense.SMELL -> "Smell"
        }

    val senseCardsEn: Map<Sense, List<String>> = mapOf(
        Sense.SIGHT to listOf(
            "Look into each other's eyes for a minute, without words. Smiling is allowed.",
            "Tell your partner what you like most about their smile.",
            "Light a candle and watch only its flame for a while.",
            "Show each other your favourite phone photo and say why.",
            "Notice three colours in the room that remind you of a good memory.",
            "Sit opposite each other and mirror each other's expressions for a minute."
        ),
        Sense.HEARING to listOf(
            "Listen to one song together with your eyes closed.",
            "Whisper to each other the nicest thing from today.",
            "For a minute, listen only to the sounds of home and street. What do you hear?",
            "Read a short poem or a fragment of a book aloud to each other.",
            "Hum a tune you both know and finish it together.",
            "Say one sentence to each other that you would like to hear more often."
        ),
        Sense.TOUCH to listOf(
            "Hold hands for a minute, in silence.",
            "A gentle hand massage: first one of you, then the other.",
            "Hug for a full minute, no rush.",
            "With eyes closed, guess the object your partner puts in your hand.",
            "Stroke hair or shoulders for a minute — only if you both want to.",
            "Sit back to back and feel your shared breathing."
        ),
        Sense.TASTE to listOf(
            "Taste something sweet together and describe it like food critics.",
            "Make each other your favourite warm drink.",
            "With eyes closed, guess the fruit the other person serves.",
            "Prepare a small snack together from what is in the kitchen.",
            "Talk about a taste that reminds you of a holiday together.",
            "Tea or juice tasting: rate each one from 1 to 10."
        ),
        Sense.SMELL to listOf(
            "Smell your favourite perfume or oil together and describe the associations.",
            "Brew tea and for a while breathe in only its scent.",
            "Find three scents at home that you like and show them to each other.",
            "Talk about a scent that reminds you of childhood.",
            "Light incense or a scented candle for the length of one song.",
            "Step onto the balcony or to a window and name the scents of the evening."
        )
    )

    fun senseCard(sense: Sense, index: Int, english: Boolean): String {
        if (!english) return FiveSenses.card(sense, index)
        val deck = senseCardsEn[sense].orEmpty()
        if (deck.isEmpty()) return FiveSenses.card(sense, index)
        return deck[((index % deck.size) + deck.size) % deck.size]
    }

    // --- Kupony 52 randek (punkt 47): motyw i tekst po id kuponu ---
    val couponThemesEn: Map<String, String> = mapOf(
        "Spacer" to "Walk",
        "Kuchnia" to "Kitchen",
        "Film" to "Film",
        "Muzyka" to "Music",
        "Relaks" to "Relax",
        "Zabawa" to "Play",
        "Wspomnienia" to "Memories",
        "Przyroda" to "Nature",
        "Kreatywność" to "Creativity",
        "Rozmowa" to "Conversation",
        "Niespodzianka" to "Surprise",
        "Sport" to "Sport",
        "Dom" to "Home"
    )

    val couponTextsEn: List<String> = listOf(
        // Spacer
        "A sunset walk along your favourite route.",
        "A walk to a place you have never been together.",
        "An evening walk with hot tea in a flask.",
        "A walk and a phone photo session: portraits of each other.",
        // Kuchnia
        "Dinner from a menu made only of what is in the fridge.",
        "Cooking a dish from a new recipe together.",
        "Breakfast in bed — the cook chosen by lot.",
        "Dessert tasting: three sweets, rated together.",
        // Film
        "Film night: each of you picks one film from childhood.",
        "A marathon of short animated films with popcorn.",
        "A film neither of you has seen — draw the genre.",
        "Home cinema: blankets, candles and favourite snacks.",
        // Muzyka
        "A playlist from your beginnings and dancing in the kitchen.",
        "Each of you shows three songs you discovered recently.",
        "An evening of live music only, from online concerts.",
        "Singing together along to favourite choruses.",
        // Relaks
        "A bath or shower by candlelight with calm music.",
        "Shoulder and back massage — 10 minutes each.",
        "A phone-free evening, the whole evening.",
        "Tea, blankets and reading aloud to each other.",
        // Zabawa
        "A board-game evening with honey tea.",
        "A tournament in a game you have not played for ages.",
        "Doing a jigsaw puzzle together to music.",
        "A contest for the funniest face photo.",
        // Wspomnienia
        "Looking through old photos and telling their stories.",
        "A map of your places: mark where you have been together.",
        "A letter to yourselves in a year — hide it together.",
        "Stories of your first meeting, each your own version.",
        // Przyroda
        "A picnic on a blanket — in the park or in the living room.",
        "Stargazing from the balcony or the yard.",
        "A bike trip to a green place nearby.",
        "Collecting leaves or stones as a shared keepsake.",
        // Kreatywność
        "Draw portraits of each other — no judging.",
        "An artistic phone photo together with props from home.",
        "Write a short story, one sentence at a time in turns.",
        "Build a tower from whatever is at hand. A record to beat.",
        // Rozmowa
        "Three questions you have never asked each other.",
        "A conversation about dreams for the coming year.",
        "Each of you tells about a day you would live again.",
        "A gratitude evening: five things each that you are thankful for.",
        // Niespodzianka
        "One of you plans the whole evening in secret.",
        "A small gift up to an agreed amount, presented with ceremony.",
        "Draw a place from the local map and go there.",
        "An exchange coupon: today you choose, tomorrow I do.",
        // Sport
        "Gymnastics or yoga together from an instructional video.",
        "A brisk walk: 30 minutes without stopping.",
        "Badminton, frisbee or ball in the park.",
        "Learning a simple dance routine from the internet.",
        // Dom
        "Rearranging one corner of the flat, as a trial.",
        "Planting a plant together and giving it a name.",
        "Sorting photos and choosing ten to print.",
        "An evening by candlelight without screens, just conversation."
    )

    fun couponTitle(coupon: DateCoupon, english: Boolean): String {
        if (!english) return coupon.title
        val theme = couponThemesEn[coupon.theme] ?: return coupon.title
        val number = coupon.title.substringAfterLast(' ', "")
        return if (number.isNotEmpty()) "$theme $number" else theme
    }

    fun couponText(coupon: DateCoupon, english: Boolean): String {
        if (!english) return coupon.text
        val index = DateCoupons.coupons.indexOfFirst { it.id == coupon.id }
        return couponTextsEn.getOrNull(index)?.takeIf { it.isNotBlank() } ?: coupon.text
    }

    // --- Dziennik wdzięczności (punkt 50): podpowiedzi dnia ---
    val gratitudePromptsEn: List<String> = listOf(
        "What are you most grateful to the other person for today?",
        "Which small thing from today do you want to remember?",
        "When today did you feel truly heard?",
        "What did the other person do today that lifted your mood?",
        "Which shared moment from this week are you grateful for?",
        "What do you especially appreciate about the other person today?",
        "Which tender gesture from today do you want to repeat tomorrow?",
        "What went better than usual for you two today?",
        "What can you thank yourself for in this relationship?",
        "Which conversation from today stays with you longer?",
        "What made you feel closer today?",
        "Which small plan for tomorrow makes you happiest?",
        "For which trait of the other person do you thank fate today?",
        "What was your small victory today?"
    )

    fun gratitudePrompt(epochDay: Long, english: Boolean): String {
        if (!english) return GratitudeJournal.promptFor(epochDay)
        val index = Math.floorMod(epochDay, gratitudePromptsEn.size.toLong()).toInt()
        return gratitudePromptsEn.getOrNull(index) ?: GratitudeJournal.promptFor(epochDay)
    }
}
