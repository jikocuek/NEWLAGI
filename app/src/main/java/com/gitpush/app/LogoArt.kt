package com.gitpush.app

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

// =====================================================================
//  Gambar murni logo Kodex + adegan splash. Semuanya fungsi dari waktu (detik),
//  jadi tidak ada antrean animasi / delay yang bisa membuat jeda.
// =====================================================================

private val TileColors = listOf(Color(0xFF1A8A72), Color(0xFF0B443C), Color(0xFF05181B))
private val Lime = Color(0xFFC8F56A)
private val Mint = Color(0xFF5EF0C8)
private val Night = Color(0xFF031013)
private val Hole = Color(0xFF0A302C)
private val Tau = (2 * PI).toFloat()

internal const val SPLASH_MIN = 2.55f     // intro selesai (detik)
internal const val SPLASH_MAX = 7f        // batas tunggu bila jaringan lambat
internal const val SPLASH_EXIT = .8f      // lama transisi ke aplikasi

// ---------- easing ----------
internal fun seg(t: Float, a: Float, b: Float) = ((t - a) / (b - a)).coerceIn(0f, 1f)
internal fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t
internal fun outCubic(x: Float) = 1f - (1f - x) * (1f - x) * (1f - x)
internal fun inCubic(x: Float) = x * x * x
internal fun inOut(x: Float) = if (x < .5f) 4f * x * x * x else 1f - (-2f * x + 2f) * (-2f * x + 2f) * (-2f * x + 2f) / 2f
internal fun backOut(x: Float): Float { val y = x - 1f; return 1f + 2.7f * y * y * y + 1.7f * y * y }
/** Pegas teredam; x = detik sejak mulai. */
internal fun springAt(x: Float) = if (x <= 0f) 0f else 1f - exp(-7f * x) * cos(11f * x)
private fun rnd(i: Int, salt: Float): Float { val v = sin(i * 12.9898f + salt) * 43758.547f; return v - kotlin.math.floor(v) }

// ---------- teks splash ----------
internal fun letterIn(t: Float, i: Int) = seg(t, 1.55f + i * .07f, 2.1f + i * .07f)
internal fun tagIn(t: Float) = outCubic(seg(t, 1.95f, 2.55f))
internal fun textOut(exit: Float) = 1f - seg(exit, 0f, .22f)
/** Opasitas lapisan logo saat keluar (diterapkan ke seluruh lapisan supaya tidak muncul garis ganda). */
internal fun logoOut(exit: Float) = 1f - inOut(seg(exit, .05f, .6f))

// =====================================================================
//  Tanda "K": batang (branch utama), lengan panah (push), kaki (branch baru).
//  Koordinat 108x108, pusat di (54,54).
// =====================================================================

