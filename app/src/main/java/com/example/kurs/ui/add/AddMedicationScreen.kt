package com.example.kurs.ui.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.kurs.data.model.DoseType

private val DAY_LABELS = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddMedicationScreen(
    navController: NavController,
    paddingValues: PaddingValues,
    viewModel: AddMedicationViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.saved.collect {
            navController.popBackStack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Добавить препарат",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = viewModel.name,
            onValueChange = { viewModel.name = it },
            label = { Text("Название препарата") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                autoCorrect = false
            )
        )

        OutlinedTextField(
            value = viewModel.dosage,
            onValueChange = { viewModel.dosage = it },
            label = { Text("Дозировка (мг, мл...)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Column {
            Text(
                text = "Тип препарата",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = viewModel.type == DoseType.TABLET,
                    onClick = { viewModel.type = DoseType.TABLET }
                )
                Text(
                    text = "Таблетка",
                    modifier = Modifier.padding(end = 16.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
                RadioButton(
                    selected = viewModel.type == DoseType.INJECTION,
                    onClick = { viewModel.type = DoseType.INJECTION }
                )
                Text(
                    text = "Укол",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Column {
            Text(
                text = "Раз в день",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                listOf(1, 2, 3).forEach { times ->
                    if (viewModel.timesPerDay == times) {
                        Button(onClick = { viewModel.timesPerDay = times }) {
                            Text("$times раз")
                        }
                    } else {
                        FilledTonalButton(onClick = { viewModel.timesPerDay = times }) {
                            Text("$times раз")
                        }
                    }
                }
            }
        }

        Column {
            Text(
                text = "Время первого приёма",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = {
                        viewModel.startTimeHour = (viewModel.startTimeHour + 1) % 24
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Увеличить час")
                    }
                    Text(
                        text = String.format("%02d", viewModel.startTimeHour),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = {
                        viewModel.startTimeHour = (viewModel.startTimeHour - 1 + 24) % 24
                    }) {
                        Icon(Icons.Default.Remove, contentDescription = "Уменьшить час")
                    }
                }

                Text(
                    text = ":",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = {
                        viewModel.startTimeMinute = (viewModel.startTimeMinute + 5) % 60
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "Увеличить минуты")
                    }
                    Text(
                        text = String.format("%02d", viewModel.startTimeMinute),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = {
                        viewModel.startTimeMinute = (viewModel.startTimeMinute - 5 + 60) % 60
                    }) {
                        Icon(Icons.Default.Remove, contentDescription = "Уменьшить минуты")
                    }
                }
            }
        }

        Column {
            Text(
                text = "Дни приёма",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (viewModel.selectedDays.isEmpty()) "Каждый день"
                       else DAY_LABELS.filterIndexed { i, _ -> (i + 1) in viewModel.selectedDays }.joinToString(", "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DAY_LABELS.forEachIndexed { index, label ->
                    val dayNum = index + 1
                    FilterChip(
                        selected = dayNum in viewModel.selectedDays,
                        onClick = {
                            viewModel.selectedDays = if (dayNum in viewModel.selectedDays)
                                viewModel.selectedDays - dayNum
                            else
                                viewModel.selectedDays + dayNum
                        },
                        label = { Text(label) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { viewModel.save() },
            enabled = viewModel.isValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Сохранить")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
