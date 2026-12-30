package pl.mojealterego.gradlapar.ui

import org.junit.Assert.*
import org.junit.Test
import pl.mojealterego.gradlapar.domain.Plan

/** Punkt 129: format ceny planów wg języka UI (PL przecinek, EN kropka). */
class PlanStrings129Test {

    @Test fun polishPriceUsesCommaDecimalSeparator() {
        val text = PlanStrings.priceText(Plan.BASIC, AppLanguage.PL)
        assertTrue(text, text.startsWith("9,99 zł / mies."))
        assertTrue(text, text.contains("79,99 zł / rok"))
    }

    @Test fun englishPriceUsesDotDecimalSeparator() {
        val text = PlanStrings.priceText(Plan.BASIC, AppLanguage.EN)
        assertTrue(text, text.startsWith("9.99 PLN / month"))
        assertTrue(text, text.contains("79.99 PLN / year"))
        assertFalse(text, text.contains("9,99"))
    }

    @Test fun freePriceStaysFreeInBothLanguages() {
        assertEquals("0 zł — na zawsze", PlanStrings.priceText(Plan.FREE, AppLanguage.PL))
        assertEquals("0 PLN — forever", PlanStrings.priceText(Plan.FREE, AppLanguage.EN))
    }

    @Test fun adCopyAdmitsAdsDisabledWithoutAdMobAccount() {
        // Punkt 147: atrapa usunięta; uczciwy komunikat T689/T696
        // i etykieta rewarded bez słowa „placeholder" w PL/EN.
        val pl = GameStringsCatalog.polish
        val en = GameStringsCatalog.english
        assertTrue(pl[PanelText.T689].contains("AdMob nie jest jeszcze skonfigurowane"))
        assertTrue(en[PanelText.T689].contains("AdMob account is not configured"))
        assertTrue(pl[PanelText.T696].contains("UMP"))
        assertTrue(en[PanelText.T696].contains("UMP"))
        assertFalse(PlanStrings.rewardedLlm(AppLanguage.PL).contains("placeholder"))
        assertFalse(PlanStrings.rewardedLlm(AppLanguage.EN).contains("placeholder"))
    }
}
