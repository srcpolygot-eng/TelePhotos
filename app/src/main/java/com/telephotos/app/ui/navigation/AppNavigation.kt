package com.telephotos.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.telephotos.app.ui.gallery.GalleryScreen
import com.telephotos.app.ui.onboarding.OnboardingScreen
import com.telephotos.app.ui.settings.SettingsScreen
import com.telephotos.app.ui.viewer.ViewerScreen

object Routes {
    const val ONBOARDING = "onboarding"
    const val GALLERY = "gallery"
    const val VIEWER = "viewer/{mediaId}"
    const val SETTINGS = "settings"

    fun viewerRoute(mediaId: Long) = "viewer/$mediaId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.ONBOARDING
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onSetupComplete = {
                    navController.navigate(Routes.GALLERY) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.GALLERY) {
            GalleryScreen(
                onMediaClick = { mediaId ->
                    navController.navigate(Routes.viewerRoute(mediaId))
                },
                onSettingsClick = {
                    navController.navigate(Routes.SETTINGS)
                }
            )
        }
        composable(Routes.VIEWER) { backStackEntry ->
            val mediaId = backStackEntry.arguments?.getString("mediaId")?.toLongOrNull() ?: return@composable
            ViewerScreen(
                mediaId = mediaId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
