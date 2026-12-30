package pl.mojealterego.gradlapar.domain

// Punkty 25+32 AAA: rdzeń online. Każda gra aplikacji ma wpis w rejestrze i tryb
// online dla par; grupy 3–8 („Swingers") tam, gdzie mechanika to unosi.
// To czysta domena: prawdziwa sieć wymaga backendu, kont, weryfikacji 18+
// i moderacji (docs/ONLINE_ARCHITECTURE.md, punkt 28). Bez schematu v9.

enum class PlayerGender { FEMALE, MALE, NON_BINARY, UNSPECIFIED }
enum class GenderPreference { ANY, OPPOSITE_GENDER, SAME_GENDER }
enum class PartnerKind { KNOWN_INVITE, RANDOM }
enum class OnlineAudience { COUPLE, GROUP_SWINGERS }
enum class OnlineSessionState { WAITING, READY, ACTIVE, PAUSED, ENDED }
enum class OnlineBlocker {
    AGE_NOT_VERIFIED, CAMERA_CONSENT_MISSING, MICROPHONE_CONSENT_MISSING,
    GROUP_CONSENT_MISSING, RANDOM_MATCH_CONSENT_MISSING,
    INVITE_CODE_MISSING, PLAYER_COUNT_OUT_OF_RANGE, BLOCKED_PLAYER
}

data class OnlineGame(
    val id: String, val title: String,
    val minPlayers: Int, val maxPlayers: Int,
    val groupSupported: Boolean, val groupNote: String
) {
    val coupleSupported: Boolean get() = minPlayers <= 2 && maxPlayers >= 2
}

