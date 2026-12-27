package com.gitpush.app

import com.gitpush.app.R
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Image
import android.app.Activity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/** Ikon aplikasi statis (login, welcome, tentang). */
@Composable
fun AppIcon(sz: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(sz).clip(RoundedCornerShape(sz * .24f)).background(Color.White), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.logo), "Logo Push", Modifier.size(sz * .86f))
    }
}

/** Logo hidup: muncul membal, melayang, cincin berdenyut, dan partikel naik seperti sedang push. */
@Composable
fun LogoMotion(sz: Dp, modifier: Modifier = Modifier) {
    val loop = rememberInfiniteTransition(label = "lm").animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "lmv")
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = .55f, stiffness = 220f)) }
    val a = P.accent
    Box(modifier.size(sz), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(sz)) {
            val v = loop.value; val s = size.minDimension
            repeat(3) { i ->
                val q = (v + i / 3f) % 1f
                drawCircle(a.copy(.45f * (1f - q)), s * (.30f + .20f * q), style = Stroke(s * .012f))
            }
            repeat(7) { i ->
                val q = (v + i * .618f) % 1f
                val x = s * (.08f + .84f * ((i * .382f) % 1f))
                val y = s * (.98f - .9f * q)
                drawLine(a.copy(kotlin.math.sin(q * 3.14159f) * .7f), Offset(x, y), Offset(x, y + s * .06f), s * .014f, StrokeCap.Round)
            }
        }
        // lapisan logo hanya digambar ulang, tidak disusun ulang tiap frame
        AppIcon(sz * .62f, Modifier.graphicsLayer {
            val wave = kotlin.math.sin(loop.value * 6.2831855f)
            scaleX = pop.value; scaleY = pop.value
            translationY = -wave * size.height * .06f
            rotationZ = wave * 2f
        })
    }
}

/** Pemuat berupa logo. */
@Composable
fun LogoLoader(sz: Dp = 44.dp, modifier: Modifier = Modifier) = LogoMotion(sz, modifier)

/**
 * Splash singkat di atas aplikasi: logo tersusun (~0,6 dtk), lalu larut begitu [ready].
 * Bila masih memuat, huruf K terus bergerak.
 */
@Composable
fun Splash(ready: Boolean, onReveal: () -> Unit, onDone: () -> Unit) {
    var t by remember { mutableFloatStateOf(0f) }
    var exit by remember { mutableFloatStateOf(0f) }
    val isReady by rememberUpdatedState(ready)
    val reveal by rememberUpdatedState(onReveal)
    val done by rememberUpdatedState(onDone)

    val ctx = LocalContext.current
    val view = LocalView.current
    val darkNow by rememberUpdatedState(P.dark)
    LaunchedEffect(Unit) {
        val w = (ctx as? Activity)?.window ?: return@LaunchedEffect
        @Suppress("DEPRECATION") val hz = w.windowManager.defaultDisplay.supportedModes.maxOf { it.refreshRate }
        w.attributes = w.attributes.apply { preferredRefreshRate = hz }
    }
    DisposableEffect(Unit) {
        val bars = (ctx as? Activity)?.window?.let { WindowCompat.getInsetsController(it, view) }
        bars?.isAppearanceLightStatusBars = false
        bars?.isAppearanceLightNavigationBars = false
        onDispose {
            bars?.isAppearanceLightStatusBars = !darkNow
            bars?.isAppearanceLightNavigationBars = !darkNow
        }
    }

    LaunchedEffect(Unit) {
        var last = withFrameNanos { it }
        suspend fun step(): Float {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceIn(0f, 1f / 30f)
            last = now; t += dt
            return dt
        }
        while (!((t >= SPLASH_MIN && isReady) || t >= SPLASH_MAX)) step()
        reveal()
        step()
        while (exit < 1f) exit = (exit + step() / SPLASH_EXIT).coerceAtMost(1f)
        done()
    }

    Box(
        Modifier.fillMaxSize()
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }
            .graphicsLayer { alpha = 1f - exit * exit }
            .background(Night),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier.graphicsLayer { val z = 1f + .12f * exit; scaleX = z; scaleY = z },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LogoMotion(260.dp)
            Box(Modifier.padding(top = 4.dp).graphicsLayer {
                val p = outCubic(seg(t, .2f, .55f)); alpha = p; translationY = (1f - p) * 10.dp.toPx()
            }) { T("Push", 30, FontWeight.ExtraBold, color = Color.White, ls = -0.6f) }
        }
    }
}
