package com.gitpush.app

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Logo Kodex: huruf "K" utuh satu bidang, lengan atasnya menjadi panah naik (push).
// Koordinat 108x108, pusat (54,54). Semua fungsi dari waktu, tanpa antrean delay.

private val TileColors = listOf(Color(0xFF26262C), Color(0xFF121216), Color(0xFF050507))
private val Ice = Color(0xFFE6E9F2)
internal val Night = Color(0xFF08080A)

internal const val SPLASH_MIN = 1.8f    // intro selesai (detik)
internal const val SPLASH_LOOP = 2f   // satu putaran animasi (detik)
internal const val SPLASH_MAX = 6f      // batas tunggu bila jaringan lambat
internal const val SPLASH_EXIT = .28f   // lama transisi ke aplikasi

internal fun seg(t: Float, a: Float, b: Float) = ((t - a) / (b - a)).coerceIn(0f, 1f)
internal fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t
internal fun outCubic(x: Float) = 1f - (1f - x) * (1f - x) * (1f - x)
internal fun backOut(x: Float): Float { val y = x - 1f; return 1f + 2.7f * y * y * y + 1.7f * y * y }

internal fun DrawScope.drawTile(c: Offset, side: Float, corner: Float, alpha: Float = 1f) {
    if (alpha <= 0f || side <= 1f) return
    val tl = Offset(c.x - side / 2, c.y - side / 2)
    val br = Offset(c.x + side / 2, c.y + side / 2)
    val sz = Size(side, side); val cr = CornerRadius(side * corner)
    drawRoundRect(Brush.linearGradient(listOf(Color(0xFF00C2A8), Color(0xFF2563EB), Color(0xFF6D28D9)), tl, br), tl, sz, cr, alpha = alpha)
    drawRoundRect(
        Brush.linearGradient(listOf(Color.White.copy(.45f), Color.Transparent, Ice.copy(.35f)), tl, br),
        tl, sz, cr, alpha = alpha, style = Stroke(side * .012f)
    )
}

// Logo: huruf K dari cabang git. Koordinat pada kanvas 108.
private val Lines = listOf(listOf(39f to 33f, 39f to 75f), listOf(39f to 58f, 68f to 33f), listOf(50f to 49f, 70f to 75f))
private val Nodes = listOf(39f to 33f, 39f to 75f, 68f to 33f, 70f to 75f)

/** [reveal] 0..1: garis tumbuh bergantian lalu titik commit muncul. */
internal fun DrawScope.drawMark(c: Offset, k: Float, reveal: Float = 1f, alpha: Float = 1f) {
    if (reveal <= 0f || alpha <= 0f) return
    fun at(p: Pair<Float, Float>) = Offset(c.x + (p.first - 54f) * k, c.y + (p.second - 54f) * k)
    Lines.forEachIndexed { i, l ->
        val q = seg(reveal, i * .2f, i * .2f + .5f)
        if (q > 0f) drawLine(Color.White, at(l[0]), at(l[0]) + (at(l[1]) - at(l[0])) * q, 7f * k, StrokeCap.Round, alpha = alpha)
    }
    Nodes.forEachIndexed { i, n ->
        val q = seg(reveal, .2f + i * .15f, .5f + i * .15f)
        if (q > 0f) drawCircle(Color.White, 7f * k * backOut(q), at(n), alpha = alpha)
    }
}

/** Pemuat motion graphic (v = 0..1 berulang): ubin berdenyut, gelombang, komet orbit, K tumbuh. */
internal fun DrawScope.drawLoaderScene(v: Float, ink: Color = Color.White) {
    val s = size.minDimension
    val c = center
    val tau = 2f * PI.toFloat()
    for (i in 0 until 3) {
        val q = (v + i / 3f) % 1f
        drawCircle(ink, s * (.28f + .22f * outCubic(q)), c, alpha = .35f * (1f - q), style = Stroke(s * .012f))
    }
    for (j in 0 until 3) for (t in 0 until 9) {
        val a = v * tau * (if (j == 1) -1 else 1) + j * tau / 3f - t * .09f * (if (j == 1) -1 else 1)
        val r = s * (.38f + .045f * j)
        drawCircle(if (j == 0) Color(0xFF00C2A8) else if (j == 1) Color(0xFF2563EB) else Color(0xFF8B5CF6),
            s * .018f * (1f - t / 10f), c + Offset(cos(a) * r, sin(a) * r), alpha = 1f - t / 9f)
    }
    val side = s * .52f * (1f + .05f * sin(v * tau * 2f))
    drawTile(c, side, .3f)
    // tumbuh, tahan, lalu memudar sebelum mengulang
    drawMark(c, side / 74f, seg(v, 0f, .6f), 1f - seg(v, .9f, 1f))
}