object OnlineGameRegistry {
    val games: List<OnlineGame> = listOf(
        OnlineGame("journey", "Podróż we Dwoje", 2, 8, true, "Plansza 30 pól; w grupie tury krążą po graczach."),
        OnlineGame("ludo_spicy", "Chińczyk dla Par 18+", 2, 4, true, "Plansza 11×11 ma 4 bazy, więc grupa maks. 4."),
        OnlineGame("ludo_classic", "Klasyczny Chińczyk", 2, 4, true, "Plansza 11×11 ma 4 bazy, więc grupa maks. 4."),
        OnlineGame("wheel", "Koło Namiętności", 2, 8, true, "Koło losuje zadanie dla kolejnego gracza."),
        OnlineGame("protocol", "Architektura Intymności", 2, 8, true, "Fazy protokołu prowadzi gospodarz, zadania rotują."),
        OnlineGame("therapy_bridge", "Most Zrozumienia", 2, 8, true, "Talie Gottman/NVC/Naprawa; w grupie krąg wypowiedzi."),
        OnlineGame("never", "Nigdy Przenigdy", 2, 8, true, "Odpowiedzi wszystkich graczy, licznik wspólnych odkryć."),
        OnlineGame("royal_truth", "Royal Truth", 2, 8, true, "Prawda/Wyzwanie z celem losowanym spośród graczy."),
        OnlineGame("chemia", "CHEMIA: Heat & Chain", 2, 8, true, "Wspólny HEAT grupy, chain rośnie przy zgodzie wszystkich."),
        OnlineGame("library", "Biblioteka gier", 2, 8, true, "Losowanie mini-gry dla pary lub całej grupy."),
        OnlineGame("talk_flirt_dare", "Rozmawiaj • Flirtuj • Wyzwij", 2, 8, true, "Głębokie słuchanie w parach wewnątrz grupy."),
        OnlineGame("tenderness_dice", "Kości Czułości", 2, 8, true, "Kombinacje z prawem weta każdego gracza."),
        OnlineGame("velvet_lattice", "Aksamitna Sieć dla Dwojga", 2, 8, true, "Kooperacja: węzeł tylko za zgodą wszystkich."),
        OnlineGame("poker", "Poker (Hold'em i dobierany)", 2, 8, true, "Stawki symboliczne w sercach; grupa do 8 przy stole."),
        OnlineGame("blackjack", "Oczko / Blackjack", 2, 8, true, "Przeciw krupierowi-botowi; stawki w sercach, blackjack 3:2."),
        OnlineGame("war", "Wojna karciana", 2, 8, true, "Bitwy i wojny remisowe dla całej grupy."),
        OnlineGame("makao", "Makao", 2, 8, true, "Karty funkcyjne 2/3/4/W/A; grupa do 8."),
        OnlineGame("rummy", "Remik uproszczony", 2, 6, true, "Meldunki i punktacja; talia unosi maks. 6 graczy."),
        // Punkt 51: gry dodane w punktach 42/45/46/47 też mają tryb online.
        OnlineGame("royal_party", "Royal Truth: Ekipa", 3, 8, true, "Wariant grupowy Royal Truth; para gra w royal_truth."),
        OnlineGame("boundary_map", "Mapa Granic", 2, 8, true, "Każdy oznacza komfort osobno; wspólna mapa to przecięcie zgód wszystkich."),
        OnlineGame("five_senses", "Pięć Zmysłów", 2, 8, true, "Karty zmysłów wykonuje cała grupa albo pomija bez kary."),
        OnlineGame("date_coupons", "Kupony 52 randek", 2, 8, true, "Losowanie kuponu dla pary lub grupy; realizacja za zgodą wszystkich."),
        // Punkt 103: klasyki i talie Biblioteki — pełne gry offline i online.
        OnlineGame("truth_or_dare", "Prawda czy Wyzwanie", 2, 8, true, "Talie prawdy i wyzwań, tury krążą po graczach, pominięcie bez kary."),
        OnlineGame("bottle", "Butelka", 2, 8, true, "Butelka wskazuje gracza i zadanie; nigdy nie wskazuje kręcącego."),
        OnlineGame("charades", "Kalambury", 2, 8, true, "Hasła pokazywane bez słów, czas rundy i serca za odgadnięcie."),
        OnlineGame("couple_quiz", "Quiz dla Par", 2, 2, true, "Oboje odpowiadają A/B, wynik to procent zgodności."),
        OnlineGame("would_you_rather", "Co Wolisz?", 2, 8, true, "Wybory A/B całej grupy, zgodność liczona dla pary."),
        OnlineGame("two_truths", "Dwie Prawdy, Jedno Kłamstwo", 2, 8, true, "Zgadujący szuka kłamstwa wśród trzech zdań."),
        OnlineGame("word_duet", "Słowne Iskry", 2, 8, true, "Łańcuch słów: każde zaczyna się ostatnią literą poprzedniego."),
        // Punkt 112: gry z PDF-ów online.
        OnlineGame("pdf_kampania_sekretow", "Kampania Sekretów", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_weekend_we_dwoje", "Weekend we Dwoje 48h", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_role_negocjowane", "Role Negocjowane", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_miekka_zgoda", "Miękka Zgoda", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_talia_rol", "Talia Ról", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_scenariusze_rekwizyty", "Scenariusze z Rekwizytami", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_siedem_pokus", "Siedem Pokus", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_swiateczne_combo", "Świąteczne Combo", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_wieza_zrecznosci", "Wieża Zręczności", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_usiadz_karty", "Usiądź! Karty Humoru", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_talie_inspiracji", "Talie Inspiracji", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_zwiaz_wyscig", "Zwiąż Mnie: Wyścig Kart", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_plansza_uslug", "Plansza Usług", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_kostki_negocjowane", "Kostki Negocjowane", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_saper_skarbow", "Saper Skarbów", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_arkana_kontrakcji", "Arkana Kontrakcji", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_kombinacje_scenariuszy", "Kombinacje Scenariuszy", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_ekonomia_wyzwan", "Ekonomia Wyzwań", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_plansza_wieczoru", "Plansza Wieczoru", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_list_dedukcji", "List Dedukcji", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_duet_slow_siatka", "Duet Słów: Siatka", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_sceny_zwiazku", "Sceny Związku", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_synchronizacja_dwojga", "Synchronizacja Dwojga", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_farma_we_dwoje", "Farma we Dwoje", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_pytanie_codziennie", "Pytanie Codziennie", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_jezyki_milosci", "Języki Miłości: Zadania", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_podwojna_zgoda", "Podwójna Zgoda", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_wyzwanie_asynchroniczne", "Wyzwanie Asynchroniczne", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_miejsca_randek", "Miejsca Randek", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_piec_minut", "5 Minut Dziennie", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_prywatna_os", "Prywatna Oś Czasu", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_atlas_bliskosci", "Atlas Bliskości", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_trening_umiejetnosci", "Trening Jednej Umiejętności", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_mapa_skarbow", "Mapa Skarbów Czułości", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_splot_rownwagi", "Splot Równowagi", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_bitwa_kart", "Bitwa Kart", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_zbieraj_wisienki", "Zbieraj Wisienki", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_gra_21", "Gra 21", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_wyznania", "Wyznania", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_karty_z_zadaniem", "Karty z Zadaniem", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_wybuchowe_serca", "Wybuchowe Serca", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_absurd_sedzia", "Absurd dla Par", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_zgadnij_partnera", "Zgadnij Partnera", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_trudne_pytania", "Trudne Pytania", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_pogarszaj_sytuacje", "Pogarszaj Sytuacje", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_lyk_herbaty", "Łyk Herbaty, Jeśli…", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_slodkie_zetony", "Słodkie Żetony", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_szachy_dla_par", "Szachy dla Par", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_klub_zarzadzanie", "Klub: Zarządzanie", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_pojedynek_czasu", "Pojedynek Czasu", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_loch_przygod", "Loch Przygód", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_opowiesc_rpg", "Opowieść RPG", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_symulator_zycia", "Symulator Życia we Dwoje", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_klocki_wiezy", "Klocki Wieży", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_randka_symulator", "Symulator Randki", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_ukryte_detale", "Ukryte Detale", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_glebokie_pytania", "Głębokie Pytania", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_quiz_wiedzy", "Quiz Wiedzy o Bliskości", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_generator_pomyslow", "Generator Pomysłów", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_czas_dla_siebie", "Czas dla Siebie", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_ryzyko_nagroda", "Ryzyko i Nagroda", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_inkluzywne_talie", "Talie dla Każdej Pary", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_atlas_pozycji", "Atlas Pozycji Przytulenia", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_zamkniete_drzwi", "Za Zamkniętymi Drzwiami", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_flirt_karty", "Flirt: Karty", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_ty_i_ja", "Ty i Ja", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_uwodzenie", "Uwodzenie: Talia", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_gierki_malzenskie", "Gierki Małżeńskie po Polsku", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_ceremonia_ai", "Ceremonia AI i Gadżetów", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("pdf_sceny_wyobrazni", "Sceny Wyobraźni VR", 2, 8, true, "Gra z PDF-ów: para i grupa, pominięcie bez kary."),
        OnlineGame("library_decks", "Talie Biblioteki", 2, 8, true, "13 talii Biblioteki jako pełne gry karciane z turami i sercami.")
    )
    fun byId(id: String): OnlineGame? = games.firstOrNull { it.id == id }
}

data class OnlineConsent(
    val ageVerified18: Boolean = false,
    val camera: Boolean = false,
    val microphone: Boolean = false,
    val group: Boolean = false,
    val randomMatch: Boolean = false
)

data class OnlinePlayer(
    val id: String,
    val gender: PlayerGender = PlayerGender.UNSPECIFIED,
    val ageVerified18: Boolean = false,
    val blockedIds: Set<String> = emptySet()
)

data class OnlineSessionRequest(
    val gameId: String,
    val host: OnlinePlayer,
    val audience: OnlineAudience = OnlineAudience.COUPLE,
    val partnerKind: PartnerKind = PartnerKind.KNOWN_INVITE,
    val inviteCode: String = "",
    val genderPreference: GenderPreference = GenderPreference.ANY,
    val desiredPlayers: Int = 2,
    val cameraEnabled: Boolean = false,
    val microphoneEnabled: Boolean = false,
    val consent: OnlineConsent = OnlineConsent()
)

object OnlineRules {
    const val GROUP_MIN = 3
    const val GROUP_MAX = 8

