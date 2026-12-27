package com.gitpush.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex

/**
 * Logo hidup yang berpindah mulus antar halaman: berangkat dari posisi logo di halaman
 * sebelumnya, lalu melayang dengan cincin berdenyut dan panah yang meluncur.
 */
@Composable
fun LogoHero(sz: Dp) {
    val id = remember { Any() }
    val from = remember { LogoSpot.rect }
    var own by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
    val p = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        LogoSpot.owner = id
        p.animateTo(1f, tween(750, easing = CubicBezierEasing(.65f, 0f, .2f, 1f)))
    }
    val loop = rememberInfiniteTransition(label = "hero").animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing)), label = "heroT")
    val lime = if (P.dark) Color(0xFFCCFF00) else Color(0xFF8DB000)
    Box(
        Modifier.zIndex(1f).size(sz)
            .onGloballyPositioned { own = it.boundsInRoot(); LogoSpot.rect = own }
            .graphicsLayer {
                alpha = if (LogoSpot.flying || (LogoSpot.owner != null && LogoSpot.owner !== id)) 0f else 1f
                val start = from
                if (start != null && own.width > 0f) {
                    val rest = 1f - p.value
                    translationX = (start.center.x - own.center.x) * rest
                    translationY = (start.center.y - own.center.y) * rest
                    val z = 1f + (start.width / own.width - 1f) * rest
                    scaleX = z; scaleY = z
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.minDimension
            repeat(2) { i ->
                val q = (loop.value + i / 2f) % 1f
                drawCircle(lime.copy(.4f * (1f - q) * p.value), s * (.5f + .28f * q), style = Stroke(s * .012f))
            }
        }
        Box(Modifier.fillMaxSize().graphicsLayer {
            translationY = kotlin.math.sin(loop.value * 6.2831855f) * size.height * .035f * p.value
        }.clip(RoundedCornerShape(sz * .24f)).background(Color(0xFFCCFF00))) {
            Canvas(Modifier.fillMaxSize()) { drawPushLogo(1f, loop.value) }
        }
    }
}
