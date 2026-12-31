package com.gitpush.app

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.sin

// Palet logo Push v10.2 ("Kinetic Ascent")
internal val BrandMint = Color(0xFF10E89E)
internal val BrandMintHi = Color(0xFF7BFFCF)
internal val BrandCyan = Color(0xFF00C8FF)
internal val BrandTeal = Color(0xFF009B72)
internal val Night = Color(0xFF070B0F)
internal val NightSurface = Color(0xFF0E151D)
internal val NightEdge = Color(0xFF1B2836)

/**
 * Logo Push: "Kinetic Ascent" — titik commit di kiri bawah yang meluncurkan dua bilah
 * chevron dorong paralel ke kanan atas di atas ubin obsidian modern.
 * Koordinat desain 108x108, pusat (54, 54).
 *
 * [intro] 0..1 animasi perakitan awal (titik -> bilah bawah -> bilah utama).
 * [loop]  0..1 siklus gerak melayang & kilau naik (-1 = statis).
 * [withTile] gambar ubin squircle gelap bergradasi di belakang emblem.
 */
internal fun DrawScope.drawPushLogo(
    intro: Float = 1f,
    loop: Float = -1f,
    withTile: Boolean = true,
    monochrome: Color? = null
) {
    val k = size.minDimension / 108f
    val o = Offset((size.width - 108f * k) / 2f, (size.height - 108f * k) / 2f)
    fun at(x: Float, y: Float) = Offset(o.x + x * k, o.y + y * k)
    if (withTile) drawRoundRect(Color(0xFF1F6F54), o, androidx.compose.ui.geometry.Size(108f * k, 108f * k),
        androidx.compose.ui.geometry.CornerRadius(28f * k))
    val c = monochrome ?: Color.White
    val rise = (1f - intro.coerceIn(0f, 1f)) * 10f
    val cap = androidx.compose.ui.graphics.StrokeCap.Round
    drawLine(c, at(32f, 56f + rise), at(54f, 34f + rise), 10f * k, cap)
    drawLine(c, at(54f, 34f + rise), at(76f, 56f + rise), 10f * k, cap)
    drawCircle(c.copy(alpha = c.alpha * intro.coerceIn(0f, 1f)), 8f * k, at(54f, 73f))
}