internal fun DrawScope.drawMark(
    k: Float, ox: Float, oy: Float,
    stem: Float = 1f, arm: Float = 1f, leg: Float = 1f, head: Float = 1f,
    n1: Float = 1f, n2: Float = 1f, weight: Float = 1f, alpha: Float = 1f
) {
    if (alpha <= 0f) return
    fun o(x: Float, y: Float) = Offset(ox + x * k, oy + y * k)
    val stemBrush = Brush.linearGradient(listOf(Color.White, Color(0xFF9FEBD5)), o(40f, 28f), o(40f, 80f))
    val armBrush = Brush.linearGradient(listOf(Color(0xFF86DD63), Color(0xFFF0FFA0)), o(42f, 59f), o(73f, 29f))
    val legBrush = Brush.linearGradient(listOf(Color(0xFF1FA98C), Color(0xFF86FADB)), o(51f, 51f), o(68f, 71f))
    val w = 10f * k * weight

    fun beam(x1: Float, y1: Float, x2: Float, y2: Float, p: Float, brush: Brush, glow: Color) {
        if (p <= 0f) return
        val a = o(x1, y1); val b = o(mix(x1, x2, p), mix(y1, y2, p))
        val thin = 1f - weight
        if (thin > 0f) {
            drawLine(glow.copy(alpha = .16f * thin * alpha), a, b, 11f * k, StrokeCap.Round)
            drawLine(glow.copy(alpha = .30f * thin * alpha), a, b, 5f * k, StrokeCap.Round)
        }
        drawLine(brush, a, b, w, StrokeCap.Round, alpha = alpha)
    }

    // kaki (paling bawah)
    beam(51f, 51f, 68f, 71f, leg, legBrush, Mint)
    // bayangan lipatan tempat kaki keluar dari bawah lengan
    if (leg > .4f && weight > .5f) {
        val s = seg(weight, .5f, 1f) * alpha
        drawLine(
            Brush.linearGradient(listOf(Color.Black.copy(alpha = .45f), Color.Transparent), o(51f, 51f), o(59f, 60.4f)),
            o(52f, 52.2f), o(58f, 59.2f), w, StrokeCap.Butt, alpha = s
        )
    }
    beam(40f, 73f, 40f, 33f, stem, stemBrush, Color.White)
    beam(42f, 59f, 66f, 36f, arm, armBrush, Lime)

    // kepala panah: muncul dengan sedikit pantulan
    if (head > 0f) {
        fun h(x: Float, y: Float) = o(64f + (x - 64f) * head, 38f + (y - 38f) * head)
        val tri = Path().apply {
            val a = h(72f, 30f); val b = h(56f, 30f); val c = h(72f, 46f)
            moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close()
        }
        drawPath(tri, armBrush, alpha = alpha)
        drawPath(tri, armBrush, alpha = alpha, style = Stroke(5f * k * head.coerceAtMost(1f), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    // node commit
    fun node(x: Float, y: Float, s: Float, c: Color) {
        if (s <= 0f) return
        drawCircle(c.copy(alpha = alpha), 7.2f * k * s, o(x, y))
        drawCircle(Hole.copy(alpha = alpha), 3f * k * s, o(x, y))
    }
    node(40f, 73f, n1, Color(0xFFC4F6E7))
    node(68f, 71f, n2, Color(0xFF86FADB))
}

/** Ubin ikon (squircle) berpusat di c. */
internal fun DrawScope.drawTile(c: Offset, side: Float, corner: Float, alpha: Float = 1f) {
    if (alpha <= 0f || side <= 1f) return
    val tl = Offset(c.x - side / 2, c.y - side / 2)
    val br = Offset(c.x + side / 2, c.y + side / 2)
    val sz = Size(side, side); val cr = CornerRadius(side * corner)
    drawRoundRect(Brush.linearGradient(TileColors, tl, br), tl, sz, cr, alpha = alpha)
    drawRoundRect(
        Brush.radialGradient(listOf(Color.White.copy(alpha = .24f), Color.Transparent), Offset(tl.x + side * .22f, tl.y), side * .95f),
        tl, sz, cr, alpha = alpha
    )
    drawRoundRect(
        Brush.linearGradient(listOf(Color.White.copy(alpha = .55f), Color.White.copy(alpha = .04f), Lime.copy(alpha = .45f)), tl, br),
        tl, sz, cr, alpha = alpha, style = Stroke(side * .011f)
    )
}

/** Sapuan kilau di dalam ubin; q 0..1. */
internal fun DrawScope.drawShine(c: Offset, side: Float, corner: Float, q: Float, alpha: Float = 1f) {
    if (q <= 0f || q >= 1f || alpha <= 0f) return
    val l = c.x - side / 2; val top = c.y - side / 2
    val clip = Path().apply { addRoundRect(RoundRect(l, top, l + side, top + side, CornerRadius(side * corner))) }
    clipPath(clip) {
        val x = l + mix(-.6f, 1.6f, q) * side
        drawRect(
            Brush.linearGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = .34f), Color.Transparent),
                Offset(x - side * .24f, top), Offset(x + side * .24f, top + side * .48f)
            ),
            Offset(l, top), Size(side, side), alpha = alpha
        )
    }
}

