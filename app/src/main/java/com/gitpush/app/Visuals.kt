package com.gitpush.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// =====================================================================
//  Ikon 3D isometrik: tiga lapisan melayang (dipakai ikon aplikasi, splash, login)
// =====================================================================

private class SlabSpec(val cy: Float, val t1: Color, val t2: Color, val left: Color, val right: Color)

// urutan: bawah -> atas (sama dengan ic_fg.xml)
private val Slabs = listOf(
    SlabSpec(67f, Color(0xFF5873F0), Color(0xFF3556D6), Color(0xFF2B44AA), Color(0xFF1E3182)),
    SlabSpec(55f, Color(0xFFA9BCFF), Color(0xFF6D8BFF), Color(0xFF4D69E0), Color(0xFF3752C0)),
    SlabSpec(43f, Color(0xFFFFEBA8), Color(0xFFFFB52E), Color(0xFFE59A14), Color(0xFFC47A05))
)

private fun quad(a: Offset, b: Offset, c: Offset, d: Offset) = Path().apply {
    moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close()
}

/** Koordinat desain 108x108 (jendela terlihat 18..90). k = skala, (ox, oy) = titik asal. */
fun DrawScope.drawIsoStack(
    k: Float, ox: Float, oy: Float,
    lift: FloatArray = FloatArray(3), dx: FloatArray = FloatArray(3)
) {
    val th = 6f
    drawOval(Color.Black.copy(.28f), Offset(ox + 24f * k, oy + 76f * k), Size(60f * k, 13f * k))
    val join = Stroke(1.6f * k, join = StrokeJoin.Round)
    Slabs.forEachIndexed { i, s ->
        val y = s.cy - lift[i]
        val x0 = dx[i]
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
        drawPath(hl, Color.White.copy(.6f), style = Stroke(1f * k, cap = StrokeCap.Round, join = StrokeJoin.Round))
        if (i == Slabs.lastIndex) {
            drawCircle(Color(0xFFB8741A).copy(.5f), 4.2f * k, q(54f, y), style = Stroke(.9f * k))
            drawCircle(Color.White.copy(.95f), 2.6f * k, q(54f, y))
        }
    }
}

/** Ikon 3D yang melayang & bisa digeser ke samping (parallax antar lapisan). */
@Composable
fun IsoStack(modifier: Modifier = Modifier, interactive: Boolean = true) {
    val ph by rememberInfiniteTransition(label = "iso").animateFloat(
        0f, (2 * PI).toFloat(), infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "ph"
    )
    var target by remember { mutableFloatStateOf(0f) }
    val drag by animateFloatAsState(target, spring(dampingRatio = .55f, stiffness = 180f), label = "drag")
    val accent = P.accent
    Canvas(
        modifier.then(if (!interactive) Modifier else Modifier.pointerInput(Unit) {
            detectHorizontalDragGestures(onDragEnd = { target = 0f }, onDragCancel = { target = 0f }) { change, amount ->
                change.consume(); target = (target + amount / 160f).coerceIn(-1f, 1f)
            }
        })
    ) {
        val k = size.width / 72f
        drawCircle(
            Brush.radialGradient(listOf(accent.copy(.38f), Color.Transparent), center, size.width * .52f),
            size.width * .52f, center
        )
        val lift = floatArrayOf(0f, 2.5f + 1.4f * sin(ph + 1f), 5f + 2f * sin(ph))
        val dx = floatArrayOf(0f, drag * 3f, drag * 6.5f)
        drawIsoStack(k, -18f * k, -18f * k, lift, dx)
    }
}

