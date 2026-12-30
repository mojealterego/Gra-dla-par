package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.mojealterego.gradlapar.data.DatingBotLlmClient

// Punkt 93 AAA: testy CÉLESTE (punkt 91) z mockami odpowiedzi modelu.
class DatingConciergeTest {

    private fun user(text: String) = ConciergeTurn(ConciergeRole.USER, text)

    private fun verified(id: String, expectations: Set<String>) = DatingProfile(
        id = id, gender = PlayerGender.FEMALE, seekingGenders = setOf(PlayerGender.MALE),
        goal = DatingGoal.COFFEE, radiusKm = 15, expectations = expectations,
        ageVerified18 = true, photoVerification = PhotoVerification.VERIFIED,
        consentToBlindDate = true
    )

    @Test fun brandNamesArePrestigeAndConsistent() {
        assertEquals("Gra dla Par", MaisonBrand.APP_TRADE_NAME)
        assertEquals("CÉLESTE", MaisonBrand.BOT_NAME)
        assertTrue(MaisonBrand.BOT_TITLE_PL.contains("concierge"))
        assertTrue(MaisonBrand.APP_SUBTITLE_PL.contains("Gra dla par"))
    }

    @Test fun ruleExtractorReadsGoalPlaceRadiusBoundariesPl() {
        val p = RuleExtractor.extract(listOf(
            "Szukam bliskości, intymna randka w hotelu, do 20 km. " +
                "Lubię rozmowę i humor, nie chcę pośpiechu. Spokojne tempo."))
        assertEquals(DatingGoal.INTIMATE_DATE, p.goal)
        assertEquals(IntimatePlace.HOTEL, p.place)
        assertEquals(20, p.radiusKm)
        assertTrue("rozmowa" in p.expectations)
        assertTrue(p.boundaries.any { "pośpiechu" in it })
        assertEquals(ConciergePace.CALM, p.pace)
        assertTrue(p.isComplete)
    }

    @Test fun ruleExtractorCoffeeAndDateEnAndPlaceCleared() {
        assertEquals(DatingGoal.COFFEE,
            RuleExtractor.extract(listOf("coffee and a walk, 5 km")).goal)
        val date = RuleExtractor.extract(listOf("a date, dinner, not at my place"))
        assertEquals(DatingGoal.DATE, date.goal)
        assertNull(date.place) // miejsce tylko dla Intimate Date
    }

    @Test fun offlineBotAsksNextMissingQuestion() {
        val bot = CelesteConcierge()
        val first = bot.converse(listOf(user("Cześć")))
        assertEquals(ConciergeSource.OFFLINE_RULES, first.source)
        assertTrue(first.text.contains("CÉLESTE"))
        val complete = bot.converse(listOf(user("Kawa i rozmowa, do 10 km")))
        assertTrue(complete.profile.isComplete)
        assertTrue(complete.text.contains("nie")) // prawo do „nie" wprost
    }

    @Test fun modelReplyIsUsedAndMergedWithDraft() {
        var seenPath: String? = null
        var seenBody: String? = null
        var seenToken: String? = null
        val transport = DatingLlmTransport { path, body, token ->
            seenPath = path; seenBody = body; seenToken = token
            """{"reply":"Avec plaisir. Proponuję kawę w sobotę.","profile":{
               "goal":"COFFEE","place":null,"radiusKm":12,
               "expectations":["spacer"],"boundaries":[],"preferences":["spacer"],
               "pace":"CALM"}}"""
        }
        val bot = CelesteConcierge(transport) { "token-sesji" }
        val reply = bot.converse(listOf(user("Kawa i rozmowa, do 10 km")))
        assertEquals("/llm", seenPath)
        assertEquals("token-sesji", seenToken)
        assertTrue(seenBody!!.contains("\"task\":\"dating_bot\""))
        assertEquals(ConciergeSource.MODEL, reply.source)
        assertEquals(12, reply.profile.radiusKm)
        assertTrue("rozmowa" in reply.profile.expectations) // szkic regułowy zachowany
        assertTrue("spacer" in reply.profile.expectations)
    }

