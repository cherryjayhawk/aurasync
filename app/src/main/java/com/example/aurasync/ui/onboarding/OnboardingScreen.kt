package com.example.aurasync.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.aurasync.R
import kotlinx.coroutines.launch

data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: Int
)

val pages = listOf(
    OnboardingPage(
        "Selamat Datang di AuraSync",
        "Aplikasi pemantauan mandiri untuk membantu Anda mengelola gejala gangguan bipolar.",
        R.drawable.ic_launcher_foreground // Placeholder
    ),
    OnboardingPage(
        "Mengenal PHQ-9 & PMQ-9",
        "Gunakan kuesioner standar klinis untuk melacak tingkat depresi dan mania Anda secara berkala.",
        R.drawable.ic_launcher_foreground
    ),
    OnboardingPage(
        "Pantau Tren Emosi",
        "Lihat perkembangan kesehatan mental Anda melalui grafik yang mudah dipahami.",
        R.drawable.ic_launcher_foreground
    ),
    OnboardingPage(
        "Privasi Anda Terjamin",
        "Data Anda aman dan hanya dibagikan kepada tenaga profesional pilihan Anda.",
        R.drawable.ic_launcher_foreground
    )
)

@Composable
fun OnboardingScreen(
    onOnboardingFinished: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { position ->
            val page = pages[position]
            OnboardingContent(page)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Indicators
            Row {
                repeat(pages.size) { iteration ->
                    val color = if (pagerState.currentPage == iteration) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    Surface(
                        modifier = Modifier
                            .padding(2.dp)
                            .size(8.dp),
                        shape = MaterialTheme.shapes.small,
                        color = color
                    ) {}
                }
            }

            Button(
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onOnboardingFinished()
                    }
                }
            ) {
                Text(if (pagerState.currentPage == pages.size - 1) "Mulai" else "Lanjut")
            }
        }
    }
}

@Composable
fun OnboardingContent(page: OnboardingPage) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = page.icon),
            contentDescription = null,
            modifier = Modifier.size(200.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
