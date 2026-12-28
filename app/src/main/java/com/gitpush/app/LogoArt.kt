package com.gitpush.app

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

// Konstanta waktu & easing untuk splash loading & animasi logo Push.

internal const val SPLASH_MIN = 1.05f    // intro selesai & terbaca mantap (detik)
internal const val SPLASH_LOOP = 2.0f    // satu putaran animasi idle (detik)
internal const val SPLASH_MAX = 6.0f     // batas tunggu bila jaringan lambat
internal const val SPLASH_EXIT = 0.42f   // lama transisi keluar ke aplikasi

internal fun seg(t: Float, a: Float, b: Float) = ((t - a) / (b - a)).coerceIn(0f, 1f)
internal fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t
internal fun outCubic(x: Float): Float { val u = 1f - x.coerceIn(0f, 1f); return 1f - u * u * u }
internal fun inOutCubic(x: Float): Float {
    val u = x.coerceIn(0f, 1f)
    return if (u < 0.5f) 4f * u * u * u else 1f - ((-2f * u + 2f) * (-2f * u + 2f) * (-2f * u + 2f)) / 2f
}
internal fun backOut(x: Float): Float {
    val y = x.coerceIn(0f, 1f) - 1f
    return 1f + 2.4f * y * y * y + 1.4f * y * y
}

/** Compat helper untuk pemuat logo kompak. */
internal fun DrawScope.drawTile(c: Offset, side: Float, corner: Float, alpha: Float = 1f) {
    if (alpha <= 0f || side <= 1f) return
    drawPushLogo(intro = 1f, loop = -1f, withTile = true)
}

internal fun DrawScope.drawMark(c: Offset, k: Float, reveal: Float = 1f, alpha: Float = 1f) {
    if (reveal <= 0f || alpha <= 0f) return
    drawPushLogo(intro = reveal, loop = -1f, withTile = false)
}

internal fun DrawScope.drawLoaderScene(v: Float, ink: Color = Color.White) {
    drawPushLogo(intro = seg(v, 0f, 0.72f), loop = v, withTile = true)
}
