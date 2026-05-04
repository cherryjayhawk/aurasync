package com.example.aurasync.ui.clinician

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDetailScreen(
    patientId: String,
    viewModel: PatientDetailViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val dateFormat = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale.getDefault())

    LaunchedEffect(patientId) {
        viewModel.loadPatient(patientId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.patient?.fullName ?: "Detail Pasien") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(text = "Ringkasan Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "PHQ-9 (Depresi): ${uiState.patient?.currentPhq9Severity?.labelId ?: "N/A"}")
                        Text(text = "PMQ-9 (Mania): ${uiState.patient?.currentPmq9Severity?.labelId ?: "N/A"}")
                    }
                }
            }

            item {
                Text(text = "Catatan Klinis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = uiState.noteText,
                    onValueChange = { viewModel.onNoteTextChanged(it) },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    placeholder = { Text("Tambah catatan klinis...") },
                    trailingIcon = {
                        TextButton(onClick = { viewModel.addNote() }) {
                            Text("Simpan")
                        }
                    }
                )
            }

            items(uiState.notes) { note ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = note.noteText, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = dateFormat.format(note.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            
            item {
                Text(text = "Riwayat Asesmen (Terakhir)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                // In a real app, we'd add charts or list all history here
                Text(text = "Jumlah PHQ-9: ${uiState.phq9History.size}", style = MaterialTheme.typography.bodySmall)
                Text(text = "Jumlah PMQ-9: ${uiState.pmq9History.size}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
