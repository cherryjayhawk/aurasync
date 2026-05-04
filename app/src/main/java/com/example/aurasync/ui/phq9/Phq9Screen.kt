package com.example.aurasync.ui.phq9

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aurasync.data.model.Phq9Option
import com.example.aurasync.data.model.phq9Questions

import androidx.compose.ui.tooling.preview.Preview
import com.example.aurasync.data.repository.MockPhq9Repository
import com.example.aurasync.ui.theme.AurasyncTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Phq9Screen(
    viewModel: Phq9ViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kuesioner PHQ-9") },
                navigationIcon = {
                    // TODO: Back button
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "Selama 2 minggu terakhir, seberapa sering Anda terganggu oleh masalah-masalah berikut?",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            if (uiState.isAlreadySubmittedToday) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = "Anda sudah mengisi kuesioner PHQ-9 hari ini. Silakan kembali lagi besok.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            phq9Questions.forEach { question ->
                Phq9QuestionItem(
                    question = question.text,
                    selectedScore = uiState.responses[question.id],
                    onScoreSelected = { score ->
                        viewModel.onResponseChanged(question.id, score)
                    }
                )
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = { viewModel.submit() },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.isComplete && !uiState.isSubmitting && !uiState.isAlreadySubmittedToday
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Simpan Hasil")
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (uiState.showSuicideAlert) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissAlert() },
            title = { Text("Peringatan Risiko") },
            text = { 
                Text("Anda menandai adanya pikiran untuk menyakiti diri sendiri. Silakan hubungi bantuan profesional atau orang terdekat segera.") 
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissAlert() }) {
                    Text("Saya mengerti")
                }
            }
        )
    }

    if (uiState.submissionSuccess) {
        AlertDialog(
            onDismissRequest = { onNavigateBack() },
            title = { Text("Berhasil") },
            text = { Text("Hasil kuesioner Anda telah disimpan.") },
            confirmButton = {
                TextButton(onClick = { onNavigateBack() }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun Phq9QuestionItem(
    question: String,
    selectedScore: Int?,
    onScoreSelected: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = question,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 20.sp
        )
        
        Column {
            Phq9Option.entries.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedScore == option.score,
                        onClick = { onScoreSelected(option.score) }
                    )
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = Color.LightGray.copy(alpha = 0.5f))
    }
}

@Preview(showBackground = true)
@Composable
fun Phq9ScreenPreview() {
    AurasyncTheme {
        Phq9Screen(
            viewModel = Phq9ViewModel(MockPhq9Repository()),
            onNavigateBack = {}
        )
    }
}
