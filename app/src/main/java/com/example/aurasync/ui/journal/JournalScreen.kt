package com.example.aurasync.ui.journal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.aurasync.data.model.Journal
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    viewModel: JournalViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf<Journal?>(null) }
    var showDeleteDialog by remember { mutableStateOf<Journal?>(null) }
    var journalContent by remember { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Jurnal Harian") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { 
                journalContent = ""
                showAddDialog = true 
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Jurnal")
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
            if (uiState.journals.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Belum ada catatan jurnal harian.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.journals) { journal ->
                        JournalItem(
                            journal = journal,
                            onEdit = { 
                                journalContent = journal.content
                                showEditDialog = journal 
                            },
                            onDelete = { showDeleteDialog = journal }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Tulis Jurnal") },
                text = {
                    OutlinedTextField(
                        value = journalContent,
                        onValueChange = { journalContent = it },
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        placeholder = { Text("Apa yang Anda pikirkan hari ini?") }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.saveJournal(journalContent)
                            showAddDialog = false
                        }
                    ) {
                        Text("Simpan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Batal")
                    }
                }
            )
        }

        if (showEditDialog != null) {
            AlertDialog(
                onDismissRequest = { showEditDialog = null },
                title = { Text("Edit Jurnal") },
                text = {
                    OutlinedTextField(
                        value = journalContent,
                        onValueChange = { journalContent = it },
                        modifier = Modifier.fillMaxWidth().height(200.dp),
                        placeholder = { Text("Apa yang Anda pikirkan hari ini?") }
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showEditDialog?.let {
                                viewModel.updateJournal(it.copy(content = journalContent))
                            }
                            showEditDialog = null
                        }
                    ) {
                        Text("Simpan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditDialog = null }) {
                        Text("Batal")
                    }
                }
            )
        }

        if (showDeleteDialog != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = null },
                title = { Text("Hapus Jurnal") },
                text = { Text("Apakah Anda yakin ingin menghapus jurnal ini?") },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog?.let { viewModel.deleteJournal(it) }
                            showDeleteDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = null }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}

@Composable
fun JournalItem(
    journal: Journal,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("EEEE, dd MMMM yyyy HH:mm", Locale("id", "ID")) }
    
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateFormat.format(journal.date),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit Jurnal",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus Jurnal",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = journal.content,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
