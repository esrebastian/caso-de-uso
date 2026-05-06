package com.example.casodeuso.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.casodeuso.ui.viewmodel.MealDetailState
import com.example.casodeuso.ui.viewmodel.MealViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealDetailScreen(
    mealId: String,
    viewModel: MealViewModel,
    onBack: () -> Unit,
    onFavoriteClick: (String, String) -> Unit
) {
    val state by viewModel.detailState.collectAsState()

    LaunchedEffect(mealId) {
        viewModel.getMealDetails(mealId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Plato") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (state is MealDetailState.Success) {
                        val meal = (state as MealDetailState.Success).meal
                        IconButton(onClick = { onFavoriteClick(meal.idMeal, meal.strMeal) }) {
                            Icon(Icons.Default.Favorite, contentDescription = "Favorite")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (state) {
                is MealDetailState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is MealDetailState.Success -> {
                    val meal = (state as MealDetailState.Success).meal
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        AsyncImage(
                            model = meal.strMealThumb,
                            contentDescription = meal.strMeal,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = meal.strMeal, style = MaterialTheme.typography.headlineMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Category: ${meal.strCategory}", style = MaterialTheme.typography.bodyLarge)
                            Text(text = "Area: ${meal.strArea}", style = MaterialTheme.typography.bodyLarge)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "Instructions", style = MaterialTheme.typography.titleMedium)
                            Text(text = meal.strInstructions, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                is MealDetailState.Error -> {
                    Text(
                        text = (state as MealDetailState.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}
