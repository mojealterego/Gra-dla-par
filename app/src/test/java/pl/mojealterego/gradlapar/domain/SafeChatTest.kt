package pl.mojealterego.gradlapar.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeChatTest {
    private val open = SafeChatSession(matched = true, botApproved = true, bothConsented = true)

    @Test fun cleanMessagePasses() {
        val result = SafeChatFilter.filter("Cześć! Kawa w sobotę o 11 brzmi świetnie.")
        assertTrue(result.allowed); assertTrue(result.violations.isEmpty())
        val (session, sent) = open.send("Do zobaczenia przy fontannie.")
        assertTrue(sent.allowed); assertEquals(1, session.sentMessages)
    }

    @Test fun phoneNumbersBlockedAndRedacted() {
        listOf("Zadzwoń 601 202 303", "mój numer +48 601-202-303", "601202303")
            .forEach { text ->
                val result = SafeChatFilter.filter(text)
                assertFalse(text, result.allowed)
                assertTrue(ChatViolation.PHONE in result.violations)
                assertFalse(result.redactedText.contains("601"))
            }
    }

    @Test fun emailAndLinksBlocked() {
        assertTrue(ChatViolation.EMAIL in SafeChatFilter.filter("pisz na jan.kowalski@poczta.pl").violations)
        assertTrue(ChatViolation.LINK in SafeChatFilter.filter("zobacz https://example.com/x").violations)
        assertTrue(ChatViolation.LINK in SafeChatFilter.filter("wejdz na moja-strona.pl").violations)
    }

    @Test fun socialMediaAndHandlesBlocked() {
        assertTrue(ChatViolation.SOCIAL_MEDIA in SafeChatFilter.filter("masz instagram?").violations)
        assertTrue(ChatViolation.SOCIAL_MEDIA in SafeChatFilter.filter("napisz na WhatsApp").violations)
        assertTrue(ChatViolation.HANDLE in SafeChatFilter.filter("jestem @jan.kowalski").violations)
    }

    @Test fun photoRequestsBlockedAndNoPhotoSending() {
        assertTrue(ChatViolation.PHOTO_REQUEST in SafeChatFilter.filter("wyślij zdjęcie").violations)
        assertTrue(ChatViolation.PHOTO_REQUEST in SafeChatFilter.filter("send me a photo").violations)
        assertFalse(open.sendPhoto())
    }

    @Test fun chatOpensOnlyAfterMatchBotAndConsent() {
        assertFalse(SafeChatSession().open)
        assertFalse(SafeChatSession(matched = true, botApproved = true).open)
        assertFalse(SafeChatSession(matched = true, bothConsented = true).open)
        assertTrue(open.open)
        val (session, result) = SafeChatSession().send("cześć")
        assertFalse(result.allowed); assertEquals(1, session.rejectedMessages)
    }

    @Test fun voiceNeedsMicrophoneConsentBoth() {
        val voice = open.copy(mode = ChatMode.VOICE)
        assertFalse(voice.open)
        assertTrue(voice.copy(microphoneConsentBoth = true).open)
    }

    @Test fun violatingMessageRejectedNotSent() {
        val (session, result) = open.send("mój numer 601 202 303")
        assertFalse(result.allowed)
        assertEquals(0, session.sentMessages); assertEquals(1, session.rejectedMessages)
    }

    @Test fun blockAndReportCloseChat() {
        assertFalse(open.block().open)
        val reported = open.report()
        assertTrue(reported.reported); assertFalse(reported.open)
    }
}
