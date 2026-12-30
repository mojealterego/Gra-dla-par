package pl.mojealterego.gradlapar.domain

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Punkt 62 AAA — system designu „Prestige": profesjonalna, elegancka
 * i prestiżowa szata graficzna całego UI.
 *
 * Czyste tokeny domenowe (ARGB jako Long, rozmiary jako liczby), bez
 * zależności od Compose/Androida — dzięki temu kontrast WCAG i kompletność
 * tokenów da się testować na JVM. Warstwa UI (GameTheme w GameScreen)
 * mapuje te tokeny na Color/Dp/Sp; to jedyne źródło prawdy palety.
 * Offline: żadnych fontów ani zasobów z sieci, tylko systemowy krój.
 */
object PrestigeDesign {

    // --- Paleta: głęboka śliwka/czerń, szampańskie złoto, róż perłowy,
    //     kość słoniowa. Wszystkie pary tekst/tło spełniają WCAG AA
    //     (tekst zwykły >= 4.5:1) — dowodzą tego testy kontrastu.
    const val BACKGROUND: Long = 0xFF0D0614          // śliwkowa czerń
    const val BACKGROUND_MID: Long = 0xFF1B0B26      // gradient wieczorny
    const val BACKGROUND_GLOW: Long = 0xFF2E123D     // poświata gradientu
    const val SURFACE: Long = 0xFF21102E             // panel
    const val SURFACE_RAISED: Long = 0xFF2B1738      // panel wyniesiony
    const val SURFACE_SUNKEN: Long = 0xFF150A20      // wnęka / tor paska
    const val GOLD: Long = 0xFFE3C27A                // złoto szampańskie
    const val GOLD_BRIGHT: Long = 0xFFF2D492         // złoto jasne (akcent)
    const val GOLD_DEEP: Long = 0xFFB98A3E           // złoto głębokie (linie)
    const val ON_GOLD: Long = 0xFF241203             // tekst na złocie
    const val ROSE_PEARL: Long = 0xFFF0B4C0          // róż perłowy
    const val ROSE_DEEP: Long = 0xFFD98AA0           // róż głęboki
    const val IVORY: Long = 0xFFF7EFE3               // kość słoniowa (tekst)
    const val TEXT_MUTED: Long = 0xFFD8C7D9          // tekst drugorzędny
    const val TEXT_FAINT: Long = 0xFFBFA9C2          // podpisy (nadal AA)
    const val SELECTED: Long = 0xFF5A2545            // wybór / aktywny
    const val UNSELECTED: Long = 0xFF1B0F26          // niewybrany
    const val PLAYER_ONE: Long = 0xFFF2A0B5          // gracz 1 (róż)
    const val PLAYER_TWO: Long = 0xFFB7A6F2          // gracz 2 (fiolet)
    const val SUCCESS: Long = 0xFF8FD0A8
    const val WARNING: Long = 0xFFF2C879
    const val DANGER: Long = 0xFFF2A3A3
    const val DICE_FACE: Long = 0xFFFFF6E8           // ścianka kostki

    // Pola plansz i koła — przygaszone klejnoty na śliwkowym tle.
    const val TILE_START: Long = 0xFF2E5C46
    const val TILE_FINISH: Long = 0xFF8A6A2F
    const val TILE_OCCUPIED: Long = 0xFF6E2F4C
    const val TILE_IDLE: Long = 0xFF20122E
    const val BOARD_CENTER: Long = 0xFF4A3548
    const val BOARD_SPECIAL: Long = 0xFF5C3A52
    const val BOARD_TRACK: Long = 0xFF2E1D38
    const val BOARD_HOME_ONE: Long = 0xFF4E2A3C
    const val BOARD_HOME_TWO: Long = 0xFF332A52
    const val BOARD_BASE_ONE: Long = 0xFF3A2230
    const val BOARD_BASE_TWO: Long = 0xFF282142
    const val DIVIDER: Long = 0xFF4A3350

