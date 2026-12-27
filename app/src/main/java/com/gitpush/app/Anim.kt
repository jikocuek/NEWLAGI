package com.gitpush.app

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Angka yang menghitung naik saat pertama tampil dan saat nilainya berubah. */
@Composable
fun countUp(n: Int): Int {
    if (!Cfg.anim) return n
    var target by rememberSaveable { mutableIntStateOf(0) }
    LaunchedEffect(n) { target = n }
    val v by animateIntAsState(target, tween(450, easing = IosEase), label = "count")
    return v
}

/** Melayang naik turun pelan. */
@Composable
fun Modifier.bob(delayMs: Int = 0): Modifier {
    if (!Cfg.anim) return this
    val y = rememberInfiniteTransition(label = "bob").animateFloat(
        -1f, 1f, infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse, StartOffset(delayMs)), label = "boby"
    )
    return this.graphicsLayer { translationY = y.value * 3.dp.toPx() }
}

/** Kilau yang menyapu tombol, tanda siap ditekan. */
@Composable
fun Modifier.shimmer(on: Boolean): Modifier {
    if (!on || !Cfg.anim) return this
    val x = rememberInfiniteTransition(label = "shine").animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "shinex")
    return this.drawWithContent {
        drawContent()
        val c = -size.width * .5f + size.width * 2.5f * x.value
        drawRect(Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(.32f), Color.Transparent),
            Offset(c - 90.dp.toPx(), 0f), Offset(c, size.height)))
    }
}

/** Cincin gradasi berputar di sekeliling isi (avatar). */
@Composable
fun SpinRing(size: Dp, content: @Composable () -> Unit) {
    val deg = rememberInfiniteTransition(label = "ring").animateFloat(0f, 360f, infiniteRepeatable(tween(5000, easing = LinearEasing)), label = "deg")
    val a = P.accent; val lime = Color(0xFFC8F56A)
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            rotate(if (Cfg.anim) deg.value else 0f) {
                val w = 2.5.dp.toPx()
                drawCircle(Brush.sweepGradient(listOf(a.copy(0f), a, lime, a.copy(0f))), this.size.minDimension / 2 - w / 2, style = Stroke(w))
            }
        }
        content()
    }
}

/** Satu-satunya progres push: bola berisi cairan yang naik, partikel terbang, lalu centang. */
@Composable
fun PushFlight(busy: Boolean, done: Boolean, progress: Float) {
    val t = rememberInfiniteTransition(label = "push").animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "t")
    val p by animateFloatAsState(if (done) 1f else progress.coerceIn(0f, 1f), spring(dampingRatio = 1f, stiffness = 90f), label = "p")
    val ok by animateFloatAsState(if (done) 1f else 0f, spring(dampingRatio = .6f, stiffness = 300f), label = "ok")
    val a = P.accent; val b = androidx.compose.ui.graphics.lerp(P.accent, Color(0xFF7C3AED), .6f); val track = P.mute.copy(.16f)
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Box(Modifier.size(172.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val r = size.minDimension * .36f
                val orb = androidx.compose.ui.graphics.Path().apply { addOval(androidx.compose.ui.geometry.Rect(center, r)) }
                drawCircle(track, r)
                // cairan bergelombang, tingginya mengikuti progres
                clipPath(orb) {
                    val level = center.y + r - 2 * r * p
                    repeat(2) { layer ->
                        val wave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(center.x - r, center.y + r)
                            for (i in 0..24) {
                                val x = center.x - r + 2 * r * i / 24f
                                val ph = (i / 24f * 1.4f + t.value + layer * .5f) * 6.2831855f
                                lineTo(x, level + kotlin.math.sin(ph) * r * .07f * (1f - ok.coerceIn(0f, 1f)))
                            }
                            lineTo(center.x + r, center.y + r); close()
                        }
                        drawPath(wave, if (layer == 0) b.copy(.35f) else a.copy(.55f))
                    }
                }
                // cincin progres gradasi
                val rr = r + 12.dp.toPx(); val tl = center - Offset(rr, rr); val sz = Size(rr * 2, rr * 2)
                val st = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                drawCircle(track, rr, style = st)
                drawArc(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(a, b)), -90f, 360f * p, false, tl, sz, style = st)
                // partikel naik selama mengirim
                if (busy) repeat(7) { i ->
                    val q = (t.value + i / 7f) % 1f
                    val x = center.x + (i - 3) * r * .27f
                    val y = center.y + r * (.8f - 1.7f * q)
                    drawCircle(Color.White.copy((1f - q) * .85f), (2f + i % 3).dp.toPx(), Offset(x, y))
                }
                if (ok > 0f) {
                    drawCircle(a, r * ok)
                    val s = r * .42f * ok; val w = 7.dp.toPx()
                    drawLine(Color.White, center + Offset(-s, 0f), center + Offset(-s * .25f, s * .7f), w, StrokeCap.Round)
                    drawLine(Color.White, center + Offset(-s * .25f, s * .7f), center + Offset(s, -s * .6f), w, StrokeCap.Round)
                }
            }
            if (!done) T("${(p * 100).toInt()}%", 30, FontWeight.ExtraBold, max = 1)
        }
        T(
            when { done -> "Terkirim ke GitHub"; progress <= 0f -> "Menyiapkan file"; progress < .9f -> "Mengunggah file"; else -> "Membuat commit" },
            14, FontWeight.SemiBold, P.mute, max = 1
        )
    }
}
