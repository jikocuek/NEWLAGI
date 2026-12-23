package com.gitpush.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class Worker(val name: String, val color: Color, val work: Boolean, val done: Boolean)

private class V(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: V) = V(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: V) = V(x - o.x, y - o.y, z - o.z)
    operator fun times(k: Float) = V(x * k, y * k, z * k)
}

/** Mesin 3D kecil: proyeksi perspektif + urutkan dari yang terjauh. */
private class Scene(val d: DrawScope, val yaw: Float) {
    private val pitch = .62f
    private val dist = 22f
    private val focal = d.size.width * dist / 12.2f
    private val items = ArrayList<Pair<Float, DrawScope.() -> Unit>>()

    fun view(p: V): V {
        val x = p.x * cos(yaw) + p.z * sin(yaw)
        val z = -p.x * sin(yaw) + p.z * cos(yaw)
        return V(x, p.y * cos(pitch) - z * sin(pitch), p.y * sin(pitch) + z * cos(pitch))
    }
    fun scale(v: V) = focal / (dist - v.z)
    fun screen(v: V) = Offset(d.size.width / 2 + v.x * scale(v), d.size.height * .54f - v.y * scale(v))

    /** Balok dengan pusat c dan ukuran s; hanya sisi yang menghadap kamera yang digambar. */
    fun box(c: V, s: V, col: Color, bias: Float = 0f) {
        val p = Array(8) { i -> view(c + V(if (i and 1 == 0) -s.x / 2 else s.x / 2, if (i and 2 == 0) -s.y / 2 else s.y / 2, if (i and 4 == 0) -s.z / 2 else s.z / 2)) }
        val faces = listOf(
            intArrayOf(2, 3, 7, 6) to 1f, intArrayOf(4, 5, 7, 6) to .84f, intArrayOf(0, 1, 3, 2) to .6f,
            intArrayOf(1, 5, 7, 3) to .68f, intArrayOf(0, 4, 6, 2) to .72f, intArrayOf(0, 1, 5, 4) to .45f)
        val mid = view(c)
        faces.forEach { (f, light) ->
            val m = (p[f[0]] + p[f[1]] + p[f[2]] + p[f[3]]) * .25f
            val n = m - mid
            val toCam = V(0f, 0f, dist) - m
            if (n.x * toCam.x + n.y * toCam.y + n.z * toCam.z > 0f) {
                val path = Path()
                f.forEachIndexed { k, i -> val o = screen(p[i]); if (k == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y) }
                path.close()
                val shade = lerp(Color.Black, col, light).copy(col.alpha)
                items.add(Pair<Float, DrawScope.() -> Unit>(m.z + bias, { drawPath(path, shade) }))
            }
        }
    }

    fun ball(c: V, r: Float, col: Color, bias: Float = 0f) {
        val v = view(c); val o = screen(v); val rr = r * scale(v)
        items.add(Pair<Float, DrawScope.() -> Unit>(v.z + bias, {
            drawCircle(Brush.radialGradient(listOf(lerp(col, Color.White, .4f), col, lerp(col, Color.Black, .35f)),
                o + Offset(-rr * .35f, -rr * .4f), rr * 1.7f), rr, o)
        }))
    }

    fun flush() { items.sortBy { it.first }; items.forEach { it.second(d) }; items.clear() }

    fun label(p: V, text: String, fg: Color, bg: Color) {
        val o = screen(view(p))
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 11f * d.density; textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true
        }
        val w = paint.measureText(text) / 2 + 9f * d.density
        val cv = d.drawContext.canvas.nativeCanvas
        paint.color = bg.toArgb()
        cv.drawRoundRect(o.x - w, o.y - 13f * d.density, o.x + w, o.y + 6f * d.density, 20f * d.density, 20f * d.density, paint)
        paint.color = fg.toArgb()
        cv.drawText(text, o.x, o.y, paint)
    }
}

