package com.example.videoeditingapp

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.videoeditingapp.ui.screens.*
import com.example.videoeditingapp.ui.theme.VideoEditingAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VideoEditingAppTheme {
                VideoEditingApp()
            }
        }
    }
}

@Composable
fun VideoEditingApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLoginSuccess = { navController.navigate("home") },
                onNavigateToSignUp = { navController.navigate("signup") }
            )
        }
        composable("signup") {
            SignUpScreen(
                onSignUpSuccess = { navController.navigate("home") },
                onNavigateToLogin = { navController.navigate("login") }
            )
        }
        composable("home") {
            HomeScreen(
                onVideoSelected = { uri ->
                    val encodedUri = Uri.encode(uri.toString())
                    navController.navigate("video_editor/$encodedUri")
                },
                onImageSelected = { uri ->
                    val encodedUri = Uri.encode(uri.toString())
                    navController.navigate("image_editor/$encodedUri")
                },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = "video_editor/{videoUri}",
            arguments = listOf(navArgument("videoUri") { type = NavType.StringType })
        ) { backStackEntry ->
            val videoUri = Uri.parse(Uri.decode(backStackEntry.arguments?.getString("videoUri")))
            VideoEditorScreen(videoUri = videoUri, onBack = { navController.popBackStack() })
        }
        composable(
            route = "image_editor/{imageUri}",
            arguments = listOf(navArgument("imageUri") { type = NavType.StringType })
        ) { backStackEntry ->
            val imageUri = Uri.parse(Uri.decode(backStackEntry.arguments?.getString("imageUri")))
            ImageEditorScreen(imageUri = imageUri, onBack = { navController.popBackStack() })
        }
    }
}
