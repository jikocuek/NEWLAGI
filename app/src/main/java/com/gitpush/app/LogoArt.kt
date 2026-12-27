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

// Logo Push: huruf "K" utuh satu bidang, lengan atasnya menjadi panah naik (push).
// Koordinat 108x108, pusat (54,54). Semua fungsi dari waktu, tanpa antrean delay.

private val TileColors = listOf(Color(0xFF26262C), Color(0xFF121216), Color(0xFF050507))
private val Ice = Color(0xFFE6E9F2)
internal val Night = Color(0xFF08080A)

internal const val SPLASH_MIN = 0.65f    // intro selesai (detik)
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
    drawRoundRect(SolidColor(Color(0xFF007AFF)), tl, sz, cr, alpha = alpha)
    drawRoundRect(
        Brush.linearGradient(listOf(Color.White.copy(.45f), Color.Transparent, Ice.copy(.35f)), tl, br),
        tl, sz, cr, alpha = alpha, style = Stroke(side * .012f)
    )
}

// Logo: panah dorong di atas garis dasar. Kanvas 108.
private val Arrow = listOf(54f to 28f, 77f to 52f, 62f to 52f, 62f to 66f, 46f to 66f, 46f to 52f, 31f to 52f)
private val Base = listOf(31f to 72f, 77f to 72f, 77f to 80f, 31f to 80f)

/** [reveal] 0..1: garis dasar muncul, lalu panah terdorong naik. */
internal fun DrawScope.drawMark(c: Offset, k: Float, reveal: Float = 1f, alpha: Float = 1f) {
    if (reveal <= 0f || alpha <= 0f) return
    fun part(pts: List<Pair<Float, Float>>, dy: Float, q: Float) {
        val path = androidx.compose.ui.graphics.Path()
        pts.forEachIndexed { i, (x, y) ->
            val px = c.x + (x - 54f) * k; val py = c.y + (y - 54f + dy * (1f - q)) * k
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        drawPath(path, Color.White, alpha = alpha * q.coerceIn(0f, 1f))
    }
    part(Base, 0f, outCubic(seg(reveal, 0f, .4f)))
    part(Arrow, 18f, backOut(seg(reveal, .2f, .8f)))
}

/** Pemuat: logo tersusun, tahan, lalu memudar. */
internal fun DrawScope.drawLoaderScene(v: Float, ink: Color = Color.White) {
    val side = size.minDimension * .5f
    drawTile(center, side, .26f)
    drawMark(center, side / 74f, seg(v, 0f, .5f) * (SPLASH_LOOP / 2f), 1f - seg(v, .88f, 1f))
}
