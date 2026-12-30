package com.drivepro.app.presentation.onboarding.steps

import androidx.compose.runtime.Composable
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.app_name
import com.drivepro.app.resources.ic_launcher_monochrome
import com.drivepro.app.resources.onboarding_files_live_own_private
import com.drivepro.app.resources.onboarding_get_started
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import com.drivepro.app.presentation.onboarding.components.OnboardingPage
import com.drivepro.app.presentation.onboarding.components.BigButton

@Composable
internal fun WelcomeStep(onContinue: () -> Unit) {
    OnboardingPage(
        iconPainter = painterResource(Res.drawable.ic_launcher_monochrome),
        title = stringResource(Res.string.app_name),
        description = stringResource(Res.string.onboarding_files_live_own_private)
    ) {
        BigButton(label = stringResource(Res.string.onboarding_get_started), onClick = onContinue)
    }
}
