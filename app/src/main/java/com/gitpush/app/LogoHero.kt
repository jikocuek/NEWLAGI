package com.gitpush.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Logo hero hidup yang berpindah mulus antar layar (Splash -> Welcome -> Login):
 * berangkat dari posisi logo sebelumnya, lalu melayang halus dengan halo emerald
 * dan cincin orbit tipis.
 */
@Composable
fun LogoHero(sz: Dp, showHalo: Boolean = true, modifier: Modifier = Modifier) {
    val id = remember { Any() }
    val from = remember { LogoSpot.rect }
    var own by remember { mutableStateOf(Rect.Zero) }
    val p = remember { Animatable(if (from != null && !LogoSpot.flying) 0f else 1f) }
    LaunchedEffect(Unit) {
        LogoSpot.owner = id
        if (p.value < 1f) {
            p.animateTo(1f, tween(520, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)))
        }
    }
    val loop = if (Cfg.anim) {
        rememberInfiniteTransition(label = "hero").animateFloat(
            0f, 1f, infiniteRepeatable(tween(3400, easing = LinearEasing)), label = "heroT"
        ).value
    } else 0f

    Box(
        modifier.zIndex(2f).size(sz)
            .onGloballyPositioned {
                val b = it.boundsInRoot()
                if (b.width > 0f && b.height > 0f) {
                    own = b
                    LogoSpot.rect = b
                }
            }
            .graphicsLayer {
                alpha = if (LogoSpot.flying || (LogoSpot.owner != null && LogoSpot.owner !== id)) 0f else 1f
                val start = from
                if (start != null && own.width > 0f && p.value < 1f) {
                    val rest = 1f - p.value
                    translationX = (start.center.x - own.center.x) * rest
                    translationY = (start.center.y - own.center.y) * rest
                    val z = 1f + (start.width / own.width - 1f) * rest
                    scaleX = z; scaleY = z
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (showHalo) {
            Canvas(Modifier.fillMaxSize(1.55f)) {
                val r = size.minDimension / 2f
                val breath = 0.5f + 0.5f * sin(loop * 2f * PI.toFloat())
                // Pendar atmosferik halus di belakang ubin logo
                drawCircle(
                    Brush.radialGradient(
                        listOf(
                            BrandMint.copy(alpha = (0.16f + 0.06f * breath) * p.value),
                            BrandCyan.copy(alpha = (0.08f + 0.03f * breath) * p.value),
                            Color.Transparent
                        ),
                        center, r
                    ),
                    r, center
                )
                // Cincin orbit presisi dengan titik satelit kecil
                val ringR = r * 0.78f
                val sw = 1.dp.toPx()
                drawCircle(
                    BrandMint.copy(alpha = 0.16f * p.value),
                    ringR, center, style = Stroke(sw)
                )
                if (Cfg.anim) {
                    drawArc(
                        Brush.sweepGradient(
                            listOf(Color.Transparent, BrandCyan.copy(0.45f * p.value), BrandMint.copy(0.85f * p.value), Color.Transparent)
                        ),
                        startAngle = loop * 360f - 90f,
                        sweepAngle = 110f,
                        useCenter = false,
                        topLeft = Offset(center.x - ringR, center.y - ringR),
                        size = androidx.compose.ui.geometry.Size(ringR * 2f, ringR * 2f),
                        style = Stroke(sw * 1.6f, cap = StrokeCap.Round)
                    )
                    val ang = (loop * 2f * PI.toFloat()) - PI.toFloat() / 2f
                    val dot = Offset(center.x + cos(ang) * ringR, center.y + sin(ang) * ringR)
                    drawCircle(BrandMintHi.copy(0.9f * p.value), 2.5.dp.toPx(), dot)
                }
            }
        }
        Box(Modifier.fillMaxSize().graphicsLayer {
            translationY = if (Cfg.anim) sin(loop * 2f * PI.toFloat()) * size.height * 0.025f * p.value else 0f
        }) {
            Canvas(Modifier.fillMaxSize()) { drawPushLogo(intro = 1f, loop = if (Cfg.anim) loop else -1f) }
        }
    }
}
