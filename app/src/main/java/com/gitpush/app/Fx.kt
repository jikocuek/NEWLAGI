package com.gitpush.app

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

/** Navbar kapsul melayang: warna diturunkan dari tema, indikator meluncur, tombol buat di tengah. */
@Composable
fun TabBar(tab: Int, onTab: (Int) -> Unit, onAdd: () -> Unit, onSettings: () -> Unit, modifier: Modifier = Modifier) {
    val haptic = LocalHapticFeedback.current
    fun buzz() { if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    val a = P.accent
    val surface = lerp(P.card, a, if (P.dark) .08f else .04f)
    val edge = a.copy(if (P.dark) .20f else .14f)
    val sh = RoundedCornerShape(rad(38))
    var prev by remember { mutableIntStateOf(tab) }
    val right = tab >= prev
    SideEffect { prev = tab }
    val tr = updateTransition(if (tab == 2) 3 else tab, label = "nav")
    val l by tr.animateFloat({ spring(dampingRatio = .74f, stiffness = if (right) 260f else 650f) }, label = "l") { it.toFloat() }
    val r by tr.animateFloat({ spring(dampingRatio = .74f, stiffness = if (right) 650f else 260f) }, label = "r") { it + 1f }
    val live = rememberInfiniteTransition(label = "live")
    val pulse = live.animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearOutSlowInEasing)), label = "pulse")
    var spin by remember { mutableIntStateOf(0) }
    val turn by animateFloatAsState(spin * 90f, spring(dampingRatio = .5f, stiffness = 260f), label = "turn")

    @Composable
    fun RowScope.Item(label: String, g: G, on: Boolean, click: () -> Unit) {
        val fg by animateColorAsState(if (on) a else P.mute, tween(220), label = "fg")
        val pop by animateFloatAsState(if (on) 1.08f else 1f, spring(dampingRatio = .5f, stiffness = 420f), label = "pop")
        var taps by remember { mutableIntStateOf(0) }
        val wig = remember { Animatable(0f) }
        LaunchedEffect(taps, on) {
            if (on || taps > 0) { wig.snapTo(if (g == G.Gear) -90f else -16f); wig.animateTo(0f, spring(dampingRatio = .3f, stiffness = 340f)) }
        }
        Column(Modifier.weight(1f).height(60.dp).pressable(scale = .86f) { buzz(); taps++; click() },
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Glyph(g, fg, 23.dp, filled = on, modifier = Modifier.graphicsLayer { scaleX = pop; scaleY = pop; rotationZ = wig.value })
            Spacer(Modifier.height(3.dp))
            T(label, 10, if (on) FontWeight.Bold else FontWeight.Medium, fg, max = 1)
        }
    }

    Box(modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
        BoxWithConstraints(Modifier.widthIn(max = 440.dp).fillMaxWidth()
            .shadow(22.dp, sh, ambientColor = Color.Black.copy(.35f), spotColor = a.copy(.45f))
            .clip(sh).background(surface).border(1.dp, edge, sh).padding(7.dp)) {
            val cell = maxWidth / 5
            Box(Modifier.offset(x = cell * l).width(cell * (r - l).coerceAtLeast(.7f)).height(60.dp).padding(horizontal = 2.dp)
                .clip(RoundedCornerShape(rad(30))).background(a.copy(if (P.dark) .17f else .11f)))
            Row(Modifier.fillMaxWidth()) {
                Item("Repo", G.Folder, tab == 0) { onTab(0) }
                Item("Push", G.Up, tab == 1) { onTab(1) }
                Box(Modifier.weight(1f).height(60.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(52.dp).graphicsLayer { val s = 1f + pulse.value * .35f; scaleX = s; scaleY = s; alpha = 1f - pulse.value }
                        .clip(CircleShape).background(a.copy(.45f)))
                    Box(Modifier.size(52.dp).pressable(scale = .78f) { buzz(); spin++; onAdd() }.clip(CircleShape).background(a),
                        contentAlignment = Alignment.Center) { Glyph(G.Plus, Color.White, 26.dp, modifier = Modifier.graphicsLayer { rotationZ = turn }) }
                }
                Item("Profil", G.Person, tab == 2) { onTab(2) }
                Item("Atur", G.Gear, false) { onSettings() }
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