/** Kantor 3D: empat karakter di meja masing-masing. Geser untuk memutar. */
@Composable
fun Office3D(workers: List<Worker>, modifier: Modifier = Modifier) {
    val accent = P.accent; val card = P.card; val ink = P.ink; val dark = P.dark
    var turn by remember { mutableFloatStateOf(-.28f) }
    val yaw = animateFloatAsState(turn, spring(dampingRatio = .8f, stiffness = 200f), label = "yaw")
    val time = rememberInfiniteTransition(label = "t3d").animateFloat(0f, (2 * PI).toFloat(),
        infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "t")
    val spots = listOf(V(-2.5f, 0f, -2.1f), V(2.5f, 0f, -2.1f), V(-2.5f, 0f, 2.1f), V(2.5f, 0f, 2.1f))

    Canvas(modifier.fillMaxWidth().height(370.dp).clip(RoundedCornerShape(rad(30)))
        .pointerInput(Unit) { detectHorizontalDragGestures { c, a -> c.consume(); turn = (turn + a / 400f).coerceIn(-.7f, .7f) } }) {
        drawRect(Brush.verticalGradient(listOf(lerp(card, accent, .16f), card)))
        val t = time.value
        val s = Scene(this, yaw.value)
        val floor = lerp(card, accent, if (dark) .22f else .14f)
        // ruangan: lantai, petak, dan dinding digambar lebih dulu
        s.box(V(0f, -.15f, 0f), V(10.4f, .3f, 9.4f), floor); s.flush()
        for (i in -2..2) for (j in -2..2) if ((i + j) % 2 == 0) s.box(V(i * 2f, .01f, j * 1.8f), V(2f, .02f, 1.8f), lerp(floor, accent, .12f))
        s.flush()
        s.box(V(0f, 1.3f, -4.7f), V(10.4f, 2.6f, .2f), lerp(card, accent, .3f)); s.flush()
        for (k in -1..1) s.box(V(k * 3f, 1.6f, -4.56f), V(2f, 1.2f, .05f), lerp(accent, Color.White, .55f))
        s.flush()

        workers.forEachIndexed { i, w ->
            val at = spots[i]
            val p = t * 4 + i * 1.7f
            val bob = if (w.work) sin(p * 2) * .05f else sin(t + i) * .02f
            val skin = Color(0xFFF1C7A0)
            fun q(x: Float, y: Float, z: Float) = at + V(x, y, z)
            // kursi, badan, kepala
            s.box(q(0f, .55f, -.62f), V(.9f, 1.1f, .16f), lerp(ink, card, .45f))
            s.box(q(0f, .42f, -.25f), V(.8f, .14f, .7f), lerp(ink, card, .45f))
            s.box(q(0f, 1f + bob, -.2f), V(.72f, .86f, .44f), w.color)
            val head = q(0f, 1.82f + bob, -.18f)
            s.ball(head, .4f, skin)
            s.box(head + V(0f, .3f, -.05f), V(.62f, .2f, .58f), lerp(w.color, Color.Black, .55f), .35f)
            val blink = if (sin(t * 3 + i * 2) > .97f) .02f else .09f
            s.box(head + V(-.14f, .02f, .39f), V(.08f, blink, .03f), Color(0xFF1B1B22), .4f)
            s.box(head + V(.14f, .02f, .39f), V(.08f, blink, .03f), Color(0xFF1B1B22), .4f)
            // lengan mengetik, atau terangkat saat selesai
            listOf(-1f, 1f).forEachIndexed { k, side ->
                val tap = if (w.work) sin(p * 4 + k * PI.toFloat()) * .09f else 0f
                if (w.done) {
                    s.box(q(side * .5f, 1.45f + bob, -.2f), V(.18f, .62f, .2f), w.color)
                    s.ball(q(side * .5f, 1.85f + bob + sin(t * 5 + k) * .05f, -.2f), .13f, skin)
                } else {
                    s.box(q(side * .45f, 1.02f + bob, .08f), V(.18f, .18f, .6f), w.color, .1f)
                    s.ball(q(side * .42f, 1.02f + tap, .45f), .12f, skin, .35f)
                }
            }
            // meja, monitor, keyboard
            val wood = if (dark) Color(0xFF5A4636) else Color(0xFFD9B48C)
            s.box(q(0f, .82f, .62f), V(2.1f, .14f, .9f), wood)
            listOf(-.92f, .92f).forEach { s.box(q(it, .38f, .62f), V(.12f, .76f, .7f), lerp(wood, Color.Black, .25f)) }
            s.box(q(0f, .92f, .52f), V(.74f, .05f, .3f), lerp(card, ink, .35f), .2f)
            s.box(q(.76f, 1.3f, .7f), V(.62f, .5f, .07f), Color(0xFF15171F), .2f)
            s.box(q(.76f, .97f, .7f), V(.1f, .18f, .08f), Color(0xFF15171F))
            val glow = if (w.work) lerp(w.color, Color.White, .25f + .25f * sin(p * 3)) else w.color.copy(.75f)
            s.box(q(.76f, 1.3f, .745f), V(.52f, .4f, .01f), glow, .3f)
        }
        // paket data melayang dari meja yang bekerja ke meja berikutnya
        workers.forEachIndexed { i, w ->
            if (w.work) {
                val from = spots[i]; val to = spots[(i + 1) % spots.size]
                repeat(3) { k ->
                    val f = (t / (2 * PI.toFloat()) * 3f + k / 3f) % 1f
                    val at = from + (to - from) * f + V(0f, 2.3f + sin(f * PI.toFloat()) * 1.2f, 0f)
                    s.box(at, V(.24f, .24f, .24f), lerp(accent, Color.White, .25f), 2f)
                }
            }
        }
        // tanaman di sudut
        listOf(-4.6f, 4.6f).forEach { x ->
            s.box(V(x, .3f, -4f), V(.5f, .6f, .5f), Color(0xFFB9704A))
            s.ball(V(x, .95f + sin(t + x) * .03f, -4f), .48f, Color(0xFF3E9B63))
        }
        s.flush()
        workers.forEachIndexed { i, w -> s.label(spots[i] + V(0f, 2.65f, 0f), w.name, Color.White, lerp(w.color, Color.Black, .15f)) }
    }
}
