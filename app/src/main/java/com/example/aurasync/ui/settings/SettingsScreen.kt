package com.example.aurasync.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // F-AUTH-04: Profile Management
            SettingsSection(title = "Profil Pengguna", icon = Icons.Default.Person) {
                var fullName by remember(uiState.fullName) { mutableStateOf(uiState.fullName) }
                var dateOfBirth by remember(uiState.dateOfBirth) { mutableStateOf(uiState.dateOfBirth) }
                
                var showDatePicker by remember { mutableStateOf(false) }
                val datePickerState = rememberDatePickerState()

                LaunchedEffect(datePickerState.selectedDateMillis) {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        dateOfBirth = formatter.format(Date(millis))
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nama Lengkap") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateOfBirth,
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Tanggal Lahir") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { showDatePicker = true }) { Text("📅") }
                    }
                )
                if (showDatePicker) {
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = { TextButton(onClick = { showDatePicker = false }) { Text("OK") } }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }
                Button(
                    onClick = { viewModel.updateProfile(fullName, dateOfBirth) },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Simpan Profil")
                }
            }

            // F-SETTINGS-01: Notification Preferences
            SettingsSection(title = "Notifikasi & Pengingat", icon = Icons.Default.Notifications) {
                SystemRemindersSection()
                
                Spacer(modifier = Modifier.height(16.dp))
                
                TogglePreference(
                    title = "Peringatan Risiko",
                    checked = uiState.riskAlertEnabled,
                    onCheckedChange = { viewModel.toggleNotification("risk_alert", it) }
                )
                TogglePreference(
                    title = "Jam Tenang (DND)",
                    checked = uiState.isQuietHoursEnabled,
                    onCheckedChange = { viewModel.toggleQuietHours(it) }
                )
            }

            // F-SETTINGS-07: Emergency Contact
            SettingsSection(title = "Kontak Darurat", icon = Icons.Default.Emergency) {
                var name by remember(uiState.emergencyContactName) { mutableStateOf(uiState.emergencyContactName) }
                var phone by remember(uiState.emergencyContactPhone) { mutableStateOf(uiState.emergencyContactPhone) }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Kontak") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Nomor Telepon") },
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = { viewModel.updateEmergencyContact(name, phone) },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Simpan Kontak")
                }
            }

            // F-SETTINGS-02, 03, 04: Appearance & Language
            SettingsSection(title = "Tampilan & Bahasa", icon = Icons.Default.Palette) {
                Text("Tema", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Light", "Dark", "System").forEach { theme ->
                        FilterChip(
                            selected = uiState.theme.lowercase() == theme.lowercase(),
                            onClick = { viewModel.setTheme(theme.lowercase()) },
                            label = { Text(theme) }
                        )
                    }
                }

                Text("Bahasa", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Indonesia" to "id", "English" to "en").forEach { (name, code) ->
                        FilterChip(
                            selected = uiState.language == code,
                            onClick = { viewModel.setLanguage(code) },
                            label = { Text(name) }
                        )
                    }
                }
            }

            // F-SETTINGS-05, 06: Data & Privacy
            SettingsSection(title = "Data & Privasi", icon = Icons.Default.Security) {
                TextButton(onClick = { /* TODO: F-SETTINGS-05 Backup */ }) {
                    Icon(Icons.Default.Backup, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Cadangkan Data (Google Drive)")
                }
                TextButton(onClick = { /* TODO: F-SETTINGS-06 Privacy */ }) {
                    Icon(Icons.Default.PrivacyTip, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Kebijakan Privasi & Izin Data")
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = { 
                        viewModel.deactivateAccount(onComplete = onLogout)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Nonaktifkan Akun")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.logout(onComplete = onLogout) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Keluar (Logout)")
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        content()
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
fun TogglePreference(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
