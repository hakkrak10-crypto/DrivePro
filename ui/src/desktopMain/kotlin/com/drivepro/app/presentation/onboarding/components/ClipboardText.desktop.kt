package com.drivepro.app.presentation.onboarding.components

import androidx.compose.runtime.Composable
import java.awt.Toolkit
import java.awt.datatransfer.DataFlavor

@Composable
internal actual fun rememberClipboardReader(): () -> String? = {
    runCatching {
        Toolkit.getDefaultToolkit().systemClipboard.getData(DataFlavor.stringFlavor) as? String
    }.getOrNull()
}
