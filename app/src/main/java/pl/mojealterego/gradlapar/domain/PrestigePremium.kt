package pl.mojealterego.gradlapar.domain

// Punkt 92 AAA: Prestige Premium — szata klasy premium nad tokenami
// PrestigeDesign (punkt 62). Czyste tokeny domenowe (testowalne na JVM):
// złote gradienty, ruch/mikrointerakcje, splash, typografia maison.
// Zero hard-coded kolorów poza tokenami: nowe odcienie złota są tu,
// UI mapuje je na Compose tak jak PrestigeDesign.
//
// Zaangażowanie TAK, dark patterns NIE: splash zawsze pomijalny i bez
// przymusowego oczekiwania, brak mechanik przymusu (streaki, presja czasu,
// ukryte wyjścia), prawo do „nie" i limity antyprzymusowe bez zmian,
// reduced-motion wyłącza ruch, TalkBack i cele >= 48 dp zachowane.

object PrestigePremium {

    // --- Złoto premium: gradient „płynnego złota" (dekoracja; tekst na nim
    //     zawsze ON_GOLD z PrestigeDesign, kontrast AA w testach punktu 93).
    const val GOLD_PALE: Long = 0xFFF7E3B0       // najjaśniejszy refleks
    const val GOLD_ANTIQUE: Long = 0xFF9A742F    // złoto antyczne (głębia)
    const val GOLD_ROSE: Long = 0xFFE8B48C       // złoto różane (ciepły akcent)

    /** Stopy gradientu złota: antyczne -> szampańskie -> refleks -> głębokie. */
    val GOLD_GRADIENT: List<Long> = listOf(
        GOLD_ANTIQUE, PrestigeDesign.GOLD_DEEP, PrestigeDesign.GOLD,
        GOLD_PALE, PrestigeDesign.GOLD_BRIGHT, GOLD_ROSE, GOLD_ANTIQUE
    )

    /** Poświata maison: śliwka -> glow -> śliwka (splash i nagłówek). */
    val MAISON_GLOW: List<Long> = listOf(
        PrestigeDesign.BACKGROUND, PrestigeDesign.BACKGROUND_GLOW,
        PrestigeDesign.BACKGROUND_MID, PrestigeDesign.BACKGROUND
    )

    // --- Typografia maison: większy display, szeroki tracking nadtytułu.
    const val TYPE_MAISON_DISPLAY_SP: Float = 40f    // Gra dla Par (splash)
    const val TYPE_MAISON_TITLE_SP: Float = 30f      // nagłówek ekranu głównego
    const val TRACKING_MAISON_SP: Float = 6f         // GRA DLA PAR
    const val TRACKING_DISPLAY_SP: Float = 2f
    const val MONOGRAM_SIZE_DP: Float = 96f          // romb z literą A (splash)
    const val FRAME_INSET_DP: Float = 16f            // podwójna złota rama
    const val FRAME_GAP_DP: Float = 6f

    // --- Ruch: czasy mikrointerakcji (ms). Spokojny, „hotelowy" rejestr:
    //     nic nie miga, nic nie pogania.
    const val MOTION_PANEL_ENTER_MS: Int = 420
    const val MOTION_PANEL_STAGGER_MS: Int = 60
    const val MOTION_CARD_FLIP_MS: Int = 560
    const val MOTION_CARD_ENTRANCE_MS: Int = 480
    const val MOTION_BUTTON_PRESS_MS: Int = 120
    const val MOTION_PROGRESS_MS: Int = 600
    const val MOTION_SHIMMER_MS: Int = 2800
    const val MOTION_SPLASH_FADE_MS: Int = 520
    const val PRESS_SCALE: Float = 0.97f
    const val PANEL_ENTER_OFFSET_DP: Float = 24f
    const val CARD_CAMERA_DISTANCE: Float = 18f      // perspektywa flip 3D

    /** Reduced-motion: każdy czas ruchu spada do 0 (statyczny odpowiednik). */
    fun durationMs(baseMs: Int, reducedMotion: Boolean): Int =
        if (reducedMotion) 0 else baseMs

    fun pressScale(reducedMotion: Boolean): Float =
        if (reducedMotion) 1f else PRESS_SCALE

    // --- Splash: drzwi maison, nie bariera. Zawsze pomijalny dotknięciem
    //     i przyciskiem >= 48 dp; auto-zamknięcie tylko przy pełnym ruchu
    //     i po czasie pozwalającym przeczytać tytuł. Zero przymusu.
    const val SPLASH_AUTO_DISMISS_MS: Int = 2400
    const val SPLASH_FORCED_WAIT_MS: Int = 0
    const val SPLASH_SKIPPABLE: Boolean = true

    fun splashAutoDismissMs(reducedMotion: Boolean): Int? =
        if (reducedMotion) null else SPLASH_AUTO_DISMISS_MS

    // --- Anty-dark-pattern: twarde strażniki szaty premium (testowane).
    const val MIN_TOUCH_DP: Float = PrestigeDesign.MIN_TOUCH_DP // 48 dp
    const val USES_STREAK_PRESSURE: Boolean = false
    const val USES_COUNTDOWN_PRESSURE: Boolean = false
    const val HIDES_EXIT_OR_NO: Boolean = false
    const val REQUIRES_CONSENT_FOR_MOTION: Boolean = false // ruch = tylko ozdoba

    /** Wszystkie nowe tokeny kolorów — kompletność jak w PrestigeDesign. */
    val COLOR_TOKENS: Map<String, Long> = linkedMapOf(
        "goldPale" to GOLD_PALE,
        "goldAntique" to GOLD_ANTIQUE,
        "goldRose" to GOLD_ROSE
    )

    /** Pary tekst/tło premium — każda musi spełniać WCAG AA. */
    val TEXT_PAIRS: List<Pair<Long, Long>> = listOf(
        GOLD_PALE to PrestigeDesign.BACKGROUND,
        GOLD_PALE to PrestigeDesign.SURFACE,
        GOLD_ROSE to PrestigeDesign.SURFACE,
        PrestigeDesign.ON_GOLD to GOLD_PALE,
        PrestigeDesign.ON_GOLD to PrestigeDesign.GOLD
    )
}
