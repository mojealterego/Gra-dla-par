package pl.mojealterego.gradlapar.ui

import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import pl.mojealterego.gradlapar.MainActivity

/**
 * Punkt 108: smoke test startu prawdziwej MainActivity
 * (runner androidx.test + ActivityScenario z androidx.test.ext:junit).
 * Nie zakładamy stanu splash/planszy — zależy od zapisanych preferencji
 * i reduced-motion; sprawdzamy tylko, że aktywność wstaje i nie kończy się.
 * Wymaga urządzenia/emulatora (connectedDebugAndroidTest).
 */
@RunWith(AndroidJUnit4::class)
class MainActivityLaunchTest {

    @Test
    fun mainActivityLaunchesAndStaysResumed() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            assertEquals(Lifecycle.State.RESUMED, scenario.state)
            scenario.onActivity { activity ->
                assertFalse(activity.isFinishing)
                assertFalse(activity.isDestroyed)
            }
        }
    }
}
