package com.gitpush.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// =====================================================================
//  Latar atmosferik & tombol utama
// =====================================================================

private class SlabSpec(val cy: Float, val t1: Color, val t2: Color, val left: Color, val right: Color)

private val Slabs = listOf(
    SlabSpec(67f, Color(0xFF8A8F9E), Color(0xFF5F6472), Color(0xFF474B57), Color(0xFF33363F)),
    SlabSpec(55f, Color(0xFFD9DCE5), Color(0xFFADB2C0), Color(0xFF8C91A0), Color(0xFF6E7381)),
    SlabSpec(43f, Color(0xFFFFFFFF), Color(0xFFE6E9F1), Color(0xFFC3C7D3), Color(0xFFA4A9B7))
)

private fun quad(a: Offset, b: Offset, c: Offset, d: Offset) = Path().apply {
    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
}

fun DrawScope.drawIsoStack(
    k: Float, ox: Float, oy: Float,
    lift: FloatArray = FloatArray(3), dx: FloatArray = FloatArray(3)
) {
    val th = 6f
    drawOval(Color.Black.copy(0.28f), Offset(ox + 24f * k, oy + 76f * k), Size(60f * k, 13f * k))
    val join = Stroke(1.6f * k, join = StrokeJoin.Round)
    Slabs.forEachIndexed { i, s ->
        val y = s.cy - lift[i]; val x0 = dx[i]
        fun q(x: Float, yy: Float) = Offset(ox + (x + x0) * k, oy + yy * k)
        val left = quad(q(30f, y), q(54f, y + 12f), q(54f, y + 12f + th), q(30f, y + th))
        val right = quad(q(54f, y + 12f), q(78f, y), q(78f, y + th), q(54f, y + 12f + th))
        val top = quad(q(54f, y - 12f), q(78f, y), q(54f, y + 12f), q(30f, y))
        drawPath(left, s.left); drawPath(left, s.left, style = join)
        drawPath(right, s.right); drawPath(right, s.right, style = join)
        drawPath(top, Brush.linearGradient(listOf(s.t1, s.t2), q(30f, y - 12f), q(78f, y + 12f)))
        drawPath(top, s.t2, style = join)
        val hl = Path().apply {
            moveTo(q(30f, y).x, q(30f, y).y); lineTo(q(54f, y - 12f).x, q(54f, y - 12f).y); lineTo(q(78f, y).x, q(78f, y).y)
        }
        drawPath(hl, Color.White.copy(0.6f), style = Stroke(1f * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** Latar aurora emerald-cyan halus selaras palet merek (tanpa ungu bertabrakan). */
@Composable
fun Aurora(modifier: Modifier = Modifier) {
    val t = if (Cfg.anim) {
        rememberInfiniteTransition(label = "au").animateFloat(
            0f, (2 * PI).toFloat(), infiniteRepeatable(tween(18000, easing = LinearEasing)), label = "aut"
        ).value
    } else 0f
    val a = P.accent; val b = P.indigo; val dark = P.dark; val bg = P.bg
    Canvas(modifier) {
        drawRect(bg)
        val w = size.width; val h = size.height
        val c1 = Offset(w * (0.20f + 0.16f * cos(t)), h * (0.10f + 0.04f * sin(t)))
        val c2 = Offset(w * (0.88f - 0.12f * sin(t)), h * (0.48f + 0.06f * cos(t)))
        val c3 = Offset(w * (0.25f + 0.14f * sin(t * 0.7f)), h * (0.90f - 0.04f * cos(t)))
        drawCircle(Brush.radialGradient(listOf(a.copy(if (dark) 0.22f else 0.16f), Color.Transparent), c1, w * 0.92f), w * 0.92f, c1)
        drawCircle(Brush.radialGradient(listOf(b.copy(if (dark) 0.16f else 0.11f), Color.Transparent), c2, w * 0.78f), w * 0.78f, c2)
        drawCircle(Brush.radialGradient(listOf(a.copy(if (dark) 0.10f else 0.08f), Color.Transparent), c3, w * 0.72f), w * 0.72f, c3)
    }
}

/** Tombol utama bergradasi tajam dengan kontras teks adaptif & sorot spekular lembut. */
@Composable
fun GradientButton(
    text: String, modifier: Modifier = Modifier.fillMaxWidth(), enabled: Boolean = true,
    glyph: G? = null, onClick: () -> Unit
) {
    val a by animateFloatAsState(if (enabled) 1f else 0.42f, tween(200), label = "gb")
    val c1 = P.accent; val c2 = P.indigo
    val fg = if (c1.luminance() > 0.58f) Color(0xFF06130E) else Color.White
    val shape = RoundedCornerShape(rad(16))
    Row(
        modifier
            .graphicsLayer { alpha = a }
            .then(if (enabled) Modifier.shadow(10.dp, shape, ambientColor = c1.copy(0.32f), spotColor = c1.copy(0.32f)) else Modifier)
            .pressable(enabled, scale = 0.965f, onClick = onClick)
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(c1, c2)))
            .background(Brush.verticalGradient(listOf(Color.White.copy(0.24f), Color.Transparent)))
            .border(0.8.dp, Color.White.copy(if (P.dark) 0.22f else 0.35f), shape)
            .padding(vertical = 16.dp, horizontal = 22.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (glyph != null) {
            Glyph(glyph, fg, 19.dp)
            Spacer(Modifier.width(8.dp))
        }
        T(text, 16, FontWeight.Bold, fg, max = 1)
    }
}

/** Logo TikTok: not musik dengan bayangan cyan & merah. */
@Composable
fun TikTokLogo(sz: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(sz)) {
        val s = size.minDimension
        val sw = s * 0.105f
        fun note(c: Color, dx: Float, dy: Float) {
            val ox = dx * s; val oy = dy * s
            drawLine(c, Offset(0.56f * s + ox, 0.14f * s + oy), Offset(0.56f * s + ox, 0.70f * s + oy), sw, StrokeCap.Round)
            drawCircle(c, s * 0.15f, Offset(0.40f * s + ox, 0.71f * s + oy), style = Stroke(sw))
            val flag = Path().apply {
                moveTo(0.56f * s + ox, 0.14f * s + oy)
                cubicTo(0.60f * s + ox, 0.32f * s + oy, 0.72f * s + ox, 0.38f * s + oy, 0.86f * s + ox, 0.39f * s + oy)
            }
            drawPath(flag, c, style = Stroke(sw, cap = StrokeCap.Round))
        }
        note(Color(0xFF25F4EE), -0.035f, -0.025f)
        note(Color(0xFFFE2C55), 0.035f, 0.025f)
        note(Color.White, 0f, 0f)
    }
}

/** Tombol di halaman Info Developer. */
@Composable
fun TikTokButton(handle: String, onClick: () -> Unit) {
    val sh = RoundedCornerShape(rad(20))
    Row(
        Modifier.fillMaxWidth().pressable(scale = 0.97f, onClick = onClick)
            .clip(sh).background(Color(0xFF0B0F14))
            .border(1.dp, Brush.horizontalGradient(listOf(Color(0xFF25F4EE).copy(0.75f), Color(0xFFFE2C55).copy(0.75f))), sh)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val ctx = androidx.compose.ui.platform.LocalContext.current
        val official = remember { ctx.resources.getIdentifier("tiktok_logo", "drawable", ctx.packageName) }
        if (official != 0) androidx.compose.foundation.Image(
            androidx.compose.ui.res.painterResource(official), "TikTok", Modifier.size(36.dp)
        ) else TikTokLogo(36.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            T("Ikuti di TikTok", 12, color = Color.White.copy(0.62f), max = 1)
            T("@$handle", 19, FontWeight.Bold, Color.White, max = 1)
        }
        Glyph(G.Next, Color.White.copy(0.75f), 16.dp)
    }
}
