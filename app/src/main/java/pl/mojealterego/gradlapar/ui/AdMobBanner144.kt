package pl.mojealterego.gradlapar.ui

import android.app.Activity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import pl.mojealterego.gradlapar.data.AdMobClient144
import pl.mojealterego.gradlapar.domain.PrestigeDesign

/**
 * Punkt 144 — prawdziwy baner AdMob (AdView) w menu głównym.
 * Renderowany wyłącznie, gdy klient jest włączony i zgoda UMP pozwala
 * żądać reklam; inaczej nic (komunikat o niedostępności pokazuje
 * GameScreen, bez atrapy reklamy). Cykl życia AdView: pause/resume
 * pominięte świadomie — baner żyje w panelu menu, destroy przy
 * opuszczeniu kompozycji.
 */
@Composable
fun AdMobBanner144(
    client: AdMobClient144,
    activity: Activity?,
    label: String,
    onFailed: (String) -> Unit
) {
    if (!client.isEnabled || activity == null) return
    val widthDp = LocalConfiguration.current.screenWidthDp
    val adView = remember(client, activity, widthDp) {
        client.createBannerView(activity, widthDp, onLoaded = {}, onFailed)
    } ?: return
    DisposableEffect(adView) {
        onDispose { adView.destroy() }
    }
    AndroidView(
        factory = { adView },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = PrestigeDesign.MIN_TOUCH_DP.dp)
            .semantics { contentDescription = label }
    )
}
