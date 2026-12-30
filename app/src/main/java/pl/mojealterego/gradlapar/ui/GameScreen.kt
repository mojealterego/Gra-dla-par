package pl.mojealterego.gradlapar.ui
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.ceil
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.time.LocalDate
import pl.mojealterego.gradlapar.domain.*
import pl.mojealterego.gradlapar.data.OnlineSocketClient
import pl.mojealterego.gradlapar.data.WebRtcCallClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import pl.mojealterego.gradlapar.data.DatingBotLlmClient
import pl.mojealterego.gradlapar.data.AccountHttpClient135
import pl.mojealterego.gradlapar.data.SecureTokenStore135
import pl.mojealterego.gradlapar.data.PlayBillingClient141
import pl.mojealterego.gradlapar.BillingBuildFlag141
import pl.mojealterego.gradlapar.data.AdMobClient144
import java.security.SecureRandom
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
// Punkt 62 AAA — system designu „Prestige": profesjonalnie, elegancko,
// prestiżowo. Tokeny pochodzą z domeny (PrestigeDesign, testy kontrastu
// WCAG AA); tu tylko mapowanie na Compose. Offline, krój systemowy.
private object GameTheme{
 val background=Color(PrestigeDesign.BACKGROUND)
 val backgroundMid=Color(PrestigeDesign.BACKGROUND_MID)
 val backgroundGlow=Color(PrestigeDesign.BACKGROUND_GLOW)
 val panel=Color(PrestigeDesign.SURFACE)
 val panelRaised=Color(PrestigeDesign.SURFACE_RAISED)
 val panelSunken=Color(PrestigeDesign.SURFACE_SUNKEN)
 val gold=Color(PrestigeDesign.GOLD)
 val goldBright=Color(PrestigeDesign.GOLD_BRIGHT)
 val goldDeep=Color(PrestigeDesign.GOLD_DEEP)
 val onGold=Color(PrestigeDesign.ON_GOLD)
 val accent=Color(PrestigeDesign.ROSE_PEARL)
 val accentSoft=Color(PrestigeDesign.ROSE_DEEP)
 val ivory=Color(PrestigeDesign.IVORY)
 val textMuted=Color(PrestigeDesign.TEXT_MUTED)
 val textFaint=Color(PrestigeDesign.TEXT_FAINT)
 val selected=Color(PrestigeDesign.SELECTED)
 val unselected=Color(PrestigeDesign.UNSELECTED)
 val playerOne=Color(PrestigeDesign.PLAYER_ONE)
 val playerTwo=Color(PrestigeDesign.PLAYER_TWO)
 val success=Color(PrestigeDesign.SUCCESS)
 val warning=Color(PrestigeDesign.WARNING)
 val danger=Color(PrestigeDesign.DANGER)
 val diceFace=Color(PrestigeDesign.DICE_FACE)
 val divider=Color(PrestigeDesign.DIVIDER)
 val tileStart=Color(PrestigeDesign.TILE_START)
 val tileFinish=Color(PrestigeDesign.TILE_FINISH)
 val tileOccupied=Color(PrestigeDesign.TILE_OCCUPIED)
 val tileIdle=Color(PrestigeDesign.TILE_IDLE)
 val boardCenter=Color(PrestigeDesign.BOARD_CENTER)
 val boardSpecial=Color(PrestigeDesign.BOARD_SPECIAL)
 val boardTrack=Color(PrestigeDesign.BOARD_TRACK)
 val boardHomeOne=Color(PrestigeDesign.BOARD_HOME_ONE)
 val boardHomeTwo=Color(PrestigeDesign.BOARD_HOME_TWO)
 val boardBaseOne=Color(PrestigeDesign.BOARD_BASE_ONE)
 val boardBaseTwo=Color(PrestigeDesign.BOARD_BASE_TWO)
 val wheel=PrestigeDesign.WHEEL.map{Color(it)}
 // Punkt 92: złoto premium (tokeny PrestigePremium, zero hard-coded).
 val goldPale=Color(PrestigePremium.GOLD_PALE)
 val goldAntique=Color(PrestigePremium.GOLD_ANTIQUE)
 val goldRose=Color(PrestigePremium.GOLD_ROSE)
 val goldGradient=PrestigePremium.GOLD_GRADIENT.map{Color(it)}
 val maisonGlow=PrestigePremium.MAISON_GLOW.map{Color(it)}
 val hairline=goldDeep.copy(alpha=.55f)
 val panelRadius=PrestigeDesign.RADIUS_PANEL_DP.dp
 val cardRadius=PrestigeDesign.RADIUS_CARD_DP.dp
 val controlRadius=PrestigeDesign.RADIUS_CONTROL_DP.dp
 val tileRadius=PrestigeDesign.RADIUS_TILE_DP.dp
 val titleSize=PrestigeDesign.TYPE_DISPLAY_SP.sp
 val headingSize=PrestigeDesign.TYPE_HEADLINE_SP.sp
 val bodySize=PrestigeDesign.TYPE_BODY_SP.sp
 val captionSize=PrestigeDesign.TYPE_CAPTION_SP.sp
}
// Schemat Material3 Prestige: stylizuje WSZYSTKIE komponenty naraz —
// przyciski primary (złote), secondary (obrys), ghost, chipy, pola
// tekstowe, przełączniki i paski postępu we wszystkich 26 panelach.
private val PrestigeColorScheme=darkColorScheme(
 primary=GameTheme.gold,onPrimary=GameTheme.onGold,
 primaryContainer=GameTheme.selected,onPrimaryContainer=GameTheme.ivory,
 secondary=GameTheme.accent,onSecondary=GameTheme.background,
 secondaryContainer=GameTheme.selected,onSecondaryContainer=GameTheme.ivory,
 tertiary=GameTheme.goldBright,onTertiary=GameTheme.onGold,
 background=GameTheme.background,onBackground=GameTheme.ivory,
 surface=GameTheme.panel,onSurface=GameTheme.ivory,
 surfaceVariant=GameTheme.panelRaised,onSurfaceVariant=GameTheme.textMuted,
 outline=GameTheme.goldDeep,outlineVariant=GameTheme.divider,
 error=GameTheme.danger,onError=GameTheme.background
)
private val PrestigeTypography=Typography(
 displaySmall=TextStyle(fontFamily=FontFamily.Serif,fontSize=PrestigeDesign.TYPE_DISPLAY_SP.sp,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp),
 headlineSmall=TextStyle(fontFamily=FontFamily.Serif,fontSize=PrestigeDesign.TYPE_HEADLINE_SP.sp,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp),
 titleMedium=TextStyle(fontSize=PrestigeDesign.TYPE_TITLE_SP.sp,fontWeight=FontWeight.SemiBold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp),
 bodyLarge=TextStyle(fontSize=PrestigeDesign.TYPE_BODY_SP.sp,lineHeight=(PrestigeDesign.TYPE_BODY_SP*PrestigeDesign.LINE_HEIGHT_BODY).sp),
 bodyMedium=TextStyle(fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,lineHeight=(PrestigeDesign.TYPE_BODY_SMALL_SP*PrestigeDesign.LINE_HEIGHT_BODY).sp),
 labelLarge=TextStyle(fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_BUTTON_SP.sp),
 labelSmall=TextStyle(fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_OVERLINE_SP.sp)
)
private val PrestigeShapes=Shapes(
 extraSmall=RoundedCornerShape(GameTheme.tileRadius),
 small=RoundedCornerShape(GameTheme.controlRadius),
 medium=RoundedCornerShape(GameTheme.controlRadius),
 large=RoundedCornerShape(GameTheme.cardRadius),
 extraLarge=RoundedCornerShape(GameTheme.panelRadius)
)
private val Plum=GameTheme.background;private val Panel=GameTheme.panel;private val Rose=GameTheme.accent;private val Gold=GameTheme.gold;private val Ivory=GameTheme.ivory
// Punkt 92: reduced-motion dostępny wspólnym komponentom premium.
private val LocalReducedMotion=compositionLocalOf{false}
@Composable fun GameScreen(viewModel:GameViewModel){
 val state by viewModel.state.collectAsStateWithLifecycle()
 val history by viewModel.history.collectAsStateWithLifecycle()
 val reducedMotion by viewModel.reducedMotion.collectAsStateWithLifecycle()
 val language by viewModel.language.collectAsStateWithLifecycle()
 val panelSessions by viewModel.panelSessions.collectAsStateWithLifecycle()
 val onboarding by viewModel.onboarding.collectAsStateWithLifecycle() // punkt 70
 val coupleProfile by viewModel.coupleProfile.collectAsStateWithLifecycle() // punkt 72
 val eveningHistory by viewModel.eveningHistory.collectAsStateWithLifecycle() // punkt 73
 val strings=GameStringsCatalog.of(language)
 val feedback = rememberGameFeedback()
 var showSplash by remember{mutableStateOf(true)} // punkt 92: drzwi maison
 val quickGate = remember { QuickActionGate() } // punkt 54: anty-duplikat szybkich akcji
 var previousStatus by remember { mutableStateOf(state.status) }
 LaunchedEffect(state.status, state.soundEnabled, state.finished, reducedMotion) {
  if (previousStatus != state.status) {
   feedback.play(if (state.finished) FeedbackEvent.VICTORY else FeedbackEvent.STATUS, state.soundEnabled, reducedMotion)
  }
  previousStatus = state.status
 }
 // Punkt 97: integracja planów/reklam/billingu mock. Plan domyślnie Free;
 // mock billing zmienia plan lokalnie (uczciwie oznaczone w UI). Stan
 // monetyzacji w osobnych kluczach SharedPreferences — schema v9 gry,
 // id kart i nagrody bez zmian. Token online tylko w pamięci, wspólny
 // dla panelu online i CÉLESTE (POST /llm tym samym tokenem).
 val monetContext=LocalContext.current
 val monetPrefs=remember{monetContext.getSharedPreferences("gra_dla_par_v1",android.content.Context.MODE_PRIVATE)}
 val monetToday=remember{LocalDate.now().toString()}
 // Punkt 150: tryb billingu znany przed odczytem cache planu.
 val billingMode141=BillingModePolicy141.mode(BillingBuildFlag141.DEV_MOCK)
 // Punkt 150: cache planu z terminem serwera (plan_server +
 // plan_server_expires_at). Legacy plan_mock bez terminu działa
 // tylko w DEV_MOCK; w release jest ignorowany (fail-closed).
 val storedPlan150=remember{runCatching{Plan.valueOf(
  monetPrefs.getString("plan_server",null)
   ?:monetPrefs.getString("plan_mock","FREE")?:"FREE")}.getOrDefault(Plan.FREE)}
 val storedPlanExpires150=remember{
  monetPrefs.getLong("plan_server_expires_at",0L).takeIf{it>0L}}
 val planCacheRejected150=remember{PlanCache150.storedPlanRejected(
  billingMode141,storedPlan150,storedPlanExpires150,System.currentTimeMillis())}
 var entitlements by remember{mutableStateOf(run{
  val sameDay=monetPrefs.getString("monet_day","")==monetToday
  val now150=System.currentTimeMillis()
  Entitlements(
   plan=PlanCache150.initialPlan(
    billingMode141,storedPlan150,storedPlanExpires150,now150),
   temporaryUnlocks=PlanCache150.sanitizeUnlocks(
    (monetPrefs.getString("monet_unlocks","")?:"").split(",").mapNotNull{part->
     val bits=part.split(":");if(bits.size!=2)null else runCatching{
      TemporaryUnlock(Feature.valueOf(bits[0]),bits[1].toLong())}.getOrNull()
    },now150),
   llmUsedToday=PlanCache150.sanitizeLlmUsed(
    if(sameDay)monetPrefs.getInt("llm_used",0) else 0),
   llmBonusToday=PlanCache150.sanitizeLlmBonus(
    if(sameDay)monetPrefs.getInt("llm_bonus",0) else 0),
   planExpiresAtMillis=storedPlanExpires150)
 })}
 var adConsent by remember{mutableStateOf(runCatching{
  AdConsent.valueOf(monetPrefs.getString("ad_consent","UNKNOWN")?:"UNKNOWN")
 }.getOrDefault(AdConsent.UNKNOWN))}
 var rewardedToday by remember{mutableStateOf(
  if(monetPrefs.getString("monet_day","")==monetToday)monetPrefs.getInt("rewarded_today",0) else 0)}
 var showPlans by remember{mutableStateOf(false)}
 var lockedGate by remember{mutableStateOf<GateResult.Locked?>(null)}
 // Punkt 135: adresy/pokój hoistowane (panel konta, online i billing
 // dzielą tę samą konfigurację); token konta z Keystore, profil z /auth/me.
 var serverUrl135 by remember{mutableStateOf(monetPrefs.getString("online_server_url","")?:"")}
 var fallbackUrl135 by remember{mutableStateOf(monetPrefs.getString("online_fallback_url","")?:"")}
 var roomCode135 by remember{mutableStateOf(monetPrefs.getString("online_room_code","")?:"")}
 var onlineToken by remember{mutableStateOf(
  runCatching{SecureTokenStore135(monetContext).load()}.getOrNull()?:"")}
 var accountProfile by remember{mutableStateOf<AccountProfile135?>(null)}
 var billingStatus135 by remember{mutableStateOf<String?>(
  if(planCacheRejected150)strings[PanelText.T699] else null)}
 val billingScope=rememberCoroutineScope()
 val mockBilling=remember{MockBillingClient()}
 // Punkt 141: mock wyłącznie w jawnym trybie dev (flaga src/debug);
 // release = prawdziwy Google Play Billing, bez udawanych zakupów.
 // (billingMode141 zadeklarowany wyżej, przed cache planu — pkt 150.)
 var playCatalog141 by remember{mutableStateOf<PlayCatalogResult141?>(null)}
 var playEvent141 by remember{mutableStateOf<PlayPurchaseEvent141?>(null)}
 val playBilling141=remember{PlayBillingClient141(monetContext){event->playEvent141=event}}
 DisposableEffect(Unit){onDispose{playBilling141.close()}}
 // Punkt 144: prawdziwy AdMob + UMP. Bez skonfigurowanego konta AdMob
 // (release bez ID właściciela) klient jest DISABLED: SDK nie startuje,
 // UI pokazuje uczciwy komunikat, rewarded niczego nie odblokowuje.
 // Debug: testowe ID Google. Zgoda UMP zbierana raz, tylko dla planów
 // z reklamami i po potwierdzeniu 18+; personalizacja tylko za zgodą.
 val adMob144=remember{AdMobClient144(monetContext)}
 var adsStatus144 by remember{mutableStateOf<String?>(null)}
 var adsConsentGathered144 by remember{mutableStateOf(false)}
 fun activity144():android.app.Activity?=generateSequence(monetContext as? android.content.Context){
  (it as? android.content.ContextWrapper)?.baseContext
 }.filterIsInstance<android.app.Activity>().firstOrNull()
 LaunchedEffect(entitlements.showAds,onboarding.ageConfirmed18){
  if(entitlements.showAds&&onboarding.ageConfirmed18&&adMob144.isEnabled&&!adsConsentGathered144){
   val activity=activity144()
   if(activity!=null){
    adsStatus144=strings[PanelText.T696]
    adMob144.gatherConsent(activity){consent->
     adConsent=consent;adsConsentGathered144=true
     monetPrefs.edit().putString("ad_consent",consent.name).apply()
     adsStatus144=if(adMob144.mode==AdsMode144.TEST_DEBUG)strings[PanelText.T690] else null
    }
   }
  }
 }
 fun saveEntitlements(next:Entitlements){
  entitlements=next
  // Punkt 150: zapisujemy plan z terminem serwera; legacy plan_mock
  // tylko w DEV_MOCK, w release kasowany (nie udaje zakupu).
  val editor150=monetPrefs.edit()
   .putString("plan_server",next.plan.name)
   .putLong("plan_server_expires_at",next.planExpiresAtMillis?:0L)
  if(billingMode141==BillingMode141.DEV_MOCK)
   editor150.putString("plan_mock",next.plan.name)
  else editor150.remove("plan_mock")
  editor150
   .putString("monet_day",monetToday)
   .putInt("llm_used",next.llmUsedToday).putInt("llm_bonus",next.llmBonusToday)
   .putInt("rewarded_today",rewardedToday)
   .putString("monet_unlocks",next.temporaryUnlocks.joinToString(","){"${it.feature.name}:${it.expiresAtMillis}"})
   .apply()
 }
 fun billingErrorText135(code:String?):String=when(code){
  "purchase_owned_by_other_account"->strings[PanelText.T664]
  "purchase_not_active"->strings[PanelText.T665]
  "mock_token_in_production"->strings[PanelText.T666]
  "UNAUTHENTICATED"->strings[PanelText.T607]
  "RATE_LIMITED"->strings[PanelText.T608]
  else->strings[PanelText.T661]+(code?:"")
 }
 // Punkt 141: plan nadaje backend (POST /billing/verify z Bearer konta)
 // po weryfikacji tokenu zakupu Play; klient Play daje tylko token.
 // Mock lokalny wyłącznie w jawnym trybie dev (debug) i oznaczony w UI.
 fun verifyPurchaseOnServer141(purchase:Purchase,acknowledgeAfter:Boolean){
  billingStatus135=strings[PanelText.T597]
  billingScope.launch{
   val client=AccountHttpClient135(serverUrl135.trim(),fallbackUrl135.trim())
   val outcome=withContext(Dispatchers.IO){
    client.billingVerify(onlineToken,purchase.productId,purchase.purchaseToken)}
   when(outcome){
    is AccountHttpClient135.BillingOutcome.Ok->{
     outcome.result.account?.let{accountProfile=it}
     saveEntitlements(entitlements.copy(plan=outcome.result.plan,
      planExpiresAtMillis=outcome.result.expiresAtMillis))
     billingStatus135=strings[PanelText.T687]+PlanStrings.planName(outcome.result.plan)
     // Acknowledge dopiero po potwierdzeniu serwera (Play: do 3 dni).
     if(acknowledgeAfter&&PlayPurchaseMapping141.needsAcknowledge(purchase)){
      playBilling141.acknowledge(purchase.purchaseToken)
     }
    }
    is AccountHttpClient135.BillingOutcome.HttpError->
     billingStatus135=billingErrorText135(outcome.code)
    AccountHttpClient135.BillingOutcome.Unreachable->
     billingStatus135=strings[PanelText.T609]
   }
  }
 }
 // Zdarzenia PurchasesUpdatedListener: PURCHASED -> weryfikacja serwerowa,
 // PENDING -> komunikat bez planu, anulowanie/błąd -> plan bez zmian.
 LaunchedEffect(playEvent141){
  when(val event=playEvent141){
   is PlayPurchaseEvent141.Updated->{
    val purchased=event.purchases.filter{it.state==PurchaseState.ACTIVE}
    val pending=event.purchases.any{it.state==PurchaseState.PENDING}
    if(purchased.isNotEmpty())verifyPurchaseOnServer141(purchased.first(),true)
    else if(pending)billingStatus135=strings[PanelText.T681]
   }
   PlayPurchaseEvent141.UserCancelled->billingStatus135=strings[PanelText.T680]
   is PlayPurchaseEvent141.Failed->
    billingStatus135=strings[PanelText.T682]+event.errorCode
   null->Unit
  }
 }
 // Katalog produktów Play pobierany przy otwarciu panelu planów;
 // brak produktów Play Console = uczciwy komunikat (T677/T688).
 LaunchedEffect(showPlans){
  if(showPlans&&billingMode141==BillingMode141.PLAY&&playCatalog141==null){
   billingStatus135=strings[PanelText.T676]
   val catalog=playBilling141.queryProducts()
   playCatalog141=catalog
   billingStatus135=when(catalog){
    is PlayCatalogResult141.Available->
     if(catalog.isComplete)strings[PanelText.T685] else strings[PanelText.T677]
    is PlayCatalogResult141.Unavailable->strings[PanelText.T682]+catalog.errorCode
   }
  }
 }
 fun choosePlanMock(plan:Plan){
  if(plan==Plan.FREE){
   saveEntitlements(entitlements.copy(plan=Plan.FREE,planExpiresAtMillis=null))
   if(billingMode141==BillingMode141.PLAY)billingStatus135=strings[PanelText.T686]
  }else if(billingMode141==BillingMode141.DEV_MOCK){
   // Jawny tryb testowy/dev: mock jak przed punktem 141, oznaczony w UI.
   val product=ProductCatalog.forPlan(plan).first{it.period==BillingPeriod.MONTHLY}
   val result=mockBilling.purchase(product.productId,System.currentTimeMillis())
   if(result is BillingResult.Success){
    val purchase=result.purchase
    if(accountProfile!=null&&(serverUrl135.isNotBlank()||fallbackUrl135.isNotBlank())){
     verifyPurchaseOnServer141(purchase,false)
    }else{
     billingStatus135=strings[PanelText.T684]
     saveEntitlements(entitlements.copy(plan=
      BillingPolicy.effectivePlan(listOf(purchase),System.currentTimeMillis()),
      planExpiresAtMillis=purchase.expiresAtMillis))
    }
   }
  }else{
   // Produkcja: prawdziwy przepływ Google Play. Bez konta/serwera planu
   // nie ma kto nadać, więc zakup nie startuje (komunikat, nie mock).
   if(accountProfile==null||(serverUrl135.isBlank()&&fallbackUrl135.isBlank())){
    billingStatus135=strings[PanelText.T678]
   }else{
    val product=ProductCatalog.forPlan(plan).first{it.period==BillingPeriod.MONTHLY}
    billingScope.launch{
     if(playCatalog141==null)playCatalog141=playBilling141.queryProducts()
     val catalog=playCatalog141
     val offer=(catalog as? PlayCatalogResult141.Available)?.offerFor(product.productId)
     if(offer==null){
      billingStatus135=strings[PanelText.T688]
     }else{
      val activity=generateSequence(monetContext as? android.content.Context){
       (it as? android.content.ContextWrapper)?.baseContext
      }.filterIsInstance<android.app.Activity>().firstOrNull()
      if(activity==null){
       billingStatus135=strings[PanelText.T682]+"no_activity"
      }else{
       billingStatus135=strings[PanelText.T679]
       // obfuscatedAccountId = hash id konta; serwer odrzuca zakup
       // przypisany do innego konta (punkt 131/142).
       val obfuscated=accountProfile?.let{profile->
        java.security.MessageDigest.getInstance("SHA-256")
         .digest(profile.id.toByteArray(Charsets.UTF_8))
         .joinToString(""){"%02x".format(it)}}
       val launchCode=playBilling141.launchPurchase(
        activity,product.productId,offer,obfuscated)
       if(launchCode!="ok")billingStatus135=strings[PanelText.T682]+launchCode
      }
     }
    }
   }
  }
  feedback.play(FeedbackEvent.PLAN_CHANGED,state.soundEnabled,reducedMotion)
 }
 // Punkt 141: restore z Play (queryPurchasesAsync) -> POST /billing/restore
 // z Bearer konta; acknowledge zakupów potwierdzonych przez serwer.
 // W trybie dev mock jak dotąd.
 fun restorePurchases135(){
  if(billingMode141==BillingMode141.DEV_MOCK){
   if(accountProfile!=null&&(serverUrl135.isNotBlank()||fallbackUrl135.isNotBlank())){
    billingStatus135=strings[PanelText.T597]
    billingScope.launch{
     val client=AccountHttpClient135(serverUrl135.trim(),fallbackUrl135.trim())
     val owned=mockBilling.restorePurchases(System.currentTimeMillis())
     val outcome=withContext(Dispatchers.IO){client.billingRestore(onlineToken,owned)}
     when(outcome){
      is AccountHttpClient135.BillingOutcome.Ok->{
       outcome.result.account?.let{accountProfile=it}
       saveEntitlements(entitlements.copy(plan=outcome.result.plan,
      planExpiresAtMillis=outcome.result.expiresAtMillis))
       billingStatus135=strings[PanelText.T663]+PlanStrings.planName(outcome.result.plan)
      }
      is AccountHttpClient135.BillingOutcome.HttpError->
       billingStatus135=billingErrorText135(outcome.code)
      AccountHttpClient135.BillingOutcome.Unreachable->
       billingStatus135=strings[PanelText.T609]
     }
    }
   }else{
    billingStatus135=strings[PanelText.T684]
    val restored=BillingPolicy.effectivePlan(
     mockBilling.restorePurchases(System.currentTimeMillis()),System.currentTimeMillis())
    if(restored!=Plan.FREE)saveEntitlements(entitlements.copy(plan=restored,
     planExpiresAtMillis=mockBilling.restorePurchases(System.currentTimeMillis())
      .maxOfOrNull{it.expiresAtMillis}))
   }
   return
  }
  if(accountProfile==null||(serverUrl135.isBlank()&&fallbackUrl135.isBlank())){
   billingStatus135=strings[PanelText.T678]
   return
  }
  billingStatus135=strings[PanelText.T597]
  billingScope.launch{
   val ownedResult=playBilling141.queryPurchases()
   val owned=ownedResult.getOrElse{
    billingStatus135=strings[PanelText.T682]+(it.message?:"play_error")
    return@launch
   }
   if(owned.isEmpty()){
    billingStatus135=strings[PanelText.T683]
    return@launch
   }
   val client=AccountHttpClient135(serverUrl135.trim(),fallbackUrl135.trim())
   val outcome=withContext(Dispatchers.IO){client.billingRestore(onlineToken,owned)}
   when(outcome){
    is AccountHttpClient135.BillingOutcome.Ok->{
     outcome.result.account?.let{accountProfile=it}
     saveEntitlements(entitlements.copy(plan=outcome.result.plan,
      planExpiresAtMillis=outcome.result.expiresAtMillis))
     billingStatus135=strings[PanelText.T663]+PlanStrings.planName(outcome.result.plan)
     owned.filter{PlayPurchaseMapping141.needsAcknowledge(it)}
      .forEach{playBilling141.acknowledge(it.purchaseToken)}
    }
    is AccountHttpClient135.BillingOutcome.HttpError->
     billingStatus135=billingErrorText135(outcome.code)
    AccountHttpClient135.BillingOutcome.Unreachable->
     billingStatus135=strings[PanelText.T609]
   }
  }
 }
 fun rewardedUnlock(feature:Feature){
  // Punkt 144: prawdziwa reklama rewarded AdMob. Bramka polityki jak
  // w punkcie 95 (plan/18+/limit dobowy), odblokowanie WYŁĄCZNIE po
  // callbacku nagrody SDK; brak konfiguracji/reklamy = komunikat,
  // nigdy udawana nagroda (atrapa z punktu 95 usunięta w punkcie 147).
  val blocked=AdPolicy.blockReason(entitlements,AdPlacement.REWARDED_UNLOCK,
   adConsent,AdHistory(rewardedShownToday=rewardedToday),
   System.currentTimeMillis(),
   ageConfirmed18=onboarding.ageConfirmed18) // punkt 129: zgoda != 18+
  if(blocked!=null){adsStatus144=strings[PanelText.T694]+blocked;return}
  if(!adMob144.isEnabled){adsStatus144=strings[PanelText.T689];return}
  val activity=activity144()
  if(activity==null){adsStatus144=strings[PanelText.T694]+"no_activity";return}
  if(!adMob144.isRewardedReady){
   adMob144.preloadRewarded();adsStatus144=strings[PanelText.T691];return
  }
  adMob144.showRewarded(activity,
   onRewardEarned={
    rewardedToday+=1
    saveEntitlements(RewardedGrant144.grant(
     entitlements,feature,System.currentTimeMillis()))
    lockedGate=null;adsStatus144=strings[PanelText.T692]
    feedback.play(FeedbackEvent.REWARDED_EARNED,state.soundEnabled,reducedMotion)
   },
   onClosedWithoutReward={adsStatus144=strings[PanelText.T693]},
   onUnavailable={code->adsStatus144=strings[PanelText.T694]+code})
 }
 // Punkt 144: interstitial wyłącznie między sesjami (po zakończeniu
 // gry), z limitami AdPolicy (min. rundy, odstęp 10 min, max 4/dobę);
 // brak załadowanej reklamy = cisza, gra nigdy nie czeka na reklamę.
 LaunchedEffect(state.finished){
  if(state.finished&&entitlements.showAds&&adMob144.isEnabled&&
   adMob144.isInterstitialReady){
   val times=(monetPrefs.getString("ads_interstitial_times","")?:"")
    .split(",").mapNotNull{it.toLongOrNull()}
   val history=AdHistory(interstitialShownAt=times,
    roundsPlayedThisSession=state.diceRollCount+state.wheelRounds+
     state.wheelSpinCount)
   val blocked=AdPolicy.blockReason(entitlements,
    AdPlacement.BETWEEN_SESSIONS,adConsent,history,
    System.currentTimeMillis(),
    ageConfirmed18=onboarding.ageConfirmed18)
   val activity=activity144()
   if(blocked==null&&activity!=null){
    adMob144.showInterstitial(activity,
     onShown={
      val now=System.currentTimeMillis()
      val kept=(times+now).filter{it>=now-24L*60*60*1000}
      monetPrefs.edit().putString(
       "ads_interstitial_times",kept.joinToString(",")).apply()
     },
     onUnavailable={})
   }
  }
 }
 // Punkt 113: sesje klasyków/Biblioteki/gier PDF hoistowane do GameScreen,
 // żeby panel osiągnięć widział ich statystyki (wcześniej evaluate(history)
 // bez statystyk pokazywało postęp 0). Suma statystyk zapisywana poza
 // schematem v9 (klucz classic_stats_v1, jak monetyzacja); przełączenie
 // talii/gry PDF składa bieżącą sesję do bazy, więc liczniki nie cofają się.
 val classicNames=remember{(state.players.map{it.name}+(3..8).map{strings[PanelText.T579]+it}).take(4)}
 var todSession by remember{mutableStateOf(TruthOrDareSession(classicNames))}
 var bottleSession by remember{mutableStateOf(BottleSession(classicNames))}
 var charadesSession by remember{mutableStateOf(CharadesSession(classicNames))}
 var quizSession by remember{mutableStateOf(ChoiceMatchSession(CoupleQuizGame.questions))}
 var ratherSession by remember{mutableStateOf(ChoiceMatchSession(WouldYouRatherGame.questions))}
 var truthsSession by remember{mutableStateOf(TwoTruthsSession(classicNames))}
 var wordSession by remember{mutableStateOf(WordDuetSession(classicNames))}
 var libraryDeckId by remember{mutableStateOf(LibraryDecks.decks.keys.first())}
 var libraryDeckSession by remember{mutableStateOf(LibraryDeckSession(libraryDeckId,classicNames))}
 var pdfGameId by remember{mutableStateOf(PdfGames112.games.first().id)}
 var pdfSession by remember{mutableStateOf(PdfGameSession(pdfGameId,classicNames))}
 var classicBaseStats by remember{mutableStateOf(ClassicStatsCodec.decode(monetPrefs.getString("classic_stats_v1",null)))}
 val classicStats=classicBaseStats.merge(ClassicPlayStats.fromSessions(
  truthOrDare=todSession,bottle=bottleSession,charades=charadesSession,
  coupleQuiz=quizSession,wouldYouRather=ratherSession,twoTruths=truthsSession,
  wordDuet=wordSession,libraryDeck=libraryDeckSession,pdfSessions=listOf(pdfSession)))
 LaunchedEffect(classicStats){monetPrefs.edit().putString("classic_stats_v1",ClassicStatsCodec.encode(classicStats)).apply()}
 fun switchLibraryDeck(id:String){if(id!=libraryDeckId){
  classicBaseStats=classicBaseStats.merge(ClassicPlayStats.fromSessions(libraryDeck=libraryDeckSession))
  libraryDeckId=id;libraryDeckSession=LibraryDeckSession(id,classicNames)}}
 fun switchPdfGame(id:String){if(id!=pdfGameId){
  classicBaseStats=classicBaseStats.merge(ClassicPlayStats.fromSessions(pdfSessions=listOf(pdfSession)))
  pdfGameId=id;pdfSession=PdfGameSession(id,classicNames)}}
 fun restartPdfGame(){
  classicBaseStats=classicBaseStats.merge(ClassicPlayStats.fromSessions(pdfSessions=listOf(pdfSession)))
  pdfSession=PdfGameSession(pdfGameId,classicNames)}
 var firstName by remember{mutableStateOf(state.players[0].name)};var secondName by remember{mutableStateOf(state.players[1].name)}
 var cardTitle by remember{mutableStateOf("")};var cardText by remember{mutableStateOf("")};var cardCategory by remember{mutableStateOf(CardCategory.QUESTION)}
 val boundarySession=panelSessions.boundary ?: BoundaryMapSession();var showBackup by remember{mutableStateOf(false)};var backupImport by remember{mutableStateOf("")};var backupMessage by remember{mutableStateOf<String?>(null)};var showHowTo by remember{mutableStateOf(false)};var showPlan by remember{mutableStateOf(false)};var showCardEditor by remember{mutableStateOf(false)};var showCoupons by remember{mutableStateOf(false)};var showHistory by remember{mutableStateOf(false)}
 MaterialTheme(colorScheme=PrestigeColorScheme,typography=PrestigeTypography,shapes=PrestigeShapes){CompositionLocalProvider(LocalReducedMotion provides reducedMotion){if(showSplash){MaisonSplash(language,reducedMotion){feedback.play(FeedbackEvent.SPLASH_ENTER,state.soundEnabled,reducedMotion);showSplash=false}}else Surface(Modifier.fillMaxSize(),color=Plum){LazyColumn(Modifier.fillMaxSize().background(animatedEveningBrush(reducedMotion)),contentPadding=PaddingValues(PrestigeDesign.SCREEN_PADDING_DP.dp),verticalArrangement=Arrangement.spacedBy(PrestigeDesign.PANEL_SPACING_DP.dp)){
 item{Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(6.dp),modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).padding(top=12.dp,bottom=4.dp)){Text(strings[StringKey.TAGLINE].uppercase(),color=Gold,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_OVERLINE_SP.sp);Text(strings[StringKey.APP_TITLE],color=Ivory,fontFamily=FontFamily.Serif,fontSize=PrestigePremium.TYPE_MAISON_TITLE_SP.sp,fontWeight=FontWeight.Bold,letterSpacing=PrestigePremium.TRACKING_DISPLAY_SP.sp);PrestigeOrnament();Text(strings[StringKey.APP_SUBTITLE],color=GameTheme.textMuted,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,letterSpacing=0.4.sp);GoldShimmerLine(reducedMotion)}}
 item{PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
   PanelTitle(PlanStrings.title(language)+" • "+PlanStrings.planName(entitlements.plan))
   TextButton(onClick={showPlans=!showPlans},modifier=Modifier.heightIn(min=48.dp)){Text(if(showPlans)strings[PanelText.T110] else strings[PanelText.T111])}
  }
  Text(PlanStrings.llmLimitLabel(entitlements.plan,language),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
  if(showPlans)PlansScreen(language,entitlements,{choosePlanMock(it)},
   {restorePurchases135()},
   {showPlans=false},
   mockBilling=billingMode141==BillingMode141.DEV_MOCK,
   accountBilling=accountProfile!=null,
   billingStatus=billingStatus135)
  lockedGate?.let{locked->LockedFeatureCard(language,locked,{showPlans=true},
   if(locked.rewardedUnlockAvailable){{rewardedUnlock(locked.feature)}} else null,
   {lockedGate=null})}
  if(entitlements.showAds){
   // Punkt 144: prawdziwy AdMob. Wyłączony (brak konta/ID) = uczciwy
   // komunikat bez atrapy; włączony = baner menu po zgodzie UMP,
   // rewarded na życzenie, opcje prywatności, gdy UMP ich wymaga.
   if(!adMob144.isEnabled){
    Text(strings[PanelText.T689],color=Rose,
     fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   } else {
    if(adConsent!=AdConsent.UNKNOWN)AdMobBanner144(
     adMob144,activity144(),strings[PanelText.T697]
    ){code->adsStatus144=strings[PanelText.T694]+code}
    Text(strings[PanelText.T698],color=Rose,
     fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    OutlinedButton(onClick={rewardedUnlock(Feature.LLM_CARDS)},
     modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),
     enabled=rewardedToday<AdPolicy.REWARDED_MAX_PER_DAY){
     Text(PlanStrings.rewardedLlm(language),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
    if(adMob144.privacyOptionsRequired())TextButton(
     onClick={
      val activity=activity144()
      if(activity!=null)adMob144.showPrivacyOptions(activity){consent->
       adConsent=consent
       monetPrefs.edit().putString("ad_consent",consent.name).apply()
      }
     },modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
     Text(strings[PanelText.T695],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
   }
   adsStatus144?.let{status->
    Text(status,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,
     modifier=Modifier.semantics{liveRegion=LiveRegionMode.Polite})}
  }
 }}
 item{OnboardingPanel(onboarding,language,state.mood,viewModel)}
 item{CoupleProfilePanel(coupleProfile,eveningHistory,language,viewModel)}
 item{EveningHistoryPanel(eveningHistory,state.players.map{it.hearts},panelSessions.quickEvening?.done?.size?:0,language,viewModel)}
 item{SummaryExportPanel(state.players.map{it.name},coupleProfile,eveningHistory,panelSessions.gratitude?.entries?:emptyList(),language)}
 item{PanelCard{PanelTitle(strings[StringKey.CHOOSE_GAME]);GameType.values().forEach{g->ChoiceRow(g.icon+"  "+strings.gameTitle(g),state.selectedGame==g){viewModel.chooseGame(g)}}}}
 item{PanelCard{PanelTitle(strings[StringKey.PLAYERS]);OutlinedTextField(firstName,{firstName=it.take(16)},label={Text(strings[StringKey.PLAYER_ONE])},modifier=Modifier.fillMaxWidth(),singleLine=true);OutlinedTextField(secondName,{secondName=it.take(16)},label={Text(strings[StringKey.PLAYER_TWO])},modifier=Modifier.fillMaxWidth(),singleLine=true);Button(onClick={viewModel.saveNames(firstName,secondName)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[StringKey.SAVE_NAMES])}}}
 item{PanelCard{PanelTitle(strings[StringKey.CARD_MOOD]);Mood.values().toList().chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{m->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=state.mood==m,onClick={viewModel.chooseMood(m)},label={Text(strings.moodTitle(m),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}}}}
 item{PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()){
   PanelTitle(strings[StringKey.HOW_TO_PLAY])
   OutlinedButton(modifier=Modifier.heightIn(min=48.dp),onClick={showHowTo=!showHowTo}){Text(if(showHowTo)strings[StringKey.HIDE] else strings[StringKey.RULES])}
  }
  if(showHowTo){
   Text(strings[StringKey.CONSENT_RULE],color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
   Text(strings[StringKey.JOURNEY_RULE],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(strings[StringKey.LUDO_SPICY_RULE],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(strings[StringKey.LUDO_CLASSIC_RULE],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(strings[StringKey.WHEEL_RULE],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(strings[StringKey.PROTOCOL_RULE],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(strings[StringKey.HEARTS_RULE],color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   // Punkt 58: zasady wszystkich gier (5 trybów wyżej + panele/online/karty).
   listOf(StringKey.CARD_GAMES_RULE,StringKey.THERAPY_RULE,StringKey.NEVER_RULE,StringKey.ROYAL_RULE,StringKey.CHEMIA_RULE,StringKey.LIBRARY_RULE,StringKey.TALK_FLIRT_DARE_RULE,StringKey.DICE_RULE,StringKey.VELVET_RULE,StringKey.BOUNDARY_RULE,StringKey.SENSES_RULE,StringKey.COUPONS_RULE,StringKey.GRATITUDE_RULE,StringKey.QUICK_EVENING_RULE,StringKey.SUMMARY_RULE,StringKey.ONLINE_RULE,StringKey.GADGET_RULE,StringKey.DATING_RULE,StringKey.SAFE_CHAT_RULE).forEach{key->Text(strings[key],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
  }
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()){
   Column(Modifier.weight(1f)){
    Text(strings[StringKey.REDUCED_MOTION],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
    Text(strings[StringKey.REDUCED_MOTION_DESC],color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
   }
   Switch(checked=reducedMotion,onCheckedChange=viewModel::setReducedMotion,modifier=Modifier.semantics{contentDescription=strings[PanelText.T001]})
   Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
    Text(strings[StringKey.LANGUAGE],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
     FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=language==AppLanguage.PL,onClick={viewModel.setLanguage(AppLanguage.PL)},label={Text("Polski")})
     FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=language==AppLanguage.EN,onClick={viewModel.setLanguage(AppLanguage.EN)},label={Text("English")})
    }
   }
   Text(strings[StringKey.CARDS_POLISH_NOTE],color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
  }
 }}
 item{PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()){
   PanelTitle(strings[StringKey.HISTORY])
   OutlinedButton(modifier=Modifier.heightIn(min=48.dp),onClick={showHistory=!showHistory}){Text(if(showHistory)strings[StringKey.HIDE] else strings[StringKey.SHOW])}
  }
  if(showHistory){
   if(history.isEmpty())Text(strings[PanelText.T002],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   if(history.isNotEmpty()){
    val stats=GameStatistics.summarize(history)
    Text(strings[PanelText.T003]+stats.totalSessions+strings[PanelText.T004]+state.players[0].name+" "+stats.playerOneWins+" : "+stats.playerTwoWins+" "+state.players[1].name,color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    Text(strings[PanelText.T005]+stats.totalHearts+" ❤️ ("+state.players[0].name+" "+stats.playerOneHearts+" • "+state.players[1].name+" "+stats.playerTwoHearts+")",color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    stats.mostPlayedGame?.let{game->Text(strings[PanelText.T006]+game.icon+" "+strings.gameTitle(game)+" ("+stats.mostPlayedGameSessions+strings[PanelText.T007],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
   }
   history.take(20).forEach{entry->
    HorizontalDivider(color=GameTheme.divider)
    val winnerName=if(entry.winnerPlayer==0)entry.playerOneName else entry.playerTwoName
    Text(SimpleDateFormat("dd.MM.yyyy HH:mm",Locale.getDefault()).format(Date(entry.completedAtEpochMillis)),color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
    Text(entry.selectedGame.icon+" "+strings.gameTitle(entry.selectedGame),color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
    Text(strings[PanelText.T008]+winnerName+" • "+entry.playerOneHearts+" : "+entry.playerTwoHearts+" ❤️",color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    entry.finalPrize?.let{Text(strings[PanelText.T009]+DomainTranslations124.finalPrize(it,language==AppLanguage.EN),color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
   }
   if(history.size>20)Text(strings[PanelText.T010]+history.size+strings[PanelText.T011],color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
  }
 }}
 item{PanelCard{
  val achievements=Achievements.evaluate(history,classicStats)
  val unlocked=achievements.count{it.unlocked}
  Text(strings[StringKey.ACHIEVEMENTS]+": "+unlocked+" / "+achievements.size,color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
  if(history.isEmpty())Text(strings[PanelText.T012],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
  achievements.forEach{a->
   Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T013]+DomainTranslations124.achievementTitle(a,language==AppLanguage.EN)+", "+(if(a.unlocked)strings[PanelText.T014] else strings[PanelText.T015]+a.progressCurrent+" z "+a.progressTarget)}){
    Text(if(a.unlocked)a.icon else "🔒",fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp)
    Column(Modifier.weight(1f)){
     Text(DomainTranslations124.achievementTitle(a,language==AppLanguage.EN),color=if(a.unlocked)Gold else Ivory,fontWeight=FontWeight.Bold,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
     Text(DomainTranslations124.achievementDescription(a,language==AppLanguage.EN),color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
     PrestigeProgress(progress={a.progressFraction},modifier=Modifier.fillMaxWidth())
    }
    Text(a.progressCurrent.toString()+"/"+a.progressTarget,color=Gold,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
   }
  }
 }}
 item{PanelCard{
  val plan=remember(state.mood,history){EveningPlanGenerator.generate(LocalDate.now().toEpochDay(),state.mood,history)}
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()){
   PanelTitle(strings[StringKey.EVENING_PLAN])
   OutlinedButton(modifier=Modifier.heightIn(min=48.dp),onClick={showPlan=!showPlan}){Text(if(showPlan)strings[StringKey.HIDE] else strings[StringKey.SHOW])}
  }
  Text(strings[PanelText.T016]+strings.moodTitle(state.mood)+strings[PanelText.T017],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
  if(showPlan){
   plan.steps.forEachIndexed{index,step->
    Column(verticalArrangement=Arrangement.spacedBy(2.dp),modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T018]+(index+1)+": "+DomainTranslations124.eveningStepTitle(step.title,language==AppLanguage.EN)+", "+strings.gameTitle(step.game)+(step.card?.let{strings[PanelText.T019]+DomainTranslations124.cardTitle(it,language==AppLanguage.EN)}?:strings[PanelText.T020])}){
     Text((index+1).toString()+". "+DomainTranslations124.eveningStepTitle(step.title,language==AppLanguage.EN)+": "+step.game.icon+" "+strings.gameTitle(step.game),color=Ivory,fontWeight=FontWeight.Bold,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
     step.card?.let{card->Text(card.category.icon+" "+DomainTranslations124.cardTitle(card,language==AppLanguage.EN)+" — "+DomainTranslations124.cardText(card,language==AppLanguage.EN),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
    }
   }
   Text(strings[PanelText.T021],color=Gold,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
  }
 }}
 item{PanelCard{
  PanelTitle(strings[StringKey.GAMEPLAY]);Text(DomainTranslations124.statusText(state.status,language==AppLanguage.EN),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_MEDIUM_SP.sp,modifier=Modifier.semantics{liveRegion=LiveRegionMode.Polite});Text(strings[StringKey.ACTIVE_PLAYER]+": "+state.players[state.currentPlayer].name,color=Rose,fontWeight=FontWeight.Bold);PlayerHighlightRow(state,language);Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[StringKey.SOUND_HAPTICS],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp);Switch(checked=state.soundEnabled,onCheckedChange=viewModel::setSoundEnabled,modifier=Modifier.semantics{contentDescription=strings[PanelText.T022]})}
  if(state.selectedGame==GameType.JOURNEY)Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){state.players.forEachIndexed{i,p->Column(Modifier.weight(1f)){Text(p.avatar+" "+p.name,color=Ivory);PrestigeProgress(progress={state.journeyPositions[i]/29f},modifier=Modifier.fillMaxWidth());Text((state.journeyPositions[i]+1).toString()+strings[PanelText.T023],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}}}
  if(state.selectedGame==GameType.JOURNEY)DiceDisplay(state.lastDiceRoll,state.diceRollCount,language)
  if(state.selectedGame==GameType.JOURNEY)JourneyBoard(state,language)
  if(state.selectedGame==GameType.WHEEL){WheelDisplay(state.lastWheelSlice,state.wheelSpinCount,language);PrestigeProgress(progress={state.wheelHeat/100f},modifier=Modifier.fillMaxWidth());Text(strings[PanelText.T024]+state.wheelHeat+strings[PanelText.T025]+state.wheelRounds,color=Gold);Text(strings[PanelText.T026]+state.players[0].name+" "+state.players[0].hearts+" ❤️  |  "+state.players[1].name+" "+state.players[1].hearts+" ❤️",color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
  if(state.selectedGame==GameType.LUDO_SPICY||state.selectedGame==GameType.LUDO_CLASSIC){Text(strings[PanelText.T027]+state.players[0].name+": "+state.ludoPawns[0].count{it.progress>=40}+"/"+state.pawnCount+" • ❤️ "+state.players[0].hearts,color=Rose);Text(strings[PanelText.T027]+state.players[1].name+": "+state.ludoPawns[1].count{it.progress>=40}+"/"+state.pawnCount+" • ❤️ "+state.players[1].hearts,color=Rose);Text(strings[PanelText.T028],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp);Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=state.pawnCount==2,onClick={viewModel.choosePawnCount(2)},label={Text(strings[PanelText.T029])});FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=state.pawnCount==4,onClick={viewModel.choosePawnCount(4)},label={Text(strings[PanelText.T030])})};if(state.baseAttempts>0)Text(strings[PanelText.T031]+(3-state.baseAttempts)+"/3",color=Gold);if(state.pendingLudoRoll!=null){Text(strings[PanelText.T032]+state.pendingLudoRoll+strings[PanelText.T033],color=Gold);Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){state.movablePawns.forEach{i->Button(onClick={viewModel.movePawn(i)},modifier=Modifier.heightIn(min=48.dp)){Text(strings[PanelText.T034]+(i+1))}}}}}
  if(state.selectedGame==GameType.LUDO_SPICY||state.selectedGame==GameType.LUDO_CLASSIC)DiceDisplay(state.lastDiceRoll,state.diceRollCount,language)
  if(state.selectedGame==GameType.LUDO_SPICY||state.selectedGame==GameType.LUDO_CLASSIC)LudoBoard(state,language,viewModel::movePawn){feedback.play(FeedbackEvent.PAWN_MOVE,state.soundEnabled,reducedMotion)}
  if(state.selectedGame==GameType.PROTOCOL){
   Text(strings[PanelText.T035]+state.protocolPhase+strings[PanelText.T036]+state.protocolCycle,color=Rose)
   Text(strings[PanelText.T037]+state.players[state.architectPlayer].name+strings[PanelText.T038]+state.players[1-state.architectPlayer].name,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(if(state.radioSilence)strings[PanelText.T039] else strings[PanelText.T040],color=Gold)
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
    OutlinedButton(modifier=Modifier.heightIn(min=48.dp),onClick=viewModel::toggleSilence){Text(strings[PanelText.T041])}
    OutlinedButton(modifier=Modifier.heightIn(min=48.dp),onClick=viewModel::swapArchitect){Text(strings[PanelText.T042])}
   }
   ProtocolRhythm(state.protocolPhase,state.radioSilence,language)
   if(state.protocolPhase==3&&(state.activeCard!=null||state.protocolBypassAvailable)){
    Button(onClick=viewModel::triggerProtocolBypass,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T043])}
   }
   if(state.protocolPhase==4){
    OutlinedButton(onClick=viewModel::reinitiateProtocolLoop,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T044])}
   }
   OutlinedButton(onClick=viewModel::finishProtocolSession,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
    Text(strings[PanelText.T045])
   }
  }
  Button(onClick={if(quickGate.tryAcquire("new-game",System.nanoTime()))viewModel.start()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[StringKey.NEW_GAME])}
  Button(onClick={feedback.play(FeedbackEvent.ROLL,state.soundEnabled,reducedMotion);viewModel.roll()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!state.finished&&state.pendingLudoRoll==null&&state.activeCard==null&&!(state.selectedGame==GameType.PROTOCOL&&state.protocolBypassAvailable)){Text(when(state.selectedGame){GameType.JOURNEY,GameType.LUDO_SPICY,GameType.LUDO_CLASSIC->strings[StringKey.ROLL_DICE];GameType.WHEEL->strings[StringKey.SPIN_WHEEL];GameType.PROTOCOL->strings[StringKey.NEXT_PROTOCOL_STEP]})}
  if(state.finished){
   VictoryCelebration(state,language,reducedMotion)
   Text(strings[PanelText.T046]+(state.winnerPlayer?.let{state.players[it].name}?: strings[PanelText.T047])+"!",color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp,fontSize=20.sp)
   Text(strings[PanelText.T048]+state.players[0].name+" • "+state.players[0].hearts+" ❤️  |  "+state.players[1].name+" • "+state.players[1].hearts+" ❤️",color=Rose,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
   Text(strings[PanelText.T049],color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   GameEngine.finalPrizes.forEach{prize->OutlinedButton(onClick={if(quickGate.tryAcquire("final-prize",System.nanoTime()))viewModel.chooseFinalPrize(prize)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text((if(state.finalPrize==prize)"✓ " else "")+DomainTranslations124.finalPrize(prize,language==AppLanguage.EN),color=if(state.finalPrize==prize)Gold else Ivory)}}
   state.finalPrize?.let{Text(strings[PanelText.T050]+DomainTranslations124.finalPrize(it,language==AppLanguage.EN),color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)}
  }
 }}
 if(state.activeCard!=null){val card=state.activeCard!!;item{AnimatedCardEntrance(card.id,reducedMotion){PanelCard{Text(card.category.icon+"  "+DomainTranslations124.cardTitle(card,language==AppLanguage.EN),color=Ivory,fontFamily=FontFamily.Serif,fontSize=GameTheme.headingSize,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp);state.activeCardTarget?.let{target->Text(strings[PanelText.T051]+state.players[target].name,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)};Text(DomainTranslations124.cardText(card,language==AppLanguage.EN),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp);if(card.seconds>0)CardCountdown(card.id,card.seconds,language,autoStart=state.selectedGame==GameType.PROTOCOL&&state.protocolPhase==4){feedback.play(FeedbackEvent.TIMER_DONE,state.soundEnabled,reducedMotion);if(state.selectedGame==GameType.PROTOCOL&&state.protocolPhase==4)viewModel.roll()};if(state.selectedGame==GameType.PROTOCOL){Text(strings[PanelText.T052],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp);OutlinedButton(onClick={feedback.play(FeedbackEvent.CARD_COMPLETE,state.soundEnabled,reducedMotion);viewModel.roll()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T053])};OutlinedButton(onClick=viewModel::skipProtocolStep,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T054])}}else{Button(onClick={if(quickGate.tryAcquire("complete-card-"+card.id,System.nanoTime())){feedback.play(FeedbackEvent.CARD_COMPLETE,state.soundEnabled,reducedMotion);viewModel.completeCard()}},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(if(card.category==CardCategory.COUPON)strings[PanelText.T055]+state.activeCardBonusHearts+" ❤️)" else if(card.category==CardCategory.TOGETHER)strings[PanelText.T056]+state.activeCardBonusHearts+strings[PanelText.T057] else strings[PanelText.T058]+state.activeCardBonusHearts+" ❤️)")};if(card.category!=CardCategory.COUPON){OutlinedButton(onClick={if(quickGate.tryAcquire("skip-card-"+card.id,System.nanoTime())){feedback.play(FeedbackEvent.CARD_SKIP,state.soundEnabled,reducedMotion);viewModel.skipCard()}},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T059])}}}}}}}
 item{TherapyBridgePanel(language)}
 item{NeverPanel(state.players.map{it.name},language)}
 item{RoyalTruthPanel(state.players.map{it.name},language,panelSessions.royal,viewModel::saveRoyalSession)}
 item{RoyalPartyPanel(language,panelSessions.royalParty,viewModel::saveRoyalPartySession)}
 item{ChemiaPanel(state.players.map{it.name},language,panelSessions.chemia,viewModel::saveChemiaSession)}
 item{LibraryPanel(language)}
 item{TalkFlirtDarePanel(state.players.map{it.name},language)}
 item{DicePanel(state.players.map{it.name},language)}
 item{VelvetPanel(state.players.map{it.name},language)}
 item{BoundaryMapPanel(state.players.map{it.name},boundarySession,viewModel::saveBoundarySession,language)}
 item{BoundaryFilterPanel(boundarySession,language)}
 item{FiveSensesPanel(state.players.map{it.name},panelSessions.fiveSenses,viewModel::saveFiveSensesSession,language)}
 item{DateCouponsPanel(state.players.map{it.name},panelSessions.dateCoupons,viewModel::saveDateCouponsSession,language)}
 item{GratitudePanel(state.players.map{it.name},panelSessions.gratitude,viewModel::saveGratitudeSession,language)}
 item{QuickEveningPanel(panelSessions.quickEvening,viewModel::saveQuickEveningSession,language)}
 item{EveningSummaryPanel(state.players.map{it.name},language)}
 item{ConsistencyPanel(state,language)}
 item{AccountPanel135(language,serverUrl135,fallbackUrl135,onlineToken,accountProfile,
  {onlineToken=it},{accountProfile=it},
  {plan,expiresAt->saveEntitlements(entitlements.copy(
   plan=plan,planExpiresAtMillis=expiresAt))})}
 item{OnlinePanel(language,entitlements,{lockedGate=it;showPlans=true},onlineToken,{onlineToken=it},
  serverUrl135,{serverUrl135=it},fallbackUrl135,{fallbackUrl135=it},
  roomCode135,{roomCode135=it}) }
 item{GadgetPanel(language)}
 item{BleGadgetPanel(language)}
 item{DatingPanel(language,entitlements,onlineToken,
  onLlmUsed={saveEntitlements(entitlements.copy(llmUsedToday=entitlements.llmUsedToday+1))},
  onModelReply={feedback.play(FeedbackEvent.MATCH_REVEAL,state.soundEnabled,reducedMotion)})}
 item{SafeChatPanel(language)}
 item{PokerPanel(state.players.map{it.name},language)}
 item{BlackjackPanel(state.players.map{it.name},language)}
 item{WarPanel(state.players.map{it.name},language)}
 item{MakaoPanel(state.players.map{it.name},language)}
 item{RummyPanel(state.players.map{it.name},language)}
 item{ClassicGamesPanel(classicNames,language,todSession,{todSession=it},bottleSession,{bottleSession=it},charadesSession,{charadesSession=it},quizSession,{quizSession=it},ratherSession,{ratherSession=it},truthsSession,{truthsSession=it},wordSession,{wordSession=it},libraryDeckId,libraryDeckSession,::switchLibraryDeck,{libraryDeckSession=it})}
 item{PdfGamesPanel(classicNames,language,pdfGameId,pdfSession,::switchPdfGame,{pdfSession=it},::restartPdfGame)}
 item{PanelCard{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[StringKey.CUSTOM_CARDS]+" ("+state.customCards.size+")",color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp);TextButton(onClick={showCardEditor=!showCardEditor},modifier=Modifier.heightIn(min=48.dp)){Text(if(showCardEditor)strings[StringKey.CLOSE] else strings[StringKey.ADD])}}
  if(showCardEditor){OutlinedTextField(cardTitle,{cardTitle=it.take(45)},label={Text(strings[PanelText.T060])},modifier=Modifier.fillMaxWidth());OutlinedTextField(cardText,{cardText=it.take(260)},label={Text(strings[PanelText.T061])},modifier=Modifier.fillMaxWidth(),minLines=2);CardCategory.values().forEach{c->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=cardCategory==c,onClick={cardCategory=c},label={Text(strings.categoryLabel(c))})};Button(onClick={viewModel.addCard(cardTitle,cardText,cardCategory);cardTitle="";cardText=""},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T062])}}
  state.customCards.takeLast(4).forEach{Text("• "+it.title,color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
 }}
 item{PanelCard{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[StringKey.BACKUP]);TextButton(onClick={showBackup=!showBackup},modifier=Modifier.heightIn(min=48.dp)){Text(if(showBackup)strings[StringKey.HIDE] else strings[StringKey.SHOW])}}
  if(showBackup){
   val clipboard=androidx.compose.ui.platform.LocalClipboardManager.current
   Text(strings[PanelText.T063],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   OutlinedTextField(viewModel.exportBackup(),{},label={Text(strings[PanelText.T064])},modifier=Modifier.fillMaxWidth(),readOnly=true,minLines=2,maxLines=4)
   Button(onClick={clipboard.setText(androidx.compose.ui.text.AnnotatedString(viewModel.exportBackup()));backupMessage=strings[PanelText.T065]},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T066])}
   OutlinedTextField(backupImport,{backupImport=it.take(2000000)},label={Text(strings[PanelText.T067])},modifier=Modifier.fillMaxWidth(),minLines=2,maxLines=4)
   OutlinedButton(onClick={backupMessage=if(viewModel.importBackup(backupImport))strings[PanelText.T068] else strings[PanelText.T069]},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T070])}
   backupMessage?.let{Text(it,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)}
  }
 }}
 item{PanelCard{Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[StringKey.COUPONS]+" ("+state.coupons.size+")",color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp);TextButton(onClick={showCoupons=!showCoupons},modifier=Modifier.heightIn(min=48.dp)){Text(if(showCoupons)strings[StringKey.HIDE] else strings[StringKey.SHOW])}}
  if(showCoupons){if(state.coupons.isEmpty())Text(strings[PanelText.T071],color=Ivory);state.coupons.forEach{Text("🎟 "+it,color=Ivory)}}
 }}
 item{Text(strings[StringKey.OFFLINE_NOTE],color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp,modifier=Modifier.fillMaxWidth())}
 }}}}
}
// Punkt 63: wspólne komponenty Prestige dla wszystkich 26 paneli.
@Composable internal fun PanelCard(content:@Composable ColumnScope.()->Unit){
 val reducedMotion=LocalReducedMotion.current
 val enter=remember{Animatable(if(reducedMotion)1f else 0f)}
 LaunchedEffect(reducedMotion){if(reducedMotion)enter.snapTo(1f) else enter.animateTo(1f,tween(PrestigePremium.durationMs(PrestigePremium.MOTION_PANEL_ENTER_MS,reducedMotion)))}
 Card(
  modifier=Modifier.fillMaxWidth().graphicsLayer(alpha=enter.value,translationY=(1f-enter.value)*PrestigePremium.PANEL_ENTER_OFFSET_DP),
  shape=RoundedCornerShape(GameTheme.panelRadius),
  colors=CardDefaults.cardColors(containerColor=Panel.copy(alpha=.96f)),
  border=BorderStroke(PrestigeDesign.HAIRLINE_DP.dp,GameTheme.hairline),
  elevation=CardDefaults.cardElevation(defaultElevation=PrestigeDesign.ELEVATION_PANEL_DP.dp)
 ){Column(modifier=Modifier.padding(PrestigeDesign.PANEL_PADDING_DP.dp),verticalArrangement=Arrangement.spacedBy(12.dp),content=content)}
}
// Ornament nagłówka: złota hairline — romb — hairline.
@Composable private fun PrestigeOrnament(){
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp),modifier=Modifier.clearAndSetSemantics{}){
  Box(Modifier.width(56.dp).height(1.dp).background(GameTheme.hairline))
  Text("◆",color=Gold,fontSize=9.sp)
  Box(Modifier.width(56.dp).height(1.dp).background(GameTheme.hairline))
 }
}
// Punkt 92: linia płynnego złota z powolnym shimmerem (reduced-motion: statyczna).
@Composable private fun GoldShimmerLine(reducedMotion:Boolean){
 // Punkt 124 (audyt): reduced-motion nie uruchamia nieskończonej animacji
 // (wcześniej transition tykała mimo statycznych kolorów).
 val shift=if(reducedMotion)0f else {
  val transition=rememberInfiniteTransition(label="gold-shimmer")
  val animated by transition.animateFloat(0f,1f,infiniteRepeatable(tween(PrestigePremium.MOTION_SHIMMER_MS,easing=LinearEasing),RepeatMode.Reverse),label="gold-shimmer-shift")
  animated
 }
 val colors=if(reducedMotion)GameTheme.goldGradient else GameTheme.goldGradient.drop((shift*3).toInt().coerceIn(0,3))+GameTheme.goldGradient.take((shift*3).toInt().coerceIn(0,3))
 Box(Modifier.width(220.dp).height(2.dp).background(Brush.horizontalGradient(colors),RoundedCornerShape(1.dp)).clearAndSetSemantics{})
}
// Punkt 92: karta 3D/flip — awers monogram maison, rewers CÉLESTE.
// Dotknięcie odwraca; cel >= 48 dp, opis dla TalkBack, reduced-motion bez obrotu.
@Composable private fun PremiumFlipCard(language:AppLanguage,reducedMotion:Boolean,onFlip:()->Unit){
 val strings=GameStringsCatalog.of(language)
 var flipped by remember{mutableStateOf(false)}
 val rotation by animateFloatAsState(if(flipped)180f else 0f,animationSpec=tween(PrestigePremium.durationMs(PrestigePremium.MOTION_CARD_FLIP_MS,reducedMotion)),label="maison-flip")
 Box(
  modifier=Modifier.size(PrestigePremium.MONOGRAM_SIZE_DP.dp)
   .graphicsLayer(rotationY=rotation,cameraDistance=PrestigePremium.CARD_CAMERA_DISTANCE*12f)
   .background(Brush.linearGradient(GameTheme.goldGradient),RoundedCornerShape(PrestigeDesign.RADIUS_CARD_DP.dp))
   .border(PrestigeDesign.HAIRLINE_DP.dp,GameTheme.goldPale,RoundedCornerShape(PrestigeDesign.RADIUS_CARD_DP.dp))
   .clickable{flipped=!flipped;onFlip()}
   .semantics{contentDescription=strings[PanelText.T577];role=Role.Button},
  contentAlignment=Alignment.Center
 ){
  if(rotation<=90f)Text("G",color=GameTheme.onGold,fontFamily=FontFamily.Serif,fontSize=44.sp,fontWeight=FontWeight.Bold)
  else Text("◆",color=GameTheme.onGold,fontSize=36.sp,modifier=Modifier.graphicsLayer(rotationY=180f))
 }
}
// Punkt 92: splash maison — podwójna złota rama, monogram flip 3D, tytuł
// Gra dla Par. Zawsze pomijalny (przycisk >= 48 dp / dotknięcie tła);
// auto-zamknięcie tylko przy pełnym ruchu; reduced-motion: statycznie.
@Composable private fun MaisonSplash(language:AppLanguage,reducedMotion:Boolean,onEnter:()->Unit){
 val strings=GameStringsCatalog.of(language)
 val fade=remember{Animatable(if(reducedMotion)1f else 0f)}
 LaunchedEffect(reducedMotion){
  if(!reducedMotion)fade.animateTo(1f,tween(PrestigePremium.MOTION_SPLASH_FADE_MS))
  PrestigePremium.splashAutoDismissMs(reducedMotion)?.let{delay(it.toLong());onEnter()}
 }
 Box(
  // Punkt 129: wejście tylko przyciskiem (i auto-zamknięcie); klikalne
  // tło dawało TalkBack trzy nakładające się cele o tej samej akcji.
  modifier=Modifier.fillMaxSize().background(Brush.verticalGradient(GameTheme.maisonGlow)),
  contentAlignment=Alignment.Center
 ){
  Box(Modifier.fillMaxSize().padding(PrestigePremium.FRAME_INSET_DP.dp).border(PrestigeDesign.HAIRLINE_DP.dp,GameTheme.hairline).padding(PrestigePremium.FRAME_GAP_DP.dp).border(PrestigeDesign.HAIRLINE_DP.dp,GameTheme.hairline).clearAndSetSemantics{})
  Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(18.dp),modifier=Modifier.padding(32.dp).graphicsLayer(alpha=fade.value)){
   Text(strings[PanelText.T505],color=Gold,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp,fontWeight=FontWeight.Bold,letterSpacing=PrestigePremium.TRACKING_MAISON_SP.sp)
   PremiumFlipCard(language,reducedMotion){}
   Text(strings[PanelText.T506],color=Ivory,fontFamily=FontFamily.Serif,fontSize=PrestigePremium.TYPE_MAISON_DISPLAY_SP.sp,fontWeight=FontWeight.Bold,letterSpacing=PrestigePremium.TRACKING_DISPLAY_SP.sp)
   PrestigeOrnament()
   Text(strings[PanelText.T507],color=GameTheme.textMuted,fontSize=PrestigeDesign.TYPE_BODY_MEDIUM_SP.sp,letterSpacing=0.4.sp)
   GoldShimmerLine(reducedMotion)
   Button(onClick=onEnter,modifier=Modifier.heightIn(min=PrestigePremium.MIN_TOUCH_DP.dp).widthIn(min=200.dp)){Text(strings[PanelText.T508],letterSpacing=PrestigeDesign.TRACKING_BUTTON_SP.sp)}
  }
 }
}
// Pasek postępu Prestige: złote wypełnienie na wnękowym torze.
@Composable private fun PrestigeProgress(progress:()->Float,modifier:Modifier=Modifier){
 val reducedMotion=LocalReducedMotion.current
 val animated by animateFloatAsState(progress().coerceIn(0f,1f),animationSpec=tween(PrestigePremium.durationMs(PrestigePremium.MOTION_PROGRESS_MS,reducedMotion)),label="prestige-progress")
 Box(modifier.height(6.dp).background(GameTheme.panelSunken,RoundedCornerShape(3.dp)).semantics{progressBarRangeInfo=ProgressBarRangeInfo(animated,0f..1f)}){
  Box(Modifier.fillMaxHeight().fillMaxWidth(animated).background(Brush.horizontalGradient(GameTheme.goldGradient),RoundedCornerShape(3.dp)))
 }
}
@Composable internal fun ChoiceRow(label:String,selected:Boolean,onClick:()->Unit){
 val reducedMotion=LocalReducedMotion.current
 val interaction=remember{MutableInteractionSource()}
 val pressed by interaction.collectIsPressedAsState()
 val pressScale by animateFloatAsState(if(pressed)PrestigePremium.pressScale(reducedMotion) else 1f,animationSpec=tween(PrestigePremium.durationMs(PrestigePremium.MOTION_BUTTON_PRESS_MS,reducedMotion)),label="choice-press")
 Surface(
  onClick=onClick,
  interactionSource=interaction,
  shape=RoundedCornerShape(GameTheme.controlRadius),
  color=if(selected)GameTheme.selected else GameTheme.unselected,
  border=BorderStroke(if(selected)1.5.dp else PrestigeDesign.HAIRLINE_DP.dp,if(selected)GameTheme.gold else GameTheme.hairline),
  shadowElevation=if(selected)PrestigeDesign.ELEVATION_PANEL_DP.dp else 0.dp,
  modifier=Modifier.fillMaxWidth().heightIn(min=PrestigeDesign.MIN_TOUCH_DP.dp).graphicsLayer(scaleX=pressScale,scaleY=pressScale).semantics{this.selected=selected}
 ){Text(label,color=if(selected)Ivory else GameTheme.textMuted,modifier=Modifier.padding(horizontal=16.dp,vertical=14.dp),fontWeight=if(selected)FontWeight.Bold else FontWeight.Normal,letterSpacing=0.3.sp)}
}


