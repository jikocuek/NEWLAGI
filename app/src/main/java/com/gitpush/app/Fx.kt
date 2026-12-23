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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.geometry.RoundRect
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val MarkBg = listOf(Color(0xFF12705F), Color(0xFF0B3F39), Color(0xFF06191C))
private val Amber = Color(0xFFC8F56A)   // hijau limau, warna penanda logo

/** Logo: dua branch menyatu lalu naik jadi panah push. Koordinat 108x108, p = progres gambar 0..1. */
private fun DrawScope.drawMark(k: Float, ox: Float, oy: Float, p: Float = 1f) {
    fun o(x: Float, y: Float) = Offset(ox + x * k, oy + y * k)
    fun part(a: Float, b: Float) = ((p - a) / (b - a)).coerceIn(0f, 1f)
    val w = 6.5f * k
    val br = part(.12f, .5f)
    if (br > 0f) listOf(40f, 68f).forEach { x ->
        val full = Path().apply {
            val s = o(x, 73f); moveTo(s.x, s.y)
            val c1 = o(x, 62f); val c2 = o(54f, 66f); val e = o(54f, 54f)
            cubicTo(c1.x, c1.y, c2.x, c2.y, e.x, e.y)
        }
        val seg = Path(); val m = PathMeasure(); m.setPath(full, false); m.getSegment(0f, m.length * br, seg, true)
        drawPath(seg, Color.White, style = Stroke(w, cap = StrokeCap.Round))
    }
    val st = part(.45f, .75f)
    if (st > 0f) drawLine(Color.White, o(54f, 54f), o(54f, 54f - 21f * st), w, StrokeCap.Round)
    val ch = part(.68f, .95f)
    if (ch > 0f) listOf(-1f, 1f).forEach { d ->
        drawLine(Amber, o(54f, 31f), o(54f + d * 14f * ch, 31f + 14f * ch), 7.5f * k, StrokeCap.Round)
    }
    val n = part(0f, .2f)
    listOf(40f, 68f).forEach { x -> drawCircle(Amber, 6f * k * n, o(x, 75f)) }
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

private fun fl(a: Float, b: Float, t: Float) = a + (b - a) * t

/**
 * Ikon yang "terbentuk": lingkaran kecil membesar jadi ubin membulat (sudut berubah dari bulat ke squircle),
 * logo tergambar goresan demi goresan, lalu kilau menyapu sekali. Semua state dibaca di fase draw.
 */
@Composable
fun FormingIcon(sz: Dp, modifier: Modifier = Modifier, form: () -> Float, draw: () -> Float, shine: () -> Float = { 0f }) {
    Canvas(modifier.size(sz)) {
        val f = form()
        val s = size.width * fl(.38f, 1f, f.coerceIn(0f, 1.2f))
        val off = (size.width - s) / 2f
        val cr = s * fl(.5f, .28f, f.coerceIn(0f, 1f))
        val clip = Path().apply { addRoundRect(RoundRect(off, off, off + s, off + s, CornerRadius(cr))) }
        clipPath(clip) {
            drawRect(Brush.linearGradient(MarkBg, Offset(off, off), Offset(off + s, off + s)))
            drawCircle(Brush.radialGradient(listOf(Color.White.copy(.28f), Color.Transparent), Offset(off + s * .25f, off), s), s, Offset(off + s * .25f, off))
            val k = s / 72f
            drawMark(k, off - 18f * k, off - 18f * k, draw())
            val sh = shine()
            if (sh > 0f && sh < 1f) {
                val x = fl(-.5f, 1.5f, sh) * s + off
                drawRect(Brush.linearGradient(
                    listOf(Color.Transparent, Color.White.copy(.38f), Color.Transparent),
                    Offset(x - s * .25f, off), Offset(x + s * .25f, off + s * .5f)
                ))
            }
        }
    }
}

/** Pemuat berupa logo: goresan tergambar, tertahan sebentar, lalu memudar. Tanpa bar atau persen. */
@Composable
fun LogoLoader(sz: Dp = 44.dp, modifier: Modifier = Modifier) {
    val v = rememberInfiniteTransition(label = "ll").animateFloat(0f, 1f, infiniteRepeatable(tween(2000, easing = LinearEasing)), label = "llv")
    Box(modifier.size(sz).graphicsLayer {
        val x = v.value
        alpha = if (x > .85f) ((1f - x) / .15f).coerceIn(0f, 1f) else 1f
    }) {
        FormingIcon(sz, form = { 1f }, draw = { FastOutSlowInEasing.transform((v.value / .6f).coerceIn(0f, 1f)) })
    }
}

/** Intro: ubin terbentuk, logo tergambar, kilau, lalu nama muncul huruf demi huruf. Tanpa progress bar. */
@Composable
fun Splash(onDone: () -> Unit) {
    val form = remember { Animatable(0f) }
    val ring = remember { Animatable(0f) }
    val draw = remember { Animatable(0f) }
    val shine = remember { Animatable(0f) }
    val halo = remember { Animatable(0f) }
    val tx = remember { Animatable(0f) }
    val a = P.accent; val amber = Amber
    LaunchedEffect(Unit) {
        launch { halo.animateTo(1f, tween(1600, easing = FastOutSlowInEasing)) }
        launch { ring.animateTo(1f, tween(950, easing = FastOutSlowInEasing)) }
        launch { delay(200); form.animateTo(1f, spring(dampingRatio = .7f, stiffness = 150f)) }
        launch { delay(560); draw.animateTo(1f, tween(1050, easing = CubicBezierEasing(.4f, 0f, .2f, 1f))) }
        launch { delay(1450); shine.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
        launch { delay(1400); tx.animateTo(1f, tween(900, easing = FastOutSlowInEasing)) }
        delay(2650); onDone()
    }
    val name = "Kodex"
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Aurora(Modifier.fillMaxSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val s = size.minDimension
                    val h = halo.value
                    drawCircle(Brush.radialGradient(listOf(a.copy(.34f * h), Color.Transparent), center, s * .5f), s * .5f, center)
                    val f = form.value.coerceIn(0f, 1f)
                    val al = (1f - ((f - .25f) / .75f).coerceIn(0f, 1f)) * .95f
                    if (al > 0f) {
                        val r = s * fl(.46f, .30f, f)
                        val sweep = 360f * ring.value
                        drawArc(
                            Brush.linearGradient(listOf(a.copy(al), amber.copy(al)), Offset(center.x - r, center.y - r), Offset(center.x + r, center.y + r)),
                            -90f, sweep, false, Offset(center.x - r, center.y - r), Size(r * 2, r * 2),
                            style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
                FormingIcon(112.dp, Modifier.graphicsLayer { alpha = (form.value * 3f).coerceIn(0f, 1f) },
                    form = { form.value }, draw = { draw.value }, shine = { shine.value })
            }
            Spacer(Modifier.height(22.dp))
            Row {
                name.forEachIndexed { i, c ->
                    Box(Modifier.graphicsLayer {
                        val p = ((tx.value * (name.length + 4) - i) / 4f).coerceIn(0f, 1f)
                        alpha = p; translationY = (1f - p) * 18.dp.toPx()
                    }) { T(c.toString(), 38, FontWeight.ExtraBold, ls = -0.8f) }
                }
            }
            Box(Modifier.graphicsLayer { alpha = ((tx.value - .55f) / .45f).coerceIn(0f, 1f) }) {
                T("Dari HP langsung ke GitHub.", 16, color = P.mute)
            }
        }
    }
}

/**
 * Navbar bawah gaya iOS terbaru: kapsul kaca melayang, lensa aktif meluncur & melar,
 * dan bisa digeser dengan jari untuk berpindah tab (ikon + label ikut membesar).
 */
@Composable
fun TabBar(tab: Int, onTab: (Int) -> Unit, modifier: Modifier = Modifier) {
    val labels = listOf("Repositori", "Push", "Profil")
    val glyphs = listOf(G.Folder, G.Up, G.Person)
    val haptic = LocalHapticFeedback.current
    var prev by remember { mutableIntStateOf(tab) }
    val right = tab >= prev
    SideEffect { prev = tab }
    var drag by remember { mutableStateOf(false) }
    val tr = updateTransition(tab, label = "nav")
    val l by tr.animateFloat({ spring(dampingRatio = .86f, stiffness = if (right) 230f else 520f) }, label = "l") { it.toFloat() }
    val r by tr.animateFloat({ spring(dampingRatio = .86f, stiffness = if (right) 520f else 230f) }, label = "r") { it + 1f }
    val lens by animateFloatAsState(if (drag) 1f else 0f, spring(dampingRatio = .6f, stiffness = 380f), label = "lens")
    val a = P.accent; val dark = P.dark
    val cur by rememberUpdatedState(tab)
    val pick: (Float, Int) -> Unit = { x, w ->
        val t = (x / w * 3f).toInt().coerceIn(0, 2)
        if (t != cur) { if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onTab(t) }
    }
    Box(modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 26.dp, vertical = 10.dp)) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(rad(34)), strong = true).padding(6.dp)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { drag = true; pick(it.x, size.width) },
                        onDragEnd = { drag = false }, onDragCancel = { drag = false }
                    ) { c, _ -> c.consume(); pick(c.position.x, size.width) }
                }
        ) {
            val cell = maxWidth / 3
            Box(Modifier.offset(x = cell * l).width(cell * (r - l).coerceAtLeast(.7f)).height(54.dp)
                .graphicsLayer { scaleX = 1f + .07f * lens; scaleY = 1f + .12f * lens }
                .clip(RoundedCornerShape(rad(28)))
                .background(Brush.verticalGradient(listOf(a.copy(if (dark) .34f else .22f), a.copy(if (dark) .20f else .12f))))
                .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(if (dark) .28f else .75f), a.copy(.25f))), RoundedCornerShape(rad(28))))
            Row(Modifier.fillMaxWidth()) {
                labels.forEachIndexed { i, label ->
                    val on = tab == i
                    val fg by animateColorAsState(if (on) a else P.mute, tween(220), label = "fg")
                    val pop by animateFloatAsState(if (on) 1.1f else 1f, spring(dampingRatio = .75f, stiffness = 380f), label = "pop")
                    val rise by animateFloatAsState(if (on) -1f else 0f, spring(dampingRatio = .6f, stiffness = 380f), label = "rise")
                    Column(Modifier.weight(1f).height(54.dp).pressable(scale = .92f) {
                        if (!on && Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTab(i)
                    }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Glyph(glyphs[i], fg, 23.dp, filled = on, modifier = Modifier.graphicsLayerFx { scaleX = pop; scaleY = pop; translationY = rise * 1.5.dp.toPx() })
                        Spacer(Modifier.height(2.dp))
                        T(label, 10, FontWeight.Bold, fg, max = 1)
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
