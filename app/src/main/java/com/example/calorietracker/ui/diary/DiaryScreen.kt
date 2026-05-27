package com.example.calorietracker.ui.diary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.calorietracker.CalorieTrackerApp
import com.example.calorietracker.domain.model.MealType
import com.example.calorietracker.viewmodel.DiaryViewModel
import kotlinx.coroutines.launch

@Composable
fun DiaryScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as CalorieTrackerApp
    val viewModel = remember { DiaryViewModel(app) }
    val scope = rememberCoroutineScope()

    val entries by viewModel.entries.collectAsState()
    val norm by viewModel.dailyNorm.collectAsState()
    val foodMap by viewModel.foodMap.collectAsState()

    var showMealTypeDialog by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedMealType by remember { mutableStateOf(MealType.BREAKFAST) }

    val totalCal = entries.sumOf { it.calories.toDouble() }.toFloat()

    // Обновляем дневную норму при каждом открытии экрана
    LaunchedEffect(Unit) {
        viewModel.loadProfileNorm()
    }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showMealTypeDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Добавить") }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                Text(
                    "${totalCal.toInt()} из ${norm.calories.toInt()} ккал",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = (totalCal / norm.calories).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    NutrientProgress("Белки", entries.sumOf { it.protein.toDouble() }.toFloat(), norm.protein, Modifier.weight(1f))
                    NutrientProgress("Жиры", entries.sumOf { it.fat.toDouble() }.toFloat(), norm.fat, Modifier.weight(1f))
                    NutrientProgress("Углеводы", entries.sumOf { it.carbs.toDouble() }.toFloat(), norm.carbs, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(MealType.entries) { meal ->
                val mealEntries = entries.filter { it.mealType == meal }
                Text(meal.label, style = MaterialTheme.typography.titleMedium)
                if (mealEntries.isEmpty()) {
                    Text("Нет добавленных продуктов", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    mealEntries.forEach { entry ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                            val foodName = foodMap[entry.foodId]?.name ?: "Продукт #${entry.foodId}"
                            Text("$foodName: ${entry.calories.toInt()} ккал", modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.deleteEntry(entry) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить")
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Диалог выбора типа приема пищи
    if (showMealTypeDialog) {
        AlertDialog(
            onDismissRequest = { showMealTypeDialog = false },
            title = { Text("Выберите приём пищи") },
            text = {
                Column {
                    MealType.entries.forEach { meal ->
                        TextButton(
                            onClick = {
                                selectedMealType = meal
                                showMealTypeDialog = false
                                showAddDialog = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(meal.label)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMealTypeDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    if (showAddDialog) {
        AddProductDialog(
            repository = app.repository,
            mealType = selectedMealType,
            onDismiss = { showAddDialog = false },
            onAdd = { food, weight ->
                scope.launch {
                    viewModel.addMeal(selectedMealType, food, weight)
                    showAddDialog = false
                }
            }
        )
    }
}

@Composable
fun NutrientProgress(label: String, current: Float, target: Float, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Text("$label: ${current.toInt()}/${target.toInt()}г", style = MaterialTheme.typography.bodySmall)
        LinearProgressIndicator(progress = (current / target).coerceIn(0f, 1f), modifier = Modifier.fillMaxWidth())
    }
}