private val WheelPalette=GameTheme.wheel // punkt 63: klejnotowe pola z tokenów Prestige
@Composable private fun WheelDisplay(selectedSlice:Int,spinCount:Int,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val wheelLabelKeys=listOf(PanelText.T072, PanelText.T073, PanelText.T074, PanelText.T075, PanelText.T076, PanelText.T077, PanelText.T078, PanelText.T079)
 val rotation=remember{Animatable(0f)}
 var previousSpinCount by remember{mutableIntStateOf(spinCount)}
 val reducedMotion=LocalReducedMotion.current // punkt 130: odczyt poza LaunchedEffect
 LaunchedEffect(spinCount,selectedSlice,reducedMotion){
  if(spinCount!=previousSpinCount&&selectedSlice in 0..7){
   previousSpinCount=spinCount
   val normalized=((rotation.value%360f)+360f)%360f
   val finalAngle=(360f-(selectedSlice*45f+22.5f))%360f
   val alignmentDelta=(finalAngle-normalized+360f)%360f
   val target=rotation.value+1440f+alignmentDelta
   rotation.animateTo(target,animationSpec=tween(durationMillis=if(reducedMotion)0 else 3600,easing=androidx.compose.animation.core.FastOutSlowInEasing)) // punkt 129
  }else if(previousSpinCount==0&&spinCount==0){
   previousSpinCount=0
  }
 }
 Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp),modifier=Modifier.fillMaxWidth()){
  Box(Modifier.size(236.dp),contentAlignment=Alignment.Center){
   Canvas(Modifier.size(220.dp).graphicsLayer(rotationZ=rotation.value)){
    val inset=2.dp.toPx()
    val diameter=size.minDimension-2*inset
    val arcSize=androidx.compose.ui.geometry.Size(diameter,diameter)
    val topLeft=androidx.compose.ui.geometry.Offset(inset,inset)
    WheelPalette.forEachIndexed{index,color->
     drawArc(
      color=color,
      startAngle=-90f+index*45f+1f,
      sweepAngle=43f,
      useCenter=true,
      topLeft=topLeft,
      size=arcSize
     )
    }
    drawCircle(color=GameTheme.diceFace,radius=18.dp.toPx());drawCircle(color=GameTheme.gold,radius=18.dp.toPx(),style=androidx.compose.ui.graphics.drawscope.Stroke(width=2.dp.toPx()));drawCircle(color=GameTheme.gold,radius=diameter/2,style=androidx.compose.ui.graphics.drawscope.Stroke(width=2.dp.toPx()))
    drawCircle(color=GameTheme.panelRaised,radius=5.dp.toPx())
   }
   Text("▼",modifier=Modifier.align(Alignment.TopCenter).offset(y=(-4).dp).clearAndSetSemantics{},color=Gold,fontSize=24.sp,fontWeight=FontWeight.Bold)
  }
  Text(if(selectedSlice in 0..7)strings[PanelText.T080]+strings[wheelLabelKeys[selectedSlice]] else strings[PanelText.T081],color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp,modifier=Modifier.semantics{liveRegion=LiveRegionMode.Polite})
  Text(strings[PanelText.T082],color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
 }
}

