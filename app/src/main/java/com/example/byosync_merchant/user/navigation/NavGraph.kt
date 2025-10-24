package com.example.byosync_merchant.user.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.example.byosync_merchant.user.presentation.*
import com.example.byosync_merchant.user.viewmodels.*
import com.example.byosyncuser.navigation.Screen_User

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.userNavGraph(
    rootNavController: NavHostController,
    startDestination: String = Screen_User.Auth.route
) {
    navigation(
        startDestination = startDestination,
        route = "user_nav"
    ) {

        // Auth
        composable(Screen_User.Auth.route) {
            val phoneViewModel: PhoneViewModel = hiltViewModel()
            AuthScreen(
                navController = rootNavController,
                phoneViewModel = phoneViewModel
            )
        }

        // Registration (with phone argument)
        composable(Screen_User.Registration.route) { backStackEntry ->
            val phone = backStackEntry.arguments?.getString("phone") ?: ""
            val registrationViewModel: RegistrationViewModel = hiltViewModel()
            RegistrationScreen(
                navController = rootNavController,
                registrationViewModel = registrationViewModel,
                phoneNumber = phone
            )
        }

        // ✅ MAIN user area — same concept as MerchantMainScaffold
        composable(Screen_User.Main.route) {
            UserMainScaffold(rootNavController)
        }
    }
}

