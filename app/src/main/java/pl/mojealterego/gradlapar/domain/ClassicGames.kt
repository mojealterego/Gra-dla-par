package pl.mojealterego.gradlapar.domain

// Punkty 100-103 AAA: klasyczne gry dla par i grup, których brakowało jako
// PEŁNYCH gier (logika + UI + wynik), oraz talie grywalne dla pozycji
// Biblioteki, które wcześniej były tylko opisem. Generyczne mechaniki,
// oryginalna subtelna treść PL/EN, zgoda i pominięcie bez kary wszędzie.
// Czysta domena, schema v9/id kart/nagrody bez zmian.
// Punkt 110: każda talia pogłębiona do min. 24 kart PL/EN (Kalambury 36),
// Punkt 123: talie klasyczne pogłębione o +12 kart (36, Kalambury 48),
// bez duplikatów, balans łagodne -> odważniejsze, nic wulgarnego.
// Punkt 139: 5 krótkich par near-dubletów przepisanych (role/masaz/
// pytanie-dnia/wyzwania/czekolada) — bez wyjątków w DeckUniqueness.

/** Karta dwujęzyczna; UI wybiera język, domena nie zna AppLanguage. */
data class BiCard(val pl: String, val en: String) {
    fun text(polish: Boolean): String = if (polish) pl else en
}

private fun cards(vararg pairs: Pair<String, String>): List<BiCard> =
    pairs.map { BiCard(it.first, it.second) }

// ---------------------------------------------------------------- Prawda czy Wyzwanie
object TruthOrDareGame {
    val truths: List<BiCard> = cards(
        "Jaka była Twoja pierwsza myśl, gdy mnie zobaczyłeś/aś?" to "What was your first thought when you saw me?",
        "Który nasz wspólny moment odtwarzasz w głowie najczęściej?" to "Which moment of ours do you replay most often?",
        "Czego najbardziej się wstydzisz, a chcesz, żebym wiedział/a?" to "What embarrasses you most that you want me to know?",
        "Jaka drobna rzecz, którą robię, zawsze poprawia Ci humor?" to "What small thing I do always lifts your mood?",
        "Gdybyśmy mieli jeden wolny dzień bez planu, co byś wybrał/a?" to "With one free day and no plan, what would you choose?",
        "Który komplement ode mnie pamiętasz do dziś?" to "Which compliment from me do you still remember?",
        "Co w naszym związku chcesz pielęgnować najbardziej?" to "What in our relationship do you want to nurture most?",
        "Jaka piosenka kojarzy Ci się z nami i dlaczego?" to "Which song reminds you of us, and why?",
        "Czego nauczyłeś/aś się o sobie dzięki nam?" to "What have you learned about yourself thanks to us?",
        "Które miejsce chcesz odwiedzić ze mną jeszcze raz?" to "Which place do you want to visit with me again?",
        "Co robisz, gdy tęsknisz, a nie możesz zadzwonić?" to "What do you do when you miss me and cannot call?",
        "Jaki był najśmieszniejszy moment naszego poznania?" to "What was the funniest moment when we met?",
        // Punkt 110: pogłębienie talii (łagodne -> odważniejsze, bez wulgarności).
        "Jaka drobna uprzejmość z mojej strony pamiętasz do dziś?" to "What small kindness of mine do you still remember?",
        "Który nasz nawyk domowy najbardziej lubisz?" to "Which of our home habits do you like most?",
        "Gdybyśmy mogli powtórzyć jeden dzień, który byś wybrał/a?" to "If we could repeat one day, which would you choose?",
        "Czego chciałbyś/chciałabyś nauczyć się razem ze mną?" to "What would you like to learn together with me?",
        "Jaki prezent ode mnie sprawił Ci najwięcej radości?" to "Which gift from me brought you the most joy?",
        "Co najbardziej cenisz w tym, jak rozmawiamy?" to "What do you value most in how we talk?",
        "Które moje zdanie wraca do Ciebie w trudnych chwilach?" to "Which of my sentences comes back to you in hard moments?",
        "Jak wyobrażasz nas sobie za dziesięć lat?" to "How do you imagine us in ten years?",
        "Czego o mnie wciąż jesteś ciekawy/a?" to "What about me are you still curious about?",
        "Kiedy ostatnio poczułeś/aś, że naprawdę Cię słucham?" to "When did you last feel I truly listen to you?",
        "Jaki mój gest sprawia, że czujesz się najbardziej kochany/a?" to "Which of my gestures makes you feel most loved?",
        "Co chciałbyś/chciałabyś, żebym robił/a częściej, gdy jesteśmy sami?" to "What would you like me to do more often when we are alone?"
    ) + ClassicCards123.truths
    val dares: List<BiCard> = cards(
        "Zatańcz ze mną do wymyślonej melodii przez minutę." to "Dance with me to an invented tune for a minute.",
        "Powiedz mi trzy rzeczy, które we mnie lubisz, patrząc w oczy." to "Tell me three things you like about me, looking into my eyes.",
        "Zrób mi herbatę albo inny napój dokładnie tak, jak lubię." to "Make me tea or another drink exactly how I like it.",
        "Naśladuj mnie przez 30 sekund — życzliwie." to "Imitate me for 30 seconds — kindly.",
        "Zaśpiewaj refren piosenki, która kojarzy Ci się ze mną." to "Sing the chorus of a song that reminds you of me.",
        "Przytul mnie tak długo, aż powiem stop." to "Hold me until I say stop.",
        "Wymyśl dla nas nazwę koktajlu i opisz jego smak." to "Invent a cocktail name for us and describe its taste.",
        "Pokaż bez słów, jak wygląda Twój idealny wieczór ze mną." to "Show without words your ideal evening with me.",
        "Napisz na kartce jedno zdanie o nas i schowaj do portfela." to "Write one sentence about us and keep it in your wallet.",
        "Zrób mi 2-minutowy masaż dłoni, jeśli się zgadzam." to "Give me a 2-minute hand massage, if I agree.",
        "Opowiedz naszą historię w 30 sekund jak zwiastun filmu." to "Tell our story in 30 seconds like a film trailer.",
        "Wybierz piosenkę i dedykuj mi ją jednym zdaniem." to "Pick a song and dedicate it to me in one sentence.",
        // Punkt 110: pogłębienie talii (łagodne -> odważniejsze, zgoda zawsze wymagana).
        "Narysuj mnie w 30 sekund, bez odrywania długopisu." to "Draw me in 30 seconds without lifting the pen.",
        "Opowiedz dowcip, który zawsze Cię śmieszy." to "Tell a joke that always makes you laugh.",
        "Ułóż czterowiersz o nas, choćby niedoskonały." to "Compose a four-line poem about us, however imperfect.",
        "Pokaż zdjęcie w telefonie, które kojarzy Ci się ze mną." to "Show a photo on your phone that reminds you of me.",
        "Zaplanuj naszą następną randkę w trzech zdaniach." to "Plan our next date in three sentences.",
        "Powiedz mi komplement, którego jeszcze nigdy nie słyszałem/am." to "Give me a compliment I have never heard before.",
        "Zatańcz ze mną powolny taniec bez muzyki, jeśli się zgadzam." to "Slow-dance with me without music, if I agree.",
        "Szeptem powiedz mi, za co jesteś dziś wdzięczny/a." to "Whisper what you are grateful for today.",
        "Patrz mi w oczy przez minutę, bez słów, jeśli się zgadzam." to "Look into my eyes for a minute, wordlessly, if I agree.",
        "Wymyśl dla mnie czułe przezwisko i uzasadnij je." to "Invent an affectionate nickname for me and explain it.",
        "Rozmasuj mi barki powoli, odliczając do stu, tylko jeśli wyrażę zgodę." to "Massage my shoulders slowly while counting to a hundred, only if I consent.",
        "Powiedz, co zrobisz dla mnie jutro rano, i dotrzymaj słowa." to "Say what you will do for me tomorrow morning, and keep your word."
    ) + ClassicCards123.dares
}

enum class TruthDareChoice { TRUTH, DARE }

data class TruthOrDareSession(
    val playerNames: List<String>,
    val turn: Int = 0,
    val choice: TruthDareChoice? = null,
    val cardIndex: Int = 0,
    val hearts: List<Int> = playerNames.map { 0 },
    val done: Int = 0,
    val skipped: Int = 0
) {
    init { require(playerNames.size in 2..8) { "2-8 players" } }
    val activePlayer: String get() = playerNames[turn % playerNames.size]
    val currentCard: BiCard? get() = when (choice) {
        TruthDareChoice.TRUTH -> TruthOrDareGame.truths[cardIndex % TruthOrDareGame.truths.size]
        TruthDareChoice.DARE -> TruthOrDareGame.dares[cardIndex % TruthOrDareGame.dares.size]
        null -> null
    }
    fun choose(c: TruthDareChoice): TruthOrDareSession =
        if (choice != null) this else copy(choice = c)
    fun complete(): TruthOrDareSession {
        if (choice == null) return this
        val idx = turn % playerNames.size
        return copy(turn = turn + 1, choice = null, cardIndex = cardIndex + 1,
            hearts = hearts.mapIndexed { i, h -> if (i == idx) h + 2 else h }, done = done + 1)
    }
    fun skip(): TruthOrDareSession =
        if (choice == null) this else copy(turn = turn + 1, choice = null,
            cardIndex = cardIndex + 1, skipped = skipped + 1)
    val winner: String? get() {
        val max = hearts.maxOrNull() ?: return null
        return if (hearts.count { it == max } == 1 && max > 0)
            playerNames[hearts.indexOf(max)] else null
    }
}

