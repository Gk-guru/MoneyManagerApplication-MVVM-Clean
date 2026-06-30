package com.example.moneyguru.presentation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.moneyguru.presentation.chat.ChatScreen
import com.example.moneyguru.presentation.chat.ChatListScreen
//import com.example.moneyguru.presentation.auth.chat.ChatListScreen
//import com.example.moneyguru.presentation.auth.chat.ChatScreen
import com.example.moneyguru.presentation.profile.EditProfile
//import com.example.moneyguru.pages.FCMessaging
import com.example.moneyguru.presentation.home.HomeScreen
import com.example.moneyguru.presentation.auth.LoginScreen
import com.example.moneyguru.presentation.profile.ProfileScreen
import com.example.moneyguru.presentation.scheduling.SchedulingScreen
import com.example.moneyguru.presentation.scheduling.SchedulingTask
import com.example.moneyguru.presentation.auth.SignupScreen
import com.example.moneyguru.presentation.auth.AuthViewModel
import com.example.moneyguru.presentation.chat.ChatViewModel

@Composable
fun Navigator() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val chatViewModel: ChatViewModel = viewModel()

    NavHost(navController = navController, startDestination = "LoginScreen") {
        composable("HomeScreen") {
            HomeScreen(navController,authViewModel)
        }
        composable("LoginScreen") {
            LoginScreen(
                onSignupClick = { navController.navigate("SignupScreen") },
                onLoginSuccess = { 
                    navController.navigate("HomeScreen") {
                        popUpTo("LoginScreen"){inclusive = true}
                    }
                },
                viewModel = authViewModel
            )
        }
        composable("SignupScreen") {
            SignupScreen(
                onBackToLogin = { navController.popBackStack() },
                onSignupSuccess = {
                    navController.navigate("HomeScreen") {
                        popUpTo("LoginScreen") { inclusive = true }
                    }
                },
                viewModel= authViewModel,
                )
        }

        composable ("ProfileScreen"){
            ProfileScreen(navController,authViewModel)
        }
        composable("EditProfileScreen") {
            EditProfile(navController,authViewModel)
        }
        composable("SchedulingScreen") {
            SchedulingScreen(navController, authViewModel)

        }
        composable ("AddSchedulingTask"){
            SchedulingTask(navController,authViewModel)
        }


        composable("ChatListScreen") {
            ChatListScreen(
                navController = navController,
                viewModel = authViewModel
            )
        }

        composable("chat/{uid}") { backStackEntry ->

            val uid = backStackEntry.arguments?.getString("uid")!!

            ChatScreen(
                navController = navController,
                receiverUid = uid,
                viewModel = chatViewModel
            )

        }

    }
}
