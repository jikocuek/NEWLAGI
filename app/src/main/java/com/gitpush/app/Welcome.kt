package com.gitpush.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private data class OnboardSlide(val eyebrow: String, val title: String, val desc: String)

private val Slides = listOf(
    OnboardSlide(
        eyebrow = "PUSH v$APP_VER",
        title = "Kirim kode ke GitHub,\nlangsung dari HP.",
        desc = "Upload file, folder, atau arsip ZIP ke repository kamu tanpa terminal dan tanpa laptop."
    ),
    OnboardSlide(
        eyebrow = "AUTO-ZIP & FOLDER",
        title = "ZIP dibuka otomatis,\nstruktur tetap rapi.",
        desc = "Folder proyek dipertahankan apa adanya. Pilih beberapa file sekaligus atau langsung satu folder penuh."
    ),
    OnboardSlide(
        eyebrow = "ATOMIC COMMIT",
        title = "Satu push,\nsatu commit bersih.",
        desc = "Semua perubahan digabung menjadi satu commit sehingga GitHub Actions hanya berjalan sekali."
    ),
    OnboardSlide(
        eyebrow = "DESAIN & KONTROL",
        title = "Tema adaptif &\npembaruan instan.",
        desc = "Pilih gaya Modern, Glass, atau Clay dengan 8 warna aksen. Cek notifikasi rilis langsung di dalam aplikasi."
    )
)