// ---------------------------------------------------------------- Butelka
object BottleGame {
    val tasks: List<BiCard> = cards(
        "Wskazana osoba wybiera: prawda czy wyzwanie z talii klasycznej." to "The chosen person picks truth or dare from the classic deck.",
        "Wskazana osoba mówi jeden komplement osobie po lewej." to "The chosen person compliments the person on their left.",
        "Wskazana osoba opowiada najmilszą wspólną historię w minutę." to "The chosen person tells a favourite shared story in a minute.",
        "Wskazana osoba wybiera piosenkę na następne 3 minuty." to "The chosen person picks the song for the next 3 minutes.",
        "Wskazana osoba proponuje toast za wszystkich obecnych." to "The chosen person proposes a toast to everyone present.",
        "Wskazana osoba pokazuje bez słów swój nastrój; reszta zgaduje." to "The chosen person mimes their mood; others guess.",
        "Wskazana osoba wybiera, kto kręci następny." to "The chosen person chooses who spins next.",
        "Wskazana osoba dzieli się jednym życzeniem na ten wieczór." to "The chosen person shares one wish for this evening.",
        // Punkt 110: pogłębienie talii (łagodne -> odważniejsze, pominięcie bez kary).
        "Wskazana osoba opowiada najzabawniejszą historię z dzieciństwa." to "The chosen person tells their funniest childhood story.",
        "Wskazana osoba wybiera temat rozmowy na 2 minuty." to "The chosen person picks a conversation topic for 2 minutes.",
        "Wskazana osoba mówi, co najbardziej lubi w osobie po prawej." to "The chosen person says what they like most about the person on their right.",
        "Wskazana osoba pokazuje swój ulubiony krok taneczny." to "The chosen person shows their favourite dance step.",
        "Wskazana osoba zgaduje ulubioną piosenkę kręcącego." to "The chosen person guesses the spinner's favourite song.",
        "Wskazana osoba wymyśla toast wierszem." to "The chosen person invents a rhyming toast.",
        "Wskazana osoba opowiada o miejscu, które chce odwiedzić." to "The chosen person talks about a place they want to visit.",
        "Wskazana osoba wybiera, kto dostanie następny komplement." to "The chosen person chooses who gets the next compliment.",
        "Wskazana osoba naśladuje znaną postać; reszta zgaduje." to "The chosen person imitates a famous character; others guess.",
        "Wskazana osoba dzieli się małym marzeniem na ten rok." to "The chosen person shares a small dream for this year.",
        "Wskazana osoba mówi jedno zdanie w obcym języku." to "The chosen person says one sentence in a foreign language.",
        "Wskazana osoba wybiera przekąskę dla wszystkich." to "The chosen person picks a snack for everyone.",
        "Wskazana osoba opowiada o najlepszym prezencie, jaki dostała." to "The chosen person tells about the best gift they ever got.",
        "Wskazana osoba zaprasza kogoś do wspólnego zdjęcia." to "The chosen person invites someone for a photo together.",
        "Wskazana osoba mówi, za co jest dziś wdzięczna." to "The chosen person says what they are grateful for today.",
        "Wskazana osoba wybiera finałową piosenkę wieczoru." to "The chosen person picks the evening's finale song."
    ) + ClassicCards123.bottle
}

data class BottleSession(
    val playerNames: List<String>,
    val spinner: Int = 0,
    val target: Int? = null,
    val taskIndex: Int = 0,
    val hearts: List<Int> = playerNames.map { 0 },
    val spins: Int = 0
) {
    init { require(playerNames.size in 2..8) { "2-8 players" } }
    val currentTask: BiCard get() = BottleGame.tasks[taskIndex % BottleGame.tasks.size]
    /** Deterministyczny obrót z seeda; butelka nigdy nie wskazuje kręcącego. */
    fun spin(seed: Long): BottleSession {
        val others = playerNames.indices.filter { it != spinner % playerNames.size }
        val pick = others[(((seed % others.size) + others.size) % others.size).toInt()]
        return copy(target = pick, spins = spins + 1)
    }
    fun complete(): BottleSession {
        val t = target ?: return this
        return copy(spinner = t, target = null, taskIndex = taskIndex + 1,
            hearts = hearts.mapIndexed { i, h -> if (i == t) h + 1 else h })
    }
    fun skip(): BottleSession {
        val t = target ?: return this
        return copy(spinner = t, target = null, taskIndex = taskIndex + 1)
    }
}

// ---------------------------------------------------------------- Kalambury
object CharadesGame {
    val prompts: List<BiCard> = cards(
        "Pierwsza randka" to "First date", "Taniec w kuchni" to "Dancing in the kitchen",
        "Zgubiony parasol" to "Lost umbrella", "Serenada pod oknem" to "Serenade under a window",
        "Gotowanie we dwoje" to "Cooking together", "Zachód słońca" to "Sunset",
        "List miłosny" to "Love letter", "Piknik w parku" to "Picnic in the park",
        "Fotograf na weselu" to "Wedding photographer", "Kot i kłębek wełny" to "Cat and a ball of yarn",
        "Pociąg do Krakowa" to "Train to Krakow", "Tort urodzinowy" to "Birthday cake",
        "Deszcz i jedna parasolka" to "Rain and one umbrella", "Kino pod gwiazdami" to "Cinema under the stars",
        "Pierwszy śnieg" to "First snow", "Kawa o świcie" to "Coffee at dawn",
        "Balon na gorące powietrze" to "Hot-air balloon", "Stary gramofon" to "Old gramophone",
        "Spacer brzegiem morza" to "Walk by the sea", "Zgubione klucze" to "Lost keys",
        "Ogród różany" to "Rose garden", "Nocny pociąg" to "Night train",
        "Malarz i modelka" to "Painter and model", "Fajerwerki" to "Fireworks",
        // Punkt 110: pogłębienie talii (codzienne, romantyczne, przygodowe).
        "Zakochani na moście" to "Lovers on a bridge", "Książka i herbata" to "A book and tea",
        "Rowerowa wycieczka" to "A bicycle trip", "Pieczenie chleba" to "Baking bread",
        "Gwiaździste niebo" to "A starry sky", "Taniec na deszczu" to "Dancing in the rain",
        "Stary zegar" to "An old clock", "List w butelce" to "A message in a bottle",
        "Kwiaciarnia" to "A flower shop", "Ślubny tort" to "A wedding cake",
        "Wędkowanie o świcie" to "Fishing at dawn", "Fotobudka" to "A photo booth"
    ) + ClassicCards123.charades
}

data class CharadesSession(
    val playerNames: List<String>,
    val turn: Int = 0,
    val promptIndex: Int = 0,
    val secondsLeft: Int = 60,
    val running: Boolean = false,
    val hearts: List<Int> = playerNames.map { 0 },
    val guessed: Int = 0,
    val passed: Int = 0
) {
    init { require(playerNames.size in 2..8) { "2-8 players" } }
    val actor: String get() = playerNames[turn % playerNames.size]
    val currentPrompt: BiCard get() = CharadesGame.prompts[promptIndex % CharadesGame.prompts.size]
    fun startRound(seconds: Int = 60): CharadesSession =
        copy(secondsLeft = seconds.coerceIn(15, 300), running = true)
    fun tick(): CharadesSession = when {
        !running -> this
        secondsLeft <= 1 -> copy(secondsLeft = 0, running = false)
        else -> copy(secondsLeft = secondsLeft - 1)
    }
    fun guessedIt(): CharadesSession {
        if (!running && secondsLeft == 0) return this
        val idx = turn % playerNames.size
        return copy(turn = turn + 1, promptIndex = promptIndex + 1, running = false,
            secondsLeft = 60, guessed = guessed + 1,
            hearts = hearts.mapIndexed { i, h -> if (i == idx) h + 2 else h })
    }
    fun pass(): CharadesSession = copy(turn = turn + 1, promptIndex = promptIndex + 1,
        running = false, secondsLeft = 60, passed = passed + 1)
}

// ---------------------------------------------------------------- Quiz dla par / Co wolisz (zgodność odpowiedzi)
data class ChoiceQuestion(val question: BiCard, val a: BiCard, val b: BiCard)

