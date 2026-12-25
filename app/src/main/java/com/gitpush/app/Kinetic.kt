package com.gitpush.app

// Efek gerak untuk Beranda, Repo, dan navbar. Semua mati bila "Animasi & efek gerak" dimatikan.
// Catatan: jangan beri nama Motion.kt, workflow build menghapus berkas dengan nama itu.

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

val TAU = (2 * PI).toFloat()

/** Fase 0..1 yang berulang terus; diam di 0 bila animasi dimatikan. */
@Composable
fun loopPhase(ms: Int): State<Float> {
    if (!Cfg.anim) return remember { mutableStateOf(0f) }
    return rememberInfiniteTransition(label = "loop").animateFloat(
        0f, 1f, infiniteRepeatable(tween(ms, easing = LinearEasing), RepeatMode.Restart), label = "loopv"
    )
}

/** Latar hidup: cahaya yang berpindah pelan dan partikel naik. Digambar di fase draw saja. */
@Composable
fun MotionBackdrop(modifier: Modifier = Modifier) {
    val ph = loopPhase(18_000)
    val a = P.accent; val b = P.indigo; val dark = P.dark
    Canvas(modifier) {
        val t = ph.value * TAU
        val w = size.width; val h = size.height
        fun glow(c: Color, x: Float, y: Float, r: Float) {
            val at = Offset(x, y)
            drawCircle(Brush.radialGradient(listOf(c, Color.Transparent), at, r), r, at)
        }
        glow(a.copy(if (dark) .22f else .16f), w * (.18f + .20f * sin(t)), h * (.10f + .05f * cos(t)), w * .80f)
        glow(b.copy(if (dark) .20f else .13f), w * (.88f + .12f * cos(t)), h * (.46f + .10f * sin(t)), w * .70f)
        glow(a.copy(if (dark) .14f else .10f), w * (.30f + .18f * cos(t * 2f)), h * (.90f + .04f * sin(t)), w * .65f)
        repeat(22) { i ->
            val x = (i * .618034f) % 1f
            // pengali bilangan bulat supaya putarannya tidak meloncat
            val y = ((i * .137f - ph.value * (1 + i % 3)) % 1f + 1f) % 1f
            val alpha = .28f * sin(y * PI.toFloat()).coerceAtLeast(0f)
            drawCircle(a.copy(alpha), (1f + i % 3) * 1.dp.toPx(), Offset(w * x + sin(t * 2f + i) * 12.dp.toPx(), y * h))
        }
    }
}

/** Seberkas cahaya yang berlari mengelilingi tepi kartu. */
@Composable
fun Modifier.borderBeam(on: Boolean = true, radius: Dp = 14.dp, color: Color = P.accent, ms: Int = 3200): Modifier {
    if (!on || !Cfg.anim) return this
    val ph = loopPhase(ms)
    return this.drawWithCache {
        val w = 2.dp.toPx()
        val r = radius.toPx()
        val path = Path().apply { addRoundRect(RoundRect(w / 2, w / 2, size.width - w / 2, size.height - w / 2, CornerRadius(r, r))) }
        val pm = PathMeasure().apply { setPath(path, false) }
        val len = pm.length
        val part = Path()
        onDrawWithContent {
            drawContent()
            if (len > 0f) {
                val step = len * .02f
                val head = ph.value * len
                repeat(14) { i ->
                    val from = ((head - (i + 1) * step) % len + len) % len
                    part.reset()
                    pm.getSegment(from, min(from + step, len), part, true)
                    drawPath(part, color.copy(1f - i / 14f), style = Stroke(w, cap = StrokeCap.Round))
                }
            }
        }
    }
}

/** Kartu miring 3D mengikuti posisi sentuhan, lalu memantul kembali. */
@Composable
fun Modifier.tilt(deg: Float = 7f): Modifier {
    if (!Cfg.anim) return this
    var target by remember { mutableStateOf(Offset.Zero) }
    val x = animateFloatAsState(target.x, spring(dampingRatio = .9f, stiffness = 350f), label = "tiltx")
    val y = animateFloatAsState(target.y, spring(dampingRatio = .9f, stiffness = 350f), label = "tilty")
    return this
        .graphicsLayer { rotationY = x.value * deg; rotationX = -y.value * deg; cameraDistance = 14f * density }
        .pointerInput(Unit) {
            // hanya mengamati sentuhan, tidak mengambil klik atau geseran
            awaitEachGesture {
                val d = awaitFirstDown(requireUnconsumed = false)
                target = Offset(
                    (d.position.x / size.width - .5f).coerceIn(-.5f, .5f) * 2f,
                    (d.position.y / size.height - .5f).coerceIn(-.5f, .5f) * 2f
                )
                waitForUpOrCancellation()
                target = Offset.Zero
            }
        }
}

/** Item daftar mengecil, miring, dan memudar saat mendekati tepi layar. */
fun Modifier.scrollFx(state: LazyListState, key: Any): Modifier =
    if (!Cfg.anim) this else this.graphicsLayer {
        val info = state.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.key == key }
        if (item != null) {
            val h = max(item.size, 1).toFloat()
            val top = ((info.viewportStartOffset - item.offset) / h).coerceIn(0f, 1f)
            val bottom = ((item.offset + item.size - info.viewportEndOffset) / h).coerceIn(0f, 1f)
            val k = max(top, bottom)
            scaleX = 1f - .10f * k; scaleY = 1f - .10f * k
            alpha = 1f - .55f * k
            rotationX = (top - bottom) * 16f
        }
    }
