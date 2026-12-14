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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =====================================================================
//  Layar project: README (dengan gambar/GIF), berkas, release, dan edit file.
//  Semua tersinkron otomatis tiap 20 detik; setelah menyimpan, langsung diperbarui.
// =====================================================================

private val clockFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

@Composable
fun RepoDetail(r0: JSONObject, back: String = "Jelajah", close: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val full = r0.s("full_name"); val defBr = r0.s("default_branch").ifEmpty { "main" }
    var info by remember(full) { mutableStateOf(r0) }
    val r = info
    val owner = r.optJSONObject("owner")
    val ownerLogin = owner?.s("login") ?: ""
    val canEdit = r.optJSONObject("permissions")?.optBoolean("push") == true || ownerLogin.equals(Api.myLogin, true)

    var branch by remember(full) { mutableStateOf(defBr) }
    var branches by remember(full) { mutableStateOf(listOf(defBr)) }
    var path by remember(full) { mutableStateOf("") }
    var files by remember(full) { mutableStateOf(listOf<JSONObject>()) }
    var fErr by remember(full) { mutableStateOf("") }
    var fLoading by remember(full) { mutableStateOf(true) }
    var loadedKey by remember(full) { mutableStateOf("") }
    var mdRaw by remember(full, branch) { mutableStateOf<String?>(null) }
    var md by remember(full) { mutableStateOf(listOf<MdB>()) }
    var mdState by remember(full) { mutableIntStateOf(0) }    // 0 memuat, 1 ada, 2 kosong/gagal
    var mdAll by remember(full) { mutableStateOf(false) }
    var rels by remember(full) { mutableStateOf<List<JSONObject>?>(null) }
    var relAll by remember(full) { mutableStateOf(false) }
    var sec by remember(full) { mutableIntStateOf(0) }        // 0 README, 1 berkas, 2 release
    var viewing by remember(full) { mutableStateOf<JSONObject?>(null) }
    var copied by remember(full) { mutableStateOf(false) }
    var tick by remember(full) { mutableIntStateOf(0) }
    var synced by remember(full) { mutableStateOf("") }
    var newFile by remember(full) { mutableStateOf(false) }
    var del by remember(full) { mutableStateOf<JSONObject?>(null) }
    var err by remember(full) { mutableStateOf("") }

    fun up() { if (path.isEmpty()) close() else path = path.substringBeforeLast('/', "") }
    BackHandler { up() }

    // Sinkron live
    LaunchedEffect(full) { while (true) { delay(20_000); tick++ } }
    LaunchedEffect(full, tick) {
        runCatching { withContext(Dispatchers.IO) { Api.repoInfo(full) } }.onSuccess { info = it; synced = clockFmt.format(Date()) }
        runCatching { withContext(Dispatchers.IO) { Api.releases(full) } }.onSuccess { rels = it }
    }
    LaunchedEffect(full) {
        branches = runCatching { withContext(Dispatchers.IO) { Api.branches(full) } }.getOrDefault(listOf(defBr)).ifEmpty { listOf(defBr) }
    }
    LaunchedEffect(full, branch, tick) {
        if (mdRaw == null) mdState = 0
        val t = runCatching { withContext(Dispatchers.IO) { Api.readme(full, branch) } }.getOrNull()
        if (t != null && t != mdRaw) {
            mdRaw = t
            val root = "https://raw.githubusercontent.com/$full/$branch"
            md = if (t.isBlank()) emptyList() else withContext(Dispatchers.Default) { parseMd(t.take(120_000), "$root/", root) }
        }
        mdState = if (mdRaw == null || md.isEmpty()) 2 else 1
    }
    LaunchedEffect(full, branch, path, tick) {
        val k = "$branch|$path"
        val silent = loadedKey == k
        if (!silent) fLoading = true
        try {
            files = withContext(Dispatchers.IO) { Api.list(full, path, branch) }.sortedBy { if (it.s("type") == "dir") 0 else 1 }
            fErr = ""
        } catch (e: Exception) { if (!silent) { fErr = e.message ?: "Gagal memuat file"; files = emptyList() } }
        loadedKey = k; fLoading = false
    }

    viewing?.let { f -> FileViewer(full, branch, f, canEdit = canEdit, onChanged = { tick++ }) { viewing = null } }
    if (newFile) FileEditor(
        full, branch, if (path.isEmpty()) "" else "$path/", true, "", null, false,
        onClose = { newFile = false }, onSaved = { _, _, _ -> newFile = false; tick++ }
    )
    del?.let { f ->
        var busy by remember(f.s("path")) { mutableStateOf(false) }
        EDialog({ del = null }) {
            T("Hapus file ini?", 20, FontWeight.Bold, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            T(f.s("path"), 13, color = P.mute, family = Mono, lh = 18f, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EButton("Batal", Modifier.weight(1f), BK.Tinted) { del = null }
                EButton(if (busy) "Menghapus…" else "Hapus", Modifier.weight(1f), BK.Danger, enabled = !busy) {
                    scope.launch {
                        busy = true
                        try { withContext(Dispatchers.IO) { Api.delete(full, f.s("path"), f.s("sha"), "Delete ${f.s("name")} via GitPush", branch) }; tick++ }
                        catch (e: Exception) { err = e.message ?: "Gagal menghapus" }
                        del = null
                    }
                }
            }
        }
    }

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
                        Avatar(owner?.s("avatar_url") ?: "", 0, ownerLogin.ifEmpty { "?" }, 46.dp, modifier = Modifier.pressable { if (ownerLogin.isNotEmpty()) Nav.user = ownerLogin })
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            T(r.s("name"), 26, FontWeight.Bold, ls = -0.3f, max = 2)
                            T("@$ownerLogin", 14, color = P.accent, max = 1, modifier = Modifier.pressable { if (ownerLogin.isNotEmpty()) Nav.user = ownerLogin })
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
                        r.s("pushed_at").take(10).takeIf { it.isNotEmpty() }?.let { "update $it" },
                        if (r.optBoolean("private")) "privat" else null
                    ).joinToString(" · ")
                    if (meta.isNotEmpty()) T(meta, 13, color = P.mute, modifier = Modifier.padding(top = 6.dp))
                    val topics = r.optJSONArray("topics")
                    if (topics != null && topics.length() > 0) Row(Modifier.padding(top = 10.dp).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (i in 0 until topics.length()) Box(Modifier.clip(CircleShape).background(P.accent.copy(.12f)).padding(horizontal = 10.dp, vertical = 5.dp)) {
                            T(topics.optString(i), 12, FontWeight.Medium, P.accent, max = 1)
                        }
                    }
                    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LivePill(synced)
                        if (canEdit) T("Bisa diedit", 12, FontWeight.Medium, P.green, max = 1)
                    }
                }
            }
            item { Seg(listOf("README", "Berkas", "Release" + (rels?.size?.takeIf { it > 0 }?.let { " $it" } ?: "")), sec) { sec = it } }
            if (err.isNotEmpty()) item { T(err, 13, color = P.danger, modifier = Modifier.padding(start = 6.dp)) }

            when (sec) {
                0 -> {
                    if (mdState == 0) item { LinearProgressIndicator(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill) }
                    if (mdState == 2) item { T("Repository ini tidak punya README.", 14, color = P.mute, modifier = Modifier.padding(start = 6.dp)) }
                    items(if (mdAll) md else md.take(80)) { b -> Box(Modifier.padding(horizontal = 6.dp)) { MdView(b) } }
                    if (!mdAll && md.size > 80) item { EButton("Tampilkan README lengkap", kind = BK.Tinted) { mdAll = true } }
                }
                1 -> {
                    item {
                        Group(header = "Branch & unduh", footer = "ZIP kode sumber disimpan di Download/GitPush. Unduhan tetap jalan walau aplikasi ditutup.") {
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
                    if (canEdit) item { EButton("+ File baru di " + (if (path.isEmpty()) "/" else "/$path"), kind = BK.Tinted) { newFile = true } }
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
                                    Modifier.fillMaxWidth().pressable(hl = true) { if (dir) path = f.s("path") else viewing = f }
                                        .padding(start = 16.dp, end = 12.dp, top = 11.dp, bottom = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (dir) Glyph(G.Folder, P.accent, 24.dp, filled = true) else Glyph(G.Doc, P.mute, 22.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        T(f.s("name"), 16, max = 1)
                                        if (!dir) T(fmt(f.optLong("size")), 12, color = P.mute, max = 1)
                                    }
                                    if (dir) Glyph(G.Next, P.mute.copy(.6f), 14.dp)
                                    else if (canEdit) ELink("Hapus", P.danger, size = 14) { del = f }
                                }
                                if (i != files.lastIndex) Sep(52.dp)
                            }
                        }
                    }
                }
                else -> {
                    val list = rels
                    if (list == null) item { LinearProgressIndicator(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill) }
                    else if (list.isEmpty()) item { T("Belum ada release di repository ini.", 14, color = P.mute, modifier = Modifier.padding(start = 6.dp)) }
                    else {
                        val latest = list.firstOrNull { !it.optBoolean("draft") && !it.optBoolean("prerelease") }?.s("id")
                        items(if (relAll) list else list.take(5)) { rel -> ReleaseCard(rel, full, rel.s("id") == latest) }
                        if (!relAll && list.size > 5) item { EButton("Tampilkan semua (${list.size})", kind = BK.Tinted) { relAll = true } }
                    }
                }
            }
        }
        TopBar(r.s("name"), collapsed, Modifier.align(Alignment.TopCenter),
            leading = { BackButton(if (path.isEmpty()) back else "Kembali") { up() } })
    }
}

