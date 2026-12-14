package com.gitpush.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale

// =====================================================================
//  Jelajah — cari, lihat, dan unduh project open source dari GitHub.
//  Sengaja terpisah dari Push; state-nya disimpan di Ex agar tidak hilang saat pindah tab.
// =====================================================================

class ExploreVM {
    var q by mutableStateOf("")
    var lang by mutableStateOf("Semua bahasa")
    var sort by mutableStateOf("Paling relevan")
    var results by mutableStateOf(listOf<JSONObject>())
    var total by mutableIntStateOf(0)
    var page by mutableIntStateOf(1)
    var loading by mutableStateOf(false)
    var err by mutableStateOf("")
    var sel by mutableStateOf<JSONObject?>(null)
    var lastKey = ""
}

object Ex { val vm = ExploreVM() }

private val Langs = listOf(
    "Semua bahasa", "Kotlin", "Java", "Python", "JavaScript", "TypeScript", "Go", "Rust", "C", "C++", "C#",
    "PHP", "Swift", "Dart", "Ruby", "Shell", "HTML", "Lua"
)
private val Sorts = listOf("Paling relevan", "Bintang terbanyak", "Fork terbanyak", "Terbaru diperbarui")

private fun sortKey(s: String) = when (s) { "Bintang terbanyak" -> "stars"; "Fork terbanyak" -> "forks"; "Terbaru diperbarui" -> "updated"; else -> "" }

fun kfmt(n: Int): String = when {
    n >= 1_000_000 -> String.format(Locale.US, "%.1fM", n / 1_000_000.0)
    n >= 1_000 -> String.format(Locale.US, "%.1fk", n / 1_000.0)
    else -> n.toString()
}

@Composable
fun ExploreTab() {
    val sel = Ex.vm.sel
    if (sel != null) RepoDetail(sel) { Ex.vm.sel = null } else ExploreList()
}

@Composable
private fun ExploreList() {
    val vm = Ex.vm
    suspend fun load(page: Int) {
        vm.loading = true; vm.err = ""
        val text = vm.q.trim()
        var query = if (text.isEmpty()) "stars:>1000" else text
        if (vm.lang != "Semua bahasa") query += " language:\"${vm.lang}\""
        var sk = sortKey(vm.sort)
        if (sk.isEmpty() && text.isEmpty()) sk = "stars"
        try {
            val (total, list) = withContext(Dispatchers.IO) { Api.searchRepos(query, sk, page) }
            vm.total = total
            vm.results = if (page == 1) list else (vm.results + list).distinctBy { it.s("full_name") }
            vm.page = page
        } catch (e: Exception) {
            vm.err = e.message ?: "Gagal mencari"
            if (page == 1) { vm.results = emptyList(); vm.total = 0 }
        }
        vm.loading = false
    }

    LaunchedEffect(vm.q, vm.lang, vm.sort) {
        val key = "${vm.q}|${vm.lang}|${vm.sort}"
        if (key == vm.lastKey && vm.results.isNotEmpty()) return@LaunchedEffect
        if (vm.results.isNotEmpty() || vm.q.isNotEmpty()) delay(450)   // jeda saat mengetik
        vm.lastKey = key
        load(1)
    }
    var more by remember { mutableStateOf(false) }
    LaunchedEffect(more) { if (more) { load(vm.page + 1); more = false } }

    val st = rememberLazyListState()
    val thr = with(androidx.compose.ui.platform.LocalDensity.current) { 36.dp.toPx() }
    val collapsed by remember { derivedStateOf { st.firstVisibleItemIndex > 0 || st.firstVisibleItemScrollOffset > thr } }
    val top = statusTop()

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(), state = st,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { LargeTitle("Jelajah", "Cari project open source di seluruh GitHub") }
            item { SearchBar(vm.q, { vm.q = it }) }
            item {
                Group {
                    Selector("Bahasa", vm.lang, Langs) { vm.lang = it }
                    Sep()
                    Selector("Urutkan", vm.sort, Sorts) { vm.sort = it }
                }
            }
            item {
              Column(Modifier.fillMaxWidth()) {
                val head = if (vm.q.isBlank()) "Populer" else "Hasil"
                T(
                    if (vm.loading && vm.results.isEmpty()) "Mencari…"
                    else if (vm.total > 0) "$head · ${String.format(Locale.US, "%,d", vm.total)} repository"
                    else if (vm.err.isEmpty()) "Tidak ada hasil" else "",
                    13, FontWeight.Medium, P.mute, modifier = Modifier.padding(start = 6.dp)
                )
                if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp).height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill)
                if (vm.err.isNotEmpty()) T(vm.err, 13, color = P.danger, modifier = Modifier.padding(top = 6.dp, start = 6.dp))
              }
            }
            items(vm.results, key = { it.s("full_name") }) { r -> RepoResult(r) { vm.sel = r } }
            if (vm.results.isNotEmpty() && vm.results.size < minOf(vm.total, 1000)) item {
                EButton(if (vm.loading) "Memuat…" else "Muat lebih banyak", kind = BK.Tinted, enabled = !vm.loading) { more = true }
            }
        }
        TopBar("Jelajah", collapsed, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun RepoResult(r: JSONObject, onClick: () -> Unit) {
    val owner = r.optJSONObject("owner")
    val lang = r.s("language")
    Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(22.dp)).pressable(hl = true, onClick = onClick).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(owner?.s("avatar_url") ?: "", 0, owner?.s("login") ?: "?", 38.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                T(r.s("name"), 17, FontWeight.Bold, max = 1)
                T(owner?.s("login") ?: "", 13, color = P.mute, max = 1)
            }
        }
        val d = r.s("description")
        if (d.isNotEmpty()) T(d, 14, lh = 19f, max = 3, modifier = Modifier.padding(top = 10.dp))
        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Glyph(G.Star, P.orange, 13.dp, filled = true); Spacer(Modifier.width(4.dp))
                T(kfmt(r.optInt("stargazers_count")), 13, FontWeight.Medium, P.mute, max = 1)
            }
            T("⑂ " + kfmt(r.optInt("forks_count")), 13, FontWeight.Medium, P.mute, max = 1)
            if (lang.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(langColor(lang))); Spacer(Modifier.width(5.dp))
                T(lang, 13, FontWeight.Medium, P.mute, max = 1)
            }
        }
    }
}

