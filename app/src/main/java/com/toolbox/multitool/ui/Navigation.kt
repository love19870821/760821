package com.toolbox.multitool.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.toolbox.multitool.ui.home.HomeScreen
import com.toolbox.multitool.ui.image.ImageToolboxScreen
import com.toolbox.multitool.ui.settings.SettingsScreen
import com.toolbox.multitool.ui.utilities.UtilitiesScreen
import com.toolbox.multitool.ui.video.VideoToolboxScreen

object Routes {
    const val HOME = "home"
    const val IMAGE = "image"
    const val VIDEO = "video"
    const val UTILITIES = "utilities"
    const val SETTINGS = "settings"
}

@Composable
fun NavigationRoot(modifier: Modifier = Modifier, navController: NavHostController = rememberNavController()) {
    NavHost(modifier = modifier, navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onImage = { navController.navigate(Routes.IMAGE) },
                onVideo = { navController.navigate(Routes.VIDEO) },
                onUtilities = { navController.navigate(Routes.UTILITIES) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.IMAGE) {
            ImageToolboxScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.VIDEO) {
            VideoToolboxScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.UTILITIES) {
            UtilitiesScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
