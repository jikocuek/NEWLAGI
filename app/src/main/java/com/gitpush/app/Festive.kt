package com.gitpush.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.dp
import kotlin.math.*

private const val FTAU = 6.2831855f
private val Gold = Color(0xFFF7CF6B)

private fun DrawScope.sparkle(c: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y - r); quadraticBezierTo(c.x, c.y, c.x + r, c.y)
        quadraticBezierTo(c.x, c.y, c.x, c.y + r); quadraticBezierTo(c.x, c.y, c.x - r, c.y)
        quadraticBezierTo(c.x, c.y, c.x, c.y - r); close()
    }
    drawPath(p, color)
}

/** Panggung maskot: aura emas, cincin cahaya, dan kilau yang mengorbit. Natal memakai Santa. */
@Composable
fun MascotStage(modifier: Modifier = Modifier, hide: Boolean = false, peek: Boolean = false, wave: Boolean = false) {
    val season = Cfg.season
    val move = Cfg.anim
    val ph by rememberInfiniteTransition(label = "st").animateFloat(
        0f, 1f, infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "stp"
    )
    Box(modifier, contentAlignment = Alignment.Center) {
        if (season != null) Canvas(Modifier.fillMaxSize()) {
            val t = if (move) ph else .2f
            val s = size.minDimension
            drawCircle(Brush.radialGradient(listOf(Gold.copy(.45f), Color.Transparent), center, s * .62f), s * .62f, center)
            // Sinar berputar
            rotate(t * 45f) {
                for (i in 0 until 16) drawArc(
                    Gold.copy(.10f), i * 22.5f, 9f, true,
                    Offset(center.x - s * .56f, center.y - s * .56f), Size(s * 1.12f, s * 1.12f)
                )
            }
            for (i in 0 until 12) {
                val a = t * FTAU + i * FTAU / 12
                val tw = .5f + .5f * sin(t * FTAU * 3 + i * 1.7f)
                val pos = Offset(center.x + cos(a) * s * (.55f + .08f * (i % 3)), center.y + sin(a) * s * .42f)
                sparkle(pos, s * (.018f + .030f * tw), Gold.copy(.35f + .65f * tw))
            }
        }
        if (season == Season.Natal) Santa(Modifier.fillMaxSize(), hide, peek, wave)
        else Mascot(Modifier.fillMaxSize(), hide, peek, wave)
    }
}

@Composable
private fun Santa(modifier: Modifier, hide: Boolean, peek: Boolean, wave: Boolean) {
    val move = Cfg.anim
    val ph by rememberInfiniteTransition(label = "sa").animateFloat(
        0f, 1f, infiniteRepeatable(tween(3200, easing = LinearEasing)), label = "sap"
    )
    val cover by animateFloatAsState(if (hide) 1f else 0f, spring(dampingRatio = .7f, stiffness = 300f), label = "sac")
    val gap by animateFloatAsState(if (peek) 1f else 0f, spring(dampingRatio = .8f, stiffness = 300f), label = "sag")

    Canvas(modifier) {
        val k = size.minDimension / 200f
        val t = if (move) ph else 0f
        val bob = sin(t * FTAU) * 2.5f
        val red = Color(0xFFD1202F); val dark = Color(0xFF9E111F); val white = Color(0xFFFFFBF4)
        val skin = Color(0xFFF6C4A0); val black = Color(0xFF1C1A1E); val pine = Color(0xFF1E7A4A)
        fun oval(c: Color, x: Float, y: Float, w: Float, h: Float) = drawOval(c, Offset(x, y), Size(w, h))
        fun box(c: Color, x: Float, y: Float, w: Float, h: Float, r: Float) =
            drawRoundRect(c, Offset(x, y), Size(w, h), CornerRadius(r))

        translate((size.width - 200f * k) / 2, (size.height - 200f * k) / 2) {
            scale(k, k, Offset.Zero) {
                oval(Color.Black.copy(.2f), 40f, 184f, 120f, 12f)
                // Karung kado
                oval(Color(0xFF8A5A2B), 132f, 120f, 58f, 70f)
                box(pine, 146f, 108f, 24f, 22f, 4f); box(Gold, 156f, 108f, 5f, 22f, 1f)
                box(Gold, 148f, 122f, 34f, 6f, 3f)

                box(black, 62f, 172f, 34f, 18f, 8f); box(black, 104f, 172f, 34f, 18f, 8f)
                translate(0f, bob) {
                    drawOval(Brushes.coat(red, dark), Offset(48f, 92f), Size(104f, 90f))
                    box(white, 92f, 112f, 16f, 66f, 7f)
                    box(black, 52f, 146f, 96f, 14f, 6f)
                    box(Gold, 89f, 143f, 22f, 20f, 4f); box(black, 95f, 149f, 10f, 8f, 2f)
                    box(white, 56f, 172f, 88f, 12f, 6f)

                    oval(skin, 68f, 46f, 64f, 62f)
                    // Janggut
                    for ((x, y, r) in listOf(
                        Triple(72f, 96f, 13f), Triple(86f, 108f, 17f), Triple(100f, 115f, 19f),
                        Triple(114f, 108f, 17f), Triple(128f, 96f, 13f), Triple(100f, 101f, 18f)
                    )) drawCircle(white, r, Offset(x, y))
                    oval(white, 76f, 88f, 27f, 13f); oval(white, 97f, 88f, 27f, 13f)
                    oval(Color(0xFF8E2A2A), 93f, 100f, 14f, 8f)
                    oval(red.copy(.28f), 73f, 80f, 14f, 9f); oval(red.copy(.28f), 113f, 80f, 14f, 9f)
                    drawCircle(Color(0xFFE8957C), 7f, Offset(100f, 86f))
                    for (x in listOf(86f, 114f)) {
                        drawCircle(black, 4.5f, Offset(x, 74f))
                        drawCircle(Color.White, 1.6f, Offset(x + 1.5f, 72.5f))
                        box(white, x - 9f, 62f, 18f, 5f, 3f)
                    }

                    // Topi
                    val tip = sin(t * FTAU * 2) * 4f
                    drawPath(Path().apply {
                        moveTo(66f, 50f); cubicTo(72f, 6f, 126f, 0f, 158f + tip, 48f)
                        cubicTo(142f, 38f, 134f, 40f, 135f, 50f); close()
                    }, red)
                    box(white, 60f, 44f, 80f, 15f, 8f)
                    drawCircle(white, 11f, Offset(159f + tip, 51f))

                    // Tangan: melambai, menutup mata, atau mengintip
                    fun arm(left: Boolean) {
                        val restX = if (left) 48f else 152f
                        val eyeX = if (left) 85f else 115f
                        var hx = restX + (eyeX - restX) * cover
                        var hy = 150f - 76f * cover
                        if (!left) {
                            hy += 24f * gap * cover
                            if (wave) { hx = 166f + sin(t * FTAU * 3) * 9f; hy = 78f }
                        }
                        val shoulder = Offset(if (left) 66f else 134f, 118f)
                        drawLine(dark, shoulder, Offset(hx, hy), 21f, StrokeCap.Round)
                        drawCircle(white, 12f, Offset(shoulder.x + (hx - shoulder.x) * .78f, shoulder.y + (hy - shoulder.y) * .78f))
                        drawCircle(pine, 12f, Offset(hx, hy))
                    }
                    arm(true); arm(false)
                }
            }
        }
    }
}

