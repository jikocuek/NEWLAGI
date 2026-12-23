package com.gitpush.app

import android.app.Activity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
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
        val s = size.minDimension
        drawTile(center, s, .28f)
        val k = s / 72f
        drawMark(k, center.x - 54f * k, center.y - 54f * k)
    }
}

/** Pemuat berupa logo: cahaya mengalir dan busur berputar, tanpa titik henti. */
@Composable
fun LogoLoader(sz: Dp = 44.dp, modifier: Modifier = Modifier) {
    val v = rememberInfiniteTransition(label = "ll").animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing)), label = "llv")
    Canvas(modifier.size(sz)) { drawLoaderScene(v.value) }
}

/**
 * Splash sinematik yang ditaruh DI ATAS aplikasi.
 * Terus bergerak selama [ready] belum true; saat keluar, [onReveal] menyusun layar di belakang
 * lalu latar terbuka seperti iris, baru [onDone].
 */
@Composable
fun Splash(ready: Boolean, onReveal: () -> Unit, onDone: () -> Unit) {
    var t by remember { mutableFloatStateOf(0f) }
    var exit by remember { mutableFloatStateOf(0f) }
    val isReady by rememberUpdatedState(ready)
    val reveal by rememberUpdatedState(onReveal)
    val done by rememberUpdatedState(onDone)

    // ikon status bar putih selama layar gelap, lalu kembali mengikuti tema
    val ctx = LocalContext.current
    val view = LocalView.current
    val dark = P.dark
    val darkNow by rememberUpdatedState(dark)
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
        // dt dibatasi supaya frame yang tersendat tidak membuat animasi melompat
        suspend fun step(): Float {
            val now = withFrameNanos { it }
            val dt = ((now - last) / 1e9f).coerceIn(0f, 1f / 30f)
            last = now; t += dt
            return dt
        }
        while (!((t >= SPLASH_MIN && isReady) || t >= SPLASH_MAX)) step()
        reveal()
        step(); step()   // beri waktu layar di belakang tersusun; splash tetap bergerak
        while (exit < 1f) exit = (exit + step() / SPLASH_EXIT).coerceAtMost(1f)
        done()
    }

    Box(
        Modifier.fillMaxSize().pointerInput(Unit) {   // tahan sentuhan selama splash
            awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer {
            compositingStrategy = if (exit > 0f) CompositingStrategy.Offscreen else CompositingStrategy.Auto
        }) { drawSplashBackdrop(t, exit, 1.dp.toPx()) }
        Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = logoOut(exit) }) { drawSplashLogo(t, exit, 1.dp.toPx()) }

        Column(
            Modifier.offset(y = 100.dp).graphicsLayer {
                alpha = textOut(exit); translationY = 36.dp.toPx() * inCubic(exit)
            },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row {
                "Kodex".forEachIndexed { i, ch ->
                    Box(Modifier.graphicsLayer {
                        val p = letterIn(t, i)
                        alpha = (p * 2f).coerceAtMost(1f)
                        translationY = (1f - backOut(p)) * 30.dp.toPx()
                        translationX = (1f - outCubic(p)) * (i - 2) * 14.dp.toPx()
                        val s = .55f + .45f * backOut(p); scaleX = s; scaleY = s
                    }) { T(ch.toString(), 40, FontWeight.ExtraBold, color = Color.White, ls = -0.8f) }
                }
            }
            Box(Modifier.graphicsLayer { alpha = tagIn(t); translationY = (1f - tagIn(t)) * 12.dp.toPx() }) {
                T("Dari HP langsung ke GitHub.", 15, color = Color(0xFF9FCFC2))
            }
        }
    }
}
