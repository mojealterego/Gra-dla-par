package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BoundaryMapTest {
    @Test fun areasCompleteAndUnique() {
        assertEquals(12, BoundaryMap.areas.size)
        assertEquals(12, BoundaryMap.areas.toSet().size)
        assertTrue(BoundaryMap.areas.all { it.isNotBlank() })
    }

    @Test fun commonNeedsBothAnswers() {
        assertNull(BoundaryMap.common(null, ComfortLevel.YES))
        assertNull(BoundaryMap.common(ComfortLevel.YES, null))
        assertNull(BoundaryMap.common(null, null))
    }

    @Test fun stopAlwaysWins() {
        assertEquals(ComfortLevel.STOP, BoundaryMap.common(ComfortLevel.STOP, ComfortLevel.YES))
        assertEquals(ComfortLevel.STOP, BoundaryMap.common(ComfortLevel.MAYBE, ComfortLevel.STOP))
        assertEquals(ComfortLevel.STOP, BoundaryMap.common(ComfortLevel.STOP, ComfortLevel.STOP))
    }

    @Test fun maybeAndYesIntersection() {
        assertEquals(ComfortLevel.MAYBE, BoundaryMap.common(ComfortLevel.MAYBE, ComfortLevel.YES))
        assertEquals(ComfortLevel.MAYBE, BoundaryMap.common(ComfortLevel.MAYBE, ComfortLevel.MAYBE))
        assertEquals(ComfortLevel.YES, BoundaryMap.common(ComfortLevel.YES, ComfortLevel.YES))
    }

    @Test fun answeringAndSwitching() {
        var s = BoundaryMapSession()
        assertEquals(0, s.answeredCount(0))
        s = s.answer(0, 0, ComfortLevel.YES).answer(0, 1, ComfortLevel.STOP)
        assertEquals(2, s.answeredCount(0))
        assertEquals(0, s.answeredCount(1))
        assertFalse(s.bothAnswered)
        s = s.switchPlayer()
        assertEquals(1, s.currentPlayer)
        assertEquals(0, s.switchPlayer().currentPlayer)
    }

    @Test fun invalidIndicesIgnored() {
        val s = BoundaryMapSession()
        assertEquals(s, s.answer(2, 0, ComfortLevel.YES))
        assertEquals(s, s.answer(0, 99, ComfortLevel.YES))
        assertEquals(s, s.answer(0, -1, ComfortLevel.YES))
        assertEquals(s, s.skip(5, 0))
        assertNull(s.commonLevel(99))
        assertEquals(0, s.answeredCount(7))
    }

    @Test fun skipClearsAnswer() {
        var s = BoundaryMapSession().answer(0, 3, ComfortLevel.YES)
        assertEquals(1, s.answeredCount(0))
        s = s.skip(0, 3)
        assertEquals(0, s.answeredCount(0))
        assertNull(s.commonLevel(3))
    }

    @Test fun fullMapGroupsAreas() {
        var s = BoundaryMapSession()
        for (i in BoundaryMap.areas.indices) {
            s = s.answer(0, i, ComfortLevel.YES)
            s = s.answer(1, i, when (i % 3) {
                0 -> ComfortLevel.YES
                1 -> ComfortLevel.MAYBE
                else -> ComfortLevel.STOP
            })
        }
        assertTrue(s.bothAnswered)
        assertEquals(4, s.greenAreas.size)
        assertEquals(4, s.talkAreas.size)
        assertEquals(4, s.stopAreas.size)
        assertEquals(BoundaryMap.areas[0], s.greenAreas[0])
        assertEquals(BoundaryMap.areas[2], s.stopAreas[0])
    }

    @Test fun answerCanBeChangedAndReset() {
        var s = BoundaryMapSession()
            .answer(0, 0, ComfortLevel.STOP)
            .answer(1, 0, ComfortLevel.YES)
        assertEquals(ComfortLevel.STOP, s.commonLevel(0))
        s = s.answer(0, 0, ComfortLevel.YES)
        assertEquals(ComfortLevel.YES, s.commonLevel(0))
        assertEquals(BoundaryMapSession(), s.reset())
    }
}
