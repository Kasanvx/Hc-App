package com.hotelcianjur.housekeeping.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Layar sambutan saat app baru dibuka / baru login, sampai data pertama selesai dimuat. */
@Composable
fun IntroLoading(modifier: Modifier = Modifier) {
    val c = Hoci.colors
    val inf = rememberInfiniteTransition(label = "intro")
    val pulse by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "pulse",
    )
    val sweep by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "sweep",
    )
    var appear by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appear = true }
    val appearP by animateFloatAsState(
        targetValue = if (appear) 1f else 0f,
        animationSpec = tween(650),
        label = "appear",
    )

    Box(
        modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(c.headerA, c.headerB)))
            .pointerInput(Unit) { },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.07f), size.width * 0.8f, Offset(size.width * 0.95f, size.height * 0.05f))
            drawCircle(c.gold.copy(alpha = 0.16f), size.width * 0.45f, Offset(size.width * 0.05f, size.height * 0.9f))
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(220.dp)) {
                    val half = size.minDimension / 2f
                    val p2 = (pulse + 0.5f) % 1f
                    drawCircle(Color.White.copy(alpha = 0.25f * (1f - pulse)), radius = half * (0.55f + 0.45f * pulse))
                    drawCircle(c.gold.copy(alpha = 0.30f * (1f - p2)), radius = half * (0.55f + 0.45f * p2))
                }
                LogoEmblem(
                    120.dp,
                    Modifier.graphicsLayer {
                        val k = 0.5f + 0.5f * appearP
                        scaleX = k
                        scaleY = k
                        alpha = appearP
                    },
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "HOTEL CIANJUR",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp,
                fontSize = 17.sp,
            )
            Text(
                "Housekeeping Inventory",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.height(30.dp))
            Box(
                Modifier
                    .width(170.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color.White.copy(alpha = 0.25f)),
            ) {
                Box(
                    Modifier
                        .offset(x = (-70f + 240f * sweep).dp)
                        .width(70.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(99.dp))
                        .background(c.gold),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "Menyiapkan data…",
                color = Color.White.copy(alpha = 0.55f + 0.35f * (1f - pulse)),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Text(
            "Hotel Cianjur · Housekeeping",
            color = Color.White.copy(alpha = 0.5f),
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
        )
    }
}

/** Kerangka kartu berkedip, tampil selagi daftar barang belum selesai dimuat. */
@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "skeleton")
    val a by inf.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Reverse),
        label = "skeletonAlpha",
    )
    val base = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = a)
    SoftCard(modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(base))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.fillMaxWidth(0.6f).height(14.dp).clip(RoundedCornerShape(99.dp)).background(base))
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)).background(base))
            }
            Box(Modifier.width(96.dp).height(36.dp).clip(RoundedCornerShape(12.dp)).background(base))
        }
    }
}