object CoupleQuizGame {
    val questions: List<ChoiceQuestion> = listOf(
        ChoiceQuestion(BiCard("Idealny wieczór to…", "The ideal evening is…"),
            BiCard("Film i koc", "Film and a blanket"), BiCard("Spacer i rozmowa", "A walk and talk")),
        ChoiceQuestion(BiCard("Wakacje marzeń…", "Dream holiday…"),
            BiCard("Morze", "The sea"), BiCard("Góry", "The mountains")),
        ChoiceQuestion(BiCard("Rano wolę…", "In the morning I prefer…"),
            BiCard("Kawę w ciszy", "Coffee in silence"), BiCard("Śniadanie we dwoje", "Breakfast together")),
        ChoiceQuestion(BiCard("Prezent, który cieszy najbardziej…", "The gift that delights most…"),
            BiCard("Wspólne przeżycie", "A shared experience"), BiCard("Rzecz z historią", "An object with a story")),
        ChoiceQuestion(BiCard("W wolny dzień…", "On a free day…"),
            BiCard("Planuję", "I plan"), BiCard("Improwizuję", "I improvise")),
        ChoiceQuestion(BiCard("Muzyka na wieczór…", "Evening music…"),
            BiCard("Jazz i świece", "Jazz and candles"), BiCard("Ulubione hity", "Favourite hits")),
        ChoiceQuestion(BiCard("Dom marzeń…", "Dream home…"),
            BiCard("Mieszkanie w mieście", "City flat"), BiCard("Dom z ogrodem", "House with a garden")),
        ChoiceQuestion(BiCard("Po ciężkim dniu…", "After a hard day…"),
            BiCard("Rozmowa", "Talking"), BiCard("Cisza i bliskość", "Silence and closeness")),
        ChoiceQuestion(BiCard("Randka idealna…", "Ideal date…"),
            BiCard("Kolacja", "Dinner"), BiCard("Wspólna przygoda", "A shared adventure")),
        ChoiceQuestion(BiCard("Zdjęcia…", "Photos…"),
            BiCard("Robię dużo", "I take many"), BiCard("Przeżywam bez aparatu", "I live it without a camera")),
        ChoiceQuestion(BiCard("Słodkie…", "Sweet things…"),
            BiCard("Czekolada", "Chocolate"), BiCard("Owoce", "Fruit")),
        ChoiceQuestion(BiCard("Wieczór z przyjaciółmi czy we dwoje?", "Evening with friends or just us?"),
            BiCard("Z przyjaciółmi", "With friends"), BiCard("We dwoje", "Just us")),
        // Punkt 110: pogłębienie talii (dom, podróże, emocje, plany).
        ChoiceQuestion(BiCard("Niedziela idealna…", "The ideal Sunday…"),
            BiCard("Długie śniadanie", "A long breakfast"), BiCard("Wycieczka za miasto", "A trip out of town")),
        ChoiceQuestion(BiCard("Podróżujemy…", "We travel…"),
            BiCard("Pociągiem", "By train"), BiCard("Samochodem", "By car")),
        ChoiceQuestion(BiCard("Gdy się różnimy…", "When we disagree…"),
            BiCard("Rozmawiamy od razu", "We talk at once"), BiCard("Najpierw ochłonąć", "Cool down first")),
        ChoiceQuestion(BiCard("Pamiątka z wyjazdu…", "A souvenir from a trip…"),
            BiCard("Zdjęcie", "A photo"), BiCard("Drobiazg z targu", "A trinket from a market")),
        ChoiceQuestion(BiCard("Wieczorna rutyna…", "Evening routine…"),
            BiCard("Książka", "A book"), BiCard("Serial we dwoje", "A series together")),
        ChoiceQuestion(BiCard("Święta…", "Holidays…"),
            BiCard("U rodziny", "With family"), BiCard("Tylko my dwoje", "Just the two of us")),
        ChoiceQuestion(BiCard("Na deszczowy dzień…", "For a rainy day…"),
            BiCard("Planszówka", "A board game"), BiCard("Gotowanie razem", "Cooking together")),
        ChoiceQuestion(BiCard("Marzenie do spełnienia…", "A dream to fulfil…"),
            BiCard("Daleka podróż", "A faraway journey"), BiCard("Własny kąt", "A place of our own")),
        ChoiceQuestion(BiCard("Komplement wolę…", "I prefer a compliment…"),
            BiCard("Słowami", "In words"), BiCard("Gestem", "As a gesture")),
        ChoiceQuestion(BiCard("Rocznica…", "Anniversary…"),
            BiCard("Wyjście", "Going out"), BiCard("Wieczór w domu", "An evening at home")),
        ChoiceQuestion(BiCard("Uczę się najlepiej…", "I learn best…"),
            BiCard("Przez praktykę", "By doing"), BiCard("Z książek", "From books")),
        ChoiceQuestion(BiCard("Za dziesięć lat…", "In ten years…"),
            BiCard("To samo miasto", "The same city"), BiCard("Nowe miejsce", "A new place"))
    ) + ClassicCards123.quiz
}

object WouldYouRatherGame {
    val questions: List<ChoiceQuestion> = listOf(
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Znać wszystkie języki", "Know every language"), BiCard("Grać na każdym instrumencie", "Play every instrument")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Podróż w przeszłość", "Travel to the past"), BiCard("Podróż w przyszłość", "Travel to the future")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Mieszkać nad morzem", "Live by the sea"), BiCard("Mieszkać w górach", "Live in the mountains")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Zawsze wstawać o świcie", "Always wake at dawn"), BiCard("Zawsze kłaść się o północy", "Always sleep at midnight")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Czytać w myślach", "Read minds"), BiCard("Być niewidzialnym/ą", "Be invisible")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Rok bez telefonu", "A year without a phone"), BiCard("Rok bez telewizji i filmów", "A year without TV and films")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Tańczyć jak profesjonalista", "Dance like a professional"), BiCard("Śpiewać jak gwiazda", "Sing like a star")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Własny ogród", "Your own garden"), BiCard("Własna biblioteka", "Your own library")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Kawa o każdej porze", "Coffee any time"), BiCard("Herbata o każdej porze", "Tea any time")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Jeden wielki wyjazd rocznie", "One big trip a year"), BiCard("Wiele małych wypadów", "Many small trips")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Znać datę każdego ważnego wydarzenia", "Know every important date ahead"), BiCard("Żyć bez kalendarza", "Live without a calendar")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Mówić szeptem przez tydzień", "Whisper for a week"), BiCard("Śpiewać zamiast mówić przez dzień", "Sing instead of speaking for a day")),
        // Punkt 110: pogłębienie talii (wyobraźnia, codzienność, para).
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Latać jak ptak", "Fly like a bird"), BiCard("Pływać jak delfin", "Swim like a dolphin")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Zawsze mieć czas na drzemkę", "Always have time for a nap"), BiCard("Nigdy nie czuć zmęczenia", "Never feel tired")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Mieszkać w latarni morskiej", "Live in a lighthouse"), BiCard("Mieszkać w domku na drzewie", "Live in a treehouse")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Znać odpowiedź na każde pytanie", "Know the answer to every question"), BiCard("Zadawać najlepsze pytania", "Ask the best questions")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Śniadanie do łóżka co tydzień", "Breakfast in bed every week"), BiCard("Kolacja przy świecach co tydzień", "A candlelit dinner every week")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Tańczyć na każdej imprezie", "Dance at every party"), BiCard("Być najlepszym słuchaczem", "Be the best listener")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Własny ogród warzywny", "Your own vegetable garden"), BiCard("Własna pasieka", "Your own beehive")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Podróż balonem", "A balloon ride"), BiCard("Rejs żaglówką", "A sailing trip")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Pamiętać każdy sen", "Remember every dream"), BiCard("Śnić tylko miłe sny", "Dream only pleasant dreams")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Mówić komplementy bez końca", "Give endless compliments"), BiCard("Słyszeć komplementy bez końca", "Hear endless compliments")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Rok wiecznej wiosny", "A year of eternal spring"), BiCard("Rok wiecznej jesieni", "A year of eternal autumn")),
        ChoiceQuestion(BiCard("Co wolisz?", "Would you rather?"),
            BiCard("Wspólny pamiętnik", "A shared diary"), BiCard("Wspólny album zdjęć", "A shared photo album"))
    ) + ClassicCards123.wouldYouRather
}

/** Sesja zgodności: oboje odpowiadają A/B, zgodność = serca i procent. */
data class ChoiceMatchSession(
    val questions: List<ChoiceQuestion>,
    val index: Int = 0,
    val answers: List<Boolean?> = listOf(null, null),
    val matches: Int = 0,
    val rounds: Int = 0
) {
    val current: ChoiceQuestion get() = questions[index % questions.size]
    val bothAnswered: Boolean get() = answers.all { it != null }
    val matched: Boolean? get() = if (bothAnswered) answers[0] == answers[1] else null
    val matchPercent: Int get() = if (rounds == 0) 0 else matches * 100 / rounds
    fun answer(player: Int, choseA: Boolean): ChoiceMatchSession {
        require(player in 0..1) { "player 0 or 1" }
        if (answers[player] != null) return this
        return copy(answers = answers.mapIndexed { i, a -> if (i == player) choseA else a })
    }
    fun next(): ChoiceMatchSession {
        if (!bothAnswered) return this
        return copy(index = index + 1, answers = listOf(null, null),
            matches = matches + if (answers[0] == answers[1]) 1 else 0, rounds = rounds + 1)
    }
    fun skip(): ChoiceMatchSession =
        copy(index = index + 1, answers = listOf(null, null))
}

// ---------------------------------------------------------------- Dwie prawdy, jedno kłamstwo
data class TwoTruthsRound(val statements: List<BiCard>, val lieIndex: Int) {
    init { require(statements.size == 3 && lieIndex in 0..2) { "3 statements, lie 0-2" } }
}

