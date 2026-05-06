package com.example.casodeuso.data.model

data class MealResponse(val meals: List<Meal>)

data class Meal(
    val strMeal: String,
    val strMealThumb: String,
    val idMeal: String
)

data class CategoryResponse(val categories: List<Category>)

data class Category(
    val idCategory: String,
    val strCategory: String,
    val strCategoryThumb: String,
    val strCategoryDescription: String
)

data class MealDetailResponse(val meals: List<MealDetail>)

data class MealDetail(
    val idMeal: String,
    val strMeal: String,
    val strInstructions: String,
    val strMealThumb: String,
    val strCategory: String,
    val strArea: String,
    val strYoutube: String? = null
)
