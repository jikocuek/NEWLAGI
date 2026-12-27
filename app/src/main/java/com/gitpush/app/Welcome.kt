package com.gitpush.app

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch

private val Tau = (2 * PI).toFloat()

private val WTitles get() = listOf("Selamat datang\ndi Push", "ZIP dibuka\notomatis", "Satu push,\nsatu commit", "Tema dan\npembaruan")
private val WDescs get() = listOf(
    "Aku Keko. " + "Unggah file, folder, atau ZIP ke GitHub langsung dari ponselmu, tanpa terminal.",
    "Struktur folder dikirim apa adanya. Tinggal pilih, lalu push.",
    "Semua file dikirim dalam satu commit, jadi GitHub Actions hanya berjalan sekali.",
    "Pilih tampilan dan warna favoritmu. Versi baru muncul sebagai notifikasi, tinggal ketuk untuk memperbarui."
)

@Composable
fun Welcome(onDone: () -> Unit) {
    val loop = rememberInfiniteTransition(label = "wl").animateFloat(0f, 1f, infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "wlv")
    val intro = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(Unit) { intro.animateTo(1f, tween(1400, delayMillis = 300, easing = LinearEasing)) }
    val lime = Color(0xFFCCFF00)
    val accent = if (P.dark) lime else Color(0xFF8DB000)
    Box(Modifier.fillMaxSize().background(P.bg)) {
        // latar motion grafik: panah meluncur diagonal dalam beberapa kedalaman
        Canvas(Modifier.fillMaxSize()) {
            val v = loop.value
            repeat(14) { i ->
                val depth = 1 + i % 3
                val q = (v * depth + i * .618f) % 1f
                val x = size.width * ((i * .382f + q * .5f) % 1.15f) - size.width * .07f
                val y = size.height * (1.1f - q * 1.2f)
                val len = (14 + depth * 9).dp.toPx()
                val c = accent.copy(.08f + .06f * depth)
                val sw = (1.5f + depth).dp.toPx()
                val tip = Offset(x + len, y - len)
                drawLine(c, Offset(x, y), tip, sw, StrokeCap.Round)
                drawLine(c, tip, Offset(tip.x - len * .6f, tip.y), sw, StrokeCap.Round)
                drawLine(c, tip, Offset(tip.x, tip.y + len * .6f), sw, StrokeCap.Round)
            }
        }
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))
            LogoHero(150.dp)
            Spacer(Modifier.height(36.dp))
            // judul kinetik: tiap baris naik sambil tegak
            listOf("Tulis.", "Push.", "Rilis.").forEachIndexed { i, word ->
                Box(Modifier.graphicsLayer {
                    val x = seg(intro.value, i * .2f, i * .2f + .45f)
                    val e = outCubic(x)
                    alpha = e
                    translationY = (1f - backOut(x)) * 60.dp.toPx()
                    rotationX = -75f * (1f - e)
                }) {
                    T(word, 52, FontWeight.ExtraBold, if (i == 1) accent else P.ink, ls = -2f, max = 1)
                }
            }
            // garis yang tergambar di bawah judul
            Canvas(Modifier.padding(top = 10.dp).width(160.dp).height(6.dp)) {
                drawLine(accent, Offset(0f, size.height / 2), Offset(size.width * outCubic(seg(intro.value, .6f, 1f)), size.height / 2), size.height, StrokeCap.Round)
            }
            Spacer(Modifier.height(18.dp))
            T("Kirim kode dari HP ke GitHub, tanpa komputer.", 16, color = P.mute, lh = 23f, align = TextAlign.Center, modifier = Modifier.reveal(6))
            Spacer(Modifier.weight(1f))
            Box(Modifier.reveal(8)) { GradientButton("Mulai", glyph = G.Next) { onDone() } }
        }
    }
}

