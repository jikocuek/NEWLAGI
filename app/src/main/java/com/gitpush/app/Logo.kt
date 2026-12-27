package com.gitpush.app

import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.runtime.mutableStateOf
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Animatable
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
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
    Box(modifier.size(sz).clip(RoundedCornerShape(sz * .24f)).background(Color(0xFFCCFF00)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(sz)) { drawPushLogo() }
    }
}

/** Loading: ubin logo berputar masuk, cahaya mengelilingi, bar terisi. */
@Composable
fun LogoMotion(sz: Dp, modifier: Modifier = Modifier) {
    val loop = rememberInfiniteTransition(label = "lm").animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "lmv")
    val intro = remember { Animatable(0f) }
    LaunchedEffect(Unit) { intro.animateTo(1f, tween(1000, easing = LinearEasing)) }
    val lime = Color(0xFFCCFF00)
    Column(modifier.size(sz), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
        Box(Modifier.size(sz * .82f), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(sz * .78f)) {
                rotate(loop.value * 360f) {
                    drawCircle(androidx.compose.ui.graphics.Brush.sweepGradient(listOf(Color.Transparent, lime)), size.minDimension * .46f, style = Stroke(size.minDimension * .025f))
                }
            }
            Box(Modifier.size(sz * .48f).graphicsLayer {
                val p = outCubic(intro.value)
                rotationY = -180f * (1f - p); scaleX = .5f + .5f * p; scaleY = scaleX; cameraDistance = 14f * density
            }.clip(RoundedCornerShape(sz * .13f)).background(lime)) {
                Canvas(Modifier.size(sz * .48f)) { drawPushLogo(intro.value, loop.value) }
            }
        }
        Canvas(Modifier.width(sz * .5f).height(sz * .025f)) {
            val r = androidx.compose.ui.geometry.CornerRadius(size.height)
            drawRoundRect(lime.copy(.22f), cornerRadius = r)
            drawRoundRect(lime, size = androidx.compose.ui.geometry.Size(size.width * outCubic(intro.value), size.height), cornerRadius = r)
        }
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
        while (exit < 1f) exit = (exit + step() / .75f).coerceAtMost(1f)
        done()
    }

    var home by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }
    DisposableEffect(Unit) { LogoSpot.flying = true; onDispose { LogoSpot.flying = false } }

    Box(
        Modifier.fillMaxSize()
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }
            .onGloballyPositioned { home = it.boundsInRoot().center },
        contentAlignment = Alignment.Center
    ) {
        // latar memudar, sementara logo tetap utuh dan terbang ke tempatnya
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - outCubic(exit) }.background(Night))
        val form = outCubic(seg(t, 0f, .6f))
        Box(
            Modifier.size(150.dp).graphicsLayer {
                val e = FastOutSlowInEasing.transform(exit)
                val target = LogoSpot.rect
                var z = .3f + .7f * form
                if (target != null) {
                    translationX = (target.center.x - home.x) * e
                    translationY = (target.center.y - home.y) * e
                    z *= 1f + (target.width / size.width - 1f) * e
                } else {
                    z *= 1f + .25f * e
                    alpha = 1f - e
                }
                scaleX = z; scaleY = z
                rotationZ = -45f * (1f - form)
            }.clip(RoundedCornerShape(36.dp)).background(Color(0xFFCCFF00))
        ) {
            Canvas(Modifier.fillMaxSize()) { drawPushLogo(seg(t, .25f, 1.1f)) }
        }
    }
}

/** Posisi logo di halaman tujuan, supaya logo dari splash bisa mendarat tepat di sana. */
object LogoSpot {
    var rect by mutableStateOf<androidx.compose.ui.geometry.Rect?>(null)
    var flying by mutableStateOf(false)
    var owner by mutableStateOf<Any?>(null)
}
