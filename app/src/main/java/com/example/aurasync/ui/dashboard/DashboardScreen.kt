package com.example.aurasync.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aurasync.data.model.Phq9Submission
import com.example.aurasync.data.model.Pmq9Submission
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToPhq9: () -> Unit,
    onNavigateToPmq9: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToCrisis: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AuraSync Dashboard") },
                actions = {
                    TextButton(onClick = onNavigateToReports) {
                        Text("Laporan")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Pengaturan")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToCrisis,
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.error
            ) {
                Icon(Icons.Default.Emergency, contentDescription = "Bantuan Darurat")
            }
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
            StreakCard(streakCount = uiState.streakCount)

            ActionButtons(onNavigateToPhq9, onNavigateToPmq9)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToHelp() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.Help, contentDescription = null)
                    Spacer(Modifier.width(16.dp))
                    Text("Pusat Bantuan & FAQ", style = MaterialTheme.typography.titleMedium)
                }
            }

            Text(
                text = "Tren Emosi",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (uiState.phq9History.isNotEmpty() || uiState.pmq9History.isNotEmpty()) {
                MoodTrendChart(
                    phq9History = uiState.phq9History,
                    pmq9History = uiState.pmq9History
                )
            } else {
                Text(
                    text = "Belum ada data visualisasi. Silakan isi kuesioner terlebih dahulu.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun StreakCard(streakCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "🔥 Streak Anda", style = MaterialTheme.typography.labelLarge)
            Text(
                text = "$streakCount Hari Berturut-turut",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ActionButtons(onPhq9: () -> Unit, onPmq9: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(onClick = onPhq9, modifier = Modifier.weight(1f)) {
            Text("Isi PHQ-9")
        }
        Button(onClick = onPmq9, modifier = Modifier.weight(1f)) {
            Text("Isi PMQ-9")
        }
    }
}

@Composable
fun MoodTrendChart(
    phq9History: List<Phq9Submission>,
    pmq9History: List<Pmq9Submission>
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(phq9History, pmq9History) {
        modelProducer.runTransaction {
            if (phq9History.isNotEmpty()) {
                lineSeries { series(phq9History.map { it.totalScore }) }
            }
            if (pmq9History.isNotEmpty()) {
                lineSeries { series(pmq9History.map { it.totalScore }) }
            }
        }
    }

    Card(modifier = Modifier.fillMaxWidth().height(300.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Biru: PHQ-9 (Depresi), Merah: PMQ-9 (Mania)", style = MaterialTheme.typography.labelSmall)
            Spacer(modifier = Modifier.height(8.dp))
            CartesianChartHost(
                chart = rememberCartesianChart(
                    rememberLineCartesianLayer(
                        lineProvider = LineCartesianLayer.LineProvider.series(
                            LineCartesianLayer.rememberLine(fill = LineCartesianLayer.LineFill.single(fill(Color.Blue))),
                            LineCartesianLayer.rememberLine(fill = LineCartesianLayer.LineFill.single(fill(Color.Red)))
                        )
                    ),
                    startAxis = rememberStartAxis(),
                    bottomAxis = rememberBottomAxis(),
                ),
                modelProducer = modelProducer,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
