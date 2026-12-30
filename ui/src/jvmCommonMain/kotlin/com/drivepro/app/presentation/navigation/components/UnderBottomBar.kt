package com.drivepro.app.presentation.navigation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.drivepro.app.presentation.navigation.LocalBottomBarInset
import com.drivepro.app.presentation.navigation.LocalBottomBarHeight

/** Read per screen, so an outgoing screen's padding stays steady while it animates away. */
@Composable
internal fun UnderBottomBar(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalBottomBarInset provides LocalBottomBarHeight.current,
        content = content
    )
}
