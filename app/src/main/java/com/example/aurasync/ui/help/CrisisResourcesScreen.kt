package com.example.aurasync.ui.help

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrisisResourcesScreen(
    emergencyContactName: String,
    emergencyContactPhone: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bantuan Darurat") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Jika Anda merasa dalam bahaya atau memiliki pikiran untuk menyakiti diri sendiri, silakan hubungi layanan darurat segera.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )

            // F-ONBOARD-04: User configured emergency contact
            if (emergencyContactName.isNotEmpty() && emergencyContactPhone.isNotEmpty()) {
                CrisisCard(
                    title = "Kontak Darurat Anda",
                    description = emergencyContactName,
                    actionText = "Hubungi $emergencyContactName",
                    icon = Icons.Default.Emergency,
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$emergencyContactPhone"))
                        context.startActivity(intent)
                    }
                )
            }

            CrisisCard(
                title = "Halo Kemkes (Layanan Kesehatan)",
                description = "Layanan informasi kesehatan resmi dari Kementerian Kesehatan RI.",
                actionText = "Hubungi 1500567",
                icon = Icons.Default.Call,
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1500567"))
                    context.startActivity(intent)
                }
            )

            CrisisCard(
                title = "Layanan Darurat (Polisi/Ambulans)",
                description = "Nomor darurat umum di Indonesia.",
                actionText = "Hubungi 112",
                icon = Icons.Default.Call,
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:112"))
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun CrisisCard(
    title: String,
    description: String,
    actionText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Spacer(Modifier.width(8.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Text(text = description, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(actionText)
            }
        }
    }
}