@Composable private fun DiceDisplay(value:Int,rollCount:Int,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val rotation=remember{Animatable(0f)}
 var face by remember{mutableIntStateOf(value)}
 var previousRollCount by remember{mutableIntStateOf(rollCount)}
 val reducedMotion=LocalReducedMotion.current // punkt 129
 LaunchedEffect(rollCount,reducedMotion){
  if(reducedMotion){previousRollCount=rollCount;face=value;rotation.snapTo(0f)}
  else if(rollCount!=previousRollCount){
   previousRollCount=rollCount
   rotation.snapTo(0f)
   repeat(10){step->
    face=((rollCount+step)%6)+1
    rotation.animateTo((step+1)*72f,animationSpec=tween(durationMillis=36))
   }
   face=value
  }else face=value
 }
 Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp),modifier=Modifier.semantics(mergeDescendants=true){contentDescription=strings[PanelText.T083]+value;liveRegion=LiveRegionMode.Polite}){
  Surface(shape=RoundedCornerShape(GameTheme.controlRadius),color=GameTheme.diceFace,border=BorderStroke(1.5.dp,GameTheme.gold),shadowElevation=PrestigeDesign.ELEVATION_PANEL_DP.dp){
   Box(Modifier.size(46.dp).graphicsLayer(rotationZ=rotation.value),contentAlignment=Alignment.Center){
    Text(face.toString(),color=Plum,fontSize=24.sp,fontWeight=FontWeight.Bold)
   }
  }
  Column{
   Text(strings[PanelText.T084]+value,color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
   Text(if(rollCount==0)strings[PanelText.T085] else strings[PanelText.T086]+rollCount,color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
  }
 }
}

@Composable private fun JourneyBoard(state:GameState,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val pawnAnimMs=if(LocalReducedMotion.current)0 else 320 // punkt 124
 BoxWithConstraints(Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T087]+state.players[0].name+strings[PanelText.T088]+(state.journeyPositions[0]+1)+", "+state.players[1].name+strings[PanelText.T088]+(state.journeyPositions[1]+1)}){
  val horizontalGap=3.dp
  val verticalGap=3.dp
  val cellWidth=(maxWidth-horizontalGap*4)/5
  fun playerX(position:Int):androidx.compose.ui.unit.Dp {
   val row=position/5
   val logicalColumn=position%5
   val column=if(row%2==0)logicalColumn else 4-logicalColumn
   return (cellWidth+horizontalGap)*column+cellWidth/2
  }
  fun playerY(position:Int):androidx.compose.ui.unit.Dp {
   val row=position/5
   return (48.dp+verticalGap)*row+24.dp
  }
  val sameTile=state.journeyPositions[0]==state.journeyPositions[1]
  val player0X by animateDpAsState(playerX(state.journeyPositions[0])-16.dp+(if(sameTile)-8.dp else 0.dp),animationSpec=tween(pawnAnimMs),label="journey-player-0-x")
  val player0Y by animateDpAsState(playerY(state.journeyPositions[0])-16.dp-(if(sameTile)3.dp else 0.dp),animationSpec=tween(pawnAnimMs),label="journey-player-0-y")
  val player1X by animateDpAsState(playerX(state.journeyPositions[1])-16.dp+(if(sameTile)8.dp else 0.dp),animationSpec=tween(pawnAnimMs),label="journey-player-1-x")
  val player1Y by animateDpAsState(playerY(state.journeyPositions[1])-16.dp+(if(sameTile)3.dp else 0.dp),animationSpec=tween(pawnAnimMs),label="journey-player-1-y")
  Column(verticalArrangement=Arrangement.spacedBy(verticalGap),modifier=Modifier.clearAndSetSemantics{}){ // punkt 129: 30 pól = 1 podsumowanie
   for(row in 0 until 6){
    Row(horizontalArrangement=Arrangement.spacedBy(horizontalGap)){
     for(col in 0 until 5){
      val index=row*5+(if(row%2==0)col else 4-col)
      val occupied=state.journeyPositions.contains(index)
      val tileColor=when{
       index==0->GameTheme.tileStart
       index==29->GameTheme.tileFinish
       occupied->GameTheme.tileOccupied
       else->GameTheme.unselected
      }
      val tileCategory=if(index in 1..28)GameEngine.journeyTileCategories[index-1] else null
      Surface(modifier=Modifier.weight(1f).height(48.dp).semantics{contentDescription=strings[PanelText.T089]+(index+1)+(if(index==0)" START" else if(index==29)" META" else " "+(tileCategory?.let{DomainTranslations124.categoryLabel(it,language==AppLanguage.EN)}?:""))+(if(occupied)strings[PanelText.T090] else "")},shape=RoundedCornerShape(GameTheme.tileRadius),color=tileColor,border=BorderStroke(PrestigeDesign.HAIRLINE_DP.dp,GameTheme.hairline)){
       Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
        Text((index+1).toString(),fontSize=9.sp,color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
        if(index==0)Text("START",fontSize=7.sp,color=Ivory)
        else if(index==29)Text("META",fontSize=7.sp,color=Ivory)
        else if(tileCategory!=null)Text(tileCategory.icon,fontSize=9.sp)
       }
      }
     }
    }
   }
  }
  state.players.forEachIndexed{player,details->
   val x=if(player==0)player0X else player1X
   val y=if(player==0)player0Y else player1Y
   val active=state.currentPlayer==player
   Surface(
    modifier=Modifier.offset(x=x,y=y).size(32.dp).zIndex(if(active)4f else 3f)
     .border(if(active)2.dp else 1.dp,if(active)Gold else GameTheme.panel,CircleShape),
    shape=CircleShape,
    color=if(player==0)GameTheme.playerOne else GameTheme.playerTwo,
    shadowElevation=if(active)8.dp else 2.dp
   ){
    Box(contentAlignment=Alignment.Center){Text(details.avatar,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)}
   }
  }
 }
}
@Composable private fun LudoBoard(state:GameState,language:AppLanguage,onMovePawn:(Int)->Unit,onPawnFeedback:()->Unit={}){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val special=mapOf(
  3 to CardCategory.AFFECTION,6 to CardCategory.QUESTION,9 to CardCategory.CHALLENGE,
  12 to CardCategory.TOGETHER,15 to CardCategory.AFFECTION,18 to CardCategory.COUPON,
  23 to CardCategory.AFFECTION,26 to CardCategory.QUESTION,29 to CardCategory.CHALLENGE,
  32 to CardCategory.TOGETHER,35 to CardCategory.AFFECTION,38 to CardCategory.COUPON
 )
 BoxWithConstraints(Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T091]+state.players[0].name+" "+state.ludoPawns[0].count{it.progress>=40}+", "+state.players[1].name+" "+state.ludoPawns[1].count{it.progress>=40}}){
  val horizontalGap=2.dp
  val verticalGap=4.dp
  val cellSize=(maxWidth-horizontalGap*10)/11
  Column(verticalArrangement=Arrangement.spacedBy(verticalGap),modifier=Modifier.clearAndSetSemantics{}){ // punkt 129: 121 komórek = 1 podsumowanie
   for(row in 0..10){
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(horizontalGap)){
     for(col in 0..10){
      val coordinate=row to col
      val trackIndex=LudoBoardLayout.track.indexOf(coordinate)
      val homeOwner=LudoBoardLayout.homes.indexOfFirst{it.contains(coordinate)}
      val baseOwner=LudoBoardLayout.bases.indexOfFirst{it.contains(coordinate)}
      val category=if(state.selectedGame==GameType.LUDO_SPICY)special[trackIndex] else null
      val color=when{
       row==5&&col==5->GameTheme.boardCenter
       trackIndex==0->GameTheme.tileOccupied
       trackIndex==20->GameTheme.boardHomeTwo
       category!=null->GameTheme.boardSpecial
       trackIndex>=0->GameTheme.boardTrack
       homeOwner==0->GameTheme.boardHomeOne
       homeOwner==1->GameTheme.boardHomeTwo
       baseOwner==0->GameTheme.boardBaseOne
       baseOwner==1->GameTheme.boardBaseTwo
       else->Color.Transparent
      }
      Surface(
       modifier=Modifier.weight(1f).aspectRatio(1f),
       shape=RoundedCornerShape(6.dp),
       color=color,
       border=BorderStroke(0.5.dp,GameTheme.hairline)
      ){
       Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
        when{
         row==5&&col==5->Text("🏆",fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
         trackIndex==0||trackIndex==20->Text("START",fontSize=6.sp,color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
         category!=null->Text(category.icon,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
         homeOwner>=0->Text("◆",fontSize=7.sp,color=Gold)
         baseOwner>=0->Text("•",fontSize=8.sp,color=Gold)
         trackIndex>=0->Text((trackIndex+1).toString(),fontSize=6.sp,color=Gold)
        }
       }
      }
     }
    }
   }
  }
  state.ludoPawns.forEachIndexed{player,pawns->
   pawns.take(state.pawnCount).forEachIndexed{pawnIndex,pawn->
    val position=LudoBoardLayout.position(player,pawnIndex,pawn.progress)
    val x=(cellSize+horizontalGap)*position.second+(cellSize-32.dp)/2
    val y=(cellSize+verticalGap)*position.first+(cellSize-32.dp)/2
    val movable=player==state.currentPlayer&&state.pendingLudoRoll!=null&&state.movablePawns.contains(pawnIndex)
    AnimatedLudoPawn(player,pawnIndex,state.players[player].avatar,x,y,movable,onPawnFeedback,onMovePawn,description=state.players[player].name+" "+(pawnIndex+1)+(if(movable)strings[PanelText.T033] else ""))
   }
  }
 }
 Text(strings[PanelText.T092],color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
}

@Composable private fun AnimatedLudoPawn(
 player:Int,
 pawnIndex:Int,
 avatar:String,
 targetX:androidx.compose.ui.unit.Dp,
 targetY:androidx.compose.ui.unit.Dp,
 movable:Boolean,
 onPawnFeedback:()->Unit,
 onMovePawn:(Int)->Unit,
 description:String=""
){
 // Punkt 124 (audyt): animacja pionka respektuje reduced-motion.
 val pawnAnimMs=if(LocalReducedMotion.current)0 else 300
 val x by animateDpAsState(targetX,animationSpec=tween(pawnAnimMs),label="ludo-player-$player-pawn-$pawnIndex-x")
 val y by animateDpAsState(targetY,animationSpec=tween(pawnAnimMs),label="ludo-player-$player-pawn-$pawnIndex-y")
 val modifier=Modifier.offset(x=x,y=y).size(32.dp).zIndex(if(movable)5f else 3f)
 if(movable){
  Surface(
   onClick={onPawnFeedback();onMovePawn(pawnIndex)},
   // Punkt 124 (audyt): cel dotykowy >=48dp (minimumInteractiveComponentSize)
   // i opis TalkBack; wizualnie pionek nadal 32dp.
   modifier=modifier.minimumInteractiveComponentSize()
    .semantics{contentDescription=description}
    .border(1.dp,Gold,CircleShape),
   shape=CircleShape,
   color=if(player==0)GameTheme.playerOne else GameTheme.playerTwo,
   shadowElevation=8.dp
  ){
   Box(contentAlignment=Alignment.Center){Text(avatar,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
  }
 }else{
  Surface(
   modifier=modifier.border(1.dp,GameTheme.panel,CircleShape),
   shape=CircleShape,
   color=if(player==0)GameTheme.playerOne else GameTheme.playerTwo,
   shadowElevation=2.dp
  ){
   Box(contentAlignment=Alignment.Center){Text(avatar,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
  }
 }
}
@Composable private fun ProtocolRhythm(phase:Int,radioSilence:Boolean,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val ctMode=phase==2
 val transition=rememberInfiniteTransition(label="protocol-rhythm")
 val progress by transition.animateFloat(
  initialValue=0f,
  targetValue=1f,
  animationSpec=if(ctMode) infiniteRepeatable(animation=tween(5000,easing=LinearEasing),repeatMode=RepeatMode.Reverse)
   else infiniteRepeatable(animation=tween(12000,easing=LinearEasing),repeatMode=RepeatMode.Restart),
  label="protocol-rhythm-progress"
 )
 PanelCard{
  Text(if(ctMode)strings[PanelText.T093] else strings[PanelText.T094],color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
  if(ctMode){
   PrestigeProgress(progress={progress},modifier=Modifier.fillMaxWidth())
   Text(if(progress<0.5f)strings[PanelText.T095] else strings[PanelText.T096],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
  }else{
   val inhale=progress<0.5f
   val breathProgress=if(inhale)progress*2f else (1f-progress)*2f
   val remaining=if(inhale)ceil((0.5f-progress)*12f).toInt().coerceIn(1,6) else ceil((1f-progress)*12f).toInt().coerceIn(1,6)
   Box(Modifier.fillMaxWidth().height(62.dp),contentAlignment=Alignment.Center){
    Surface(
     modifier=Modifier.size(46.dp).graphicsLayer(scaleX=0.85f+0.3f*breathProgress,scaleY=0.85f+0.3f*breathProgress),
     shape=CircleShape,
     color=GameTheme.tileOccupied,
     shadowElevation=5.dp
    ){Box(contentAlignment=Alignment.Center){Text(remaining.toString(),color=Ivory,fontWeight=FontWeight.Bold)}}
   }
   Text((if(inhale)strings[PanelText.T097] else strings[PanelText.T098])+remaining+" s",color=Rose,fontWeight=FontWeight.Bold)
  }
  Text(if(radioSilence)strings[PanelText.T099] else strings[PanelText.T100],color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
 }
}

@Composable private fun CardCountdown(cardId:String,seconds:Int,language:AppLanguage,autoStart:Boolean=false,onFinished:()->Unit){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val latestOnFinished by rememberUpdatedState(onFinished)
 var remaining by remember(cardId){mutableIntStateOf(seconds)}
 var running by remember(cardId,autoStart){mutableStateOf(autoStart)}
 LaunchedEffect(running,remaining){if(running&&remaining>0){kotlinx.coroutines.delay(1000);if(remaining<=1){remaining=0;running=false;latestOnFinished()}else{remaining-=1}}}
 Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
  Text(strings[PanelText.T101]+(remaining/60).toString().padStart(2,'0')+":"+(remaining%60).toString().padStart(2,'0'),color=Rose,fontWeight=FontWeight.Bold)
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
   Button(onClick={running=!running},enabled=remaining>0,modifier=Modifier.heightIn(min=48.dp)){Text(if(running)strings[PanelText.T102] else strings[PanelText.T103])}
   OutlinedButton(onClick={running=autoStart;remaining=seconds},modifier=Modifier.heightIn(min=48.dp)){Text(strings[PanelText.T580])}
  }
 }
}

// --- Punkt 5 (AAA): oprawa wizualna, wyłącznie Compose, bez nowych zależności ---

// Animowane tło wieczorne: powolny gradient śliwka -> poświata -> śliwka.
// reducedMotion=true zwraca statyczny gradient (punkt 7).
@Composable private fun animatedEveningBrush(reducedMotion:Boolean=false):Brush{
 // Punkt 124 (audyt): jak GoldShimmerLine — bez transition przy reduced-motion.
 val t=if(reducedMotion)0f else {
  val transition=rememberInfiniteTransition(label="evening-background")
  val animated by transition.animateFloat(
   initialValue=0f,targetValue=1f,
   animationSpec=infiniteRepeatable(animation=tween(16000,easing=LinearEasing),repeatMode=RepeatMode.Reverse),
   label="evening-background-progress"
  )
  animated
 }
 val mid=if(reducedMotion)GameTheme.backgroundMid else lerp(GameTheme.backgroundMid,GameTheme.backgroundGlow,t)
 return Brush.verticalGradient(listOf(GameTheme.background,mid,GameTheme.background))
}

// Wyróżnienie aktywnego gracza: obramowanie, skala i opis dla TalkBack.
@Composable private fun PlayerHighlightRow(state:GameState,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val reducedMotion=LocalReducedMotion.current // punkt 124: skala bez animacji
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()){
  state.players.forEachIndexed{index,player->
   val active=state.currentPlayer==index&&!state.finished
   val scale by animateFloatAsState(if(active&&!reducedMotion)1.03f else 1f,animationSpec=tween(if(reducedMotion)0 else 350),label="player-highlight-$index")
   Surface(
    modifier=Modifier.weight(1f).graphicsLayer(scaleX=scale,scaleY=scale)
     .border(if(active)2.dp else PrestigeDesign.HAIRLINE_DP.dp,if(active)Gold else GameTheme.hairline,RoundedCornerShape(GameTheme.controlRadius))
     .semantics{contentDescription=(if(active)strings[PanelText.T104] else strings[PanelText.T105])+player.name+", "+player.hearts+strings[PanelText.T106]},
    shape=RoundedCornerShape(GameTheme.controlRadius),
    color=if(active)GameTheme.selected else GameTheme.unselected,
    shadowElevation=if(active)6.dp else 0.dp
   ){
    Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.padding(vertical=8.dp)){
     Text(player.avatar+" "+player.name,color=Ivory,fontWeight=if(active)FontWeight.Bold else FontWeight.Normal)
     Text(player.hearts.toString()+" ❤️",color=Gold,fontSize=GameTheme.captionSize)
    }
   }
  }
 }
}

// Pojawianie karty: obrót (flip) + fade. reducedMotion=true pokazuje kartę od razu.
@Composable private fun AnimatedCardEntrance(cardId:String,reducedMotion:Boolean=false,content:@Composable ()->Unit){
 val flip=remember(cardId){Animatable(if(reducedMotion)0f else 90f)}
 LaunchedEffect(cardId,reducedMotion){
  if(reducedMotion)flip.snapTo(0f) else flip.animateTo(0f,animationSpec=tween(durationMillis=600))
 }
 AnimatedVisibility(visible=true,enter=if(reducedMotion)EnterTransition.None else fadeIn(animationSpec=tween(450))+scaleIn(initialScale=0.97f,animationSpec=tween(450))){
  Box(Modifier.graphicsLayer(rotationY=flip.value,alpha=1f-(flip.value/90f)*0.6f,cameraDistance=800f)){content()}
 }
}

// Punkt 129: tytuł panelu jako nagłówek TalkBack (nawigacja po nagłówkach
// wcześniej działała tylko w Plans/Ad; GameScreen miał 0 heading()).
@Composable internal fun PanelTitle(text:String){
 Text(text,color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp,modifier=Modifier.semantics{heading()})
}

// Animacja zwycięstwa: pulsujące trofeum i wjazd podsumowania finału.
@Composable private fun VictoryCelebration(state:GameState,language:AppLanguage,reducedMotion:Boolean=false){
 val strings=GameStringsCatalog.of(language) // punkt 69
 // Punkt 124 (audyt): reduced-motion = bez pulsowania i bez animacji wejścia.
 val pulse=if(reducedMotion)1f else {
  val transition=rememberInfiniteTransition(label="victory")
  val animated by transition.animateFloat(
   initialValue=1f,targetValue=1.10f,
   animationSpec=infiniteRepeatable(animation=tween(1100,easing=LinearEasing),repeatMode=RepeatMode.Reverse),
   label="victory-pulse"
  )
  animated
 }
 AnimatedVisibility(visible=state.finished,enter=if(reducedMotion)EnterTransition.None else fadeIn(animationSpec=tween(400))+slideInVertically(animationSpec=tween(400)){it/3}){
  Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(10.dp),modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T107]+(state.winnerPlayer?.let{state.players[it].name}?: strings[PanelText.T047]);liveRegion=LiveRegionMode.Polite}){
   Surface(shape=CircleShape,color=GameTheme.panelRaised,border=BorderStroke(1.5.dp,GameTheme.gold),shadowElevation=PrestigeDesign.ELEVATION_RAISED_DP.dp,modifier=Modifier.size(96.dp)){
    Box(contentAlignment=Alignment.Center){
     Text("🏆",fontSize=44.sp,modifier=Modifier.graphicsLayer(scaleX=pulse,scaleY=pulse).clearAndSetSemantics{})
    }
   }
   PrestigeOrnament()
   Text(strings[PanelText.T108],color=Gold,fontSize=GameTheme.captionSize,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_OVERLINE_SP.sp)
  }
 }
}

@Composable private fun TherapyBridgePanel(language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val english=language==AppLanguage.EN // punkt 124
 var session by remember{mutableStateOf(TherapySession())}
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T109]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T112]+session.completed,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   TherapyDeck.values().forEach{d->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=session.deck==d,onClick={session=session.switchDeck(d)},label={Text(d.icon+" "+DomainTranslations124.therapyDeckTitle(d,english),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}
   Text(session.deck.icon+" "+DomainTranslations124.therapyDeckTitle(session.deck,english)+strings[PanelText.T113]+session.positionLabel,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   Text(DomainTranslations124.therapyCard(session,english),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T114]+DomainTranslations124.therapyCard(session,english)})
   Button(onClick={session=session.complete()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T115])}
   OutlinedButton(onClick={session=session.skip()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T116])}
  }
 }
}

