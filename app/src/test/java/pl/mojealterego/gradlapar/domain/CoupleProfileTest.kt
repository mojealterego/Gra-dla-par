package pl.mojealterego.gradlapar.domain

import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CoupleProfileTest {
    private fun day(y: Int, m: Int, d: Int) = LocalDate.of(y, m, d).toEpochDay()

    @Test fun defaultsAreSane() {
        val p = CoupleProfile()
        assertNull(p.anniversaryEpochDay)
        assertEquals(2, p.weeklyEveningGoal)
        assertNull(p.daysTogether(day(2026, 12, 24)))
        assertNull(p.daysToNextAnniversary(day(2026, 12, 24)))
    }

    @Test fun daysTogetherCountsFromAnniversary() {
        val p = CoupleProfile(anniversaryEpochDay = day(2024, 12, 24))
        assertEquals(730L, p.daysTogether(day(2026, 12, 24)))
        assertEquals(0L, p.daysTogether(day(2024, 1, 1)))
    }

    @Test fun nextAnniversaryTodayAndUpcoming() {
        val p = CoupleProfile(anniversaryEpochDay = day(2020, 6, 15))
        assertEquals(0L, p.daysToNextAnniversary(day(2026, 6, 15)))
        assertEquals(1L, p.daysToNextAnniversary(day(2026, 6, 14)))
        assertEquals(364L, p.daysToNextAnniversary(day(2026, 6, 16)))
    }

    @Test fun nextAnniversaryBeforeStartIsStart() {
        val p = CoupleProfile(anniversaryEpochDay = day(2027, 1, 10))
        assertEquals(17L, p.daysToNextAnniversary(day(2026, 12, 24)))
    }

    @Test fun weeklyProgressCapsAtGoal() {
        val p = CoupleProfile(weeklyEveningGoal = 2)
        val today = day(2026, 12, 24)
        assertEquals(0f, p.weeklyProgress(emptyList(), today), 0.001f)
        assertEquals(0.5f, p.weeklyProgress(listOf(today), today), 0.001f)
        assertEquals(1f, p.weeklyProgress(listOf(today, today - 1, today - 2), today), 0.001f)
        assertEquals(0f, p.weeklyProgress(listOf(today - 7), today), 0.001f)
    }

    @Test fun sanitizedTrimsNoteAndGoal() {
        val p = CoupleProfile(weeklyEveningGoal = 7, note = "  wieczór  ")
        assertEquals("wieczór", p.sanitized().note)
    }

    @Test fun codecRoundTripWithUnicodeNote() {
        val p = CoupleProfile(day(2021, 2, 14), 3, Mood.ROMANTIC, "nasza rocznica 💛")
        assertEquals(p, CoupleProfileCodec.decode(CoupleProfileCodec.encode(p)))
        assertEquals(CoupleProfile(), CoupleProfileCodec.decode(CoupleProfileCodec.encode(CoupleProfile())))
    }

    @Test fun codecRejectsCorrupt() {
        assertNull(CoupleProfileCodec.decode(null))
        assertNull(CoupleProfileCodec.decode("v2|-|2|MIXED|"))
        assertNull(CoupleProfileCodec.decode("v1|-|9|MIXED|"))
        assertNull(CoupleProfileCodec.decode("v1|-|2|NOPE|"))
        assertNull(CoupleProfileCodec.decode("v1|abc|2|MIXED|"))
        assertEquals(CoupleProfile(), CoupleProfileCodec.decodeOrDefault("garbage"))
    }
}
