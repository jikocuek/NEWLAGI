package com.gitpush.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Logo melayang dengan cincin orbit emerald; bisa digeser. */
@Composable
fun IsoStack(modifier: Modifier = Modifier, interactive: Boolean = true) {
    val t = rememberInfiniteTransition(label = "mk")
    val ph = t.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(4800, easing = LinearEasing)), label = "mkp")
    var target by remember { mutableFloatStateOf(0f) }
    val drag = animateFloatAsState(target, spring(dampingRatio = 0.55f, stiffness = 180f), label = "mkd")
    val accent = P.accent
    Box(modifier.then(if (!interactive) Modifier else Modifier.pointerInput(Unit) {
        detectHorizontalDragGestures(onDragEnd = { target = 0f }, onDragCancel = { target = 0f }) { c, a ->
            c.consume(); target = (target + a / 160f).coerceIn(-1f, 1f)
        }
    }), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.minDimension
            drawCircle(Brush.radialGradient(listOf(accent.copy(0.28f), Color.Transparent), center, s * 0.5f), s * 0.5f, center)
            listOf(0.38f, 0.47f).forEachIndexed { i, r ->
                drawCircle(accent.copy(0.20f - i * 0.07f), s * r, style = Stroke(1.dp.toPx()))
                val a = ph.value * (if (i == 0) 1 else -1) + i * 2f
                drawCircle(if (i == 0) BrandCyan else accent, 3.5.dp.toPx(), center + Offset(cos(a), sin(a)) * (s * r))
            }
        }
        BoxWithConstraints {
            AppIcon(minOf(maxWidth, maxHeight) * 0.52f, Modifier.graphicsLayer {
                translationY = sin(ph.value) * 5.dp.toPx()
                rotationY = drag.value * 28f
                cameraDistance = 12f * density
            })
        }
    }
}

/** Pemuat: garis cahaya gradien yang meluncur mulus. */
@Composable
fun Loader(modifier: Modifier = Modifier.fillMaxWidth()) {
    val t = rememberInfiniteTransition(label = "ld")
    val v = t.animateFloat(-0.35f, 1.05f, infiniteRepeatable(tween(1100, easing = IosEase)), label = "ldv")
    val a = P.accent; val b = P.indigo; val track = P.fill
    Canvas(modifier.height(3.5.dp).clip(CircleShape)) {
        drawRect(track)
        val x = v.value * size.width
        val w = size.width * 0.36f
        drawRoundRect(
            Brush.horizontalGradient(listOf(Color.Transparent, a, b, Color.Transparent), x, x + w),
            Offset(x, 0f), Size(w, size.height), CornerRadius(size.height / 2f)
        )
    }
}

/** Kerangka kartu: avatar + baris teks dengan kilau halus bergelombang. */
@Composable
fun Skeleton(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "sk")
    val v = t.animateFloat(-0.4f, 1.4f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "skv")
    val ink = P.ink
    Canvas(modifier.glass(RoundedCornerShape(rad(18)))) {
        val pad = 16.dp.toPx(); val h = 12.dp.toPx()
        val sweep = v.value * size.width
        val brush = Brush.linearGradient(
            listOf(ink.copy(0.06f), ink.copy(0.14f), ink.copy(0.06f)),
            Offset(sweep - size.width * 0.4f, 0f),
            Offset(sweep + size.width * 0.4f, size.height)
        )
        drawCircle(brush, 20.dp.toPx(), Offset(pad + 20.dp.toPx(), pad + 20.dp.toPx()))
        val x = pad + 52.dp.toPx()
        listOf(0.58f, 0.80f, 0.38f).forEachIndexed { i, f ->
            drawRoundRect(brush, Offset(x, pad + 2.dp.toPx() + i * 24.dp.toPx()), Size((size.width - x - pad) * f, h), CornerRadius(h))
        }
    }
}