    @Test fun modelFailureFallsBackToOffline() {
        val throwing = CelesteConcierge(DatingLlmTransport { _, _, _ -> error("brak sieci") }) { "t" }
        assertEquals(ConciergeSource.OFFLINE_RULES,
            throwing.converse(listOf(user("Kawa"))).source)
        val garbage = CelesteConcierge(DatingLlmTransport { _, _, _ -> "nie-json" }) { "t" }
        assertEquals(ConciergeSource.OFFLINE_RULES,
            garbage.converse(listOf(user("Kawa"))).source)
        val noToken = CelesteConcierge(DatingLlmTransport { _, _, _ -> """{"reply":"x"}""" }) { null }
        assertEquals(ConciergeSource.OFFLINE_RULES,
            noToken.converse(listOf(user("Kawa"))).source)
    }

    @Test fun extractionNeverSetsVerificationOrConsent() {
        // Nawet gdy model „twierdzi" weryfikację, struktura jej nie przyjmuje.
        val parsed = DatingLlmContract.parseConverseResponse(
            """{"reply":"ok","profile":{"goal":"DATE","ageVerified18":true,
               "photoVerification":"VERIFIED","consentToBlindDate":true}}""")!!
        val base = DatingProfile(id = "me") // niezweryfikowany
        val applied = parsed.profile.applyTo(base)
        assertFalse(applied.ageVerified18)
        assertEquals(PhotoVerification.NOT_STARTED, applied.photoVerification)
        assertFalse(applied.consentToBlindDate)
        assertFalse(applied.readyToMatch)
        assertFalse(applied.photoSharedWithPlayers)
    }

    @Test fun contractEscapesAndParsesPolishText() {
        val body = DatingLlmContract.buildConverseRequest(
            listOf(user("Kawa \"u mnie\"?\nTak")), true, ExtractedDatingProfile())
        assertTrue(body.contains("\\\"u mnie\\\""))
        assertTrue(body.contains("\\nTak"))
        val parsed = DatingLlmContract.parseConverseResponse(
            """{"reply":"Bonsoir \"madame\"","profile":{"goal":"COFFEE"}}""")!!
        assertEquals("Bonsoir \"madame\"", parsed.text)
    }

    @Test fun explainUsesModelThenTemplateFallback() {
        val me = verified("a", setOf("rozmowa", "humor"))
        val other = verified("b", setOf("rozmowa", "spacer"))
        val model = CelesteConcierge(DatingLlmTransport { _, body, _ ->
            assertTrue(body.contains("\"mode\":\"explain\""))
            assertFalse(body.contains("photo")) // bez zdjęcia/kontaktów do modelu
            """{"explanation":"CÉLESTE: łączy Was rozmowa."}"""
        }) { "t" }
        val (text, source) = model.explainMatch(me, other, 33)
        assertEquals(ConciergeSource.MODEL, source)
        assertTrue(text.contains("rozmowa"))

        val offline = CelesteConcierge()
        val (template, templateSource) = offline.explainMatch(me, other, 33)
        assertEquals(ConciergeSource.OFFLINE_RULES, templateSource)
        assertTrue(template.contains("33%"))
        assertTrue(template.contains("miejscu publicznym"))
        assertTrue(template.contains("zgodzie obojga"))
    }

    @Test fun matcherStillGuardsExtractedProfiles() {
        val extracted = RuleExtractor.extract(listOf("Kawa i rozmowa, 10 km"))
        val me = extracted.applyTo(verified("a", emptySet()))
        val other = verified("b", setOf("rozmowa")).copy(
            gender = PlayerGender.MALE, seekingGenders = setOf(PlayerGender.FEMALE))
        val match = DatingMatcher.match(me, other, 5.0)
        assertTrue(match != null && match.scorePercent > 0)
        // Bez weryfikacji 18+ dopasowania nie ma, choćby rozmowa była kompletna.
        val unverified = extracted.applyTo(DatingProfile(id = "c"))
        assertNull(DatingMatcher.match(unverified, other, 5.0))
    }

    @Test fun safetyRulesCoverAllRequirements() {
        val all = DatingSafety.rulesPl.joinToString(" ")
        listOf("18+", "nigdy inni gracze", "filtr", "publicznym", "DPIA")
            .forEach { assertTrue(it, it in all) }
        assertEquals(DatingSafety.rulesPl.size, DatingSafety.rulesEn.size)
    }

    @Test fun llmClientRejectsBlankAndPlainHttp() {
        assertNull(DatingBotLlmClient("").post("/llm", "{}", "t"))
        assertNull(DatingBotLlmClient("https://example.invalid").post("/llm", "{}", null))
        // Token tylko po TLS (poza localhost) — bez wywołania sieci.
        assertNull(DatingBotLlmClient("http://example.invalid").post("/llm", "{}", "t"))
    }
}
