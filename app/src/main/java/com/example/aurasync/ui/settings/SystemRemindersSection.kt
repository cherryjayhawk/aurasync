package com.example.aurasync.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aurasync.data.local.entity.SystemReminderEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemRemindersSection(viewModel: SystemReminderViewModel = hiltViewModel()) {
    val reminders by viewModel.reminders.collectAsState()
    var selectedReminder by remember { mutableStateOf<SystemReminderEntity?>(null) }
    
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        reminders.forEach { reminder ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = reminder.name, style = MaterialTheme.typography.titleMedium)
                        val daysStr = if (reminder.frequency != "Setiap Hari" && reminder.daysOfWeek.isNotEmpty()) {
                            val daysList = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                            val selectedDayNames = reminder.daysOfWeek.split(",").mapNotNull { 
                                it.toIntOrNull()?.let { idx -> if (idx in 1..7) daysList[idx-1] else null }
                            }
                            " (${selectedDayNames.joinToString(", ")})"
                        } else ""
                        Text(
                            text = "${if(reminder.isEnabled) reminder.frequency else "Nonaktif"}$daysStr pukul ${reminder.timeHour.toString().padStart(2, '0')}:${reminder.timeMinute.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if(reminder.isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                        )
                    }
                    Switch(
                        checked = reminder.isEnabled,
                        onCheckedChange = { enabled ->
                            viewModel.updateReminder(
                                id = reminder.id,
                                name = reminder.name,
                                frequency = reminder.frequency,
                                daysOfWeek = reminder.daysOfWeek,
                                hour = reminder.timeHour,
                                minute = reminder.timeMinute,
                                isEnabled = enabled
                            )
                        }
                    )
                    IconButton(onClick = { selectedReminder = reminder }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            }
        }
    }

    selectedReminder?.let { reminder ->
        var showTimePicker by remember { mutableStateOf(false) }
        val timePickerState = rememberTimePickerState(initialHour = reminder.timeHour, initialMinute = reminder.timeMinute)
        var frequency by remember { mutableStateOf(reminder.frequency) }
        var selectedDays by remember { mutableStateOf(reminder.daysOfWeek.split(",").mapNotNull { it.toIntOrNull() }.toSet()) }
        val daysOfWeekList = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

        AlertDialog(
            onDismissRequest = { selectedReminder = null },
            title = { Text("Edit ${reminder.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Waktu: ${timePickerState.hour.toString().padStart(2, '0')}:${timePickerState.minute.toString().padStart(2, '0')}",
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = { showTimePicker = true }) {
                            Text("Ubah")
                        }
                    }
                    Text("Frekuensi:")
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = frequency == "Setiap Hari", onClick = { frequency = "Setiap Hari" })
                            Text("Harian")
                            Spacer(modifier = Modifier.width(8.dp))
                            RadioButton(selected = frequency == "Hari Tertentu", onClick = { frequency = "Hari Tertentu" })
                            Text("Hari Tertentu")
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = frequency == "Mingguan", onClick = { frequency = "Mingguan" })
                            Text("Mingguan")
                        }
                    }
                    if (frequency == "Hari Tertentu" || frequency == "Mingguan") {
                        Text("Pilih Hari:")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            daysOfWeekList.forEachIndexed { index, day ->
                                val dayIndex = index + 1
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Checkbox(
                                        checked = selectedDays.contains(dayIndex),
                                        onCheckedChange = { isChecked ->
                                            if (isChecked) selectedDays = selectedDays + dayIndex
                                            else selectedDays = selectedDays - dayIndex
                                        }
                                    )
                                    Text(day, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateReminder(
                        id = reminder.id,
                        name = reminder.name,
                        frequency = frequency,
                        daysOfWeek = selectedDays.joinToString(","),
                        hour = timePickerState.hour,
                        minute = timePickerState.minute,
                        isEnabled = reminder.isEnabled
                    )
                    selectedReminder = null
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { selectedReminder = null }) { Text("Batal") }
            }
        )

        if (showTimePicker) {
            AlertDialog(
                onDismissRequest = { showTimePicker = false },
                title = { Text("Pilih Waktu") },
                text = { TimePicker(state = timePickerState) },
                confirmButton = {
                    TextButton(onClick = { showTimePicker = false }) { Text("OK") }
                }
            )
        }
    }
}