    /** Osiem pól koła: klejnotowe, przygaszone, spójne z paletą. */
    val WHEEL: List<Long> = listOf(
        0xFF6E2F4C, 0xFF3E3570, 0xFF7A4453, 0xFF8A6A2F,
        0xFF2E5C46, 0xFF5C3A66, 0xFF8A5468, 0xFF55498A
    )

    /** Wszystkie tokeny kolorów z nazwami — kompletność i unikalność. */
    val COLOR_TOKENS: Map<String, Long> = linkedMapOf(
        "background" to BACKGROUND,
        "backgroundMid" to BACKGROUND_MID,
        "backgroundGlow" to BACKGROUND_GLOW,
        "surface" to SURFACE,
        "surfaceRaised" to SURFACE_RAISED,
        "surfaceSunken" to SURFACE_SUNKEN,
        "gold" to GOLD,
        "goldBright" to GOLD_BRIGHT,
        "goldDeep" to GOLD_DEEP,
        "onGold" to ON_GOLD,
        "rosePearl" to ROSE_PEARL,
        "roseDeep" to ROSE_DEEP,
        "ivory" to IVORY,
        "textMuted" to TEXT_MUTED,
        "textFaint" to TEXT_FAINT,
        "selected" to SELECTED,
        "unselected" to UNSELECTED,
        "playerOne" to PLAYER_ONE,
        "playerTwo" to PLAYER_TWO,
        "success" to SUCCESS,
        "warning" to WARNING,
        "danger" to DANGER,
        "diceFace" to DICE_FACE,
        "tileStart" to TILE_START,
        "tileFinish" to TILE_FINISH,
        "tileOccupied" to TILE_OCCUPIED,
        "tileIdle" to TILE_IDLE,
        "boardCenter" to BOARD_CENTER,
        "boardSpecial" to BOARD_SPECIAL,
        "boardTrack" to BOARD_TRACK,
        "boardHomeOne" to BOARD_HOME_ONE,
        "boardHomeTwo" to BOARD_HOME_TWO,
        "boardBaseOne" to BOARD_BASE_ONE,
        "boardBaseTwo" to BOARD_BASE_TWO,
        "divider" to DIVIDER
    )

    // --- Typografia: skala prestiżowa, nagłówki z letter-spacingiem.
    //     Krój systemowy (offline); elegancję robią wagi i odstępy.
    const val TYPE_DISPLAY_SP: Float = 34f       // tytuł aplikacji
    const val TYPE_HEADLINE_SP: Float = 22f      // nagłówek sekcji / karty
    const val TYPE_TITLE_SP: Float = 17f         // tytuł panelu
    const val TYPE_BODY_LARGE_SP: Float = 16f    // treść karty (punkt 129)
    const val TYPE_BODY_SP: Float = 15f          // tekst główny
    const val TYPE_BODY_MEDIUM_SP: Float = 14f   // tekst pomocniczy (punkt 129)
    const val TYPE_BODY_SMALL_SP: Float = 13f
    const val TYPE_CAPTION_SP: Float = 12f       // podpisy (min. czytelne)
    const val TYPE_OVERLINE_SP: Float = 11f      // nadtytuł / tagline
    const val TRACKING_OVERLINE_SP: Float = 3f   // szeroki tracking tagline
    const val TRACKING_HEADLINE_SP: Float = 0.5f
    const val TRACKING_BUTTON_SP: Float = 0.8f
    const val LINE_HEIGHT_BODY: Float = 1.45f

    // --- Kształt i rytm: promienie, hairline, elevacje, siatka 8 pt.
    const val RADIUS_PANEL_DP: Float = 24f
    const val RADIUS_CARD_DP: Float = 20f
    const val RADIUS_CONTROL_DP: Float = 16f     // przyciski i chipy
    const val RADIUS_TILE_DP: Float = 10f        // pola plansz
    const val HAIRLINE_DP: Float = 1f            // złota linia hairline
    const val ELEVATION_PANEL_DP: Float = 6f
    const val ELEVATION_RAISED_DP: Float = 10f
    const val SPACE_UNIT_DP: Float = 8f          // siatka 8 pt
    const val SCREEN_PADDING_DP: Float = 20f
    const val PANEL_PADDING_DP: Float = 20f
    const val PANEL_SPACING_DP: Float = 16f
    const val MIN_TOUCH_DP: Float = 48f          // cel dotykowy (a11y)

