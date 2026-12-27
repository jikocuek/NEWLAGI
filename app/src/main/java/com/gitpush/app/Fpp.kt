package com.gitpush.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.*

class Msg(val time: String, val text: String)

private class Vx(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vx) = Vx(x + o.x, y + o.y, z + o.z)
}
private class Face(val depth: Float, val path: Path, val color: Color)

/** Renderer FPP: kamera bebas, poligon dipotong di bidang dekat agar aman saat didekati. */
private class Cam(val d: DrawScope, val x: Float, val z: Float, val yaw: Float, val pitch: Float) {
    private val eye = 1.75f
    private val near = .2f
    private val f = d.size.width * .82f
    private val batch = ArrayList<Face>()

    fun cam(p: Vx): Vx {
        val dx = p.x - x; val dy = p.y - eye; val dz = p.z - z
        val cx = dx * cos(yaw) + dz * sin(yaw)
        val cz = dx * sin(yaw) - dz * cos(yaw)
        return Vx(cx, dy * cos(pitch) - cz * sin(pitch), dy * sin(pitch) + cz * cos(pitch))
    }
    fun screen(c: Vx) = Offset(d.size.width / 2 + c.x * f / c.z, d.size.height * .46f - c.y * f / c.z)
    fun visible(c: Vx) = c.z > near

    private fun poly(pts: List<Vx>, col: Color) {
        val v = pts.map { cam(it) }
        val out = ArrayList<Vx>(6)
        for (i in v.indices) {
            val a = v[i]; val b = v[(i + 1) % v.size]
            if (a.z > near) out.add(a)
            if ((a.z > near) != (b.z > near)) {
                val t = (near - a.z) / (b.z - a.z)
                out.add(Vx(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, near))
            }
        }
        if (out.size < 3) return
        val path = Path()
        out.forEachIndexed { i, c -> val s = screen(c); if (i == 0) path.moveTo(s.x, s.y) else path.lineTo(s.x, s.y) }
        path.close()
        val depth = v.sumOf { sqrt(it.x * it.x + it.y * it.y + it.z * it.z).toDouble() }.toFloat() / v.size
        batch.add(Face(depth, path, col))
    }

    fun box(cx: Float, cy: Float, cz: Float, w: Float, h: Float, dp: Float, col: Color) {
        val x0 = cx - w / 2; val x1 = cx + w / 2; val y0 = cy - h / 2; val y1 = cy + h / 2; val z0 = cz - dp / 2; val z1 = cz + dp / 2
        fun shade(k: Float) = lerp(Color.Black, col, k)
        if (eye > y1) poly(listOf(Vx(x0, y1, z0), Vx(x1, y1, z0), Vx(x1, y1, z1), Vx(x0, y1, z1)), shade(1f))
        if (z > z1) poly(listOf(Vx(x0, y0, z1), Vx(x1, y0, z1), Vx(x1, y1, z1), Vx(x0, y1, z1)), shade(.86f))
        if (z < z0) poly(listOf(Vx(x0, y0, z0), Vx(x1, y0, z0), Vx(x1, y1, z0), Vx(x0, y1, z0)), shade(.64f))
        if (x > x1) poly(listOf(Vx(x1, y0, z0), Vx(x1, y0, z1), Vx(x1, y1, z1), Vx(x1, y1, z0)), shade(.74f))
        if (x < x0) poly(listOf(Vx(x0, y0, z0), Vx(x0, y0, z1), Vx(x0, y1, z1), Vx(x0, y1, z0)), shade(.7f))
    }
    /** Bidang datar (lantai, karpet, plafon). */
    fun flat(x0: Float, z0: Float, x1: Float, z1: Float, y: Float, col: Color) =
        poly(listOf(Vx(x0, y, z0), Vx(x1, y, z0), Vx(x1, y, z1), Vx(x0, y, z1)), col)

    fun flush() { batch.sortByDescending { it.depth }; batch.forEach { d.drawPath(it.path, it.color) }; batch.clear() }
}

