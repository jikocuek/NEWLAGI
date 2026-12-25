package com.gitpush.app

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.border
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

private val Amber = Color(0xFFC8F56A)   // hijau limau, warna penanda logo

/** Logo melayang dengan cincin orbit; bisa digeser. */
@Composable
fun IsoStack(modifier: Modifier = Modifier, interactive: Boolean = true) {
    val t = rememberInfiniteTransition(label = "mk")
    val ph = t.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(4800, easing = LinearEasing)), label = "mkp")
    var target by remember { mutableFloatStateOf(0f) }
    val drag = animateFloatAsState(target, spring(dampingRatio = .45f, stiffness = 160f), label = "mkd")
    val accent = P.accent
    Box(modifier.then(if (!interactive) Modifier else Modifier.pointerInput(Unit) {
        detectHorizontalDragGestures(onDragEnd = { target = 0f }, onDragCancel = { target = 0f }) { c, a ->
            c.consume(); target = (target + a / 160f).coerceIn(-1f, 1f)
        }
    }), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.minDimension
            drawCircle(Brush.radialGradient(listOf(accent.copy(.35f), Color.Transparent), center, s * .5f), s * .5f, center)
            listOf(.38f, .47f).forEachIndexed { i, r ->
                drawCircle(accent.copy(.22f - i * .08f), s * r, style = Stroke(1.dp.toPx()))
                val a = ph.value * (if (i == 0) 1 else -1) + i * 2f
                drawCircle(if (i == 0) Amber else accent, 4.dp.toPx(), center + Offset(kotlin.math.cos(a), sin(a)) * (s * r))
            }
        }
        BoxWithConstraints {
            AppIcon(minOf(maxWidth, maxHeight) * .52f, Modifier.graphicsLayerFx {
                translationY = sin(ph.value) * 6.dp.toPx(); rotationY = drag.value * 35f; cameraDistance = 12f * density
            })
        }
    }
}

private fun Modifier.graphicsLayerFx(block: androidx.compose.ui.graphics.GraphicsLayerScope.() -> Unit) = this.then(Modifier.graphicsLayer(block))

/** Pemuat halus: dua segmen bergradasi dengan percepatan lembut. */
@Composable
fun Loader(modifier: Modifier = Modifier.fillMaxWidth()) {
    val t = rememberInfiniteTransition(label = "ld")
    val v = t.animateFloat(0f, 1f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "ldv")
    val a = P.accent; val b = P.indigo; val track = P.fill
    Canvas(modifier.height(4.dp).clip(CircleShape)) {
        drawRect(track)
        listOf(0f, .5f).forEach { off ->
            val x = (v.value + off) % 1f
            val head = FastOutSlowInEasing.transform((x * 1.3f).coerceAtMost(1f))
            val tail = FastOutSlowInEasing.transform(((x - .25f) / .75f).coerceIn(0f, 1f))
            if (head > tail) drawRoundRect(Brush.horizontalGradient(listOf(a, b), tail * size.width, head * size.width + 1f),
                Offset(tail * size.width, 0f), Size((head - tail) * size.width, size.height), CornerRadius(size.height))
        }
    }
}

/** Kerangka kartu: avatar + baris teks yang berdenyut bergelombang. */
@Composable
fun Skeleton(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "sk")
    val v = t.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "skv")
    val ink = P.ink
    Canvas(modifier.glass(RoundedCornerShape(rad(24)))) {
        val pad = 18.dp.toPx(); val h = 12.dp.toPx()
        fun c(i: Int) = ink.copy(.07f + .06f * (sin(v.value - i * .7f) + 1f) / 2f)
        drawCircle(c(0), 18.dp.toPx(), Offset(pad + 18.dp.toPx(), pad + 18.dp.toPx()))
        val x = pad + 48.dp.toPx()
        listOf(.55f, .75f, .35f).forEachIndexed { i, f ->
            drawRoundRect(c(i + 1), Offset(x, pad + i * 24.dp.toPx()), Size((size.width - x - pad) * f, h), CornerRadius(h))
        }
    }
}