@Composable
fun Welcome(onDone: () -> Unit) {
    val pager = rememberPagerState(pageCount = { Slides.size })
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val loop = if (Cfg.anim) {
        rememberInfiniteTransition(label = "wl").animateFloat(
            0f, 1f, infiniteRepeatable(tween(7200, easing = LinearEasing)), label = "wlv"
        ).value
    } else 0f

    LaunchedEffect(pager.currentPage) {
        if (Cfg.haptic && pager.currentPage > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val isLast = pager.currentPage == Slides.lastIndex

    Box(Modifier.fillMaxSize()) {
        Aurora(Modifier.fillMaxSize())

        // Lapisan dekoratif halus bergerak mengikuti geseran halaman (parallax)
        Canvas(Modifier.fillMaxSize()) {
            val offset = (pager.currentPage + pager.currentPageOffsetFraction) / (Slides.size - 1).toFloat()
            val accent = P.accent
            val second = P.indigo
            repeat(10) { i ->
                val depth = 1 + i % 3
                val px = size.width * (((i * 0.37f) - offset * 0.18f * depth) % 1f + 1f) % size.width
                val py = size.height * (0.14f + ((i * 0.19f + sin(loop * 2f * PI.toFloat() + i) * 0.02f) % 0.72f))
                val r = (1.8f + depth * 1.1f).dp.toPx()
                drawCircle(
                    (if (i % 2 == 0) accent else second).copy(alpha = 0.14f + depth * 0.04f),
                    r, Offset(px, py)
                )
            }
        }

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            // Bar atas: brand mark + tombol Lewati
            Row(
                Modifier.fillMaxWidth().height(44.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(28.dp)
                    Spacer(Modifier.width(8.dp))
                    T("Push", 17, FontWeight.ExtraBold, ls = -0.4f, max = 1)
                }
                AnimatedVisibility(
                    visible = !isLast,
                    enter = fadeIn(tween(200)),
                    exit = fadeOut(tween(180))
                ) {
                    Box(
                        Modifier.clip(CircleShape)
                            .background(P.fill)
                            .pressable(scale = 0.94f, onClick = onDone)
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        T("Lewati", 13, FontWeight.SemiBold, P.mute, max = 1)
                    }
                }
            }

            // Isi halaman dengan parallax halus
            HorizontalPager(
                state = pager,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                beyondViewportPageCount = 1
            ) { page ->
                val pageOffset = ((pager.currentPage - page) + pager.currentPageOffsetFraction).coerceIn(-1f, 1f)
                val absOff = abs(pageOffset)
                val slide = Slides[page]
                Column(
                    Modifier.fillMaxSize().graphicsLayer {
                        val s = 1f - 0.06f * absOff
                        scaleX = s; scaleY = s
                        alpha = 1f - 0.35f * absOff
                    },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Ilustrasi hero dengan kedalaman parallax
                    Box(
                        Modifier.size(236.dp).graphicsLayer {
                            translationX = -pageOffset * 36.dp.toPx()
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        when (page) {
                            0 -> LogoHero(142.dp, showHalo = true)
                            1 -> HeroZipScene(loop, Modifier.fillMaxSize())
                            2 -> HeroCommitScene(loop, Modifier.fillMaxSize())
                            else -> HeroThemeScene(loop, Modifier.fillMaxSize())
                        }
                    }

                    Spacer(Modifier.height(26.dp))

                    // Eyebrow minimal
                    T(
                        slide.eyebrow, 11, FontWeight.Bold, P.accent, ls = 1.6f, max = 1,
                        modifier = Modifier.graphicsLayer { translationX = -pageOffset * 18.dp.toPx() }
                    )

                    Spacer(Modifier.height(10.dp))

                    T(
                        slide.title, 30, FontWeight.ExtraBold, P.ink,
                        ls = -0.8f, lh = 37f, align = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().graphicsLayer {
                            translationX = -pageOffset * 26.dp.toPx()
                        }
                    )

                    Spacer(Modifier.height(12.dp))

                    T(
                        slide.desc, 15, FontWeight.Normal, P.mute,
                        lh = 22f, align = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp).graphicsLayer {
                            translationX = -pageOffset * 40.dp.toPx()
                        }
                    )

                    if (page == 0) {
                        Spacer(Modifier.height(24.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FeatureChip(G.Bolt, "1 Commit")
                            FeatureChip(G.Folder, "Auto-ZIP")
                            FeatureChip(G.Lock, "Terenkripsi")
                        }
                    }
                }
            }

            // Dok bawah: indikator kapsul + tombol aksi utama
            Column(
                Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                PagerDots(pager)
                Box(Modifier.fillMaxWidth()) {
                    GradientButton(
                        text = if (isLast) "Mulai Sekarang" else "Lanjut",
                        glyph = G.Next
                    ) {
                        if (isLast) {
                            onDone()
                        } else {
                            scope.launch {
                                pager.animateScrollToPage(
                                    pager.currentPage + 1,
                                    animationSpec = tween(420, easing = IosEase)
                                )
                            }
                        }
                    }
                }
                AnimatedContent(
                    targetState = isLast,
                    transitionSpec = { (fadeIn(tween(200)) + slideInVertically { it / 2 }) togetherWith (fadeOut(tween(140)) + slideOutVertically { -it / 2 }) },
                    label = "hint"
                ) { last ->
                    T(
                        if (last) "Masuk pakai Personal Access Token GitHub" else "Geser untuk melihat fitur utama",
                        12, FontWeight.Medium, P.mute.copy(0.78f), align = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureChip(g: G, label: String) {
    Row(
        Modifier.clip(CircleShape)
            .background(P.card.copy(alpha = if (P.dark) 0.72f else 0.9f))
            .border(0.8.dp, P.rule, CircleShape)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Glyph(g, P.accent, 14.dp, filled = true)
        Spacer(Modifier.width(6.dp))
        T(label, 12, FontWeight.SemiBold, P.ink, max = 1)
    }
}

/** Ilustrasi Slide 2: arsip ZIP membuka dan mengalirkan berkas ke folder terstruktur. */
@Composable
private fun HeroZipScene(loop: Float, modifier: Modifier) {
    val a = P.accent; val b = P.indigo; val card = P.card; val ink = P.ink; val dark = P.dark
    Canvas(modifier) {
        val s = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        drawCircle(Brush.radialGradient(listOf(a.copy(0.20f), b.copy(0.08f), Color.Transparent), Offset(cx, cy), s * 0.48f), s * 0.48f, Offset(cx, cy))

        // Kartu folder belakang
        val fw = s * 0.62f; val fh = s * 0.40f
        val fx = cx - fw / 2f; val fy = cy + s * 0.01f
        drawRoundRect(
            Brush.linearGradient(listOf(b.copy(0.85f), a.copy(0.75f)), Offset(fx, fy), Offset(fx + fw, fy + fh)),
            Offset(fx, fy - s * 0.055f), Size(fw * 0.40f, s * 0.11f), CornerRadius(s * 0.03f)
        )
        drawRoundRect(
            Brush.linearGradient(listOf(Color(0xFF152530), Color(0xFF0C151D)), Offset(fx, fy), Offset(fx + fw, fy + fh)),
            Offset(fx, fy), Size(fw, fh), CornerRadius(s * 0.06f)
        )
        drawRoundRect(
            a.copy(0.32f), Offset(fx, fy), Size(fw, fh), CornerRadius(s * 0.06f), style = Stroke(1.2.dp.toPx())
        )

        // Tiga berkas meluncur rapi masuk ke dalam folder
        repeat(3) { i ->
            val phase = (loop * 1.4f + i / 3f) % 1f
            val al = when {
                phase < 0.15f -> phase / 0.15f
                phase > 0.78f -> (1f - phase) / 0.22f
                else -> 1f
            }
            val x = cx + (i - 1) * s * 0.18f
            val y = s * 0.08f + phase * s * 0.46f
            val w = s * 0.18f; val h = s * 0.22f
            val fileBg = if (dark) Color(0xFF1A2835) else Color.White
            drawRoundRect(fileBg.copy(al), Offset(x - w / 2f, y), Size(w, h), CornerRadius(s * 0.03f))
            drawRoundRect(a.copy(0.55f * al), Offset(x - w / 2f, y), Size(w, h), CornerRadius(s * 0.03f), style = Stroke(1.dp.toPx()))
            drawRoundRect((if (i == 1) b else a).copy(0.75f * al), Offset(x - w * 0.3f, y + h * 0.30f), Size(w * 0.6f, h * 0.09f), CornerRadius(s * 0.015f))
            drawRoundRect(ink.copy(0.28f * al), Offset(x - w * 0.3f, y + h * 0.52f), Size(w * 0.42f, h * 0.08f), CornerRadius(s * 0.015f))
        }

        // Bibir depan folder kaca
        drawRoundRect(
            Brush.verticalGradient(
                listOf(a.copy(0.92f), b.copy(0.88f)),
                fy + fh * 0.28f, fy + fh
            ),
            Offset(fx, fy + fh * 0.28f), Size(fw, fh * 0.72f), CornerRadius(s * 0.06f)
        )
        drawRoundRect(
            Color.White.copy(0.32f),
            Offset(fx + 1.dp.toPx(), fy + fh * 0.28f + 1.dp.toPx()),
            Size(fw - 2.dp.toPx(), fh * 0.72f - 2.dp.toPx()),
            CornerRadius(s * 0.06f), style = Stroke(1.dp.toPx())
        )
        // Label ZIP mini
        drawRoundRect(Color(0xFF06130E).copy(0.35f), Offset(cx - s * 0.13f, fy + fh * 0.52f), Size(s * 0.26f, s * 0.12f), CornerRadius(s * 0.04f))
        drawRoundRect(Color.White.copy(0.92f), Offset(cx - s * 0.08f, fy + fh * 0.56f), Size(s * 0.16f, s * 0.04f), CornerRadius(s * 0.02f))
    }
}

/** Ilustrasi Slide 3: beberapa jalur perubahan menyatu menjadi satu node commit + centang. */
@Composable
private fun HeroCommitScene(loop: Float, modifier: Modifier) {
    val a = P.accent; val b = P.indigo; val bg = P.bg; val rule = P.rule
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val s = size.minDimension
        val mainY = h * 0.50f
        drawCircle(Brush.radialGradient(listOf(a.copy(0.22f), Color.Transparent), center, s * 0.48f), s * 0.48f, center)

        val lineW = 3.dp.toPx()
        // Garis branch utama
        drawLine(rule, Offset(w * 0.08f, mainY), Offset(w * 0.92f, mainY), lineW, StrokeCap.Round)

        // Tiga jalur cabang yang bergabung ke titik commit tunggal
        val mergeX = w * 0.68f
        val branches = listOf(h * 0.24f, mainY, h * 0.76f)
        branches.forEachIndexed { i, by ->
            val path = Path().apply {
                moveTo(w * 0.14f, by)
                if (i == 1) {
                    lineTo(mergeX, mainY)
                } else {
                    cubicTo(w * 0.42f, by, w * 0.46f, mainY, mergeX, mainY)
                }
            }
            drawPath(
                path,
                Brush.horizontalGradient(listOf(b.copy(0.55f), a.copy(0.85f))),
                style = Stroke(lineW, cap = StrokeCap.Round)
            )
            // Titik file asal
            drawCircle(bg, 8.dp.toPx(), Offset(w * 0.14f, by))
            drawCircle(if (i == 1) a else b, 8.dp.toPx(), Offset(w * 0.14f, by), style = Stroke(2.5.dp.toPx()))

            // Pulsa cahaya melaju menuju titik commit
            val pm = PathMeasure().apply { setPath(path, false) }
            val q = (loop * 1.6f + i * 0.16f) % 1f
            val pos = pm.getPosition(pm.length * outCubic(q))
            drawCircle(a.copy(0.32f * (1f - q * 0.4f)), 9.dp.toPx(), pos)
            drawCircle(Color.White, 3.8.dp.toPx(), pos)
        }

        // Node commit tunggal berdenyut
        val pulse = 0.5f + 0.5f * sin(loop * 2f * PI.toFloat() * 2f)
        val nodeC = Offset(mergeX, mainY)
        drawCircle(a.copy(0.18f + 0.12f * pulse), 28.dp.toPx() + 6.dp.toPx() * pulse, nodeC)
        drawCircle(Brush.linearGradient(listOf(a, b), nodeC - Offset(18.dp.toPx(), 18.dp.toPx()), nodeC + Offset(18.dp.toPx(), 18.dp.toPx())), 20.dp.toPx(), nodeC)
        val u = 7.5.dp.toPx()
        val chk = Color(0xFF06130E)
        drawLine(chk, nodeC + Offset(-u, 0f), nodeC + Offset(-u * 0.2f, u * 0.72f), 3.dp.toPx(), StrokeCap.Round)
        drawLine(chk, nodeC + Offset(-u * 0.2f, u * 0.72f), nodeC + Offset(u * 0.95f, -u * 0.6f), 3.dp.toPx(), StrokeCap.Round)
        // Jalur selesai
        drawLine(a, Offset(mergeX + 22.dp.toPx(), mainY), Offset(w * 0.90f, mainY), lineW, StrokeCap.Round)
    }
}

/** Ilustrasi Slide 4: orbit palet aksen di sekitar kartu pratinjau tema modern. */
@Composable
private fun HeroThemeScene(loop: Float, modifier: Modifier) {
    val a = P.accent; val b = P.indigo; val dark = P.dark; val rule = P.rule
    val tau = (2 * PI).toFloat()
    val ph = loop * tau
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.minDimension
            drawCircle(Brush.radialGradient(listOf(a.copy(0.24f), b.copy(0.08f), Color.Transparent), center, s * 0.5f), s * 0.5f, center)
            val rx = s * 0.41f; val ry = s * 0.19f
            drawOval(rule, Offset(center.x - rx, center.y - ry), Size(rx * 2f, ry * 2f), style = Stroke(1.dp.toPx()))
            Accents.indices
                .map { i -> i to (ph + i * tau / Accents.size) }
                .sortedBy { sin(it.second) }
                .forEach { (i, ang) ->
                    val dep = sin(ang)
                    val c = if (dark) Accents[i].dark else Accents[i].light
                    val pos = Offset(center.x + cos(ang) * rx, center.y + dep * ry)
                    val r = s * (0.046f + 0.018f * dep)
                    drawCircle(Color.Black.copy(0.22f), r, Offset(pos.x, pos.y + r * 0.45f))
                    drawCircle(c.copy(0.65f + 0.35f * (dep + 1f) / 2f), r, pos)
                    drawCircle(Color.White.copy(0.45f), r * 0.32f, Offset(pos.x - r * 0.28f, pos.y - r * 0.28f))
                }
        }
        Box(
            Modifier.size(86.dp).clip(RoundedCornerShape(26.dp))
                .background(Brush.linearGradient(listOf(a, b)))
                .border(1.2.dp, Color.White.copy(0.35f), RoundedCornerShape(26.dp)),
            contentAlignment = Alignment.Center
        ) {
            Glyph(G.Bolt, Color(0xFF06130E), 42.dp, filled = true)
        }
    }
}
