package com.gitpush.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Grafik commit di halaman login: satu titik berjalan dari branch menuju main. */
@Composable
fun CommitGraph(modifier: Modifier = Modifier) {
    val run = rememberInfiniteTransition(label = "cg").animateFloat(0f, 1f, infiniteRepeatable(tween(3200, easing = LinearEasing)), label = "cgv")
    val a = P.accent; val rule = P.mute.copy(.35f); val bg = P.bg
    Canvas(modifier) {
        val w = size.width; val main = size.height * .7f; val top = size.height * .28f
        val line = 3.dp.toPx()
        drawLine(rule, Offset(0f, main), Offset(w, main), line, StrokeCap.Round)
        val br = Path().apply {
            moveTo(w * .18f, main)
            cubicTo(w * .30f, main, w * .28f, top, w * .42f, top)
            lineTo(w * .58f, top)
            cubicTo(w * .72f, top, w * .70f, main, w * .82f, main)
        }
        drawPath(br, a, style = Stroke(line, cap = StrokeCap.Round))
        listOf(Offset(w * .06f, main), Offset(w * .18f, main), Offset(w * .42f, top), Offset(w * .58f, top), Offset(w * .82f, main), Offset(w * .94f, main)).forEach {
            drawCircle(bg, 7.dp.toPx(), it)
            drawCircle(a, 7.dp.toPx(), it, style = Stroke(line))
        }
        val m = PathMeasure(); m.setPath(br, false)
        val pos = m.getPosition(m.length * FastOutSlowInEasing.transform(run.value))
        drawCircle(a.copy(.25f), 12.dp.toPx(), pos)
        drawCircle(a, 6.dp.toPx(), pos)
    }
}

/** Satu langkah di alur push: titik + garis penghubung di kiri, judul dan isi di kanan. */
@Composable
fun PushStep(n: Int, title: String, done: Boolean, modifier: Modifier = Modifier, last: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val a = P.accent; val off = P.mute.copy(.3f)
    val dot by animateColorAsState(if (done) a else off, tween(250), label = "ps")
    Column(modifier.fillMaxWidth().drawBehind {
        val x = 12.dp.toPx()
        if (!last) drawLine(dot, Offset(x, 30.dp.toPx()), Offset(x, size.height + 18.dp.toPx()), 2.dp.toPx(), StrokeCap.Round)
    }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(24.dp)) {
                if (done) drawCircle(dot) else drawCircle(dot, size.minDimension / 2 - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
                if (done) {
                    val s = size.width
                    val chk = if (a.luminance() > 0.58f) Color(0xFF06130E) else Color.White
                    drawLine(chk, Offset(s * .28f, s * .52f), Offset(s * .43f, s * .67f), 2.2.dp.toPx(), StrokeCap.Round)
                    drawLine(chk, Offset(s * .43f, s * .67f), Offset(s * .73f, s * .36f), 2.2.dp.toPx(), StrokeCap.Round)
                }
            }
            Spacer(Modifier.width(10.dp))
            T("$n. $title", 18, FontWeight.Bold)
        }
        Column(Modifier.fillMaxWidth().padding(start = 34.dp, top = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

/** Ubin besar untuk memilih sumber file. */
@Composable
fun SourceTile(g: G, title: String, sub: String, modifier: Modifier = Modifier, onClick: () -> Unit) =
    Column(modifier.pressable(scale = .95f, onClick = onClick).glass(androidx.compose.foundation.shape.RoundedCornerShape(rad(20))).padding(14.dp)) {
        Box(Modifier.bob(if (g == G.Folder) 500 else 0)) { IconTile(g, P.accent, 38.dp) }
        Spacer(Modifier.height(12.dp))
        T(title, 16, FontWeight.Bold, max = 1)
        T(sub, 12, color = P.mute, max = 2, lh = 16f)
    }
