package com.hkm.shotsnap.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.hkm.shotsnap.domain.repository.CaptureRepository
import com.hkm.shotsnap.domain.repository.SettingsRepository
import com.hkm.shotsnap.ui.screens.camera.CameraScreen
import com.hkm.shotsnap.ui.screens.detail.DetailScreen
import com.hkm.shotsnap.ui.screens.gallery.GalleryScreen
import com.hkm.shotsnap.ui.screens.settings.SettingsScreen
import java.io.File

@Composable
fun ShotSnapNavHost(
    navController: NavHostController,
    captureRepository: CaptureRepository,
    settingsRepository: SettingsRepository,
    filesDir: File
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Gallery.route
    ) {
        composable(Screen.Gallery.route) {
            GalleryScreen(
                captureRepository = captureRepository,
                settingsRepository = settingsRepository,
                onCaptureClick = { captureId ->
                    navController.navigate(Screen.Detail.createRoute(captureId))
                },
                onCameraClick = {
                    navController.navigate(Screen.Camera.route)
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.Camera.route) {
            CameraScreen(
                captureRepository = captureRepository,
                settingsRepository = settingsRepository,
                filesDir = filesDir,
                onBack = { navController.popBackStack() },
                onCaptureComplete = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("captureId") { type = NavType.LongType })
        ) { backStackEntry ->
            val captureId = backStackEntry.arguments?.getLong("captureId") ?: return@composable
            DetailScreen(
                captureId = captureId,
                captureRepository = captureRepository,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                settingsRepository = settingsRepository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}