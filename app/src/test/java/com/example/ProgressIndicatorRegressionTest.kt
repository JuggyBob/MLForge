package com.example

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.components.ForgeProgressBar
import com.example.ui.components.ForgeWavyLoadingBar
import com.example.ui.components.LocalExpressiveMotion
import com.example.ui.components.LocalReducedMotion
import com.example.ui.theme.MLForgeTheme
import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ProgressIndicatorRegressionTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun forgeProgressBarDoesNotContainStopIndicatorDotInSource() {
        val candidates = listOf(
            File("src/main/java/com/example/ui/components/CommonComponents.kt"),
            File("app/src/main/java/com/example/ui/components/CommonComponents.kt")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate CommonComponents.kt")
        val content = file.readText()
        val start = content.indexOf("fun ForgeProgressBar(")
        val end = content.indexOf("fun ForgeWavyLoadingBar(")
        assertTrue(start >= 0 && end > start)
        val body = content.substring(start, end)
        assertFalse("ForgeProgressBar must not draw an unwanted end stop-indicator circle", body.contains("drawCircle"))
    }

    @Test
    fun forgeProgressBarRendersAcrossAllFractionsAndLayoutDirections() {
        val fractions = listOf(0f, 0.005f, 0.05f, 0.25f, 0.5f, 0.85f, 0.995f, 1.0f)
        composeRule.setContent {
            MLForgeTheme {
                Column(modifier = Modifier.fillMaxWidth()) {
                    CompositionLocalProvider(
                        LocalExpressiveMotion provides true,
                        LocalReducedMotion provides false,
                        LocalLayoutDirection provides LayoutDirection.Ltr
                    ) {
                        fractions.forEach { ForgeProgressBar(progress = it) }
                        ForgeWavyLoadingBar()
                    }
                    CompositionLocalProvider(
                        LocalExpressiveMotion provides true,
                        LocalReducedMotion provides false,
                        LocalLayoutDirection provides LayoutDirection.Rtl
                    ) {
                        fractions.forEach { ForgeProgressBar(progress = it) }
                    }
                    CompositionLocalProvider(
                        LocalExpressiveMotion provides false,
                        LocalReducedMotion provides true
                    ) {
                        fractions.forEach { ForgeProgressBar(progress = it) }
                        ForgeWavyLoadingBar()
                    }
                }
            }
        }
        composeRule.waitForIdle()
    }
}
