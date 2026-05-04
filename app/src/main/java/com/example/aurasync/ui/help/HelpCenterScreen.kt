package com.example.aurasync.ui.help

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class FaqItem(
    val question: String,
    val answer: String
)

val faqs = listOf(
    FaqItem(
        "Apa itu PHQ-9?",
        "Patient Health Questionnaire-9 (PHQ-9) adalah instrumen standar untuk mengukur tingkat keparahan depresi. Terdiri dari 9 pertanyaan dengan total skor maksimal 27."
    ),
    FaqItem(
        "Apa itu PMQ-9?",
        "Patient Mania Questionnaire-9 (PMQ-9) adalah instrumen yang divalidasi untuk menyaring gejala mania atau hipomania pada pasien dengan gangguan bipolar."
    ),
    FaqItem(
        "Bagaimana cara membaca skor saya?",
        "Semakin tinggi skor, semakin berat gejala yang dialami. Aplikasi akan secara otomatis memberikan interpretasi tingkat keparahan (Minimal hingga Berat) setelah Anda menyelesaikan asesmen."
    ),
    FaqItem(
        "Seberapa sering saya harus mengisi asesmen?",
        "Idealnya, PHQ-9 dan PMQ-9 diisi secara bergantian setiap dua minggu sekali, atau sesuai anjuran tenaga medis Anda untuk pemantauan yang optimal."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpCenterScreen(
    onNavigateBack: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pusat Bantuan (FAQ)") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            faqs.forEach { faq ->
                FaqExpandableCard(faq)
            }
        }
    }
}

@Composable
fun FaqExpandableCard(faq: FaqItem) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = faq.question,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = faq.answer,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
