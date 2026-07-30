package com.hkm.shotsnap.ui.navigation

sealed class Screen(val route: String) {
    data object Gallery : Screen("gallery")
    data object Camera : Screen("camera")
    data object Detail : Screen("detail/{captureId}") {
        fun createRoute(captureId: Long) = "detail/$captureId"
    }
    data object Settings : Screen("settings")
}