package pl.mojealterego.gradlapar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.mojealterego.gradlapar.domain.Entitlements
import pl.mojealterego.gradlapar.domain.Feature
import pl.mojealterego.gradlapar.domain.GateResult
import pl.mojealterego.gradlapar.domain.Plan
import pl.mojealterego.gradlapar.domain.PlanCatalog
import pl.mojealterego.gradlapar.domain.PrestigeDesign

/**
 * Punkt 94 — ekran planów w stylu Prestige premium.
 * - tokeny PrestigeDesign (kontrast AA), cele dotykowe >= 48dp,
 * - TalkBack: nagłówki i opisy kart planów jako całość,
 * - bez dark patterns: ceny jawne, „Wróć do gry" zawsze widoczne,
 *   Free opisany jako pełna gra, brak odliczania/przymusu.
 * Zakup podpina punkt 96 (onChoosePlan); tu tylko prezentacja.
 */
@Composable
fun PlansScreen(
    language: AppLanguage,
    entitlements: Entitlements,
    onChoosePlan: (Plan) -> Unit,
    onRestorePurchases: () -> Unit,
    onBack: () -> Unit,
    // Punkt 97: mock billing oznaczony wprost w UI (bez prawdziwej płatności).
    mockBilling: Boolean = false,
    // Punkt 135: plan potwierdza serwer konta (Bearer); status uczciwie
    // pokazuje wynik weryfikacji/restore albo błąd serwera.
    accountBilling: Boolean = false,
    billingStatus: String? = null
) {
    val strings135 = GameStringsCatalog.of(language)
    val gold = Color(PrestigeDesign.GOLD)
    val ivory = Color(PrestigeDesign.IVORY)
    val muted = Color(PrestigeDesign.TEXT_MUTED)
    val panel = Color(PrestigeDesign.SURFACE)
    val panelRaised = Color(PrestigeDesign.SURFACE_RAISED)

    // Punkt 97: Column (nie LazyColumn), żeby ekran dało się osadzić
    // w menu głównej listy paneli bez zagnieżdżonego scrolla.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(PrestigeDesign.BACKGROUND))
            .padding(PrestigeDesign.SCREEN_PADDING_DP.dp),
        verticalArrangement = Arrangement.spacedBy(PrestigeDesign.PANEL_SPACING_DP.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    PlanStrings.title(language).uppercase(),
                    color = gold, fontFamily = FontFamily.Serif,
                    fontSize = PrestigeDesign.TYPE_HEADLINE_SP.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = PrestigeDesign.TRACKING_HEADLINE_SP.sp,
                    modifier = Modifier.semantics { heading() }
                )
            Text(
                PlanStrings.subtitle(language), color = muted,
                fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp
            )
            if (mockBilling) Text(
                PlanStrings.mockNote(language),
                color = Color(PrestigeDesign.ROSE_PEARL),
                fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp
            )
            if (accountBilling) Text(
                strings135[PanelText.T659],
                color = Color(PrestigeDesign.ROSE_PEARL),
                fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp
            )
            billingStatus?.let {
                Text(
                    it, color = gold,
                    fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Plan.entries.forEach { plan ->
            val limits = PlanCatalog.limitsOf(plan)
            val isCurrent = plan == entitlements.plan
            // Punkt 129: format ceny wg języka (PL przecinek, EN kropka).
            val priceText = PlanStrings.priceText(plan, language)
            val features = Feature.entries.filter { plan.atLeast(it.minimumPlan) }
            // Punkt 129: bez contentDescription całej karty — TalkBack
            // czytał opis i potem te same teksty drugi raz. Zostaje
            // nagłówek z nazwą planu i naturalna kolejność tekstów.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isCurrent) panelRaised else panel,
                        RoundedCornerShape(PrestigeDesign.RADIUS_PANEL_DP.dp)
                    )
                    .border(
                        PrestigeDesign.HAIRLINE_DP.dp,
                        if (isCurrent) gold else Color(PrestigeDesign.DIVIDER),
                        RoundedCornerShape(PrestigeDesign.RADIUS_PANEL_DP.dp)
                    )
                    .padding(PrestigeDesign.PANEL_PADDING_DP.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        PlanStrings.planName(plan), color = gold,
                        fontFamily = FontFamily.Serif,
                        fontSize = PrestigeDesign.TYPE_TITLE_SP.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() }
                    )
                    if (isCurrent) Text(
                        PlanStrings.currentPlan(language),
                        color = Color(PrestigeDesign.ROSE_PEARL),
                        fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(priceText, color = ivory,
                    fontSize = PrestigeDesign.TYPE_BODY_SP.sp,
                    fontWeight = FontWeight.SemiBold)
                Text(
                    PlanStrings.adsLabel(limits.ads, language), color = muted,
                    fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp
                )
                Text(
                    PlanStrings.llmLimitLabel(plan, language), color = muted,
                    fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp
                )
                features.forEach { feature ->
                    Text(
                        "✦ " + PlanStrings.featureName(feature, language),
                        color = ivory,
                        fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp
                    )
                }
                if (!isCurrent && plan != Plan.FREE) {
                    Button(
                        onClick = { onChoosePlan(plan) },
                        modifier = Modifier.fillMaxWidth()
                            .heightIn(min = PrestigeDesign.MIN_TOUCH_DP.dp)
                    ) { Text(PlanStrings.choose(language) + " " + PlanStrings.planName(plan)) }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(PlanStrings.priceNote(language), color = muted,
                    fontSize = PrestigeDesign.TYPE_CAPTION_SP.sp)
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = PrestigeDesign.MIN_TOUCH_DP.dp)
                ) { Text(PlanStrings.restore(language)) }
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = PrestigeDesign.MIN_TOUCH_DP.dp)
            ) { Text(PlanStrings.back(language)) }
        }
    }
}