@Composable private fun NeverPanel(playerNames:List<String>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val english=language==AppLanguage.EN // punkt 124
 var session by remember{mutableStateOf(NeverSession())}
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T117]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T118]+session.discoveries+strings[PanelText.T119]+session.rounds,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(DomainTranslations124.neverCard(session,english),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T120]+DomainTranslations124.neverCard(session,english)})
   playerNames.forEachIndexed{i,name->
    Text(name+": "+when(session.answers[i]){true->strings[PanelText.T121];false->strings[PanelText.T122];null->strings[PanelText.T123]},color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
     Button(onClick={session=session.answer(i,true)},enabled=session.answers[i]==null,modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(strings[PanelText.T124])}
     OutlinedButton(onClick={session=session.answer(i,false)},enabled=session.answers[i]==null,modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(strings[PanelText.T125])}
    }
   }
   Button(onClick={session=session.next()},enabled=session.bothAnswered,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T126])}
   OutlinedButton(onClick={session=session.skip()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T127])}
  }
 }
}

@Composable private fun RoyalTruthPanel(playerNames:List<String>,language:AppLanguage,initial:RoyalSession?,onSessionChange:(RoyalSession)->Unit){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var session by remember{mutableStateOf(initial ?: RoyalSession())}
 LaunchedEffect(session){onSessionChange(session)}
 val english=language==AppLanguage.EN
 var show by remember{mutableStateOf(false)}
 var drawSeed by remember{mutableIntStateOf(0)}
 var lastRoll by remember{mutableStateOf<Int?>(null)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T128]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(playerNames[0]+": "+session.scores[0]+strings[PanelText.T129]+playerNames[1]+": "+session.scores[1]+strings[PanelText.T130]+if(session.seriesLeft>0)strings[PanelText.T131]+session.seriesLeft else "",color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(strings[PanelText.T132]+playerNames[session.currentPlayer],color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
   session.taskType?.let{type->CardTranslations.royal(type,session.taskIndex,english).replace("{target}",playerNames[session.targetPlayer])}?.let{task->
    Text((if(session.taskType==RoyalTaskType.TRUTH)(if(english)"💬 Truth" else strings[PanelText.T133]) else (if(english)"🎲 Dare" else strings[PanelText.T134]))+(if(session.takenOver)strings[PanelText.T135] else ""),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
    Text(task,color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T136]+task})
    session.verdict?.let{v->Text(strings[PanelText.T137]+if(v==PolygraphVerdict.TRUTH)strings[PanelText.T138] else strings[PanelText.T139],color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)}
    if(session.taskType==RoyalTaskType.TRUTH)OutlinedButton(onClick={session=session.runPolygraph(System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T140])}
    if(!session.takenOver)OutlinedButton(onClick={session=session.takeover()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T141])}
    Button(onClick={session=session.complete()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T058]+(if(session.takenOver)10 else 5)+strings[PanelText.T142])}
    OutlinedButton(onClick={session=session.fail()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T143])}
   }
   if(!session.hasTask){
    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
     Button(onClick={drawSeed++;session=session.draw(RoyalTaskType.TRUTH,drawSeed*7+session.rounds)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text((if(english)"💬 Truth" else strings[PanelText.T133]))}
     Button(onClick={drawSeed++;session=session.draw(RoyalTaskType.DARE,drawSeed*5+session.rounds)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text((if(english)"🎲 Dare" else strings[PanelText.T134]))}
    }
    OutlinedButton(onClick={val roll=(1..6).random();lastRoll=roll;session=session.diceSeries(roll)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T144]+(lastRoll?.let{strings[PanelText.T145]+it+(if(it==6)strings[PanelText.T146] else "")} ?: strings[PanelText.T147]))}
   }
  }
 }
}

