package com.caloriemapper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.caloriemapper.data.model.*
import com.caloriemapper.ui.components.*
import com.caloriemapper.ui.theme.*
import com.caloriemapper.viewmodel.CalorieViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun LogScreen(viewModel: CalorieViewModel) {
    val meals by viewModel.todayMeals.collectAsStateWithLifecycle()
    val summary by viewModel.todaySummary.collectAsStateWithLifecycle()
    val streak by viewModel.streak.collectAsStateWithLifecycle()
    var showAddSheet by remember { mutableStateOf(false) }

    val gradient = Brush.linearGradient(listOf(Coral, Sun, Mint))
    val dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgCream, Color(0xFFFFF1E0), BgCream)))
    ) {
        LazyColumn(contentPadding = PaddingValues(bottom = 100.dp)) {

            // Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(gradient, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .padding(20.dp, 24.dp, 20.dp, 32.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Text("🗺️ Calorie Mapper", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(dateStr, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.85f))
                                if (streak > 0) {
                                    Spacer(Modifier.height(8.dp))
                                    StreakBadge(streak)
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            CalorieRing(consumed = summary.calories, goal = summary.calorieGoal)
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MacroPill("${summary.protein}g", "PROTEIN", Modifier.weight(1f))
                            MacroPill("${summary.carbs}g", "CARBS", Modifier.weight(1f))
                            MacroPill("${summary.fat}g", "FAT", Modifier.weight(1f))
                            MacroPill("${summary.remaining}", "LEFT", Modifier.weight(1f))
                        }
                    }
                }
            }

            // Meals list
            item {
                Text(
                    "Today's Meals",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(20.dp, 20.dp, 20.dp, 12.dp)
                )
            }

            if (meals.isEmpty()) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(32.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(88.dp)
                                .background(Brush.linearGradient(listOf(CoralLight, SunLight)), RoundedCornerShape(99.dp))
                        ) {
                            Text("🍽️", fontSize = 40.sp)
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("No meals logged yet", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.Center)
                        Text("Tap \"Log a Meal\" below to add your first one", color = TextMuted, fontSize = 13.sp, textAlign = TextAlign.Center)
                    }
                }
            } else {
                items(meals, key = { it.id }) { meal ->
                    MealCard(
                        meal = meal,
                        onDelete = { viewModel.deleteMeal(meal.id) },
                        modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp)
                    )
                }
            }

            // Add button
            item {
                Button(
                    onClick = { showAddSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(listOf(Coral, Sun)),
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                            Text("Log a Meal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddMealSheet(
            onDismiss = { showAddSheet = false },
            onSave = { name, emoji, colorIdx, kcal, p, c, f ->
                viewModel.addMeal(name, emoji, colorIdx, kcal, p, c, f)
                showAddSheet = false
            },
            onQuickAdd = { template ->
                viewModel.addQuickMeal(template)
                showAddSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMealSheet(
    onDismiss: () -> Unit,
    onSave: (String, String, Int, Int, Int, Int, Int) -> Unit,
    onQuickAdd: (MealTemplate) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf(MEAL_EMOJIS[0]) }
    var selectedColor by remember { mutableIntStateOf(0) }
    var kcal by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Color.White) {
        Column(modifier = Modifier.padding(20.dp, 0.dp, 20.dp, 32.dp)) {
            Text("Log a Meal 🍽️", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(Modifier.height(16.dp))

            // Quick add
            Text("Quick add", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = TextMuted, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QUICK_FOODS) { food ->
                    QuickFoodChip(food, onClick = { onQuickAdd(food) })
                }
            }

            Spacer(Modifier.height(16.dp))
            Divider(color = Color(0xFFF3E8D8), thickness = 2.dp)
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Meal name") },
                placeholder = { Text("e.g. Chicken salad") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Coral,
                    unfocusedBorderColor = CardBorder,
                )
            )
            Spacer(Modifier.height(12.dp))

            Text("EMOJI", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = TextMuted, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MEAL_EMOJIS) { emoji ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                if (selectedEmoji == emoji) CoralLight else Color(0xFFFAFAFA),
                                RoundedCornerShape(10.dp)
                            )
                            .border(
                                2.dp,
                                if (selectedEmoji == emoji) Coral else CardBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedEmoji = emoji }
                    ) {
                        Text(emoji, fontSize = 20.sp)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text("COLOR", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = TextMuted, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MEAL_COLORS.forEachIndexed { idx, c ->
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(c.accent), RoundedCornerShape(99.dp))
                            .border(
                                if (selectedColor == idx) 3.dp else 0.dp,
                                TextPrimary,
                                RoundedCornerShape(99.dp)
                            )
                            .clickable { selectedColor = idx }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MacroField("Calories", kcal, { kcal = it }, Modifier.weight(1.5f))
                MacroField("Protein (g)", protein, { protein = it }, Modifier.weight(1f))
                MacroField("Carbs (g)", carbs, { carbs = it }, Modifier.weight(1f))
                MacroField("Fat (g)", fat, { fat = it }, Modifier.weight(1f))
            }

            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(2.dp, CardBorder),
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold, color = TextMuted)
                }
                Button(
                    onClick = {
                        if (name.isNotBlank() && kcal.isNotBlank()) {
                            onSave(name, selectedEmoji, selectedColor, kcal.toIntOrNull() ?: 0, protein.toIntOrNull() ?: 0, carbs.toIntOrNull() ?: 0, fat.toIntOrNull() ?: 0)
                        }
                    },
                    modifier = Modifier.weight(2f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Coral),
                ) {
                    Text("Save Meal ✨", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun MacroField(label: String, value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 10.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Coral,
            unfocusedBorderColor = CardBorder,
        ),
        singleLine = true,
    )
}

@Composable
fun QuickFoodChip(food: MealTemplate, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(2.dp, CardBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(10.dp, 8.dp)
    ) {
        Text(food.emoji, fontSize = 18.sp)
        Column {
            Text(food.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text("${food.calories} kcal", fontSize = 11.sp, color = TextMuted)
        }
    }
}
