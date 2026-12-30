package pl.mojealterego.gradlapar.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.mojealterego.gradlapar.domain.Plan

/**
 * Punkt 147: brak placeholdera reklam w UI/stringach po prawdziwym
 * AdMob z punktu 144. Żaden widoczny tekst PL/EN nie obiecuje atrapy
 * reklamy ani udawanej nagrody; bez konta AdMob komunikat mówi
 * wprost, że reklamy są niedostępne.
 */
class NoPlaceholder147Test {

    private fun allUiStrings(): List<String> {
        val out = mutableListOf<String>()
        listOf(GameStringsCatalog.polish, GameStringsCatalog.english)
            .forEach { catalog ->
                out += catalog.allValues()
                out += catalog.allPanelValues()
            }
        for (lang in AppLanguage.values()) {
            out += PlanStrings.rewardedLlm(lang)
            out += PlanStrings.rewardedOption(lang)
            for (plan in Plan.values()) {
                out += PlanStrings.priceText(plan, lang)
                out += PlanStrings.llmLimitLabel(plan, lang)
                out += PlanStrings.adsLabel(true, lang)
                out += PlanStrings.adsLabel(false, lang)
            }
        }
        return out
    }

    @Test fun noPlaceholderWordingInUiStrings() {
        val offenders = allUiStrings().filter {
            it.contains("(placeholder)", ignoreCase = true) ||
                it.contains("miejsce reklamowe", ignoreCase = true) ||
                it.contains("ad space (ads unavailable", ignoreCase = true)
        }
        assertTrue("placeholder w UI: $offenders", offenders.isEmpty())
    }

    @Test fun rewardedLabelPromisesOnlyRealReward() {
        assertTrue(
            PlanStrings.rewardedLlm(AppLanguage.PL)
                .contains("+3 wywołania AI")
        )
        assertTrue(
            PlanStrings.rewardedLlm(AppLanguage.EN)
                .contains("+3 AI calls")
        )
    }

    @Test fun disabledAdsMessageIsHonestInBothLanguages() {
        val pl = GameStringsCatalog.polish[PanelText.T689]
        val en = GameStringsCatalog.english[PanelText.T689]
        assertTrue(pl.contains("nic się nie pobiera"))
        assertTrue(en.contains("nothing is downloaded"))
        assertFalse(pl.contains("placeholder", ignoreCase = true))
        assertFalse(en.contains("placeholder", ignoreCase = true))
    }

    @Test fun closedWithoutRewardUnlocksNothingWording() {
        assertTrue(
            GameStringsCatalog.polish[PanelText.T693]
                .contains("bez odblokowania")
        )
        assertTrue(
            GameStringsCatalog.english[PanelText.T693]
                .contains("nothing unlocked")
        )
    }
}