/** Navbar dok mengambang dengan pil aktif yang meluncur mulus menggunakan spring geometry. */
@Composable
fun TabBar(tab: Int, onTab: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val items = listOf("Beranda" to G.Home, "Repo" to G.Folder, "Push" to G.Up, "Profil" to G.Person)
    val shape = RoundedCornerShape(if (Cfg.style == 2) 32.dp else 28.dp)
    val surface = when (Cfg.style) {
        1 -> P.bg.copy(alpha = 0.84f)
        2 -> P.card
        else -> if (P.dark) Color(0xEC10171E) else Color(0xF2FFFFFF)
    }
    val edge = when (Cfg.style) {
        0 -> if (P.dark) Color.White.copy(0.12f) else P.rule
        else -> Color.White.copy(if (P.dark) 0.20f else 0.85f)
    }
    val pillBrush = Brush.linearGradient(listOf(P.accent, P.indigo))
    val activeFg = if (P.accent.luminance() > 0.58f) Color(0xFF06110D) else Color.White

    Box(
        Modifier.fillMaxWidth().navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().widthIn(max = 420.dp)
                .shadow(if (P.dark) 18.dp else 12.dp, shape, ambientColor = Color.Black.copy(0.28f), spotColor = Color.Black.copy(0.24f))
                .clip(shape)
                .background(surface)
                .border(if (Cfg.style == 2) 2.dp else 1.dp, edge, shape)
                .padding(6.dp)
        ) {
            val slotW = maxWidth / items.size
            val indicatorX by animateDpAsState(
                targetValue = slotW * tab,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 460f),
                label = "tabX"
            )
            // Pil indikator yang meluncur halus di belakang tab aktif
            Box(
                Modifier.offset(x = indicatorX).width(slotW).height(52.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(pillBrush)
                    .drawBehind {
                        drawRect(Brush.verticalGradient(listOf(Color.White.copy(0.22f), Color.Transparent)))
                    }
            )
            Row(Modifier.fillMaxWidth()) {
                items.forEachIndexed { i, (label, glyph) ->
                    val on = tab == i
                    val k by animateFloatAsState(
                        if (on) 1f else 0f,
                        spring(dampingRatio = 0.85f, stiffness = 480f),
                        label = "nav_$i"
                    )
                    val fg = lerp(P.mute, activeFg, k)
                    Column(
                        Modifier.weight(1f).height(52.dp).clip(RoundedCornerShape(22.dp))
                            .pressable(scale = 0.92f) {
                                if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTab(i)
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Glyph(
                            glyph, fg, 20.dp, filled = on,
                            modifier = Modifier.graphicsLayer {
                                val z = 1f + 0.08f * k
                                scaleX = z; scaleY = z
                                translationY = -1.dp.toPx() * k
                            }
                        )
                        Spacer(Modifier.height(2.dp))
                        T(label, 10, if (on) FontWeight.Bold else FontWeight.Medium, fg, max = 1)
                    }
                }
            }
        }
    }
}

/** Navbar atas dengan transisi latar & garis bawah yang mulus saat digulir. */
@Composable
fun TopBar(
    title: String, collapsed: Boolean, modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null
) {
    val bg by animateColorAsState(
        if (collapsed) P.bg.copy(alpha = if (P.dark) 0.90f else 0.92f) else Color.Transparent,
        tween(220, easing = IosEase), label = "tbBg"
    )
    val line by animateColorAsState(
        if (collapsed) P.rule else Color.Transparent,
        tween(220, easing = IosEase), label = "tbLine"
    )
    val titleAlpha by animateFloatAsState(
        if (collapsed) 1f else 0f,
        tween(200, easing = IosEase), label = "tbTitle"
    )
    val titleShift by animateFloatAsState(
        if (collapsed) 0f else 8f,
        tween(220, easing = IosEase), label = "tbShift"
    )
    Column(modifier.fillMaxWidth().background(bg).statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(48.dp)) {
            T(
                title, 16, FontWeight.Bold, max = 1, align = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 96.dp)
                    .graphicsLayer { alpha = titleAlpha; translationY = titleShift.dp.toPx() }
            )
            Box(Modifier.align(Alignment.CenterStart).padding(start = 10.dp)) { leading?.invoke() }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) { trailing?.invoke() }
        }
        Box(Modifier.fillMaxWidth().height(0.8.dp).background(line))
    }
}

@Composable
fun BackButton(label: String, onClick: () -> Unit) =
    Row(
        Modifier.clip(CircleShape).pressable(scale = 0.94f, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Glyph(G.Next, P.accent, 16.dp, modifier = Modifier.graphicsLayer { rotationZ = 180f })
        Spacer(Modifier.width(4.dp))
        T(label, 15, FontWeight.SemiBold, P.accent, max = 1, modifier = Modifier.widthIn(max = 130.dp))
    }

/** Indikator welcome morphing kapsul yang mengikuti geseran jari secara real-time. */
@Composable
fun PagerDots(st: PagerState, modifier: Modifier = Modifier) {
    val a = P.accent; val off = P.mute.copy(0.28f)
    Canvas(modifier.height(8.dp).width((st.pageCount * 22).dp)) {
        val h = size.height
        val baseW = h
        val activeExtra = 20.dp.toPx()
        val gap = 8.dp.toPx()
        val n = st.pageCount
        val totalW = n * baseW + activeExtra + (n - 1) * gap
        var x = (size.width - totalW) / 2f
        val pos = (st.currentPage + st.currentPageOffsetFraction).coerceIn(0f, (n - 1).toFloat())
        repeat(n) { i ->
            val weight = (1f - kotlin.math.abs(pos - i)).coerceIn(0f, 1f)
            val w = baseW + activeExtra * weight
            val col = lerp(off, a, weight)
            drawRoundRect(col, Offset(x, 0f), Size(w, h), CornerRadius(h / 2f))
            x += w + gap
        }
    }
}
