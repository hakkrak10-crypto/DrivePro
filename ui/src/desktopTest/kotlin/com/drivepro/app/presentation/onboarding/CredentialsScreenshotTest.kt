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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.drivepro.app.presentation.common.UiText
import com.drivepro.app.presentation.onboarding.steps.CredentialsStep
import com.drivepro.app.presentation.platform.LocalPlatformCapabilities
import com.drivepro.app.presentation.platform.PlatformCapabilities
import com.drivepro.app.presentation.theme.DriveProTheme
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.onboarding_api_keys_rejected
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
 *
 * The layout direction is provided the way DriveProApp provides it, so the Arabic frame
 * mirrors exactly as it does in the app.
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

    private fun show(
        locale: Locale,
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
        scrollTo: Int = 0,
        error: UiText? = null,
        errorDetail: String? = null
    ) {
        Locale.setDefault(locale)

        rule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalLayoutDirection provides layoutDirection,
                LocalPlatformCapabilities provides ScreenshotCapabilities
            ) {
                DriveProTheme(darkTheme = false) {
                    Surface(Modifier.size(WIDTH.dp, HEIGHT.dp).testTag(SHOT)) {
                        val scroll = rememberScrollState()
                        Column(Modifier.verticalScroll(scroll)) {
                            LaunchedEffect(scrollTo) { scroll.scrollTo(scrollTo) }
                            CredentialsStep(
                                working = false,
                                error = error,
                                errorDetail = errorDetail,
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
    }

    private fun capture(name: String) {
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
        show(Locale.ENGLISH)
        capture("onboarding-api-keys-en-top.png")
    }

    @Test
    fun `english fields`() {
        show(Locale.ENGLISH, scrollTo = 620)
        capture("onboarding-api-keys-en-fields.png")
    }

    @Test
    fun `french top`() {
        show(Locale.FRANCE)
        capture("onboarding-api-keys-fr-top.png")
    }

    @Test
    fun `french fields`() {
        show(Locale.FRANCE, scrollTo = 620)
        capture("onboarding-api-keys-fr-fields.png")
    }

    @Test
    fun `arabic top mirrors`() {
        show(Locale.forLanguageTag("ar"), LayoutDirection.Rtl)
        capture("onboarding-api-keys-ar-top.png")
    }

    @Test
    fun `french fields with invalid values`() {
        show(Locale.FRANCE, scrollTo = 620)

        rule.onAllNodes(hasSetTextAction())[0].performTextInput("abc")
        rule.onAllNodes(hasSetTextAction())[1].performTextInput("123")
        rule.waitForIdle()
        rule.mainClock.advanceTimeBy(300)
        rule.waitForIdle()

        capture("onboarding-api-keys-fr-errors.png")
    }

    @Test
    fun `french keys rejected by telegram`() {
        show(
            locale = Locale.FRANCE,
            scrollTo = 760,
            error = UiText.Resource(Res.string.onboarding_api_keys_rejected),
            errorDetail = "API_ID_INVALID"
        )
        capture("onboarding-api-keys-fr-rejected.png")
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
