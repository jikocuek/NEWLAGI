package com.gitpush.app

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
    val v by animateIntAsState(target, tween(900, easing = IosEase), label = "count")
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

/** Animasi kirim: file terbang dari HP ke repo, cincin progres, lalu ledakan centang saat selesai. */
@Composable
fun PushFlight(busy: Boolean, done: Boolean, progress: Float) {
    val t = rememberInfiniteTransition(label = "fly").animateFloat(0f, 1f, infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "flyt")
    val burst = remember { Animatable(0f) }
    LaunchedEffect(done) { if (done) burst.animateTo(1f, tween(900, easing = IosEase)) else burst.snapTo(0f) }
    val p by animateFloatAsState(if (done) 1f else progress, tween(450, easing = IosEase), label = "flyp")
    val a = P.accent; val track = P.mute.copy(.2f); val bg = P.card; val lime = Color(0xFF8BD62F)
    Canvas(Modifier.fillMaxWidth().height(116.dp)) {
        val y = size.height * .56f
        val from = Offset(34.dp.toPx(), y); val to = Offset(size.width - 44.dp.toPx(), y)
        val r = 24.dp.toPx(); val w = 3.dp.toPx()
        // HP
        val pw = 26.dp.toPx(); val ph = 42.dp.toPx()
        drawRoundRect(a, Offset(from.x - pw / 2, y - ph / 2), Size(pw, ph), androidx.compose.ui.geometry.CornerRadius(7.dp.toPx()), style = Stroke(w))
        drawLine(a, Offset(from.x - 4.dp.toPx(), y + ph / 2 - 7.dp.toPx()), Offset(from.x + 4.dp.toPx(), y + ph / 2 - 7.dp.toPx()), w, StrokeCap.Round)
        // file terbang melengkung
        if (busy) repeat(4) { i ->
            val x = (t.value + i / 4f) % 1f
            val sx = from.x + pw; val ex = to.x - r
            val pos = Offset(sx + (ex - sx) * x, y - sin(x * PI).toFloat() * 36.dp.toPx())
            val s = 9.dp.toPx() * (.6f + sin(x * PI).toFloat() * .5f)
            drawRoundRect(a.copy(sin(x * PI).toFloat().coerceIn(0f, 1f)), pos - Offset(s / 2, s / 2), Size(s, s * 1.25f), androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()))
        }
        else drawLine(track, Offset(from.x + pw, y), Offset(to.x - r - 8.dp.toPx(), y), w, StrokeCap.Round)
        // tujuan + progres
        drawCircle(bg, r, to)
        drawCircle(track, r, to, style = Stroke(w))
        drawArc(a, -90f, 360f * p, false, to - Offset(r, r), Size(r * 2, r * 2), style = Stroke(w, cap = StrokeCap.Round))
        if (done) {
            val k = (burst.value * 1.6f).coerceAtMost(1f)
            drawCircle(a, (r - w) * k, to)
            val s = r * .5f * k
            drawLine(Color.White, to + Offset(-s, 0f), to + Offset(-s * .25f, s * .7f), w, StrokeCap.Round)
            drawLine(Color.White, to + Offset(-s * .25f, s * .7f), to + Offset(s, -s * .6f), w, StrokeCap.Round)
            val v = burst.value
            repeat(10) { i ->
                val ang = i * (2 * PI / 10)
                val d = r + 26.dp.toPx() * v
                drawCircle((if (i % 2 == 0) a else lime).copy((1f - v).coerceIn(0f, 1f)), 3.5.dp.toPx() * (1f - v * .5f),
                    to + Offset((cos(ang) * d).toFloat(), (sin(ang) * d).toFloat()))
            }
        } else {
            val s = 8.dp.toPx()
            drawLine(a, to + Offset(0f, s), to + Offset(0f, -s), w, StrokeCap.Round)
            drawLine(a, to + Offset(-s * .7f, -s * .3f), to + Offset(0f, -s), w, StrokeCap.Round)
            drawLine(a, to + Offset(s * .7f, -s * .3f), to + Offset(0f, -s), w, StrokeCap.Round)
        }
    }
}