// ---------------------------------------------------------------------
//  Detail
// ---------------------------------------------------------------------

class MdB(val kind: Int, val text: String)   // 0 paragraf, 1-3 judul, 4 butir, 5 kode, 6 kutipan, 7 garis

private val reHtml = Regex("</?[a-zA-Z][^>]*>")
private val reImg = Regex("!\\[[^\\]]*]\\([^)]*\\)")
private val reLink = Regex("\\[([^\\]]+)]\\([^)]*\\)")
private val reBold = Regex("(\\*\\*|__)(.+?)\\1")
private val reCode = Regex("`([^`]+)`")

private fun clean(s: String): String =
    s.replace(reImg, "").replace(reHtml, "").replace(reLink, "$1").replace(reBold, "$2").replace(reCode, "$1").trim()

/** Penyaji Markdown ringan: judul, daftar, kode, kutipan. Gambar dan HTML dibuang. */
fun parseMd(src: String): List<MdB> {
    val out = mutableListOf<MdB>()
    val para = StringBuilder()
    fun flush() { if (para.isNotBlank()) out.add(MdB(0, para.toString().trim())); para.clear() }
    var code = false
    val codeBuf = StringBuilder()
    val text = src.replace("\r", "").replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
    for (raw in text.split("\n")) {
        val line = raw.trimEnd()
        if (line.trimStart().startsWith("```")) {
            if (code) { out.add(MdB(5, codeBuf.toString().trimEnd())); codeBuf.clear(); code = false }
            else { flush(); code = true }
            continue
        }
        if (code) { codeBuf.appendLine(line); continue }
        val t = line.trim()
        when {
            t.isEmpty() -> flush()
            t.startsWith("#") -> { flush(); val n = t.takeWhile { it == '#' }.length.coerceIn(1, 3); val x = clean(t.trimStart('#')); if (x.isNotEmpty()) out.add(MdB(n, x)) }
            Regex("^([-*_])\\1{2,}$").matches(t) -> { flush(); out.add(MdB(7, "")) }
            t.startsWith("- ") || t.startsWith("* ") || t.startsWith("+ ") || Regex("^\\d+[.)] .*").matches(t) -> {
                flush(); val x = clean(t.replace(Regex("^([-*+]|\\d+[.)])\\s+"), "")); if (x.isNotEmpty()) out.add(MdB(4, x))
            }
            t.startsWith(">") -> { flush(); val x = clean(t.trimStart('>')); if (x.isNotEmpty()) out.add(MdB(6, x)) }
            t.startsWith("|") -> { flush(); if (!t.replace("|", "").replace("-", "").replace(":", "").isBlank()) out.add(MdB(5, t)) }
            else -> { val x = clean(t); if (x.isNotEmpty()) { if (para.isNotEmpty()) para.append(' '); para.append(x) } }
        }
    }
    flush()
    if (code && codeBuf.isNotBlank()) out.add(MdB(5, codeBuf.toString().trimEnd()))
    return out
}

