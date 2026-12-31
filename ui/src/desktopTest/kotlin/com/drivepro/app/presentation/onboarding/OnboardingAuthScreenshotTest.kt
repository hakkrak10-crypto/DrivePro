package com.drivepro.app.presentation.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLocaleList
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.intl.Locale as ComposeLocale
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.drivepro.app.core.telegram.CodeDeliveryChannel
import com.drivepro.app.domain.model.Country
import com.drivepro.app.presentation.common.UiText
import com.drivepro.app.presentation.onboarding.steps.CodeStep
import com.drivepro.app.presentation.onboarding.steps.PasswordStep
import com.drivepro.app.presentation.onboarding.steps.PhoneStep
import com.drivepro.app.presentation.platform.LocalPlatformCapabilities
import com.drivepro.app.presentation.platform.PlatformCapabilities
import com.drivepro.app.presentation.theme.DriveProTheme
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.error_code_expired
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.Locale

/**
 * Renders the phone, code and password steps with the real composables, theme, strings and
 * locale list, and writes the frames to ui/build/screenshots. CI publishes them as the
 * ui-screenshots artifact.
 */
@OptIn(ExperimentalTestApi::class)
class OnboardingAuthScreenshotTest {

    @get:Rule
    val rule = createComposeRule()

    private val originalLocale: Locale = Locale.getDefault()

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    private fun show(
        locale: Locale = Locale.FRANCE,
        localeTag: String = "fr",
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
        scrollTo: Int = 0,
        content: @Composable () -> Unit
    ) {
        Locale.setDefault(locale)

        rule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(1f),
                LocalLayoutDirection provides layoutDirection,
                (LocalLocaleList as ProvidableCompositionLocal<LocaleList>) provides
                        LocaleList(ComposeLocale(localeTag)),
                LocalPlatformCapabilities provides ScreenshotCapabilities
            ) {
                DriveProTheme(darkTheme = false) {
                    Surface(Modifier.size(WIDTH.dp, HEIGHT.dp).testTag(SHOT)) {
                        val scroll = rememberScrollState()
                        Column(Modifier.verticalScroll(scroll)) {
                            LaunchedEffect(scrollTo) { scroll.scrollTo(scrollTo) }
                            content()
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

    private fun phoneStep(
        locale: Locale = Locale.FRANCE,
        localeTag: String = "fr",
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
        scrollTo: Int = 0
    ) {
        show(locale, localeTag, layoutDirection, scrollTo) {
            PhoneStep(
                working = false,
                error = null,
                errorDetail = null,
                registrationRequired = false,
                countries = COUNTRIES,
                selectedCountry = COUNTRIES.first(),
                countryLoadState = CountryLoadState.READY,
                onLoadCountries = {},
                onSelectCountry = {},
                onUseQrCode = {},
                onOpenProxy = {},
                onSubmit = { _ -> }
            )
        }
    }

    private fun codeStep(
        locale: Locale = Locale.FRANCE,
        localeTag: String = "fr",
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
        remainingSeconds: Int = 0,
        error: UiText? = null,
        errorDetail: String? = null,
        scrollTo: Int = 0
    ) {
        show(locale, localeTag, layoutDirection, scrollTo) {
            CodeStep(
                working = false,
                error = error,
                errorDetail = errorDetail,
                phoneNumber = PHONE,
                channel = CodeDeliveryChannel.SMS,
                codeLength = CODE_LENGTH,
                resendRemainingSeconds = remainingSeconds,
                onSubmit = { _ -> },
                onResend = {},
                onChangeNumber = {}
            )
        }
    }

    @Test
    fun `phone step`() {
        phoneStep()
        capture("onboarding-phone-fr.png")
    }

    @Test
    fun `phone step in arabic`() {
        phoneStep(
            locale = Locale.forLanguageTag("ar"),
            localeTag = "ar",
            layoutDirection = LayoutDirection.Rtl
        )
        capture("onboarding-phone-ar.png")
    }

    @Test
    fun `code step`() {
        codeStep(scrollTo = 250)
        capture("onboarding-code-fr.png")
    }

    @Test
    fun `code step in arabic`() {
        codeStep(
            locale = Locale.forLanguageTag("ar"),
            localeTag = "ar",
            layoutDirection = LayoutDirection.Rtl,
            scrollTo = 250
        )
        capture("onboarding-code-ar.png")
    }

    @Test
    fun `code step with a resend countdown`() {
        codeStep(remainingSeconds = 42, scrollTo = 250)
        capture("onboarding-code-countdown-fr.png")
    }

    @Test
    fun `code step after the code expired`() {
        codeStep(
            error = UiText.Resource(Res.string.error_code_expired),
            errorDetail = "400: PHONE_CODE_EXPIRED",
            scrollTo = 300
        )
        capture("onboarding-code-expired-fr.png")
    }

    @Test
    fun `password step with a hint`() {
        show {
            PasswordStep(
                working = false,
                error = null,
                errorDetail = null,
                hint = "Lyon 2019",
                onSubmit = { _ -> }
            )
        }
        capture("onboarding-password-fr.png")
    }

    @Test
    fun `password step in arabic`() {
        show(Locale.forLanguageTag("ar"), "ar", LayoutDirection.Rtl) {
            PasswordStep(
                working = false,
                error = null,
                errorDetail = null,
                hint = "Lyon 2019",
                onSubmit = { _ -> }
            )
        }
        capture("onboarding-password-ar.png")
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
        const val PHONE = "+212646898015"
        const val CODE_LENGTH = 5

        val COUNTRIES = listOf(
            Country(isoCode = "MA", name = "Morocco", callingCode = "212"),
            Country(isoCode = "FR", name = "France", callingCode = "33")
        )
    }
}
