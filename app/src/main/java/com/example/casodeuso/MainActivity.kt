package com.example.casodeuso

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.example.casodeuso.data.network.MealApiService
import com.example.casodeuso.data.repository.MealRepository
import com.example.casodeuso.ui.screens.*
import com.example.casodeuso.ui.theme.CasoDeUsoTheme
import com.example.casodeuso.ui.viewmodel.MealViewModel
import com.example.casodeuso.ui.viewmodel.ViewModelFactory
import com.example.casodeuso.util.NotificationHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val repository = MealRepository(MealApiService.create())
        val factory = ViewModelFactory(repository)

        setContent {
            CasoDeUsoTheme {
                MainScreen(factory)
            }
        }
    }
}

@Composable
fun MainScreen(factory: ViewModelFactory) {
    val navController = rememberNavController()
    val viewModel: MealViewModel = viewModel(factory = factory)
    val context = LocalContext.current
    val notificationHelper = remember { NotificationHelper(context) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") },
                    selected = currentRoute == "categories",
                    onClick = {
                        navController.navigate("categories") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    label = { Text("Search") },
                    selected = currentRoute == "search",
                    onClick = {
                        navController.navigate("search") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                    label = { Text("Favorites") },
                    selected = currentRoute == "favorites",
                    onClick = {
                        navController.navigate("favorites") {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "categories",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("categories") {
                CategoriesScreen(viewModel) { category ->
                    navController.navigate("meals/$category")
                }
            }
            composable(
                route = "meals/{category}",
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { backStackEntry ->
                val category = backStackEntry.arguments?.getString("category") ?: ""
                MealGridScreen(
                    category = category,
                    viewModel = viewModel,
                    onMealClick = { mealId ->
                        navController.navigate("details/$mealId")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "details/{mealId}",
                arguments = listOf(navArgument("mealId") { type = NavType.StringType }),
                deepLinks = listOf(navDeepLink { uriPattern = "chefconnect://details/{mealId}" })
            ) { backStackEntry ->
                val mealId = backStackEntry.arguments?.getString("mealId") ?: ""
                MealDetailScreen(
                    mealId = mealId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onFavoriteClick = { id, name ->
                        Toast.makeText(context, "$name guardado en favoritos", Toast.LENGTH_SHORT).show()
                        notificationHelper.triggerNotification(
                            title = "¡Receta Guardada!",
                            message = "Has guardado $name en tus favoritos.",
                            mealId = id
                        )
                    }
                )
            }
            composable("search") {
                SearchScreen(viewModel) { mealId ->
                    navController.navigate("details/$mealId")
                }
            }
            composable("favorites") {
                FavoritesScreen()
            }
        }
    }
}
