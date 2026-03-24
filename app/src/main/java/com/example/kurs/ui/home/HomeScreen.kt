package com.example.kurs.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Vaccines
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.kurs.data.model.DoseStatus
import com.example.kurs.data.model.DoseType
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun HomeScreen(
    navController: NavController,
    paddingValues: PaddingValues,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val doses by viewModel.todayDoses.collectAsStateWithLifecycle()
    val today = LocalDate.now()
    val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("ru"))
    val dayOfWeek = today.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("ru"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            Text(
                text = dayOfWeek.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = today.format(formatter),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        if (doses.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "На сегодня нет запланированных приёмов",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(doses, key = { it.doseLog.id }) { item ->
                    DoseCard(
                        item = item,
                        onMarkTaken = { viewModel.markTaken(item.doseLog.id) },
                        onMarkMissed = { viewModel.markMissed(item.doseLog.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DoseCard(
    item: HomeViewModel.DoseItem,
    onMarkTaken: () -> Unit,
    onMarkMissed: () -> Unit
) {
    val cardColor = when (item.status) {
        DoseStatus.TAKEN -> Color(0xFFE8F5E9)
        DoseStatus.MISSED -> Color(0xFFFFEBEE)
        DoseStatus.UPCOMING -> Color(0xFFE3F2FD)
    }
    val iconTint = when (item.status) {
        DoseStatus.TAKEN -> Color(0xFF2E7D32)
        DoseStatus.MISSED -> Color(0xFFC62828)
        DoseStatus.UPCOMING -> Color(0xFF1565C0)
    }

    val hours = item.doseLog.scheduledTimeMinutes / 60
    val minutes = item.doseLog.scheduledTimeMinutes % 60
    val timeString = String.format("%02d:%02d", hours, minutes)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (item.medication.type == DoseType.TABLET)
                    Icons.Default.Medication
                else
                    Icons.Default.Vaccines,
                contentDescription = if (item.medication.type == DoseType.TABLET) "Таблетка" else "Укол",
                tint = iconTint,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.medication.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = item.medication.dosage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = timeString,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (item.status == DoseStatus.UPCOMING) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Button(
                        onClick = onMarkTaken,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E7D32)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Принял", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = onMarkMissed,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Пропустил", style = MaterialTheme.typography.labelSmall)
                    }
                }
            } else {
                Text(
                    text = when (item.status) {
                        DoseStatus.TAKEN -> "Принято"
                        DoseStatus.MISSED -> "Пропущено"
                        DoseStatus.UPCOMING -> ""
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = iconTint,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
