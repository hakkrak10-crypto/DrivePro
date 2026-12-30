package com.drivepro.app.presentation.navigation

import org.jetbrains.compose.resources.StringResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.drivepro.app.resources.Res
import com.drivepro.app.resources.nav_files
import com.drivepro.app.resources.nav_gallery
import com.drivepro.app.resources.nav_home
import com.drivepro.app.resources.nav_settings

enum class TopLevelDestination(
    val route: Route,
    val labelRes: StringResource,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    HOME(Route.Home, Res.string.nav_home, Icons.Outlined.Home, Icons.Filled.Home),
    FILES(Route.Files(), Res.string.nav_files, Icons.Outlined.Folder, Icons.Filled.Folder),
    GALLERY(
        Route.Gallery,
        Res.string.nav_gallery,
        Icons.Outlined.PhotoLibrary,
        Icons.Filled.PhotoLibrary
    ),
    SETTINGS(Route.Settings, Res.string.nav_settings, Icons.Outlined.Settings, Icons.Filled.Settings)
}
