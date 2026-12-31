package com.gitpush.app

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Jumlah repo menurut hari push terakhirnya, 14 hari ke belakang (indeks terakhir = hari ini). */
private fun lastPushDays(repos: List<JSONObject>): List<Int> {
    val today = LocalDate.now()
    val zone = ZoneId.systemDefault()
    val c = IntArray(14)
    repos.forEach { r ->
        val d = runCatching { Instant.parse(r.s("pushed_at")).atZone(zone).toLocalDate() }.getOrNull()
        if (d != null) {
            val back = ChronoUnit.DAYS.between(d, today).toInt()
            if (back in 0..13) c[13 - back]++
        }
    }
    return c.toList()
}

/** 0 -> 1 sekali saat tampil, untuk grafik yang tumbuh. */
@Composable
private fun grow(ms: Int = 1100): State<Float> {
    var go by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { go = true }
    return animateFloatAsState(if (go || !Cfg.anim) 1f else 0f, tween(if (Cfg.anim) ms else 0, easing = IosEase), label = "grow")
}

/** Dashboard: hero, ringkasan, grafik, aksi cepat, build terakhir, repo terbaru, dan bahasa. */
@Composable
fun HomeTab(
    u: JSONObject, rev: Int, repos: List<JSONObject>, loading: Boolean, err: String, synced: String, reload: () -> Unit,
    onBrowse: (JSONObject) -> Unit, onPush: (JSONObject?) -> Unit, onCreate: () -> Unit, onRepos: () -> Unit,
    upd: UpdateInfo?, onUpdate: () -> Unit, onSettings: () -> Unit, onAbout: () -> Unit
) {
    val recent = remember(repos) { repos.sortedByDescending { it.s("pushed_at") } }
    val pub = remember(repos) { repos.count { !it.optBoolean("private") } }
    val kb = remember(repos) { repos.sumOf { it.optLong("size") } }
    val days = remember(repos) { lastPushDays(repos) }
    val week = days.takeLast(7).sum()
    val langs = remember(repos) {
        repos.map { it.s("language") }.filter { it.isNotEmpty() }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(5)
    }
    val last = recent.firstOrNull()?.s("full_name") ?: ""
    var run by remember(last) { mutableStateOf<JSONObject?>(null) }
    var checked by remember(last) { mutableStateOf(false) }
    var failed by remember(last) { mutableStateOf("") }
    val host = androidx.compose.ui.platform.LocalContext.current as? androidx.activity.ComponentActivity
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(last, tick) {
        while (last.isNotEmpty()) {
            if (host?.lifecycle?.currentState?.isAtLeast(androidx.lifecycle.Lifecycle.State.STARTED) != false) {
                runCatching { withContext(Dispatchers.IO) { Api.latestRun(last) } }
                    .onSuccess { run = it; failed = ""; checked = true }
                    .onFailure { if (it is kotlin.coroutines.cancellation.CancellationException) throw it; failed = it.message ?: "Gagal memuat"; checked = true }
            }
            // lebih sering selama build masih berjalan
            val running = run?.let { it.s("status") != "completed" } == true
            delay(if (running) 8_000L else 40_000L)
        }
    }
    val name = u.s("name").ifEmpty { u.s("login") }
    val scroll = rememberScrollState()

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().rubberBand().verticalScroll(scroll).padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Hero(name, u.s("avatar_url"), rev, repos.size, week, synced, scroll)
            TipCard()
            if (loading) Loader(Modifier.fillMaxWidth().height(3.dp))
            if (err.isNotEmpty()) {
                T(err, 13, color = P.danger)
                ELink("Coba lagi") { reload() }
            }

            Column(Modifier.reveal(1), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                T("Menu", 13, FontWeight.SemiBold, P.mute, max = 1, modifier = Modifier.padding(start = 4.dp))
                Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MenuTile("Push file", "Kirim ke repo", G.Up, P.accent, Modifier.weight(1f).fillMaxHeight()) { onPush(null) }
                    MenuTile("Repository", "${repos.size} repo", G.Folder, P.green, Modifier.weight(1f).fillMaxHeight()) { onRepos() }
                }
                Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MenuTile("Repo baru", "Buat dari HP", G.Doc, P.orange, Modifier.weight(1f).fillMaxHeight()) { onCreate() }
                    MenuTile("Pembaruan", if (upd != null) "Build ${upd.code} tersedia" else "Versi $APP_VER", G.Bolt,
                        if (upd != null) P.danger else P.accent, Modifier.weight(1f).fillMaxHeight()) { onUpdate() }
                }
                Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MenuTile("Pengaturan", "Tampilan", G.Gear, P.mute, Modifier.weight(1f).fillMaxHeight()) { onSettings() }
                    MenuTile("Tentang", "Apa yang baru", G.Info, P.mute, Modifier.weight(1f).fillMaxHeight()) { onAbout() }
                }
            }

            Column(Modifier.reveal(2)) {
                Header("Ringkasan")
                Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Donut(pub, repos.size - pub, Modifier.weight(1f).fillMaxHeight())
                    Tile(fmt(kb * 1024), "Ukuran total", G.Folder, Modifier.weight(1f).fillMaxHeight())
                }
            }

            if (repos.isNotEmpty()) ActivityBars(days, Modifier.reveal(3))

            if (last.isNotEmpty()) Column(Modifier.reveal(4)) {
                Header("Build terakhir")
                val r = run
                val done = r?.s("status") == "completed"
                val result = r?.s("conclusion") ?: ""
                val ok = result == "success"
                val skipped = result in listOf("cancelled", "skipped", "neutral")
                val kind = when { r == null -> 0; !done -> 1; ok -> 2; skipped -> 4; else -> 3 }
                Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(rad(14)))) {
                    if (failed.isNotEmpty()) Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        T("Gagal memuat build: $failed", 13, color = P.danger, modifier = Modifier.weight(1f))
                        ELink("Coba lagi", size = 13) { tick++ }
                    }
                    if (r == null) {
                        if (failed.isEmpty()) T(if (checked) "Belum ada run GitHub Actions di $last." else "Memeriksa…", 13, color = P.mute, modifier = Modifier.padding(14.dp))
                    } else {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusOrb(kind)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                T(if (!done) "Sedang berjalan" else if (ok) "Build berhasil" else if (result == "cancelled") "Build dibatalkan" else if (skipped) "Build dilewati" else "Build gagal ($result)", 15, FontWeight.SemiBold)
                                T("$last · ${ago(r.s("created_at"))}", 12, color = P.mute, max = 1)
                            }
                            ELink("Cek", size = 13) { tick++ }
                        }
                        if (done && !skipped) RunActions(last, r.optLong("id"), ok)
                    }
                }
            }

            if (recent.isNotEmpty()) Column(Modifier.reveal(5)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { Header("Repo terbaru") }
                    ELink("Lihat semua", size = 13) { onRepos() }
                }
                Carousel(recent.take(8), onBrowse) { onPush(it) }
            }

            if (langs.isNotEmpty()) Column(Modifier.reveal(6)) {
                Header("Bahasa")
                Languages(langs.map { it.key to it.value })
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun Header(text: String) =
    T(text, 13, FontWeight.SemiBold, P.mute, max = 1, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))