@Composable private fun RoyalPartyPanel(language:AppLanguage,initial:RoyalPartySession?,onSessionChange:(RoyalPartySession?)->Unit){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var show by remember{mutableStateOf(false)}
 var names by remember{mutableStateOf(listOf(strings[PanelText.T148],strings[PanelText.T149],strings[PanelText.T150],strings[PanelText.T151]))}
 var rounds by remember{mutableIntStateOf(3)}
 var session by remember{mutableStateOf<RoyalPartySession?>(initial)}
 LaunchedEffect(session){onSessionChange(session)}
 val english=language==AppLanguage.EN
 var drawSeed by remember{mutableIntStateOf(0)}
 var lastRoll by remember{mutableStateOf<Int?>(null)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T152]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   val current=session
   if(current==null){
    Text(strings[PanelText.T153],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    names.forEachIndexed{index,name->
     OutlinedTextField(name,{value->names=names.toMutableList().also{it[index]=value.take(RoyalPartyRules.MAX_NAME_LENGTH)}},label={Text(strings[PanelText.T154]+(index+1))},modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T155]+(index+1)+strings[PanelText.T156]},singleLine=true)
    }
    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
     OutlinedButton(onClick={names=names+(strings[PanelText.T154]+(names.size+1))},enabled=names.size<RoyalPartyRules.MAX_PLAYERS,modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(strings[PanelText.T157])}
     OutlinedButton(onClick={names=names.dropLast(1)},enabled=names.size>RoyalPartyRules.MIN_PLAYERS,modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(strings[PanelText.T158])}
    }
    Text(strings[PanelText.T159],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
     listOf(1,3,5).forEach{option->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=rounds==option,onClick={rounds=option},label={Text(option.toString())})}
    }
    val error=RoyalPartyRules.namesError(names)
    error?.let{Text(it,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T160]+it})}
    Button(onClick={session=RoyalPartyRules.create(names,rounds)},enabled=error==null,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T161])}
   }else{
    current.names.forEachIndexed{index,name->
     Text((if(index==current.currentPlayer&&!current.finished)"▶ " else "")+name+": "+current.scores[index]+strings[PanelText.T130],color=if(index==current.currentPlayer&&!current.finished)Gold else Rose,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,fontWeight=if(index==current.currentPlayer)FontWeight.Bold else FontWeight.Normal,modifier=Modifier.semantics{contentDescription=name+" ma "+current.scores[index]+strings[PanelText.T162]+if(index==current.currentPlayer&&!current.finished)strings[PanelText.T163] else ""})
    }
    if(current.finished){
     val winners=current.winners().map{current.names[it]}
     Text(if(current.isDraw)strings[PanelText.T164]+winners.joinToString(", ") else strings[PanelText.T165]+winners.first(),color=Gold,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,fontWeight=FontWeight.Bold)
     current.ranking().forEachIndexed{place,index->Text((place+1).toString()+". "+current.names[index]+" — "+current.scores[index]+strings[PanelText.T130],color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)}
     Button(onClick={session=current.reset()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T166])}
     OutlinedButton(onClick={session=null},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T167])}
    }else{
     Text(strings[PanelText.T168]+current.currentRound+"/"+current.maxRounds+strings[PanelText.T169]+current.names[current.currentPlayer]+if(current.seriesLeft>0)strings[PanelText.T131]+current.seriesLeft else "",color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
     current.taskType?.let{type->CardTranslations.royal(type,current.taskIndex,english).replace("{target}",current.names[current.targetPlayer])}?.let{task->
      Text((if(current.taskType==RoyalTaskType.TRUTH)(if(english)"💬 Truth" else strings[PanelText.T133]) else (if(english)"🎲 Dare" else strings[PanelText.T134]))+(if(current.takenOver)strings[PanelText.T135] else ""),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
      Text(task,color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T170]+task})
      Text((if(english)"The person the task is about may skip or change it — no penalty." else strings[PanelText.T171]),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
      current.verdict?.let{v->Text(strings[PanelText.T137]+if(v==PolygraphVerdict.TRUTH)strings[PanelText.T138] else strings[PanelText.T139],color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)}
      if(current.taskType==RoyalTaskType.TRUTH)OutlinedButton(onClick={session=current.runPolygraph(System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T140])}
      if(!current.takenOver){
       val taker=(current.currentPlayer+1)%current.playerCount
       OutlinedButton(onClick={session=current.takeoverBy(taker)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T172]+current.names[taker]+strings[PanelText.T173])}
      }
      Button(onClick={session=current.complete()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T058]+(if(current.takenOver)10 else 5)+strings[PanelText.T142])}
      OutlinedButton(onClick={session=current.fail()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T143])}
      OutlinedButton(onClick={session=current.skip()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text((if(english)"Skip • no penalty" else strings[PanelText.T174]))}
     }
     if(!current.hasTask){
      Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
       Button(onClick={drawSeed++;session=current.draw(RoyalTaskType.TRUTH,drawSeed*7+current.turnsCompleted)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text((if(english)"💬 Truth" else strings[PanelText.T133]))}
       Button(onClick={drawSeed++;session=current.draw(RoyalTaskType.DARE,drawSeed*5+current.turnsCompleted)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text((if(english)"🎲 Dare" else strings[PanelText.T134]))}
      }
      OutlinedButton(onClick={val roll=(1..6).random();lastRoll=roll;session=current.diceSeries(roll)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T144]+(lastRoll?.let{strings[PanelText.T145]+it+(if(it==6)strings[PanelText.T146] else "")} ?: strings[PanelText.T147]))}
     }
     OutlinedButton(onClick={session=null},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T175])}
    }
   }
  }
 }
}

@Composable private fun ChemiaPanel(playerNames:List<String>,language:AppLanguage,initial:ChemiaSession?,onSessionChange:(ChemiaSession)->Unit){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var session by remember{mutableStateOf(initial ?: ChemiaSession())}
 LaunchedEffect(session){onSessionChange(session)}
 val english=language==AppLanguage.EN
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T176]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text("🔥 HEAT: "+session.heat+"% ("+CardTranslations.chemiaHeatLabel(session.heat,english)+") • CHAIN x"+session.chain+strings[PanelText.T177]+session.rounds,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   PrestigeProgress(progress={session.heat/100f},modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T178]+session.heat+strings[PanelText.T179]})
   if(session.finished){
    PanelTitle(strings[PanelText.T180])
    Button(onClick={session=session.reset()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T181])}
   }else{
    Text(strings[PanelText.T051]+playerNames[session.currentPlayer],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
    val chemiaCard=CardTranslations.chemia(session.cardIndex,english)
    Text(chemiaCard,color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T182]+chemiaCard})
    Text((if(english)"Every task can be skipped or changed — consent always beats HEAT." else strings[PanelText.T183]),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    Button(onClick={session=session.done()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text((if(english)"Done (+HEAT, chain grows)" else strings[PanelText.T184]))}
    OutlinedButton(onClick={session=session.more()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text((if(english)"More (+20 HEAT)" else strings[PanelText.T185]))}
    OutlinedButton(onClick={session=session.skip()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text((if(english)"Skip • chain back to x1" else strings[PanelText.T186]))}
   }
  }
 }
}

@Composable private fun LibraryPanel(language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var session by remember{mutableStateOf(LibrarySession())}
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T187]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T188],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Intensity.values().forEach{level->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=session.maxIntensity==level,onClick={session=session.withIntensity(level)},label={Text(DomainTranslations124.intensityLabel(level,language==AppLanguage.EN),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(10,20,30,60).forEach{m->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=session.maxMinutes==m,onClick={session=session.withMinutes(m)},label={Text(strings[PanelText.T578]+m+" min",fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   Text(strings[PanelText.T189]+GameLibrary.games.size+strings[PanelText.T190]+session.available.size+strings[PanelText.T191]+session.draws,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   session.current?.let{g->
    Text(DomainTranslations124.libraryTitle(g,language==AppLanguage.EN),color=Gold,fontSize=18.sp,fontWeight=FontWeight.Bold,modifier=Modifier.semantics{contentDescription=strings[PanelText.T192]+DomainTranslations124.libraryTitle(g,language==AppLanguage.EN)})
    Text(DomainTranslations124.libraryDescription(g,language==AppLanguage.EN),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SP.sp)
    Text(DomainTranslations124.intensityLabel(g.intensity,language==AppLanguage.EN)+" • "+(if(language==AppLanguage.EN)"approx. " else "ok. ")+g.minutes+" min • "+DomainTranslations124.mechanicLabel(g.mechanic,language==AppLanguage.EN),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    OutlinedButton(onClick={session=session.toggleFavorite(g.id)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(if(g.id in session.favoriteIds)strings[PanelText.T193] else strings[PanelText.T194])}
   }
   Button(onClick={session=session.draw(System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=session.available.isNotEmpty()){Text(strings[PanelText.T195])}
   if(session.favorites.isNotEmpty())Text(strings[PanelText.T196]+session.favorites.joinToString(", "){DomainTranslations124.libraryTitle(it,language==AppLanguage.EN)},color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
  }
 }
}

@Composable private fun TalkFlirtDarePanel(playerNames:List<String>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val english=language==AppLanguage.EN // punkt 124
 var session by remember{mutableStateOf(TalkFlirtDareSession())}
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T197]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){TalkDeck.values().forEach{d->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=session.deck==d,onClick={session=session.chooseDeck(d)},label={Text(DomainTranslations124.talkDeckLabel(d,english),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   Text(strings[PanelText.T198]+playerNames[session.currentPlayer]+strings[PanelText.T199]+session.done+strings[PanelText.T200]+session.skipped,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   Text(DomainTranslations124.talkCard(session,english),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T201]+DomainTranslations124.talkCard(session,english)})
   Text(strings[PanelText.T202]+session.listeningSeconds+strings[PanelText.T203],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Button(onClick={session=session.complete()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T204])}
   OutlinedButton(onClick={session=session.skip()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T127])}
  }
 }
}

@Composable private fun DicePanel(playerNames:List<String>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val english=language==AppLanguage.EN // punkt 124
 var session by remember{mutableStateOf(DiceSession())}
 var show by remember{mutableStateOf(false)}
 val week=java.util.Calendar.getInstance().get(java.util.Calendar.WEEK_OF_YEAR)
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T205]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T051]+playerNames[session.currentPlayer]+strings[PanelText.T206]+session.accepted,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   session.combo?.let{c->
    Text(DomainTranslations124.diceComboText(c,english),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T207]+DomainTranslations124.diceComboText(c,english)})
    Text(strings[PanelText.T208]+session.vetoesLeft+strings[PanelText.T209],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    Button(onClick={session=session.accept()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T210])}
    OutlinedButton(onClick={session=session.veto(System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=session.canVeto){Text(strings[PanelText.T211])}
    OutlinedButton(onClick={session=session.skip()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T212])}
   } ?: Button(onClick={session=session.roll(System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T213])}
   Text(strings[PanelText.T214]+week+"): "+DomainTranslations124.diceDateIdea(week,english),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
  }
 }
}

@Composable private fun VelvetPanel(playerNames:List<String>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 val english=language==AppLanguage.EN // punkt 124
 var session by remember{mutableStateOf(VelvetSession())}
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T215]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T216]+VelvetLattice.NODES_TO_WIN+strings[PanelText.T217]+session.nodes+strings[PanelText.T218]+session.tokens+strings[PanelText.T219]+session.dropsLeft,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   PrestigeProgress(progress={session.nodes.toFloat()/VelvetLattice.NODES_TO_WIN},modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T220]+session.nodes+" z "+VelvetLattice.NODES_TO_WIN+strings[PanelText.T221]})
   if(session.won){
    PanelTitle(strings[PanelText.T222])
    Button(onClick={session=session.reset()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T181])}
   }else{
    Text(strings[PanelText.T223]+playerNames[session.currentPlayer],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
    Text(DomainTranslations124.velvetCard(session,english),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T224]+DomainTranslations124.velvetCard(session,english)})
    Text(strings[PanelText.T225],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    Button(onClick={session=session.agree()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=session.tokens>=1){Text(strings[PanelText.T226])}
    OutlinedButton(onClick={session=session.refuse()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T227])}
    OutlinedButton(onClick={session=session.drop(System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!session.finished){Text(strings[PanelText.T228])}
    if(session.finished)Button(onClick={session=session.reset()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T229])}
   }
  }
 }
}

