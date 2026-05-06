package com.example.casodeuso.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.casodeuso.ui.viewmodel.MealState
import com.example.casodeuso.ui.viewmodel.MealViewModel

@Composable
fun SearchScreen(viewModel: MealViewModel, onMealClick: (String) -> Unit) {
    val query by viewModel.searchQuery.collectAsState()
    val state by viewModel.mealState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = { Text("Buscar Recetas") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            TextField(
                value = query,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Ej: Chicken, Pasta...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when (state) {
                    is MealState.Loading -> {
                        if (query.length >= 3) {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                        } else {
                            Text(
                                "Empieza a escribir para buscar (min. 3 letras)",
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                    }
                    is MealState.Success -> {
                        val meals = (state as MealState.Success).meals
                        if (meals.isEmpty()) {
                            Text("No se encontraron resultados", modifier = Modifier.align(Alignment.Center))
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                contentPadding = PaddingValues(8.dp)
                            ) {
                                items(meals) { meal ->
                                    MealItem(meal, onMealClick)
                                }
                            }
                        }
                    }
                    is MealState.Error -> {
                        Text(
                            text = (state as MealState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}
