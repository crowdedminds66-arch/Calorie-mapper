package com.caloriemapper.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.caloriemapper.data.model.DailyGoals
import com.caloriemapper.data.model.MealEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "calorie_mapper")

class MealRepository(private val context: Context) {

    private val gson = Gson()

    companion object {
        private val MEALS_KEY = stringPreferencesKey("meals")
        private val GOALS_KEY = stringPreferencesKey("goals")
    }

    val meals: Flow<List<MealEntry>> = context.dataStore.data.map { prefs ->
        val json = prefs[MEALS_KEY] ?: return@map emptyList()
        val type = object : TypeToken<List<MealEntry>>() {}.type
        gson.fromJson(json, type) ?: emptyList()
    }

    val goals: Flow<DailyGoals> = context.dataStore.data.map { prefs ->
        val json = prefs[GOALS_KEY] ?: return@map DailyGoals()
        gson.fromJson(json, DailyGoals::class.java) ?: DailyGoals()
    }

    suspend fun addMeal(meal: MealEntry) {
        context.dataStore.edit { prefs ->
            val current = run {
                val json = prefs[MEALS_KEY] ?: return@run mutableListOf<MealEntry>()
                val type = object : TypeToken<MutableList<MealEntry>>() {}.type
                gson.fromJson<MutableList<MealEntry>>(json, type) ?: mutableListOf()
            }
            current.add(meal)
            prefs[MEALS_KEY] = gson.toJson(current)
        }
    }

    suspend fun deleteMeal(id: Long) {
        context.dataStore.edit { prefs ->
            val current = run {
                val json = prefs[MEALS_KEY] ?: return@run mutableListOf<MealEntry>()
                val type = object : TypeToken<MutableList<MealEntry>>() {}.type
                gson.fromJson<MutableList<MealEntry>>(json, type) ?: mutableListOf()
            }
            current.removeAll { it.id == id }
            prefs[MEALS_KEY] = gson.toJson(current)
        }
    }

    suspend fun updateGoals(goals: DailyGoals) {
        context.dataStore.edit { prefs ->
            prefs[GOALS_KEY] = gson.toJson(goals)
        }
    }
}