@Composable private fun OnlinePanel(language:AppLanguage,entitlements:Entitlements,onLocked:(GateResult.Locked)->Unit,onlineToken:String,onTokenChange:(String)->Unit,
 serverUrl:String,onServerUrlChange:(String)->Unit,fallbackUrl:String,onFallbackUrlChange:(String)->Unit,
 roomCode:String,onRoomCodeChange:(String)->Unit){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var show by remember{mutableStateOf(false)}
 var ageVerified by remember{mutableStateOf(false)}
 var cameraConsent by remember{mutableStateOf(false)}
 var groupConsent by remember{mutableStateOf(false)}
 var randomConsent by remember{mutableStateOf(false)}
 var audience by remember{mutableStateOf(OnlineAudience.COUPLE)}
 var partnerKind by remember{mutableStateOf(PartnerKind.KNOWN_INVITE)}
 var selectedGameId by remember{mutableStateOf(OnlineGameRegistry.games.first().id)}
 // Punkt 135: filtr kolejki (płeć/preferencja) i docelowa liczba graczy
 // (para 2, grupa 3-8) — te same wartości idą do QUEUE_JOIN/ROOM_JOIN.
 var gender135 by remember{mutableStateOf(PlayerGender.UNSPECIFIED)}
 var genderPreference135 by remember{mutableStateOf(GenderPreference.ANY)}
 var desiredPlayers135 by remember{mutableStateOf(4)}
 val effectiveDesired135=if(audience==OnlineAudience.COUPLE)2 else desiredPlayers135
 val request=OnlineSessionRequest(selectedGameId,OnlinePlayer("ja",gender=gender135,ageVerified18=ageVerified),audience=audience,partnerKind=partnerKind,inviteCode=if(partnerKind==PartnerKind.KNOWN_INVITE)roomCode else "",genderPreference=genderPreference135,desiredPlayers=effectiveDesired135,cameraEnabled=cameraConsent,consent=OnlineConsent(ageVerified,camera=cameraConsent,group=groupConsent,randomMatch=randomConsent))
 val blockers=OnlineRules.validate(request)
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T230]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T231],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   OnlineGameRegistry.games.forEach{g->ChoiceRow(DomainTranslations124.onlineTitle(g,language==AppLanguage.EN)+" • "+g.minPlayers+"–"+g.maxPlayers+strings[PanelText.T232],selectedGameId==g.id){selectedGameId=g.id}}
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=audience==OnlineAudience.COUPLE,onClick={audience=OnlineAudience.COUPLE;desiredPlayers135=4},label={Text(strings[PanelText.T233],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)});FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=audience==OnlineAudience.GROUP_SWINGERS,onClick={val gate=entitlements.check(Feature.ONLINE_GROUPS,System.currentTimeMillis());if(gate is GateResult.Locked)onLocked(gate) else audience=OnlineAudience.GROUP_SWINGERS},label={Text(strings[PanelText.T234],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=partnerKind==PartnerKind.KNOWN_INVITE,onClick={partnerKind=PartnerKind.KNOWN_INVITE},label={Text(strings[PanelText.T235],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)});FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=partnerKind==PartnerKind.RANDOM,onClick={partnerKind=PartnerKind.RANDOM},label={Text(strings[PanelText.T236],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}
   if(partnerKind==PartnerKind.KNOWN_INVITE&&roomCode.isNotBlank())Text(strings[PanelText.T237]+roomCode,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   // Punkt 135: płeć, preferencja i liczba graczy (chipy Prestige, 48dp).
   Text(strings[PanelText.T616],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(PlayerGender.FEMALE to PanelText.T617,PlayerGender.MALE to PanelText.T618,PlayerGender.NON_BINARY to PanelText.T619,PlayerGender.UNSPECIFIED to PanelText.T620).forEach{(g,key)->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=gender135==g,onClick={gender135=g},label={Text(strings[key],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   Text(strings[PanelText.T621],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(GenderPreference.ANY to PanelText.T622,GenderPreference.OPPOSITE_GENDER to PanelText.T623,GenderPreference.SAME_GENDER to PanelText.T624).forEach{(pref,key)->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=genderPreference135==pref,onClick={genderPreference135=pref},label={Text(strings[key],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   Text(strings[PanelText.T625]+effectiveDesired135,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   if(audience==OnlineAudience.GROUP_SWINGERS)Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){(3..8).forEach{n->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=desiredPlayers135==n,onClick={desiredPlayers135=n},label={Text(n.toString(),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T238],color=Ivory,modifier=Modifier.weight(1f));Switch(checked=ageVerified,onCheckedChange={ageVerified=it},modifier=Modifier.semantics{contentDescription=strings[PanelText.T239]})}
   Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T240],color=Ivory,modifier=Modifier.weight(1f));Switch(checked=cameraConsent,onCheckedChange={want->if(want){val gate=entitlements.check(Feature.ONLINE_CAMERA,System.currentTimeMillis());if(gate is GateResult.Locked)onLocked(gate) else cameraConsent=true}else cameraConsent=false},modifier=Modifier.semantics{contentDescription=strings[PanelText.T241]})}
   Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T242],color=Ivory,modifier=Modifier.weight(1f));Switch(checked=groupConsent,onCheckedChange={groupConsent=it},modifier=Modifier.semantics{contentDescription=strings[PanelText.T243]})}
   Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T244],color=Ivory,modifier=Modifier.weight(1f));Switch(checked=randomConsent,onCheckedChange={randomConsent=it},modifier=Modifier.semantics{contentDescription=strings[PanelText.T244]})}
   if(blockers.isEmpty())Text(strings[PanelText.T245],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   else Text(strings[PanelText.T246]+blockers.joinToString(", "){it.name},color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   OnlineConnectionSection(strings,entitlements,onLocked,onlineToken,onTokenChange,
    serverUrl,onServerUrlChange,fallbackUrl,onFallbackUrlChange,roomCode,onRoomCodeChange,
    QueueRequest135(selectedGameId,audience,gender135,genderPreference135,randomConsent,groupConsent,effectiveDesired135),
    partnerKind)
  }
 }
}

// Punkt 80: prawdziwe połączenie z serwerem (WebSocket). Domyślnie pusty
// adres = offline bez zmian; adres i kod pokoju zapisywane lokalnie,
// token sesji tylko w pamięci.
@Composable private fun OnlineConnectionSection(strings:GameStrings,entitlements:Entitlements,onLocked:(GateResult.Locked)->Unit,onlineToken:String,onTokenChange:(String)->Unit,
 serverUrl:String,onServerUrlChange:(String)->Unit,fallbackUrl:String,onFallbackUrlChange:(String)->Unit,
 roomCode:String,onRoomCodeChange:(String)->Unit,queueRequest:QueueRequest135,partnerKind:PartnerKind){
 val context=LocalContext.current
 val prefs=remember{context.getSharedPreferences("gra_dla_par_v1",android.content.Context.MODE_PRIVATE)}
 // Punkt 135: adresy i kod pokoju hoistowane do GameScreen (konto/billing).
 val token=onlineToken // punkt 97: wspólny z CÉLESTE, tylko w pamięci
 var status by remember{mutableStateOf("-")}
 var lastMessage by remember{mutableStateOf("-")}
 // Punkt 135: stan kolejki losowej i blokady.
 var queueState135 by remember{mutableStateOf<QueueState135>(QueueState135.Idle)}
 var blockTarget135 by remember{mutableStateOf("")}
 // Punkt 138: lista wyłącznie własnych blokad (BLOCK_LIST/UNBLOCK).
 var blockedIds138 by remember{mutableStateOf<List<String>>(emptyList())}
 var blockListLoaded138 by remember{mutableStateOf(false)}
 var inviteStatus135 by remember{mutableStateOf<String?>(null)}
 var client by remember{mutableStateOf<OnlineSocketClient?>(null)}
 var stateVersion by remember{mutableStateOf(0L)}
 var cameraOn by remember{mutableStateOf(false)}
 val scope=rememberCoroutineScope()
 // Punkt 122: stan rozmowy wideo WebRTC. Media startują dopiero przy
 // zgodzie obu stron, uprawnieniach systemowych, znanym partnerze
 // i konfiguracji ICE z RTC_CONFIG (RtcNegotiation.canStartMedia).
 var selfId by remember{mutableStateOf<String?>(null)}
 var peerId by remember{mutableStateOf<String?>(null)}
 var peerConsent by remember{mutableStateOf(false)}
 var iceServers by remember{mutableStateOf<List<IceServerSpec>?>(null)}
 var permissionsGranted by remember{mutableStateOf(
  context.checkSelfPermission(android.Manifest.permission.CAMERA)==android.content.pm.PackageManager.PERMISSION_GRANTED &&
  context.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)==android.content.pm.PackageManager.PERMISSION_GRANTED)}
 var callPhase by remember{mutableStateOf(RtcCallPhase.IDLE)}
 var microphoneOn by remember{mutableStateOf(true)}
 var cameraPaused by remember{mutableStateOf(false)}
 val eglBase=remember{org.webrtc.EglBase.create()}
 var rtcClient by remember{mutableStateOf<WebRtcCallClient?>(null)}
 var localRenderer by remember{mutableStateOf<org.webrtc.SurfaceViewRenderer?>(null)}
 var remoteRenderer by remember{mutableStateOf<org.webrtc.SurfaceViewRenderer?>(null)}
 // Oferta/odpowiedź/ICE, które przyszły zanim silnik wystartował
 // (np. przed odpowiedzią RTC_CONFIG) — stosowane po starcie.
 val pendingOffer=remember{mutableStateOf<String?>(null)}
 val pendingAnswer=remember{mutableStateOf<String?>(null)}
 val pendingIce=remember{mutableStateListOf<Triple<String,String?,Int>>()}
 fun config()=OnlineClientConfig(serverUrl.trim(),token.trim(),roomCode.trim(),fallbackUrl.trim(),queueRequest.gameId,queueRequest.desiredPlayers)
 fun savePrefs(){prefs.edit().putString("online_server_url",serverUrl.trim()).putString("online_fallback_url",fallbackUrl.trim()).putString("online_room_code",roomCode.trim()).apply()}
 fun stopCall(phase:RtcCallPhase){
  rtcClient?.stop();pendingOffer.value=null;pendingAnswer.value=null;pendingIce.clear()
  microphoneOn=true;cameraPaused=false;callPhase=phase
 }
 fun maybeStartCall(){
  val socket=client?:return
  val peer=peerId?:return
  val ice=iceServers?:return
  val local=localRenderer?:return
  val remote=remoteRenderer?:return
  if(!RtcNegotiation.canStartMedia(cameraOn,peerConsent,permissionsGranted,true,true))return
  val existing=rtcClient
  if(existing!=null&&existing.isStarted)return
  val rtc=existing?:WebRtcCallClient(context,eglBase,object:WebRtcCallClient.Signaling{
   override fun sendOffer(sdp:String){peerId?.let{client?.sendRtcSdp(OnlineMessageType.RTC_OFFER,it,sdp)}}
   override fun sendAnswer(sdp:String){peerId?.let{client?.sendRtcSdp(OnlineMessageType.RTC_ANSWER,it,sdp)}}
   override fun sendIceCandidate(candidate:String,sdpMid:String?,sdpMLineIndex:Int){peerId?.let{client?.sendRtcIce(it,candidate,sdpMid,sdpMLineIndex)}}
  },{phase->callPhase=phase},{code->status="webrtc:"+code}).also{rtcClient=it}
  rtc.start(ice,RtcNegotiation.isInitiator(selfId,peer),RtcNegotiation.isPolite(selfId,peer),local,remote)
  // Zastosuj sygnalizację, która przyszła przed startem silnika.
  pendingOffer.value?.let{sdp->pendingOffer.value=null;rtc.handleRemoteOffer(sdp,cameraOn,peerConsent)}
  pendingAnswer.value?.let{sdp->pendingAnswer.value=null;rtc.handleRemoteAnswer(sdp)}
  pendingIce.forEach{(candidate,mid,index)->rtc.handleRemoteIceCandidate(candidate,mid,index)}
  pendingIce.clear()
 }
 val permissionLauncher=rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){result->
  permissionsGranted=result.values.all{it}
  if(permissionsGranted)maybeStartCall()
  else{
   // Bez uprawnień systemowych rozmowa nie startuje; cofamy też zgodę
   // w pokoju, żeby partner nie czekał na media, których nie będzie.
   cameraOn=false;client?.sendCameraConsent(false);stopCall(RtcCallPhase.FAILED)
   status=strings[PanelText.T573]
  }
 }
 fun handleOnlineMessage(msg:OnlineMessage){
  // Punkt 122: podgląd wiadomości bez wartości pól — SDP i poświadczenia
  // TURN z RTC_CONFIG nie mogą trafiać na ekran/logi UI.
  lastMessage=msg.type.name+" ["+msg.fields.keys.sorted().joinToString(",")+"]"
  AuthoritativeState.fromFields(msg.fields)?.let{stateVersion=it.version}
  // Punkt 135: kolejka/dopasowanie/blokada. Po MATCH_FOUND pokój staje
  // się bieżący (pole kodu + zapis), partner znany, a klient potwierdza
  // ROOM_JOIN (snapshot) — serwer już dopisał obu do pokoju.
  QueueClient135.stateFromMessage(msg)?.let{queueState->
   queueState135=queueState
   if(queueState is QueueState135.Matched){
    val match=queueState.match
    onRoomCodeChange(match.room)
    prefs.edit().putString("online_room_code",match.room).apply()
    match.playerId?.let{selfId=it}
    match.partnerId?.let{peerId=it;blockTarget135=it}
    client?.sendRoomJoin(match.room,
     match.gameId.ifBlank{queueRequest.gameId},
     (match.maxPlayers?:queueRequest.desiredPlayers).coerceIn(2,8))
   }
   if(queueState is QueueState135.Blocked){
    if(peerId==queueState.playerId){peerId=null;peerConsent=false}
    blockedIds138=queueState.blockedIds;blockListLoaded138=true
   }
   if(queueState is QueueState135.Unblocked){
    blockedIds138=queueState.blockedIds;blockListLoaded138=true
   }
   if(queueState is QueueState135.BlockList){
    blockedIds138=queueState.blockedIds;blockListLoaded138=true
   }
  }
  when(msg.type){
   OnlineMessageType.ROOM_JOIN->msg.fields["player"]?.let{selfId=it}
   OnlineMessageType.CAMERA_CONSENT->{
    val player=msg.fields["player"];val granted=msg.fields["granted"]=="1"
    if(player!=null&&player!=selfId){
     peerId=player;peerConsent=granted
     if(granted)maybeStartCall()
     else if(rtcClient?.isStarted==true)stopCall(if(cameraOn)RtcCallPhase.WAITING_PEER else RtcCallPhase.IDLE)
    }
   }
   OnlineMessageType.RTC_CONFIG->{
    iceServers=IceConfig.fromFields(msg.fields).servers;maybeStartCall()
   }
   OnlineMessageType.RTC_OFFER->{
    msg.senderId?.let{peerId=it;peerConsent=true}
    val sdp=msg.fields["sdp"]?:return
    val rtc=rtcClient
    if(rtc!=null&&rtc.isStarted)rtc.handleRemoteOffer(sdp,cameraOn,peerConsent)
    else{pendingOffer.value=sdp;maybeStartCall()}
   }
   OnlineMessageType.RTC_ANSWER->{
    val sdp=msg.fields["sdp"]?:return
    val rtc=rtcClient
    if(rtc!=null&&rtc.isStarted)rtc.handleRemoteAnswer(sdp) else pendingAnswer.value=sdp
   }
   OnlineMessageType.RTC_ICE->{
    val candidate=msg.fields["candidate"]?:return
    val mid=msg.fields["sdpMid"];val index=msg.fields["sdpMLineIndex"]?.toIntOrNull()?:0
    val rtc=rtcClient
    if(rtc!=null&&rtc.isStarted)rtc.handleRemoteIceCandidate(candidate,mid,index)
    else pendingIce.add(Triple(candidate,mid,index))
   }
   OnlineMessageType.ERROR->{
    if(msg.fields["code"]=="RTC_NO_CONSENT"&&rtcClient?.isStarted==true)
     stopCall(if(cameraOn)RtcCallPhase.WAITING_PEER else RtcCallPhase.IDLE)
   }
   else->Unit
  }
 }
 // Klient socketu tworzony raz na połączenie; handler zawsze aktualny.
 val messageHandler=remember{mutableStateOf<(OnlineMessage)->Unit>({})}
 messageHandler.value={msg->handleOnlineMessage(msg)}
 DisposableEffect(Unit){onDispose{
  rtcClient?.releaseFactory();rtcClient=null
  client?.sendCameraConsent(false);client?.close()
  eglBase.release()
 }}
 Text(strings[PanelText.T478],color=Gold,fontWeight=FontWeight.Bold)
 Text(strings[PanelText.T479],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
 OutlinedTextField(serverUrl,{onServerUrlChange(it.take(200))},label={Text(strings[PanelText.T480])},modifier=Modifier.fillMaxWidth(),singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Uri))
 OutlinedTextField(fallbackUrl,{onFallbackUrlChange(it.take(200))},label={Text(strings[PanelText.T490])},modifier=Modifier.fillMaxWidth(),singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Uri))
 OutlinedTextField(token,{onTokenChange(it.take(500))},label={Text(strings[PanelText.T481])},modifier=Modifier.fillMaxWidth(),singleLine=true,visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Password)) // punkt 129: token niewidoczny
 OutlinedTextField(roomCode,{onRoomCodeChange(it.take(64))},label={Text(strings[PanelText.T482])},modifier=Modifier.fillMaxWidth(),singleLine=true)
 OutlinedButton(onClick={savePrefs();val c=OnlineSocketClient(config(),{},{status=it});scope.launch{val result=withContext(Dispatchers.IO){c.checkHealth()};status=result?:strings[PanelText.T489]}},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=serverUrl.isNotBlank()||fallbackUrl.isNotBlank()){Text(strings[PanelText.T483])}
 Button(onClick={val gate=entitlements.check(Feature.ONLINE_PRIVATE_ROOM,System.currentTimeMillis());if(gate is GateResult.Locked)onLocked(gate) else{savePrefs();stopCall(RtcCallPhase.IDLE);cameraOn=false;peerConsent=false;peerId=null;selfId=null;iceServers=null;client?.close();val c=OnlineSocketClient(config(),{msg->messageHandler.value(msg)},{st->status=st});client=c;c.connect()}},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=config().validate()==null){Text(strings[PanelText.T484])}
 // Punkt 135: kolejka losowa (QUEUE_JOIN/LEAVE/MATCH_FOUND), blokada
 // i pokój zaproszenia grupy. Punkt 138: UNBLOCK + lista własnych blokad.
 Text(strings[PanelText.T614],color=Gold,fontWeight=FontWeight.Bold)
 Text(strings[PanelText.T615],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
 OutlinedButton(onClick={val gate=entitlements.check(Feature.ONLINE_PRIVATE_ROOM,System.currentTimeMillis());if(gate is GateResult.Locked)onLocked(gate) else{savePrefs();stopCall(RtcCallPhase.IDLE);cameraOn=false;peerConsent=false;peerId=null;selfId=null;iceServers=null;queueState135=QueueState135.Idle;client?.close();val c=OnlineSocketClient(config(),{msg->messageHandler.value(msg)},{st->status=st});client=c;c.connect(joinRoomInitially=false)}},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=QueueClient135.validateQueueConnection(config())==null){Text(strings[PanelText.T626])}
 Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
  Button(onClick={
   val c=client
   if(c==null)queueState135=QueueState135.Failed("NOT_CONNECTED")
   else if(!queueRequest.consentRandom)queueState135=QueueState135.Failed("CONSENT_RANDOM_LOCAL")
   else if(queueRequest.audience==OnlineAudience.GROUP_SWINGERS&&!queueRequest.consentGroup)queueState135=QueueState135.Failed("CONSENT_GROUP_LOCAL")
   else if(!c.sendQueueJoin(queueRequest))queueState135=QueueState135.Failed("VALIDATION")
  },modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=client!=null&&queueState135 !is QueueState135.Waiting){Text(strings[PanelText.T627],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
  OutlinedButton(onClick={client?.sendQueueLeave()},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=client!=null&&queueState135 is QueueState135.Waiting){Text(strings[PanelText.T628],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
 }
 Text(when(val qs=queueState135){
  QueueState135.Idle->strings[PanelText.T657]+roomCode
  is QueueState135.Waiting->strings[PanelText.T629]+(qs.queueSize?.let{" "+strings[PanelText.T630]+it}?:"")
  is QueueState135.Matched->strings[PanelText.T631]+qs.match.room+" • "+strings[PanelText.T632]+(qs.match.partnerId?:"-")+" • "+strings[PanelText.T633]+(qs.match.players?:"-")+"/"+(qs.match.maxPlayers?:"-")
  QueueState135.Left->strings[PanelText.T634]
  is QueueState135.Blocked->strings[PanelText.T647]+qs.playerId
  is QueueState135.Unblocked->if(qs.wasBlocked)strings[PanelText.T668]+qs.playerId else strings[PanelText.T673]+qs.playerId
  is QueueState135.BlockList->strings[PanelText.T675]+" "+strings[PanelText.T674]+qs.blockedIds.size
  is QueueState135.Failed->when(qs.code){
   "NOT_CONNECTED"->strings[PanelText.T635]
   "CONSENT_RANDOM_LOCAL","CONSENT_REQUIRED"->if(qs.code=="CONSENT_REQUIRED")strings[PanelText.T639] else strings[PanelText.T636]
   "CONSENT_GROUP_LOCAL"->strings[PanelText.T637]
   "AGE_NOT_VERIFIED"->strings[PanelText.T638]
   "QUEUE_FULL"->strings[PanelText.T640]
   "CONFLICT"->strings[PanelText.T641]
   "VALIDATION"->strings[PanelText.T642]
   else->strings[PanelText.T643]+qs.code
  }
 },color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold,modifier=Modifier.semantics{liveRegion=LiveRegionMode.Polite})
 OutlinedTextField(blockTarget135,{blockTarget135=it.take(64)},label={Text(strings[PanelText.T645])},modifier=Modifier.fillMaxWidth(),singleLine=true)
 Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
  OutlinedButton(onClick={val target=peerId;if(target==null||client?.sendBlock(target,selfId)!=true)queueState135=QueueState135.Failed("BAD_PLAYER_ID")},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=client!=null&&peerId!=null){Text(strings[PanelText.T644],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
  OutlinedButton(onClick={if(client?.sendBlock(blockTarget135.trim(),selfId)!=true)queueState135=QueueState135.Failed("BAD_PLAYER_ID")},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=client!=null&&blockTarget135.isNotBlank()){Text(strings[PanelText.T646],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
 }
 Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
  OutlinedButton(onClick={if(client?.sendUnblock(blockTarget135.trim(),selfId)!=true)queueState135=QueueState135.Failed("BAD_PLAYER_ID")},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=client!=null&&blockTarget135.isNotBlank()){Text(strings[PanelText.T667],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
  OutlinedButton(onClick={client?.sendBlockList()},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=client!=null){Text(strings[PanelText.T671],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
 }
 if(queueState135 is QueueState135.Failed&&(queueState135 as QueueState135.Failed).code=="BAD_PLAYER_ID")Text(strings[PanelText.T649],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
 Text(strings[PanelText.T648],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
 // Punkt 138: moje blokady — każda z własnym przyciskiem odblokowania.
 if(blockListLoaded138){
  Text(strings[PanelText.T669]+" • "+strings[PanelText.T674]+blockedIds138.size,color=Gold,fontWeight=FontWeight.Bold)
  if(blockedIds138.isEmpty())Text(strings[PanelText.T670],color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
  blockedIds138.forEach{blockedId->
   Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp),modifier=Modifier.fillMaxWidth()){
    Text(blockedId,color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,modifier=Modifier.weight(1f))
    OutlinedButton(onClick={if(client?.sendUnblock(blockedId,selfId)!=true)queueState135=QueueState135.Failed("BAD_PLAYER_ID")},modifier=Modifier.heightIn(min=48.dp),enabled=client!=null){Text(strings[PanelText.T672],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
   }
  }
 }
 Text(strings[PanelText.T650],color=Gold,fontWeight=FontWeight.Bold)
 Text(strings[PanelText.T658],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
 Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
  OutlinedButton(onClick={val entropy=ByteArray(16);SecureRandom().nextBytes(entropy);val code=InviteRoom135.generate(entropy);onRoomCodeChange(code);prefs.edit().putString("online_room_code",code).apply();inviteStatus135=strings[PanelText.T657]+code},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(strings[PanelText.T651],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
  val clipboard135=androidx.compose.ui.platform.LocalClipboardManager.current
  OutlinedButton(onClick={clipboard135.setText(androidx.compose.ui.text.AnnotatedString(roomCode.trim()));inviteStatus135=strings[PanelText.T653]},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=roomCode.isNotBlank()){Text(strings[PanelText.T652],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
 }
 Button(onClick={
  val errors=QueueClient135.validateRoomJoin(roomCode.trim(),queueRequest.gameId,queueRequest.audience,queueRequest.desiredPlayers)
  when{
   errors.contains(QueueError135.BAD_ROOM_CODE)->inviteStatus135=strings[PanelText.T655]
   errors.contains(QueueError135.GAME_PLAYER_RANGE)||errors.contains(QueueError135.DESIRED_PLAYERS_OUT_OF_RANGE)->inviteStatus135=strings[PanelText.T656]
   client==null->inviteStatus135=strings[PanelText.T635]
   queueRequest.audience==OnlineAudience.GROUP_SWINGERS&&!queueRequest.consentGroup->inviteStatus135=strings[PanelText.T637]
   else->{savePrefs();client?.sendRoomJoin(roomCode.trim(),queueRequest.gameId,queueRequest.desiredPlayers);inviteStatus135=strings[PanelText.T657]+roomCode.trim()}
  }
 },modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=roomCode.isNotBlank()){Text(strings[PanelText.T654])}
 inviteStatus135?.let{Text(it,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold,modifier=Modifier.semantics{liveRegion=LiveRegionMode.Polite})}
 Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
  OutlinedButton(onClick={client?.sendMove(OnlineMove("move",stateVersion))},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=client!=null){Text(strings[PanelText.T485],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
  OutlinedButton(onClick={stopCall(RtcCallPhase.IDLE);cameraOn=false;peerConsent=false;peerId=null;selfId=null;iceServers=null;client?.close();client=null;status="-"},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=client!=null){Text(strings[PanelText.T486],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
 }
 Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T542],color=Ivory,modifier=Modifier.weight(1f));Switch(checked=cameraOn,onCheckedChange={want->
  if(want){
   val gate=entitlements.check(Feature.ONLINE_CAMERA,System.currentTimeMillis())
   if(gate is GateResult.Locked)onLocked(gate)
   else if(client==null)status=strings[PanelText.T576]
   else{
    cameraOn=true;callPhase=RtcCallPhase.WAITING_PEER
    client?.sendCameraConsent(true);client?.requestRtcConfig()
    // Uprawnienia systemowe dopiero po jawnej zgodzie w aplikacji.
    if(!permissionsGranted)permissionLauncher.launch(arrayOf(android.Manifest.permission.CAMERA,android.Manifest.permission.RECORD_AUDIO))
    else maybeStartCall()
   }
  }else{
   // Odwołanie zgody: media gasną natychmiast, serwer blokuje relay.
   cameraOn=false;client?.sendCameraConsent(false);stopCall(RtcCallPhase.IDLE)
  }
 },modifier=Modifier.semantics{contentDescription=strings[PanelText.T544]})}
 if(cameraOn)Text("● "+strings[PanelText.T543],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
 if(cameraOn)WebRtcCallPanel(strings,eglBase,callPhase,microphoneOn,cameraPaused,
  onRenderersReady={local,remote->localRenderer=local;remoteRenderer=remote;maybeStartCall()},
  onToggleMicrophone={microphoneOn=!microphoneOn;rtcClient?.setMicrophoneEnabled(microphoneOn)},
  onToggleCameraPause={cameraPaused=!cameraPaused;rtcClient?.setCameraEnabled(!cameraPaused)},
  onSwitchCamera={rtcClient?.switchCamera()},
  onEndCall={cameraOn=false;client?.sendCameraConsent(false);stopCall(RtcCallPhase.ENDED)})
 Text(strings[PanelText.T541]+stateVersion,color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
 Text(strings[PanelText.T487]+status,color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
 Text(strings[PanelText.T491]+status.removePrefix("connected:").removePrefix("node:"),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
 Text(strings[PanelText.T488]+lastMessage,color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
}

@Composable private fun GadgetPanel(language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var show by remember{mutableStateOf(false)}
 var session by remember{mutableStateOf(GadgetSession())}
 var maxIntensity by remember{mutableStateOf(50f)}
 var requested by remember{mutableStateOf(0f)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T248]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T249],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(strings[PanelText.T250]+maxIntensity.toInt()+"%",color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   Slider(value=maxIntensity,onValueChange={maxIntensity=it},valueRange=0f..100f,modifier=Modifier.semantics{contentDescription=strings[PanelText.T251];stateDescription=maxIntensity.toInt().toString()+"%"})
   Text(strings[PanelText.T252]+session.intensityPercent+strings[PanelText.T253]+requested.toInt()+"%)",color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_MEDIUM_SP.sp)
   Slider(value=requested,onValueChange={requested=it},valueRange=0f..100f,modifier=Modifier.semantics{contentDescription=strings[PanelText.T254];stateDescription=requested.toInt().toString()+"%"})
   Button(onClick={val now=System.currentTimeMillis();session=session.pair("gadget-demo","owner",now).grantConsent("owner",setOf("partner"),maxIntensity.toInt(),now+15*60*1000,now).setIntensity("partner",requested.toInt(),GadgetPattern.PULSE,now)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T255])}
   Button(onClick={session=session.stop("owner",System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text("⛔ STOP")}
   OutlinedButton(onClick={session=session.revokeConsent("owner",System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T256])}
   if(session.stopped)Text(strings[PanelText.T257],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
  }
 }
}

@Composable private fun DatingPanel(language:AppLanguage,entitlements:Entitlements,onlineToken:String,onLlmUsed:()->Unit,onModelReply:()->Unit){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var show by remember{mutableStateOf(false)}
 var goal by remember{mutableStateOf(DatingGoal.COFFEE)}
 var place by remember{mutableStateOf<IntimatePlace?>(null)}
 var radius by remember{mutableStateOf(10f)}
 // Punkt 91: CÉLESTE — concierge z modelem przez backend (POST /llm,
 // DatingBotLlmClient + token sesji, gdy serwer online skonfigurowany);
 // bez transportu/tokenu działa bot regułowy offline na urządzeniu.
 // Punkt 97: model tylko, gdy plan/bonus na to pozwala (Free=0 => offline
 // regułowo); adresy główny/zapasowy z ustawień online, token wspólny.
 val datingContext=LocalContext.current
 val datingPrefs=remember{datingContext.getSharedPreferences("gra_dla_par_v1",android.content.Context.MODE_PRIVATE)}
 val datingScope=rememberCoroutineScope()
 var celesteBusy by remember{mutableStateOf(false)}
 var history by remember{mutableStateOf(listOf(ConciergeTurn(ConciergeRole.CELESTE,strings[PanelText.T493])))}
 var draft by remember{mutableStateOf("")}
 var extracted by remember{mutableStateOf(ExtractedDatingProfile())}
 var source by remember{mutableStateOf(ConciergeSource.OFFLINE_RULES)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T492]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T258],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   history.forEach{turn->Text((if(turn.role==ConciergeRole.CELESTE)"◆ CÉLESTE: " else "• ")+turn.text,color=if(turn.role==ConciergeRole.CELESTE)Ivory else Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
   OutlinedTextField(draft,{draft=it.take(1000)},label={Text(strings[PanelText.T494])},modifier=Modifier.fillMaxWidth(),minLines=1)
   Button(onClick={
    if(draft.isNotBlank()&&!celesteBusy){
     val next=history+ConciergeTurn(ConciergeRole.USER,draft.trim());draft=""
     history=next;celesteBusy=true
     datingScope.launch{
      val reply=withContext(Dispatchers.IO){
       val transport=if(entitlements.canUseLlm())DatingBotLlmClient(
        datingPrefs.getString("online_server_url","")?:"",
        datingPrefs.getString("online_fallback_url","")?:"") else null
       CelesteConcierge(transport){onlineToken.takeIf{it.isNotBlank()}}
        .converse(next,language==AppLanguage.PL)
      }
      history=next+ConciergeTurn(ConciergeRole.CELESTE,reply.text)
      extracted=reply.profile;source=reply.source;celesteBusy=false
      if(reply.source==ConciergeSource.MODEL){onLlmUsed();onModelReply()}
      reply.profile.goal?.let{goal=it;if(it!=DatingGoal.INTIMATE_DATE)place=null}
      reply.profile.place?.let{place=it}
      reply.profile.radiusKm?.let{radius=it.toFloat()}
     }
    }
   },modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=!celesteBusy){Text(strings[PanelText.T495])}
   Text(if(source==ConciergeSource.MODEL)strings[PanelText.T497] else strings[PanelText.T496],color=GameTheme.textFaint,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
   if(extracted.goal!=null||extracted.expectations.isNotEmpty()){
    Text(strings[PanelText.T498]+strings[PanelText.T499]+(extracted.goal?.let{DomainTranslations124.datingGoalLabel(it,language==AppLanguage.EN)}?:"—")+" • "+strings[PanelText.T500]+(extracted.radiusKm?.toString()?:"—")+" km • "+strings[PanelText.T501]+extracted.expectations.joinToString(", ")+" • "+strings[PanelText.T502]+extracted.boundaries.joinToString(", "),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   }
   Text(strings[PanelText.T259]+DatingBot.photoPrompt(System.currentTimeMillis()),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){DatingGoal.values().forEach{g->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=goal==g,onClick={goal=g;if(g!=DatingGoal.INTIMATE_DATE)place=null},label={Text(DomainTranslations124.datingGoalLabel(g,language==AppLanguage.EN),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   if(goal==DatingGoal.INTIMATE_DATE){
    Text(strings[PanelText.T260],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
    IntimatePlace.values().forEach{p->ChoiceRow(DomainTranslations124.intimatePlaceLabel(p,language==AppLanguage.EN),place==p){place=p}}
    Text(strings[PanelText.T261],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   }
   Text(strings[PanelText.T262]+radius.toInt()+strings[PanelText.T263],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   Slider(value=radius,onValueChange={radius=it},valueRange=1f..100f,modifier=Modifier.semantics{contentDescription=strings[PanelText.T264];stateDescription=radius.toInt().toString()+strings[PanelText.T263]})
   Text(strings[PanelText.T503],color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
   Button(onClick={},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=false){Text(strings[PanelText.T265])}
  }
 }
}

@Composable private fun SafeChatPanel(language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var show by remember{mutableStateOf(false)}
 var draft by remember{mutableStateOf("")}
 var message by remember{mutableStateOf<String?>(null)}
 var mode by remember{mutableStateOf(ChatMode.TEXT)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T266]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T267],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=mode==ChatMode.TEXT,onClick={mode=ChatMode.TEXT},label={Text(strings[PanelText.T268],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)});FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=mode==ChatMode.VOICE,onClick={mode=ChatMode.VOICE},label={Text(strings[PanelText.T269],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}
   OutlinedTextField(draft,{draft=it.take(500)},label={Text(strings[PanelText.T270])},modifier=Modifier.fillMaxWidth(),minLines=2)
   Button(onClick={val result=SafeChatFilter.filter(draft);message=if(result.allowed)strings[PanelText.T271] else strings[PanelText.T272]+result.violations.joinToString(", "){it.name}},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T273])}
   message?.let{Text(it,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)}
   OutlinedButton(onClick={message=strings[PanelText.T274]},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T275])}
   OutlinedButton(onClick={message=strings[PanelText.T276]},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T277])}
  }
 }
}

@Composable private fun PokerPanel(playerNames:List<String>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var show by remember{mutableStateOf(false)}
 var playersCount by remember{mutableStateOf(2)}
 var game by remember{mutableStateOf<PokerGame?>(null)}
 var draw by remember{mutableStateOf<DrawPokerGame?>(null)}
 var taskStake by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T278]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T279],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(2,4,6,8).forEach{n->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=playersCount==n,onClick={playersCount=n},label={Text(n.toString()+strings[PanelText.T232],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   Row(verticalAlignment=Alignment.CenterVertically){Switch(checked=taskStake,onCheckedChange={taskStake=it},modifier=Modifier.semantics{contentDescription=strings[PanelText.T280]});Text(strings[PanelText.T281],color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
   Button(onClick={val names=(0 until playersCount).map{i->if(i<playerNames.size)playerNames[i] else strings[PanelText.T154]+(i+1)};game=PokerGame.newGame(names,System.currentTimeMillis(),stake=if(taskStake)CardStake.TASK_WITH_CONSENT else CardStake.HEARTS)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T282])}
   game?.let{g->
    Text(strings[PanelText.T283]+g.street.name+strings[PanelText.T284]+g.pot+strings[PanelText.T285]+g.currentBet,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
    if(g.board.isNotEmpty())Text(strings[PanelText.T286]+g.board.joinToString(" "){it.label(language==AppLanguage.EN)},color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T287]+g.board.joinToString(", "){it.label(language==AppLanguage.EN)}})
    g.players.forEachIndexed{i,p->Text((if(i==g.turnIndex&&!g.finished)"▶ " else "")+p.name+": "+(if(p.folded)strings[PanelText.T288] else p.hole.joinToString(" "){it.label(language==AppLanguage.EN)})+strings[PanelText.T289]+p.stack+strings[PanelText.T290]+p.bet,color=if(i==g.turnIndex)Gold else Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
    if(g.finished){
     Text(strings[PanelText.T165]+g.winners.joinToString(", "){g.players[it].name},color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
    }else{
     Text(strings[PanelText.T223]+g.players[g.turnIndex].name+strings[PanelText.T291],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
     Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
      OutlinedButton(onClick={game=g.act(PokerAction.FOLD)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(strings[PanelText.T292])}
      OutlinedButton(onClick={game=g.act(if(g.players[g.turnIndex].bet<g.currentBet)PokerAction.CALL else PokerAction.CHECK)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(if(g.players[g.turnIndex].bet<g.currentBet)strings[PanelText.T293] else strings[PanelText.T294])}
      Button(onClick={game=g.act(PokerAction.RAISE,g.currentBet+10)},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(strings[PanelText.T295])}
     }
    }
   }
   OutlinedButton(onClick={draw=DrawPokerGame.newGame(System.currentTimeMillis(),stake=if(taskStake)CardStake.TASK_WITH_CONSENT else CardStake.HEARTS)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T296])}
   draw?.let{d->
    d.hands.forEachIndexed{i,h->Text(playerNames.getOrElse(i){strings[PanelText.T154]+(i+1)}+": "+h.joinToString(" "){it.label(language==AppLanguage.EN)}+" • "+DomainTranslations124.pokerCategoryLabel(d.values[i].category,language==AppLanguage.EN),color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
    if(d.finished)Text(strings[PanelText.T165]+d.winners.joinToString(", "){playerNames.getOrElse(it){strings[PanelText.T154]+(it+1)}},color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
    else Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
     OutlinedButton(onClick={draw=d.exchange(0,setOf(4))},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=!d.exchanged[0]){Text(playerNames.getOrElse(0){strings[PanelText.T148]}+strings[PanelText.T297])}
     OutlinedButton(onClick={draw=d.exchange(1,setOf(4))},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=!d.exchanged[1]){Text(playerNames.getOrElse(1){strings[PanelText.T149]}+strings[PanelText.T297])}
    }
   }
  }
 }
}

@Composable private fun BlackjackPanel(playerNames:List<String>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var show by remember{mutableStateOf(false)}
 var playersCount by remember{mutableStateOf(2)}
 var game by remember{mutableStateOf<BlackjackGame?>(null)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T298]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T299],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(2,4,6,8).forEach{n->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=playersCount==n,onClick={playersCount=n},label={Text(n.toString()+strings[PanelText.T232],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   Button(onClick={val names=(0 until playersCount).map{i->if(i<playerNames.size)playerNames[i] else strings[PanelText.T154]+(i+1)};game=BlackjackGame.newGame(names,System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T300])}
   game?.let{g->
    Text(strings[PanelText.T301]+g.dealerVisible.joinToString(" "){it.label(language==AppLanguage.EN)}+(if(g.finished)" = "+g.dealerValue.total else strings[PanelText.T302]),color=Gold,fontSize=PrestigeDesign.TYPE_BODY_MEDIUM_SP.sp,fontWeight=FontWeight.Bold,modifier=Modifier.semantics{contentDescription=strings[PanelText.T303]})
    g.players.forEachIndexed{i,p->Text((if(i==g.turnIndex&&!g.finished)"▶ " else "")+p.name+": "+p.hand.joinToString(" "){it.label(language==AppLanguage.EN)}+" = "+p.value.total+(if(p.value.bust)strings[PanelText.T304] else "")+strings[PanelText.T289]+p.stack+strings[PanelText.T305]+p.bet,color=if(i==g.turnIndex)Gold else Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
    if(g.finished)PanelTitle(strings[PanelText.T306])
    else{
     Text(strings[PanelText.T223]+g.players[g.turnIndex].name,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
     Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
      Button(onClick={game=g.hit()},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(strings[PanelText.T307])}
      OutlinedButton(onClick={game=g.stand()},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(strings[PanelText.T308])}
      OutlinedButton(onClick={game=g.double()},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=g.players[g.turnIndex].hand.size==2){Text(strings[PanelText.T581])}
     }
    }
   }
  }
 }
}

@Composable private fun WarPanel(playerNames:List<String>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var show by remember{mutableStateOf(false)}
 var playersCount by remember{mutableStateOf(2)}
 var game by remember{mutableStateOf<WarGame?>(null)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T309]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T310],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(2,4,6,8).forEach{n->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=playersCount==n,onClick={playersCount=n},label={Text(n.toString()+strings[PanelText.T232],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   Button(onClick={val names=(0 until playersCount).map{i->if(i<playerNames.size)playerNames[i] else strings[PanelText.T154]+(i+1)};game=WarGame.newGame(names,System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T311])}
   game?.let{g->
    g.players.forEach{p->Text(p.name+": "+p.pile.size+strings[PanelText.T312],color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
    if(g.lastBattle.isNotEmpty())Text(strings[PanelText.T313]+g.lastBattle.joinToString(" "){it.label(language==AppLanguage.EN)}+(g.lastWinner?.let{strings[PanelText.T314]+g.players[it].name}?:""),color=Gold,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,fontWeight=FontWeight.Bold,modifier=Modifier.semantics{contentDescription=strings[PanelText.T315]})
    Text(strings[PanelText.T316]+g.battles,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    if(g.finished)Text("🏆 "+(g.winner?.let{strings[PanelText.T317]+g.players[it].name}?:strings[PanelText.T318]),color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
    else Button(onClick={game=g.battle()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T319])}
   }
  }
 }
}

@Composable private fun MakaoPanel(playerNames:List<String>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var show by remember{mutableStateOf(false)}
 var playersCount by remember{mutableStateOf(2)}
 var game by remember{mutableStateOf<MakaoGame?>(null)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T320]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T321],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(2,4,6,8).forEach{n->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=playersCount==n,onClick={playersCount=n},label={Text(n.toString()+strings[PanelText.T232],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   Button(onClick={val names=(0 until playersCount).map{i->if(i<playerNames.size)playerNames[i] else strings[PanelText.T154]+(i+1)};game=MakaoGame.newGame(names,System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T322])}
   game?.let{g->
    Text(strings[PanelText.T323]+(g.topCard?.label(language==AppLanguage.EN)?:"—")+(if(g.pendingDraw>0)strings[PanelText.T324]+g.pendingDraw else "")+(if(g.pendingSkip>0)" • stop!" else "")+(g.demandedRank?.let{strings[PanelText.T325]+it}?:"")+(g.demandedSuit?.let{strings[PanelText.T326]+it.symbol}?:""),color=Gold,fontSize=PrestigeDesign.TYPE_BODY_MEDIUM_SP.sp,fontWeight=FontWeight.Bold,modifier=Modifier.semantics{contentDescription=strings[PanelText.T327]})
    g.players.forEachIndexed{i,p->Text((if(i==g.turnIndex&&!g.finished)"▶ " else "")+p.name+": "+p.hand.size+strings[PanelText.T312],color=if(i==g.turnIndex)Gold else Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
    if(g.lastAction.isNotEmpty())Text(DomainTranslations124.cardGameActionText(g.lastAction,language==AppLanguage.EN),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    if(g.finished)Text(strings[PanelText.T328]+g.players[g.winner!!].name,color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
    else{
     Text(strings[PanelText.T223]+g.players[g.turnIndex].name+strings[PanelText.T329],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
     g.players[g.turnIndex].hand.chunked(5).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{card->
      FilterChip(modifier=Modifier.heightIn(min=48.dp).semantics{contentDescription=DomainTranslations124.playingCardName(card,language==AppLanguage.EN)},selected=false,enabled=g.isLegal(card),onClick={game=g.play(card,demandRank=if(card.rank==11)7 else null,demandSuit=if(card.rank==14)Suit.HEARTS else null,declareMakao=true)},label={Text(card.label(language==AppLanguage.EN),fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)})
     }}}
     OutlinedButton(onClick={game=g.draw()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(if(g.pendingSkip>0)strings[PanelText.T330] else if(g.pendingDraw>0)strings[PanelText.T331]+g.pendingDraw else strings[PanelText.T332])}
    }
   }
  }
 }
}

@Composable private fun RummyPanel(playerNames:List<String>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language) // punkt 69
 var show by remember{mutableStateOf(false)}
 var playersCount by remember{mutableStateOf(2)}
 var game by remember{mutableStateOf<RummyGame?>(null)}
 var selected by remember{mutableStateOf<Set<PlayingCard>>(emptySet())}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T333]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T334],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf(2,4,6).forEach{n->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=playersCount==n,onClick={playersCount=n},label={Text(n.toString()+strings[PanelText.T232],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
   Button(onClick={val names=(0 until playersCount).map{i->if(i<playerNames.size)playerNames[i] else strings[PanelText.T154]+(i+1)};game=RummyGame.newGame(names,System.currentTimeMillis());selected=emptySet()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T335])}
   game?.let{g->
    Text(strings[PanelText.T336]+(g.topDiscard?.label(language==AppLanguage.EN)?:"—")+strings[PanelText.T337]+g.drawPile.size,color=Gold,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,fontWeight=FontWeight.Bold)
    g.players.forEachIndexed{i,p->Text((if(i==g.turnIndex&&!g.finished)"▶ " else "")+p.name+": "+p.hand.size+strings[PanelText.T338]+p.melds.size+strings[PanelText.T339]+p.score,color=if(i==g.turnIndex)Gold else Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
    if(g.lastAction.isNotEmpty())Text(DomainTranslations124.cardGameActionText(g.lastAction,language==AppLanguage.EN),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    if(g.finished)Text(strings[PanelText.T340]+g.players[g.winner!!].name,color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
    else{
     Text(strings[PanelText.T223]+g.players[g.turnIndex].name+(if(g.phase==RummyPhase.DRAW)strings[PanelText.T341] else strings[PanelText.T342]),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
     if(g.phase==RummyPhase.DRAW)Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
      Button(onClick={game=g.drawFromDeck()},modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(strings[PanelText.T343])}
      OutlinedButton(onClick={game=g.drawFromDiscard()},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=g.topDiscard!=null){Text(strings[PanelText.T344])}
     }else{
      g.players[g.turnIndex].hand.chunked(5).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{card->
       FilterChip(modifier=Modifier.heightIn(min=48.dp).semantics{contentDescription=DomainTranslations124.playingCardName(card,language==AppLanguage.EN)},selected=card in selected,onClick={selected=if(card in selected)selected-card else selected+card},label={Text(card.label(language==AppLanguage.EN),fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)})
      }}}
      Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
       Button(onClick={game=g.meld(selected.toList());selected=emptySet()},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=RummyRules.isMeld(selected.toList())){Text(strings[PanelText.T345])}
       OutlinedButton(onClick={selected.firstOrNull()?.let{game=g.discard(it)};selected=emptySet()},modifier=Modifier.weight(1f).heightIn(min=48.dp),enabled=selected.size==1){Text(strings[PanelText.T346])}
      }
     }
    }
   }
  }
 }
}

@Composable private fun BoundaryMapPanel(playerNames:List<String>,session:BoundaryMapSession,onSessionChange:(BoundaryMapSession)->Unit,language:AppLanguage){
 val strings=GameStringsCatalog.of(language);val english=language==AppLanguage.EN
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[StringKey.BOUNDARY_MAP]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T347],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(strings[PanelText.T198]+playerNames[session.currentPlayer]+strings[PanelText.T348]+session.answeredCount(session.currentPlayer)+"/"+BoundaryMap.areas.size,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   BoundaryMap.areas.forEachIndexed{i,area->
    Text(PanelTranslations.boundaryArea(i,english),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_MEDIUM_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T349]+PanelTranslations.boundaryArea(i,english)+strings[PanelText.T350]+(session.answers[session.currentPlayer][i]?.let{PanelTranslations.comfortLabel(it,english)} ?: strings[PanelText.T351])})
    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
     ComfortLevel.values().forEach{level->
      FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=session.answers[session.currentPlayer][i]==level,onClick={onSessionChange(session.answer(session.currentPlayer,i,level))},label={Text(level.icon+" "+PanelTranslations.comfortLabel(level,english))})
     }
     TextButton(onClick={onSessionChange(session.skip(session.currentPlayer,i))},modifier=Modifier.heightIn(min=48.dp)){Text(strings[PanelText.T352])}
    }
   }
   Button(onClick={onSessionChange(session.switchPlayer())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T353]+playerNames[1-session.currentPlayer])}
   if(session.bothAnswered){
    Text(strings[PanelText.T354]+session.greenAreas.joinToString(", ").ifEmpty{"—"},color=Gold,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
    Text(strings[PanelText.T355]+session.talkAreas.joinToString(", ").ifEmpty{"—"},color=Rose,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
    Text("🔴 Stop: "+session.stopAreas.joinToString(", ").ifEmpty{"—"},color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
   }else Text(strings[PanelText.T356],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   OutlinedButton(onClick={onSessionChange(session.reset())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[StringKey.START_OVER])}
  }
 }
}

@Composable private fun FiveSensesPanel(playerNames:List<String>,initial:FiveSensesSession?,onSessionChange:(FiveSensesSession)->Unit,language:AppLanguage){
 val strings=GameStringsCatalog.of(language);val english=language==AppLanguage.EN
 var session by remember{mutableStateOf(initial ?: FiveSensesSession())}
 LaunchedEffect(session){onSessionChange(session)}
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[StringKey.FIVE_SENSES]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T357]+(session.roundsCompleted+1)+strings[PanelText.T358]+session.progress+strings[PanelText.T359],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   PrestigeProgress(progress={session.progress/5f},modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T360]+session.progress+strings[PanelText.T361]})
   if(session.roundFinished){
    Text(strings[PanelText.T362]+session.done.size+strings[PanelText.T363]+session.skipped.size,color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
    Button(onClick={session=session.nextRound()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T364])}
    OutlinedButton(onClick={session=session.reset()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[StringKey.START_OVER])}
   }else{
    val sense=session.currentSense!!
    Text(sense.icon+" "+PanelTranslations.senseLabel(sense,english),color=Gold,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,fontWeight=FontWeight.Bold)
    val senseCardText=PanelTranslations.senseCard(sense,session.positions[sense] ?: 0,english);Text(senseCardText,color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T365]+PanelTranslations.senseLabel(sense,english)+": "+senseCardText})
    Button(onClick={session=session.completeCurrent()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T366])}
    OutlinedButton(onClick={session=session.skipCurrent()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[StringKey.SKIP_NO_PENALTY])}
   }
  }
 }
}

@Composable private fun DateCouponsPanel(playerNames:List<String>,initial:DateCouponsSession?,onSessionChange:(DateCouponsSession)->Unit,language:AppLanguage){
 val strings=GameStringsCatalog.of(language);val english=language==AppLanguage.EN
 var session by remember{mutableStateOf(initial ?: DateCouponsSession())}
 LaunchedEffect(session){onSessionChange(session)}
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[StringKey.DATE_COUPONS]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T367]+session.redeemed+strings[PanelText.T368]+session.remaining.size,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   PrestigeProgress(progress={session.redeemed/52f},modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T369]+session.redeemed+strings[PanelText.T370]})
   val coupon=session.current
   if(coupon!=null){
    Text("🎟️ "+PanelTranslations.couponTitle(coupon,english),color=Gold,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,fontWeight=FontWeight.Bold)
    Text(PanelTranslations.couponText(coupon,english),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T371]+PanelTranslations.couponTitle(coupon,english)+": "+PanelTranslations.couponText(coupon,english)})
    Button(onClick={session=session.redeem()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T372])}
    OutlinedButton(onClick={session=session.skip()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T373])}
   }else if(session.exhausted){
    PanelTitle(strings[PanelText.T374])
    Button(onClick={session=session.reset()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T375])}
   }else{
    Button(onClick={session=session.draw(System.currentTimeMillis())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T376])}
    if(session.redeemed>0)OutlinedButton(onClick={session=session.reset()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T377])}
   }
  }
 }
}

@Composable private fun BoundaryFilterPanel(session:BoundaryMapSession,language:AppLanguage){
 val strings=GameStringsCatalog.of(language)
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[StringKey.BOUNDARY_FILTER]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   if(!session.bothAnswered){
    Text(strings[PanelText.T378],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   }else{
    val summary=BoundaryFilter.summarize(CardCatalog.cards,session)
    Text(strings[PanelText.T379]+CardCatalog.cards.size+strings[PanelText.T380]+summary.kept+strings[PanelText.T381]+summary.removed+strings[PanelText.T382]+summary.discussFirst+".",color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T383]+summary.kept+strings[PanelText.T384]+summary.removed+strings[PanelText.T385]+summary.discussFirst})
    Text(strings[PanelText.T386]+strings.moodTitle(BoundaryFilter.recommendedMood(session)),color=Gold,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,fontWeight=FontWeight.Bold)
    if(session.stopAreas.isNotEmpty())Text("🔴 Stop: "+session.stopAreas.joinToString(", "),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    if(session.talkAreas.isNotEmpty())Text(strings[PanelText.T355]+session.talkAreas.joinToString(", "),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    Text(strings[PanelText.T387],color=Gold,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
   }
  }
 }
}

@Composable private fun GratitudePanel(playerNames:List<String>,initial:GratitudeSession?,onSessionChange:(GratitudeSession)->Unit,language:AppLanguage){
 val strings=GameStringsCatalog.of(language);val english=language==AppLanguage.EN
 var session by remember{mutableStateOf(initial ?: GratitudeSession())}
 LaunchedEffect(session){onSessionChange(session)}
 var show by remember{mutableStateOf(false)}
 var draft by remember{mutableStateOf("")}
 var author by remember{mutableStateOf(0)}
 val today=LocalDate.now().toEpochDay()
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[StringKey.GRATITUDE]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T388]+session.streak(today)+strings[PanelText.T389]+session.totalEntries+strings[PanelText.T390]+session.bothDays,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T391]+session.streak(today)+strings[PanelText.T392]+session.totalEntries})
   Text((if(english)"Today's prompt: " else strings[PanelText.T393])+PanelTranslations.gratitudePrompt(today,english),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_MEDIUM_SP.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
    playerNames.forEachIndexed{i,name->
     FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=author==i,onClick={author=i;draft=session.entryFor(today,i)?.text ?: ""},label={Text(name)})
    }
   }
   OutlinedTextField(draft,{draft=it.take(GratitudeJournal.MAX_TEXT_LENGTH)},label={Text(strings[PanelText.T394]+playerNames[author]+strings[PanelText.T395]+GratitudeJournal.MAX_TEXT_LENGTH+strings[PanelText.T396])},modifier=Modifier.fillMaxWidth(),minLines=2)
   Button(onClick={session=session.add(today,author,draft)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=draft.isNotBlank()){Text(strings[PanelText.T397])}
   session.entriesOn(today).forEach{entry->
    Text("💛 "+playerNames[entry.player]+": "+entry.text,color=Gold,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T398]+playerNames[entry.player]+": "+entry.text})
   }
   if(session.bothWrote(today))PanelTitle(strings[PanelText.T399])
   Text(strings[PanelText.T400],color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
  }
 }
}

@Composable private fun QuickEveningPanel(initial:QuickEveningSession?,onSessionChange:(QuickEveningSession)->Unit,language:AppLanguage){
 val strings=GameStringsCatalog.of(language);val english=language==AppLanguage.EN
 var show by remember{mutableStateOf(false)}
 var mood by remember{mutableStateOf(Mood.MIXED)}
 var session by remember{mutableStateOf(initial ?: QuickEveningSession())}
 LaunchedEffect(session){onSessionChange(session)}
 val plan=QuickEvening.plan(LocalDate.now().toEpochDay(),mood,english=english)
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[StringKey.QUICK_EVENING]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T401],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
    Mood.values().forEach{m->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=mood==m,onClick={mood=m;session=session.reset()},label={Text(strings.moodTitle(m),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}
   }
   PrestigeProgress(progress={session.resolved/3f},modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T402]+session.resolved+strings[PanelText.T403]})
   plan.steps.forEachIndexed{i,step->
    val state=when{ i in session.done->"✅"; i in session.skipped->"⏭️"; else->"•" }
    Text(state+" "+step.minutes+strings[PanelText.T404]+step.title,color=Gold,fontSize=PrestigeDesign.TYPE_BODY_MEDIUM_SP.sp,fontWeight=FontWeight.Bold)
    Text(step.text,color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_MEDIUM_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T018]+(i+1)+", "+step.minutes+strings[PanelText.T405]+step.title+". "+step.text})
   }
   val current=session.currentIndex
   if(current!=null){
    Button(onClick={session=session.complete(current)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T406])}
    OutlinedButton(onClick={session=session.skip(current)},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[StringKey.SKIP_NO_PENALTY])}
   }else{
    Text(strings[PanelText.T407]+session.done.size+strings[PanelText.T408]+session.skipped.size+".",color=Gold,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp)
    OutlinedButton(onClick={session=session.reset()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[StringKey.START_OVER])}
   }
  }
 }
}

