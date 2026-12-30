package com.drivepro.app.presentation.onboarding.components

import androidx.compose.runtime.Composable

/** Returns a reader for the system clipboard as plain text, or null when it holds anything else. */
@Composable
internal expect fun rememberClipboardReader(): () -> String?
