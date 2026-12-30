package com.drivepro.app.presentation.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.drivepro.app.presentation.onboarding.steps.CredentialsStep
import com.drivepro.app.presentation.platform.LocalPlatformCapabilities
import com.drivepro.app.presentation.platform.PlatformCapabilities
import com.drivepro.app.presentation.theme.DriveProTheme
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.Locale

/**
 * Renders the API keys step with the real composable, theme and strings, and writes the
 * frames to ui/build/screenshots. CI publishes them as the ui-screenshots artifact.
 */
@OptIn(ExperimentalTestApi::class)
class CredentialsScreenshotTest {

    @get:Rule
    val rule = createComposeRule()

    private val originalLocale: Locale = Locale.getDefault()

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    private fun render(name: String, locale: Locale, scrollTo: Int) {
        Locale.setDefault(locale)

        rule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalPlatformCapabilities provides ScreenshotCapabilities
            ) {
                DriveProTheme(darkTheme = false) {
                    Surface(Modifier.size(WIDTH.dp, HEIGHT.dp).testTag(SHOT)) {
                        val scroll = rememberScrollState()
                        Column(Modifier.verticalScroll(scroll)) {
                            LaunchedEffect(scrollTo) { scroll.scrollTo(scrollTo) }
                            CredentialsStep(
                                working = false,
                                error = null,
                                errorDetail = null,
                                onSubmit = { _, _ -> }
                            )
                        }
                    }
                }
            }
        }

        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(500)
        rule.waitForIdle()

        val image = rule.onNodeWithTag(SHOT).captureToImage()
        val png = Image.makeFromBitmap(image.asSkiaBitmap())
            .encodeToData(EncodedImageFormat.PNG)
            ?.bytes
            ?: error("could not encode the screenshot")

        val dir = File("build/screenshots").apply { mkdirs() }
        val file = File(dir, name)
        file.writeBytes(png)
        assertTrue("empty screenshot: ${file.absolutePath}", file.length() > 5_000)
    }

    @Test
    fun `english top`() {
        render("onboarding-api-keys-en-top.png", Locale.ENGLISH, scrollTo = 0)
    }

    @Test
    fun `english fields`() {
        render("onboarding-api-keys-en-fields.png", Locale.ENGLISH, scrollTo = 620)
    }

    @Test
    fun `french top`() {
        render("onboarding-api-keys-fr-top.png", Locale.FRANCE, scrollTo = 0)
    }

    @Test
    fun `french fields`() {
        render("onboarding-api-keys-fr-fields.png", Locale.FRANCE, scrollTo = 620)
    }

    @Test
    fun `arabic top`() {
        render("onboarding-api-keys-ar-top.png", Locale.forLanguageTag("ar"), scrollTo = 0)
    }

    private object ScreenshotCapabilities : PlatformCapabilities {
        override val supportsAutoBackup = false
        override val supportsBackupConditions = false
        override val supportsNotificationSettings = false
        override val detectsMeteredNetworks = false
        override val supportsBackgroundPlayback = false
        override val supportsStartWithComputer = false
        override val requiresPermissions = false
        override val supportsPullToRefresh = false
        override val supportsAppLock = false
        override val supportsScreenCaptureBlocking = false
        override val supportsDynamicColor = false
        override val usesPointerSelection = false
        override val usesRemoteControl = false
    }

    private companion object {
        const val SHOT = "screenshot"
        const val WIDTH = 360
        const val HEIGHT = 720
    }
}