@Composable private fun EveningSummaryPanel(playerNames:List<String>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language);val english=language==AppLanguage.EN
 var show by remember{mutableStateOf(false)}
 var hearts by remember{mutableStateOf(listOf(0,0))}
 var copied by remember{mutableStateOf(false)}
 val clipboard=androidx.compose.ui.platform.LocalClipboardManager.current
 val text=EveningSummary.format(playerNames,LocalDate.now().toEpochDay(),hearts=hearts,english=english)
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[StringKey.EVENING_SUMMARY]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T409],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   playerNames.forEachIndexed{i,name->
    Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
     Text("❤️ "+name+": "+hearts[i],color=Ivory,modifier=Modifier.weight(1f))
     OutlinedButton(onClick={hearts=hearts.mapIndexed{j,h->if(j==i)(h-1).coerceAtLeast(0) else h}},modifier=Modifier.heightIn(min=48.dp).semantics{contentDescription=strings[PanelText.T410]+name}){Text("−")}
     Button(onClick={hearts=hearts.mapIndexed{j,h->if(j==i)h+1 else h}},modifier=Modifier.heightIn(min=48.dp).semantics{contentDescription=strings[PanelText.T411]+name}){Text("+")}
    }
   }
   Text(text,color=Gold,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T412]+text})
   Button(onClick={clipboard.setText(androidx.compose.ui.text.AnnotatedString(text));copied=true},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(if(copied)strings[PanelText.T413] else strings[PanelText.T414])}
  }
 }
}

