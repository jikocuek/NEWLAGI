package com.gitpush.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import java.time.Instant
import kotlin.math.PI
import kotlin.math.sin

/** Kartu repo: orbit warna bahasa, cahaya yang bernapas, dan berkas tepi untuk repo yang baru di-push. */
@Composable
fun RepoCard(r: JSONObject, onBrowse: () -> Unit, onPush: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val lang = r.s("language")
    val tint = if (lang.isNotEmpty()) langColor(lang) else P.accent
    val locked = r.optBoolean("private")
    val pushed = r.s("pushed_at")
    val hot = remember(pushed) {
        runCatching { System.currentTimeMillis() - Instant.parse(pushed).toEpochMilli() < 86_400_000L }.getOrDefault(false)
    }
    val ph = loopPhase(4200)
    Column(
        modifier.fillMaxWidth().padding(bottom = 12.dp).tilt(5f).borderBeam(hot, rad(14), tint)
            .glass(RoundedCornerShape(rad(14)))
            .drawBehind {
                val breathe = .5f + .5f * sin(ph.value * TAU)
                val at = Offset(size.width, 0f)
                val reach = size.width * (.45f + .10f * breathe)
                drawCircle(Brush.radialGradient(listOf(tint.copy(.14f + .10f * breathe), Color.Transparent), at, reach), reach, at)
                drawRect(Brush.verticalGradient(listOf(tint, tint.copy(.25f))), Offset.Zero, Size(4.dp.toPx(), size.height))
            }
            .pressable(hl = true, onClick = onBrowse).padding(start = 18.dp, end = 14.dp, top = 14.dp, bottom = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.matchParentSize()) {
                    val w = 2.dp.toPx()
                    drawCircle(tint.copy(.16f))
                    drawArc(tint, ph.value * 360f, 100f, false, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), style = Stroke(w, cap = StrokeCap.Round))
                }
                Glyph(if (locked) G.Lock else G.Folder, tint, 22.dp, filled = true)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                T(r.s("name"), 17, FontWeight.Bold, max = 1)
                T(listOf(lang, ago(pushed)).filter { it.isNotEmpty() }.joinToString(" · "), 12, color = P.mute, max = 1)
            }
            if (hot) Box(Modifier.clip(CircleShape).background(P.green.copy(.16f)).padding(horizontal = 9.dp, vertical = 4.dp)) {
                T("Baru", 11, FontWeight.Bold, P.green, max = 1)
            }
        }
        if (r.s("description").isNotEmpty()) T(r.s("description"), 13, color = P.mute, lh = 18f, max = 2, modifier = Modifier.padding(top = 8.dp))
        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            T(
                listOf(
                    if (locked) "Privat" else "Publik",
                    "★ " + kfmt(r.optInt("stargazers_count")),
                    fmt(r.optLong("size") * 1024)
                ).joinToString("  ·  "),
                12, color = P.mute, max = 1, modifier = Modifier.weight(1f)
            )
            ELink("Hapus", P.mute, size = 13) { onDelete() }
            Spacer(Modifier.width(12.dp))
            Box(
                Modifier.pressable(scale = .9f, onClick = onPush).clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(P.accent, P.indigo))).shimmer(hot)
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            ) { T("Push", 13, FontWeight.Bold, Color.White, max = 1) }
        }
    }
}

@Composable
fun ReposTab(
    repos: List<JSONObject>, loading: Boolean, err: String, reload: () -> Unit,
    onBrowse: (JSONObject) -> Unit, onPush: (JSONObject) -> Unit, onDelete: (JSONObject) -> Unit, onCreate: () -> Unit
) {
    var q by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableIntStateOf(0) }   // 0 semua, 1 publik, 2 privat
    val list = remember(repos, q, filter) {
        repos.filter { it.s("name").contains(q, true) && (filter == 0 || it.optBoolean("private") == (filter == 2)) }.sortedByDescending { it.s("pushed_at") }
    }
    val state = rememberLazyListState()
    val spin = loopPhase(900)
    var turns by remember { mutableIntStateOf(0) }
    val accent = P.accent
    val turn = animateFloatAsState(turns * 360f, spring(dampingRatio = .7f, stiffness = 90f), label = "turn")

    Box(Modifier.fillMaxSize()) {
        MotionBackdrop(Modifier.fillMaxSize())
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding().rubberBand(), state = state,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth().padding(bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.reveal(0), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { LargeTitle("Repositori", "${countUp(list.size)} dari ${repos.size}") }
                        Box(
                            Modifier.size(36.dp).pressable(scale = .85f) { turns++; reload() }.clip(CircleShape).background(P.fill),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(Modifier.size(18.dp).graphicsLayer { rotationZ = turn.value + if (loading) spin.value * 360f else 0f }) {
                                val w = 2.dp.toPx()
                                val c = center
                                drawArc(accent, -60f, 290f, false, style = Stroke(w, cap = StrokeCap.Round))
                                val tip = Offset(c.x + size.width * .25f, c.y - size.height * .43f)
                                drawLine(accent, tip, tip + Offset(5.dp.toPx(), 1.dp.toPx()), w, StrokeCap.Round)
                                drawLine(accent, tip, tip + Offset(1.dp.toPx(), 5.dp.toPx()), w, StrokeCap.Round)
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        PlusButton(onCreate)
                    }
                    Box(Modifier.reveal(1).borderBeam(q.isNotEmpty(), rad(12))) { SearchBar(q, { q = it }) }
                    Box(Modifier.reveal(2)) { Segmented(listOf("Semua", "Publik", "Privat"), filter) { filter = it } }
                    if (loading) Loader(Modifier.fillMaxWidth().height(3.dp))
                    if (err.isNotEmpty()) T(err, 13, color = P.danger)
                }
            }
            if (list.isEmpty() && !loading) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.bob()) {
                        Glyph(G.Folder, P.accent, 64.dp, filled = true, modifier = Modifier.graphicsLayer { rotationZ = sin(spin.value * 2f * PI.toFloat()) * 3f })
                    }
                    Spacer(Modifier.height(14.dp))
                    T(if (repos.isEmpty()) "Belum ada repo. Ketuk + untuk membuat." else "Tidak ada hasil.", 14, color = P.mute, align = TextAlign.Center)
                }
            }
            if (loading && repos.isEmpty()) items(3) { Box(Modifier.padding(bottom = 12.dp)) { Skeleton(Modifier.fillMaxWidth().height(120.dp)) } }
            itemsIndexed(list, key = { _, r -> r.optLong("id") }) { i, r ->
                val id = r.optLong("id")
                RepoCard(r, { onBrowse(r) }, { onPush(r) }, { onDelete(r) }, Modifier.animateItem().scrollFx(state, id).reveal(i))
            }
        }
    }
}
