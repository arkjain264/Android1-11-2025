package com.example.byosync_merchant.merchant.navigation

sealed class Screen(val route: String) {

    // 🟩 Registration and Consent routes
    object Consent : Screen("merchant_consent")
    object Register : Screen("merchant_register")


    // App-level routes (merchant-prefixed)
    object Splash : Screen("merchant_splash")
    object Auth : Screen("merchant_auth")

    // Main navigation graph route
    object Main : Screen("merchant_main_graph")

    // Screens within the main graph
    object Dashboard : Screen("merchant_dashboard")
    object Transaction : Screen("merchant_transaction")
    object Profile : Screen("merchant_profile")

    // New Face Registration
    object FaceRegistration : Screen("merchant_face_registration")

    object LinkedDevices : Screen("merchant_linked_devices")

    object Scan : Screen("merchant_scan/{amount}") {
        fun createRoute(amount: String) = "merchant_scan/$amount"
    }

    object PaymentSuccess : Screen("merchant_payment_success/{amount}/{userName}") {
        fun createRoute(amount: Double, userName: String) =
            "merchant_payment_success/$amount/$userName"
    }

    object ConfirmPayment : Screen("confirm_payment/{amount}") {
        fun createRoute(amount: Double) = "confirm_payment/$amount"
    }

}