object TwoTruthsGame {
    val rounds: List<TwoTruthsRound> = listOf(
        TwoTruthsRound(cards(
            "Znam na pamięć numer telefonu z dzieciństwa." to "I know my childhood phone number by heart.",
            "Nigdy nie zgubiłem/am się w obcym mieście." to "I have never got lost in a foreign city.",
            "Umiem gwizdać melodię z ulubionego filmu." to "I can whistle the tune from my favourite film."), 1),
        TwoTruthsRound(cards(
            "Mam zdjęcie, którego nigdy nikomu nie pokazałem/am." to "I have a photo I have never shown anyone.",
            "Zawsze wstaję przed budzikiem." to "I always wake before the alarm.",
            "Potrafię upiec ciasto bez przepisu." to "I can bake a cake without a recipe."), 1),
        TwoTruthsRound(cards(
            "Byłem/am na koncercie, który zmienił mój gust." to "I went to a concert that changed my taste.",
            "Nigdy nie zasnąłem/am w kinie." to "I have never fallen asleep in a cinema.",
            "Mam ulubiony kubek i tylko z niego piję kawę." to "I have a favourite mug and drink coffee only from it."), 1),
        TwoTruthsRound(cards(
            "Znam imiona wszystkich sąsiadów z klatki." to "I know all my neighbours' names.",
            "Umiem zawiązać krawat bez lustra." to "I can tie a tie without a mirror.",
            "Przeczytałem/am książkę w jeden dzień." to "I have read a book in one day."), 0),
        TwoTruthsRound(cards(
            "Mam playlistę tylko na deszczowe dni." to "I have a playlist only for rainy days.",
            "Nigdy nie zapomniałem/am o urodzinach bliskiej osoby." to "I have never forgotten a loved one's birthday.",
            "Potrafię rozpoznać piosenkę po trzech nutach." to "I can recognise a song from three notes."), 1),
        TwoTruthsRound(cards(
            "W dzieciństwie miałem/am wymyślonego przyjaciela." to "I had an imaginary friend as a child.",
            "Zawsze pakuję się dzień przed wyjazdem." to "I always pack the day before a trip.",
            "Umiem zrobić origami żurawia." to "I can fold an origami crane."), 1),
        // Punkt 110: pogłębienie talii; pozycja kłamstwa zbilansowana 8/8/8.
        TwoTruthsRound(cards(
            "Nigdy nie jechałem/am pociągiem nocnym." to "I have never taken a night train.",
            "Mam ulubioną ławkę w parku." to "I have a favourite bench in the park.",
            "Umiem rozpoznać zapach deszczu przed burzą." to "I can smell rain before a storm."), 0),
        TwoTruthsRound(cards(
            "Zawsze mam przy sobie długopis." to "I always carry a pen.",
            "Potrafię ugotować zupę z niczego." to "I can cook soup from almost nothing.",
            "Nigdy nie zgubiłem/am parasola." to "I have never lost an umbrella."), 2),
        TwoTruthsRound(cards(
            "Pamiętam imię pierwszego nauczyciela." to "I remember my first teacher's name.",
            "Umiem tańczyć walca." to "I can dance the waltz.",
            "Nigdy nie byłem/am nad morzem zimą." to "I have never been to the seaside in winter."), 2),
        TwoTruthsRound(cards(
            "Mam książkę, do której wracam co roku." to "I have a book I return to every year.",
            "Zawsze pamiętam, gdzie zaparkowałem/am." to "I always remember where I parked.",
            "Potrafię rozpoznać ptaki po śpiewie." to "I can recognise birds by their song."), 1),
        TwoTruthsRound(cards(
            "Nigdy nie zaspałem/am na ważny dzień." to "I have never overslept on an important day.",
            "Lubię kawę bez cukru." to "I like coffee without sugar.",
            "Mam zdjęcie z dzieciństwa w portfelu." to "I keep a childhood photo in my wallet."), 0),
        TwoTruthsRound(cards(
            "Umiem naprawić rower." to "I can fix a bicycle.",
            "Znam tekst ulubionej piosenki na pamięć." to "I know my favourite song by heart.",
            "Nigdy nie jadłem/am śniadania na kolację." to "I have never had breakfast for dinner."), 2),
        TwoTruthsRound(cards(
            "Potrafię zasnąć przy świetle." to "I can fall asleep with the light on.",
            "Nigdy nie pomyliłem/am imion bliskich osób." to "I have never mixed up loved ones' names.",
            "Mam ulubiony kubek do herbaty." to "I have a favourite tea mug."), 1),
        TwoTruthsRound(cards(
            "Nigdy nie byłem/am na weselu." to "I have never been to a wedding.",
            "Umiem gwizdać na palcach." to "I can whistle with my fingers.",
            "Znam drogę do domu bez mapy z każdego miejsca w mieście." to "I can find my way home without a map from anywhere in town."), 0),
        TwoTruthsRound(cards(
            "Mam playlistę na poranne bieganie." to "I have a playlist for morning runs.",
            "Potrafię upiec chleb na zakwasie." to "I can bake sourdough bread.",
            "Nigdy nie zgubiłem/am kluczy." to "I have never lost my keys."), 2),
        TwoTruthsRound(cards(
            "Zawsze czytam ostatnią stronę książki najpierw." to "I always read the last page of a book first.",
            "Lubię zapach starych książek." to "I like the smell of old books.",
            "Umiem złożyć mapę bez zagięć." to "I can fold a map without creases."), 0),
        TwoTruthsRound(cards(
            "Potrafię rozpoznać melodię po pierwszym takcie." to "I can recognise a melody from its first bar.",
            "Mam ulubione drzewo w okolicy." to "I have a favourite tree nearby.",
            "Nigdy nie spóźniłem/am się na pociąg." to "I have never missed a train."), 2),
        TwoTruthsRound(cards(
            "Umiem zrobić idealne naleśniki." to "I can make perfect pancakes.",
            "Zawsze wygrywam w kalambury." to "I always win at charades.",
            "Pamiętam numer pierwszej komórki." to "I remember my first mobile number."), 1),
        TwoTruthsRound(cards(
            "Nigdy nie spałem/am pod namiotem." to "I have never slept in a tent.",
            "Mam kolekcję pocztówek." to "I have a postcard collection.",
            "Potrafię zawiązać sznurowadła jedną ręką." to "I can tie shoelaces with one hand."), 0),
        TwoTruthsRound(cards(
            "Lubię wstawać przed świtem." to "I like getting up before dawn.",
            "Umiem rozpoznać konstelacje gwiazd." to "I can recognise star constellations.",
            "Nigdy nie zapomniałem/am parasola w autobusie." to "I have never left an umbrella on a bus."), 2),
        TwoTruthsRound(cards(
            "Mam ulubiony zapach, który przypomina dom." to "I have a favourite scent that reminds me of home.",
            "Potrafię żonglować trzema piłeczkami." to "I can juggle three balls.",
            "Nigdy nie byłem/am w górach." to "I have never been to the mountains."), 2),
        TwoTruthsRound(cards(
            "Zawsze mam plan B na deszcz." to "I always have a plan B for rain.",
            "Umiem odróżnić zioła po zapachu." to "I can tell herbs apart by smell.",
            "Nigdy nie zgubiłem/am się we własnym mieście." to "I have never got lost in my own city."), 2),
        TwoTruthsRound(cards(
            "Potrafię napisać wiersz w pięć minut." to "I can write a poem in five minutes.",
            "Mam ulubioną kawiarnię." to "I have a favourite café.",
            "Nigdy nie oglądałem/am tego samego filmu dwa razy." to "I have never watched the same film twice."), 0),
        TwoTruthsRound(cards(
            "Nigdy nie jadłem/am kolacji o północy." to "I have never had dinner at midnight.",
            "Umiem rozpoznać piosenkę po intro." to "I can recognise a song by its intro.",
            "Mam notatnik pełen pomysłów." to "I have a notebook full of ideas."), 0)
    ) + ClassicCards123.twoTruths
}

data class TwoTruthsSession(
    val playerNames: List<String>,
    val roundIndex: Int = 0,
    val guess: Int? = null,
    val hearts: List<Int> = playerNames.map { 0 },
    val correct: Int = 0,
    val roundsPlayed: Int = 0
) {
    init { require(playerNames.size in 2..8) { "2-8 players" } }
    val current: TwoTruthsRound get() = TwoTruthsGame.rounds[roundIndex % TwoTruthsGame.rounds.size]
    val guesser: String get() = playerNames[(roundIndex + 1) % playerNames.size]
    fun guess(index: Int): TwoTruthsSession {
        if (guess != null || index !in 0..2) return this
        val ok = index == current.lieIndex
        val g = (roundIndex + 1) % playerNames.size
        return copy(guess = index, correct = correct + if (ok) 1 else 0,
            hearts = hearts.mapIndexed { i, h -> if (ok && i == g) h + 2 else h })
    }
    fun next(): TwoTruthsSession =
        if (guess == null) this else copy(roundIndex = roundIndex + 1, guess = null,
            roundsPlayed = roundsPlayed + 1)
}

// ---------------------------------------------------------------- Słowne Iskry (łańcuch słów)
data class WordDuetSession(
    val playerNames: List<String>,
    val turn: Int = 0,
    val lastWord: String? = null,
    val usedWords: Set<String> = emptySet(),
    val hearts: List<Int> = playerNames.map { 0 },
    val rejected: Int = 0
) {
    init { require(playerNames.size in 2..8) { "2-8 players" } }
    val activePlayer: String get() = playerNames[turn % playerNames.size]
    val requiredLetter: Char? get() = lastWord?.lastOrNull()?.lowercaseChar()
    /** Słowo musi zaczynać się ostatnią literą poprzedniego i nie może się powtarzać. */
    fun play(word: String): WordDuetSession {
        val w = word.trim().lowercase()
        val valid = w.length >= 3 && w.all { it.isLetter() } && w !in usedWords &&
            (requiredLetter == null || w.first() == requiredLetter)
        if (!valid) return copy(rejected = rejected + 1)
        val idx = turn % playerNames.size
        val points = if (w.length >= 7) 3 else if (w.length >= 5) 2 else 1
        return copy(turn = turn + 1, lastWord = w, usedWords = usedWords + w,
            hearts = hearts.mapIndexed { i, h -> if (i == idx) h + points else h })
    }
    fun pass(): WordDuetSession = copy(turn = turn + 1)
}