private fun DrawScope.glowAt(p: Offset, r: Float, c: Color, a: Float) {
    if (a <= 0f || r <= 0f) return
    drawCircle(Brush.radialGradient(listOf(c.copy(alpha = a.coerceAtMost(1f)), Color.Transparent), p, r), r, p)
}

/** Orbit miring dengan komet; front = setengah lingkaran di depan ubin. */
private fun DrawScope.drawOrbit(c: Offset, r: Float, a: Float, phase: Float, color: Color, d: Float, front: Boolean) {
    if (a <= 0f) return
    val tilt = -.32f
    fun at(th: Float): Offset {
        val x = cos(th) * r; val y = sin(th) * r * .34f
        return Offset(c.x + x * cos(tilt) - y * sin(tilt), c.y + x * sin(tilt) + y * cos(tilt))
    }
    val from = if (front) 0f else Tau / 2
    repeat(36) { i ->
        val t0 = from + i * Tau / 72; val t1 = from + (i + 1) * Tau / 72
        drawLine(color.copy(alpha = (if (front) .20f else .10f) * a), at(t0), at(t1), 1f * d)
    }
    // ekor komet
    repeat(18) { i ->
        val th = phase - i * .055f
        if ((sin(th) >= 0f) == front) {
            val f = 1f - i / 18f
            drawCircle(color.copy(alpha = f * f * a), (.6f + 2.6f * f) * d, at(th))
        }
    }
    if ((sin(phase) >= 0f) == front) glowAt(at(phase), 12f * d, color, .7f * a)
}

// =====================================================================
//  Adegan splash. t = detik sejak mulai, exit = 0..1, d = px per dp.
// =====================================================================

internal fun splashCenter(w: Float, h: Float, d: Float) = Offset(w / 2f, h / 2f - 40f * d)

/** Lapisan latar: partikel dan iris pembuka. */
internal fun DrawScope.drawSplashBackdrop(t: Float, exit: Float, d: Float) {
    val w = size.width; val h = size.height
    val c0 = splashCenter(w, h, d)
    val far = sqrt(w * w + h * h)

    // ---- latar ----
    drawRect(Night)
    val amb = outCubic(seg(t, 0f, 1.3f))
    glowAt(c0, far * .55f, Color(0xFF12554A), .75f * amb)
    glowAt(Offset(w * (.22f + .08f * sin(t * .7f)), h * (.24f + .04f * cos(t * .9f))), w * .75f, Mint, .10f * amb)
    glowAt(Offset(w * (.80f + .07f * cos(t * .6f)), h * (.76f + .04f * sin(t * .8f))), w * .80f, Lime, .08f * amb)
    // debu cahaya yang terus melayang
    repeat(36) { i ->
        val y = ((rnd(i, 2f) - t * (.012f + .025f * rnd(i, 3f))) % 1f + 1f) % 1f
        val tw = .5f + .5f * sin(t * (1.5f + 2f * rnd(i, 4f)) + i)
        drawCircle(Mint.copy(alpha = .34f * tw * amb), (.5f + 1.1f * rnd(i, 5f)) * d, Offset(rnd(i, 1f) * w, y * h))
    }
    // partikel data tersedot ke pusat
    repeat(72) { i ->
        val start = .42f * rnd(i, 6f)
        val q = seg(t, start, start + .85f + .2f * rnd(i, 7f))
        if (q > 0f && q < 1f) {
            val r0 = far * (.28f + .30f * rnd(i, 8f))
            fun at(v: Float): Offset {
                val rr = r0 * (1f - inCubic(v) * .97f)
                val th = i * 2.39996f + v * v * 2.2f
                return c0 + Offset(cos(th) * rr, sin(th) * rr)
            }
            val col = if (i % 3 == 0) Lime else Mint
            val al = seg(q, 0f, .25f) * (1f - seg(q, .82f, 1f))
            drawLine(col.copy(alpha = .55f * al), at((q - .09f).coerceAtLeast(0f)), at(q), 1.4f * d, StrokeCap.Round)
            drawCircle(col.copy(alpha = al), 1.5f * d, at(q))
        }
    }
    // inti energi sebelum ubin lahir
    glowAt(c0, (30f + 90f * inCubic(seg(t, 0f, 1.35f))) * d, Mint, .45f * seg(t, .1f, 1.2f) * (1f - seg(t, 1.45f, 1.9f)))

    // ---- iris lembut + larut: aplikasi muncul di belakang logo tanpa kilatan ----
    if (exit > 0f) {
        val r = far * inOut(seg(exit, .1f, 1f))
        val soft = far * .45f
        drawCircle(
            Brush.radialGradient(0f to Color.Black, r / (r + soft) to Color.Black.copy(alpha = seg(exit, .1f, .5f)), 1f to Color.Transparent, center = c0, radius = r + soft),
            r + soft, c0, blendMode = BlendMode.DstOut
        )
        drawRect(Color.Black.copy(alpha = inOut(seg(exit, .15f, .95f))), blendMode = BlendMode.DstOut)
    }
}