/** Navbar melayang: indikator cair, berkas cahaya di tepi, dan percikan saat tab dipilih. */
@Composable
fun TabBar(tab: Int, onTab: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val burst = remember { Animatable(1f) }
    var shownTab by remember { mutableIntStateOf(tab) }
    LaunchedEffect(tab) {
        if (tab != shownTab) {
            shownTab = tab
            if (Cfg.anim) { burst.snapTo(0f); burst.animateTo(1f, tween(600, easing = IosEase)) }
        }
    }
    // tepi depan melaju cepat, tepi belakang menyusul: indikator tampak meregang
    val move = updateTransition(tab, label = "nav")
    val left = move.animateFloat(transitionSpec = {
        if (targetState > initialState) spring(dampingRatio = .85f, stiffness = 170f) else spring(dampingRatio = .72f, stiffness = 620f)
    }, label = "navl") { it.toFloat() }
    val right = move.animateFloat(transitionSpec = {
        if (targetState > initialState) spring(dampingRatio = .72f, stiffness = 620f) else spring(dampingRatio = .85f, stiffness = 170f)
    }, label = "navr") { it + 1f }
    val a = P.accent; val b = P.indigo
    val shape = RoundedCornerShape(rad(26))
    Box(Modifier.fillMaxWidth().background(P.bg).navigationBarsPadding().padding(horizontal = 14.dp, vertical = 8.dp)) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().height(66.dp).borderBeam(true, rad(26), a, 4200)
                .shadow(12.dp, shape).clip(shape).background(P.card).border(1.dp, P.rule, shape)
        ) {
            val cell = maxWidth / 4
            Canvas(Modifier.matchParentSize()) {
                val c = cell.toPx()
                val pad = 8.dp.toPx()
                val x0 = left.value * c + pad
                val x1 = (right.value * c - pad).coerceAtLeast(x0 + 1f)
                val stretch = ((x1 - x0) / (c - pad * 2)).coerceAtLeast(1f)
                val h = (size.height - 14.dp.toPx()) / (1f + (stretch - 1f) * .25f)
                val mid = (x0 + x1) / 2
                val glowAt = Offset(mid, size.height)
                drawCircle(Brush.radialGradient(listOf(a.copy(.38f), Color.Transparent), glowAt, c * .8f), c * .8f, glowAt)
                drawRoundRect(Brush.horizontalGradient(listOf(a.copy(.26f), b.copy(.24f)), x0, x1),
                    Offset(x0, (size.height - h) / 2), Size(x1 - x0, h), CornerRadius(h / 2, h / 2))
                drawRoundRect(a, Offset(mid - 13.dp.toPx(), 0f), Size(26.dp.toPx(), 3.5.dp.toPx()), CornerRadius(2.dp.toPx(), 2.dp.toPx()))
                val p = burst.value
                if (p < 1f) {
                    val at = Offset((tab + .5f) * c, size.height * .40f)
                    drawCircle(a.copy(.55f * (1f - p)), 8.dp.toPx() + 30.dp.toPx() * p, at, style = Stroke(2.dp.toPx() * (1f - p)))
                    repeat(8) { i ->
                        val ang = i * (2f * PI.toFloat() / 8f)
                        val d = 14.dp.toPx() + 26.dp.toPx() * p
                        drawCircle((if (i % 2 == 0) a else Amber).copy(1f - p), 3.dp.toPx() * (1f - p * .6f),
                            at + Offset(cos(ang) * d, sin(ang) * d))
                    }
                }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("Beranda" to G.Bolt, "Repo" to G.Folder, "Push" to G.Up, "Profil" to G.Person).forEachIndexed { i, item ->
                    val on = tab == i
                    val c by animateColorAsState(if (on) P.accent else P.mute, tween(220), label = "fg")
                    val pop = animateFloatAsState(if (on) 1f else 0f, spring(dampingRatio = .4f, stiffness = 380f), label = "pop")
                    Column(
                        Modifier.weight(1f).height(66.dp).pressable(scale = .9f) {
                            if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTab(i)
                        },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                    ) {
                        Glyph(item.second, c, 23.dp, filled = on, modifier = Modifier.graphicsLayer {
                            val v = pop.value
                            scaleX = 1f + .22f * v; scaleY = 1f + .22f * v
                            translationY = -2.dp.toPx() * v
                            rotationZ = if (Cfg.anim) sin(v * PI.toFloat()) * -12f else 0f
                        })
                        Spacer(Modifier.height(4.dp))
                        T(item.first, 11, if (on) FontWeight.Bold else FontWeight.Medium, c, max = 1)
                    }
                }
            }
        }
    }
}

/** Navbar atas; latar muncul setelah halaman digulir. */
@Composable
fun TopBar(
    title: String, collapsed: Boolean, modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null
) {
    Column(modifier.fillMaxWidth().background(if (collapsed) P.bg else Color.Transparent).statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(44.dp)) {
            if (collapsed) T(title, 16, FontWeight.SemiBold, max = 1, align = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 96.dp))
            Box(Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) { leading?.invoke() }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) { trailing?.invoke() }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(if (collapsed) P.rule else Color.Transparent))
    }
}

@Composable
fun BackButton(label: String, onClick: () -> Unit) =
    Row(Modifier.pressable(onClick = onClick).padding(vertical = 8.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Glyph(G.Next, P.accent, 16.dp, modifier = Modifier.graphicsLayer { rotationZ = 180f })
        Spacer(Modifier.width(4.dp))
        T(label, 15, FontWeight.Medium, P.accent, max = 1, modifier = Modifier.widthIn(max = 130.dp))
    }

/** Indikator welcome yang mengikuti geseran jari. */
@Composable
fun PagerDots(st: PagerState) {
    val a = P.accent; val off = P.mute.copy(.3f)
    Canvas(Modifier.fillMaxWidth().padding(vertical = 18.dp).height(8.dp)) {
        val d = size.height; val gap = 18.dp.toPx(); val n = st.pageCount
        val x0 = center.x - gap * (n - 1) / 2
        repeat(n) { drawCircle(off, d / 2, Offset(x0 + gap * it, d / 2)) }
        val pos = (st.currentPage + st.currentPageOffsetFraction).coerceIn(0f, n - 1f)
        val f = pos - pos.toInt()
        val left = x0 + gap * (pos.toInt() + ((f - .5f) * 2f).coerceAtLeast(0f))
        val rt = x0 + gap * (pos.toInt() + (f * 2f).coerceAtMost(1f))
        drawRoundRect(a, Offset(left - d, 0f), Size(rt - left + d * 2, d), CornerRadius(d))
    }
}
