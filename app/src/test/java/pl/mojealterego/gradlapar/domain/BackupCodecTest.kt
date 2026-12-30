package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test

class BackupCodecTest {
    private fun card(id: String = "custom-1") = GameCard(
        id, "Nasza karta 💞", "Zażółć gęślą jaźń — treść z emoji ✨ i znakami = : #",
        CardCategory.TOGETHER, Mood.ROMANTIC, 60, true, CardEffect.BONUS_HEARTS, 2
    )

    private fun entry(id: String = "session-1") = GameHistoryEntry(
        id, GameType.JOURNEY, "Ona", "On", 7, 5, 0, "🥐 Śniadanie do łóżka", 1_700_000_000_000L
    )

    @Test fun roundTripPreservesCardsHistoryAndUnicode() {
        val cards = listOf(card(), card("custom-2").copy(category = CardCategory.SURPRISE, mood = Mood.SPICY))
        val history = listOf(entry(), entry("session-2").copy(selectedGame = GameType.WHEEL, winnerPlayer = 1, finalPrize = null))
        val decoded = BackupCodec.decode(BackupCodec.encode(cards, history))
        assertNotNull(decoded)
        assertEquals(cards, decoded!!.customCards)
        assertEquals(history.sortedByDescending { it.completedAtEpochMillis }, decoded.history)
    }

    @Test fun emptyBackupRoundTrips() {
        val decoded = BackupCodec.decode(BackupCodec.encode(emptyList(), emptyList()))
        assertNotNull(decoded)
        assertTrue(decoded!!.customCards.isEmpty())
        assertTrue(decoded.history.isEmpty())
    }

    @Test fun corruptedOrUnknownBackupIsRejected() {
        assertNull(BackupCodec.decode(null))
        assertNull(BackupCodec.decode(""))
        assertNull(BackupCodec.decode("to nie jest kopia zapasowa"))
        val valid = BackupCodec.encode(listOf(card()), listOf(entry()))
        assertNull(BackupCodec.decode(valid.replace("backup_version=1", "backup_version=99")))
        assertNull(BackupCodec.decode(valid.replace("card_count=1", "card_count=1001")))
        assertNull(BackupCodec.decode(valid.replace("card_count=1", "card_count=-1")))
    }

    @Test fun tamperedCardFieldsAreRejected() {
        val valid = BackupCodec.encode(listOf(card()), emptyList())
        assertNull(BackupCodec.decode(valid.replace("card.0.category=TOGETHER", "card.0.category=NOPE")))
        assertNull(BackupCodec.decode(valid.replace("card.0.mood=ROMANTIC", "card.0.mood=NOPE")))
        assertNull(BackupCodec.decode(valid.replace("card.0.effect=BONUS_HEARTS", "card.0.effect=NOPE")))
        assertNull(BackupCodec.decode(valid.replace("card.0.seconds=60", "card.0.seconds=999999")))
        assertNull(BackupCodec.decode(valid.replace("card.0.effect_value=2", "card.0.effect_value=99")))
    }

    @Test fun duplicateCardIdsAreRejected() {
        val valid = BackupCodec.encode(listOf(card(), card()), emptyList())
        assertNull(BackupCodec.decode(valid))
    }

    @Test fun oversizedBackupIsRejected() {
        assertNull(BackupCodec.decode("x".repeat(BackupCodec.MAX_BACKUP_CHARS + 1)))
    }

    @Test fun encodeCapsCardsAtLimit() {
        val many = (1..1005).map { card("custom-$it") }
        val decoded = BackupCodec.decode(BackupCodec.encode(many, emptyList()))
        assertNotNull(decoded)
        assertEquals(BackupCodec.MAX_CUSTOM_CARDS, decoded!!.customCards.size)
    }

    @Test fun importedCardsAreMarkedCustom() {
        val decoded = BackupCodec.decode(BackupCodec.encode(listOf(card().copy(isCustom = false)), emptyList()))
        assertNotNull(decoded)
        assertTrue(decoded!!.customCards.all { it.isCustom })
    }
}
