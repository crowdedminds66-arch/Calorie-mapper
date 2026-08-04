package com.caloriemapper.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.caloriemapper.data.model.*
import com.caloriemapper.data.repository.MealRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class CalorieViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = MealRepository(application)

    val allMeals: StateFlow<List<MealEntry>> = repo.meals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val goals: StateFlow<DailyGoals> = repo.goals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyGoals())

    // Real streak: count of consecutive days (ending today, or yesterday if
    // today has no entries yet) that have at least one logged meal.
    val streak: StateFlow<Int> = allMeals.map { meals ->
        computeStreak(meals)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private fun computeStreak(meals: List<MealEntry>): Int {
        if (meals.isEmpty()) return 0
        val loggedDates = meals.mapNotNull { runCatching { LocalDate.parse(it.dateString) }.getOrNull() }.toSet()
        var date = LocalDate.now()
        if (date !in loggedDates) {
            date = date.minusDays(1)
            if (date !in loggedDates) return 0
        }
        var count = 0
        while (date in loggedDates) {
            count++
            date = date.minusDays(1)
        }
        return count
    }

    val todayMeals: StateFlow<List<MealEntry>> = allMeals.map { meals ->
        val today = LocalDate.now().toString()
        meals.filter { it.dateString == today }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todaySummary: StateFlow<DailySummary> = todayMeals.combine(goals) { meals, g ->
        DailySummary(
            calories = meals.sumOf { it.calories },
            protein = meals.sumOf { it.proteinG },
            carbs = meals.sumOf { it.carbsG },
            fat = meals.sumOf { it.fatG },
            calorieGoal = g.calorieGoal,
            proteinGoal = g.proteinGoalG,
            carbsGoal = g.carbsGoalG,
            fatGoal = g.fatGoalG,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailySummary())

    fun addMeal(
        name: String,
        emoji: String,
        colorIndex: Int,
        calories: Int,
        protein: Int,
        carbs: Int,
        fat: Int,
    ) {
        viewModelScope.launch {
            val now = LocalTime.now()
            repo.addMeal(
                MealEntry(
                    id = System.currentTimeMillis(),
                    name = name,
                    emoji = emoji,
                    colorIndex = colorIndex,
                    calories = calories,
                    proteinG = protein,
                    carbsG = carbs,
                    fatG = fat,
                    dateString = LocalDate.now().toString(),
                    timeString = now.format(DateTimeFormatter.ofPattern("HH:mm")),
                )
            )
        }
    }

    fun addQuickMeal(template: MealTemplate) {
        addMeal(
            name = template.name,
            emoji = template.emoji,
            colorIndex = (0 until MEAL_COLORS.size).random(),
            calories = template.calories,
            protein = template.proteinG,
            carbs = template.carbsG,
            fat = template.fatG,
        )
    }

    fun deleteMeal(id: Long) {
        viewModelScope.launch { repo.deleteMeal(id) }
    }

    fun updateGoals(goals: DailyGoals) {
        viewModelScope.launch { repo.updateGoals(goals) }
    }
}

data class DailySummary(
    val calories: Int = 0,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fat: Int = 0,
    val calorieGoal: Int = 2000,
    val proteinGoal: Int = 150,
    val carbsGoal: Int = 250,
    val fatGoal: Int = 65,
) {
    val remaining get() = (calorieGoal - calories).coerceAtLeast(0)
    val caloriePct get() = (calories.toFloat() / calorieGoal).coerceIn(0f, 1f)
    val proteinPct get() = (protein.toFloat() / proteinGoal).coerceIn(0f, 1f)
    val carbsPct get() = (carbs.toFloat() / carbsGoal).coerceIn(0f, 1f)
    val fatPct get() = (fat.toFloat() / fatGoal).coerceIn(0f, 1f)
}
