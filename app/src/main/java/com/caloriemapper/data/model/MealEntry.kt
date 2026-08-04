package com.caloriemapper.data.model

import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Serializable
data class MealEntry(
    val id: Long,
    val name: String,
    val emoji: String,
    val colorIndex: Int,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val dateString: String,   // ISO yyyy-MM-dd
    val timeString: String,   // HH:mm
) {
    val displayTime: String
        get() {
            return try {
                val t = LocalTime.parse(timeString, DateTimeFormatter.ofPattern("HH:mm"))
                t.format(DateTimeFormatter.ofPattern("h:mm a"))
            } catch (e: Exception) { timeString }
        }
}

@Serializable
data class DailyGoals(
    val calorieGoal: Int = 2000,
    val proteinGoalG: Int = 150,
    val carbsGoalG: Int = 250,
    val fatGoalG: Int = 65,
)

val MEAL_EMOJIS = listOf("🍎","🥗","🍳","🌮","🍱","🥩","🍝","🥪","🍜","🍕","🥑","🍫","🍌","🥛","🥜","🍗")

data class ColorOption(val background: Long, val accent: Long)

val MEAL_COLORS = listOf(
    ColorOption(0xFFFFE5E5, 0xFFFF6B6B),
    ColorOption(0xFFE0FAF8, 0xFF4ECDC4),
    ColorOption(0xFFFFF9DC, 0xFFF59E0B),
    ColorOption(0xFFEDE9FE, 0xFFA78BFA),
    ColorOption(0xFFDBEAFE, 0xFF60A5FA),
    ColorOption(0xFFF0FDF4, 0xFF84CC16),
    ColorOption(0xFFFCE7F3, 0xFFF472B6),
    ColorOption(0xFFFFF0E5, 0xFFFB923C),
)

val QUICK_FOODS = listOf(
    MealTemplate("Banana", "🍌", 89, 1, 23, 0),
    MealTemplate("Greek Yogurt", "🥛", 100, 10, 6, 0),
    MealTemplate("Almonds (28g)", "🥜", 164, 6, 6, 14),
    MealTemplate("Chicken Breast", "🍗", 165, 31, 0, 4),
    MealTemplate("Avocado", "🥑", 160, 2, 9, 15),
    MealTemplate("Brown Rice (cup)", "🍚", 215, 5, 45, 2),
)

data class MealTemplate(
    val name: String,
    val emoji: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
)