@Composable
fun MdView(b: MdB) {
    when (b.kind) {
        1 -> T(b.text, 24, FontWeight.Bold, lh = 30f, modifier = Modifier.padding(top = 10.dp))
        2 -> T(b.text, 20, FontWeight.Bold, lh = 26f, modifier = Modifier.padding(top = 8.dp))
        3 -> T(b.text, 17, FontWeight.Bold, lh = 23f, modifier = Modifier.padding(top = 6.dp))
        4 -> Row { T("•", 15, color = P.mute, modifier = Modifier.width(18.dp)); T(b.text, 15, lh = 22f, modifier = Modifier.weight(1f)) }
        5 -> Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(P.fill).horizontalScroll(rememberScrollState()).padding(12.dp)) {
            T(b.text, 12, family = Mono, lh = 17f)
        }
        6 -> Row(Modifier.fillMaxWidth()) {
            Box(Modifier.width(3.dp).height(20.dp).clip(CircleShape).background(P.accent.copy(.5f)))
            Spacer(Modifier.width(10.dp)); T(b.text, 15, color = P.mute, lh = 22f)
        }
        7 -> Sep(0.dp)
        else -> T(b.text, 15, lh = 22f)
    }
}

@Composable
private fun RepoDetail(r: JSONObject, close: () -> Unit) {
    val ctx = LocalContext.current
    val full = r.s("full_name"); val defBr = r.s("default_branch").ifEmpty { "main" }
    val owner = r.optJSONObject("owner")
    var branch by remember(full) { mutableStateOf(defBr) }
    var branches by remember(full) { mutableStateOf(listOf(defBr)) }
    var path by remember(full) { mutableStateOf("") }
    var files by remember(full) { mutableStateOf(listOf<JSONObject>()) }
    var fErr by remember(full) { mutableStateOf("") }
    var fLoading by remember(full) { mutableStateOf(true) }
    var md by remember(full) { mutableStateOf(listOf<MdB>()) }
    var mdState by remember(full) { mutableIntStateOf(0) }    // 0 memuat, 1 ada, 2 kosong/gagal
    var mdAll by remember(full) { mutableStateOf(false) }
    var viewing by remember(full) { mutableStateOf<JSONObject?>(null) }
    var copied by remember(full) { mutableStateOf(false) }

    fun up() { if (path.isEmpty()) close() else path = path.substringBeforeLast('/', "") }
    BackHandler { up() }

    LaunchedEffect(full) {
        branches = runCatching { withContext(Dispatchers.IO) { Api.branches(full) } }.getOrDefault(listOf(defBr)).ifEmpty { listOf(defBr) }
    }
    LaunchedEffect(full, branch) {
        mdState = 0
        val t = runCatching { withContext(Dispatchers.IO) { Api.readme(full, branch) } }.getOrDefault("")
        md = if (t.isBlank()) emptyList() else withContext(Dispatchers.Default) { parseMd(t.take(120_000)) }
        mdState = if (md.isEmpty()) 2 else 1
    }
    LaunchedEffect(full, branch, path) {
        fErr = ""; fLoading = true
        try {
            files = withContext(Dispatchers.IO) { Api.list(full, path, branch) }.sortedBy { if (it.s("type") == "dir") 0 else 1 }
        } catch (e: Exception) { fErr = e.message ?: "Gagal memuat file"; files = emptyList() }
        fLoading = false
    }
    viewing?.let { f -> FileViewer(full, branch, f) { viewing = null } }

    val st = rememberLazyListState()
    val thr = with(androidx.compose.ui.platform.LocalDensity.current) { 36.dp.toPx() }
    val collapsed by remember { derivedStateOf { st.firstVisibleItemIndex > 0 || st.firstVisibleItemScrollOffset > thr } }
    val top = statusTop()
    val dlHere = Dl.name == full

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(), state = st,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(owner?.s("avatar_url") ?: "", 0, owner?.s("login") ?: "?", 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            T(r.s("name"), 26, FontWeight.Bold, ls = -0.3f, max = 2)
                            T(owner?.s("login") ?: "", 14, color = P.mute, max = 1)
                        }
                    }
                    val d = r.s("description")
                    if (d.isNotEmpty()) T(d, 15, lh = 21f, modifier = Modifier.padding(top = 12.dp))
                    Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Glyph(G.Star, P.orange, 14.dp, filled = true); Spacer(Modifier.width(4.dp))
                            T(kfmt(r.optInt("stargazers_count")), 14, FontWeight.SemiBold, max = 1)
                        }
                        T("⑂ " + kfmt(r.optInt("forks_count")), 14, FontWeight.SemiBold, max = 1)
                        val lang = r.s("language")
                        if (lang.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(9.dp).clip(CircleShape).background(langColor(lang))); Spacer(Modifier.width(5.dp))
                            T(lang, 14, FontWeight.SemiBold, max = 1)
                        }
                    }
                    val lic = r.optJSONObject("license")?.s("spdx_id").orEmpty()
                    val meta = listOfNotNull(
                        lic.takeIf { it.isNotEmpty() && it != "NOASSERTION" },
                        r.optLong("size").takeIf { it > 0 }?.let { fmt(it * 1024) },
                        r.s("pushed_at").take(10).takeIf { it.isNotEmpty() }?.let { "update $it" }
                    ).joinToString(" · ")
                    if (meta.isNotEmpty()) T(meta, 13, color = P.mute, modifier = Modifier.padding(top = 6.dp))
                    val topics = r.optJSONArray("topics")
                    if (topics != null && topics.length() > 0) Row(Modifier.padding(top = 10.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 0 until topics.length()) Box(Modifier.clip(CircleShape).background(P.accent.copy(.12f)).padding(horizontal = 10.dp, vertical = 5.dp)) {
                            T(topics.optString(i), 12, FontWeight.Medium, P.accent, max = 1)
                        }
                    }
                }
            }
            item {
                Group(header = "Unduh", footer = "ZIP kode sumber disimpan di folder Download/GitPush. Unduhan tetap jalan walau aplikasi ditutup.") {
                    Selector("Branch", branch, branches) { branch = it; path = "" }
                    Sep()
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        EButton(
                            if (Dl.busy && dlHere) "Mengunduh…" + (if (Dl.prog >= 0f) " ${(Dl.prog * 100).toInt()}%" else "")
                            else "Unduh ZIP ($branch)",
                            enabled = !Dl.busy
                        ) { Dl.start(ctx, full, branch) }
                        if (Dl.busy && dlHere) {
                            if (Dl.prog >= 0f) LinearProgressIndicator(progress = { Dl.prog }, color = P.accent, trackColor = P.fill, modifier = Modifier.fillMaxWidth().clip(CircleShape))
                            else LinearProgressIndicator(color = P.accent, trackColor = P.fill, modifier = Modifier.fillMaxWidth().clip(CircleShape))
                        }
                        if (dlHere && Dl.summary.isNotEmpty() && !Dl.busy) T(Dl.summary, 13, color = if (Dl.ok) P.green else P.danger, lh = 18f)
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            ELink("Buka di GitHub ↗") { openUrl(ctx, r.s("html_url")) }
                            ELink(if (copied) "URL disalin ✓" else "Salin URL clone") {
                                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("clone", r.s("clone_url"))); copied = true
                            }
                        }
                    }
                }
            }
            item {
                Group(header = "File · " + (if (path.isEmpty()) "/" else "/$path")) {
                    if (path.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth().pressable(hl = true) { up() }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Glyph(G.Folder, P.accent, 22.dp, filled = true); Spacer(Modifier.width(12.dp)); T("..", 16, color = P.accent)
                        }
                        Sep()
                    }
                    if (fLoading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(16.dp).height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill)
                    if (fErr.isNotEmpty()) T(fErr, 13, color = P.danger, modifier = Modifier.padding(16.dp))
                    files.forEachIndexed { i, f ->
                        val dir = f.s("type") == "dir"
                        Row(
                            Modifier.fillMaxWidth().pressable(hl = true) {
                                if (dir) path = f.s("path") else viewing = f
                            }.padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (dir) Glyph(G.Folder, P.accent, 24.dp, filled = true) else Glyph(G.Doc, P.mute, 22.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                T(f.s("name"), 16, max = 1)
                                if (!dir) T(fmt(f.optLong("size")), 12, color = P.mute, max = 1)
                            }
                            if (dir) Glyph(G.Next, P.mute.copy(.6f), 14.dp)
                        }
                        if (i != files.lastIndex) Sep(52.dp)
                    }
                }
            }
            item { T("README", 13, FontWeight.Medium, P.mute, modifier = Modifier.padding(start = 6.dp)) }
            if (mdState == 0) item { LinearProgressIndicator(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill) }
            if (mdState == 2) item { T("Repository ini tidak punya README.", 14, color = P.mute, modifier = Modifier.padding(start = 6.dp)) }
            items(if (mdAll) md else md.take(60)) { b -> Box(Modifier.padding(horizontal = 6.dp)) { MdView(b) } }
            if (!mdAll && md.size > 60) item { EButton("Tampilkan README lengkap", kind = BK.Tinted) { mdAll = true } }
        }
        TopBar(r.s("name"), collapsed, Modifier.align(Alignment.TopCenter),
            leading = { BackButton(if (path.isEmpty()) "Jelajah" else "Kembali") { up() } })
    }
}