    fun validate(request: OnlineSessionRequest): List<OnlineBlocker> {
        val blockers = mutableListOf<OnlineBlocker>()
        val game = OnlineGameRegistry.byId(request.gameId)
        if (!request.host.ageVerified18 || !request.consent.ageVerified18)
            blockers += OnlineBlocker.AGE_NOT_VERIFIED
        if (request.cameraEnabled && !request.consent.camera)
            blockers += OnlineBlocker.CAMERA_CONSENT_MISSING
        if (request.microphoneEnabled && !request.consent.microphone)
            blockers += OnlineBlocker.MICROPHONE_CONSENT_MISSING
        if (request.audience == OnlineAudience.GROUP_SWINGERS && !request.consent.group)
            blockers += OnlineBlocker.GROUP_CONSENT_MISSING
        if (request.partnerKind == PartnerKind.RANDOM && !request.consent.randomMatch)
            blockers += OnlineBlocker.RANDOM_MATCH_CONSENT_MISSING
        if (request.partnerKind == PartnerKind.KNOWN_INVITE && request.inviteCode.isBlank())
            blockers += OnlineBlocker.INVITE_CODE_MISSING
        val rangeOk = game != null && when (request.audience) {
            OnlineAudience.COUPLE -> request.desiredPlayers == 2 && game.coupleSupported
            OnlineAudience.GROUP_SWINGERS -> game.groupSupported &&
                request.desiredPlayers in GROUP_MIN..minOf(GROUP_MAX, game.maxPlayers)
        }
        if (!rangeOk) blockers += OnlineBlocker.PLAYER_COUNT_OUT_OF_RANGE
        return blockers
    }

    fun genderMatches(preference: GenderPreference, mine: PlayerGender, theirs: PlayerGender): Boolean =
        when (preference) {
            GenderPreference.ANY -> true
            GenderPreference.OPPOSITE_GENDER ->
                (mine == PlayerGender.FEMALE && theirs == PlayerGender.MALE) ||
                (mine == PlayerGender.MALE && theirs == PlayerGender.FEMALE)
            GenderPreference.SAME_GENDER ->
                mine != PlayerGender.UNSPECIFIED && mine == theirs
        }

