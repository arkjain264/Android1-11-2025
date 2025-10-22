package com.example.byosync_merchant.user.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.example.byosync_merchant.merchant.presentation.SplashScreen
import com.example.byosync_merchant.user.presentation.*
import com.example.byosync_merchant.user.viewmodels.*

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.userNavGraph(rootNavController: NavHostController) {

    navigation(
        startDestination = "user_auth",
        route = "user_nav"
    ) {
        composable("user_splash") {
            SplashScreen(navController = rootNavController)
        }

        composable("user_auth") {
            val phoneViewModel: PhoneViewModel = hiltViewModel()
            AuthScreen(navController = rootNavController, phoneViewModel = phoneViewModel)
        }

        composable("user_registration/{phone}") { backStackEntry ->
            val phone = backStackEntry.arguments?.getString("phone") ?: ""
            val registrationViewModel: RegistrationViewModel = hiltViewModel()
            RegistrationScreen(
                navController = rootNavController,
                registrationViewModel = registrationViewModel,
                phoneNumber = phone
            )
        }




        navigation(startDestination = "user_home", route = "user_main") {
            composable("user_home") { HomeScreen(navController = rootNavController) }
            composable("user_profile") {
                val profileViewModel: ProfileViewModel = hiltViewModel()
                ProfileScreen(navController = rootNavController, viewModel = profileViewModel)
            }
        }
    }
}