private object Brushes {
    fun coat(a: Color, b: Color) = Brush.verticalGradient(listOf(a, b), 92f, 182f)
}

/** Lapisan langit: kereta Santa melintas saat Natal, kembang api saat Tahun Baru dan Lebaran. */
fun DrawScope.festiveSky(season: Season, t: Float) {
    val w = size.width; val h = size.height
    when (season) {
        Season.Natal -> {
            val u = 1.dp.toPx()
            val x = -.35f * w + t * 1.7f * w
            val y = h * .09f + sin(t * FTAU * 3) * 10 * u
            val c = Gold.copy(.95f)
            for (i in 1..22) sparkle(
                Offset(x - i * 9 * u, y + sin(i * 1.3f + t * FTAU * 9) * 5 * u),
                (6f - i * .22f) * u, Gold.copy((1f - i / 23f) * .9f)
            )
            // Kereta
            drawRoundRect(Color(0xFFD1202F), Offset(x, y - 6 * u), Size(26 * u, 13 * u), CornerRadius(5 * u))
            drawLine(c, Offset(x - 3 * u, y + 11 * u), Offset(x + 28 * u, y + 11 * u), 2 * u, StrokeCap.Round)
            drawCircle(Color(0xFFD1202F), 5 * u, Offset(x + 10 * u, y - 10 * u))
            drawLine(c, Offset(x + 26 * u, y), Offset(x + 92 * u, y - 4 * u), 1 * u)
            for (n in 0..1) {
                val rx = x + (44 + n * 32) * u
                val ry = y + sin(t * FTAU * 14 + n * 2) * 2 * u
                val brown = Color(0xFFA8713F)
                drawOval(brown, Offset(rx, ry - 4 * u), Size(17 * u, 9 * u))
                drawCircle(brown, 4.5f * u, Offset(rx + 19 * u, ry - 8 * u))
                for (l in 0..3) drawLine(brown, Offset(rx + (3 + l * 4) * u, ry + 3 * u), Offset(rx + (1 + l * 4 + (l % 2) * 4) * u, ry + 11 * u), 1.6f * u, StrokeCap.Round)
                drawLine(c, Offset(rx + 19 * u, ry - 12 * u), Offset(rx + 15 * u, ry - 20 * u), 1.4f * u)
                drawLine(c, Offset(rx + 20 * u, ry - 12 * u), Offset(rx + 24 * u, ry - 20 * u), 1.4f * u)
                if (n == 1) drawCircle(Color(0xFFFF3B30), 2.4f * u, Offset(rx + 23.5f * u, ry - 7 * u))
            }
        }
        Season.NewYear, Season.Lebaran, Season.Imlek, Season.Merdeka -> {
            val colors = listOf(Gold, Color(0xFFFF5C7A), Color(0xFF45D8E2), Color.White)
            for (b in 0 until 3) {
                val p = (t * 5 + b / 3f) % 1f
                val c = Offset(w * (.2f + .3f * b), h * (.10f + .06f * ((b + 1) % 2)))
                for (i in 0 until 18) {
                    val a = i * FTAU / 18
                    val r = w * .17f * (1f - (1f - p) * (1f - p))
                    val pos = Offset(c.x + cos(a) * r, c.y + sin(a) * r + p * p * h * .03f)
                    sparkle(pos, 4.dp.toPx() * (1f - p), colors[(b + i % 2) % colors.size].copy(1f - p))
                }
            }
        }
        else -> Unit
    }
}
