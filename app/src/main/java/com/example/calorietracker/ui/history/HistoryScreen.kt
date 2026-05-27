package com.example.calorietracker.ui.history

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.calorietracker.CalorieTrackerApp
import com.example.calorietracker.data.local.entity.DailySummaryEntity
import com.example.calorietracker.viewmodel.HistoryViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Composable
fun HistoryScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as CalorieTrackerApp
    val viewModel = remember { HistoryViewModel(app) }

    val selectedDate by viewModel.selectedDate.collectAsState()
    val entries by viewModel.entriesForDate.collectAsState()
    val summaries by viewModel.summaries.collectAsState()
    val foodMap by viewModel.foodMap.collectAsState()

    LaunchedEffect(selectedDate) {
        viewModel.loadData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Навигация по датам
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            TextButton(onClick = {
                viewModel.changeDate(selectedDate.minusDays(1))
            }) {
                Text("<")
            }
            Text(
                text = selectedDate.format(
                    DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.getDefault())
                ),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = {
                viewModel.changeDate(selectedDate.plusDays(1))
            }) {
                Text(">")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Приёмы пищи
        Text("Приёмы пищи:", style = MaterialTheme.typography.titleMedium)

        if (entries.isEmpty()) {
            Text(
                "Нет записей за этот день",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            entries.forEach { entry ->
                val foodName = foodMap[entry.foodId]?.name ?: "Продукт #${entry.foodId}"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(foodName)
                        Text("${entry.calories.toInt()} ккал")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Статистика за месяц
        Text("Статистика за месяц", style = MaterialTheme.typography.titleMedium)

        if (summaries.isEmpty()) {
            Text(
                "Нет данных за этот месяц. Начните вести дневник питания!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val avgKcal = summaries.map { it.totalCalories }.average()
            val maxKcal = summaries.maxOf { it.totalCalories }
            val minKcal = summaries.minOf { it.totalCalories }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Среднее: ${avgKcal.toInt()} ккал/день")
                    Text("Максимум: ${maxKcal.toInt()} ккал/день")
                    Text("Минимум: ${minKcal.toInt()} ккал/день")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // График
            SimpleCalorieChart(summaries = summaries)
        }
    }
}

@Composable
fun SimpleCalorieChart(summaries: List<DailySummaryEntity>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("График калорий", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                if (summaries.isEmpty()) return@Canvas

                val maxCal = summaries.maxOf { it.totalCalories }.coerceAtLeast(1f)
                val barWidth = size.width / summaries.size

                summaries.forEachIndexed { index, summary ->
                    val barHeight = (summary.totalCalories / maxCal) * size.height
                    drawRect(
                        color = Color(0xFF4CAF50),
                        topLeft = Offset(index * barWidth, size.height - barHeight),
                        size = Size(barWidth * 0.8f, barHeight)
                    )
                }
            }
        }
    }
}