// Punkt 55: panel spójności — niezmienniki stanu i kompletność rejestrów.
@Composable private fun ConsistencyPanel(state:GameState,language:AppLanguage){
 val strings=GameStringsCatalog.of(language)
 var show by remember{mutableStateOf(false)}
 val problems=EngineInvariants.validate(state)
 val summary=EngineInvariants.contentSummary()
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[StringKey.CONSISTENCY]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(if(problems.isEmpty())strings[PanelText.T415] else strings[PanelText.T416]+problems.joinToString("; "),color=if(problems.isEmpty())Gold else Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,modifier=Modifier.semantics{contentDescription=strings[PanelText.T417]+(if(problems.isEmpty())strings[PanelText.T418] else problems.joinToString())})
   Text(strings[PanelText.T419]+summary.catalogCards+strings[PanelText.T420]+summary.onlineGames+strings[PanelText.T421]+summary.libraryGames+strings[PanelText.T422]+summary.journeyTiles+strings[PanelText.T423]+summary.finalPrizes,color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(if(summary.allUnique)strings[PanelText.T424] else strings[PanelText.T425],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
  }
 }
}

// Punkt 70: pierwsze uruchomienie — onboarding Prestige (powitanie, zgoda
// i granice, język i nastrój, szybki start). Pominięcie zawsze możliwe;
// po zakończeniu panel znika, można go pokazać ponownie przyciskiem.
@Composable private fun OnboardingPanel(onboarding:OnboardingState,language:AppLanguage,currentMood:Mood,viewModel:GameViewModel){
 val strings=GameStringsCatalog.of(language)
 if(onboarding.isFinished){
  Row(horizontalArrangement=Arrangement.End,modifier=Modifier.fillMaxWidth()){
   TextButton(onClick=viewModel::restartOnboarding,modifier=Modifier.heightIn(min=48.dp)){Text(strings[PanelText.T451],color=GameTheme.textMuted,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)}
  }
  return
 }
 PanelCard{
  PrestigeOrnament()
  PrestigeProgress(progress={onboarding.progress},modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T449]+(onboarding.stepIndex+1)+strings[PanelText.T450]+onboarding.stepCount})
  when(onboarding.step){
   OnboardingStep.WELCOME->{
    Text(strings[PanelText.T436],color=Ivory,fontFamily=FontFamily.Serif,fontSize=GameTheme.headingSize,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp,modifier=Modifier.semantics{heading()})
    Text(strings[PanelText.T437],color=Rose,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
   }
   OnboardingStep.CONSENT->{
    Text(strings[PanelText.T438],color=Ivory,fontFamily=FontFamily.Serif,fontSize=GameTheme.headingSize,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp,modifier=Modifier.semantics{heading()})
    Text(strings[PanelText.T439],color=Rose,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
     Text(strings[PanelText.T440],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
     Switch(checked=onboarding.consentAcknowledged,onCheckedChange=viewModel::acknowledgeOnboardingConsent,modifier=Modifier.semantics{contentDescription=strings[PanelText.T440]})
    }
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
     Text(strings[PanelText.T582],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold,modifier=Modifier.weight(1f))
     Switch(checked=onboarding.ageConfirmed18,onCheckedChange=viewModel::confirmOnboardingAge18,modifier=Modifier.semantics{contentDescription=strings[PanelText.T582]})
    }
   }
   OnboardingStep.LANGUAGE_MOOD->{
    Text(strings[PanelText.T441],color=Ivory,fontFamily=FontFamily.Serif,fontSize=GameTheme.headingSize,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp,modifier=Modifier.semantics{heading()})
    Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
     FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=language==AppLanguage.PL,onClick={viewModel.setLanguage(AppLanguage.PL)},label={Text("Polski")})
     FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=language==AppLanguage.EN,onClick={viewModel.setLanguage(AppLanguage.EN)},label={Text("English")})
    }
    Mood.values().toList().chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{m->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=currentMood==m,onClick={viewModel.chooseOnboardingMood(m)},label={Text(strings.moodTitle(m),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}}
    Text(strings[PanelText.T442],color=Rose,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)
   }
   OnboardingStep.QUICK_START->{
    Text(strings[PanelText.T443],color=Ivory,fontFamily=FontFamily.Serif,fontSize=GameTheme.headingSize,fontWeight=FontWeight.Bold,letterSpacing=PrestigeDesign.TRACKING_HEADLINE_SP.sp,modifier=Modifier.semantics{heading()})
    Text(strings[PanelText.T444],color=Rose,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp)
   }
  }
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()){
   if(onboarding.stepIndex>0)OutlinedButton(onClick=viewModel::backOnboarding,modifier=Modifier.heightIn(min=48.dp)){Text(strings[PanelText.T447])}
   Button(onClick=viewModel::advanceOnboarding,enabled=onboarding.canAdvance,modifier=Modifier.weight(1f).heightIn(min=48.dp)){Text(if(onboarding.isLastStep)strings[PanelText.T445] else strings[PanelText.T446])}
  }
  TextButton(onClick=viewModel::skipOnboarding,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T448],color=GameTheme.textMuted)}
 }
}

// Punkt 72: profil pary — rocznica, cel tygodniowy, ulubiony nastrój, notatka.
@Composable private fun CoupleProfilePanel(profile:CoupleProfile,eveningHistory:List<EveningLogEntry>,language:AppLanguage,viewModel:GameViewModel){
 val strings=GameStringsCatalog.of(language)
 var show by remember{mutableStateOf(false)}
 var dateText by remember(profile.anniversaryEpochDay){mutableStateOf(profile.anniversaryEpochDay?.let{java.time.LocalDate.ofEpochDay(it).toString()}?:"")}
 var goal by remember(profile.weeklyEveningGoal){mutableIntStateOf(profile.weeklyEveningGoal)}
 var mood by remember(profile.preferredMood){mutableStateOf(profile.preferredMood)}
 var note by remember(profile.note){mutableStateOf(profile.note)}
 var message by remember{mutableStateOf<String?>(null)}
 val today=java.time.LocalDate.now().toEpochDay()
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T452]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[StringKey.HIDE] else strings[StringKey.SHOW])}}
  profile.daysTogether(today)?.let{days->Text(strings[PanelText.T453]+days+strings[PanelText.T454]+(profile.daysToNextAnniversary(today)?:0),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)}
  PrestigeProgress(progress={profile.weeklyProgress(eveningHistory.map{it.epochDay},today)},modifier=Modifier.fillMaxWidth().semantics{contentDescription=strings[PanelText.T462]+(profile.weeklyProgress(eveningHistory.map{it.epochDay},today)*100).toInt()+"%"})
  if(show){
   OutlinedTextField(dateText,{dateText=it.take(10)},label={Text(strings[PanelText.T455])},modifier=Modifier.fillMaxWidth(),singleLine=true)
   Text(strings[PanelText.T456],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){(1..7).forEach{g->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=goal==g,onClick={goal=g},label={Text(g.toString())})}}
   Text(strings[PanelText.T457],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   Mood.values().toList().chunked(2).forEach{row->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){row.forEach{m->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=mood==m,onClick={mood=m},label={Text(strings.moodTitle(m),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}}
   OutlinedTextField(note,{note=it.take(CoupleProfile.MAX_NOTE)},label={Text(strings[PanelText.T458])},modifier=Modifier.fillMaxWidth(),singleLine=true)
   Button(onClick={
    val parsed=if(dateText.isBlank())null else runCatching{java.time.LocalDate.parse(dateText.trim()).toEpochDay()}.getOrNull()
    if(dateText.isNotBlank()&&parsed==null)message=strings[PanelText.T461]
    else{viewModel.saveCoupleProfile(CoupleProfile(parsed,goal,mood,note));message=strings[PanelText.T460]}
   },modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T459])}
   message?.let{Text(it,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)}
  }
 }
}

// Punkt 73: historia wieczorów — zapis dnia, seria, statystyki, usuwanie.
@Composable private fun EveningHistoryPanel(history:List<EveningLogEntry>,hearts:List<Int>,quickStepsDone:Int,language:AppLanguage,viewModel:GameViewModel){
 val strings=GameStringsCatalog.of(language)
 var show by remember{mutableStateOf(false)}
 var note by remember{mutableStateOf("")}
 var coupon by remember{mutableStateOf(false)}
 var message by remember{mutableStateOf<String?>(null)}
 val today=java.time.LocalDate.now().toEpochDay()
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T463]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[StringKey.HIDE] else strings[StringKey.SHOW])}}
  Text(strings[PanelText.T464]+history.size+strings[PanelText.T465]+EveningHistory.streak(history,today)+strings[PanelText.T466]+EveningHistory.countInLastDays(history,today,7)+strings[PanelText.T467]+EveningHistory.totalHearts(history),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
  if(show){
   if(history.isEmpty())Text(strings[PanelText.T473],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   history.take(7).forEach{entry->
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
     Text(java.time.LocalDate.ofEpochDay(entry.epochDay).toString()+" • ❤️ "+entry.heartsOne+":"+entry.heartsTwo+(if(entry.quickStepsDone>0)" • ⏱️ "+entry.quickStepsDone+"/3" else "")+(if(entry.couponRedeemed)" • 🎟️" else "")+(if(entry.note.isNotBlank())" • "+entry.note else ""),color=Ivory,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,modifier=Modifier.weight(1f))
     TextButton(onClick={viewModel.removeEvening(entry.epochDay)},modifier=Modifier.heightIn(min=48.dp).semantics{contentDescription=strings[PanelText.T472]+java.time.LocalDate.ofEpochDay(entry.epochDay)}){Text("✕",color=GameTheme.danger)}
    }
   }
   OutlinedTextField(note,{note=it.take(EveningLogEntry.MAX_NOTE)},label={Text(strings[PanelText.T468])},modifier=Modifier.fillMaxWidth(),singleLine=true)
   Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){
    Text(strings[PanelText.T469],color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
    Switch(checked=coupon,onCheckedChange={coupon=it},modifier=Modifier.semantics{contentDescription=strings[PanelText.T469]})
   }
   Button(onClick={viewModel.logEvening(EveningLogEntry(today,hearts.getOrElse(0){0},hearts.getOrElse(1){0},quickStepsDone,coupon,note));message=strings[PanelText.T471]},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T470])}
   message?.let{Text(it,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)}
  }
 }
}

// Punkt 74: eksport podsumowań — profil + historia + wdzięczność, kopiowanie.
@Composable private fun SummaryExportPanel(playerNames:List<String>,profile:CoupleProfile,history:List<EveningLogEntry>,gratitude:List<GratitudeEntry>,language:AppLanguage){
 val strings=GameStringsCatalog.of(language)
 var show by remember{mutableStateOf(false)}
 var message by remember{mutableStateOf<String?>(null)}
 val exportText=SummaryExport.formatAll(playerNames,profile,history,gratitude,java.time.LocalDate.now().toEpochDay(),language==AppLanguage.EN)
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T474]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[StringKey.HIDE] else strings[StringKey.SHOW])}}
  if(show){
   Text(strings[PanelText.T475],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   OutlinedTextField(exportText,{},label={Text(strings[PanelText.T474])},modifier=Modifier.fillMaxWidth(),readOnly=true,minLines=3,maxLines=8)
   val clipboard=androidx.compose.ui.platform.LocalClipboardManager.current
   Button(onClick={clipboard.setText(androidx.compose.ui.text.AnnotatedString(exportText));message=strings[PanelText.T477]},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T476])}
   message?.let{Text(it,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)}
  }
 }
}

// Punkt 103: klasyki i talie Biblioteki — pełne gry offline (para + grupa).
// Punkt 113: sesje przychodzą z GameScreen (state hoisting), panel tylko
// je wyświetla i zgłasza zmiany — dzięki temu statystyki trafiają do
// osiągnięć i nie giną przy przewijaniu LazyColumn.
@Composable private fun ClassicGamesPanel(playerNames:List<String>,language:AppLanguage,
 tod:TruthOrDareSession,onTod:(TruthOrDareSession)->Unit,
 bottle:BottleSession,onBottle:(BottleSession)->Unit,
 charades:CharadesSession,onCharades:(CharadesSession)->Unit,
 quiz:ChoiceMatchSession,onQuiz:(ChoiceMatchSession)->Unit,
 rather:ChoiceMatchSession,onRather:(ChoiceMatchSession)->Unit,
 truths:TwoTruthsSession,onTruths:(TwoTruthsSession)->Unit,
 word:WordDuetSession,onWord:(WordDuetSession)->Unit,
 deckId:String,deck:LibraryDeckSession,onDeckSwitch:(String)->Unit,
 onDeck:(LibraryDeckSession)->Unit){
 val strings=GameStringsCatalog.of(language)
 val polish=language==AppLanguage.PL
 var show by remember{mutableStateOf(false)}
 var game by remember{mutableStateOf(0)}
 val names=playerNames
 var wordDraft by remember{mutableStateOf("")}
 LaunchedEffect(charades.running,charades.secondsLeft){if(charades.running){delay(1000);onCharades(charades.tick())}}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T510]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T511],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   val labels=listOf(PanelText.T512,PanelText.T513,PanelText.T514,PanelText.T515,PanelText.T516,PanelText.T517,PanelText.T518,PanelText.T519)
   labels.forEachIndexed{i,key->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=game==i,onClick={game=i},label={Text(strings[key],fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}
   when(game){
    0->{Text(strings[PanelText.T520]+tod.activePlayer+" • ♥ "+tod.hearts.joinToString("/"),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
     if(tod.choice==null){Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){Button(onClick={onTod(tod.choose(TruthDareChoice.TRUTH))},modifier=Modifier.heightIn(min=48.dp)){Text(strings[PanelText.T521])};Button(onClick={onTod(tod.choose(TruthDareChoice.DARE))},modifier=Modifier.heightIn(min=48.dp)){Text(strings[PanelText.T522])}}}
     tod.currentCard?.let{Text(it.text(polish),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SP.sp)
      Button(onClick={onTod(tod.complete())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T523])}
      OutlinedButton(onClick={onTod(tod.skip())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T524])}}}
    1->{Text("♥ "+bottle.hearts.joinToString("/"),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
     if(bottle.target==null)Button(onClick={onBottle(bottle.spin(System.currentTimeMillis()))},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T525])}
     bottle.target?.let{t->Text(strings[PanelText.T526]+names[t],color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SP.sp,fontWeight=FontWeight.Bold)
      Text(bottle.currentTask.text(polish),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SP.sp)
      Button(onClick={onBottle(bottle.complete())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T527])}
      OutlinedButton(onClick={onBottle(bottle.skip())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T524])}}}
    2->{Text(strings[PanelText.T528]+charades.actor+" • "+charades.secondsLeft+" s • ♥ "+charades.hearts.joinToString("/"),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
     Text(charades.currentPrompt.text(polish),color=Ivory,fontSize=18.sp,fontWeight=FontWeight.Bold)
     if(!charades.running)Button(onClick={onCharades(charades.startRound(60))},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T529])}
     Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){Button(onClick={onCharades(charades.guessedIt())},modifier=Modifier.heightIn(min=48.dp)){Text(strings[PanelText.T530])};OutlinedButton(onClick={onCharades(charades.pass())},modifier=Modifier.heightIn(min=48.dp)){Text(strings[PanelText.T531])}}}
    3,4->{val s=if(game==3)quiz else rather
     Text(s.current.question.text(polish),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SP.sp,fontWeight=FontWeight.Bold)
     Text(strings[PanelText.T532]+s.matchPercent+"% ("+s.matches+"/"+s.rounds+")",color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
     listOf(0,1).forEach{p->Text(names[p],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
      Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
       FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=s.answers[p]==true,onClick={if(game==3)onQuiz(quiz.answer(p,true)) else onRather(rather.answer(p,true))},label={Text(s.current.a.text(polish),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})
       FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=s.answers[p]==false,onClick={if(game==3)onQuiz(quiz.answer(p,false)) else onRather(rather.answer(p,false))},label={Text(s.current.b.text(polish),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}}
     if(s.bothAnswered)Button(onClick={if(game==3)onQuiz(quiz.next()) else onRather(rather.next())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T533])}
     OutlinedButton(onClick={if(game==3)onQuiz(quiz.skip()) else onRather(rather.skip())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T524])}}
    5->{Text(strings[PanelText.T534]+truths.guesser+" • ♥ "+truths.hearts.joinToString("/"),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
     truths.current.statements.forEachIndexed{i,st->Text(st.text(polish),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SP.sp)
      OutlinedButton(onClick={onTruths(truths.guess(i))},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp),enabled=truths.guess==null){Text(strings[PanelText.T535])}}
     truths.guess?.let{g->Text(if(g==truths.current.lieIndex)strings[PanelText.T536] else strings[PanelText.T537],color=Gold,fontSize=PrestigeDesign.TYPE_BODY_SMALL_SP.sp,fontWeight=FontWeight.Bold)
      Button(onClick={onTruths(truths.next())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T533])}}}
    6->{Text(strings[PanelText.T520]+word.activePlayer+" • ♥ "+word.hearts.joinToString("/")+(word.lastWord?.let{" • "+it} ?: ""),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
     OutlinedTextField(wordDraft,{wordDraft=it.take(30)},label={Text(strings[PanelText.T538])},modifier=Modifier.fillMaxWidth(),singleLine=true)
     Button(onClick={onWord(word.play(wordDraft));wordDraft=""},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T539])}
     OutlinedButton(onClick={onWord(word.pass())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T531])}}
    else->{Text(strings[PanelText.T540],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
     LibraryDecks.decks.keys.forEach{id->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=deckId==id,onClick={onDeckSwitch(id)},label={Text(GameLibrary.games.firstOrNull{it.id==id}?.let{DomainTranslations124.libraryTitle(it,language==AppLanguage.EN)} ?: id,fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}
     Text(strings[PanelText.T520]+deck.activePlayer+" • ♥ "+deck.hearts.joinToString("/"),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
     Text(deck.currentCard.text(polish),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SP.sp)
     Button(onClick={onDeck(deck.complete())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T527])}
     OutlinedButton(onClick={onDeck(deck.skip())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T524])}}
   }
  }
 }
}

// Punkt 112: gry z PDF-ow Andrzeja — wybor gry, tury, serca, pominięcie bez kary.
@Composable private fun PdfGamesPanel(playerNames:List<String>,language:AppLanguage,
 gameId:String,session:PdfGameSession,onGameSwitch:(String)->Unit,
 onSession:(PdfGameSession)->Unit,onRestart:()->Unit){
 val strings=GameStringsCatalog.of(language)
 val polish=language==AppLanguage.PL
 var show by remember{mutableStateOf(false)}
 PanelCard{
  Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){PanelTitle(strings[PanelText.T546]);TextButton(onClick={show=!show},modifier=Modifier.heightIn(min=48.dp)){Text(if(show)strings[PanelText.T110] else strings[PanelText.T111])}}
  if(show){
   Text(strings[PanelText.T547],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   Text(strings[PanelText.T548],color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   PdfGames112.games.forEach{g->FilterChip(modifier=Modifier.heightIn(min=48.dp),selected=gameId==g.id,onClick={onGameSwitch(g.id)},label={Text(g.title(polish),fontSize=PrestigeDesign.TYPE_OVERLINE_SP.sp)})}
   Text(session.game.title(polish),color=Gold,fontSize=PrestigeDesign.TYPE_BODY_LARGE_SP.sp,fontWeight=FontWeight.Bold)
   // Punkt 114: autorskie opracowanie — zwrot, przewaga, warianty, final.
   PdfAuthored114.edition(gameId)?.let{ed->
    Text(strings[PanelText.T553]+ed.twist(polish),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    Text(ed.better(polish),color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    Text(strings[PanelText.T554]+" "+ed.variants.joinToString(" • "){v->when(v){EditionVariant.COUPLE->strings[PanelText.T555];EditionVariant.GROUP->strings[PanelText.T556];EditionVariant.EVENING->strings[PanelText.T557];EditionVariant.CAMPAIGN->strings[PanelText.T558]}}+" • "+strings[PanelText.T560]+ed.finaleHearts,color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
    Text(strings[PanelText.T559]+" 1–3",color=Rose,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp)
   }
   Text(strings[PanelText.T549]+session.activePlayer+" • ♥ "+session.hearts.joinToString("/"),color=Gold,fontSize=PrestigeDesign.TYPE_CAPTION_SP.sp,fontWeight=FontWeight.Bold)
   Text(session.currentCard.text(polish),color=Ivory,fontSize=PrestigeDesign.TYPE_BODY_SP.sp)
   Button(onClick={onSession(session.complete())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T550])}
   OutlinedButton(onClick={onSession(session.skip())},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T551])}
   OutlinedButton(onClick={onRestart()},modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)){Text(strings[PanelText.T552])}
  }
 }
}
