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

/** Navbar melayang: sorotan yang meluncur halus, tanpa garis. */
@Composable
fun TabBar(tab: Int, onTab: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val pos = animateFloatAsState(tab.toFloat(), spring(dampingRatio = .9f, stiffness = 500f), label = "nav")
    val a = P.accent; val b = P.indigo
    val shape = RoundedCornerShape(rad(26))
    Box(Modifier.fillMaxWidth().background(P.bg).navigationBarsPadding().padding(horizontal = 14.dp, vertical = 8.dp)) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().height(66.dp).shadow(12.dp, shape).clip(shape).background(P.card)
        ) {
            val cell = maxWidth / 4
            Canvas(Modifier.matchParentSize()) {
                val c = cell.toPx(); val pad = 10.dp.toPx(); val h = size.height - 12.dp.toPx()
                drawRoundRect(a.copy(.14f), Offset(pos.value * c + pad, 6.dp.toPx()), Size(c - pad * 2, h), CornerRadius(18.dp.toPx(), 18.dp.toPx()))
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("Beranda" to G.Home, "Repo" to G.Folder, "Push" to G.Up, "Profil" to G.Person).forEachIndexed { i, item ->
                    val on = tab == i
                    val c by animateColorAsState(if (on) P.accent else P.mute, tween(220), label = "fg")
                    val pop = animateFloatAsState(if (on) 1f else 0f, spring(dampingRatio = .85f, stiffness = 500f), label = "pop")
                    Column(
                        Modifier.weight(1f).height(66.dp).pressable(scale = .9f) {
                            if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTab(i)
                        },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                    ) {
                        Glyph(item.second, c, 23.dp, filled = on, modifier = Modifier.graphicsLayer {
                            val v = pop.value
                            scaleX = 1f + .12f * v; scaleY = 1f + .12f * v
                            translationY = -2.dp.toPx() * v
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
