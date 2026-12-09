package com.luis.rola.feature.onboarding

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.luis.rola.core.designsystem.RolaTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Girar en la bienvenida (DEC-38): sigue en la misma página. */
class OnboardingRotacionTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application

    /** Arma la pantalla en onCreate, como MainActivity: así el estado guardado vuelve al recrear. */
    private val armar = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityCreated(a: Activity, b: Bundle?) {
            (a as? ComponentActivity)?.setContent { RolaTheme { OnboardingScreen({}) } }
        }
        override fun onActivityStarted(a: Activity) = Unit
        override fun onActivityResumed(a: Activity) = Unit
        override fun onActivityPaused(a: Activity) = Unit
        override fun onActivityStopped(a: Activity) = Unit
        override fun onActivitySaveInstanceState(a: Activity, b: Bundle) = Unit
        override fun onActivityDestroyed(a: Activity) = Unit
    }

    @Before
    fun registrar() = app.registerActivityLifecycleCallbacks(armar)

    @After
    fun quitar() = app.unregisterActivityLifecycleCallbacks(armar)

    @Test
    fun laPaginaSigueAlRecrear() {
        ActivityScenario.launch(ComponentActivity::class.java).use { actividad ->
            compose.onNodeWithText("Siguiente").performClick()
            compose.onNodeWithText("Canta al ritmo.").assertIsDisplayed()
            actividad.recreate()
            compose.onNodeWithText("Canta al ritmo.").assertIsDisplayed()
            compose.onNodeWithText("Siguiente").performClick()
            compose.onNodeWithText("Funciona sin internet.").assertIsDisplayed()
        }
    }
}
