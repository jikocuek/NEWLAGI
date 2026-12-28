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
    val s = size.minDimension
    val k = s / 108f
    val ox = (size.width - s) / 2f
    val oy = (size.height - s) / 2f

    // Ubin obsidian dengan kilau emerald halus di belakang emblem
    if (withTile) {
        val corner = CornerRadius(s * 0.27f, s * 0.27f)
        val tl = Offset(ox, oy)
        val sz = Size(s, s)
        drawRoundRect(
            Brush.linearGradient(
                listOf(Color(0xFF15202B), Color(0xFF0A1016), Color(0xFF05080C)),
                tl, Offset(ox + s, oy + s)
            ),
            tl, sz, corner
        )
        // Pendar emerald-cyan halus di dalam ubin
        val glowCenter = Offset(ox + s * 0.62f, oy + s * 0.36f)
        val glowPulse = if (loop >= 0f && intro >= 1f) 0.22f + 0.08f * sin(loop * 2f * PI.toFloat()) else 0.22f
        drawRoundRect(
            Brush.radialGradient(
                listOf(BrandMint.copy(alpha = glowPulse), BrandCyan.copy(alpha = glowPulse * 0.45f), Color.Transparent),
                glowCenter, s * 0.68f
            ),
            tl, sz, corner
        )
        // Garis tepi spekular tipis
        val sw = (1.4f * k).coerceAtLeast(1f)
        drawRoundRect(
            Brush.linearGradient(
                listOf(Color.White.copy(0.28f), BrandMint.copy(0.14f), Color.White.copy(0.06f), BrandCyan.copy(0.20f)),
                tl, Offset(ox + s, oy + s)
            ),
            Offset(ox + sw / 2f, oy + sw / 2f),
            Size(s - sw, s - sw),
            CornerRadius(s * 0.27f - sw / 2f, s * 0.27f - sw / 2f),
            style = Stroke(sw)
        )
    }

    // Offset dorong halus untuk animasi loop
    val pulse = if (loop >= 0f && intro >= 1f) sin(loop * 2f * PI.toFloat()) else 0f
    val surge = if (loop >= 0f && intro >= 1f) {
        val w = seg(loop, 0.45f, 0.92f)
        if (w <= 0f) 0f else sin(w * PI.toFloat())
    } else 0f

    translate(ox, oy) {
        // 1. Titik Commit (origin node) di kiri bawah
        val pDot = outCubic(seg(intro, 0f, 0.36f))
        val dotScale = backOut(seg(intro, 0f, 0.42f)).coerceAtLeast(0f)
        if (pDot > 0f) {
            val dc = Offset(33f * k, 75f * k)
            val dr = (6.6f * k) * dotScale
            if (monochrome == null) {
                drawCircle(BrandCyan.copy(0.24f * pDot), dr * (1.85f + 0.25f * pulse), dc)
                drawCircle(
                    Brush.linearGradient(listOf(BrandCyan, BrandMint), Offset(dc.x - dr, dc.y + dr), Offset(dc.x + dr, dc.y - dr)),
                    dr, dc, alpha = pDot
                )
                drawCircle(Color.White.copy(0.85f * pDot), dr * 0.34f, Offset(dc.x - dr * 0.16f, dc.y - dr * 0.16f))
            } else {
                drawCircle(monochrome, dr, dc, alpha = pDot)
            }
        }

        // 2. Bilah Chevron Bawah (echo wing) — meluncur mengikuti titik commit
        val pWing = seg(intro, 0.16f, 0.68f)
        val wingE = backOut(pWing)
        val wingShift = (-10f * (1f - wingE) + 2.2f * surge) * k
        if (pWing > 0f) {
            val wingAlpha = (pWing * 1.8f).coerceIn(0f, 1f)
            val wing = Path().apply {
                moveTo(31f * k, 49f * k)
                lineTo(59f * k, 49f * k)
                lineTo(59f * k, 77f * k)
            }
            translate(wingShift, -wingShift) {
                val colorBrush = monochrome?.let { androidx.compose.ui.graphics.SolidColor(it.copy(alpha = 0.68f)) }
                    ?: Brush.linearGradient(
                        listOf(BrandCyan.copy(0.55f), BrandCyan, BrandMint.copy(0.95f)),
                        Offset(31f * k, 77f * k),
                        Offset(59f * k, 49f * k)
                    )
                drawPath(
                    wing, colorBrush, alpha = wingAlpha,
                    style = Stroke(width = 8.4f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }

        // 3. Bilah Chevron Utama (primary push arrowhead) — tegas, tajam, naik
        val pHead = seg(intro, 0.30f, 0.90f)
        val headE = backOut(pHead)
        val headShift = (-14f * (1f - headE) + 3.6f * surge) * k
        if (pHead > 0f) {
            val headAlpha = (pHead * 1.7f).coerceIn(0f, 1f)
            val head = Path().apply {
                moveTo(39f * k, 29f * k)
                lineTo(79f * k, 29f * k)
                lineTo(79f * k, 69f * k)
            }
            // Garis batang diagonal penghubung dari bilah bawah ke sudut atas
            val spine = Path().apply {
                moveTo(47f * k, 61f * k)
                lineTo(77f * k, 31f * k)
            }
            translate(headShift, -headShift) {
                if (monochrome == null) {
                    val mainBrush = Brush.linearGradient(
                        listOf(BrandMint, BrandMintHi, Color.White.copy(0.96f)),
                        Offset(39f * k, 69f * k),
                        Offset(79f * k, 29f * k)
                    )
                    // Pendar lembut di balik bilah utama
                    drawPath(
                        head, BrandMint.copy(0.24f + 0.10f * surge), alpha = headAlpha,
                        style = Stroke(width = 16f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        spine,
                        Brush.linearGradient(listOf(BrandCyan, BrandMint, BrandMintHi), Offset(47f * k, 61f * k), Offset(77f * k, 31f * k)),
                        alpha = headAlpha,
                        style = Stroke(width = 8.6f * k, cap = StrokeCap.Round)
                    )
                    drawPath(
                        head, mainBrush, alpha = headAlpha,
                        style = Stroke(width = 9.6f * k, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                } else {
                    drawPath(spine, monochrome, alpha = headAlpha, style = Stroke(width = 8.6f * k, cap = StrokeCap.Round))
                    drawPath(head, monochrome, alpha = headAlpha, style = Stroke(width = 9.6f * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}
