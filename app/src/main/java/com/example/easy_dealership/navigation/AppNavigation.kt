package com.example.easy_dealership.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.easy_dealership.model.Dados
import com.example.easy_dealership.screens.CadastroScreen
import com.example.easy_dealership.screens.DetalhesScreen
import com.example.easy_dealership.screens.HomeScreen
import com.example.easy_dealership.screens.LoginScreen
import com.example.easy_dealership.screens.PatioScreen
import com.example.easy_dealership.screens.VeiculosScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()


    LaunchedEffect(Dados.sessaoExpirada) {
        if (Dados.sessaoExpirada) {
            Dados.sessaoExpirada = false
            navController.navigate("login") { popUpTo("home") { inclusive = true } }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") { LoginScreen(navController) }
        composable("home") { HomeScreen(navController) }
        composable("veiculos") { VeiculosScreen(navController) }
        composable("patio") { PatioScreen(navController) }
        composable("cadastro") { CadastroScreen(navController) }
        composable("detalhes/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            DetalhesScreen(navController, id)
        }
    }
}
