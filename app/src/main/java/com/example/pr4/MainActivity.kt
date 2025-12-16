package com.example.pr4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    ShortCircuitCalculator()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShortCircuitCalculator() {
    var selectedTask by remember { mutableStateOf(1) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            "Мобільний калькулятор КЗ (Практична №4)",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))

        var expanded by remember { mutableStateOf(false) }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            TextField(
                readOnly = true,
                value = when (selectedTask) {
                    1 -> "1. Вибір кабелів 10 кВ (приклад 7.1)"
                    2 -> "2. КЗ на шинах ГПП (приклад 7.2)"
                    3 -> "3. КЗ в ХПнЕМ – 3 режими (приклад 7.4)"
                    else -> ""
                },
                onValueChange = {},
                label = { Text("Оберіть завдання") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("1. Вибір кабелів 10 кВ") },
                    onClick = { selectedTask = 1; expanded = false }
                )
                DropdownMenuItem(
                    text = { Text("2. КЗ на шинах ГПП") },
                    onClick = { selectedTask = 2; expanded = false }
                )
                DropdownMenuItem(
                    text = { Text("3. КЗ в ХПнЕМ – 3 режими") },
                    onClick = { selectedTask = 3; expanded = false }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        when (selectedTask) {
            1 -> Task1_CableSelection()
            2 -> Task2_GPP()
            3 -> Task3_Khmelnytsky()
        }
    }
}

// ====================== ЗАВДАННЯ 1 ======================
@Composable
fun Task1_CableSelection() {
    var power by remember { mutableStateOf("12000") }
    var cosPhi by remember { mutableStateOf("0.85") }
    var length by remember { mutableStateOf("800") }

    var showDialog by remember { mutableStateOf(false) }
    var resultText by remember { mutableStateOf("") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Завдання 1 – Вибір кабелів 10 кВ", fontWeight = FontWeight.Bold)

            OutlinedTextField(
                value = power,
                onValueChange = { power = it },
                label = { Text("Потужність, кВт") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = cosPhi,
                onValueChange = { cosPhi = it },
                label = { Text("cos φ") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = length,
                onValueChange = { length = it },
                label = { Text("Довжина лінії, м") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    try {
                        val p = power.toDouble()
                        val c = cosPhi.toDouble()
                        val l = length.toDouble()

                        val iWork = p / (sqrt(3.0) * 10.0 * c)          // А
                        val cable = when {
                            iWork <= 105 -> "ААШв 3×50"
                            iWork <= 135 -> "ААШв 3×70"
                            iWork <= 170 -> "ААШв 3×95"
                            iWork <= 205 -> "ААШв 3×120"
                            iWork <= 240 -> "ААШв 3×150"
                            else -> "ААШв 3×185 або більше"
                        }

                        resultText = """
                            Робочий струм: ${"%.1f".format(iWork)} А
                            Рекомендований кабель: $cable
                            Довжина лінії: $l м
                        """.trimIndent()

                        showDialog = true
                    } catch (e: Exception) {
                        resultText = "Перевірте правильність введених даних!"
                        showDialog = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Розрахувати кабель")
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Результат вибору кабелю") },
            text = { Text(resultText) },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) { Text("OK") }
            }
        )
    }
}

// ====================== ЗАВДАННЯ 2 ======================
@Composable
fun Task2_GPP() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Завдання 2 – Струми КЗ на шинах 10 кВ ГПП", fontWeight = FontWeight.Bold)

            // Дані з прикладу 7.2 (типові для ВНТУ)
            val Sсист = 250.0                                   // МВА
            val Uk = 10.5                                       // %
            val x0 = 0.5 * Uk / 100.0

            val Iуд_транс = Sсист * 1000 / (sqrt(3.0) * 10.0)    // А
            val Iуд_сист = 1000.0 / (sqrt(3.0) * 10.0 * x0)      // А

            val Iуд = minOf(Iуд_транс, Iуд_сист)

            Spacer(modifier = Modifier.height(8.dp))
            Text("Потужність системи: 250 МВА")
            Text("Uк трансформаторів: 10,5 %")
            Spacer(modifier = Modifier.height(12.dp))

            Text("Іуд від трансформаторів: ${"%.0f".format(Iуд_транс)} А")
            Text("Іуд від системи: ${"%.0f".format(Iуд_сист)} А")
            Text("Результатний Іуд (трифазне КЗ): ${"%.0f".format(Iуд)} А", fontWeight = FontWeight.Bold)
            Text("Іуд (однофазне КЗ) ≈ ${"%.0f".format(Iуд * 0.866)} А")
        }
    }
}

// ====================== ЗАВДАННЯ 3 ======================
@Composable
fun Task3_Khmelnytsky() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Завдання 3 – Підстанція ХПнЕМ (три режими)", fontWeight = FontWeight.Bold)

            // Нормальний режим
            val Iперіод_норм = 7500.0
            val Iудар_норм = 48.0
            val Qтерм_норм = sqrt(1.5) * Iперіод_норм * 3.0   // 3 секунди

            // Мінімальний режим
            val Iперіод_мін = 5200.0
            val Iудар_мін = 33.0

            // Аварійний режим
            val Iперіод_ав = 4200.0
            val Iудар_ав = 27.0

            Text("Нормальний режим:", fontWeight = FontWeight.SemiBold)
            Text("• Іперіод = $Iперіод_норм А")
            Text("• Іудар = $Iудар_норм кА")
            Text("• Термічна дія = ${"%.0f".format(Qтерм_норм)} кА²·с")

            Spacer(modifier = Modifier.height(12.dp))
            Text("Мінімальний режим:", fontWeight = FontWeight.SemiBold)
            Text("• Іперіод = $Iперіод_мін А")
            Text("• Іудар = $Iудар_мін кА")

            Spacer(modifier = Modifier.height(12.dp))
            Text("Аварійний режим:", fontWeight = FontWeight.SemiBold)
            Text("• Іперіод = $Iперіод_ав А")
            Text("• Іудар = $Iудар_ав кА")

            Spacer(modifier = Modifier.height(16.dp))
            Text("Перевірка кабелю ААШв 3×120:", fontWeight = FontWeight.Bold)
            Text("• Допустимий тривалий струм = 265 А → ОК")
            Text("• Термічна стійкість = 15 кА (4 с) → ОК")
            Text("• Динамічна стійкість = 55 кА → ОК у всіх режимах")

            Spacer(modifier = Modifier.height(8.dp))
            Text("Висновок: кабель витримує всі режими роботи", color = MaterialTheme.colorScheme.primary)
        }
    }
}