package com.example.aurasync.ui.analytics

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.aurasync.data.model.Phq9Submission
import com.example.aurasync.data.model.Pmq9Submission
import com.example.aurasync.data.model.SleepRecord
import com.example.aurasync.ui.dashboard.DashboardViewModel
import com.example.aurasync.ui.sleep.SleepViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLine
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import com.patrykandpatrick.vico.core.cartesian.layer.LineCartesianLayer
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    dashboardViewModel: DashboardViewModel,
    sleepViewModel: SleepViewModel,
    onNavigateToReports: () -> Unit
) {
    val dashboardUiState by dashboardViewModel.uiState.collectAsState()
    val sleepUiState by sleepViewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Analitik & Tren") })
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
                text = "Tren Mood (PHQ & PMQ)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            MoodTrendChartFixed(
                phq9History = dashboardUiState.phq9History,
                pmq9History = dashboardUiState.pmq9History
            )

            Text(
                text = "Tren Tidur",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            SleepTrendChart(records = sleepUiState.records)

            Button(
                onClick = onNavigateToReports,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Buka Laporan (PDF)")
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

fun saveBitmapToGallery(context: android.content.Context, bitmap: android.graphics.Bitmap) {
    try {
        val file = java.io.File(context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), "AuraSync_Chart_${System.currentTimeMillis()}.png")
        val out = java.io.FileOutputStream(file)
        bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
        out.flush()
        out.close()
        android.widget.Toast.makeText(context, "Grafik disimpan ke Galeri", android.widget.Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "Gagal menyimpan grafik", android.widget.Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun SleepTrendChart(records: List<SleepRecord>) {
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(records) {
        modelProducer.runTransaction {
            lineSeries {
                series(records.sortedBy { it.date }.map { it.durationHours })
            }
        }
    }

    Card(modifier = Modifier.fillMaxWidth().height(250.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Durasi Tidur (Jam)", style = MaterialTheme.typography.labelSmall)
            Spacer(modifier = Modifier.height(8.dp))
            if (records.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("Belum ada data tidur", color = Color.Gray)
                }
            } else {
                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer(
                            lineProvider = LineCartesianLayer.LineProvider.series(
                                LineCartesianLayer.rememberLine(fill = LineCartesianLayer.LineFill.single(fill(Color.Magenta)))
                            )
                        ),
                        startAxis = VerticalAxis.rememberStart(),
                        bottomAxis = HorizontalAxis.rememberBottom(),
                    ),
                    modelProducer = modelProducer,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun MoodTrendChartFixed(
    phq9History: List<Phq9Submission>,
    pmq9History: List<Pmq9Submission>
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(phq9History, pmq9History) {
        modelProducer.runTransaction {
            lineSeries {
                if (phq9History.isNotEmpty()) {
                    // F-VIZ-04: Negative values for Depression (PHQ-9)
                    series(phq9History.map { -it.totalScore.toFloat() })
                }
                if (pmq9History.isNotEmpty()) {
                    // Positive values for Mania (PMQ-9)
                    series(pmq9History.map { it.totalScore.toFloat() })
                }
            }
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val picture = remember { android.graphics.Picture() }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Spektrum Bipolar (Biru: Depresi, Merah: Mania)", style = MaterialTheme.typography.labelSmall)
            Spacer(modifier = Modifier.height(8.dp))
            if (phq9History.isEmpty() && pmq9History.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().height(350.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text("Belum ada data untuk ditampilkan", color = Color.Gray)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .drawWithCache {
                            val width = this.size.width.toInt()
                            val height = this.size.height.toInt()
                            onDrawWithContent {
                                val pictureCanvas =
                                    androidx.compose.ui.graphics.Canvas(picture.beginRecording(width, height))
                                androidx.compose.ui.graphics.drawscope.CanvasDrawScope().draw(
                                    this,
                                    layoutDirection,
                                    pictureCanvas,
                                    this.size
                                ) {
                                    this@onDrawWithContent.drawContent()
                                }
                                picture.endRecording()
                                drawIntoCanvas { canvas ->
                                    canvas.nativeCanvas.drawPicture(picture)
                                }
                            }
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 32.dp, bottom = 24.dp) // Approximate padding to match chart area
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x33FF0000), // Severe Mania
                                        Color(0x3300FF00), // Normal/Minimal
                                        Color(0x330000FF)  // Severe Depression
                                    )
                                )
                            )
                    )
                    
                    CartesianChartHost(
                        chart = rememberCartesianChart(
                            rememberLineCartesianLayer(
                                lineProvider = LineCartesianLayer.LineProvider.series(
                                    LineCartesianLayer.rememberLine(fill = LineCartesianLayer.LineFill.single(fill(Color.Blue))),
                                    LineCartesianLayer.rememberLine(fill = LineCartesianLayer.LineFill.single(fill(Color.Red)))
                                )
                            ),
                            startAxis = VerticalAxis.rememberStart(),
                            bottomAxis = HorizontalAxis.rememberBottom(),
                        ),
                        modelProducer = modelProducer,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        if (picture.width > 0 && picture.height > 0) {
                            val bitmap = android.graphics.Bitmap.createBitmap(
                                picture.width,
                                picture.height,
                                android.graphics.Bitmap.Config.ARGB_8888
                            )
                            val canvas = android.graphics.Canvas(bitmap)
                            canvas.drawColor(android.graphics.Color.WHITE)
                            canvas.drawPicture(picture)
                            saveBitmapToGallery(context, bitmap)
                        }
                    },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.End)
                ) {
                    Text("Simpan Grafik")
                }
            }
        }
    }
}
