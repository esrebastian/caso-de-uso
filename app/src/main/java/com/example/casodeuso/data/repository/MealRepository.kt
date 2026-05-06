package com.example.casodeuso.data.repository

import com.example.casodeuso.data.network.MealApiService

class MealRepository(private val api: MealApiService) {
    suspend fun getCategories() = api.getCategories()
    suspend fun getMealsByCategory(category: String) = api.getMealsByCategory(category)
    suspend fun getMealDetails(mealId: String) = api.getMealDetails(mealId)
    suspend fun searchMeals(query: String) = api.searchMeals(query)
}
