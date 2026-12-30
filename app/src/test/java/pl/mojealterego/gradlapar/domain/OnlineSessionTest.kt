package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineSessionTest {
    private val adult = OnlinePlayer("a", PlayerGender.FEMALE, ageVerified18 = true)
    private val fullConsent = OnlineConsent(true, camera = true, microphone = true, group = true, randomMatch = true)

    @Test fun registryCoversEveryGame() {
        val ids = OnlineGameRegistry.games.map { it.id }
        assertEquals(100, ids.size) // 30 + 70 gier PDF (punkt 112); oczekiwanie zaktualizowane w punkcie 113; assertEquals(ids.size, ids.toSet().size)
        listOf("journey","ludo_spicy","ludo_classic","wheel","protocol",
            "therapy_bridge","never","royal_truth","chemia","library",
            "talk_flirt_dare","tenderness_dice","velvet_lattice",
            "poker","blackjack","war","makao","rummy",
            "royal_party","boundary_map","five_senses","date_coupons")
            .forEach { assertTrue(it, OnlineGameRegistry.byId(it) != null) }
        assertTrue(OnlineGameRegistry.games.filter { it.id != "royal_party" }.all { it.coupleSupported })
        assertFalse(OnlineGameRegistry.byId("royal_party")!!.coupleSupported)
        assertTrue(OnlineGameRegistry.games.all { it.groupSupported && it.groupNote.isNotBlank() })
        assertEquals(4, OnlineGameRegistry.byId("ludo_spicy")!!.maxPlayers)
        assertEquals(8, OnlineGameRegistry.byId("poker")!!.maxPlayers)
        assertEquals(6, OnlineGameRegistry.byId("rummy")!!.maxPlayers)
    }

    @Test fun validKnownInvitePasses() {
        val request = OnlineSessionRequest("journey", adult,
            inviteCode = "ABC234", cameraEnabled = true, consent = fullConsent)
        assertTrue(OnlineRules.validate(request).isEmpty())
    }

    @Test fun ageAndConsentsAreMandatory() {
        val minor = OnlineSessionRequest("journey",
            OnlinePlayer("x", ageVerified18 = false),
            partnerKind = PartnerKind.RANDOM, cameraEnabled = true,
            microphoneEnabled = true, consent = OnlineConsent())
        val blockers = OnlineRules.validate(minor)
        assertTrue(OnlineBlocker.AGE_NOT_VERIFIED in blockers)
        assertTrue(OnlineBlocker.CAMERA_CONSENT_MISSING in blockers)
        assertTrue(OnlineBlocker.MICROPHONE_CONSENT_MISSING in blockers)
        assertTrue(OnlineBlocker.RANDOM_MATCH_CONSENT_MISSING in blockers)
    }

    @Test fun groupNeedsConsentAndSizeWithinGameLimit() {
        val group = OnlineSessionRequest("ludo_classic", adult,
            audience = OnlineAudience.GROUP_SWINGERS, desiredPlayers = 8,
            inviteCode = "ABC234", consent = fullConsent.copy(group = false))
        val blockers = OnlineRules.validate(group)
        assertTrue(OnlineBlocker.GROUP_CONSENT_MISSING in blockers)
        assertTrue(OnlineBlocker.PLAYER_COUNT_OUT_OF_RANGE in blockers)
        val ok = group.copy(desiredPlayers = 4, consent = fullConsent)
        assertTrue(OnlineRules.validate(ok).isEmpty())
    }

    @Test fun knownInviteNeedsCode() {
        val request = OnlineSessionRequest("wheel", adult, consent = fullConsent)
        assertTrue(OnlineBlocker.INVITE_CODE_MISSING in OnlineRules.validate(request))
    }

    @Test fun oppositeGenderPreferenceIsUserFilter() {
        assertTrue(OnlineRules.genderMatches(GenderPreference.OPPOSITE_GENDER, PlayerGender.FEMALE, PlayerGender.MALE))
        assertFalse(OnlineRules.genderMatches(GenderPreference.OPPOSITE_GENDER, PlayerGender.FEMALE, PlayerGender.FEMALE))
        assertFalse(OnlineRules.genderMatches(GenderPreference.OPPOSITE_GENDER, PlayerGender.UNSPECIFIED, PlayerGender.MALE))
        assertTrue(OnlineRules.genderMatches(GenderPreference.ANY, PlayerGender.UNSPECIFIED, PlayerGender.MALE))
    }

    @Test fun inviteCodeDeterministic() {
        assertEquals(6, OnlineRules.inviteCode(42).length)
        assertEquals(OnlineRules.inviteCode(42), OnlineRules.inviteCode(42))
        assertEquals(OnlineRules.inviteCode(-7), OnlineRules.inviteCode(-7))
    }

    private fun ticket(id: String, gender: PlayerGender, at: Long,
                       pref: GenderPreference = GenderPreference.OPPOSITE_GENDER,
                       blocked: Set<String> = emptySet()) = MatchTicket(
        OnlinePlayer(id, gender, ageVerified18 = true, blockedIds = blocked),
        "never", OnlineAudience.COUPLE, pref, fullConsent, at)

    @Test fun randomMatchRespectsPreferenceBlocksAndFifo() {
        val me = ticket("me", PlayerGender.FEMALE, 10)
        val sameGender = ticket("s", PlayerGender.FEMALE, 1)
        val blocked = ticket("b", PlayerGender.MALE, 2, blocked = setOf("me"))
        val later = ticket("l", PlayerGender.MALE, 5)
        val earlier = ticket("e", PlayerGender.MALE, 3)
        val match = Matchmaking.findMatch(me, listOf(sameGender, blocked, later, earlier, me))
        assertEquals("e", match!!.player.id)
        assertNull(Matchmaking.findMatch(me, listOf(sameGender, blocked)))
    }

    @Test fun groupFormationNeedsMinimumAndCompatibility() {
        val host = MatchTicket(adult, "royal_truth", OnlineAudience.GROUP_SWINGERS,
            GenderPreference.ANY, fullConsent, 0)
        fun member(id: String, at: Long) = MatchTicket(
            OnlinePlayer(id, PlayerGender.MALE, ageVerified18 = true),
            "royal_truth", OnlineAudience.GROUP_SWINGERS, GenderPreference.ANY, fullConsent, at)
        val group = Matchmaking.formGroup(host, listOf(member("m1", 1), member("m2", 2)), 3)
        assertEquals(3, group.size)
        assertTrue(Matchmaking.formGroup(host, listOf(member("m1", 1)), 3).isEmpty())
        assertTrue(Matchmaking.formGroup(host, listOf(member("m1", 1), member("m2", 2)), 9).isEmpty())
    }

    @Test fun sessionLifecycleAndCameraConsent() {
        var session = OnlineSession("chemia").join(adult)
        assertEquals(OnlineSessionState.WAITING, session.state)
        session = session.join(OnlinePlayer("b", PlayerGender.MALE, ageVerified18 = true))
        assertEquals(OnlineSessionState.READY, session.state)
        // Kamera bez zgody obojga nie startuje.
        assertEquals(OnlineSessionState.READY, session.start(withCamera = true).state)
        session = session.grantCameraConsent("a").grantCameraConsent("b").start(withCamera = true)
        assertEquals(OnlineSessionState.ACTIVE, session.state); assertTrue(session.cameraEnabled)
        // Odwołanie zgody gasi kamerę i pauzuje.
        session = session.revokeCameraConsent("b")
        assertFalse(session.cameraEnabled); assertEquals(OnlineSessionState.PAUSED, session.state)
        assertEquals(OnlineSessionState.ENDED, session.end().state)
    }

    @Test fun joinRejectsMinorsDuplicatesAndBlocked() {
        var session = OnlineSession("wheel").join(adult)
        session = session.join(OnlinePlayer("kid", ageVerified18 = false))
        session = session.join(adult)
        assertEquals(1, session.players.size)
        session = session.block("bad").join(OnlinePlayer("bad", ageVerified18 = true))
        assertEquals(1, session.players.size)
        session = session.report("bad")
        assertTrue("bad" in session.reportedIds)
    }

    @Test fun newGamesValidateForCoupleAndGroup() {
        listOf("boundary_map","five_senses","date_coupons").forEach { id ->
            val couple = OnlineSessionRequest(id, adult, inviteCode = "ABC234",
                cameraEnabled = true, consent = fullConsent)
            assertTrue(id, OnlineRules.validate(couple).isEmpty())
            val group = couple.copy(audience = OnlineAudience.GROUP_SWINGERS, desiredPlayers = 5)
            assertTrue(id, OnlineRules.validate(group).isEmpty())
        }
    }

    @Test fun royalPartyNeedsGroup() {
        val couple = OnlineSessionRequest("royal_party", adult, inviteCode = "ABC234",
            cameraEnabled = true, consent = fullConsent)
        assertTrue(OnlineBlocker.PLAYER_COUNT_OUT_OF_RANGE in OnlineRules.validate(couple))
        val group = couple.copy(audience = OnlineAudience.GROUP_SWINGERS, desiredPlayers = 8)
        assertTrue(OnlineRules.validate(group).isEmpty())
        val tooMany = couple.copy(audience = OnlineAudience.GROUP_SWINGERS, desiredPlayers = 9)
        assertTrue(OnlineBlocker.PLAYER_COUNT_OUT_OF_RANGE in OnlineRules.validate(tooMany))
    }
}