/** File-file jatuh masuk ke folder. */
@Composable
private fun HeroFiles(ph: State<Float>, modifier: Modifier) {
    val a = P.accent; val o = P.orange
    Canvas(modifier) {
        val s = size.minDimension
        val cx = size.width / 2
        drawCircle(Brush.radialGradient(listOf(a.copy(.32f), Color.Transparent), center, s * .55f), s * .55f, center)
        val fw = s * .66f; val fh = s * .42f
        val fx = cx - fw / 2; val fy = size.height * .50f
        drawRoundRect(o.copy(.85f), Offset(fx, fy - s * .05f), Size(fw * .40f, s * .1f), CornerRadius(s * .03f))
        drawRoundRect(o.copy(.9f), Offset(fx, fy), Size(fw, fh), CornerRadius(s * .05f))
        for (i in 0 until 3) {
            val t = ((ph.value / Tau) + i / 3f) % 1f
            val al = if (t < .15f) t / .15f else if (t > .78f) ((1f - t) / .22f) else 1f
            val x = cx + (i - 1) * s * .19f
            val y = size.height * .04f + t * size.height * .52f
            val w = s * .17f; val h = s * .22f
            drawRoundRect(Color.White.copy(al), Offset(x - w / 2, y), Size(w, h), CornerRadius(s * .025f))
            drawRoundRect(a.copy(.55f * al), Offset(x - w * .32f, y + h * .28f), Size(w * .64f, h * .08f), CornerRadius(s * .01f))
            drawRoundRect(a.copy(.35f * al), Offset(x - w * .32f, y + h * .50f), Size(w * .44f, h * .08f), CornerRadius(s * .01f))
        }
        drawRoundRect(
            Brush.verticalGradient(listOf(o, o.copy(red = o.red * .78f, green = o.green * .78f, blue = o.blue * .78f)), fy + fh * .2f, fy + fh),
            Offset(fx, fy + fh * .2f), Size(fw, fh * .8f), CornerRadius(s * .05f)
        )
    }
}

/** Garis commit: titik menyala berurutan dengan denyut. */
@Composable
private fun HeroCommit(ph: State<Float>, modifier: Modifier) {
    val a = P.accent; val rule = P.rule; val card = P.card; val ink = P.ink
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val n = 4
        val x = w * .30f
        val ys = List(n) { h * (.16f + .22f * it) }
        val p = (ph.value / Tau) * (n + 1)
        drawCircle(Brush.radialGradient(listOf(a.copy(.28f), Color.Transparent), center, w * .55f), w * .55f, center)
        val lw = 3.dp.toPx()
        drawLine(rule, Offset(x, ys.first()), Offset(x, ys.last()), lw, StrokeCap.Round)
        val prog = p.coerceIn(0f, (n - 1).toFloat())
        drawLine(a, Offset(x, ys.first()), Offset(x, ys.first() + (ys.last() - ys.first()) * prog / (n - 1)), lw, StrokeCap.Round)
        val widths = listOf(.46f, .36f, .50f, .30f)
        for (i in 0 until n) {
            val lit = p >= i
            val r = 9.dp.toPx()
            if (lit && i == p.toInt().coerceAtMost(n - 1)) {
                val pulse = (p - i).coerceIn(0f, 1f)
                drawCircle(a.copy(.30f * (1f - pulse)), r * (1f + pulse * 1.8f), Offset(x, ys[i]))
            }
            drawCircle(if (lit) a else rule, r, Offset(x, ys[i]))
            drawCircle(card, r * .45f, Offset(x, ys[i]))
            drawRoundRect(
                if (lit) a.copy(.22f) else ink.copy(.08f),
                Offset(x + 28.dp.toPx(), ys[i] - 13.dp.toPx()), Size(w * widths[i], 26.dp.toPx()), CornerRadius(13.dp.toPx())
            )
        }
    }
}

/** Titik warna aksen mengorbit; pusatnya ikon petir bergradasi. */
@Composable
private fun HeroTheme(ph: State<Float>, modifier: Modifier) {
    val a = P.accent; val rule = P.rule; val dark = P.dark
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.minDimension
            drawCircle(Brush.radialGradient(listOf(a.copy(.30f), Color.Transparent), center, s * .55f), s * .55f, center)
            val rx = s * .40f; val ry = s * .17f
            drawOval(rule, Offset(center.x - rx, center.y - ry), Size(rx * 2, ry * 2), style = Stroke(1.dp.toPx()))
            Accents.indices
                .map { i -> val ang = ph.value + i * Tau / Accents.size; Pair(i, ang) }
                .sortedBy { sin(it.second) }
                .forEach { (i, ang) ->
                    val dep = sin(ang)
                    val c = if (dark) Accents[i].dark else Accents[i].light
                    val pos = Offset(center.x + cos(ang) * rx, center.y + dep * ry)
                    val r = s * (.052f + .022f * dep)
                    drawCircle(Color.Black.copy(.18f), r, Offset(pos.x, pos.y + r * .5f))
                    drawCircle(c.copy(.6f + .4f * (dep + 1f) / 2f), r, pos)
                    drawCircle(Color.White.copy(.45f), r * .35f, Offset(pos.x - r * .3f, pos.y - r * .3f))
                }
        }
        Box(
            Modifier.size(84.dp).clip(RoundedCornerShape(rad(26)))
                .background(Brush.linearGradient(listOf(P.accent, P.indigo))),
            contentAlignment = Alignment.Center
        ) { Glyph(G.Bolt, Color.White, 44.dp, filled = true) }
    }
}