/** Tips bergantian: mulai acak, ketuk untuk tips berikutnya. */
@Composable
private fun TipCard() {
    val tips = listOf(
        "Bagikan file dari aplikasi lain ke Push, langsung masuk daftar kirim.",
        "File yang isinya sama dengan di repo otomatis dilewati.",
        "Semua file dikirim dalam satu commit, jadi Actions hanya jalan sekali.",
        "Push tetap berjalan walau aplikasi ditutup. Cek notifikasinya.",
        "Istirahat sebentar juga bagian dari ngoding."
    )
    var i by remember { mutableIntStateOf(tips.indices.random()) }
    Row(
        Modifier.fillMaxWidth().pressable { i = (i + 1) % tips.size }.glass(RoundedCornerShape(rad(18))).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconTile(G.Bolt, P.orange, 34.dp)
        Spacer(Modifier.width(12.dp))
        Crossfade(i, Modifier.weight(1f), label = "tip") { T(tips[it], 13, color = P.ink, max = 3) }
    }
}

/** Kartu utama: gradasi emerald-obsidian lembut, pendar halus, dan parallax saat digulir. */
@Composable
private fun Hero(name: String, avatar: String, rev: Int, total: Int, week: Int, synced: String, scroll: ScrollState) {
    val hour = remember(synced) { LocalTime.now().hour }
    val greet = when (hour) { in 4..10 -> "Selamat pagi"; in 11..14 -> "Selamat siang"; in 15..17 -> "Selamat sore"; else -> "Selamat malam" }
    val shift = (scroll.value * 0.14f).coerceAtMost(24f)
    val a = P.accent; val b = P.indigo
    val dark = P.dark
    val cardShape = RoundedCornerShape(rad(24))
    val heroStart = if (dark) Color(0xFF0E1C1A) else Color(0xFF0D2B27)
    val heroEnd = if (dark) Color(0xFF0B1622) else Color(0xFF0B2738)

    Column(Modifier.fillMaxWidth().reveal(0)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                T(greet, 14, FontWeight.Medium, P.mute, max = 1)
                T(name, 30, FontWeight.ExtraBold, ls = -0.8f, max = 1)
            }
            SpinRing(58.dp) {
                Avatar(avatar, rev, name, 48.dp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Box(
            Modifier.fillMaxWidth()
                .graphicsLayer { translationY = shift }
                .clip(cardShape)
                .background(Brush.linearGradient(listOf(heroStart, heroEnd)))
        ) {
            Canvas(Modifier.matchParentSize()) {
                val c1 = Offset(size.width * 0.92f, size.height * 0.12f)
                val c2 = Offset(size.width * 0.10f, size.height * 0.95f)
                drawCircle(Brush.radialGradient(listOf(a.copy(0.32f), Color.Transparent), c1, size.width * 0.65f), size.width * 0.65f, c1)
                drawCircle(Brush.radialGradient(listOf(b.copy(0.24f), Color.Transparent), c2, size.width * 0.52f), size.width * 0.52f, c2)
            }
            Column(
                Modifier.fillMaxWidth()
                    .background(Color.Transparent)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppIcon(24.dp)
                        Spacer(Modifier.width(8.dp))
                        T("Ringkasan GitHub", 13, FontWeight.SemiBold, Color.White.copy(0.84f), max = 1)
                    }
                    LivePill(synced, onDark = true)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    listOf(countUp(total) to "repository", countUp(week) to "aktif minggu ini").forEach { (n, label) ->
                        Column(Modifier.weight(1f)) {
                            T("$n", 38, FontWeight.ExtraBold, Color.White, ls = -1.4f, max = 1)
                            T(label, 12, FontWeight.Medium, Color.White.copy(0.68f), max = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuTile(title: String, sub: String, g: G, c: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.pressable(scale = 0.955f) { onClick() }.glass(RoundedCornerShape(rad(20))).padding(16.dp)) {
        IconTile(g, c, 38.dp)
        Spacer(Modifier.height(14.dp))
        T(title, 15, FontWeight.Bold, max = 1)
        Spacer(Modifier.height(2.dp))
        T(sub, 12, color = P.mute, max = 1)
    }
}

/** Cincin publik vs privat yang tumbuh saat tampil. */
@Composable
private fun Donut(pub: Int, priv: Int, modifier: Modifier) {
    val g = grow()
    val total = pub + priv
    val a = P.accent; val o = P.orange; val track = P.fill
    Column(modifier.glass(RoundedCornerShape(rad(14))).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.matchParentSize()) {
                val w = 11.dp.toPx()
                val at = Offset(w / 2, w / 2)
                val sz = Size(size.width - w, size.height - w)
                drawArc(track, 0f, 360f, false, at, sz, style = Stroke(w))
                if (total > 0) {
                    val first = 360f * pub / total
                    drawArc(a, -90f, first * g.value, false, at, sz, style = Stroke(w, cap = StrokeCap.Butt))
                    drawArc(o, -90f + first * g.value, (360f - first) * g.value, false, at, sz, style = Stroke(w, cap = StrokeCap.Butt))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                T("${countUp(total)}", 24, FontWeight.ExtraBold, max = 1)
                T("repo", 11, color = P.mute, max = 1)
            }
        }
        Spacer(Modifier.height(10.dp))
        Legend(a, "$pub publik")
        Legend(o, "$priv privat")
    }
}

@Composable
private fun Legend(c: Color, text: String) = Row(verticalAlignment = Alignment.CenterVertically) {
    Box(Modifier.size(8.dp).clip(CircleShape).background(c))
    Spacer(Modifier.width(6.dp))
    T(text, 12, color = P.mute, max = 1)
}

@Composable
private fun Tile(value: String, label: String, g: G, modifier: Modifier) =
    Column(modifier.tilt(9f).glass(RoundedCornerShape(rad(14))).padding(14.dp)) {
        IconTile(g, P.accent, 30.dp)
        Spacer(Modifier.height(8.dp))
        T(value, 22, FontWeight.Bold, max = 1)
        T(label, 12, color = P.mute, max = 1)
    }

/** Grafik batang 14 hari: tumbuh bergiliran, lalu kilau berjalan. */
@Composable
private fun ActivityBars(days: List<Int>, modifier: Modifier) {
    val g = grow(1400)
    val sweep = loopPhase(2600)
    val a = P.accent; val b = P.indigo; val track = P.fill
    val top = (days.maxOrNull() ?: 0).coerceAtLeast(1)
    Column(modifier.fillMaxWidth().glass(RoundedCornerShape(rad(14))).padding(14.dp)) {
        T("Push terakhir per hari", 15, FontWeight.SemiBold, max = 1)
        T("Jumlah repo, 14 hari terakhir", 12, color = P.mute, max = 1)
        Spacer(Modifier.height(12.dp))
        Canvas(Modifier.fillMaxWidth().height(84.dp)) {
            val n = days.size
            val gap = 5.dp.toPx()
            val bw = (size.width - gap * (n - 1)) / n
            val round = CornerRadius(bw / 2, bw / 2)
            days.forEachIndexed { i, v ->
                val x = i * (bw + gap)
                drawRoundRect(track, Offset(x, 0f), Size(bw, size.height), round)
                if (v > 0) {
                    val k = (g.value * 1.6f - i * .045f).coerceIn(0f, 1f)
                    val h = (size.height * v / top).coerceAtLeast(bw) * k
                    val glow = if (Cfg.anim) (1f - kotlin.math.abs(sweep.value * (n + 6) - 3 - i) / 3f).coerceIn(0f, 1f) else 0f
                    drawRoundRect(Brush.verticalGradient(listOf(a, b), size.height - h, size.height + 1f), Offset(x, size.height - h), Size(bw, h), round)
                    drawRoundRect(Color.White.copy(.35f * glow), Offset(x, size.height - h), Size(bw, h), round)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            T("13 hari lalu", 11, color = P.mute)
            T("hari ini", 11, color = P.mute)
        }
    }
}

/** Status build: busur berputar, centang, atau silang yang digambar. */
@Composable
private fun StatusOrb(kind: Int) {
    val ph = loopPhase(1100)
    val draw = remember(kind) { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(kind) { draw.animateTo(1f, tween(if (Cfg.anim) 700 else 0, easing = IosEase)) }
    val c = when (kind) { 2 -> P.green; 3 -> P.danger; else -> P.orange }
    Canvas(Modifier.size(40.dp)) {
        val r = size.minDimension / 2
        val w = 3.dp.toPx()
        drawCircle(c.copy(.16f), r)
        val m = center
        val u = r * .42f
        when (kind) {
            1 -> {
                drawArc(c, ph.value * 360f, 260f, false, Offset(w, w), Size(size.width - w * 2, size.height - w * 2), style = Stroke(w, cap = StrokeCap.Round))
                drawCircle(c, 3.dp.toPx() + 2.dp.toPx() * sin(ph.value * PI.toFloat()), m)
            }
            2 -> {
                val k = (draw.value * 2f).coerceAtMost(1f)
                val j = (draw.value * 2f - 1f).coerceAtLeast(0f)
                val p0 = m + Offset(-u, 0f); val p1 = m + Offset(-u * .25f, u * .7f); val p2 = m + Offset(u, -u * .6f)
                drawLine(c, p0, p0 + (p1 - p0) * k, w, StrokeCap.Round)
                if (j > 0f) drawLine(c, p1, p1 + (p2 - p1) * j, w, StrokeCap.Round)
            }
            3 -> {
                val s = u * .75f * draw.value
                drawLine(c, m + Offset(-s, -s), m + Offset(s, s), w, StrokeCap.Round)
                drawLine(c, m + Offset(s, -s), m + Offset(-s, s), w, StrokeCap.Round)
            }
            else -> drawLine(c, m + Offset(-u * .8f, 0f), m + Offset(u * .8f, 0f), w, StrokeCap.Round)
        }
    }
}

/** Kartu repo yang digeser menyamping dengan efek coverflow. */
@Composable
private fun Carousel(list: List<JSONObject>, onBrowse: (JSONObject) -> Unit, onPush: (JSONObject) -> Unit) {
    val row = rememberLazyListState()
    LazyRow(Modifier.fillMaxWidth(), state = row, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        itemsIndexed(list, key = { _, r -> r.optLong("id") }) { i, r ->
            val id = r.optLong("id")
            val lang = r.s("language")
            val tint = if (lang.isNotEmpty()) langColor(lang) else P.accent
            Column(
                Modifier.width(208.dp)
                    .graphicsLayer {
                        if (Cfg.anim) {
                            val info = row.layoutInfo
                            val item = info.visibleItemsInfo.firstOrNull { it.key == id }
                            if (item != null) {
                                val mid = item.offset + item.size / 2f
                                val view = (info.viewportStartOffset + info.viewportEndOffset) / 2f
                                val d = ((mid - view) / (info.viewportEndOffset - info.viewportStartOffset).coerceAtLeast(1)).coerceIn(-1f, 1f)
                                rotationY = -d * 12f
                                val s = 1f - .10f * kotlin.math.abs(d)
                                scaleX = s; scaleY = s
                                cameraDistance = 14f * density
                            }
                        }
                    }
                    .glass(RoundedCornerShape(rad(14)))
                    .background(Brush.linearGradient(listOf(tint.copy(.22f), Color.Transparent)))
                    .pressable(hl = true) { onBrowse(r) }
                    .padding(14.dp)
            ) {
                Glyph(if (r.optBoolean("private")) G.Lock else G.Folder, tint, 26.dp, filled = true)
                Spacer(Modifier.height(14.dp))
                T(r.s("name"), 16, FontWeight.Bold, max = 1)
                T(listOf(lang, ago(r.s("pushed_at"))).filter { it.isNotEmpty() }.joinToString(" · "), 12, color = P.mute, max = 1)
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier.pressable(scale = .92f) { onPush(r) }.clip(CircleShape).background(P.accent).padding(horizontal = 16.dp, vertical = 7.dp)
                ) {
                    val fg = if (P.accent.red * 0.299f + P.accent.green * 0.587f + P.accent.blue * 0.114f > 0.58f) Color(0xFF06130E) else Color.White
                    T("Push", 13, FontWeight.Bold, fg, max = 1)
                }
            }
        }
    }
}

/** Satu batang gabungan lalu rincian tiap bahasa, semuanya tumbuh. */
@Composable
private fun Languages(langs: List<Pair<String, Int>>) {
    val g = grow(1300)
    val total = langs.sumOf { it.second }.coerceAtLeast(1)
    val top = (langs.maxOfOrNull { it.second } ?: 1).toFloat()
    Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(rad(14))).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Canvas(Modifier.fillMaxWidth().height(14.dp).clip(CircleShape)) {
            var x = 0f
            langs.forEach { (name, n) ->
                val w = size.width * n / total * g.value
                drawRect(langColor(name), Offset(x, 0f), Size(w, size.height))
                x += w
            }
        }
        langs.forEach { (name, n) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                T(name, 13, max = 1, modifier = Modifier.width(92.dp))
                Box(Modifier.weight(1f)) {
                    Box(Modifier.fillMaxWidth((n / top * g.value).coerceIn(0f, 1f)).height(8.dp).clip(CircleShape).background(langColor(name)))
                }
                Spacer(Modifier.width(8.dp))
                T("$n", 12, color = P.mute)
            }
        }
    }
}
