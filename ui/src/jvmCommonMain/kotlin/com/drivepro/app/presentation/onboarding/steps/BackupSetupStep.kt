package com.drivepro.app.presentation.onboarding.steps

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.backup
import com.drivepro.app.resources.onboarding_choose_what_back_change
import com.drivepro.app.resources.onboarding_section_behavior
import com.drivepro.app.resources.onboarding_section_folders
import com.drivepro.app.resources.onboarding_toggle_auto_backup
import com.drivepro.app.resources.onboarding_toggle_camera
import com.drivepro.app.resources.onboarding_toggle_movies
import com.drivepro.app.resources.onboarding_toggle_pictures
import com.drivepro.app.resources.onboarding_toggle_wifi_only
import org.jetbrains.compose.resources.stringResource
import com.drivepro.app.presentation.onboarding.OnboardingUiState
import com.drivepro.app.presentation.onboarding.components.OnboardingPage
import com.drivepro.app.presentation.onboarding.components.SectionLabel
import com.drivepro.app.presentation.onboarding.components.ToggleCard
import com.drivepro.app.presentation.onboarding.components.BigButton
import androidx.compose.material.icons.filled.CloudDone

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun BackupSetupStep(
    state: OnboardingUiState,
    onDcim: (Boolean) -> Unit,
    onPictures: (Boolean) -> Unit,
    onMovies: (Boolean) -> Unit,
    onAutoBackup: (Boolean) -> Unit,
    onWifiOnly: (Boolean) -> Unit,
    onFinish: () -> Unit,
    finishing: Boolean
) {
    OnboardingPage(
        icon = Icons.Filled.CloudDone,
        title = stringResource(Res.string.backup),
        description = stringResource(Res.string.onboarding_choose_what_back_change)
    ) {
        SectionLabel(stringResource(Res.string.onboarding_section_folders))
        if (state.cameraFolderAvailable) {
            ToggleCard(stringResource(Res.string.onboarding_toggle_camera), state.backupDcim, onDcim)
        }
        ToggleCard(
            stringResource(Res.string.onboarding_toggle_pictures),
            state.backupPictures,
            onPictures
        )
        ToggleCard(stringResource(Res.string.onboarding_toggle_movies), state.backupMovies, onMovies)

        Spacer(Modifier.height(16.dp))
        SectionLabel(stringResource(Res.string.onboarding_section_behavior))
        ToggleCard(
            stringResource(Res.string.onboarding_toggle_auto_backup),
            state.autoBackupEnabled,
            onAutoBackup
        )
        if (state.backupConditionsAvailable) {
            ToggleCard(
                stringResource(Res.string.onboarding_toggle_wifi_only),
                state.wifiOnly,
                onWifiOnly
            )
        }

        Spacer(Modifier.height(32.dp))
        BigButton(
            label = if (finishing) "Syncing your drive…" else "Finish setup",
            onClick = onFinish,
            enabled = !finishing,
            loading = finishing
        )
    }
}