/**
 * Karta zablokowanej funkcji: elegancka, informacyjna, z wyjściem.
 * Pokazywana zamiast funkcji; gra offline działa dalej bez zmian.
 */
@Composable
fun LockedFeatureCard(
    language: AppLanguage,
    locked: GateResult.Locked,
    onSeePlans: () -> Unit,
    onRewardedUnlock: (() -> Unit)?,
    onBack: () -> Unit
) {
    val message = PlanStrings.lockedMessage(locked.feature, locked.requiredPlan, language)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color(PrestigeDesign.SURFACE),
                RoundedCornerShape(PrestigeDesign.RADIUS_PANEL_DP.dp)
            )
            .border(
                PrestigeDesign.HAIRLINE_DP.dp, Color(PrestigeDesign.GOLD_DEEP),
                RoundedCornerShape(PrestigeDesign.RADIUS_PANEL_DP.dp)
            )
            // Punkt 129: bez duplikatu — wiadomość jest tekstem poniżej.
            .padding(PrestigeDesign.PANEL_PADDING_DP.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            PlanStrings.featureName(locked.feature, language),
            color = Color(PrestigeDesign.GOLD), fontFamily = FontFamily.Serif,
            fontSize = PrestigeDesign.TYPE_TITLE_SP.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        Text(message, color = Color(PrestigeDesign.IVORY),
            fontSize = PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
        Button(
            onClick = onSeePlans,
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = PrestigeDesign.MIN_TOUCH_DP.dp)
        ) { Text(PlanStrings.title(language)) }
        if (locked.rewardedUnlockAvailable && onRewardedUnlock != null) {
            OutlinedButton(
                onClick = onRewardedUnlock,
                modifier = Modifier.fillMaxWidth()
                    .heightIn(min = PrestigeDesign.MIN_TOUCH_DP.dp)
            ) { Text(PlanStrings.rewardedOption(language)) }
        }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = PrestigeDesign.MIN_TOUCH_DP.dp)
        ) { Text(PlanStrings.back(language)) }
    }
}
