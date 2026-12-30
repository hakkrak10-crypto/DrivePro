package com.drivepro.app.presentation.settings.sections

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.drivepro.app.core.telegram.TelegramConnectionState
import com.drivepro.app.presentation.settings.SettingsClickRow
import com.drivepro.app.presentation.settings.SettingsGroup
import com.drivepro.app.presentation.settings.SettingsUiState
import com.drivepro.app.presentation.settings.SettingsViewModel
import com.drivepro.app.presentation.settings.components.AccountHeader
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.common_storage_channels
import com.drivepro.app.resources.rebuild_indexed_files
import com.drivepro.app.resources.settings_account_premium
import com.drivepro.app.resources.settings_log
import com.drivepro.app.resources.settings_reading_channel
import com.drivepro.app.resources.settings_rebuild_index_telegram
import com.drivepro.app.resources.settings_removes_session_stored_api
import com.drivepro.app.resources.settings_restores_file_list
import com.drivepro.app.resources.settings_state_connected
import com.drivepro.app.resources.settings_state_connecting
import com.drivepro.app.resources.settings_state_syncing
import com.drivepro.app.resources.settings_state_waiting_network
import com.drivepro.app.resources.settings_switch_drives_create_another
import com.drivepro.app.resources.settings_telegram_account
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AccountSection(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onPickChannel: () -> Unit,
    onLogout: () -> Unit
) {
    val indexedSoFar by viewModel.indexedSoFar.collectAsStateWithLifecycle()

    AccountHeader(
        photoPath = state.user?.photoPath,
        name = state.user?.let {
            listOf(it.firstName, it.lastName).filter(String::isNotBlank).joinToString(" ")
        } ?: stringResource(Res.string.settings_telegram_account),
        details = buildString {
            state.user?.phoneNumber?.let { append("+$it · ") }
            append(
                when (state.connection) {
                    TelegramConnectionState.READY -> stringResource(Res.string.settings_state_connected)
                    TelegramConnectionState.UPDATING -> stringResource(Res.string.settings_state_syncing)
                    TelegramConnectionState.CONNECTING -> stringResource(Res.string.settings_state_connecting)
                    TelegramConnectionState.WAITING_FOR_NETWORK ->
                        stringResource(Res.string.settings_state_waiting_network)
                }
            )

            if (state.user?.isPremium == true) {
                append(" · ")
                append(stringResource(Res.string.settings_account_premium))
            }
        }
    )

    SettingsGroup {
        add {
            SettingsClickRow(
                icon = Icons.Filled.Sync,
                title = stringResource(Res.string.settings_rebuild_index_telegram),
                subtitle = when {
                    state.syncing && indexedSoFar > 0 -> pluralStringResource(
                        Res.plurals.rebuild_indexed_files,
                        indexedSoFar,
                        indexedSoFar
                    )

                    state.syncing -> stringResource(Res.string.settings_reading_channel)
                    else -> stringResource(Res.string.settings_restores_file_list)
                },
                onClick = { if (!state.syncing) viewModel.resync() },
                trailing = if (state.syncing) {
                    { LoadingIndicator(modifier = Modifier.size(24.dp)) }
                } else null
            )
        }

        add {
            SettingsClickRow(
                icon = Icons.Filled.Storage,
                title = stringResource(Res.string.common_storage_channels),
                subtitle = stringResource(Res.string.settings_switch_drives_create_another),
                onClick = onPickChannel
            )
        }

        add {
            SettingsClickRow(
                icon = Icons.AutoMirrored.Filled.Logout,
                title = stringResource(Res.string.settings_log),
                subtitle = stringResource(Res.string.settings_removes_session_stored_api),
                titleColor = MaterialTheme.colorScheme.error,
                onClick = onLogout
            )
        }
    }
}
