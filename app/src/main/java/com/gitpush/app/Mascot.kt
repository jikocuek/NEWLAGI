package com.gitpush.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.sin

/** Keko si pinguin. hide = menutup mata, peek = mengintip, wave = melambai. */
@Composable
fun Mascot(modifier: Modifier = Modifier, hide: Boolean = false, peek: Boolean = false, wave: Boolean = false) {
    val move = Cfg.anim
    val scarf = Color(0xFF087A66)
    val ph by rememberInfiniteTransition(label = "mk").animateFloat(
        0f, 1f, infiniteRepeatable(tween(3600, easing = LinearEasing)), label = "mkp"
    )
    val cover by animateFloatAsState(if (hide) 1f else 0f, spring(dampingRatio = .7f, stiffness = 300f), label = "mkc")
    val gap by animateFloatAsState(if (peek) 1f else 0f, spring(dampingRatio = .8f, stiffness = 300f), label = "mkg")

    Canvas(modifier) {
        // Digambar pada bidang 200 x 200 lalu diskalakan
        val k = size.minDimension / 200f
        val t = if (move) ph else 0f
        val bob = sin(t * 2 * PI.toFloat()) * 3f
        val blink = move && t > .92f && t < .95f
        val body = Color(0xFF22334A)
        val belly = Color(0xFFFFF8EE)
        val beak = Color(0xFFF2A93B)
        val red = Color(0xFFD1262F)
        val pine = Color(0xFF1E7A4A)
        val gold = Color(0xFFF2C14E)

        fun oval(c: Color, x: Float, y: Float, w: Float, h: Float) = drawOval(c, Offset(x, y), Size(w, h))

        translate((size.width - 200f * k) / 2, (size.height - 200f * k) / 2) {
            scale(k, k, Offset.Zero) {
                oval(Color.Black.copy(.18f), 52f, 182f, 96f, 12f)
                oval(beak, 64f, 174f, 32f, 16f)
                oval(beak, 104f, 174f, 32f, 16f)
                translate(0f, bob) {
                    oval(body, 46f, 38f, 108f, 144f)
                    oval(belly, 62f, 98f, 76f, 80f)
                    oval(belly, 62f, 60f, 44f, 52f)
                    oval(belly, 94f, 60f, 44f, 52f)

                    for (x in listOf(82f, 118f)) {
                        if (blink) drawLine(body, Offset(x - 7, 84f), Offset(x + 7, 84f), 4f, StrokeCap.Round)
                        else {
                            drawCircle(body, 7f, Offset(x, 84f))
                            drawCircle(Color.White, 2.5f, Offset(x + 2.5f, 81.5f))
                        }
                    }
                    oval(red.copy(.28f), 66f, 94f, 16f, 9f)
                    oval(red.copy(.28f), 118f, 94f, 16f, 9f)
                    drawPath(Path().apply { moveTo(88f, 95f); lineTo(112f, 95f); lineTo(100f, 109f); close() }, beak)

                    // Syal
                    drawRoundRect(scarf, Offset(56f, 112f), Size(88f, 16f), CornerRadius(8f))
                    drawRoundRect(scarf, Offset(118f, 118f), Size(18f, 34f), CornerRadius(7f))
                    drawLine(belly, Offset(120f, 142f), Offset(134f, 142f), 4f)

                    // Sayap: turun di samping, naik menutup mata
                    fun wing(left: Boolean) {
                        val dir = if (left) 1f else -1f
                        val open = if (left) 0f else gap
                        val x = (if (left) 36f else 144f) + dir * cover * 36f
                        val y = 108f - cover * 50f + open * cover * 42f
                        val swing = if (!left && wave) -115f + sin(t * 8 * PI.toFloat()) * 16f else 0f
                        rotate(dir * 18f * (1f - cover) * (if (swing == 0f) 1f else 0f) + swing, Offset(x + 10f, y + 6f)) {
                            oval(Color(0xFF2E4563), x, y, 20f, 52f)
                        }
                    }
                    wing(true)
                    wing(false)
                }
            }
        }
    }
}
