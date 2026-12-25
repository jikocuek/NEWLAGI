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

internal const val SPLASH_MIN = 1.2f    // intro selesai (detik)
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
    drawRoundRect(Brush.linearGradient(TileColors, tl, br), tl, sz, cr, alpha = alpha)
    drawRoundRect(
        Brush.linearGradient(listOf(Color.White.copy(.45f), Color.Transparent, Ice.copy(.35f)), tl, br),
        tl, sz, cr, alpha = alpha, style = Stroke(side * .012f)
    )
}

private val MarkPoints = listOf(35.2f to 35.2f, 47.4f to 30.5f, 47.4f to 48.4f, 60.6f to 36.1f, 55.9f to 31.4f, 75.6f to 29.6f, 73.7f to 49.3f, 69.0f to 44.6f, 56.8f to 55.9f, 74.7f to 76.6f, 59.6f to 76.6f, 47.4f to 60.6f, 47.4f to 76.6f, 35.2f to 76.6f)

private fun markPath(c: Offset, k: Float) = Path().apply {
    MarkPoints.forEachIndexed { i, (x, y) ->
        val px = c.x + (x - 54f) * k; val py = c.y + (y - 54f) * k
        if (i == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
}

private fun markBrush(c: Offset, k: Float) = Brush.linearGradient(
    listOf(Color(0xFFD5D8E2), Color(0xFFF4F5F9), Color.White),
    Offset(c.x - 20f * k, c.y + 24f * k), Offset(c.x + 22f * k, c.y - 24f * k)
)

/** Huruf K satu bidang. [reveal] 0..1 mengisinya dari bawah ke atas. */
internal fun DrawScope.drawMark(c: Offset, k: Float, reveal: Float = 1f, alpha: Float = 1f) {
    if (reveal <= 0f || alpha <= 0f) return
    clipRect(top = c.y + (mix(80f, 26f, reveal) - 54f) * k) { drawPath(markPath(c, k), markBrush(c, k), alpha = alpha) }
}

/**
 * Pemuat motion graphic (v = 0..1 berulang): garis tersedot ke pusat, irisan K menyatu,
 * benturan dengan gelombang kejut, gema garis K melesat searah panah, lalu terurai lagi.
 */
internal fun DrawScope.drawLoaderScene(v: Float, ink: Color = Color.White) {
    val s = size.minDimension
    val c = center
    val tau = 2f * PI.toFloat()
    // w: waktu yang menyambung melewati ujung putaran, supaya tidak pernah ada jeda kosong
    val w = if (v < .5f) v + 1f else v
    val hit = seg(v, .16f, .50f)
    val wind = seg(w, .92f, 1.16f)
    // membal mulus: mulai dan selesai di nol, tanpa lompatan
    val punch = -.05f * sin(wind * PI.toFloat()) + .10f * sin(hit * 3f * PI.toFloat()) * (1f - hit)
    val side = s * .80f * (1f + punch)
    val k = side / 74f

    fun streak(angle: Float, r0: Float, r1: Float, w: Float, a: Float) {
        if (a <= 0f) return
        val d = Offset(cos(angle), sin(angle))
        drawLine(ink.copy(alpha = a.coerceAtMost(1f)), c + d * r0, c + d * r1, w, StrokeCap.Round)
    }
    // 1. garis tersedot ke pusat
    repeat(14) { i ->
        val q = seg(w, .88f + .004f * i, 1.14f + .004f * i)
        if (q > 0f && q < 1f) {
            val r = s * (.58f - .36f * q * q)
            streak(i * 2.39996f, r + s * .12f * (1f - q), r, s * .012f, sin(q * PI.toFloat()) * .8f)
        }
    }
    // 2. gelombang kejut: cincin dan bingkai membesar, serta pancaran
    for ((delay, grow) in listOf(0f to .55f, .07f to .42f)) {
        val q = seg(v, .16f + delay, .52f + delay)
        if (q > 0f && q < 1f) drawCircle(ink.copy(alpha = .7f * (1f - q) * seg(q, 0f, .12f)), s * (.28f + grow * outCubic(q)), c, style = Stroke(s * .03f * (1f - q) + 1f))
    }
    val burst = seg(v, .16f, .40f)
    if (burst > 0f && burst < 1f) repeat(16) { i ->
        val far = s * (.34f + (if (i % 2 == 0) .28f else .17f) * outCubic(burst))
        streak(i * tau / 16f, far - s * .10f * (1f - burst), far, s * .014f, (1f - burst) * seg(burst, 0f, .15f))
    }
    // busur orbit berputar tanpa henti: tidak ada momen diam
    val orbit = s * .43f
    for (j in 0 until 2) for (i in 0 until 10) {
        drawArc(
            ink.copy(alpha = .05f * (i + 1)), v * 360f + j * 180f + i * 7f, 7.6f, false,
            Offset(c.x - orbit, c.y - orbit), Size(orbit * 2, orbit * 2), style = Stroke(s * .011f)
        )
    }
    // 4. gema garis luar K melesat ke kanan atas
    val path = markPath(c, k)
    for (i in 0 until 3) {
        val q = seg(v, .22f + .09f * i, .60f + .09f * i)
        if (q > 0f && q < 1f) {
            val off = s * .20f * outCubic(q)
            translate(off, -off) { drawPath(path, ink.copy(alpha = .6f * (1f - q) * seg(q, 0f, .12f)), style = Stroke(s * .008f)) }
        }
    }
    // 5. K dari tujuh irisan: masuk selang-seling, keluar searah
    val brush = if (ink == Color.White) markBrush(c, k) else SolidColor(ink)
    val top = c.y - 28f * k
    val h = 56f * k / 7f
    fun slice(i: Int, dx: Float, a: Float) {
        if (a > 0f) translate(dx, 0f) {
            clipRect(c.x - s, top + h * i, c.x + s, top + h * (i + 1) + 1f) { drawPath(path, brush, alpha = a) }
        }
    }
    for (i in 0 until 7) {
        // irisan lama keluar bersamaan dengan irisan baru masuk
        val enter = outCubic(seg(w, .86f + .012f * i, 1.13f + .004f * i))
        val leave = seg(w, .84f + .012f * i, 1.02f + .012f * i)
        val from = if (i % 2 == 0) -1f else 1f
        if (w >= .84f && w < 1.2f && leave < 1f) slice(i, s * .55f * leave * leave, 1f - leave)
        // di luar masa peralihan, hanya satu K utuh yang digambar
        if (w >= 1.2f || w < .84f) slice(i, 0f, 1f)
        else slice(i, from * s * .5f * (1f - enter), seg(enter, 0f, .5f))
    }
    // 6. kilau dan garis kecepatan
    val q = seg(v, .46f, .80f)
    if (q > 0f && q < 1f) {
        val x = mix(-1f, 1f, q) * side * .75f
        val mid = c + Offset(x, -x); val band = Offset(side * .16f, -side * .16f)
        clipPath(path) { drawRect(Brush.linearGradient(listOf(Color.Transparent, Color(0xFF8D93A8), Color.Transparent), mid - band, mid + band)) }
    }
    repeat(5) { i ->
        val p = seg(v, .34f + .09f * i, .58f + .09f * i)
        if (p > 0f && p < 1f) {
            val lane = (i - 2) * s * .15f
            val along = mix(-.45f, .45f, p) * s
            val head = c + Offset(lane + along, lane - along)
            drawLine(ink.copy(alpha = .75f * sin(p * PI.toFloat())), head + Offset(-s * .09f, s * .09f), head, s * .01f, StrokeCap.Round)
        }
    }
}
