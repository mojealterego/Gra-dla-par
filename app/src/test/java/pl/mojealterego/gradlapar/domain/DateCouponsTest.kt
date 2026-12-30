package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DateCouponsTest {
    @Test fun deckHas52UniqueCoupons() {
        assertEquals(52, DateCoupons.coupons.size)
        assertEquals(52, DateCoupons.coupons.map { it.id }.toSet().size)
        assertEquals(52, DateCoupons.coupons.map { it.text }.toSet().size)
        assertTrue(DateCoupons.coupons.all { it.title.isNotBlank() && it.text.isNotBlank() })
    }

    @Test fun themesBalanced() {
        val byTheme = DateCoupons.coupons.groupBy { it.theme }
        assertEquals(13, byTheme.size)
        assertTrue(byTheme.values.all { it.size == 4 })
    }

    @Test fun byIdLookup() {
        assertEquals(DateCoupons.coupons[0], DateCoupons.byId("coupon-1"))
        assertEquals(DateCoupons.coupons[51], DateCoupons.byId("coupon-52"))
        assertNull(DateCoupons.byId("coupon-99"))
        assertNull(DateCoupons.byId(""))
    }

    @Test fun drawDeterministic() {
        val a = DateCouponsSession().draw(7)
        val b = DateCouponsSession().draw(7)
        assertEquals(a.currentId, b.currentId)
        assertTrue(a.current != null)
        assertEquals(52, a.remaining.size)
    }

    @Test fun drawWhileCurrentIgnored() {
        val s = DateCouponsSession().draw(3)
        assertEquals(s, s.draw(100))
    }

    @Test fun redeemRemovesFromPool() {
        var s = DateCouponsSession().draw(0)
        val drawn = s.currentId
        s = s.redeem()
        assertNull(s.currentId)
        assertEquals(1, s.redeemed)
        assertEquals(51, s.remaining.size)
        assertTrue(s.remaining.none { it.id == drawn })
        assertEquals(s, s.redeem())
    }

    @Test fun skipReturnsCouponToPool() {
        var s = DateCouponsSession().draw(5)
        val drawn = s.currentId
        s = s.skip()
        assertNull(s.currentId)
        assertEquals(0, s.redeemed)
        assertEquals(52, s.remaining.size)
        assertTrue(s.remaining.any { it.id == drawn })
    }

    @Test fun noRepeatsUntilExhausted() {
        var s = DateCouponsSession()
        val seen = mutableSetOf<String>()
        repeat(52) { i ->
            s = s.draw(i * 31L + 7)
            val id = s.currentId!!
            assertFalse(id in seen)
            seen.add(id)
            s = s.redeem()
        }
        assertEquals(52, seen.size)
        assertTrue(s.exhausted)
        assertEquals(s, s.draw(1))
        assertEquals(DateCouponsSession(), s.reset())
    }

    @Test fun negativeSeedDrawsValidCoupon() {
        val s = DateCouponsSession().draw(-12345)
        assertTrue(s.current in DateCoupons.coupons)
    }
}
