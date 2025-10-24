package com.example.byosyncuser.navigation


sealed class Screen_User(val route: String) {
    // App-level routes
    object Splash : Screen_User("splash")
    object Auth: Screen_User("auth")
    object Registration : Screen_User("registration/{phone}") {
        fun createRoute(phone: String) = "registration/$phone"
    }
    object Consent : Screen_User("consent")



    // Main navigation graph route
    object Main : Screen_User("main_graph")

    // Screens within the main graph
    object HomeScreen : Screen_User("HomeScreen")
    object Transaction : Screen_User("transaction")
    object Profile : Screen_User("profile")

    object FaceRegistration : Screen_User("face_registration")

    object LinkedDevices : Screen_User("linked_devices")

    object Scan : Screen_User("scan/{amount}") {
        fun createRoute(amount: String) = "scan/$amount"
    }

    object PaymentSuccess : Screen_User("payment_success/{amount}/{userName}") {
        fun createRoute(amount: Double, userName: String) = "payment_success/$amount/$userName"
    }
}