/** Lapisan logo: ubin, tanda K, orbit, dan gelombang kejut. */
internal fun DrawScope.drawSplashLogo(t: Float, exit: Float, d: Float) {
    val c0 = splashCenter(size.width, size.height, d)
    val c = Offset(c0.x, c0.y + sin(t * 2.1f) * 3f * d * seg(t, 1.9f, 2.6f))
    val gone = seg(exit, 0f, .3f)

    // ---- logo ----
    val push = mix(.90f, 1f, outCubic(seg(t, 0f, 2.6f))) + .005f * t      // kamera terus mendekat
    val zoom = push * (1f + 1.8f * inOut(seg(exit, 0f, .7f)))
    val alive = 1f
    if (logoOut(exit) <= 0f) return
    val side = 136f * d * zoom
    val form = springAt(t - 1.22f)
    val tileA = seg(t, 1.22f, 1.40f) * alive
    val tileSide = side * (.30f + .70f * form)
    val corner = mix(.5f, .28f, outCubic(seg(t, 1.28f, 1.75f)))
    val orbitA = outCubic(seg(t, 1.7f, 2.4f)) * (1f - gone)

    glowAt(c, side * 1.25f, Lime, (.17f + .04f * sin(t * 2.6f)) * tileA)
    drawOrbit(c, side * .86f, orbitA, t * 2.3f, Lime, d, front = false)
    drawOrbit(c, side * 1.04f, orbitA, -t * 1.7f + 2.4f, Mint, d, front = false)
    drawTile(c, tileSide, corner, tileA)

    val k = side / 72f * mix(1.24f, 1f, inOut(seg(t, 1.10f, 1.70f)))
    val ox = c.x - 54f * k; val oy = c.y - 54f * k
    val pStem = inOut(seg(t, .42f, 1.05f))
    val pArm = inOut(seg(t, .62f, 1.22f))
    val pLeg = inOut(seg(t, .76f, 1.34f))
    drawMark(
        k, ox, oy, pStem, pArm, pLeg,
        head = backOut(seg(t, 1.12f, 1.55f)),
        n1 = backOut(seg(t, .30f, .68f)), n2 = backOut(seg(t, 1.26f, 1.68f)),
        weight = mix(.14f, 1f, inOut(seg(t, .92f, 1.55f))), alpha = alive
    )
    // ujung cahaya yang "menulis" logo
    fun comet(x1: Float, y1: Float, x2: Float, y2: Float, p: Float, col: Color) {
        if (p <= 0f || p >= 1f) return
        val at = Offset(ox + mix(x1, x2, p) * k, oy + mix(y1, y2, p) * k)
        val a = sin(p * PI.toFloat())
        glowAt(at, 20f * d, col, .85f * a)
        drawCircle(Color.White.copy(alpha = a), 2.6f * d, at)
    }
    comet(40f, 73f, 40f, 33f, pStem, Mint)
    comet(42f, 59f, 66f, 36f, pArm, Lime)
    comet(51f, 51f, 68f, 71f, pLeg, Mint)

    // kilau berulang halus
    if (t > 1.75f) drawShine(c, tileSide, corner, ((t - 1.75f) % 2.2f) / .8f, tileA)
    drawOrbit(c, side * .86f, orbitA, t * 2.3f, Lime, d, front = true)
    drawOrbit(c, side * 1.04f, orbitA, -t * 1.7f + 2.4f, Mint, d, front = true)

    // ---- ledakan saat ubin terbentuk ----
    val fx = (t - 1.45f) / .12f
    glowAt(c, side * 1.3f, Color.White, .34f * exp(-fx * fx) * alive)
    fun wave(a: Float, dur: Float, grow: Float, col: Color) {
        val q = seg(t, a, a + dur)
        if (q > 0f && q < 1f) drawCircle(col.copy(alpha = .65f * (1f - q) * alive), side * (.45f + grow * outCubic(q)), c, style = Stroke((.6f + 3.4f * (1f - q)) * d))
    }
    wave(1.38f, .9f, 1.7f, Lime)
    wave(1.52f, 1.05f, 2.4f, Mint)
    repeat(40) { i ->
        val q = seg(t, 1.38f, 1.95f + .45f * rnd(i, 9f))
        if (q > 0f && q < 1f) {
            val th = i * 2.39996f
            val reach = side * (.55f + (.45f + .9f * rnd(i, 10f)) * outCubic(q))
            val tail = reach - side * .16f * (1f - q)
            val dir = Offset(cos(th), sin(th))
            drawLine((if (i % 2 == 0) Lime else Color.White).copy(alpha = (1f - q) * alive), c + dir * tail, c + dir * reach, 1.8f * d * (1f - q * .5f), StrokeCap.Round)
        }
    }
}

