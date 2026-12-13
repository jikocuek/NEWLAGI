package com.gitpush.app

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Kubus 3D yang berputar terus dan bisa digeser dengan jari. Titik sudutnya seperti node commit. */
@Composable
fun Cube3D(modifier: Modifier = Modifier) {
    val accent = P.accent
    val spin by rememberInfiniteTransition(label = "cube").animateFloat(
        0f, (2 * PI).toFloat(), infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "spin"
    )
    var dragX by remember { mutableStateOf(0f) }
    var dragY by remember { mutableStateOf(0f) }

    Canvas(modifier.pointerInput(Unit) {
        detectDragGestures { change, d -> change.consume(); dragX += d.x / 120f; dragY += d.y / 120f }
    }) {
        val ay = spin + dragX
        val ax = -0.5f - dragY
        val half = size.minDimension * .27f
        // Urutan titik: bit 0 = x, bit 1 = y, bit 2 = z
        val pts = (0 until 8).map { i ->
            val x = if (i and 1 == 0) -1f else 1f
            val y = if (i and 2 == 0) -1f else 1f
            val z = if (i and 4 == 0) -1f else 1f
            val x1 = x * cos(ay) + z * sin(ay)
            val z1 = -x * sin(ay) + z * cos(ay)
            val y2 = y * cos(ax) - z1 * sin(ax)
            val z2 = y * sin(ax) + z1 * cos(ax)
            val p = 4f / (4f - z2)   // perspektif
            Triple(Offset(center.x + x1 * half * p, center.y + y2 * half * p), z2, p)
        }
        val faces = listOf(
            listOf(0, 1, 3, 2), listOf(4, 5, 7, 6), listOf(0, 1, 5, 4),
            listOf(2, 3, 7, 6), listOf(0, 2, 6, 4), listOf(1, 3, 7, 5)
        )
        // Gambar dari sisi terjauh ke terdekat
        faces.sortedBy { f -> f.sumOf { pts[it].second.toDouble() } }.forEach { f ->
            val depth = (f.sumOf { pts[it].second.toDouble() }.toFloat() / 4f + 1f) / 2f
            val path = Path().apply {
                moveTo(pts[f[0]].first.x, pts[f[0]].first.y)
                f.drop(1).forEach { lineTo(pts[it].first.x, pts[it].first.y) }
                close()
            }
            drawPath(path, lerp(lerp(accent, Color.Black, .45f), accent, depth.coerceIn(0f, 1f)).copy(alpha = .82f))
            drawPath(path, Color.White.copy(.45f), style = Stroke(size.minDimension * .008f))
        }
        pts.sortedBy { it.second }.forEach { (o, _, p) ->
            drawCircle(Color(0xFFFFC857), size.minDimension * .026f * p, o)
        }
    }
}
