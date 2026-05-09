package com.example.aurasync.ui.medicine

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aurasync.data.local.entity.MedicineEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineScreen(
    viewModel: MedicineViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val medicines by viewModel.medicines.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var editMedicine by remember { mutableStateOf<MedicineEntity?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengingat Obat") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Obat")
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                isRefreshing = true
                coroutineScope.launch {
                    com.example.aurasync.data.local.SyncWorker.startSync(context)
                    delay(1500)
                    isRefreshing = false
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (medicines.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("Belum ada obat yang ditambahkan.", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(medicines) { medicine ->
                        MedicineItem(
                            medicine = medicine, 
                            onEdit = { editMedicine = medicine },
                            onDelete = { viewModel.deleteMedicine(medicine) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        MedicineDialog(
            initialName = "",
            initialFrequency = "Setiap Hari",
            initialDaysOfWeek = "",
            initialHour = 8,
            initialMinute = 0,
            onDismiss = { showAddDialog = false },
            onSave = { name, frequency, days, h, m ->
                viewModel.addMedicine(name, frequency, days, h, m)
                showAddDialog = false
            }
        )
    }

    editMedicine?.let { medicine ->
        MedicineDialog(
            initialName = medicine.name,
            initialFrequency = medicine.frequency,
            initialDaysOfWeek = medicine.daysOfWeek,
            initialHour = medicine.timeHour,
            initialMinute = medicine.timeMinute,
            onDismiss = { editMedicine = null },
            onSave = { name, frequency, days, h, m ->
                viewModel.updateMedicine(medicine, name, frequency, days, h, m)
                editMedicine = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineDialog(
    initialName: String,
    initialFrequency: String,
    initialDaysOfWeek: String,
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Int) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var showTimePicker by remember { mutableStateOf(false) }
    val timePickerState = rememberTimePickerState(initialHour = initialHour, initialMinute = initialMinute)
    var frequency by remember { mutableStateOf(initialFrequency) }
    var selectedDays by remember { 
        mutableStateOf(
            initialDaysOfWeek.split(",").mapNotNull { it.toIntOrNull() }.toSet()
        ) 
    }
    val daysOfWeek = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialName.isEmpty()) "Tambah Obat" else "Edit Obat") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Obat") },
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Waktu: ${timePickerState.hour.toString().padStart(2, '0')}:${timePickerState.minute.toString().padStart(2, '0')}",
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = { showTimePicker = true }) {
                        Text("Ubah Waktu")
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
                        daysOfWeek.forEachIndexed { index, day ->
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
                val h = timePickerState.hour
                val m = timePickerState.minute
                val daysStr = selectedDays.joinToString(",")
                onSave(name, frequency, daysStr, h, m)
            }) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Pilih Waktu") },
            text = {
                TimePicker(state = timePickerState)
            },
            confirmButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun MedicineItem(medicine: MedicineEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = medicine.name, style = MaterialTheme.typography.titleMedium)
                val daysStr = if (medicine.frequency != "Setiap Hari" && medicine.daysOfWeek.isNotEmpty()) {
                    val daysList = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                    val selectedDayNames = medicine.daysOfWeek.split(",").mapNotNull { 
                        it.toIntOrNull()?.let { idx -> if (idx in 1..7) daysList[idx-1] else null }
                    }
                    " (${selectedDayNames.joinToString(", ")})"
                } else ""
                Text(
                    text = "${medicine.frequency}$daysStr pukul ${medicine.timeHour.toString().padStart(2, '0')}:${medicine.timeMinute.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
