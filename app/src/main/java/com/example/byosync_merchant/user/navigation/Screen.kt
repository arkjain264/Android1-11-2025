package com.example.byosync_merchant.user.navigation

sealed class Screen_User(val route: String) {

    // 🔹 App-level routes (user-prefixed)
    object Splash : Screen_User("user_splash")
    object Auth : Screen_User("user_auth")

    // 🔹 Main navigation graph route
    object Main : Screen_User("user_main_graph")

    // 🔹 Screens within the main graph
    object Home : Screen_User("user_home")
    object Transaction : Screen_User("user_transaction")
    object Profile : Screen_User("user_profile")

    // 🔹 Face Registration
    object FaceRegistration : Screen_User("user_face_registration")

    // 🔹 Linked Devices
    object LinkedDevices : Screen_User("user_linked_devices")

    // 🔹 Scan Screen (dynamic route)
    object Scan : Screen_User("user_scan/{amount}") {
        fun createRoute(amount: String) = "user_scan/$amount"
    }

    // 🔹 Payment Success Screen (dynamic route)
    object PaymentSuccess : Screen_User("user_payment_success/{amount}/{merchantName}") {
        fun createRoute(amount: Double, merchantName: String) =
            "user_payment_success/$amount/$merchantName"
    }

    // 🔹 (Optional) Consent or Additional onboarding screens
    object Consent : Screen_User("user_consent")

    // 🔹 (Optional) Registration Form (if OTP passes phone param)
    object Registration : Screen_User("user_registration/{phone}") {
        fun createRoute(phone: String) = "user_registration/$phone"
    }
}