@Composable
private fun ReleaseCard(rel: JSONObject, full: String, latest: Boolean) {
    val ctx = LocalContext.current
    val id = rel.s("id")
    var open by remember(id) { mutableStateOf(false) }
    val name = rel.s("name").ifEmpty { rel.s("tag_name") }
    val body = rel.s("body")
    val root = "https://raw.githubusercontent.com/$full/HEAD"
    val blocks = remember(id, body) { if (body.isBlank()) emptyList() else parseMd(body.take(60_000), "$root/", root) }
    val assets = rel.optJSONArray("assets")
    Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(22.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            T(name, 18, FontWeight.Bold, max = 2, modifier = Modifier.weight(1f, fill = false))
            if (latest) Chip("Terbaru", P.green)
            if (rel.optBoolean("prerelease")) Chip("Pre-release", P.orange)
            if (rel.optBoolean("draft")) Chip("Draft", P.mute)
        }
        val date = rel.s("published_at").ifEmpty { rel.s("created_at") }.take(10)
        T(listOf(rel.s("tag_name"), date, rel.optJSONObject("author")?.s("login")?.let { "@$it" }.orEmpty()).filter { it.isNotEmpty() }.joinToString(" · "), 12, color = P.mute, max = 2)
        if (blocks.isNotEmpty()) {
            val shown = if (open) blocks else blocks.take(10)
            shown.forEach { MdView(it) }
            if (blocks.size > 10) ELink(if (open) "Ringkas" else "Baca selengkapnya", size = 14) { open = !open }
        }
        if (assets != null && assets.length() > 0) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(P.fill)) {
                for (i in 0 until assets.length()) {
                    val a = assets.getJSONObject(i)
                    Row(
                        Modifier.fillMaxWidth().pressable(hl = true) { openUrl(ctx, a.s("browser_download_url")) }.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Glyph(G.Doc, P.accent, 20.dp); Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            T(a.s("name"), 14, FontWeight.Medium, max = 1)
                            T(fmt(a.optLong("size")) + " · " + kfmt(a.optInt("download_count")) + " unduhan", 12, color = P.mute, max = 1)
                        }
                        T("Unduh", 13, FontWeight.SemiBold, P.accent, max = 1)
                    }
                    if (i != assets.length() - 1) Sep(42.dp)
                }
            }
        }
        ELink("Buka di GitHub ↗", size = 13) { openUrl(ctx, rel.s("html_url")) }
    }
}

@Composable
private fun Chip(text: String, c: Color) =
    Box(Modifier.clip(CircleShape).background(c.copy(.15f)).padding(horizontal = 9.dp, vertical = 4.dp)) {
        T(text, 11, FontWeight.SemiBold, c, max = 1)
    }
