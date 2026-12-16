package com.gitpush.app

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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val MarkBg = listOf(Color(0xFF7C5CFF), Color(0xFF2F6BFF), Color(0xFF0B1B4D))
private val Amber = Color(0xFFFFC24B)

/** Logo baru: panah push + cabang commit. Koordinat 108x108, p = progres gambar 0..1. */
private fun DrawScope.drawMark(k: Float, ox: Float, oy: Float, p: Float = 1f) {
    fun o(x: Float, y: Float) = Offset(ox + x * k, oy + y * k)
    fun part(a: Float, b: Float) = ((p - a) / (b - a)).coerceIn(0f, 1f)
    val w = 8f * k
    val br = part(.6f, .9f)
    if (br > 0f) {
        val full = Path().apply { val s = o(54f, 63f); moveTo(s.x, s.y); val c = o(70f, 63f); val e = o(70f, 53f); quadraticBezierTo(c.x, c.y, e.x, e.y) }
        val seg = Path(); val m = PathMeasure(); m.setPath(full, false); m.getSegment(0f, m.length * br, seg, true)
        drawPath(seg, Amber, style = Stroke(5f * k, cap = StrokeCap.Round))
    }
    drawCircle(Amber, 5.5f * k * part(.85f, 1f), o(70f, 52f))
    val st = part(.1f, .55f)
    if (st > 0f) drawLine(Color.White, o(54f, 68f), o(54f, 68f - 31f * st), w, StrokeCap.Round)
    val ch = part(.45f, .75f)
    if (ch > 0f) listOf(-1f, 1f).forEach { d ->
        drawLine(Color.White, o(54f, 36f), o(54f + d * 14f * ch, 36f + 14f * ch), w, StrokeCap.Round)
    }
    drawCircle(Color.White, 6f * k * part(0f, .2f), o(54f, 73f), style = Stroke(4f * k))
}

@Composable
fun AppIcon(sz: Dp, modifier: Modifier = Modifier, progress: () -> Float = { 1f }) {
    Canvas(modifier.size(sz).clip(RoundedCornerShape(sz * .28f))) {
        drawRect(Brush.linearGradient(MarkBg, Offset.Zero, Offset(size.width, size.height)))
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(.28f), Color.Transparent), Offset(size.width * .25f, 0f), size.width), size.width, Offset(size.width * .25f, 0f))
        val k = size.width / 72f
        drawMark(k, -18f * k, -18f * k, progress())
    }
}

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

/** Intro: ikon muncul, panah tergambar, lalu nama naik. */
@Composable
fun Splash(onDone: () -> Unit) {
    val sc = remember { Animatable(.7f) }
    val draw = remember { Animatable(0f) }
    val tx = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { sc.animateTo(1f, spring(dampingRatio = .6f, stiffness = 200f)) }
        launch { delay(120); draw.animateTo(1f, tween(850, easing = FastOutSlowInEasing)) }
        delay(600); tx.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        delay(450); onDone()
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Aurora(Modifier.fillMaxSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AppIcon(112.dp, Modifier.graphicsLayerFx { scaleX = sc.value; scaleY = sc.value }) { draw.value }
            Spacer(Modifier.height(24.dp))
            Column(Modifier.graphicsLayerFx { alpha = tx.value; translationY = (1f - tx.value) * 20.dp.toPx() }, horizontalAlignment = Alignment.CenterHorizontally) {
                T("GitPush", 36, FontWeight.ExtraBold, ls = -0.8f)
                T("Push ke GitHub, mulus.", 16, color = P.mute)
                Spacer(Modifier.height(20.dp))
                Loader(Modifier.width(96.dp))
            }
        }
    }
}

/** Navbar bawah: pil aktif meluncur dan melar mengikuti arah. */
@Composable
fun TabBar(tab: Int, onTab: (Int) -> Unit, modifier: Modifier = Modifier) {
    val labels = listOf("Repositori", "Push", "Profil")
    val glyphs = listOf(G.Folder, G.Up, G.Person)
    val haptic = LocalHapticFeedback.current
    var prev by remember { mutableIntStateOf(tab) }
    val right = tab >= prev
    SideEffect { prev = tab }
    val tr = updateTransition(tab, label = "nav")
    val l by tr.animateFloat({ spring(dampingRatio = .8f, stiffness = if (right) 260f else 600f) }, label = "l") { it.toFloat() }
    val r by tr.animateFloat({ spring(dampingRatio = .8f, stiffness = if (right) 600f else 260f) }, label = "r") { it + 1f }
    val a = P.accent; val b = P.indigo
    Box(modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 10.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth().glass(RoundedCornerShape(rad(30)), strong = true).padding(7.dp)) {
            val cell = maxWidth / 3
            Box(Modifier.offset(x = cell * l).width(cell * (r - l).coerceAtLeast(.6f)).height(56.dp)
                .clip(RoundedCornerShape(rad(24))).background(Brush.linearGradient(listOf(a, b))))
            Row(Modifier.fillMaxWidth()) {
                labels.forEachIndexed { i, label ->
                    val on = tab == i
                    val fg = if (on) Color.White else P.mute
                    val pop by animateFloatAsState(if (on) 1.12f else 1f, spring(dampingRatio = .45f, stiffness = 400f), label = "pop")
                    Column(Modifier.weight(1f).height(56.dp).pressable(scale = .9f) {
                        if (!on && Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTab(i)
                    }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Glyph(glyphs[i], fg, 22.dp, filled = on, modifier = Modifier.graphicsLayerFx { scaleX = pop; scaleY = pop })
                        Spacer(Modifier.height(3.dp))
                        T(label, 11, FontWeight.Bold, fg, max = 1)
                    }
                }
            }
        }
    }
}

/** Navbar atas semua halaman. */
@Composable
fun TopBar(
    title: String, collapsed: Boolean, modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null
) {
    val a by animateFloatAsState(if (collapsed) 1f else 0f, spring(stiffness = 300f), label = "tb")
    Column(modifier.fillMaxWidth().background(P.bar.copy(alpha = P.bar.alpha * a)).statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(44.dp)) {
            T(title, 17, FontWeight.Bold, max = 1, align = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 96.dp).graphicsLayerFx { alpha = a; translationY = (1f - a) * 10.dp.toPx() })
            Box(Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) { leading?.invoke() }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 20.dp)) { trailing?.invoke() }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).graphicsLayerFx { alpha = a }
            .background(Brush.horizontalGradient(listOf(Color.Transparent, P.accent.copy(.55f), Color.Transparent))))
    }
}

@Composable
fun BackButton(label: String, onClick: () -> Unit) =
    Row(Modifier.pressable(scale = .92f, onClick = onClick).clip(CircleShape).background(P.accent.copy(.13f))
        .padding(start = 8.dp, end = 14.dp, top = 7.dp, bottom = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Glyph(G.Next, P.accent, 16.dp, modifier = Modifier.graphicsLayerFx { rotationZ = 180f })
        Spacer(Modifier.width(4.dp))
        T(label, 15, FontWeight.SemiBold, P.accent, max = 1, modifier = Modifier.widthIn(max = 130.dp))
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
