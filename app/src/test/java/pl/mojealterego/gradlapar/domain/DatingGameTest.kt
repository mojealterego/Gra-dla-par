package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DatingGameTest {
    private fun profile(
        id: String, gender: PlayerGender, seeking: PlayerGender,
        goal: DatingGoal = DatingGoal.COFFEE, place: IntimatePlace? = null,
        expectations: Set<String> = setOf("rozmowa", "humor"),
        consent: Boolean = true
    ) = DatingProfile(
        id = id, gender = gender, seekingGenders = setOf(seeking),
        goal = goal, place = place, radiusKm = 15, expectations = expectations,
        ageVerified18 = true, photoVerification = PhotoVerification.VERIFIED,
        consentToBlindDate = consent)

    private val anna = profile("anna", PlayerGender.FEMALE, PlayerGender.MALE)
    private val piotr = profile("piotr", PlayerGender.MALE, PlayerGender.FEMALE)

    @Test fun botQuestionsAndPhotoPrompt() {
        assertTrue(DatingBot.expectationQuestions.size >= 4)
        assertEquals(DatingBot.photoPrompt(5), DatingBot.photoPrompt(5))
        assertTrue(DatingBot.photoPrompt(-1) in DatingBot.photoPrompts)
        assertFalse(anna.photoSharedWithPlayers)
    }

    @Test fun intimateGoalRequiresPlaceOthersForbidIt() {
        val noPlace = profile("x", PlayerGender.FEMALE, PlayerGender.MALE,
            DatingGoal.INTIMATE_DATE, place = null)
        assertTrue(DatingBlocker.PLACE_REQUIRED in noPlace.validationBlockers())
        val coffeePlace = anna.copy(place = IntimatePlace.HOTEL)
        assertTrue(DatingBlocker.PLACE_NOT_ALLOWED in coffeePlace.validationBlockers())
        IntimatePlace.values().forEach { place ->
            val ok = profile("y", PlayerGender.FEMALE, PlayerGender.MALE,
                DatingGoal.INTIMATE_DATE, place)
            assertTrue(ok.readyToMatch)
        }
    }

    @Test fun unverifiedAgeOrPhotoCannotMatch() {
        assertNull(DatingMatcher.match(anna.copy(ageVerified18 = false), piotr, 3.0))
        assertNull(DatingMatcher.match(
            anna.copy(photoVerification = PhotoVerification.PENDING), piotr, 3.0))
        assertNull(DatingMatcher.match(anna.copy(radiusKm = 0), piotr, 3.0))
    }

    @Test fun hardFiltersGoalPlaceDistanceSeekingBlocks() {
        val date = profile("d", PlayerGender.MALE, PlayerGender.FEMALE, DatingGoal.DATE)
        assertTrue(DatingBlocker.GOAL_MISMATCH in DatingMatcher.pairBlockers(anna, date, 3.0))
        assertTrue(DatingBlocker.TOO_FAR in DatingMatcher.pairBlockers(anna, piotr, 20.0))
        val notSeeking = piotr.copy(seekingGenders = setOf(PlayerGender.MALE))
        assertTrue(DatingBlocker.NOT_MUTUALLY_SOUGHT in DatingMatcher.pairBlockers(anna, notSeeking, 3.0))
        val blocked = piotr.copy(blockedIds = setOf("anna"))
        assertTrue(DatingBlocker.BLOCKED in DatingMatcher.pairBlockers(anna, blocked, 3.0))
        val intimateHotel = profile("h", PlayerGender.FEMALE, PlayerGender.MALE,
            DatingGoal.INTIMATE_DATE, IntimatePlace.HOTEL)
        val intimateHome = profile("m", PlayerGender.MALE, PlayerGender.FEMALE,
            DatingGoal.INTIMATE_DATE, IntimatePlace.AT_MY_PLACE)
        assertTrue(DatingBlocker.PLACE_MISMATCH in
            DatingMatcher.pairBlockers(intimateHotel, intimateHome, 3.0))
    }

    @Test fun dealBreakersReject() {
        val picky = piotr.copy(dealBreakers = setOf("humor"))
        assertNull(DatingMatcher.match(anna, picky, 3.0))
    }

    @Test fun scoringBySharedExpectations() {
        assertEquals(100, DatingMatcher.score(anna, piotr))
        val half = piotr.copy(expectations = setOf("rozmowa", "sport"))
        assertEquals(33, DatingMatcher.score(anna, half))
        val empty = anna.copy(expectations = emptySet())
        assertEquals(50, DatingMatcher.score(empty, empty.copy(id = "z")))
    }

    @Test fun bestMatchPicksHighestScore() {
        val weak = piotr.copy(id = "weak", expectations = setOf("sport"))
        val strong = piotr.copy(id = "strong")
        val best = DatingMatcher.bestMatch(anna, listOf(weak to 2.0, strong to 5.0))
        assertEquals("strong", best!!.secondId)
        assertNull(DatingMatcher.bestMatch(anna, listOf(weak to 99.0)))
    }

    @Test fun blindDateNeedsBothConsentsAndPublicFirstMeeting() {
        assertNull(BlindDate.propose(anna, piotr.copy(consentToBlindDate = false), 3.0))
        val proposal = BlindDate.propose(anna, piotr, 3.0)!!
        assertTrue(proposal.firstMeetingPublicPlace)
        assertFalse(proposal.chatUnlocked)
        assertFalse(BlindDate.accept(proposal, true, false).chatUnlocked)
        assertTrue(BlindDate.accept(proposal, true, true).chatUnlocked)
    }
}