    /** Skala odstępów: wielokrotności jednostki 8 pt (poza hairline). */
    val SPACING_SCALE_DP: List<Float> = listOf(4f, 8f, 12f, 16f, 20f, 24f, 32f, 40f)

    // --- Stany przycisków: primary złoty, secondary obrys złoty,
    //     ghost bez tła, disabled przygaszony. Tekst zawsze AA.
    const val BUTTON_PRIMARY_BG: Long = GOLD
    const val BUTTON_PRIMARY_TEXT: Long = ON_GOLD
    const val BUTTON_PRIMARY_DISABLED_BG: Long = 0xFF5C4B26
    const val BUTTON_PRIMARY_DISABLED_TEXT: Long = 0xFFD8C7D9
    const val BUTTON_SECONDARY_TEXT: Long = GOLD_BRIGHT
    const val BUTTON_SECONDARY_BORDER: Long = GOLD_DEEP
    const val BUTTON_GHOST_TEXT: Long = ROSE_PEARL
    const val CHIP_SELECTED_BG: Long = SELECTED
    const val CHIP_SELECTED_TEXT: Long = IVORY
    const val CHIP_UNSELECTED_BG: Long = UNSELECTED
    const val CHIP_UNSELECTED_TEXT: Long = TEXT_MUTED
    const val FIELD_TEXT: Long = IVORY
    const val FIELD_LABEL: Long = TEXT_MUTED
    const val FIELD_BORDER: Long = GOLD_DEEP
    const val FIELD_BORDER_FOCUSED: Long = GOLD
    const val PROGRESS_FILL: Long = GOLD
    const val PROGRESS_TRACK: Long = SURFACE_SUNKEN

    /** Pary tekst/tło używane w UI — każda musi spełniać WCAG AA. */
    val TEXT_PAIRS: List<Pair<Long, Long>> = listOf(
        IVORY to BACKGROUND, IVORY to SURFACE, IVORY to SURFACE_RAISED,
        IVORY to SELECTED, IVORY to UNSELECTED,
        GOLD to BACKGROUND, GOLD to SURFACE, GOLD_BRIGHT to SURFACE,
        ROSE_PEARL to BACKGROUND, ROSE_PEARL to SURFACE,
        ROSE_DEEP to SURFACE, TEXT_MUTED to SURFACE,
        TEXT_FAINT to SURFACE, TEXT_FAINT to BACKGROUND,
        PLAYER_ONE to SURFACE, PLAYER_TWO to SURFACE,
        SUCCESS to SURFACE, WARNING to SURFACE, DANGER to SURFACE,
        ON_GOLD to GOLD, ON_GOLD to GOLD_BRIGHT,
        BUTTON_PRIMARY_DISABLED_TEXT to BUTTON_PRIMARY_DISABLED_BG,
        CHIP_SELECTED_TEXT to CHIP_SELECTED_BG,
        CHIP_UNSELECTED_TEXT to CHIP_UNSELECTED_BG,
        FIELD_TEXT to SURFACE, FIELD_LABEL to SURFACE,
        BACKGROUND to DICE_FACE
    )

    /** Luminancja względna WCAG 2.x dla koloru ARGB. */
    fun relativeLuminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val srgb = ((argb shr shift) and 0xFF).toDouble() / 255.0
            return if (srgb <= 0.03928) srgb / 12.92
            else ((srgb + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }

    /** Współczynnik kontrastu WCAG (1.0–21.0), symetryczny. */
    fun contrastRatio(first: Long, second: Long): Double {
        val l1 = relativeLuminance(first)
        val l2 = relativeLuminance(second)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    /** WCAG AA: tekst zwykły >= 4.5, duży/elementy UI >= 3.0. */
    fun meetsAa(foreground: Long, background: Long, largeText: Boolean = false): Boolean =
        contrastRatio(foreground, background) >= if (largeText) 3.0 else 4.5
}
