package com.example.casodeuso.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.casodeuso.data.model.Category
import com.example.casodeuso.data.model.Meal
import com.example.casodeuso.data.model.MealDetail
import com.example.casodeuso.data.repository.MealRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

sealed class CategoryState {
    object Loading : CategoryState()
    data class Success(val categories: List<Category>) : CategoryState()
    data class Error(val message: String) : CategoryState()
}

sealed class MealState {
    object Loading : MealState()
    data class Success(val meals: List<Meal>) : MealState()
    data class Error(val message: String) : MealState()
}

sealed class MealDetailState {
    object Loading : MealDetailState()
    data class Success(val meal: MealDetail) : MealDetailState()
    data class Error(val message: String) : MealDetailState()
}

@OptIn(FlowPreview::class)
class MealViewModel(private val repository: MealRepository) : ViewModel() {

    private val _categoryState = MutableStateFlow<CategoryState>(CategoryState.Loading)
    val categoryState: StateFlow<CategoryState> = _categoryState.asStateFlow()

    private val _mealState = MutableStateFlow<MealState>(MealState.Loading)
    val mealState: StateFlow<MealState> = _mealState.asStateFlow()

    private val _detailState = MutableStateFlow<MealDetailState>(MealDetailState.Loading)
    val detailState: StateFlow<MealDetailState> = _detailState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        _categoryState.value = CategoryState.Error(throwable.message ?: "Unknown error")
        _mealState.value = MealState.Error(throwable.message ?: "Unknown error")
        _detailState.value = MealDetailState.Error(throwable.message ?: "Unknown error")
    }

    init {
        getCategories()
        setupSearch()
    }

    fun getCategories() {
        viewModelScope.launch(exceptionHandler) {
            _categoryState.value = CategoryState.Loading
            val response = repository.getCategories()
            _categoryState.value = CategoryState.Success(response.categories)
        }
    }

    fun getMealsByCategory(category: String) {
        viewModelScope.launch(exceptionHandler) {
            _mealState.value = MealState.Loading
            val response = repository.getMealsByCategory(category)
            _mealState.value = MealState.Success(response.meals)
        }
    }

    fun getMealDetails(mealId: String) {
        viewModelScope.launch(exceptionHandler) {
            _detailState.value = MealDetailState.Loading
            val response = repository.getMealDetails(mealId)
            val meal = response.meals.firstOrNull()
            if (meal != null) {
                _detailState.value = MealDetailState.Success(meal)
            } else {
                _detailState.value = MealDetailState.Error("Meal not found")
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private fun setupSearch() {
        _searchQuery
            .debounce(500)
            .distinctUntilChanged()
            .filter { it.length >= 3 }
            .onEach { query ->
                searchMeals(query)
            }
            .launchIn(viewModelScope)
    }

    private suspend fun searchMeals(query: String) {
        viewModelScope.launch(exceptionHandler) {
            _mealState.value = MealState.Loading
            val response = repository.searchMeals(query)
            _mealState.value = MealState.Success(response.meals ?: emptyList())
        }
    }
}
