package com.gitpush.app

import android.app.Activity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Ikon aplikasi statis (tentang, pembaruan, badge). */
@Composable
fun AppIcon(sz: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(sz), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(sz)) { drawPushLogo(intro = 1f, loop = -1f, withTile = true) }
    }
}

/**
 * Layar loading APK / Splash sinematik:
 * - Ubin logo Kinetic Ascent tersusun presisi dengan pendar emerald-cyan
 * - Cincin orbital progres & bilah pemuat halus di bawah wordmark
 * - Saat [ready], logo melayang mulus (shared-element) ke posisi LogoSpot di Welcome/Login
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
        @Suppress("DEPRECATION")
        val hz = w.windowManager.defaultDisplay.supportedModes.maxOfOrNull { it.refreshRate } ?: 60f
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
            val dt = ((now - last) / 1e9f).coerceIn(0f, 1f / 24f)
            last = now
            t += dt
            return dt
        }
        while (!((t >= SPLASH_MIN && isReady) || t >= SPLASH_MAX)) step()
        reveal()
        step()
        while (exit < 1f) exit = (exit + step() / SPLASH_EXIT).coerceAtMost(1f)
        done()
    }

    var home by remember { mutableStateOf(Offset.Zero) }
    DisposableEffect(Unit) {
        LogoSpot.flying = true
        onDispose { LogoSpot.flying = false }
    }

    val exitEase = FastOutSlowInEasing.transform(exit)
    val bgAlpha = (1f - outCubic(exit)).coerceIn(0f, 1f)
    val chromeAlpha = (1f - seg(exit, 0f, 0.55f)).coerceIn(0f, 1f)
    val form = outCubic(seg(t, 0f, 0.65f))
    val wordIn = outCubic(seg(t, 0.36f, 0.85f))
    val barIn = outCubic(seg(t, 0.52f, 0.95f))
    val loop = (t / SPLASH_LOOP) % 1f
    val loadProg = if (isReady) {
        outCubic(seg(t, 0.1f, SPLASH_MIN)).coerceIn(0f, 1f)
    } else {
        (0.18f + 0.68f * outCubic(seg(t, 0.1f, SPLASH_MAX * 0.85f))).coerceIn(0f, 0.88f)
    }

    Box(
        Modifier.fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
            },
        contentAlignment = Alignment.Center
    ) {
        // Latar obsidian dengan atmosfer emerald-cyan yang bernapas pelan
        Canvas(Modifier.fillMaxSize().graphicsLayer { alpha = bgAlpha }) {
            drawRect(Night)
            val breath = 0.5f + 0.5f * sin(t * 2.1f)
            val cTop = Offset(size.width * 0.5f, size.height * 0.42f)
            val rMain = size.minDimension * (0.68f + 0.08f * breath)
            drawCircle(
                Brush.radialGradient(
                    listOf(
                        BrandMint.copy(alpha = (0.16f + 0.05f * breath) * form),
                        BrandCyan.copy(alpha = (0.08f + 0.03f * breath) * form),
                        Color.Transparent
                    ),
                    cTop, rMain
                ),
                rMain, cTop
            )
            // Cincin orbital konsentris presisi di sekeliling logo
            val ringBase = 98.dp.toPx()
            listOf(1.0f to 0.14f, 1.38f to 0.07f).forEachIndexed { idx, (mult, a) ->
                val rr = ringBase * mult * (0.85f + 0.15f * form)
                drawCircle(BrandMint.copy(alpha = a * chromeAlpha), rr, cTop, style = Stroke(1.dp.toPx()))
                if (idx == 0) {
                    val ang = t * 1.45f - PI.toFloat() / 2f
                    drawArc(
                        Brush.sweepGradient(listOf(Color.Transparent, BrandCyan.copy(0.55f), BrandMint)),
                        startAngle = (t * 165f) % 360f,
                        sweepAngle = 105f,
                        useCenter = false,
                        topLeft = Offset(cTop.x - rr, cTop.y - rr),
                        size = Size(rr * 2f, rr * 2f),
                        style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round),
                        alpha = chromeAlpha
                    )
                    val dot = Offset(cTop.x + cos(ang) * rr, cTop.y + sin(ang) * rr)
                    drawCircle(BrandMintHi.copy(0.95f * chromeAlpha), 2.8.dp.toPx(), dot)
                }
            }
        }

        // Logo utama — meluncur ke LogoSpot.rect saat transisi keluar
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.42f))
            Box(
                Modifier.size(136.dp)
                    .onGloballyPositioned {
                        val c = it.boundsInRoot().center
                        if (c != Offset.Zero) home = c
                    }
                    .graphicsLayer {
                        val target = LogoSpot.rect
                        var z = 0.72f + 0.28f * backOut(form)
                        if (target != null && target.width > 0f && home != Offset.Zero) {
                            translationX = (target.center.x - home.x) * exitEase
                            translationY = (target.center.y - home.y) * exitEase
                            z *= 1f + (target.width / size.width - 1f) * exitEase
                        } else {
                            z *= 1f + 0.22f * exitEase
                            alpha = 1f - exitEase
                        }
                        scaleX = z; scaleY = z
                    }
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawPushLogo(intro = seg(t, 0.05f, 0.72f), loop = loop, withTile = true)
                }
            }

            Spacer(Modifier.height(28.dp))

            // Wordmark Push
            Column(
                Modifier.graphicsLayer {
                    alpha = wordIn * chromeAlpha
                    translationY = (1f - wordIn) * 16.dp.toPx()
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                T("Push", 32, FontWeight.ExtraBold, Color.White, ls = -1.0f, max = 1)
                Spacer(Modifier.height(4.dp))
                T(
                    "GitHub langsung dari ponsel",
                    13, FontWeight.Medium, Color(0xFF8FA3B0), max = 1
                )
            }

            Spacer(Modifier.weight(0.58f))

            // Bilah loading bawah yang elegan
            Column(
                Modifier.padding(bottom = 42.dp).graphicsLayer {
                    alpha = barIn * chromeAlpha
                    translationY = (1f - barIn) * 10.dp.toPx()
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Canvas(Modifier.width(176.dp).height(4.dp).clip(CircleShape)) {
                    drawRoundRect(Color.White.copy(0.10f), Offset.Zero, size, CornerRadius(size.height / 2f))
                    val fillW = (size.width * loadProg).coerceAtLeast(size.height)
                    drawRoundRect(
                        Brush.horizontalGradient(listOf(BrandCyan, BrandMint, BrandMintHi)),
                        Offset.Zero, Size(fillW, size.height), CornerRadius(size.height / 2f)
                    )
                    // Kilau sapuan di atas bilah loading
                    val shimmerX = ((t * 1.15f) % 1.4f - 0.2f) * fillW
                    drawRoundRect(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.White.copy(0.75f), Color.Transparent),
                            shimmerX - 28.dp.toPx(), shimmerX + 28.dp.toPx()
                        ),
                        Offset.Zero, Size(fillW, size.height), CornerRadius(size.height / 2f)
                    )
                }
                val statusText = when {
                    !isReady && t > 1.3f -> "Memverifikasi sesi GitHub…"
                    isReady && t > SPLASH_MIN * 0.85f -> "Siap · v$APP_VER"
                    else -> "Menyiapkan ruang kerja · v$APP_VER"
                }
                T(statusText, 12, FontWeight.Medium, Color(0xFF6E8290), max = 1)
            }
        }
    }
}

/** Posisi logo di halaman tujuan agar logo dari Splash dapat mendarat mulus di sana. */
object LogoSpot {
    var rect by mutableStateOf<Rect?>(null)
    var flying by mutableStateOf(false)
    var owner by mutableStateOf<Any?>(null)
}
