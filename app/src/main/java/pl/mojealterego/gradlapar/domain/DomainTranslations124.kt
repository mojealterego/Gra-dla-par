package pl.mojealterego.gradlapar.domain

/**
 * Punkt 124 (audyt AAA): angielskie wersje treści domenowych, które UI
 * pokazywało po polsku mimo wybranego EN — Biblioteka gier (113 tytułów
 * i opisów), rejestr online (100 tytułów), osiągnięcia, talie panelowe
 * (Most Zrozumienia, Nigdy Przenigdy, Rozmawiaj/Flirtuj/Wyzwij, Aksamitna
 * Sieć), Kości Czułości, nagrody finałowe, kroki protokołu, plan wieczoru
 * oraz status gry (szablony). Mapowanie po id/indeksie jak w
 * PanelTranslations; brak wpisu = polski oryginał (nigdy pusty tekst).
 * Talii PdfCards114/ClassicGames/CardCatalog nie ruszamy (osobne zadanie).
 */
object DomainTranslations124 {

    data class TitleDesc(val title: String, val description: String)

    // --- Biblioteka gier: id -> EN tytuł + opis (113/113) ---
    val libraryEn: Map<String, TitleDesc> = mapOf(
        "wspomnienia" to TitleDesc("Memories for Two", "Cards of memories, fantasies and the here-and-now, with deep listening and no interrupting."),
        "hygge" to TitleDesc("Hygge Evening", "Cosy questions over tea and candles; no points, only atmosphere."),
        "listy" to TitleDesc("Love Letters", "Short notes with deduction: guess what your partner wrote about you two."),
        "duet-slow" to TitleDesc("Word Duet", "Co-operative associations: guide your partner with a single word."),
        "mgla" to TitleDesc("Mist of Love", "Scenes from relationship life and joint decisions on how they end."),
        "pytanie-dnia" to TitleDesc("Question of the Day", "One relationship question a day; compare answers in the evening."),
        "wdziecznosc" to TitleDesc("Gratitude Jar", "Draw small gestures of gratitude for the whole week."),
        "randka-52" to TitleDesc("52 Dates", "A date idea for every week of the year, from a walk to dinner at home."),
        "kupony" to TitleDesc("Tenderness Coupons", "Coupons for a massage, breakfast in bed and other small pleasures."),
        "apteczka" to TitleDesc("Romantic First-Aid Kit", "A rescue kit for a rough day: tea, a blanket and a comfort card."),
        "rozmawiaj-flirtuj" to TitleDesc("Talk • Flirt • Dare", "Three decks of growing intensity; you choose the pace."),
        "prawda-wyzwanie" to TitleDesc("Truth or Dare", "The classic for two, with the right to skip."),
        "nigdy" to TitleDesc("Never Have I Ever", "“It happened / it never happened” confessions and shared discoveries."),
        "kolo" to TitleDesc("Wheel of Passion", "Spin the wheel and draw a task for the evening."),
        "podroz" to TitleDesc("Journey for Two", "A 30-square board with category cards."),
        "chinczyk" to TitleDesc("Ludo for Couples", "A pawn race with task cards on special squares."),
        "kosci" to TitleDesc("Tenderness Dice", "A combination: action + focus + time."),
        "ruletka" to TitleDesc("Evening Roulette", "Draw one task from a pool you agree on together."),
        "czekolada" to TitleDesc("Chocolate Whispers", "Sweet tasks with tasting and feeding each other."),
        "masaz" to TitleDesc("Massage Whispers", "Massage cards with a choice of oil and duration."),
        "butelka" to TitleDesc("Bottle for Two", "Spin the bottle — whoever it points to chooses the task."),
        "scrabble" to TitleDesc("Word Sparks", "Build words tied to your evening; the longer the word, the longer the kiss."),
        "chemia" to TitleDesc("CHEMIA: Heat & Chain", "A series of tasks raises HEAT and the chain multiplier."),
        "most" to TitleDesc("Bridge of Understanding", "Gottman, NVC and Repair decks."),
        "protokol" to TitleDesc("Architecture of Intimacy", "A four-phase protocol of closeness."),
        "granice" to TitleDesc("Boundary Map", "“Yes / maybe / no” cards for calmly setting boundaries."),
        "role" to TitleDesc("Scenes and Roles", "Short scenes with agreed roles and a safeword."),
        "zmysly" to TitleDesc("Five Senses", "Tasks for sight, hearing, touch, taste and smell, with a blindfold."),
        "siedem" to TitleDesc("Seven Desires", "Each of you picks seven desires; the shared ones go into the plan."),
        "aksamitna" to TitleDesc("Velvet Lattice for Two", "Co-operatively weave a lattice of knots with the Tower of Whispers."),
        "poker" to TitleDesc("Poker for Couples and Groups", "Hold'em for 2–8 and draw poker for a couple; symbolic heart stakes, offline and online."),
        "oczko" to TitleDesc("Blackjack", "2–8 players against a dealer bot; blackjack pays 3:2 in hearts."),
        "wojna" to TitleDesc("Card War", "Battles and tie wars for a couple or a group of 2–8, no stakes."),
        "makao" to TitleDesc("Makao", "Match suit or rank, action cards 2/3/4/J/A, 2–8 players."),
        "remik" to TitleDesc("Simplified Rummy", "Melds of sets and runs, round scoring, 2–6 players."),
        "royal-ekipa" to TitleDesc("Royal Truth: Crew", "Truth or Dare for a crew of 3–8, x2 takeovers and a ranking; skipping is free."),
        "filtr-granic" to TitleDesc("Boundary Map Filter", "A shared comfort map filters the card catalogue; STOP always wins."),
        "dziennik-wdziecznosci" to TitleDesc("Gratitude Journal", "One entry a day per person and a streak of shared evenings."),
        "wieczor-15" to TitleDesc("Evening in 15 Minutes", "Three steps 3+7+5: gratitude, a mood card and a sense card."),
        "kalambury" to TitleDesc("Charades for Couples and Groups", "Prompts acted out without words, a round timer, hearts for guessing."),
        "quiz-par" to TitleDesc("Couples Quiz", "You both answer A/B; the result is your match percentage."),
        "co-wolisz" to TitleDesc("Would You Rather?", "A/B choices and a talk about reasons; matches are counted."),
        "pdf-kampania-sekretow" to TitleDesc("Campaign of Secrets", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-weekend-we-dwoje" to TitleDesc("Weekend for Two 48h", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-role-negocjowane" to TitleDesc("Negotiated Roles", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-miekka-zgoda" to TitleDesc("Soft Consent", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-talia-rol" to TitleDesc("Deck of Roles", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-scenariusze-rekwizyty" to TitleDesc("Scenarios with Props", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-siedem-pokus" to TitleDesc("Seven Temptations", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-swiateczne-combo" to TitleDesc("Holiday Combo", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-wieza-zrecznosci" to TitleDesc("Tower of Dexterity", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-usiadz-karty" to TitleDesc("Sit Down! Humour Cards", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-talie-inspiracji" to TitleDesc("Inspiration Decks", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-zwiaz-wyscig" to TitleDesc("Tie Me Up: Card Race", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-plansza-uslug" to TitleDesc("Board of Favours", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-kostki-negocjowane" to TitleDesc("Negotiated Dice", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-saper-skarbow" to TitleDesc("Treasure Minesweeper", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-arkana-kontrakcji" to TitleDesc("Arcana of Contraction", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-kombinacje-scenariuszy" to TitleDesc("Scenario Combinations", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-ekonomia-wyzwan" to TitleDesc("Economy of Dares", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-plansza-wieczoru" to TitleDesc("Evening Board", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-list-dedukcji" to TitleDesc("Letter of Deduction", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-duet-slow-siatka" to TitleDesc("Word Duet: Grid", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-sceny-zwiazku" to TitleDesc("Relationship Scenes", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-synchronizacja-dwojga" to TitleDesc("Synchronisation for Two", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-farma-we-dwoje" to TitleDesc("Farm for Two", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-pytanie-codziennie" to TitleDesc("A Question Every Day", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-jezyki-milosci" to TitleDesc("Love Languages: Tasks", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-podwojna-zgoda" to TitleDesc("Double Consent", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-wyzwanie-asynchroniczne" to TitleDesc("Asynchronous Challenge", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-miejsca-randek" to TitleDesc("Date Places", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-piec-minut" to TitleDesc("5 Minutes a Day", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-prywatna-os" to TitleDesc("Private Timeline", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-atlas-bliskosci" to TitleDesc("Atlas of Closeness", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-trening-umiejetnosci" to TitleDesc("One-Skill Training", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-mapa-skarbow" to TitleDesc("Treasure Map of Tenderness", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-splot-rownwagi" to TitleDesc("Weave of Balance", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-bitwa-kart" to TitleDesc("Battle of Cards", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-zbieraj-wisienki" to TitleDesc("Collect the Cherries", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-gra-21" to TitleDesc("Game of 21", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-wyznania" to TitleDesc("Confessions", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-karty-z-zadaniem" to TitleDesc("Task Cards", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-wybuchowe-serca" to TitleDesc("Exploding Hearts", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-absurd-sedzia" to TitleDesc("Absurd for Couples", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-zgadnij-partnera" to TitleDesc("Guess Your Partner", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-trudne-pytania" to TitleDesc("Hard Questions", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-pogarszaj-sytuacje" to TitleDesc("Make It Worse", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-lyk-herbaty" to TitleDesc("A Sip of Tea If…", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-slodkie-zetony" to TitleDesc("Sweet Tokens", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-szachy-dla-par" to TitleDesc("Chess for Couples", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-klub-zarzadzanie" to TitleDesc("Club: Management", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-pojedynek-czasu" to TitleDesc("Duel of Time", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-loch-przygod" to TitleDesc("Dungeon of Adventures", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-opowiesc-rpg" to TitleDesc("RPG Tale", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-symulator-zycia" to TitleDesc("Life Simulator for Two", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-klocki-wiezy" to TitleDesc("Tower Blocks", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-randka-symulator" to TitleDesc("Date Simulator", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-ukryte-detale" to TitleDesc("Hidden Details", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-glebokie-pytania" to TitleDesc("Deep Questions", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-quiz-wiedzy" to TitleDesc("Closeness Knowledge Quiz", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-generator-pomyslow" to TitleDesc("Idea Generator", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-czas-dla-siebie" to TitleDesc("Time for Yourselves", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-ryzyko-nagroda" to TitleDesc("Risk and Reward", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-inkluzywne-talie" to TitleDesc("Decks for Every Couple", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-atlas-pozycji" to TitleDesc("Atlas of Cuddle Positions", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-zamkniete-drzwi" to TitleDesc("Behind Closed Doors", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-flirt-karty" to TitleDesc("Flirt: Cards", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-ty-i-ja" to TitleDesc("You and I", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-uwodzenie" to TitleDesc("Seduction: The Deck", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-gierki-malzenskie" to TitleDesc("Marital Games, Polish Style", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-ceremonia-ai" to TitleDesc("Ceremony of AI and Gadgets", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "pdf-sceny-wyobrazni" to TitleDesc("VR Scenes of Imagination", "A full game built on the mechanics from Andrzej's PDFs: turns, hearts, skipping without penalty."),
        "dwie-prawdy" to TitleDesc("Two Truths, One Lie", "Three statements, one false — guess which."),
    )

    fun libraryTitle(game: LibraryGame, english: Boolean): String =
        if (english) libraryEn[game.id]?.title?.takeIf { it.isNotBlank() } ?: game.title
        else game.title

    fun libraryDescription(game: LibraryGame, english: Boolean): String =
        if (english) libraryEn[game.id]?.description?.takeIf { it.isNotBlank() }
            ?: game.description
        else game.description

    fun intensityLabel(intensity: Intensity, english: Boolean): String =
        if (!english) intensity.label else when (intensity) {
            Intensity.SOFT -> "Soft • closeness"
            Intensity.SPICY -> "Spicy • foreplay"
            Intensity.DISCOVERY -> "Discovery • boundaries"
        }

    private val mechanicEn: Map<String, String> = mapOf(
        "dedukcja" to "deduction",
        "imprezowa" to "party",
        "karty" to "cards",
        "karty klasyczne" to "classic cards",
        "karty rozmowy" to "conversation cards",
        "kooperacja" to "co-operation",
        "koło" to "wheel",
        "kości" to "dice",
        "kupony" to "coupons",
        "losowanie" to "drawing",
        "pdf-112" to "authored edition",
        "plan wieczoru" to "evening plan",
        "planowanie" to "planning",
        "plansza" to "board",
        "protokół" to "protocol",
        "quiz" to "quiz",
        "roleplay" to "roleplay",
        "rytuał" to "ritual",
        "scenariusze" to "scenarios",
        "seria" to "series",
        "słowa" to "words",
        "terapia-rozmowa" to "therapy talk",
        "trzy talie" to "three decks",
        "zgoda" to "consent",
        "zmysły" to "senses",
    )

    fun mechanicLabel(mechanic: String, english: Boolean): String =
        if (english) mechanicEn[mechanic] ?: mechanic else mechanic

    // --- Rejestr online: id -> EN tytuł (100/100) ---
    val onlineTitleEn: Map<String, String> = mapOf(
        "journey" to "Journey for Two",
        "ludo_spicy" to "Ludo for Couples 18+",
        "ludo_classic" to "Classic Ludo",
        "wheel" to "Wheel of Passion",
        "protocol" to "Architecture of Intimacy",
        "therapy_bridge" to "Bridge of Understanding",
        "never" to "Never Have I Ever",
        "royal_truth" to "Royal Truth",
        "chemia" to "CHEMIA: Heat & Chain",
        "library" to "Game Library",
        "talk_flirt_dare" to "Talk • Flirt • Dare",
        "tenderness_dice" to "Tenderness Dice",
        "velvet_lattice" to "Velvet Lattice for Two",
        "poker" to "Poker (Hold'em and Draw)",
        "blackjack" to "Blackjack",
        "war" to "Card War",
        "makao" to "Makao",
        "rummy" to "Simplified Rummy",
        "royal_party" to "Royal Truth: Crew",
        "boundary_map" to "Boundary Map",
        "five_senses" to "Five Senses",
        "date_coupons" to "52 Date Coupons",
        "truth_or_dare" to "Truth or Dare",
        "bottle" to "Spin the Bottle",
        "charades" to "Charades",
        "couple_quiz" to "Couples Quiz",
        "would_you_rather" to "Would You Rather?",
        "two_truths" to "Two Truths, One Lie",
        "word_duet" to "Word Sparks",
        "pdf_kampania_sekretow" to "Campaign of Secrets",
        "pdf_weekend_we_dwoje" to "Weekend for Two 48h",
        "pdf_role_negocjowane" to "Negotiated Roles",
        "pdf_miekka_zgoda" to "Soft Consent",
        "pdf_talia_rol" to "Deck of Roles",
        "pdf_scenariusze_rekwizyty" to "Scenarios with Props",
        "pdf_siedem_pokus" to "Seven Temptations",
        "pdf_swiateczne_combo" to "Holiday Combo",
        "pdf_wieza_zrecznosci" to "Tower of Dexterity",
        "pdf_usiadz_karty" to "Sit Down! Humour Cards",
        "pdf_talie_inspiracji" to "Inspiration Decks",
        "pdf_zwiaz_wyscig" to "Tie Me Up: Card Race",
        "pdf_plansza_uslug" to "Board of Favours",
        "pdf_kostki_negocjowane" to "Negotiated Dice",
        "pdf_saper_skarbow" to "Treasure Minesweeper",
        "pdf_arkana_kontrakcji" to "Arcana of Contraction",
        "pdf_kombinacje_scenariuszy" to "Scenario Combinations",
        "pdf_ekonomia_wyzwan" to "Economy of Dares",
        "pdf_plansza_wieczoru" to "Evening Board",
        "pdf_list_dedukcji" to "Letter of Deduction",
        "pdf_duet_slow_siatka" to "Word Duet: Grid",
        "pdf_sceny_zwiazku" to "Relationship Scenes",
        "pdf_synchronizacja_dwojga" to "Synchronisation for Two",
        "pdf_farma_we_dwoje" to "Farm for Two",
        "pdf_pytanie_codziennie" to "A Question Every Day",
        "pdf_jezyki_milosci" to "Love Languages: Tasks",
        "pdf_podwojna_zgoda" to "Double Consent",
        "pdf_wyzwanie_asynchroniczne" to "Asynchronous Challenge",
        "pdf_miejsca_randek" to "Date Places",
        "pdf_piec_minut" to "5 Minutes a Day",
        "pdf_prywatna_os" to "Private Timeline",
        "pdf_atlas_bliskosci" to "Atlas of Closeness",
        "pdf_trening_umiejetnosci" to "One-Skill Training",
        "pdf_mapa_skarbow" to "Treasure Map of Tenderness",
        "pdf_splot_rownwagi" to "Weave of Balance",
        "pdf_bitwa_kart" to "Battle of Cards",
        "pdf_zbieraj_wisienki" to "Collect the Cherries",
        "pdf_gra_21" to "Game of 21",
        "pdf_wyznania" to "Confessions",
        "pdf_karty_z_zadaniem" to "Task Cards",
        "pdf_wybuchowe_serca" to "Exploding Hearts",
        "pdf_absurd_sedzia" to "Absurd for Couples",
        "pdf_zgadnij_partnera" to "Guess Your Partner",
        "pdf_trudne_pytania" to "Hard Questions",
        "pdf_pogarszaj_sytuacje" to "Make It Worse",
        "pdf_lyk_herbaty" to "A Sip of Tea If…",
        "pdf_slodkie_zetony" to "Sweet Tokens",
        "pdf_szachy_dla_par" to "Chess for Couples",
        "pdf_klub_zarzadzanie" to "Club: Management",
        "pdf_pojedynek_czasu" to "Duel of Time",
        "pdf_loch_przygod" to "Dungeon of Adventures",
        "pdf_opowiesc_rpg" to "RPG Tale",
        "pdf_symulator_zycia" to "Life Simulator for Two",
        "pdf_klocki_wiezy" to "Tower Blocks",
        "pdf_randka_symulator" to "Date Simulator",
        "pdf_ukryte_detale" to "Hidden Details",
        "pdf_glebokie_pytania" to "Deep Questions",
        "pdf_quiz_wiedzy" to "Closeness Knowledge Quiz",
        "pdf_generator_pomyslow" to "Idea Generator",
        "pdf_czas_dla_siebie" to "Time for Yourselves",
        "pdf_ryzyko_nagroda" to "Risk and Reward",
        "pdf_inkluzywne_talie" to "Decks for Every Couple",
        "pdf_atlas_pozycji" to "Atlas of Cuddle Positions",
        "pdf_zamkniete_drzwi" to "Behind Closed Doors",
        "pdf_flirt_karty" to "Flirt: Cards",
        "pdf_ty_i_ja" to "You and I",
        "pdf_uwodzenie" to "Seduction: The Deck",
        "pdf_gierki_malzenskie" to "Marital Games, Polish Style",
        "pdf_ceremonia_ai" to "Ceremony of AI and Gadgets",
        "pdf_sceny_wyobrazni" to "VR Scenes of Imagination",
        "library_decks" to "Library Decks",
    )

    fun onlineTitle(game: OnlineGame, english: Boolean): String =
        if (english) onlineTitleEn[game.id]?.takeIf { it.isNotBlank() } ?: game.title
        else game.title

    // --- Osiągnięcia: id -> EN tytuł + opis (29/29) ---
    val achievementEn: Map<String, TitleDesc> = mapOf(
        "first_session" to TitleDesc("First Evening", "Complete your first session together."),
        "sessions_5" to TitleDesc("A Steady Ritual", "Complete 5 sessions."),
        "sessions_10" to TitleDesc("Evening Regulars", "Complete 10 sessions."),
        "sessions_25" to TitleDesc("Masters of Evenings", "Complete 25 sessions."),
        "all_modes" to TitleDesc("The Whole Set", "Play all 5 modes."),
        "hearts_50" to TitleDesc("Fifty Hearts", "Earn 50 hearts in total."),
        "hearts_100" to TitleDesc("A Hundred Hearts", "Earn 100 hearts in total."),
        "hearts_250" to TitleDesc("Hearts Like Diamonds", "Earn 250 hearts in total."),
        "both_winners" to TitleDesc("Both on the Podium", "Each of you wins at least one session."),
        "streak_3" to TitleDesc("Hot Streak", "The same player wins 3 sessions in a row."),
        "streak_5" to TitleDesc("Unstoppable", "The same player wins 5 sessions in a row."),
        "final_prize" to TitleDesc("The Grand Prize", "Choose the grand prize after a session finale."),
        "classics_first" to TitleDesc("First Classic", "Play any classic game."),
        "classics_all" to TitleDesc("All the Classics", "Play all 7 classic games."),
        "truth_or_dare_10" to TitleDesc("Truth and Courage", "Complete 10 rounds of Truth or Dare."),
        "bottle_10" to TitleDesc("Spin the Bottle", "Take 10 spins of the Bottle."),
        "charades_10" to TitleDesc("Charades Masters", "Guess 10 prompts in Charades."),
        "quiz_match_10" to TitleDesc("Hearts in Sync", "Score 10 matches in the Couples Quiz and Would You Rather?."),
        "two_truths_5" to TitleDesc("Lie Detectors", "Spot the lie 5 times in Two Truths."),
        "word_duet_20" to TitleDesc("Word Sparks", "Build a chain of 20 words in Word Sparks."),
        "library_first" to TitleDesc("First Library Card", "Complete the first card of a Library deck or a PDF game."),
        "library_decks_all" to TitleDesc("The Whole Library", "Play every Library deck."),
        "library_cards_50" to TitleDesc("Evening Readers", "Complete 50 Library and PDF-game cards in total."),
        "pdf_first" to TitleDesc("First PDF Game", "Play any game from the PDFs."),
        "pdf_games_10" to TitleDesc("Ten PDF Games", "Play 10 different games from the PDFs."),
        "pdf_games_all" to TitleDesc("All the PDF Games", "Play every game from the PDFs."),
        "pdf_cards_50" to TitleDesc("Fifty PDF Cards", "Complete 50 cards of PDF games in total."),
        "online_first" to TitleDesc("First Online Game", "Play any online game."),
        "online_cards_50" to TitleDesc("Fifty Online Cards", "Complete 50 cards in online games in total.")
    )

    fun achievementTitle(achievement: Achievement, english: Boolean): String =
        if (english) achievementEn[achievement.id]?.title ?: achievement.title
        else achievement.title

    fun achievementDescription(achievement: Achievement, english: Boolean): String =
        if (english) achievementEn[achievement.id]?.description ?: achievement.description
        else achievement.description

    // --- Most Zrozumienia: tytuły talii i karty 12+12+12 ---
    fun therapyDeckTitle(deck: TherapyDeck, english: Boolean): String =
        if (!english) deck.title else when (deck) {
            TherapyDeck.LOVE_MAPS -> "Love Maps"
            TherapyDeck.NVC -> "NVC Switch"
            TherapyDeck.REPAIR -> "Repair & Safety"
        }

    val therapyCardsEn: Map<TherapyDeck, List<String>> = mapOf(
        TherapyDeck.LOVE_MAPS to listOf(
            "What tired you most this week, and how exactly can I take some of it off your shoulders today?",
            "What is one small thing I did recently that made you feel loved?",
            "Which of your dreams for the coming year should I get to know and support better?",
            "Which of our shared memories gives you the strongest sense of safety?",
            "What brought you joy recently that you have not told me about yet?",
            "What small thing in our home helps you rest the most?",
            "What do you need from me most when you have a hard day?",
            "What place would you like us to visit together this year, and why?",
            "What in your work or passion absorbs you lately, and what do you like about it?",
            "Which song, film or scent reminds you of us the most?",
            "What would you like to learn together with me?",
            "What from the last month are you most grateful to me for?"
        ),
        TherapyDeck.NVC to listOf(
            "Finish the sentence (NVC): “When … happened, I felt …, because I need … Could we try …?”",
            "Tell your partner one thing that is hard to say without blaming. Your partner only listens and repeats it in their own words.",
            "What makes you feel attacked fastest during a disagreement, and what helps you breathe?",
            "Name one need you have been putting off lately. How can we meet it this week?",
            "Finish: “I feel calm when you …” — give a concrete, observable example.",
            "Talk about one situation from this week in the language of facts, without judgement. Your partner names the feeling they hear.",
            "What would you like to ask me for but fear a refusal? Ask now — a refusal is fine too.",
            "What in my words most often sounds like criticism to you, even when I do not mean it?",
            "Finish: “I need more … and less … in our evenings.”",
            "Choose one small request for tomorrow, phrased positively: what should happen, not what to avoid.",
            "Tell your partner what you appreciate about how you resolve misunderstandings.",
            "What one conversation rule would you like to introduce from today? Write it down together."
        ),
        TherapyDeck.REPAIR to listOf(
            "Co-regulation break: hold hands for 60 seconds and take 5 slow breaths together.",
            "Appreciation: name 3 concrete character traits of your partner that you admire most in hard moments.",
            "The “Stop & Reset” rule: agree on one tender password that from today stops an argument and gives you a 10-minute break.",
            "A 20-second hug without words — as long as the body needs to feel safe.",
            "Apologise for one small thing from this week, without “but”. Your partner replies only: “Thank you, I accept.”",
            "A walk or tea together without phones for 10 minutes, talking only about pleasant things.",
            "Tell your partner: “We are a team; the problem is on the other side.” Shake hands on it.",
            "Each name one thing you will do tomorrow to make the other's day lighter.",
            "Sit back to back and breathe in one rhythm for a minute.",
            "Recall your hardest shared moment that you managed to get through. What helped you then?",
            "A hand massage for 2 minutes in silence, then swap.",
            "End the day with the sentence: “Today I am happiest that …” — one each."
        )
    )

    fun therapyCard(session: TherapySession, english: Boolean): String =
        if (!english) session.currentCard
        else therapyCardsEn[session.deck]
            ?.getOrNull(session.index % TherapyBridge.cards(session.deck).size)
            ?.takeIf { it.isNotBlank() } ?: session.currentCard

    // --- Nigdy Przenigdy: 24 karty ---
    val neverCardsEn: List<String> = listOf(
        "Never have I ever sent a hot photo at the worst possible moment.",
        "Never have I ever fantasised about someone in this room.",
        "Never have I ever pretended to be asleep to overhear something.",
        "Never have I ever kissed someone in a public place risking being caught.",
        "Never have I ever had a secret I was afraid to tell my partner.",
        "Never have I ever danced alone in the kitchen to a favourite song.",
        "Never have I ever eaten a whole dessert meant for two.",
        "Never have I ever got lost in a strange city and pretended it was meant to be.",
        "Never have I ever fallen asleep during a film I chose myself.",
        "Never have I ever sung in the shower so loudly the neighbours heard.",
        "Never have I ever bought something only because it was on sale.",
        "Never have I ever mixed up the names of two people close to me.",
        "Never have I ever cried at an advert or a song.",
        "Never have I ever tried to cook something that ended with ordering pizza.",
        "Never have I ever sent a message to the wrong person.",
        "Never have I ever pretended to know a film everyone was talking about.",
        "Never have I ever slept until noon on a day off and regretted not a minute.",
        "Never have I ever fallen in love at first sight.",
        "Never have I ever dreamed of escaping together with no plan and no phones.",
        "Never have I ever said “I love you” first.",
        "Never have I ever danced with my partner in the kitchen without music.",
        "Never have I ever left my partner a surprise note.",
        "Never have I ever laughed until my stomach hurt, next to my partner.",
        "Never have I ever planned a trip together that never happened."
    )

    fun neverCard(session: NeverSession, english: Boolean): String =
        if (!english) session.currentCard
        else neverCardsEn.getOrNull(session.index % NeverGame.cards.size)
            ?.takeIf { it.isNotBlank() } ?: session.currentCard

    // --- Rozmawiaj • Flirtuj • Wyzwij: talie i karty 12+12+12 ---
    fun talkDeckLabel(deck: TalkDeck, english: Boolean): String =
        if (!english) deck.label else when (deck) {
            TalkDeck.TALK -> "💬 Talk"
            TalkDeck.FLIRT -> "💋 Flirt"
            TalkDeck.DARE -> "🔥 Dare"
        }

    val talkCardsEn: Map<TalkDeck, List<String>> = mapOf(
        TalkDeck.TALK to listOf(
            "What is your favourite memory of us?",
            "What recently made you feel noticed by me?",
            "What do you dream about that you have not told me yet?",
            "When do you feel most loved?",
            "What works best in our relationship?",
            "What small thing could I do more often?",
            "What moved you recently?",
            "How do you imagine our ideal weekend?",
            "What are you grateful to me for this month?",
            "What would you like me to understand better about you?",
            "What place in the world do you want to visit with me, and why?",
            "What makes you feel safe with me?"
        ),
        TalkDeck.FLIRT to listOf(
            "Give your partner a compliment while looking them in the eyes.",
            "Whisper what you like most about their smile.",
            "Hold hands and tell each other about your first kiss.",
            "Dance slowly for one song.",
            "Draw a heart on your partner's back with a finger — let them guess the shape.",
            "Say what makes your partner especially attractive today.",
            "Hug for 60 seconds without words.",
            "Choose a song that reminds you of your partner and say why.",
            "Kiss your partner in a place they choose themselves.",
            "Tell them about a fantasy for a date together.",
            "Make your partner tea exactly the way they like it.",
            "Say three things you admire about your partner."
        ),
        TalkDeck.DARE to listOf(
            "Massage your partner's shoulders for a minute.",
            "Invent a dance together and show it to each other.",
            "Feed each other fruit for 2 minutes.",
            "Look into each other's eyes and breathe together for 90 seconds.",
            "Cover your partner's eyes and let them guess three scents.",
            "Choose a place for a kiss together and kiss there.",
            "For a minute, whisper only kind things to your partner.",
            "Build a cosy nest of pillows and lie in it for 3 minutes.",
            "Invent a shared password for “I need a hug”.",
            "Imitate each other's gestures for 2 minutes.",
            "Take a photo of yourselves both laughing.",
            "Choose a card from the game catalogue and do it together."
        )
    )

    fun talkCard(session: TalkFlirtDareSession, english: Boolean): String =
        if (!english) session.currentCard
        else talkCardsEn[session.deck]
            ?.getOrNull((session.indices[session.deck] ?: 0) %
                TalkFlirtDare.cards(session.deck).size)
            ?.takeIf { it.isNotBlank() } ?: session.currentCard

    // --- Kości Czułości: czynności, uwaga, pomysły na randkę ---
    val diceActionsEn: List<String> = listOf(
        "Massage", "Kisses", "A hug", "Whispered compliments", "Stroking", "Dancing together"
    )
    val diceFocusesEn: List<String> = listOf(
        "shoulders", "back", "hands", "neck", "hair", "face"
    )
    val diceDateIdeasEn: List<String> = listOf(
        "A sunset walk sharing favourite music on headphones.",
        "Dinner at home with a menu invented only from what is in the fridge.",
        "Trailer evening: watch trailers and pick a film for next week.",
        "A picnic on a blanket in the living room, with candles and fruit.",
        "Cooking a new dish together from a recipe you do not know.",
        "Home spa: face masks, herbal tea and taking turns with a hand massage.",
        "A phone photo session: portraits of each other.",
        "Reading one chapter of a book aloud to each other.",
        "Mini-game tournament: three short games, the winner picks dessert.",
        "Dancing in the kitchen to a playlist from your beginnings.",
        "A bike trip or a walk somewhere you have never been.",
        "An evening of memories: look through old photos and tell the stories."
    )

    fun diceComboText(combo: TendernessDice.Combo, english: Boolean): String {
        if (!english) return combo.text
        val action = diceActionsEn.getOrNull(TendernessDice.actions.indexOf(combo.action))
            ?: combo.action
        val focus = diceFocusesEn.getOrNull(TendernessDice.focuses.indexOf(combo.focus))
            ?: combo.focus
        return "$action • focus: $focus • ${combo.seconds} seconds"
    }

    fun diceDateIdea(weekOfYear: Int, english: Boolean): String =
        if (!english) TendernessDice.dateIdea(weekOfYear)
        else diceDateIdeasEn[
            ((weekOfYear % diceDateIdeasEn.size) + diceDateIdeasEn.size) % diceDateIdeasEn.size
        ]

    // --- Aksamitna Sieć: 24 karty (punkt 148: +12) ---
    val velvetCardsEn: List<String> = listOf(
        "Mirror: repeat in your own words what your partner just said.",
        "Memory anchor: recall a moment when you felt exceptionally good together.",
        "Gratitude: tell your partner one thing you thank them for today.",
        "Curiosity: ask a question starting with “What makes it so that…?”",
        "Appreciation: name a strength of your partner that you see in hard moments.",
        "Shared breath: three slow breaths together, looking into each other's eyes.",
        "Dream: tell each other about one shared dream for this year.",
        "Support: ask “How can I support you today?” and just listen.",
        "Humour: recall a situation when you laughed until you cried.",
        "Closeness: hug for 30 seconds without words.",
        "Plan: choose one small thing you will do together this week.",
        "Closing: tell your partner what you value most in them.",
        // Punkt 148: +12 kart EN.
        "Listening: for one minute just listen, without advice and without interrupting.",
        "Memory: tell about a day when your partner was your support.",
        "Gentle curiosity: ask what was hardest for your partner today.",
        "Appreciating a small thing: name a small thing your partner did this week.",
        "Shared plan: choose one evening just for you two in the coming days.",
        "Apology: if something weighs on you, say it plainly and ask what would help.",
        "Joy: recall a small thing that made you both laugh recently.",
        "Verbal closeness: tell your partner a sentence you want them to remember.",
        "Practical support: ask which one errand you can handle together tomorrow.",
        "Small dream: tell about a small pleasure you want to share more often.",
        "Boundary: name one boundary you want your partner to know and respect.",
        "Closing the evening: thank each other for one specific thing."
    )

    fun velvetCard(session: VelvetSession, english: Boolean): String =
        if (!english) session.currentCard
        else velvetCardsEn.getOrNull(session.cardIndex % VelvetLattice.cards.size)
            ?.takeIf { it.isNotBlank() } ?: session.currentCard

    // --- Nagrody finałowe, kroki protokołu, plan wieczoru, kategorie ---
    val finalPrizesEn: List<String> = listOf(
        "💆‍♀️ A long, sensual oil massage tonight",
        "🥂 Organising a dream surprise date from A to Z",
        "🔥 Fulfilling one chosen fantasy or hot wish of the winner",
        "🥐 A lazy morning with breakfast in bed and coffee, without lifting a finger"
    )

    fun finalPrize(prize: String, english: Boolean): String {
        if (!english) return prize
        val index = GameEngine.finalPrizes.indexOf(prize)
        return finalPrizesEn.getOrNull(index) ?: prize
    }

    /** Kroki protokołu stają się kartą aktywną — tłumaczenie po tytule PL. */
    val protocolStepEn: Map<String, TitleDesc> = mapOf(
        "Heart Hug & synchronizacja" to TitleDesc("Heart Hug & synchronisation",
            "Sit facing each other, hold hands and breathe calmly for three minutes at your own comfortable pace."),
        "Wymiana czułych słów" to TitleDesc("Exchanging tender words",
            "Each person says what makes them feel safe and appreciated. You may skip any question."),
        "Kontakt wzrokowy" to TitleDesc("Eye contact",
            "Look into each other's eyes for a while. If that is uncomfortable, choose another kind of closeness."),
        "Mapa przyjemności" to TitleDesc("Map of pleasure",
            "Ask your partner what kind of gentle touch is welcome today. Set boundaries before you begin."),
        "Kontrast i uważność" to TitleDesc("Contrast and mindfulness",
            "Try two agreed ways of massaging hands or shoulders. Stop if either of you wants to."),
        "Informacja zwrotna" to TitleDesc("Feedback",
            "Each person describes what was pleasant and what they would change. No judging."),
        "Fala bliskości" to TitleDesc("Wave of closeness",
            "Choose a gesture of tenderness together. You set the pace and intensity together."),
        "Pauza i oddech" to TitleDesc("Pause and breath",
            "Take a short break, drink some water and check whether you both still want to continue."),
        "Wspólny wybór" to TitleDesc("A joint choice",
            "Decide whether you want to continue, change the activity, or end this round."),
        "Pauza regeneracyjna" to TitleDesc("Regenerative pause",
            "Stop the activity. Sit comfortably, relax your body and ask each other what you need now."),
        "Powrót do komfortu" to TitleDesc("Return to comfort",
            "Choose a calm, still gesture that is comfortable for both. Instead of touch, you may take a break."),
        "Nowy początek" to TitleDesc("A new beginning",
            "Decide together whether you want to continue, change the activity or end the evening. Return to calm breathing."),
        "Re-inicjacja: nowy początek" to TitleDesc("Re-initiation: a new beginning",
            "Tell each other what was good in the previous cycle and what you want to change. You do not have to repeat any task."),
        "Re-inicjacja: nowy gest" to TitleDesc("Re-initiation: a new gesture",
            "Choose a different gesture of closeness that is comfortable for both. Each person may propose an alternative or refuse."),
        "Re-inicjacja: wspólne granice" to TitleDesc("Re-initiation: shared boundaries",
            "Agree what is welcome today, what you do not want, and which signal means an immediate pause.")
    )

    fun cardTitle(card: GameCard, english: Boolean): String =
        if (!english) card.title
        else protocolStepEn[card.title]?.title
            ?: CatalogTranslations.title(card, true)

    fun cardText(card: GameCard, english: Boolean): String =
        if (!english) card.text
        else protocolStepEn[card.title]?.description
            ?: CatalogTranslations.text(card, true)

    fun eveningStepTitle(title: String, english: Boolean): String =
        if (!english) title else when (title) {
            "Rozgrzewka" -> "Warm-up"
            "Główna gra" -> "Main game"
            "Finał wieczoru" -> "Evening finale"
            else -> title
        }

    fun categoryLabel(category: CardCategory, english: Boolean): String =
        if (!english) category.label else when (category) {
            CardCategory.QUESTION -> "Question"
            CardCategory.AFFECTION -> "Tenderness"
            CardCategory.CHALLENGE -> "Challenge"
            CardCategory.TOGETHER -> "Together"
            CardCategory.COUPON -> "Coupon"
            CardCategory.SURPRISE -> "Surprise"
        }

    // --- THE DATING GAME: etykiety celów/miejsc PL i EN (były tylko EN) ---
    fun datingGoalLabel(goal: DatingGoal, english: Boolean): String =
        if (english) goal.label else when (goal) {
            DatingGoal.COFFEE -> "Kawa"
            DatingGoal.DATE -> "Randka"
            DatingGoal.INTIMATE_DATE -> "Randka intymna"
        }

    fun intimatePlaceLabel(place: IntimatePlace, english: Boolean): String =
        if (english) place.label else when (place) {
            IntimatePlace.AT_MY_PLACE -> "U mnie"
            IntimatePlace.NOT_AT_MY_PLACE -> "Nie u mnie"
            IntimatePlace.HOTEL -> "Hotel"
        }

    /**
     * Status gry generuje silnik po polsku (zapis v9 trzyma oryginał);
     * EN powstaje przy wyświetlaniu przez szablony. Nieznany status
     * wraca bez zmian — nigdy pusty.
     */
    /** Punkt 129: tytuł karty katalogu PL -> EN (status „Pole N. <tytuł>");
     *  tytuł własnej karty użytkownika zostaje bez zmian. */
    fun catalogTitleEn(polishTitle: String): String {
        val card = CardCatalog.cards.firstOrNull { it.title == polishTitle }
            ?: return polishTitle
        return CatalogTranslations.english[card.id]?.title ?: polishTitle
    }

    /** Punkt 129: pełna nazwa karty do gry dla TalkBack (PL/EN),
     *  zamiast samego „W♠" czytanego znak po znaku. */
    fun playingCardName(card: PlayingCard, english: Boolean): String {
        val rank = if (english) when (card.rank) {
            11 -> "jack"; 12 -> "queen"; 13 -> "king"; 14 -> "ace"
            else -> card.rank.toString()
        } else when (card.rank) {
            11 -> "walet"; 12 -> "dama"; 13 -> "król"; 14 -> "as"
            else -> card.rank.toString()
        }
        val suit = if (english) when (card.suit) {
            Suit.SPADES -> "spades"; Suit.HEARTS -> "hearts"
            Suit.DIAMONDS -> "diamonds"; Suit.CLUBS -> "clubs"
        } else card.suit.label
        return if (english) "$rank of $suit" else "$rank $suit"
    }

    /** Punkt 129: kategoria układu pokera PL/EN (była tylko PL). */
    fun pokerCategoryLabel(category: PokerCategory, english: Boolean): String =
        if (!english) category.label else when (category) {
            PokerCategory.HIGH_CARD -> "High card"
            PokerCategory.PAIR -> "Pair"
            PokerCategory.TWO_PAIR -> "Two pair"
            PokerCategory.THREE_OF_A_KIND -> "Three of a kind"
            PokerCategory.STRAIGHT -> "Straight"
            PokerCategory.FLUSH -> "Flush"
            PokerCategory.FULL_HOUSE -> "Full house"
            PokerCategory.FOUR_OF_A_KIND -> "Four of a kind"
            PokerCategory.STRAIGHT_FLUSH -> "Straight flush"
            PokerCategory.ROYAL_FLUSH -> "Royal flush"
        }

    /** Punkt 129: ostatnia akcja Makao/Remika PL -> EN (szablony z nazwą
     *  gracza i etykietami kart W/D -> J/Q); nieznany tekst bez zmian. */
    fun cardGameActionText(action: String, english: Boolean): String {
        if (!english || action.isBlank()) return action
        fun cards(raw: String): String = raw.split(" ").joinToString(" ") { token ->
            when {
                token.startsWith("W") && token.length == 2 -> "J" + token.drop(1)
                token.startsWith("D") && token.length == 2 -> "Q" + token.drop(1)
                else -> token
            }
        }
        val patterns: List<Pair<Regex, (MatchResult) -> String>> = listOf(
            Regex("""(.+) gra (.+) — MAKAO!""") to
                { m: MatchResult -> "${m.groupValues[1]} plays ${cards(m.groupValues[2])} — MAKAO!" },
            Regex("""(.+) gra (.+) — brak zgłoszenia makao, kara (\d+) kart""") to
                { m: MatchResult -> "${m.groupValues[1]} plays ${cards(m.groupValues[2])} — no makao call, ${m.groupValues[3]}-card penalty" },
            Regex("""(.+) gra (.+) — PO MAKALE!""") to
                { m: MatchResult -> "${m.groupValues[1]} plays ${cards(m.groupValues[2])} — OUT!" },
            Regex("""(.+) gra (.+)""") to
                { m: MatchResult -> "${m.groupValues[1]} plays ${cards(m.groupValues[2])}" },
            Regex("""(.+) stoi \(stop\)""") to
                { m: MatchResult -> "${m.groupValues[1]} sits out (stop)" },
            Regex("""(.+) dobiera (\d+) kart""") to
                { m: MatchResult -> "${m.groupValues[1]} draws ${m.groupValues[2]} cards" },
            Regex("""(.+) dobiera (.+)""") to
                { m: MatchResult -> "${m.groupValues[1]} draws ${cards(m.groupValues[2])}" },
            Regex("""(.+) melduje (.+)""") to
                { m: MatchResult -> "${m.groupValues[1]} melds ${cards(m.groupValues[2])}" },
            Regex("""(.+) odrzuca (.+)""") to
                { m: MatchResult -> "${m.groupValues[1]} discards ${cards(m.groupValues[2])}" },
            Regex("""(.+) kończy rundę!""") to
                { m: MatchResult -> "${m.groupValues[1]} ends the round!" }
        )
        for ((regex, format) in patterns) {
            regex.matchEntire(action)?.let { return format(it) }
        }
        return action
    }

    fun statusText(status: String, english: Boolean): String {
        if (!english || status.isBlank()) return status
        val exact = mapOf(
            "Wybierz grę i rozpocznij wieczór." to "Choose a game and start the evening.",
            "Bypass rozpoczęty. Wykonujcie kolejne kroki we własnym, komfortowym tempie." to
                "Bypass started. Take the next steps at your own comfortable pace.",
            "Faza 3 zakończona. Możecie uruchomić Bypass albo zakończyć sesję." to
                "Phase 3 complete. You may start the Bypass or end the session.",
            "Osiągnięto limit 1000 własnych kart." to "The limit of 1000 custom cards has been reached.",
            "Uzupełnij tytuł i treść karty." to "Fill in the card title and text.",
            "Dodano własną kartę." to "Custom card added."
        )
        exact[status]?.let { return it }
        fun group(pattern: Regex): MatchResult? = pattern.matchEntire(status)
        group(Regex("""Zaczyna (.+)\. Powodzenia!"""))?.let {
            return "${it.groupValues[1]} starts. Good luck!" }
        group(Regex("""Teraz gra (.+)\."""))?.let {
            return "Now ${it.groupValues[1]} plays." }
        group(Regex("""Brak możliwego ruchu\. Teraz gra (.+)\."""))?.let {
            return "No move possible. Now ${it.groupValues[1]} plays." }
        group(Regex("""Bonusowy rzut! (.+) rzuca ponownie\."""))?.let {
            return "Bonus roll! ${it.groupValues[1]} rolls again." }
        group(Regex("""Karta pominięta bez nagrody\. (.+) rzuca ponownie\."""))?.let {
            return "Card skipped without a reward. ${it.groupValues[1]} rolls again." }
        group(Regex("""(.+) dociera do finału!"""))?.let {
            return "${it.groupValues[1]} reaches the finale!" }
        group(Regex("""(.+) dociera do finału po karcie-niespodziance!"""))?.let {
            return "${it.groupValues[1]} reaches the finale after a surprise card!" }
        group(Regex("""(.+) wygrywa Koło Namiętności!"""))?.let {
            return "${it.groupValues[1]} wins the Wheel of Passion!" }
        group(Regex("""Sesja zakończona\. Wygrywa (.+)!"""))?.let {
            return "Session over. ${it.groupValues[1]} wins!" }
        group(Regex("""🏆 (.+) wybiera nagrodę główną\."""))?.let {
            return "🏆 ${it.groupValues[1]} chooses the grand prize." }
        group(Regex("""Ustawiono (\d+) pionki na gracza\. Rozpocznij nową rozgrywkę\."""))?.let {
            return "${it.groupValues[1]} pawns per player set. Start a new game." }
        group(Regex("""Wypadło (\d+) — potrzebujesz 6! Zostały (\d+) próby w tej turze\."""))?.let {
            return "Rolled ${it.groupValues[1]} — you need a 6! ${it.groupValues[2]} attempts left this turn." }
        group(Regex("""Wybierz pionek do ruchu: (\d+) możliwe\."""))?.let {
            return "Choose a pawn to move: ${it.groupValues[1]} possible." }
        group(Regex("""Re-inicjacja pętli #(\d+)\. \+3 ❤️ dla obojga\."""))?.let {
            return "Loop re-initiation #${it.groupValues[1]}. +3 ❤️ for both." }
        group(Regex("""Faza (\d+): (.+)"""))?.let {
            val title = protocolStepEn[it.groupValues[2]]?.title ?: it.groupValues[2]
            return "Phase ${it.groupValues[1]}: $title" }
        group(Regex("""Koło Namiętności: (.+) • (.+)"""))?.let {
            val slice = if (it.groupValues[1] == "GORĄCE!") "HOT!"
                else CardCategory.values().firstOrNull { c -> c.label == it.groupValues[1] }
                    ?.let { c -> categoryLabel(c, true) } ?: it.groupValues[1]
            return "Wheel of Passion: $slice • ${it.groupValues[2]}" }
        group(Regex("""Wybrano: (.+)"""))?.let {
            val game = GameType.values().firstOrNull { g -> g.title == it.groupValues[1] }
            val title = when (game) {
                GameType.JOURNEY -> "Journey for Two"
                GameType.LUDO_SPICY -> "Ludo for Couples"
                GameType.LUDO_CLASSIC -> "Classic Ludo"
                GameType.WHEEL -> "Wheel of Passion"
                GameType.PROTOCOL -> "Architecture of Intimacy"
                null -> it.groupValues[1]
            }
            return "Selected: $title" }
        group(Regex("""(.+) wygrywa Chińczyka!"""))?.let {
            return "${it.groupValues[1]} wins Ludo!" }
        group(Regex("""Zbicie pionka! (.+) zdobywa 1 ❤️\."""))?.let {
            return "Pawn captured! ${it.groupValues[1]} earns 1 ❤️." }
        group(Regex("""Pionek w domku! (.+) zdobywa 2 ❤️\."""))?.let {
            return "Pawn home! ${it.groupValues[1]} earns 2 ❤️." }
        group(Regex("""Ruch wykonany\. (.+) kończy ruch\."""))?.let {
            return "Move made. ${it.groupValues[1]} ends the move." }
        group(Regex("""Karta pominięta bez nagrody\. Teraz gra (.+)\."""))?.let {
            return "Card skipped without a reward. Now ${it.groupValues[1]} plays." }
        group(Regex("""Kara za zbicie — wykonuje (.+)\. (.+)"""))?.let {
            return "Capture penalty — performed by ${it.groupValues[1]}. ${it.groupValues[2]}" }
        group(Regex("""Pole (\d+)\. (.+)"""))?.let {
            return "Square ${it.groupValues[1]}. ${catalogTitleEn(it.groupValues[2])}" }
        group(Regex("""Pole specjalne\. (.+)"""))?.let {
            return "Special square. ${catalogTitleEn(it.groupValues[1])}" }
        group(Regex("""(.+)\. Brak kart w tej kategorii\."""))?.let {
            return "${it.groupValues[1]}. No cards in this category." }
        return status
    }
}