/** Latar aurora bergerak pelan, digambar di fase draw saja. */
@Composable
fun Aurora(modifier: Modifier = Modifier) {
    val t by rememberInfiniteTransition(label = "au").animateFloat(
        0f, (2 * PI).toFloat(), infiniteRepeatable(tween(16000, easing = LinearEasing)), label = "aut"
    )
    val a = P.accent; val b = P.indigo; val c = P.orange; val dark = P.dark; val bg = P.bg
    Canvas(modifier) {
        drawRect(bg)
        fun blob(col: Color, cx: Float, cy: Float, r: Float) =
            drawCircle(Brush.radialGradient(listOf(col, Color.Transparent), Offset(cx, cy), r), r, Offset(cx, cy))
        val w = size.width; val h = size.height
        blob(a.copy(if (dark) .40f else .30f), w * (.18f + .12f * cos(t)), h * (.12f + .05f * sin(t)), w * .85f)
        blob(b.copy(if (dark) .34f else .22f), w * (.92f + .08f * sin(t * 1.3f)), h * (.40f + .06f * cos(t)), w * .75f)
        blob(c.copy(if (dark) .20f else .16f), w * (.30f + .10f * sin(t)), h * .92f, w * .75f)
    }
}

// =====================================================================
//  Tombol & logo
// =====================================================================

@Composable
fun GradientButton(
    text: String, modifier: Modifier = Modifier.fillMaxWidth(), enabled: Boolean = true,
    glyph: G? = null, onClick: () -> Unit
) {
    val a by animateFloatAsState(if (enabled) 1f else .45f, tween(200), label = "gb")
    val c1 = P.accent; val c2 = P.indigo
    Row(
        modifier.graphicsLayer { alpha = a }.pressable(enabled, onClick = onClick)
            .clip(RoundedCornerShape(rad(18)))
            .background(Brush.horizontalGradient(listOf(c1, c2)))
            .background(Brush.verticalGradient(listOf(Color.White.copy(.22f), Color.Transparent)))
            .padding(vertical = 16.dp, horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        if (glyph != null) { Glyph(glyph, Color.White, 20.dp); Spacer(Modifier.width(8.dp)) }
        T(text, 16, FontWeight.Bold, Color.White, max = 1)
    }
}

/** Logo TikTok: not musik dengan bayangan cyan & merah. */
@Composable
fun TikTokLogo(sz: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(sz)) {
        val s = size.minDimension
        val sw = s * .105f
        fun note(c: Color, dx: Float, dy: Float) {
            val ox = dx * s; val oy = dy * s
            drawLine(c, Offset(.56f * s + ox, .14f * s + oy), Offset(.56f * s + ox, .70f * s + oy), sw, StrokeCap.Round)
            drawCircle(c, s * .15f, Offset(.40f * s + ox, .71f * s + oy), style = Stroke(sw))
            val flag = Path().apply {
                moveTo(.56f * s + ox, .14f * s + oy)
                cubicTo(.60f * s + ox, .32f * s + oy, .72f * s + ox, .38f * s + oy, .86f * s + ox, .39f * s + oy)
            }
            drawPath(flag, c, style = Stroke(sw, cap = StrokeCap.Round))
        }
        note(Color(0xFF25F4EE), -.035f, -.025f)
        note(Color(0xFFFE2C55), .035f, .025f)
        note(Color.White, 0f, 0f)
    }
}

/** Satu-satunya tombol di halaman Info Developer. */
@Composable
fun TikTokButton(handle: String, onClick: () -> Unit) {
    val sh = RoundedCornerShape(rad(22))
    Row(
        Modifier.fillMaxWidth().pressable(scale = .97f, onClick = onClick)
            .clip(sh).background(Color(0xFF0B0B0F))
            .border(1.5.dp, Brush.horizontalGradient(listOf(Color(0xFF25F4EE), Color(0xFFFE2C55))), sh)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TikTokLogo(36.dp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            T("Ikuti di TikTok", 13, color = Color.White.copy(.6f), max = 1)
            T("@$handle", 20, FontWeight.Bold, Color.White, max = 1)
        }
        Glyph(G.Next, Color.White.copy(.75f), 16.dp)
    }
}
