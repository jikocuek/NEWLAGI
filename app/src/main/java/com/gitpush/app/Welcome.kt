package com.gitpush.app

import kotlin.math.sin
import kotlin.math.cos
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun Welcome(onDone: () -> Unit) {
    val intro = remember { Animatable(if (Cfg.anim) 0f else 1f) }
    LaunchedEffect(Unit) { intro.animateTo(1f, tween(1400, easing = LinearEasing)) }
    val loop = if (Cfg.anim) rememberInfiniteTransition(label = "w").animateFloat(
        0f, 1f, infiniteRepeatable(tween(3600, easing = LinearEasing)), label = "wl"
    ).value else 0.5f
    fun Modifier.enter(start: Float) = graphicsLayer {
        val v = FastOutSlowInEasing.transform(((intro.value - start) / 0.45f).coerceIn(0f, 1f))
        alpha = v; translationY = (1f - v) * 40.dp.toPx()
    }
    Box(Modifier.fillMaxSize()) {
        Aurora(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp)) {
            MotionScene(loop, Modifier.weight(1f).fillMaxWidth().enter(0f))
            T("Dari HP, langsung ke GitHub", 32, FontWeight.Bold, P.ink, max = 3, modifier = Modifier.enter(0.25f))
            Spacer(Modifier.height(12.dp))
            T("Pilih file, folder, atau ZIP. Semuanya masuk dalam satu commit.", 15, color = P.mute, max = 4, modifier = Modifier.enter(0.4f))
            Spacer(Modifier.height(28.dp))
            Box(
                Modifier.fillMaxWidth().enter(0.55f).height(54.dp).clip(RoundedCornerShape(27.dp)).background(P.accent)
                    .pressable(onClick = onDone),
                contentAlignment = Alignment.Center
            ) { T("Mulai", 16, FontWeight.Bold, if (P.dark) Color(0xFF0F1113) else Color.White, max = 1) }
        }
    }
}

/** File meluncur masuk ke titik commit, lalu cincin menyebar. */
@Composable
private fun MotionScene(loop: Float, modifier: Modifier) {
    val accent = P.accent; val ink = P.ink; val dark = P.dark
    Canvas(modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = minOf(size.width, size.height) * 0.42f
        repeat(3) { i ->
            val q = (loop + i / 3f) % 1f
            drawCircle(accent.copy((1f - q) * 0.45f), r * (0.3f + q * 0.8f), c, style = Stroke(2.dp.toPx()))
        }
        repeat(6) { i ->
            val q = (loop + i / 6f) % 1f
            val ang = i * 1.047f + q * 1.4f
            val dist = r * 1.15f * (1f - q * q)
            val w = 34.dp.toPx() * (1f - q * 0.6f); val h = w * 1.28f
            val o = Offset(c.x + cos(ang) * dist - w / 2f, c.y + sin(ang) * dist - h / 2f)
            val a = minOf(1f, q * 5f) * minOf(1f, (1f - q) * 4f)
            drawRoundRect(Color.White.copy(a * if (dark) 0.16f else 0.85f), o, Size(w, h), CornerRadius(w * 0.22f))
            repeat(3) { n ->
                val y = o.y + h * (0.32f + n * 0.2f)
                drawLine(ink.copy(a * 0.4f), Offset(o.x + w * 0.22f, y), Offset(o.x + w * (0.78f - n * 0.12f), y), 2.dp.toPx(), StrokeCap.Round)
            }
        }
        val pulse = 1f + 0.06f * sin(loop * 12.566f)
        val s = r * 0.62f * pulse
        inset(c.x - s / 2f, c.y - s / 2f, size.width - c.x - s / 2f, size.height - c.y - s / 2f) {
            drawPushLogo(intro = 1f, loop = -1f, withTile = true)
        }
    }
}
