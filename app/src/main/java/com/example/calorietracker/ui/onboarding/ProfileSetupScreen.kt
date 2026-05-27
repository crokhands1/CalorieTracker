package com.example.calorietracker.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calorietracker.domain.model.ActivityLevel
import com.example.calorietracker.domain.model.Gender
import com.example.calorietracker.domain.model.GoalType
import com.example.calorietracker.viewmodel.OnboardingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSetupScreen(viewModel: OnboardingViewModel, onFinish: () -> Unit) {
    val name by viewModel.name.collectAsState()
    val age by viewModel.age.collectAsState()
    val weight by viewModel.weight.collectAsState()
    val height by viewModel.height.collectAsState()
    val targetWeight by viewModel.targetWeight.collectAsState()
    val gender by viewModel.gender.collectAsState()
    val activityLevel by viewModel.activityLevel.collectAsState()
    val goal by viewModel.goal.collectAsState()
    val norm by viewModel.norm.collectAsState()

    var expandedActivity by remember { mutableStateOf(false) }
    var expandedGoal by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }

    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Заполните профиль", style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.name.value = it },
                label = { Text("Имя") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = age,
                onValueChange = { viewModel.age.value = it },
                label = { Text("Возраст") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Пол:", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = gender == Gender.MALE,
                    onClick = { viewModel.gender.value = Gender.MALE }
                )
                Text("Мужской")
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(
                    selected = gender == Gender.FEMALE,
                    onClick = { viewModel.gender.value = Gender.FEMALE }
                )
                Text("Женский")
            }

            OutlinedTextField(
                value = height,
                onValueChange = { viewModel.height.value = it },
                label = { Text("Рост, см") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = weight,
                onValueChange = { viewModel.weight.value = it },
                label = { Text("Вес, кг") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = targetWeight,
                onValueChange = { viewModel.targetWeight.value = it },
                label = { Text("Целевой вес, кг") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Уровень активности
            ExposedDropdownMenuBox(
                expanded = expandedActivity,
                onExpandedChange = { expandedActivity = it }
            ) {
                OutlinedTextField(
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    readOnly = true,
                    value = activityLevel.label,
                    onValueChange = {},
                    label = { Text("Уровень активности") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedActivity) }
                )
                ExposedDropdownMenu(expanded = expandedActivity, onDismissRequest = { expandedActivity = false }) {
                    ActivityLevel.entries.forEach { level ->
                        DropdownMenuItem(
                            text = { Text(level.label) },
                            onClick = {
                                viewModel.activityLevel.value = level
                                expandedActivity = false
                            }
                        )
                    }
                }
            }

            // Цель
            ExposedDropdownMenuBox(
                expanded = expandedGoal,
                onExpandedChange = { expandedGoal = it }
            ) {
                OutlinedTextField(
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    readOnly = true,
                    value = goal.label,
                    onValueChange = {},
                    label = { Text("Цель") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGoal) }
                )
                ExposedDropdownMenu(expanded = expandedGoal, onDismissRequest = { expandedGoal = false }) {
                    GoalType.entries.forEach { goal ->
                        DropdownMenuItem(
                            text = { Text(goal.label) },
                            onClick = {
                                viewModel.goal.value = goal
                                expandedGoal = false
                            }
                        )
                    }
                }
            }

            Button(onClick = {
                // Валидация возраста, веса и роста
                val ageInt = age.toIntOrNull()
                val weightFloat = weight.toFloatOrNull()
                val heightInt = height.toIntOrNull()
                if (ageInt == null || ageInt !in 7..99 ||
                    weightFloat == null || weightFloat !in 20.0..500.0 ||
                    heightInt == null || heightInt !in 50..250) {
                    showErrorDialog = true
                } else {
                    viewModel.calculate()
                }
            }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Рассчитать")
            }

            norm?.let { n ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Расчётная норма калорий", style = MaterialTheme.typography.titleMedium)
                        Text("${n.calories.toInt()} ккал/день", style = MaterialTheme.typography.headlineSmall)
                        Text("Белки: ${n.protein.toInt()} г")
                        Text("Жиры: ${n.fat.toInt()} г")
                        Text("Углеводы: ${n.carbs.toInt()} г")
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = {
                    // Дополнительная валидация перед сохранением (на случай, если данные изменились)
                    val ageInt = age.toIntOrNull()
                    val weightFloat = weight.toFloatOrNull()
                    val heightInt = height.toIntOrNull()
                    if (ageInt == null || ageInt !in 7..99 ||
                        weightFloat == null || weightFloat !in 20.0..500.0 ||
                        heightInt == null || heightInt !in 50..250) {
                        showErrorDialog = true
                    } else {
                        viewModel.saveProfile()
                        onFinish()
                    }
                }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Продолжить")
                }
            }
        }

        // Диалог ошибки
        if (showErrorDialog) {
            AlertDialog(
                onDismissRequest = { showErrorDialog = false },
                title = { Text("Ошибка ввода") },
                text = { Text("Введите корректные данные") },
                confirmButton = {
                    TextButton(onClick = { showErrorDialog = false }) { Text("OK") }
                }
            )
        }
    }
}