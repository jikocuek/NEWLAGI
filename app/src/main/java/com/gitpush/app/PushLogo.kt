package com.gitpush.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate

private val HEAD = listOf(120f to 80f, 265f to 80f, 265f to 225f, 215f to 225f, 215f to 165f, 175f to 125f, 120f to 125f)
private val TAIL = listOf(175f to 135f, 205f to 165f, 105f to 265f, 75f to 235f)

/**
 * Logo Push: panah diagonal dua bagian, pada ubin 340x340.
 * [intro] 0..1 menyatukan kedua bagian, [loop] 0..1 membuat panah meluncur berulang (-1 = diam).
 */
internal fun DrawScope.drawPushLogo(intro: Float = 1f, loop: Float = -1f) {
    val k = size.minDimension / 340f
    fun part(pts: List<Pair<Float, Float>>, shift: Float, alpha: Float) {
        val p = Path()
        pts.forEachIndexed { i, (x, y) -> if (i == 0) p.moveTo(x * k, y * k) else p.lineTo(x * k, y * k) }
        p.close()
        // geser diagonal: positif = ke kanan atas
        translate(shift * k, -shift * k) { drawPath(p, Color(0xFF8DB000), alpha = alpha.coerceIn(0f, 1f)) }
    }
    fun move(lag: Float): Pair<Float, Float> {
        val a = seg(intro, lag, lag + .6f)
        var shift = -90f * (1f - backOut(a)); var alpha = a * 2f
        if (loop >= 0f && intro >= 1f) {
            val t = seg(loop, .55f + lag * .4f, .9f + lag * .4f)
            // meluncur keluar, lalu masuk lagi dari kiri bawah
            if (t > 0f && t < .5f) { val u = t * 2f; shift = 110f * u * u; alpha = 1f - u }
            else if (t >= .5f && t < 1f) { val u = (t - .5f) * 2f; shift = -110f * (1f - outCubic(u)); alpha = u }
        }
        return shift to alpha
    }
    move(0f).let { part(HEAD, it.first, it.second) }
    move(.2f).let { part(TAIL, it.first, it.second) }
}
