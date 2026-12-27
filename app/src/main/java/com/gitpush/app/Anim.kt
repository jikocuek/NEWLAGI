package com.gitpush.app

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

/** Satu-satunya progres push: cincin besar berisi persen, jadi centang saat selesai. */
@Composable
fun PushFlight(busy: Boolean, done: Boolean, progress: Float) {
    val spin = rememberInfiniteTransition(label = "push").animateFloat(0f, 360f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "spin")
    val p by animateFloatAsState(if (done) 1f else progress.coerceIn(0f, 1f), tween(600, easing = IosEase), label = "p")
    val ok by animateFloatAsState(if (done) 1f else 0f, tween(500, easing = IosEase), label = "ok")
    val a = P.accent; val track = P.mute.copy(.18f)
    Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Canvas(Modifier.size(132.dp)) {
            val w = 9.dp.toPx(); val r = size.minDimension / 2 - w
            val tl = center - Offset(r, r); val sz = Size(r * 2, r * 2)
            drawCircle(track, r, style = Stroke(w))
            drawArc(a, -90f, 360f * p, false, tl, sz, style = Stroke(w, cap = StrokeCap.Round))
            // kilau tipis yang berputar selama mengirim
            if (busy) drawArc(a.copy(.35f), spin.value, 50f, false, tl - Offset(w, w), Size(sz.width + w * 2, sz.height + w * 2), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            if (ok > 0f) {
                drawCircle(a.copy(ok), (r - w) * ok)
                val s = r * .4f * ok; val c = Color.White.copy(ok)
                drawLine(c, center + Offset(-s, 0f), center + Offset(-s * .25f, s * .7f), w * .7f, StrokeCap.Round)
                drawLine(c, center + Offset(-s * .25f, s * .7f), center + Offset(s, -s * .6f), w * .7f, StrokeCap.Round)
            }
        }
        if (!done) T("${(p * 100).toInt()}%", 26, FontWeight.Bold, max = 1)
    }
}