private val staffSpots = listOf(-4f to -4f, 4f to -4f, -4f to 2f, 4f to 2f)

/** Orang: kaki, badan, kepala, rambut, wajah menghadap +z. */
private fun Cam.person(px: Float, pz: Float, shirt: Color, sit: Boolean, work: Boolean, happy: Boolean, t: Float, seed: Int) {
    val skin = Color(0xFFEFC29B); val hair = listOf(0xFF2B211C, 0xFF4A3020, 0xFF17171C, 0xFF6B4428)[seed % 4]
    val bob = if (work) sin(t * 8 + seed) * .03f else sin(t * 2 + seed) * .012f
    val base = if (sit) .55f else .8f
    val swing = if (sit) 0f else sin(t * 6) * .16f
    listOf(-1f, 1f).forEach { s -> box(px + s * .16f, base / 2, pz + s * swing, .2f, base, .22f, Color(0xFF343A4E)) }
    box(px, base + .42f + bob, pz, .66f, .82f, .38f, shirt)
    val hy = base + 1.1f + bob
    box(px, hy, pz, .48f, .48f, .44f, skin)
    box(px, hy + .27f, pz - .03f, .54f, .16f, .52f, Color(hair))
    box(px, hy + .02f, pz - .24f, .54f, .46f, .08f, Color(hair))
    listOf(-.11f, .11f).forEach { box(px + it, hy + .03f, pz + .23f, .07f, if (sin(t * 2.3f + seed) > .97f) .015f else .08f, .02f, Color(0xFF17171C)) }
    listOf(-1f, 1f).forEachIndexed { k, s ->
        val tap = if (work) sin(t * 14 + k * PI.toFloat()) * .07f else 0f
        if (happy) box(px + s * .43f, base + .9f + bob, pz, .15f, .62f, .17f, shirt)
        else {
            box(px + s * .43f, base + .5f + bob, pz + .1f, .15f, .5f, .17f, shirt)
            box(px + s * .38f, base + .32f + tap, pz + .36f, .14f, .13f, .42f, skin)
        }
    }
}

/** Meja kerja lengkap; layar menghadap karyawan, lampu belakang menunjukkan status. */
private fun Cam.desk(px: Float, pz: Float, status: Color, work: Boolean, t: Float) {
    val wood = Color(0xFFC99A6B)
    box(px, .92f, pz + .85f, 2.3f, .12f, 1f, wood)
    listOf(-1.05f, 1.05f).forEach { box(px + it, .43f, pz + .85f, .1f, .86f, .9f, Color(0xFF6E5238)) }
    box(px + .72f, 1.38f, pz + 1.05f, .76f, .56f, .07f, Color(0xFF1A1D26))
    box(px + .72f, 1.04f, pz + 1.05f, .1f, .16f, .08f, Color(0xFF1A1D26))
    val lit = if (work) lerp(status, Color.White, .3f + .3f * sin(t * 9)) else status
    box(px + .72f, 1.38f, pz + 1.095f, .5f, .3f, .01f, lit)
    box(px, 1.0f, pz + .6f, .7f, .04f, .26f, Color(0xFF3A3F4E))
    box(px - .8f, 1.08f, pz + .9f, .14f, .2f, .14f, Color(0xFFEDEDED))
    box(px, .6f, pz - .45f, .7f, 1.1f, .12f, Color(0xFF2A2F3D))
}

