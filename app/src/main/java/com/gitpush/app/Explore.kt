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
import androidx.compose.ui.graphics.Color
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
    var mode by mutableIntStateOf(0)          // 0 repository, 1 pengguna
    var uq by mutableStateOf("")
    var users by mutableStateOf(listOf<JSONObject>())
    var utotal by mutableIntStateOf(0)
    var uloading by mutableStateOf(false)
    var uerr by mutableStateOf("")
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

    LaunchedEffect(vm.uq, vm.mode) {
        if (vm.mode != 1) return@LaunchedEffect
        val t = vm.uq.trim()
        if (t.length < 2) { vm.users = emptyList(); vm.utotal = 0; vm.uerr = ""; return@LaunchedEffect }
        delay(450); vm.uloading = true; vm.uerr = ""
        try {
            val (tot, l) = withContext(Dispatchers.IO) { Api.searchUsers(t, 1) }
            vm.users = l; vm.utotal = tot
        } catch (e: Exception) { vm.uerr = e.message ?: "Gagal mencari"; vm.users = emptyList() }
        vm.uloading = false
    }
    LaunchedEffect(vm.q, vm.lang, vm.sort, vm.mode) {
        if (vm.mode != 0) return@LaunchedEffect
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
            item { Seg(listOf("Repository", "Pengguna"), vm.mode) { vm.mode = it } }
            if (vm.mode == 1) {
                item { SearchBar(vm.uq, { vm.uq = it }, hint = "Cari pengguna GitHub") }
                item {
                    Column(Modifier.fillMaxWidth()) {
                        T(
                            if (vm.uloading) "Mencari…" else if (vm.uq.trim().length < 2) "Ketik minimal 2 huruf. Ketuk pengguna untuk melihat profil, README, dan project-nya."
                            else if (vm.utotal > 0) "${String.format(Locale.US, "%,d", vm.utotal)} pengguna" else if (vm.uerr.isEmpty()) "Tidak ada hasil" else "",
                            13, FontWeight.Medium, P.mute, modifier = Modifier.padding(start = 6.dp)
                        )
                        if (vm.uloading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp).height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill)
                        if (vm.uerr.isNotEmpty()) T(vm.uerr, 13, color = P.danger, modifier = Modifier.padding(top = 6.dp, start = 6.dp))
                    }
                }
                items(vm.users, key = { it.s("login") }) { u -> UserRow(u) { Nav.user = u.s("login") } }
            } else {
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

class MdB(val kind: Int, val text: String)   // 0 paragraf, 1-3 judul, 4 butir, 5 kode, 6 kutipan, 7 garis, 8 gambar (url), 9 baris gambar/badge (url dipisah \n)

private val reHtml = Regex("</?[a-zA-Z][^>]*>")
private val reImg = Regex("!\\[[^\\]]*]\\([^)]*\\)")
private val reEmptyLink = Regex("\\[\\s*]\\([^)]*\\)")
private val reLink = Regex("\\[([^\\]]+)]\\([^)]*\\)")
private val reBold = Regex("(\\*\\*|__)(.+?)\\1")
private val reCode = Regex("`([^`]+)`")
private val reMdImg = Regex("!\\[([^\\]]*)]\\(\\s*<?([^)\\s>]+)>?(?:\\s+\"[^\"]*\")?\\s*\\)")
private val reHtmlImg = Regex("<img\\b[^>]*?\\bsrc\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>", RegexOption.IGNORE_CASE)

private fun clean(s: String): String =
    s.replace(reEmptyLink, "").replace(reImg, "").replace(reHtml, "").replace(reLink, "$1").replace(reBold, "$2").replace(reCode, "$1").trim()

/** Ubah alamat gambar README (relatif / absolut) menjadi URL penuh. dir = folder file ini, root = akar branch (keduanya raw.githubusercontent.com). */
private fun resolveUrl(u0: String, dir: String, root: String): String? {
    val u = u0.trim().replace("&amp;", "&")
    return when {
        u.isEmpty() || u.startsWith("data:") -> null
        u.startsWith("http://") || u.startsWith("https://") -> u
        u.startsWith("//") -> "https:$u"
        u.startsWith("/") -> if (root.isEmpty()) null else root + u
        else -> if (dir.isEmpty()) null else dir + u.removePrefix("./")
    }
}

private fun splitImgs(t: String, dir: String, root: String): Pair<String, List<String>> {
    val urls = ArrayList<String>()
    var s = reMdImg.replace(t) { m -> resolveUrl(m.groupValues[2], dir, root)?.let { urls.add(it) }; "" }
    s = reHtmlImg.replace(s) { m -> resolveUrl(m.groupValues[1], dir, root)?.let { urls.add(it) }; "" }
    return s.trim() to urls
}

/** Penyaji Markdown: judul, daftar, kode, kutipan, GAMBAR (termasuk <img>, badge, GIF animasi). dir/root dipakai untuk gambar relatif. */
fun parseMd(src: String, dir: String = "", root: String = ""): List<MdB> {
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
        val (t, imgs) = splitImgs(line.trim(), dir, root)
        if (imgs.isNotEmpty()) {
            flush()
            if (imgs.size > 1 || Img.isBadge(imgs[0])) out.add(MdB(9, imgs.joinToString("\n"))) else out.add(MdB(8, imgs[0]))
        }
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
        8 -> Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))) { NetImage(b.text, blockMod()) }
        9 -> {
            val us = b.text.split("\n")
            val h = if (Img.isBadge(us[0])) badgeH() else 150.dp
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                us.forEach { NetImage(it, rowImgMod(h)) }
            }
        }
        else -> T(b.text, 15, lh = 22f)
    }
}

/** Kontrol segmen ala iOS. */
@Composable
fun Seg(items: List<String>, sel: Int, on: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(P.fill).padding(3.dp)) {
        items.forEachIndexed { i, s ->
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(11.dp))
                    .background(if (i == sel) P.accent else Color.Transparent)
                    .pressable(scale = .97f) { on(i) }.padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) { T(s, 14, FontWeight.SemiBold, if (i == sel) Color.White else P.mute, max = 1) }
        }
    }
}
