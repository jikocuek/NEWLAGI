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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class Win { Create, Delete, Push }

/** Efek layar penuh saat aksi berhasil. Panggil Celebrate.show(...) dari mana saja di thread utama. */
object Celebrate {
    class Ev(val kind: Win, val name: String)
    var event by mutableStateOf<Ev?>(null)
    fun show(kind: Win, name: String) { event = Ev(kind, name) }
}

@Composable
fun CelebrateOverlay() {
    val ev = Celebrate.event ?: return
    val p = remember(ev) { Animatable(0f) }
    LaunchedEffect(ev) {
        p.animateTo(1f, tween(2200, easing = LinearEasing))
        if (Celebrate.event === ev) Celebrate.event = null
    }
    val t = p.value
    val main = if (ev.kind == Win.Delete) P.danger else P.accent
    val ink = P.ink; val bg = P.bg
    val title = when (ev.kind) { Win.Create -> "Repo berhasil dibuat"; Win.Delete -> "Repo terhapus"; Win.Push -> "Push berhasil" }
    fun seg(a: Float, b: Float) = FastOutSlowInEasing.transform(((t - a) / (b - a)).coerceIn(0f, 1f))

    Box(Modifier.fillMaxSize().graphicsLayer { alpha = if (t > .88f) (1f - t) / .12f else (t / .06f).coerceAtMost(1f) }.background(bg)
        .clickable(remember { MutableInteractionSource() }, indication = null) { Celebrate.event = null },
        contentAlignment = Alignment.Center) {
        Column(Modifier.padding(horizontal = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(220.dp, 200.dp)) {
                val w = 5.dp.toPx(); val x0 = size.width * .32f; val x1 = size.width * .68f
                fun node(at: Offset, s: Float, c: Color) {
                    if (s <= 0f) return
                    drawCircle(bg, 13.dp.toPx() * s, at); drawCircle(c, 13.dp.toPx() * s, at, style = Stroke(w))
                }
                fun trace(path: Path, f: Float, c: Color) {
                    if (f <= 0f) return
                    val part = Path()
                    PathMeasure().apply { setPath(path, false); getSegment(0f, length * f, part, true) }
                    drawPath(part, c, style = Stroke(w, cap = StrokeCap.Round))
                }
                val trunk = Path().apply { moveTo(x0, size.height); lineTo(x0, 0f) }
                trace(trunk, seg(0f, .25f), ink.copy(.25f))
                val fork = Offset(x0, size.height * .75f); val tip = Offset(x1, size.height * .28f)
                val branch = Path().apply { moveTo(fork.x, fork.y); cubicTo(x0, size.height * .5f, x1, size.height * .58f, tip.x, tip.y) }
                node(fork, seg(.1f, .2f), ink)
                when (ev.kind) {
                    // branch baru tumbuh
                    Win.Create -> { trace(branch, seg(.2f, .5f), main); node(tip, seg(.48f, .6f), main) }
                    // branch terpotong lalu lepas
                    Win.Delete -> {
                        val fall = seg(.45f, .8f)
                        translate(fall * 30.dp.toPx(), fall * fall * 90.dp.toPx()) {
                            trace(branch, 1f, main.copy(1f - fall)); node(tip, 1f - fall, main)
                        }
                        val cutAt = Offset(size.width * .5f, size.height * .54f); val r = 20.dp.toPx() * seg(.3f, .45f)
                        if (r > 0f) drawLine(ink, cutAt + Offset(-r, -r), cutAt + Offset(r, r), w, StrokeCap.Round)
                    }
                    // commit naik lalu merge ke jalur utama
                    Win.Push -> {
                        trace(branch, 1f, main.copy(.35f))
                        val top = Offset(x0, size.height * .08f)
                        val merge = Path().apply { moveTo(tip.x, tip.y); cubicTo(x1, size.height * .1f, x0, size.height * .22f, top.x, top.y) }
                        trace(merge, seg(.4f, .65f), main); node(tip, 1f, main)
                        val m = PathMeasure().apply { setPath(branch, false) }
                        val f = seg(.15f, .45f)
                        if (f < 1f) drawCircle(main, 8.dp.toPx(), m.getPosition(m.length * f))
                        node(top, seg(.62f, .74f), main)
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
            T(title, 26, FontWeight.ExtraBold, ink, align = TextAlign.Center, modifier = Modifier.graphicsLayer { alpha = seg(.35f, .55f); translationY = (1f - alpha) * 30f })
            Spacer(Modifier.height(6.dp))
            T(ev.name, 15, color = P.mute, max = 2, align = TextAlign.Center)
        }
    }
}