// ---------------------------------------------------------------- Talie Biblioteki (gry wcześniej tylko opisane)
object LibraryDecks {
    /** id pozycji Biblioteki -> talia kart; każda pozycja staje się grywalna. */
    val decks: Map<String, List<BiCard>> = mapOf(
        "wspomnienia" to cards(
            "Opowiedz wspomnienie, w którym byliśmy szczęśliwi bez powodu." to "Tell a memory where we were happy for no reason.",
            "Które zdjęcie z nami lubisz najbardziej i dlaczego?" to "Which photo of us do you like most, and why?",
            "Wspomnij dzień, który chciałbyś/chciałabyś przeżyć jeszcze raz." to "Recall a day you would love to live again.",
            "Co z naszych początków najbardziej Cię rozczula?" to "What from our beginnings moves you most?",
            "Opowiedz o miejscu, które jest tylko nasze." to "Tell me about a place that is only ours.",
            "Która nasza tradycja powstała przypadkiem?" to "Which of our traditions happened by accident?",
            "Wspomnij podróż, w której zgubiliśmy drogę, ale nie humor." to "Recall a trip where we lost the way but not our humour.",
            "Który wspólny posiłek pamiętasz najlepiej?" to "Which meal together do you remember best?",
            "Opowiedz o dniu, w którym byliśmy z siebie dumni." to "Tell about a day we were proud of ourselves.",
            "Która piosenka przenosi Cię do naszego początku?" to "Which song takes you back to our beginning?",
            "Wspomnij drobiazg, który zachowaliśmy na pamiątkę." to "Recall a small thing we kept as a keepsake.",
            "Kiedy śmialiśmy się tak, że bolał brzuch?" to "When did we laugh until our stomachs hurt?",
            "Który wieczór w domu był lepszy niż wyjście?" to "Which evening at home beat going out?",
            "Opowiedz o pierwszym prezencie, jaki mi dałeś/aś." to "Tell about the first gift you gave me.",
            "Które zdjęcie chciałbyś/chciałabyś oprawić?" to "Which photo would you like to frame?",
            "Wspomnij rozmowę, która coś w nas zmieniła." to "Recall a conversation that changed something in us.",
            "Który spacer pamiętasz najdokładniej?" to "Which walk do you remember most clearly?",
            "Opowiedz o niespodziance, która się udała." to "Tell about a surprise that worked.",
            "Który nasz żart rozumiemy tylko my?" to "Which of our jokes do only we understand?",
            "Wspomnij poranek, który zaczął się idealnie." to "Recall a morning that began perfectly.",
            "Kiedy czułeś/aś, że jesteśmy drużyną?" to "When did you feel we were a team?",
            "Które miejsce z dzieciństwa chcesz mi pokazać?" to "Which place from your childhood do you want to show me?",
            "Opowiedz o dniu, który chcielibyśmy powtórzyć co roku." to "Tell about a day we would repeat every year.",
            "Które wspomnienie chcesz zapisać, żeby nie zniknęło?" to "Which memory do you want to write down so it lasts?"),
        "hygge" to cards(
            "Zaparz herbatę i opowiedz o najspokojniejszym wieczorze roku." to "Make tea and tell me about the calmest evening of the year.",
            "Zapal świecę i wymień trzy drobiazgi, które czynią dom domem." to "Light a candle and name three small things that make a home.",
            "Owińcie się kocem i przeczytajcie sobie po jednym wierszu lub cytacie." to "Wrap up in a blanket and read each other a poem or quote.",
            "Co dziś było miłe, choć drobne?" to "What was kind today, however small?",
            "Wybierzcie zapach wieczoru i opowiedzcie, z czym się kojarzy." to "Choose the scent of the evening and what it brings to mind.",
            "Siedźcie minutę w ciszy, trzymając się za ręce." to "Sit in silence for a minute, holding hands.",
            "Wybierzcie koc i opowiedzcie, skąd go macie." to "Choose a blanket and tell where it came from.",
            "Zróbcie gorącą czekoladę i pijcie powoli." to "Make hot chocolate and drink it slowly.",
            "Przygaście światło i wymieńcie trzy miłe rzeczy z dziś." to "Dim the light and name three kind things from today.",
            "Ułóżcie poduszki jak gniazdo i odpocznijcie 5 minut." to "Arrange cushions like a nest and rest for 5 minutes.",
            "Wybierzcie zapach świecy na zimowe wieczory." to "Choose a candle scent for winter evenings.",
            "Przeczytajcie na głos ulubiony fragment książki." to "Read aloud a favourite passage from a book.",
            "Zróbcie listę drobnych przyjemności na ten miesiąc." to "Make a list of small pleasures for this month.",
            "Posłuchajcie deszczu albo ciszy przez minutę." to "Listen to the rain or the silence for a minute.",
            "Przygotujcie prostą kolację z tego, co jest w domu." to "Cook a simple dinner from what is at home.",
            "Obejrzyjcie stare zdjęcia przy herbacie." to "Look at old photos over tea.",
            "Wybierzcie muzykę tła na spokojny wieczór." to "Choose background music for a calm evening.",
            "Napiszcie kartkę z życzeniami do samych siebie." to "Write a card of wishes to yourselves.",
            "Zróbcie sobie nawzajem ciepły napój bez pytania." to "Make each other a warm drink without asking.",
            "Usiądźcie przy oknie i opowiedzcie o widoku." to "Sit by the window and talk about the view.",
            "Wymieńcie rzeczy, które czynią zimę przyjemną." to "Name things that make winter pleasant.",
            "Zaplanujcie leniwy poranek na weekend." to "Plan a lazy weekend morning.",
            "Połóżcie telefony daleko na godzinę." to "Put your phones away for an hour.",
            "Zakończcie wieczór jednym zdaniem wdzięczności." to "End the evening with one sentence of gratitude."),
        "listy" to cards(
            "Napisz jedno zdanie o nas; partner zgaduje, czy to prawda, czy wymysł." to "Write one sentence about us; your partner guesses true or invented.",
            "Zostaw liścik w miejscu, które partner znajdzie jutro." to "Leave a note where your partner will find it tomorrow.",
            "Napisz list z przyszłości: my za pięć lat." to "Write a letter from the future: us in five years.",
            "Dokończ: „Najbardziej lubię, gdy Ty…” i porównajcie kartki." to "Finish: 'I like it most when you…' and compare notes.",
            "Napisz trzy słowa, które opisują nasz związek; zgadnijcie nawzajem." to "Write three words describing us; guess each other's.",
            "Liścik z podziękowaniem za coś z tego tygodnia." to "A thank-you note for something from this week.",
            "Napisz list do partnera sprzed roku: co byś mu powiedział/a?" to "Write to your partner from a year ago: what would you say?",
            "Zostaw liścik w książce, którą partner czyta." to "Leave a note in the book your partner is reading.",
            "Napisz trzy życzenia dla nas na ten miesiąc." to "Write three wishes for us this month.",
            "Dokończ: „Gdy jesteś obok, czuję…” i wymieńcie kartki." to "Finish: 'When you are near, I feel…' and swap notes.",
            "Napisz liścik z przeprosinami za drobiazg." to "Write an apology note for a small thing.",
            "Ułóż listę powodów, dla których lubisz partnera." to "List reasons you like your partner.",
            "Napisz zaproszenie na randkę w domu." to "Write an invitation to a date at home.",
            "Zostaw wiadomość na lustrze w łazience." to "Leave a message on the bathroom mirror.",
            "Napisz, co chcesz robić razem za rok." to "Write what you want to do together in a year.",
            "Wymyśl tytuł rozdziału o naszym związku." to "Invent a chapter title about our relationship.",
            "Napisz liścik tylko trzema słowami." to "Write a note in only three words.",
            "Dokończ: „Najlepsze w Tobie to…”." to "Finish: 'The best thing about you is…'.",
            "Napisz list z podziękowaniem za wspólny czas." to "Write a thank-you letter for our time together.",
            "Zostaw liścik w kieszeni kurtki partnera." to "Leave a note in your partner's coat pocket.",
            "Napisz obietnicę na ten tydzień i podpisz ją." to "Write a promise for this week and sign it.",
            "Ułóż wierszyk o partnerze w czterech wersach." to "Write a four-line rhyme about your partner.",
            "Napisz, czego nauczył Cię partner." to "Write what your partner has taught you.",
            "Schowaj liścik do przeczytania za miesiąc." to "Hide a note to be read in a month."),
        "duet-slow" to cards(
            "Naprowadź partnera jednym słowem na hasło: wakacje." to "Guide your partner with one word to: holiday.",
            "Naprowadź partnera jednym słowem na hasło: dom." to "Guide your partner with one word to: home.",
            "Naprowadź partnera jednym słowem na hasło: muzyka." to "Guide your partner with one word to: music.",
            "Naprowadź partnera jednym słowem na hasło: odwaga." to "Guide your partner with one word to: courage.",
            "Naprowadź partnera jednym słowem na hasło: wieczór." to "Guide your partner with one word to: evening.",
            "Naprowadź partnera jednym słowem na hasło: marzenie." to "Guide your partner with one word to: dream.",
            "Naprowadź partnera jednym słowem na hasło: kawa." to "Guide your partner with one word to: coffee.",
            "Naprowadź partnera jednym słowem na hasło: morze." to "Guide your partner with one word to: sea.",
            "Naprowadź partnera jednym słowem na hasło: taniec." to "Guide your partner with one word to: dance.",
            "Naprowadź partnera jednym słowem na hasło: ogród." to "Guide your partner with one word to: garden.",
            "Naprowadź partnera jednym słowem na hasło: list." to "Guide your partner with one word to: letter.",
            "Naprowadź partnera jednym słowem na hasło: zima." to "Guide your partner with one word to: winter.",
            "Naprowadź partnera jednym słowem na hasło: śmiech." to "Guide your partner with one word to: laughter.",
            "Naprowadź partnera jednym słowem na hasło: podróż." to "Guide your partner with one word to: journey.",
            "Naprowadź partnera jednym słowem na hasło: cisza." to "Guide your partner with one word to: silence.",
            "Naprowadź partnera jednym słowem na hasło: święto." to "Guide your partner with one word to: celebration.",
            "Naprowadź partnera jednym słowem na hasło: książka." to "Guide your partner with one word to: book.",
            "Naprowadź partnera jednym słowem na hasło: poranek." to "Guide your partner with one word to: morning.",
            "Naprowadź partnera jednym słowem na hasło: gwiazdy." to "Guide your partner with one word to: stars.",
            "Naprowadź partnera jednym słowem na hasło: przyjaźń." to "Guide your partner with one word to: friendship.",
            "Naprowadź partnera jednym słowem na hasło: smak." to "Guide your partner with one word to: taste.",
            "Naprowadź partnera jednym słowem na hasło: deszcz." to "Guide your partner with one word to: rain.",
            "Naprowadź partnera jednym słowem na hasło: płomień." to "Guide your partner with one word to: flame.",
            "Zamieńcie się rolami: teraz partner naprowadza Ciebie." to "Swap roles: now your partner guides you."),
        "mgla" to cards(
            "Scenka: zgubiliście się w obcym mieście wieczorem. Co robicie?" to "Scene: you are lost in a foreign city at night. What do you do?",
            "Scenka: jedno z Was dostaje ofertę pracy daleko stąd." to "Scene: one of you gets a job offer far away.",
            "Scenka: deszcz psuje planowaną randkę. Plan B?" to "Scene: rain ruins the planned date. Plan B?",
            "Scenka: macie wolny weekend i zero planów." to "Scene: a free weekend and zero plans.",
            "Scenka: trzeba wybrać prezent dla bliskiej osoby w godzinę." to "Scene: choose a gift for a loved one within an hour.",
            "Scenka: budzicie się w miejscu, którego nie poznajecie — ale jesteście razem." to "Scene: you wake somewhere unfamiliar — but together.",
            "Scenka: pociąg odjeżdża bez Was. Co dalej?" to "Scene: the train leaves without you. What next?",
            "Scenka: macie godzinę, by przygotować kolację dla gości." to "Scene: one hour to prepare dinner for guests.",
            "Scenka: jedno z Was zapomniało o rocznicy." to "Scene: one of you forgot the anniversary.",
            "Scenka: zgubiliście klucze przed domem wieczorem." to "Scene: you lost the keys outside home at night.",
            "Scenka: dostajecie niespodziewany wolny dzień." to "Scene: you get an unexpected day off.",
            "Scenka: trzeba wybrać między dwiema ofertami wyjazdu." to "Scene: choose between two trip offers.",
            "Scenka: sąsiad prosi o pomoc w przeprowadzce." to "Scene: a neighbour asks for help moving.",
            "Scenka: telefon pada, a macie znaleźć drogę bez mapy." to "Scene: the phone dies and you must find the way without a map.",
            "Scenka: jedno z Was chce zmienić pracę." to "Scene: one of you wants to change jobs.",
            "Scenka: zaplanowana randka koliduje z wizytą rodziny." to "Scene: the planned date clashes with a family visit.",
            "Scenka: znajdujecie portfel na ulicy." to "Scene: you find a wallet in the street.",
            "Scenka: macie urządzić mały pokój od zera." to "Scene: furnish a small room from scratch.",
            "Scenka: jedno z Was choruje w dniu wyjazdu." to "Scene: one of you falls ill on departure day.",
            "Scenka: trzeba pogodzić dwa różne pomysły na weekend." to "Scene: reconcile two different weekend ideas.",
            "Scenka: dostajecie zaproszenie na ślub daleko stąd." to "Scene: an invitation to a wedding far away.",
            "Scenka: burza wyłącza prąd na cały wieczór." to "Scene: a storm cuts the power for the evening.",
            "Scenka: macie wybrać imię dla wymarzonego zwierzaka." to "Scene: choose a name for a dream pet.",
            "Scenka: jedno z Was dostaje awans i więcej obowiązków." to "Scene: one of you is promoted, with more duties."),
        "pytanie-dnia" to cards(
            "Który mój dzisiejszy gest najbardziej Ci pomógł?" to "Which of my gestures today helped you most?",
            "Co jutro możemy zrobić lepiej razem?" to "What can we do better together tomorrow?",
            "Jaka drobna przyjemność czeka na nas w tym tygodniu?" to "What small pleasure awaits us this week?",
            "Czego dziś potrzebujesz ode mnie najbardziej?" to "What do you need from me most today?",
            "Co w nas działa najlepiej?" to "What works best between us?",
            "Jaki był najlepszy moment dzisiejszego dnia?" to "What was the best moment of today?",
            "Co dziś sprawiło Ci małą radość?" to "What brought you a small joy today?",
            "Czego potrzebujesz, żeby jutro było lepsze?" to "What do you need for tomorrow to be better?",
            "Za co możesz dziś sobie podziękować?" to "What can you thank yourself for today?",
            "Co chcemy zaplanować na weekend?" to "What shall we plan for the weekend?",
            "Jaka myśl wraca do Ciebie ostatnio?" to "What thought keeps coming back lately?",
            "Co w naszym domu lubisz najbardziej?" to "What do you like most about our home?",
            "Czego chciałbyś/chciałabyś się nauczyć w tym roku?" to "What would you like to learn this year?",
            "Który moment tygodnia chcesz powtórzyć?" to "Which moment of the week do you want to repeat?",
            "Co mogę zrobić, by Twój dzień był lżejszy?" to "What can I do to make your day lighter?",
            "Jaka piosenka pasuje do dzisiejszego nastroju?" to "Which song fits today's mood?",
            "Za co jesteś wdzięczny/a w tym miesiącu?" to "What are you grateful for this month?",
            "Co odkładamy od dawna, a warto zrobić?" to "What have we postponed that is worth doing?",
            "Która drobna zmiana poprawiłaby nasze poranki?" to "What small change would improve our mornings?",
            "Co chcesz, żebym o Tobie wiedział/a?" to "What do you want me to know about you?",
            "Jaki jest Twój plan na spokojny wieczór?" to "What is your plan for a calm evening?",
            "Czego dziś się nauczyłeś/aś?" to "What did you learn today?",
            "Co sprawia, że czujesz się bezpiecznie?" to "What makes you feel safe?",
            "Jaki mały cel stawiamy sobie na jutro?" to "What small goal shall we set for tomorrow?"),
        "wdziecznosc" to cards(
            "Wylosuj gest: zrób partnerowi ulubiony napój." to "Draw a gesture: make your partner's favourite drink.",
            "Wylosuj gest: powiedz dziękuję za coś sprzed miesiąca." to "Draw a gesture: thank them for something from a month ago.",
            "Wylosuj gest: 10 minut masażu ramion, jeśli się zgadza." to "Draw a gesture: 10 minutes of shoulder massage, if they agree.",
            "Wylosuj gest: przejmij jeden obowiązek partnera jutro." to "Draw a gesture: take over one of your partner's chores tomorrow.",
            "Wylosuj gest: zostaw miłą wiadomość na lustrze." to "Draw a gesture: leave a kind message on the mirror.",
            "Wylosuj gest: wybierz wspólną piosenkę na dziś." to "Draw a gesture: choose our song for today.",
            "Wylosuj gest: przygotuj śniadanie dla partnera." to "Draw a gesture: make breakfast for your partner.",
            "Wylosuj gest: posprzątaj wspólny kąt bez proszenia." to "Draw a gesture: tidy a shared corner unasked.",
            "Wylosuj gest: powiedz, co cenisz w partnerze, z przykładem." to "Draw a gesture: say what you value in your partner, with an example.",
            "Wylosuj gest: zaplanuj wspólny spacer." to "Draw a gesture: plan a walk together.",
            "Wylosuj gest: kup ulubioną przekąskę partnera." to "Draw a gesture: buy your partner's favourite snack.",
            "Wylosuj gest: zostaw liścik w torbie partnera." to "Draw a gesture: leave a note in your partner's bag.",
            "Wylosuj gest: oddaj partnerowi wybór filmu." to "Draw a gesture: let your partner choose the film.",
            "Wylosuj gest: zrób zdjęcie partnera, gdy się śmieje." to "Draw a gesture: photograph your partner laughing.",
            "Wylosuj gest: podziękuj za cierpliwość partnera." to "Draw a gesture: thank your partner for their patience.",
            "Wylosuj gest: przygotuj kąpiel lub prysznic z muzyką." to "Draw a gesture: prepare a bath or shower with music.",
            "Wylosuj gest: przeczytaj partnerowi fragment książki." to "Draw a gesture: read your partner a passage from a book.",
            "Wylosuj gest: zapytaj, czego partner dziś potrzebuje." to "Draw a gesture: ask what your partner needs today.",
            "Wylosuj gest: zrób listę rzeczy, za które dziękujesz." to "Draw a gesture: list things you are thankful for.",
            "Wylosuj gest: przytul partnera bez okazji." to "Draw a gesture: hug your partner for no reason.",
            "Wylosuj gest: wybierz kwiat lub drobiazg dla partnera." to "Draw a gesture: pick a flower or small gift for your partner.",
            "Wylosuj gest: przejmij zakupy na ten tydzień." to "Draw a gesture: take over the shopping this week.",
            "Wylosuj gest: opowiedz, co partner robi najlepiej." to "Draw a gesture: tell what your partner does best.",
            "Wylosuj gest: zaplanuj małą niespodziankę na jutro." to "Draw a gesture: plan a small surprise for tomorrow."),
        "apteczka" to cards(
            "Karta pocieszenia: opowiedz o dniu, który mimo wszystko się udał." to "Comfort card: tell about a day that worked out after all.",
            "Herbata, koc i jedna dobra wiadomość z dziś." to "Tea, a blanket and one good piece of news from today.",
            "Wybierz film, który zawsze poprawia humor." to "Pick a film that always lifts the mood.",
            "Powiedz partnerowi, w czym jest dobry, z przykładem." to "Tell your partner what they are good at, with an example.",
            "Zaplanujcie małą przyjemność na jutro." to "Plan a small pleasure for tomorrow.",
            "Przytulenie bez słów przez minutę." to "A wordless hug for a minute.",
            "Karta pocieszenia: przypomnij partnerowi jego sukces." to "Comfort card: remind your partner of a success.",
            "Zróbcie listę rzeczy, które już przetrwaliście razem." to "List things you have already got through together.",
            "Wybierzcie piosenkę, która dodaje sił." to "Pick a song that gives strength.",
            "Powiedz partnerowi: jestem po Twojej stronie — i dlaczego." to "Tell your partner: I am on your side — and why.",
            "Zaplanujcie dzień bez obowiązków." to "Plan a day without duties.",
            "Opowiedz o osobie, która Ci kiedyś pomogła." to "Tell about someone who once helped you.",
            "Zróbcie ciepły napój i usiądźcie bez telefonów." to "Make a warm drink and sit without phones.",
            "Wypiszcie trzy rzeczy, które idą dobrze." to "Write three things that are going well.",
            "Wybierzcie spacer znaną, spokojną trasą." to "Choose a walk along a familiar, calm route.",
            "Powiedz, czego partner nie musi dziś robić." to "Say what your partner does not have to do today.",
            "Przypomnijcie sobie najzabawniejszy wspólny moment." to "Recall your funniest moment together.",
            "Zróbcie plan na mały, osiągalny cel." to "Make a plan for a small, reachable goal.",
            "Posłuchajcie ulubionej muzyki z dawnych lat." to "Listen to favourite music from years ago.",
            "Napiszcie kartkę do kogoś, komu chcecie podziękować." to "Write a card to someone you want to thank.",
            "Wybierzcie film, który kończy się dobrze." to "Pick a film with a happy ending.",
            "Powiedz partnerowi, w czym może na Ciebie liczyć." to "Tell your partner what they can count on you for.",
            "Zróbcie sobie nawzajem herbatę z miodem." to "Make each other tea with honey.",
            "Zakończcie dzień zdaniem: jutro będzie lżej." to "End the day with: tomorrow will be lighter."),
        "ruletka" to cards(
            "Ruletka: partner wybiera zadanie z puli wieczoru." to "Roulette: your partner picks a task from tonight's pool.",
            "Ruletka: losujecie klimat następnej godziny." to "Roulette: draw the mood for the next hour.",
            "Ruletka: jedno z Was wybiera muzykę, drugie napój." to "Roulette: one picks music, the other drinks.",
            "Ruletka: zamieńcie się miejscami i rolami na 10 minut." to "Roulette: swap seats and roles for 10 minutes.",
            "Ruletka: wspólne zdjęcie w stylu retro." to "Roulette: a retro-style photo together.",
            "Ruletka: taniec do pierwszej piosenki z listy." to "Roulette: dance to the first song on the list.",
            "Ruletka: partner wybiera deser wieczoru." to "Roulette: your partner picks tonight's dessert.",
            "Ruletka: losujecie film z trzech propozycji." to "Roulette: draw a film from three suggestions.",
            "Ruletka: jedno z Was opowiada historię, drugie dopowiada finał." to "Roulette: one tells a story, the other invents the ending.",
            "Ruletka: zamieńcie się ulubionymi piosenkami." to "Roulette: swap favourite songs.",
            "Ruletka: wspólny spacer bez celu przez 15 minut." to "Roulette: an aimless walk together for 15 minutes.",
            "Ruletka: partner wybiera temat rozmowy." to "Roulette: your partner picks the conversation topic.",
            "Ruletka: zdjęcie w stylu lat dziewięćdziesiątych." to "Roulette: a nineties-style photo.",
            "Ruletka: jedno gotuje, drugie wybiera przyprawy." to "Roulette: one cooks, the other picks the spices.",
            "Ruletka: losujecie, kto opowiada dowcip." to "Roulette: draw who tells a joke.",
            "Ruletka: wieczór bez ekranów przez godzinę." to "Roulette: an hour without screens.",
            "Ruletka: partner wybiera grę na następną rundę." to "Roulette: your partner picks the next game.",
            "Ruletka: wspólna lista marzeń na lodówkę." to "Roulette: a shared wish list for the fridge.",
            "Ruletka: jedno z Was wybiera zapach wieczoru." to "Roulette: one of you picks the evening's scent.",
            "Ruletka: taniec w kuchni przy gotowaniu." to "Roulette: dancing in the kitchen while cooking.",
            "Ruletka: losujecie wspomnienie do opowiedzenia." to "Roulette: draw a memory to tell.",
            "Ruletka: partner decyduje o planie na jutro rano." to "Roulette: your partner decides tomorrow morning's plan.",
            "Ruletka: wspólne śniadanie o północy." to "Roulette: breakfast together at midnight.",
            "Ruletka: finał wieczoru wybiera przegrany poprzedniej gry." to "Roulette: the previous game's loser picks the finale."),
        "czekolada" to cards(
            "Degustacja: zgadnij smak z zamkniętymi oczami." to "Tasting: guess the flavour with eyes closed.",
            "Karmicie się nawzajem po jednym kawałku, powoli." to "Feed each other one piece at a time, slowly.",
            "Wymyślcie deser o nazwie naszego związku." to "Invent a dessert named after our relationship.",
            "Który smak kojarzy Ci się ze mną?" to "Which flavour reminds you of me?",
            "Słodkie wyzwanie: komplement przy każdym kęsie." to "Sweet challenge: a compliment with every bite.",
            "Wybierzcie czekoladę na następną randkę." to "Choose the chocolate for the next date.",
            "Degustacja: porównajcie gorzką i mleczną czekoladę." to "Tasting: compare dark and milk chocolate.",
            "Zgadnijcie dodatek: orzech, karmel czy owoc?" to "Guess the filling: nut, caramel or fruit?",
            "Wymyślcie nazwę czekolady o smaku naszego związku." to "Name a chocolate flavoured like our relationship.",
            "Karmicie się nawzajem z zamkniętymi oczami, powoli." to "Feed each other with eyes closed, slowly.",
            "Który deser z dzieciństwa pamiętasz najlepiej?" to "Which childhood dessert do you remember best?",
            "Przy każdym kęsie szeptem zdradź mi jedną tajemnicę o nas." to "With every bite, whisper one secret about us to me.",
            "Zróbcie gorącą czekoladę z przyprawami." to "Make spiced hot chocolate.",
            "Wybierzcie czekoladę dla bliskiej osoby." to "Choose a chocolate for someone dear.",
            "Degustacja: zgadnij procent kakao." to "Tasting: guess the cocoa percentage.",
            "Ułóżcie ranking ulubionych słodyczy." to "Rank your favourite sweets.",
            "Wymyślcie deser na rocznicę." to "Invent an anniversary dessert.",
            "Kawałek czekolady za każdy komplement." to "A piece of chocolate for every compliment.",
            "Który smak kojarzy Ci się z domem?" to "Which flavour reminds you of home?",
            "Zróbcie własny deser z trzech składników." to "Make your own three-ingredient dessert.",
            "Słodka ruletka: losujecie smak na ślepo." to "Sweet roulette: draw a flavour blindly.",
            "Opowiedz o najlepszym cieście, jakie jadłeś/aś." to "Tell about the best cake you ever had.",
            "Wybierzcie słodki prezent bez okazji." to "Choose a sweet gift for no occasion.",
            "Zakończcie degustację wspólnym toastem herbatą." to "End the tasting with a tea toast together."),
        "masaz" to cards(
            "Masaż dłoni 3 minuty, jeśli partner się zgadza." to "Hand massage for 3 minutes, if your partner agrees.",
            "Masaż ramion przy muzyce, tempo wybiera masowany, za zgodą." to "Shoulder massage with music; the receiver sets the pace, with consent.",
            "Wybierz olejek lub krem i opowiedz, dlaczego ten zapach." to "Choose an oil or cream and say why that scent.",
            "Masaż stóp po długim dniu, z prawem do stop w każdej chwili." to "Foot massage after a long day, stop any time.",
            "Delikatny masaż głowy, cisza i oddech, za zgodą." to "Gentle head massage, silence and breath, with consent.",
            "Zamiana ról: teraz masuje drugie z Was." to "Swap roles: now the other one massages.",
            "Rozluźnij napięty kark partnera delikatnym uciskiem przez trzy minuty, wyłącznie za jego zgodą." to "Ease your partner's tense neck with gentle pressure for three minutes, only with their consent.",
            "Wybierzcie muzykę do masażu razem." to "Choose massage music together.",
            "Masaż dłoni z kremem o ulubionym zapachu, za zgodą." to "Hand massage with a favourite-scented cream, with consent.",
            "Delikatny masaż pleców przez ubranie, za zgodą." to "Gentle back massage over clothes, with consent.",
            "Masowany wybiera siłę nacisku od 1 do 5." to "The receiver chooses pressure from 1 to 5.",
            "Masaż skroni i czoła, powoli, za zgodą." to "Temple and forehead massage, slowly, with consent.",
            "Przerwa na herbatę między rundami masażu." to "A tea break between massage rounds.",
            "Masaż stóp z ciepłym ręcznikiem, za zgodą." to "Foot massage with a warm towel, with consent.",
            "Opowiedz, gdzie trzymasz napięcie po dniu." to "Say where you hold tension after the day.",
            "Masaż ramion przy przygaszonym świetle, za zgodą." to "Shoulder massage in dim light, with consent.",
            "Wybierzcie olejek na następny raz." to "Choose an oil for next time.",
            "Krótki masaż dłoni przed snem, za zgodą." to "A short hand massage before sleep, with consent.",
            "Masujący pyta co minutę: dobrze tak?" to "The masseur asks every minute: is this good?",
            "Masaż głowy z zamkniętymi oczami, za zgodą." to "Head massage with eyes closed, with consent.",
            "Zamiana ról po 5 minutach, bez pośpiechu." to "Swap roles after 5 minutes, unhurried.",
            "Masaż pleców z opowieścią o spokojnym miejscu, za zgodą." to "Back massage with a story of a calm place, with consent.",
            "Zakończcie masaż przytuleniem, jeśli oboje chcecie." to "End the massage with a hug, if you both want.",
            "Zaplanujcie wieczór masażu na weekend." to "Plan a massage evening for the weekend."),
        "role" to cards(
            "Scenka: nieznajomi spotykają się w księgarni. Hasło bezpieczeństwa ustalone." to "Scene: strangers meet in a bookshop. Safeword agreed.",
            "Scenka: fotograf i modelka na sesji o zachodzie słońca." to "Scene: photographer and model at a sunset shoot.",
            "Scenka: kelner poleca danie, którego nie ma w karcie." to "Scene: a waiter recommends a dish not on the menu.",
            "Scenka: dwoje podróżnych, jeden pociąg, jedna rozmowa." to "Scene: two travellers, one train, one conversation.",
            "Scenka: nauczyciel tańca i uczeń na pierwszej lekcji." to "Scene: dance teacher and student at the first lesson.",
            "Scenka: listonosz z listem, który zmienia wszystko." to "Scene: a postman with a letter that changes everything.",
            "Scenka: barista i stały klient o świcie." to "Scene: a barista and a regular at dawn.",
            "Scenka: przewodnik i turysta w nieznanym mieście." to "Scene: a guide and a tourist in an unknown city.",
            "Scenka: księgarz poleca książkę na wieczór." to "Scene: a bookseller recommends an evening book.",
            "Scenka: dwoje sąsiadów i jeden balkon." to "Scene: two neighbours and one balcony.",
            "Scenka: kucharz uczy amatora prostego dania." to "Scene: a chef teaches an amateur a simple dish.",
            "Scenka: muzyk uliczny i słuchacz, który zostaje dłużej." to "Scene: a street musician and a listener who stays.",
            "Scenka: fotograf i para na sesji w parku." to "Scene: a photographer and a couple in the park.",
            "Scenka: sprzedawca kwiatów i niezdecydowany klient." to "Scene: a florist and an undecided customer.",
            "Scenka: kapitan i pasażer na wieczornym rejsie." to "Scene: a captain and a passenger on an evening cruise.",
            "Scenka: korepetytor francuskiego ćwiczy z kursantem wymowę przy kawie." to "Scene: a French tutor practises pronunciation with a learner over coffee.",
            "Scenka: dwoje podróżnych dzieli się mapą." to "Scene: two travellers share a map.",
            "Scenka: bibliotekarz i czytelnik po godzinach." to "Scene: a librarian and a reader after hours.",
            "Scenka: tancerz zaprasza nieśmiałą osobę do tańca." to "Scene: a dancer invites a shy person to dance.",
            "Scenka: ogrodnik pokazuje najpiękniejszy zakątek." to "Scene: a gardener shows the loveliest corner.",
            "Scenka: kelner i gość, który świętuje rocznicę." to "Scene: a waiter and a guest celebrating an anniversary.",
            "Scenka: dwoje nieznajomych, jedna ławka, zachód słońca." to "Scene: two strangers, one bench, a sunset.",
            "Scenka: reżyser i aktor przed premierą." to "Scene: a director and an actor before the premiere.",
            "Scenka: para planuje podróż życia przy mapie." to "Scene: a couple plans the trip of a lifetime over a map."),
        "siedem" to cards(
            "Wypisz siedem pragnień na ten rok; wspólne trafiają do planu." to "List seven wishes for this year; shared ones go into the plan.",
            "Siedem miejsc, które chcecie zobaczyć razem." to "Seven places you want to see together.",
            "Siedem drobiazgów, które czynią Was szczęśliwymi." to "Seven small things that make you happy.",
            "Siedem piosenek na wspólną playlistę." to "Seven songs for a shared playlist.",
            "Siedem randek na najbliższe miesiące." to "Seven dates for the coming months.",
            "Siedem rzeczy, za które dziękujecie sobie nawzajem." to "Seven things you thank each other for.",
            "Siedem filmów do obejrzenia razem." to "Seven films to watch together.",
            "Siedem potraw do ugotowania we dwoje." to "Seven dishes to cook together.",
            "Siedem książek do przeczytania na zmianę." to "Seven books to read in turns.",
            "Siedem spacerów po okolicy." to "Seven walks around the neighbourhood.",
            "Siedem drobnych gestów na ten tydzień." to "Seven small gestures for this week.",
            "Siedem wspomnień do zapisania w albumie." to "Seven memories to put in an album.",
            "Siedem umiejętności do nauczenia się razem." to "Seven skills to learn together.",
            "Siedem zapachów, które lubicie oboje." to "Seven scents you both like.",
            "Siedem planów na deszczowe dni." to "Seven plans for rainy days.",
            "Siedem powodów, by się uśmiechnąć dziś." to "Seven reasons to smile today.",
            "Siedem miejsc w mieście do odkrycia." to "Seven places in town to discover.",
            "Siedem piosenek z dawnych lat." to "Seven songs from years ago.",
            "Siedem życzeń dla bliskich osób." to "Seven wishes for people dear to you.",
            "Siedem rzeczy do uporządkowania w domu." to "Seven things to tidy at home.",
            "Siedem randek bez wychodzenia z domu." to "Seven dates without leaving home.",
            "Siedem pytań, które chcecie sobie zadać." to "Seven questions you want to ask each other.",
            "Siedem marzeń na kolejne dziesięć lat." to "Seven dreams for the next ten years.",
            "Siedem słów, które opisują Wasz wieczór." to "Seven words that describe your evening.")
    ).mapValues { (id, deck) -> deck + (ClassicCards123.library[id] ?: emptyList()) }
    val playableIds: Set<String> get() = decks.keys
}

data class LibraryDeckSession(
    val gameId: String,
    val playerNames: List<String>,
    val turn: Int = 0,
    val cardIndex: Int = 0,
    val hearts: List<Int> = playerNames.map { 0 },
    val done: Int = 0,
    val skipped: Int = 0
) {
    init {
        require(gameId in LibraryDecks.decks) { "unknown deck" }
        require(playerNames.size in 2..8) { "2-8 players" }
    }
    val deck: List<BiCard> get() = LibraryDecks.decks.getValue(gameId)
    val currentCard: BiCard get() = deck[cardIndex % deck.size]
    val activePlayer: String get() = playerNames[turn % playerNames.size]
    fun complete(): LibraryDeckSession {
        val idx = turn % playerNames.size
        return copy(turn = turn + 1, cardIndex = cardIndex + 1, done = done + 1,
            hearts = hearts.mapIndexed { i, h -> if (i == idx) h + 1 else h })
    }
    fun skip(): LibraryDeckSession =
        copy(turn = turn + 1, cardIndex = cardIndex + 1, skipped = skipped + 1)
}
