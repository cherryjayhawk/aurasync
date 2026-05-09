package com.example.aurasync.ui.pmq9

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.aurasync.data.model.Pmq9Option
import com.example.aurasync.data.model.pmq9Questions
import com.example.aurasync.data.repository.AuthRepository
import com.example.aurasync.data.repository.MockNotificationRepository
import com.example.aurasync.data.repository.MockPmq9Repository
import com.example.aurasync.data.repository.MockSettingsRepository
import com.example.aurasync.data.repository.MockStreakRepository
import com.example.aurasync.notifications.NotificationHelper
import com.example.aurasync.ui.theme.AurasyncTheme
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Pmq9Screen(
    viewModel: Pmq9ViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    var currentStep by remember { mutableIntStateOf(0) } // 0 = Onboarding, 1-9 = Questions, 10 = Submit

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kuesioner PMQ-9") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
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
            if (uiState.isAlreadySubmittedToday) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = "Anda sudah mengisi kuesioner PMQ-9 hari ini. Silakan kembali lagi besok.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                when (currentStep) {
                    0 -> {
                        Text(
                            text = "Informasi Kuesioner PMQ-9",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Kuesioner ini akan mengukur potensi gejala mania Anda.\nPilihlah jawaban yang paling menggambarkan perasaan Anda selama beberapa hari terakhir.\nTerdiri dari 9 pertanyaan. Mohon jawab dengan jujur.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Button(onClick = onNavigateBack, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)) {
                                Text("Batal")
                            }
                            Button(onClick = { currentStep = 1 }, modifier = Modifier.weight(1f)) {
                                Text("Mulai Tes")
                            }
                        }
                    }
                    in 1..9 -> {
                        val questionIndex = currentStep - 1
                        val question = pmq9Questions[questionIndex]
                        Text(
                            text = "Pertanyaan $currentStep dari 9",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Pmq9QuestionItem(
                            question = question.text,
                            selectedScore = uiState.responses[question.id],
                            onScoreSelected = { score ->
                                viewModel.onResponseChanged(question.id, score)
                            }
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            if (currentStep > 1) {
                                Button(onClick = { currentStep-- }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                                    Text("Sebelumnya")
                                }
                            }
                            Button(
                                onClick = { currentStep++ },
                                modifier = Modifier.weight(1f),
                                enabled = uiState.responses[question.id] != null
                            ) {
                                Text(if (currentStep == 9) "Selesai" else "Selanjutnya")
                            }
                        }
                    }
                    10 -> {
                        Text(
                            text = "Anda telah menjawab semua pertanyaan.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        if (uiState.errorMessage != null) {
                            Text(
                                text = uiState.errorMessage!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Button(onClick = { currentStep = 9 }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                                Text("Ubah Jawaban")
                            }
                            Button(
                                onClick = { viewModel.submit() },
                                modifier = Modifier.weight(1f),
                                enabled = uiState.isComplete && !uiState.isSubmitting
                            ) {
                                if (uiState.isSubmitting) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
                                } else {
                                    Text("Simpan Hasil")
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (uiState.showManiaAlert) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissAlert() },
            title = { Text("Peringatan Mania") },
            text = { 
                Text("Skor Anda menunjukkan potensi gejala mania yang signifikan. Disarankan untuk segera menghubungi tenaga kesehatan profesional.") 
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
fun Pmq9QuestionItem(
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
            Pmq9Option.entries.forEach { option ->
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
fun Pmq9ScreenPreview() {
    val context = LocalContext.current
    val supabase = createSupabaseClient("https://example.supabase.co", "key") {
        install(Auth)
    }
    AurasyncTheme {
        Pmq9Screen(
            viewModel = Pmq9ViewModel(
                repository = MockPmq9Repository(),
                streakRepository = MockStreakRepository(),
                notificationHelper = NotificationHelper(
                    context,
                    MockSettingsRepository(),
                    MockNotificationRepository()
                ),
                authRepository = AuthRepository(supabase)
            ),
            onNavigateBack = {}
        )
    }
}
