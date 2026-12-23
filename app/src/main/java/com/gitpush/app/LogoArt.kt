package com.gitpush.app

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

// =====================================================================
//  Gambar murni logo Kodex + adegan splash. Semuanya fungsi dari waktu (detik),
//  jadi tidak ada antrean animasi / delay yang bisa membuat jeda.
// =====================================================================

private val TileColors = listOf(Color(0xFF1A8A72), Color(0xFF0B443C), Color(0xFF05181B))
private val Lime = Color(0xFFC8F56A)
private val Mint = Color(0xFF5EF0C8)
private val Night = Color(0xFF031013)
private val Hole = Color(0xFF0A302C)
private val Tau = (2 * PI).toFloat()


// ---------- easing ----------
internal fun seg(t: Float, a: Float, b: Float) = ((t - a) / (b - a)).coerceIn(0f, 1f)
internal fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t
internal fun outCubic(x: Float) = 1f - (1f - x) * (1f - x) * (1f - x)
internal fun inCubic(x: Float) = x * x * x
internal fun inOut(x: Float) = if (x < .5f) 4f * x * x * x else 1f - (-2f * x + 2f) * (-2f * x + 2f) * (-2f * x + 2f) / 2f
internal fun backOut(x: Float): Float { val y = x - 1f; return 1f + 2.7f * y * y * y + 1.7f * y * y }
/** Pegas teredam; x = detik sejak mulai. */
internal fun springAt(x: Float) = if (x <= 0f) 0f else 1f - exp(-7f * x) * cos(11f * x)
private fun rnd(i: Int, salt: Float): Float { val v = sin(i * 12.9898f + salt) * 43758.547f; return v - kotlin.math.floor(v) }

// ---------- teks splash ----------
/** Opasitas lapisan logo saat keluar (diterapkan ke seluruh lapisan supaya tidak muncul garis ganda). */

// =====================================================================
//  Tanda "K": batang (branch utama), lengan panah (push), kaki (branch baru).
//  Koordinat 108x108, pusat di (54,54).
// =====================================================================

internal fun DrawScope.drawMark(
    k: Float, ox: Float, oy: Float,
    stem: Float = 1f, arm: Float = 1f, leg: Float = 1f, head: Float = 1f,
    n1: Float = 1f, n2: Float = 1f, weight: Float = 1f, alpha: Float = 1f
) {
    if (alpha <= 0f) return
    fun o(x: Float, y: Float) = Offset(ox + x * k, oy + y * k)
    val stemBrush = Brush.linearGradient(listOf(Color.White, Color(0xFF9FEBD5)), o(40f, 28f), o(40f, 80f))
    val armBrush = Brush.linearGradient(listOf(Color(0xFF86DD63), Color(0xFFF0FFA0)), o(42f, 59f), o(73f, 29f))
    val legBrush = Brush.linearGradient(listOf(Color(0xFF1FA98C), Color(0xFF86FADB)), o(51f, 51f), o(68f, 71f))
    val w = 10f * k * weight

    fun beam(x1: Float, y1: Float, x2: Float, y2: Float, p: Float, brush: Brush, glow: Color) {
        if (p <= 0f) return
        val a = o(x1, y1); val b = o(mix(x1, x2, p), mix(y1, y2, p))
        val thin = 1f - weight
        if (thin > 0f) {
            drawLine(glow.copy(alpha = .16f * thin * alpha), a, b, 11f * k, StrokeCap.Round)
            drawLine(glow.copy(alpha = .30f * thin * alpha), a, b, 5f * k, StrokeCap.Round)
        }
        drawLine(brush, a, b, w, StrokeCap.Round, alpha = alpha)
    }

    // kaki (paling bawah)
    beam(51f, 51f, 68f, 71f, leg, legBrush, Mint)
    // bayangan lipatan tempat kaki keluar dari bawah lengan
    if (leg > .4f && weight > .5f) {
        val s = seg(weight, .5f, 1f) * alpha
        drawLine(
            Brush.linearGradient(listOf(Color.Black.copy(alpha = .45f), Color.Transparent), o(51f, 51f), o(59f, 60.4f)),
            o(52f, 52.2f), o(58f, 59.2f), w, StrokeCap.Butt, alpha = s
        )
    }
    beam(40f, 73f, 40f, 33f, stem, stemBrush, Color.White)
    beam(42f, 59f, 66f, 36f, arm, armBrush, Lime)

    // kepala panah: muncul dengan sedikit pantulan
    if (head > 0f) {
        fun h(x: Float, y: Float) = o(64f + (x - 64f) * head, 38f + (y - 38f) * head)
        val tri = Path().apply {
            val a = h(72f, 30f); val b = h(56f, 30f); val c = h(72f, 46f)
            moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
        }
        drawPath(tri, armBrush, alpha = alpha)
        drawPath(tri, armBrush, alpha = alpha, style = Stroke(5f * k * head.coerceAtMost(1f), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    // node commit
    fun node(x: Float, y: Float, s: Float, c: Color) {
        if (s <= 0f) return
        drawCircle(c.copy(alpha = alpha), 7.2f * k * s, o(x, y))
        drawCircle(Hole.copy(alpha = alpha), 3f * k * s, o(x, y))
    }
    node(40f, 73f, n1, Color(0xFFC4F6E7))
    node(68f, 71f, n2, Color(0xFF86FADB))
}

/** Ubin ikon (squircle) berpusat di c. */
internal fun DrawScope.drawTile(c: Offset, side: Float, corner: Float, alpha: Float = 1f) {
    if (alpha <= 0f || side <= 1f) return
    val tl = Offset(c.x - side / 2, c.y - side / 2)
    val br = Offset(c.x + side / 2, c.y + side / 2)
    val sz = Size(side, side); val cr = CornerRadius(side * corner)
    drawRoundRect(Brush.linearGradient(TileColors, tl, br), tl, sz, cr, alpha = alpha)
    drawRoundRect(
        Brush.radialGradient(listOf(Color.White.copy(alpha = .24f), Color.Transparent), Offset(tl.x + side * .22f, tl.y), side * .95f),
        tl, sz, cr, alpha = alpha
    )
    drawRoundRect(
        Brush.linearGradient(listOf(Color.White.copy(alpha = .55f), Color.White.copy(alpha = .04f), Lime.copy(alpha = .45f)), tl, br),
        tl, sz, cr, alpha = alpha, style = Stroke(side * .011f)
    )
}

/** Sapuan kilau di dalam ubin; q 0..1. */
internal fun DrawScope.drawShine(c: Offset, side: Float, corner: Float, q: Float, alpha: Float = 1f) {
    if (q <= 0f || q >= 1f || alpha <= 0f) return
    val l = c.x - side / 2; val top = c.y - side / 2
    val clip = Path().apply { addRoundRect(RoundRect(l, top, l + side, top + side, CornerRadius(side * corner))) }
    clipPath(clip) {
        val x = l + mix(-.6f, 1.6f, q) * side
        drawRect(
            Brush.linearGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = .34f), Color.Transparent),
                Offset(x - side * .24f, top), Offset(x + side * .24f, top + side * .48f)
            ),
            Offset(l, top), Size(side, side), alpha = alpha
        )
    }
}