// =====================================================================
//  Pemuat kecil: putaran mulus tanpa awal/akhir. v = 0..1 berulang.
// =====================================================================

internal fun DrawScope.drawLoaderScene(v: Float) {
    val s = size.minDimension
    val c = center
    val side = s * (.72f + .025f * sin(v * Tau))
    drawTile(c, side, .28f)
    val k = side / 72f
    val ox = c.x - 54f * k; val oy = c.y - 54f * k
    drawMark(k, ox, oy)
    // denyut cahaya mengalir di sepanjang logo
    fun flow(x1: Float, y1: Float, x2: Float, y2: Float, lag: Float) {
        val p = ((v - lag) % 1f + 1f) % 1f
        val head = seg(p, 0f, .55f); val tail = seg(p, .2f, .75f)
        if (head - tail > .001f) drawLine(
            Color.White.copy(alpha = .85f * sin(seg(p, 0f, .75f) * PI.toFloat())),
            Offset(ox + mix(x1, x2, tail) * k, oy + mix(y1, y2, tail) * k),
            Offset(ox + mix(x1, x2, head) * k, oy + mix(y1, y2, head) * k), 3.6f * k, StrokeCap.Round
        )
    }
    flow(40f, 73f, 40f, 33f, 0f)
    flow(42f, 59f, 69f, 33f, .2f)
    flow(51f, 51f, 68f, 71f, .35f)
    // busur berputar mengelilingi ubin
    val r = s * .49f
    repeat(20) { i ->
        val th = v * Tau - i * .085f
        val f = 1f - i / 20f
        drawCircle(Lime.copy(alpha = f * f), s * (.006f + .018f * f), c + Offset(cos(th) * r, sin(th) * r))
    }
}