    // Kod zaproszenia znanego gracza: deterministyczny z seeda, bez danych osobowych.
    fun inviteCode(seed: Long): String {
        val alphabet = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
        var value = seed
        return buildString {
            repeat(6) {
                val index = ((value % alphabet.length) + alphabet.length) % alphabet.length
                append(alphabet[index.toInt()]); value /= alphabet.length
            }
        }
    }
}

data class MatchTicket(
    val player: OnlinePlayer,
    val gameId: String,
    val audience: OnlineAudience,
    val genderPreference: GenderPreference = GenderPreference.ANY,
    val consent: OnlineConsent = OnlineConsent(),
    val enqueuedAt: Long = 0L
)

object Matchmaking {
    fun compatible(a: MatchTicket, b: MatchTicket): Boolean =
        a.player.id != b.player.id &&
        a.gameId == b.gameId && a.audience == b.audience &&
        a.player.ageVerified18 && b.player.ageVerified18 &&
        a.consent.ageVerified18 && b.consent.ageVerified18 &&
        a.consent.randomMatch && b.consent.randomMatch &&
        (a.audience != OnlineAudience.GROUP_SWINGERS || (a.consent.group && b.consent.group)) &&
        a.player.id !in b.player.blockedIds && b.player.id !in a.player.blockedIds &&
        OnlineRules.genderMatches(a.genderPreference, a.player.gender, b.player.gender) &&
        OnlineRules.genderMatches(b.genderPreference, b.player.gender, a.player.gender)

    // Najdłużej czekający zgodny kandydat (FIFO), nigdy zablokowany ani ja sam.
    fun findMatch(ticket: MatchTicket, queue: List<MatchTicket>): MatchTicket? =
        queue.filter { compatible(ticket, it) }.minByOrNull { it.enqueuedAt }

    // Grupa: gospodarz + zgodni kandydaci do żądanej liczby; pusty wynik,
    // gdy nie da się zebrać minimum grupy.
    fun formGroup(host: MatchTicket, queue: List<MatchTicket>, desiredPlayers: Int): List<MatchTicket> {
        if (desiredPlayers !in OnlineRules.GROUP_MIN..OnlineRules.GROUP_MAX) return emptyList()
        val picked = mutableListOf(host)
        for (candidate in queue.sortedBy { it.enqueuedAt }) {
            if (picked.size >= desiredPlayers) break
            if (picked.all { compatible(it, candidate) }) picked += candidate
        }
        return if (picked.size >= OnlineRules.GROUP_MIN) picked else emptyList()
    }
}

data class OnlineSession(
    val gameId: String,
    val players: List<OnlinePlayer> = emptyList(),
    val state: OnlineSessionState = OnlineSessionState.WAITING,
    val cameraEnabled: Boolean = false,
    val cameraConsentBy: Set<String> = emptySet(),
    val blockedIds: Set<String> = emptySet(),
    val reportedIds: Set<String> = emptySet()
) {
    val game: OnlineGame? get() = OnlineGameRegistry.byId(gameId)

    fun join(player: OnlinePlayer): OnlineSession {
        val g = game ?: return this
        if (state == OnlineSessionState.ENDED || !player.ageVerified18) return this
        if (player.id in blockedIds || players.any { it.id == player.id }) return this
        if (players.size >= g.maxPlayers) return this
        val joined = players + player
        return copy(players = joined,
            state = if (joined.size >= g.minPlayers) OnlineSessionState.READY else OnlineSessionState.WAITING)
    }

    // Kamera tylko za jawną zgodą każdego gracza; brak nagrywania w projekcie.
    fun start(withCamera: Boolean): OnlineSession {
        if (state != OnlineSessionState.READY) return this
        if (withCamera && !players.all { it.id in cameraConsentBy }) return this
        return copy(state = OnlineSessionState.ACTIVE, cameraEnabled = withCamera)
    }

    fun grantCameraConsent(playerId: String): OnlineSession =
        copy(cameraConsentBy = cameraConsentBy + playerId)

    // Odwołanie zgody na kamerę: kamera gaśnie natychmiast, sesja pauzuje.
    fun revokeCameraConsent(playerId: String): OnlineSession = copy(
        cameraConsentBy = cameraConsentBy - playerId,
        cameraEnabled = false,
        state = if (state == OnlineSessionState.ACTIVE) OnlineSessionState.PAUSED else state
    )

    fun block(playerId: String): OnlineSession = copy(
        blockedIds = blockedIds + playerId,
        players = players.filterNot { it.id == playerId },
        cameraConsentBy = cameraConsentBy - playerId
    )

    fun report(playerId: String): OnlineSession =
        copy(reportedIds = reportedIds + playerId)

    fun end(): OnlineSession =
        copy(state = OnlineSessionState.ENDED, cameraEnabled = false)
}
