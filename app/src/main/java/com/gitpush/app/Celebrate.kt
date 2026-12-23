package com.gitpush.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class Win { Create, Delete, Push }

/** Efek layar penuh saat aksi berhasil. Panggil Celebrate.show(...) dari mana saja di thread utama. */
object Celebrate {
    class Ev(val kind: Win, val name: String)
    var event by mutableStateOf<Ev?>(null)
    fun show(kind: Win, name: String) { event = Ev(kind, name) }
}

private class Bit(val angle: Float, val speed: Float, val size: Float, val color: Int, val spin: Float)

@Composable
fun CelebrateOverlay() {
    val ev = Celebrate.event ?: return
    val p = remember(ev) { Animatable(0f) }
    LaunchedEffect(ev) {
        p.animateTo(1f, tween(2400, easing = LinearEasing))
        if (Celebrate.event === ev) Celebrate.event = null
    }
    val bits = remember(ev) {
        val r = Random(System.nanoTime())
        List(56) { Bit(r.nextFloat() * 2f * PI.toFloat(), .35f + r.nextFloat() * .65f, 3f + r.nextFloat() * 5f, r.nextInt(5), r.nextFloat() * 720f - 360f) }
    }
    val main = when (ev.kind) { Win.Create -> P.accent; Win.Delete -> P.danger; Win.Push -> P.accent }
    val colors = listOf(main, main.copy(.7f), lerp(main, Color.White, .45f), P.ink.copy(.55f), main)
    val title = when (ev.kind) { Win.Create -> "Repo berhasil dibuat"; Win.Delete -> "Repo terhapus"; Win.Push -> "Push berhasil" }
    val t = p.value
    val fade = if (t > .85f) (1f - t) / .15f else (t / .08f).coerceAtMost(1f)
    // ikon muncul dengan pantulan
    val x = (t / .3f).coerceAtMost(1f) - 1f
    val pop = 1f + x * x * (2.7f * x + 1.7f)

    Box(Modifier.fillMaxSize().graphicsLayer { alpha = fade.coerceIn(0f, 1f) }.background(P.bg.copy(.95f))
        .clickable(remember { MutableInteractionSource() }, indication = null) { Celebrate.event = null },
        contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(center.x, center.y - 40.dp.toPx())
            val reach = size.width * .75f
            // gelombang kejut
            repeat(3) { i ->
                val w = ((t - i * .1f) / .55f).coerceIn(0f, 1f)
                if (w > 0f && w < 1f) drawCircle(main.copy((1f - w) * .7f), 40.dp.toPx() + w * reach, c, style = Stroke((1f - w) * 8.dp.toPx()))
            }
            drawCircle(Brush.radialGradient(listOf(main.copy(.5f), Color.Transparent), c, 150.dp.toPx()), 150.dp.toPx(), c)
            val k = ((t - .08f) / .92f).coerceIn(0f, 1f)
            val out = 1f - (1f - k) * (1f - k) * (1f - k)
            bits.forEach { b ->
                val dir = Offset(cos(b.angle), sin(b.angle))
                val s = b.size.dp.toPx()
                when (ev.kind) {
                    // konfeti meledak lalu jatuh
                    Win.Create -> {
                        val at = c + dir * (out * b.speed * reach) + Offset(0f, k * k * size.height * .35f)
                        rotate(b.spin * k, at) { drawRoundRect(colors[b.color], at - Offset(s / 2, s / 5), Size(s, s * .4f), CornerRadius(s), alpha = 1f - k * k) }
                    }
                    // serpihan pecah, berputar, dan rontok
                    Win.Delete -> {
                        val at = c + dir * (out * b.speed * reach * .65f) + Offset(0f, k * k * size.height * .55f)
                        rotate(b.spin * k, at) {
                            val tri = Path().apply { moveTo(at.x, at.y - s); lineTo(at.x + s * .8f, at.y + s * .5f); lineTo(at.x - s * .7f, at.y + s * .3f); close() }
                            drawPath(tri, colors[b.color].copy(1f - k))
                        }
                    }
                    // garis cahaya melesat ke atas
                    Win.Push -> {
                        val px = size.width * (b.angle / (2f * PI.toFloat()))
                        val py = size.height * (1.15f + b.speed * .6f) - k * size.height * (1.1f + b.speed * 1.2f)
                        drawLine(Brush.verticalGradient(listOf(colors[b.color], Color.Transparent), py, py + s * 7f),
                            Offset(px, py), Offset(px, py + s * 7f), s * .35f, StrokeCap.Round)
                    }
                }
            }
        }
        Column(Modifier.offset(y = (-40).dp).padding(horizontal = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            val shake = if (ev.kind == Win.Delete && t < .45f) sin(t * 90f) * (.45f - t) * 40f else 0f
            val lift = if (ev.kind == Win.Push) ((t - .5f) / .2f).coerceIn(0f, 1f) else 0f
            Box(Modifier.size(112.dp).graphicsLayer { scaleX = pop; scaleY = pop; rotationZ = shake }
                .clip(CircleShape).background(main), contentAlignment = Alignment.Center) {
                val glyph = when (ev.kind) { Win.Create -> G.Check; Win.Delete -> G.Trash; Win.Push -> if (lift < 1f) G.Up else G.Check }
                if (glyph == G.Check) Canvas(Modifier.size(56.dp)) {
                    // centang digambar seperti goresan pena
                    val from = if (ev.kind == Win.Push) .7f else .14f
                    val d = FastOutSlowInEasing.transform(((t - from) / .24f).coerceIn(0f, 1f))
                    val full = Path().apply { moveTo(size.width * .14f, size.height * .54f); lineTo(size.width * .40f, size.height * .78f); lineTo(size.width * .86f, size.height * .26f) }
                    val part = Path()
                    PathMeasure().apply { setPath(full, false); getSegment(0f, length * d, part, true) }
                    if (d > 0f) drawPath(part, Color.White, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                } else Glyph(glyph, Color.White, 54.dp, modifier = Modifier.graphicsLayer {
                    if (lift > 0f) { translationY = -lift * 70.dp.toPx(); alpha = 1f - lift }
                })
            }
            Spacer(Modifier.height(28.dp))
            T(title, 26, FontWeight.ExtraBold, P.ink, align = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            T(ev.name, 15, color = P.mute, max = 2, align = TextAlign.Center)
        }
    }
}
