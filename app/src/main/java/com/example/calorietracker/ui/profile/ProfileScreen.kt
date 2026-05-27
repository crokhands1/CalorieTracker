package com.example.calorietracker.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calorietracker.CalorieTrackerApp
import com.example.calorietracker.data.local.entity.UserProfileEntity
import com.example.calorietracker.domain.model.ActivityLevel
import com.example.calorietracker.domain.model.Gender
import com.example.calorietracker.domain.model.GoalType
import com.example.calorietracker.viewmodel.ProfileViewModel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen() {
    val context = LocalContext.current
    val app = context.applicationContext as CalorieTrackerApp
    val viewModel = remember { ProfileViewModel(app) }
    val profileState by viewModel.profile.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    if (profileState == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val p = profileState!!

    var editName by remember { mutableStateOf(p.name) }
    var editAge by remember { mutableStateOf(p.age.toString()) }
    var editWeight by remember { mutableStateOf(p.weightKg.toString()) }
    var editTargetWeight by remember { mutableStateOf(p.targetWeightKg.toString()) }
    var editHeight by remember { mutableStateOf(p.heightCm.toString()) }
    var editGender by remember { mutableStateOf(p.gender) }
    var editActivity by remember { mutableStateOf(p.activityLevel) }
    var editGoal by remember { mutableStateOf(p.goal) }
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
            Text("Профиль пользователя", style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Имя") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = editAge, onValueChange = { editAge = it }, label = { Text("Возраст") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            Text("Пол:", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = editGender == Gender.MALE, onClick = { editGender = Gender.MALE })
                Text("Мужской")
                Spacer(modifier = Modifier.width(16.dp))
                RadioButton(selected = editGender == Gender.FEMALE, onClick = { editGender = Gender.FEMALE })
                Text("Женский")
            }
            OutlinedTextField(value = editHeight, onValueChange = { editHeight = it }, label = { Text("Рост, см") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = editWeight, onValueChange = { editWeight = it }, label = { Text("Вес, кг") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = editTargetWeight, onValueChange = { editTargetWeight = it }, label = { Text("Целевой вес, кг") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())

            // Активность
            var expandedActivity by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expandedActivity, onExpandedChange = { expandedActivity = it }) {
                OutlinedTextField(modifier = Modifier.menuAnchor().fillMaxWidth(), readOnly = true, value = editActivity.label, onValueChange = {}, label = { Text("Уровень активности") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedActivity) })
                ExposedDropdownMenu(expanded = expandedActivity, onDismissRequest = { expandedActivity = false }) {
                    ActivityLevel.entries.forEach { level -> DropdownMenuItem(text = { Text(level.label) }, onClick = { editActivity = level; expandedActivity = false }) }
                }
            }

            // Цель
            var expandedGoal by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expandedGoal, onExpandedChange = { expandedGoal = it }) {
                OutlinedTextField(modifier = Modifier.menuAnchor().fillMaxWidth(), readOnly = true, value = editGoal.label, onValueChange = {}, label = { Text("Цель") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedGoal) })
                ExposedDropdownMenu(expanded = expandedGoal, onDismissRequest = { expandedGoal = false }) {
                    GoalType.entries.forEach { goal -> DropdownMenuItem(text = { Text(goal.label) }, onClick = { editGoal = goal; expandedGoal = false }) }
                }
            }

            Text("Последнее обновление: ${p.lastUpdateDate}", style = MaterialTheme.typography.bodySmall)
            Button(onClick = {
                // Валидация
                val ageInt = editAge.toIntOrNull()
                val weightFloat = editWeight.toFloatOrNull()
                val heightInt = editHeight.toIntOrNull()
                if (ageInt == null || ageInt !in 7..99 ||
                    weightFloat == null || weightFloat !in 20.0..500.0 ||
                    heightInt == null || heightInt !in 50..250) {
                    showErrorDialog = true
                } else {
                    val newProfile = UserProfileEntity(
                        name = editName,
                        age = ageInt,
                        weightKg = weightFloat,
                        targetWeightKg = editTargetWeight.toFloatOrNull() ?: p.weightKg,
                        heightCm = heightInt,
                        gender = editGender,
                        activityLevel = editActivity,
                        goal = editGoal,
                        lastUpdateDate = LocalDate.now().toString()
                    )
                    viewModel.saveProfile(newProfile)
                }
            }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Сохранить изменения")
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