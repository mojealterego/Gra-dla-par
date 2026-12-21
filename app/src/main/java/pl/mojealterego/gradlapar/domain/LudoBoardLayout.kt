package pl.mojealterego.gradlapar.domain

/**
 * Współrzędne planszy Chińczyka przeniesione z LUDO_TRACK / LUDO_HOMES / LUDO_BASES
 * w dostarczonym HTML. Współrzędne są indeksowane od zera na siatce 11 × 11.
 */
object LudoBoardLayout {
    val track: List<Pair<Int, Int>> = listOf(
        10 to 4, 9 to 4, 8 to 4, 7 to 4, 6 to 4,
        6 to 3, 6 to 2, 6 to 1, 6 to 0, 5 to 0,
        4 to 0, 4 to 1, 4 to 2, 4 to 3, 4 to 4,
        3 to 4, 2 to 4, 1 to 4, 0 to 4, 0 to 5,
        0 to 6, 1 to 6, 2 to 6, 3 to 6, 4 to 6,
        4 to 7, 4 to 8, 4 to 9, 4 to 10, 5 to 10,
        6 to 10, 6 to 9, 6 to 8, 6 to 7, 6 to 6,
        7 to 6, 8 to 6, 9 to 6, 10 to 6, 10 to 5
    )

    val homes: List<List<Pair<Int, Int>>> = listOf(
        listOf(9 to 5, 8 to 5, 7 to 5, 6 to 5),
        listOf(1 to 5, 2 to 5, 3 to 5, 4 to 5)
    )

    val bases: List<List<Pair<Int, Int>>> = listOf(
        listOf(8 to 1, 8 to 2, 9 to 1, 9 to 2),
        listOf(1 to 8, 1 to 9, 2 to 8, 2 to 9)
    )

    fun trackIndex(player: Int, progress: Int): Int {
        if (progress !in 0..39) return -1
        return ((if (player == 0) 0 else 20) + progress) % 40
    }

    fun position(player: Int, pawn: Int, progress: Int): Pair<Int, Int> = when {
        progress == -1 -> bases[player][pawn]
        progress in 0..39 -> track[trackIndex(player, progress)]
        else -> homes[player][(progress - 40).coerceIn(0, 3)]
    }
}