/** Kantor FPP layar penuh. Joystick untuk jalan, geser layar untuk melihat, ketuk karyawan untuk chat. */
@Composable
fun FppOffice(workers: List<Worker>, chats: Map<String, List<Msg>>, close: () -> Unit) {
    Dialog(close, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        var px by remember { mutableFloatStateOf(0f) }
        var pz by remember { mutableFloatStateOf(6.2f) }
        var yaw by remember { mutableFloatStateOf(0f) }
        var pitch by remember { mutableFloatStateOf(-.08f) }
        var stick by remember { mutableStateOf(Offset.Zero) }
        var t by remember { mutableFloatStateOf(0f) }
        var open by remember { mutableStateOf<String?>(null) }
        val heads = remember { HashMap<String, Offset>() }
        val accent = P.accent
        val staff = workers + listOf(Worker("Maya", Color(0xFFE5678F), false, false), Worker("Andi", Color(0xFF45B7A8), false, false))

        LaunchedEffect(Unit) {
            var last = 0L
            while (true) withFrameNanos { now ->
                val dt = if (last == 0L) 0f else ((now - last) / 1e9f).coerceAtMost(.05f)
                last = now; t += dt
                if (stick != Offset.Zero) {
                    val fwd = -stick.y; val side = stick.x
                    val nx = (px + (sin(yaw) * fwd + cos(yaw) * side) * 3.6f * dt).coerceIn(-7.3f, 7.3f)
                    val nz = (pz + (-cos(yaw) * fwd + sin(yaw) * side) * 3.6f * dt).coerceIn(-6.8f, 7.3f)
                    // tabrakan dengan meja
                    fun free(x: Float, z: Float) = staffSpots.none { abs(x - it.first) < 1.45f && z > it.second - .9f && z < it.second + 1.65f }
                    if (free(nx, pz)) px = nx
                    if (free(px, nz)) pz = nz
                }
            }
        }

        Box(Modifier.fillMaxSize().background(Color(0xFF0E1118))) {
            Canvas(Modifier.fillMaxSize()
                .pointerInput(Unit) { detectDragGestures { c, a -> c.consume(); yaw += a.x / 320f; pitch = (pitch - a.y / 700f).coerceIn(-.5f, .4f) } }
                .pointerInput(Unit) { detectTapGestures { at ->
                    open = heads.entries.minByOrNull { (it.value - at).getDistance() }?.takeIf { (it.value - at).getDistance() < 70.dp.toPx() }?.key
                } }) {
                drawRect(Color(0xFF1B2130))
                val c = Cam(this, px, pz, yaw, pitch)
                val wall = lerp(Color(0xFFE9E6DF), accent, .14f)
                // cangkang ruangan digambar berlapis: lantai, karpet, dinding, hiasan
                for (i in -4..3) for (j in -4..3) c.flat(i * 2f, j * 2f, i * 2f + 2f, j * 2f + 2f, 0f, if ((i + j) % 2 == 0) Color(0xFF8C6E54) else Color(0xFF836649))
                c.flush()
                staffSpots.forEach { c.flat(it.first - 1.7f, it.second - 1f, it.first + 1.7f, it.second + 1.9f, .01f, lerp(accent, Color.Black, .25f)) }
                c.flush()
                for (i in -4..3) {
                    val x = i * 2f
                    c.box(x + 1f, 1.8f, -8.1f, 2f, 3.6f, .2f, wall)
                    c.box(x + 1f, 1.8f, 8.1f, 2f, 3.6f, .2f, wall)
                    c.box(-8.1f, 1.8f, x + 1f, .2f, 3.6f, 2f, lerp(wall, Color.Black, .06f))
                    c.box(8.1f, 1.8f, x + 1f, .2f, 3.6f, 2f, lerp(wall, Color.Black, .06f))
                }
                c.flush()
                // jendela dengan gedung kota, papan tulis
                listOf(-5f, 0f, 5f).forEachIndexed { n, x ->
                    c.box(x, 2.1f, -7.96f, 3.2f, 1.9f, .04f, Color(0xFF9CCBF0)); c.flush()
                    for (k in 0..4) { val h = .4f + ((k * 7 + n * 3) % 5) * .22f; c.box(x - 1.2f + k * .6f, 1.15f + h / 2, -7.9f, .45f, h, .02f, Color(0xFF52688A)) }
                    c.flush()
                }
                c.box(-7.96f, 2f, 0f, .04f, 1.8f, 3.4f, Color(0xFFF8F8F8)); c.flush()
                for (k in 0..5) { val h = .25f + (k % 3) * .25f + k * .08f; c.box(-7.9f, 1.3f + h / 2, -1.2f + k * .48f, .02f, h, .28f, accent) }
                c.flush()
                for (i in -1..1) for (j in -1..1) c.flat(i * 4.5f - .9f, j * 4.5f - .25f, i * 4.5f + .9f, j * 4.5f + .25f, 3.55f, Color(0xFFFFF6D8))
                c.flush()

                // benda dan orang, digambar per kelompok dari yang terjauh
                val objs = ArrayList<Pair<Float, () -> Unit>>()
                fun add(x: Float, z: Float, draw: () -> Unit) { objs.add(Pair(hypot(x - px, z - pz), draw)) }
                val tags = ArrayList<Triple<Worker, Vx, Boolean>>()
                workers.forEachIndexed { i, w ->
                    val (x, z) = staffSpots[i]
                    val col = if (w.work) accent else if (w.done) Color(0xFF35C27A) else Color(0xFF59627A)
                    add(x, z + .4f) {
                        // urutan meja/orang mengikuti posisi kamera
                        if (pz > z + .5f) { c.person(x, z, w.color, true, w.work, w.done, t, i); c.flush(); c.desk(x, z, col, w.work, t) }
                        else { c.desk(x, z, col, w.work, t); c.flush(); c.person(x, z, w.color, true, w.work, w.done, t, i) }
                    }
                    tags.add(Triple(w, Vx(x, 2.35f, z), w.work))
                }
                // Maya berkeliling, Andi di pojok kopi
                val mx = sin(t * .35f) * 5.2f; val mz = -1f + cos(t * .7f) * .5f
                add(mx, mz) { c.person(mx, mz, staff[4].color, false, false, false, t, 5) }
                tags.add(Triple(staff[4], Vx(mx, 2.6f, mz), false))
                add(6.4f, -6.4f) { c.box(6.4f, .55f, -7.2f, 2.2f, 1.1f, .9f, Color(0xFF5B4636)); c.box(6.8f, 1.45f, -7.2f, .6f, .7f, .6f, Color(0xFF22252E)); c.box(6.8f, 1.5f, -6.88f, .12f, .12f, .03f, Color(0xFFFF5A4D)) }
                add(5.6f, -5.9f) { c.person(5.6f, -5.9f, staff[5].color, false, false, false, 0f, 6) }
                tags.add(Triple(staff[5], Vx(5.6f, 2.6f, -5.9f), false))
                // rak server, sofa, tanaman
                add(-7f, -6.8f) {
                    c.box(-7f, 1.3f, -7.2f, 1.2f, 2.6f, .9f, Color(0xFF20242F))
                    for (k in 0..6) c.box(-7f, .5f + k * .3f, -6.72f, .8f, .08f, .02f, if (sin(t * 5 + k * 2) > 0f) Color(0xFF4DFFA6) else Color(0xFF2C5C48))
                }
                add(0f, 7f) { c.box(0f, .35f, 7.3f, 3.2f, .5f, 1f, lerp(accent, Color.Black, .2f)); c.box(0f, .9f, 7.75f, 3.2f, .7f, .25f, lerp(accent, Color.Black, .3f)) }
                listOf(-7.2f to 7.2f, 7.2f to 7.2f, 0f to -7.3f, 7.3f to 0f).forEach { (x, z) ->
                    add(x, z) {
                        c.box(x, .35f, z, .6f, .7f, .6f, Color(0xFFB9704A))
                        c.box(x, 1.05f, z, .9f, .7f, .9f, Color(0xFF3E9B63)); c.box(x, 1.55f, z, .55f, .45f, .55f, Color(0xFF52B578))
                    }
                }
                objs.sortByDescending { it.first }
                objs.forEach { it.second(); c.flush() }

                // nama dan gelembung chat di atas kepala
                heads.clear()
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { textAlign = android.graphics.Paint.Align.CENTER }
                val cv = drawContext.canvas.nativeCanvas
                fun pill(text: String, at: Offset, size: Float, bg: Color, fg: Color) {
                    paint.textSize = size * density; paint.isFakeBoldText = true
                    val half = paint.measureText(text) / 2 + 9f * density
                    paint.color = bg.toArgb()
                    cv.drawRoundRect(at.x - half, at.y - (size + 5f) * density, at.x + half, at.y + 7f * density, 14f * density, 14f * density, paint)
                    paint.color = fg.toArgb(); cv.drawText(text, at.x, at.y, paint)
                }
                tags.map { it to c.cam(it.second) }.filter { c.visible(it.second) }.sortedByDescending { it.second.z }.forEach { (tag, v) ->
                    val at = c.screen(v); val name = tag.first.name
                    heads[name] = at + Offset(0f, 30.dp.toPx())
                    pill(name + if (tag.third) " •" else "", at, 13f, lerp(tag.first.color, Color.Black, .2f), Color.White)
                    val msg = chats[name]?.lastOrNull()?.text
                    if (msg != null && v.z < 7f) pill(if (msg.length > 34) msg.take(33) + "…" else msg, at - Offset(0f, 30.dp.toPx()), 12f, Color.White, Color(0xFF14161D))
                }
            }

            // atas: keluar
            Box(Modifier.align(Alignment.TopStart).statusBarsPadding().padding(16.dp).pressable(onClick = close).clip(CircleShape)
                .background(Color.Black.copy(.55f)).padding(horizontal = 18.dp, vertical = 10.dp)) { T("Keluar", 14, FontWeight.Bold, Color.White) }

            // joystick
            if (open == null) Box(Modifier.align(Alignment.BottomStart).navigationBarsPadding().padding(start = 22.dp, bottom = 90.dp).size(130.dp)
                .clip(CircleShape).background(Color.Black.copy(.38f)).border(1.5.dp, Color.White.copy(.3f), CircleShape)
                .pointerInput(Unit) {
                    fun dir(p: Offset): Offset {
                        val v = (p - Offset(size.width / 2f, size.height / 2f)) / (size.width / 2.6f)
                        val l = v.getDistance(); return if (l > 1f) v / l else v
                    }
                    detectDragGestures(onDragStart = { stick = dir(it) }, onDragEnd = { stick = Offset.Zero }, onDragCancel = { stick = Offset.Zero }) { ch, _ -> ch.consume(); stick = dir(ch.position) }
                }, contentAlignment = Alignment.Center) {
                Box(Modifier.offset { IntOffset((stick.x * 40.dp.toPx()).toInt(), (stick.y * 40.dp.toPx()).toInt()) }.size(52.dp).clip(CircleShape).background(accent))
            }

            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding()) {
                // panel live chat karyawan terpilih
                open?.let { name ->
                    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp).clip(RoundedCornerShape(rad(26))).background(if (Cfg.style == 1) P.bg.copy(alpha = .94f) else P.card).padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            T("Live chat $name", 16, FontWeight.Bold, modifier = Modifier.weight(1f))
                            ELink("Tutup") { open = null }
                        }
                        val list = chats[name].orEmpty()
                        val scroll = rememberScrollState()
                        LaunchedEffect(name, list.size, scroll.maxValue) { scroll.animateScrollTo(scroll.maxValue) }
                        Column(Modifier.fillMaxWidth().heightIn(max = 230.dp).verticalScroll(scroll)) {
                            if (list.isEmpty()) T("Belum ada pesan.", 13, color = P.mute)
                            list.forEach { m ->
                                Column(Modifier.padding(top = 8.dp).clip(RoundedCornerShape(rad(16))).background(P.accent.copy(.12f)).padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    T(m.text, 14, lh = 19f)
                                    T(m.time, 10, color = P.mute)
                                }
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    staff.forEach { w ->
                        Box(Modifier.pressable(scale = .9f) { open = w.name }.clip(CircleShape)
                            .background(if (open == w.name) w.color else Color.Black.copy(.55f)).padding(horizontal = 16.dp, vertical = 9.dp)) {
                            T(w.name, 13, FontWeight.Bold, Color.White)
                        }
                    }
                }
            }
        }
    }
}
