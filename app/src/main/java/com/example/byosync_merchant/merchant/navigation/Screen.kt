package com.example.byosync_merchant.merchant.navigation

sealed class Screen(val route: String) {
    // App-level routes
    object Splash : Screen("splash")
    object Auth : Screen("auth")

    // Main navigation graph route
    object Main : Screen("main_graph")

    // Screens within the main graph
    object Dashboard : Screen("dashboard")
    object Transaction : Screen("transaction")
    object Profile : Screen("profile")

    object FaceRegistration : Screen("face_registration") // ✅ New

    object LinkedDevices : Screen("linked_devices")

    object Scan : Screen("scan/{amount}") {
        fun createRoute(amount: String) = "scan/$amount"
    }

    object PaymentSuccess : Screen("payment_success/{amount}/{userName}") {
        fun createRoute(amount: Double, userName: String) = "payment_success/$amount/$userName"
    }
}
