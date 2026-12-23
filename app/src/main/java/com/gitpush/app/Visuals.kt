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

// =====================================================================
//  Tombol & logo
// =====================================================================

@Composable
fun GradientButton(
    text: String, modifier: Modifier = Modifier.fillMaxWidth(), enabled: Boolean = true,
    glyph: G? = null, onClick: () -> Unit
) {
    Row(
        modifier.graphicsLayer { alpha = if (enabled) 1f else .45f }.pressable(enabled, onClick = onClick)
            .clip(RoundedCornerShape(rad(12))).background(P.accent).padding(vertical = 14.dp, horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        if (glyph != null) { Glyph(glyph, Color.White, 20.dp); Spacer(Modifier.width(8.dp)) }
        T(text, 15, FontWeight.Bold, Color.White, max = 1)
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
