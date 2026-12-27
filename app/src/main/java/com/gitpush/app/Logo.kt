package com.gitpush.app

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
    Canvas(modifier.size(sz)) {
        val side = size.minDimension
        drawTile(center, side, .3f)
        drawMark(center, side / 74f)
    }
}

/** Pemuat berupa logo: cahaya mengalir dan busur berputar, tanpa titik henti. */
@Composable
fun LogoLoader(sz: Dp = 44.dp, modifier: Modifier = Modifier) {
    val v = rememberInfiniteTransition(label = "ll").animateFloat(0f, 1f, infiniteRepeatable(tween((SPLASH_LOOP * 1000).toInt(), easing = LinearEasing)), label = "llv")
    val ink = P.ink
    Canvas(modifier.size(sz)) { drawLoaderScene(v.value, ink) }
}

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
            Canvas(Modifier.size(240.dp)) { drawLoaderScene((t / SPLASH_LOOP) % 1f) }
            Box(Modifier.padding(top = 4.dp).graphicsLayer {
                val p = outCubic(seg(t, .2f, .55f)); alpha = p; translationY = (1f - p) * 10.dp.toPx()
            }) { T("Kodex", 30, FontWeight.ExtraBold, color = Color.White, ls = -0.6f) }
        }
    }
}
