package com.example.calorietracker.ui.diary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calorietracker.data.local.entity.FoodEntity
import com.example.calorietracker.data.repository.AppRepository
import com.example.calorietracker.domain.model.MealType
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductDialog(
    repository: AppRepository,
    mealType: MealType,
    onDismiss: () -> Unit,
    onAdd: (FoodEntity, Float) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<FoodEntity>>(emptyList()) }
    var selectedFood by remember { mutableStateOf<FoodEntity?>(null) }
    var weight by remember { mutableStateOf("") }
    var showCustomForm by remember { mutableStateOf(false) }
    var customName by remember { mutableStateOf("") }
    var customKcal by remember { mutableStateOf("") }
    var customProt by remember { mutableStateOf("") }
    var customFat by remember { mutableStateOf("") }
    var customCarbs by remember { mutableStateOf("") }
    var showErrorDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(query) {
        if (query.isNotBlank()) results = repository.searchFood(query)
        else results = emptyList()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить продукт (${mealType.label})") },
        text = {
            Column {
                OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())
                if (results.isNotEmpty()) {
                    LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                        items(results) { food ->
                            ListItem(
                                headlineContent = { Text("${food.name} (${food.caloriesPer100.toInt()} ккал)") },
                                modifier = Modifier.clickable {
                                    selectedFood = food
                                    query = food.name
                                    results = emptyList()
                                }
                            )
                        }
                    }
                }
                if (query.isNotBlank() && results.isEmpty() && !showCustomForm) {
                    TextButton(onClick = { showCustomForm = true }) { Text("Добавить новый продукт вручную") }
                }
                if (showCustomForm) {
                    OutlinedTextField(value = customName, onValueChange = { customName = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = customKcal, onValueChange = { customKcal = it }, label = { Text("Калории на 100г") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = customProt, onValueChange = { customProt = it }, label = { Text("Белки на 100г") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = customFat, onValueChange = { customFat = it }, label = { Text("Жиры на 100г") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = customCarbs, onValueChange = { customCarbs = it }, label = { Text("Углеводы на 100г") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val cal = customKcal.toFloatOrNull() ?: -1f
                        if (cal < 0f || cal > 900f) {
                            showErrorDialog = true
                        } else {
                            val p = customProt.toFloatOrNull() ?: 0f
                            val f = customFat.toFloatOrNull() ?: 0f
                            val c = customCarbs.toFloatOrNull() ?: 0f
                            scope.launch {
                                val id = repository.addCustomFood(
                                    FoodEntity(name = customName, caloriesPer100 = cal, proteinPer100 = p,
                                        fatPer100 = f, carbsPer100 = c, isCustom = true)
                                )
                                selectedFood = repository.getFoodById(id)
                                showCustomForm = false
                            }
                        }
                    }) { Text("Сохранить продукт") }
                }
                if (selectedFood != null) {
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Вес, г") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selectedFood?.let { onAdd(it, weight.toFloatOrNull() ?: 0f) } },
                enabled = selectedFood != null && (weight.toFloatOrNull() ?: 0f) > 0
            ) { Text("Добавить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )

    // Отдельный диалог ошибки, не вложенный в первый AlertDialog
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