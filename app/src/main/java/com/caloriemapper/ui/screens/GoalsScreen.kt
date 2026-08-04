package com.caloriemapper.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.caloriemapper.data.model.DailyGoals
import com.caloriemapper.ui.components.GoalProgressBar
import com.caloriemapper.ui.theme.*
import com.caloriemapper.viewmodel.CalorieViewModel

@Composable
fun GoalsScreen(viewModel: CalorieViewModel) {
    val summary by viewModel.todaySummary.collectAsStateWithLifecycle()
    val goals by viewModel.goals.collectAsStateWithLifecycle()

    var calorieGoal by remember(goals) { mutableIntStateOf(goals.calorieGoal) }
    var proteinGoal by remember(goals) { mutableIntStateOf(goals.proteinGoalG) }
    var carbsGoal by remember(goals) { mutableIntStateOf(goals.carbsGoalG) }
    var fatGoal by remember(goals) { mutableIntStateOf(goals.fatGoalG) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgCream, Color(0xFFF3EEFF), BgCream))),
        contentPadding = PaddingValues(bottom = 100.dp),
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(listOf(Grape, Sky)),
                        RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(20.dp, 28.dp, 20.dp, 28.dp)
            ) {
                Column {
                    Text("🎯 Daily Goals", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Track your nutrition targets", fontSize = 13.sp, color = Color.White.copy(0.85f))
                }
            }
        }

        item {
            Text(
                "Today's Progress",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(20.dp, 20.dp, 20.dp, 12.dp)
            )
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GoalProgressBar(
                    "Calories", "🔥",
                    summary.calories, summary.calorieGoal,
                    Brush.horizontalGradient(listOf(Coral, Sun))
                )
                GoalProgressBar(
                    "Protein", "💪",
                    summary.protein, summary.proteinGoal,
                    Brush.horizontalGradient(listOf(Grape, Sky))
                )
                GoalProgressBar(
                    "Carbs", "🌾",
                    summary.carbs, summary.carbsGoal,
                    Brush.horizontalGradient(listOf(Sun, Peach))
                )
                GoalProgressBar(
                    "Fat", "🫒",
                    summary.fat, summary.fatGoal,
                    Brush.horizontalGradient(listOf(Mint, Lime))
                )
            }
        }

        item {
            Text(
                "Adjust Goals",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(20.dp, 24.dp, 20.dp, 12.dp)
            )
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GoalSliderCard("🔥 Calorie Goal", calorieGoal, 1200f..4000f, 50f, "kcal") {
                    calorieGoal = it
                    viewModel.updateGoals(DailyGoals(calorieGoal, proteinGoal, carbsGoal, fatGoal))
                }
                GoalSliderCard("💪 Protein Goal", proteinGoal, 50f..300f, 5f, "g") {
                    proteinGoal = it
                    viewModel.updateGoals(DailyGoals(calorieGoal, proteinGoal, carbsGoal, fatGoal))
                }
                GoalSliderCard("🌾 Carbs Goal", carbsGoal, 50f..500f, 5f, "g") {
                    carbsGoal = it
                    viewModel.updateGoals(DailyGoals(calorieGoal, proteinGoal, carbsGoal, fatGoal))
                }
                GoalSliderCard("🫒 Fat Goal", fatGoal, 20f..150f, 5f, "g") {
                    fatGoal = it
                    viewModel.updateGoals(DailyGoals(calorieGoal, proteinGoal, carbsGoal, fatGoal))
                }
            }
        }
    }
}

@Composable
fun GoalSliderCard(
    label: String,
    value: Int,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    unit: String,
    onValueChange: (Int) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp, 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(
                    "$value $unit",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Coral,
                )
            }
            Slider(
                value = value.toFloat(),
                onValueChange = { onValueChange(it.toInt()) },
                valueRange = range,
                steps = ((range.endInclusive - range.start) / step).toInt() - 1,
                colors = SliderDefaults.colors(
                    thumbColor = Coral,
                    activeTrackColor = Coral,
                    inactiveTrackColor = CardBorder,
                )
            )
        }
    }
}
