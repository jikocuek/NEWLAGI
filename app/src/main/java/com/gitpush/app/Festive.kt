package com.gitpush.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate

/** Gembok animasi: terbuka dengan membal, menutup saat kata sandi disembunyikan. */
@Composable
fun MascotStage(modifier: Modifier = Modifier, hide: Boolean = false, peek: Boolean = false, wave: Boolean = false) {
    var ready by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(450); ready = true }
    val target = if (!ready || (hide && !peek)) 0f else if (peek) .5f else 1f
    val open by animateFloatAsState(target, spring(dampingRatio = .45f, stiffness = 200f), label = "lock")
    val loop = rememberInfiniteTransition(label = "lk").animateFloat(0f, 1f, infiniteRepeatable(tween(2200, easing = LinearEasing)), label = "lkv")
    val a = P.accent; val green = P.green; val ink = P.ink
    Canvas(modifier) {
        val s = size.minDimension; val cx = size.width / 2; val cy = size.height / 2
        val v = loop.value
        val o = open.coerceIn(0f, 1f)
        val body = androidx.compose.ui.graphics.lerp(a, green, o)
        // gelombang cahaya saat terbuka
        repeat(2) { i ->
            val q = (v + i / 2f) % 1f
            drawCircle(body.copy(.35f * (1f - q) * o), s * (.28f + .22f * q), Offset(cx, cy), style = Stroke(s * .01f))
        }
        translate(0f, kotlin.math.sin(v * 6.2831855f) * s * .015f) {
            val w = s * .46f; val h = s * .36f; val top = cy - s * .02f
            val sw = s * .07f; val r = w * .30f
            val lift = s * .09f * open
            // lengkung gembok: naik lalu berayun ke samping
            rotate(-28f * open, Offset(cx - r, top)) {
                val y = top - s * .14f - lift
                drawArc(ink, 180f, 180f, false, Offset(cx - r, y - r), Size(r * 2, r * 2), style = Stroke(sw, cap = StrokeCap.Round))
                drawLine(ink, Offset(cx - r, y), Offset(cx - r, top + s * .03f), sw, StrokeCap.Round)
                drawLine(ink, Offset(cx + r, y), Offset(cx + r, top - lift * .3f), sw, StrokeCap.Round)
            }
            drawRoundRect(body, Offset(cx - w / 2, top), Size(w, h), CornerRadius(s * .09f))
            drawCircle(Color.White, s * .045f, Offset(cx, top + h * .42f))
            drawLine(Color.White, Offset(cx, top + h * .45f), Offset(cx, top + h * .68f), s * .035f, StrokeCap.Round)
        }
        // percikan
        if (o > .5f) repeat(8) { i ->
            val ang = i * .785398f + .39f
            val q = (v * 2f + i * .13f) % 1f
            val dir = Offset(kotlin.math.cos(ang), kotlin.math.sin(ang))
            val c = Offset(cx, cy)
            drawLine(body.copy((1f - q) * o), c + dir * (s * (.36f + .08f * q)), c + dir * (s * (.39f + .09f * q)), s * .014f, StrokeCap.Round)
        }
    }
}
