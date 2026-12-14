package com.gitpush.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// =====================================================================
//  Profil pengguna GitHub (siapa pun): foto, bio, statistik, README profil
//  (repo <login>/<login>), semua project, lalu buka project untuk lihat README,
//  gambar/GIF, berkas, release, dan (bila punya izin) edit file. Sinkron live 20 dtk.
// =====================================================================

object Nav { var user by mutableStateOf<String?>(null) }

private val clock = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

@Composable
fun UserRow(u: JSONObject, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().glass(RoundedCornerShape(22.dp)).pressable(hl = true, onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(u.s("avatar_url"), 0, u.s("login"), 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            T(u.s("login"), 17, FontWeight.Bold, max = 1)
            T(if (u.s("type") == "Organization") "Organisasi" else "Pengguna", 13, color = P.mute, max = 1)
        }
        Glyph(G.Next, P.mute.copy(.6f), 14.dp)
    }
}

@Composable
private fun ProjectCard(r: JSONObject, onClick: () -> Unit) {
    val lang = r.s("language")
    Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(22.dp)).pressable(hl = true, onClick = onClick).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Glyph(if (r.optBoolean("private")) G.Lock else G.Folder, P.accent, 20.dp, filled = true)
            Spacer(Modifier.width(8.dp))
            T(r.s("name"), 17, FontWeight.Bold, max = 1, modifier = Modifier.weight(1f, fill = false))
            if (r.optBoolean("fork")) {
                Spacer(Modifier.width(8.dp))
                Box(Modifier.clip(CircleShape).background(P.fill).padding(horizontal = 8.dp, vertical = 3.dp)) { T("Fork", 11, FontWeight.Medium, P.mute, max = 1) }
            }
            if (r.optBoolean("archived")) {
                Spacer(Modifier.width(8.dp))
                Box(Modifier.clip(CircleShape).background(P.orange.copy(.15f)).padding(horizontal = 8.dp, vertical = 3.dp)) { T("Arsip", 11, FontWeight.Medium, P.orange, max = 1) }
            }
        }
        val d = r.s("description")
        if (d.isNotEmpty()) T(d, 14, lh = 19f, max = 3, modifier = Modifier.padding(top = 8.dp))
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
            val upd = r.s("pushed_at").take(10)
            if (upd.isNotEmpty()) T(upd, 12, color = P.mute, max = 1)
        }
    }
}

@Composable
fun UserScreen(login: String, close: () -> Unit) {
    val ctx = LocalContext.current
    var info by remember(login) { mutableStateOf<JSONObject?>(null) }
    var repos by remember(login) { mutableStateOf<List<JSONObject>?>(null) }
    var err by remember(login) { mutableStateOf("") }
    var rdRaw by remember(login) { mutableStateOf<String?>(null) }
    var rd by remember(login) { mutableStateOf(listOf<MdB>()) }
    var rdAll by remember(login) { mutableStateOf(false) }
    var sec by remember(login) { mutableIntStateOf(0) }       // 0 README profil, 1 project
    var sel by remember(login) { mutableStateOf<JSONObject?>(null) }
    var q by remember(login) { mutableStateOf("") }
    var tick by remember(login) { mutableIntStateOf(0) }
    var synced by remember(login) { mutableStateOf("") }

    BackHandler(enabled = sel == null) { close() }

    LaunchedEffect(login) { while (true) { delay(20_000); tick++ } }
    LaunchedEffect(login, tick) {
        runCatching { withContext(Dispatchers.IO) { Api.user(login) } }
            .onSuccess { info = it; err = ""; synced = clock.format(Date()) }
            .onFailure { if (info == null) err = it.message ?: "Gagal memuat profil" }
        runCatching { withContext(Dispatchers.IO) { Api.userRepos(login) } }.onSuccess { repos = it }
        val root = "https://raw.githubusercontent.com/$login/$login/HEAD"
        val t = runCatching { withContext(Dispatchers.IO) { Api.readmeAuto("$login/$login") } }.getOrNull()
        if (t != null && t != rdRaw) {
            rdRaw = t
            rd = if (t.isBlank()) emptyList() else withContext(Dispatchers.Default) { parseMd(t.take(120_000), "$root/", root) }
        }
    }

    Box(Modifier.fillMaxSize().background(P.bg)) {
        val s = sel
        if (s != null) {
            RepoDetail(s, "@$login") { sel = null }
        } else {
            val st = rememberLazyListState()
            val thr = with(androidx.compose.ui.platform.LocalDensity.current) { 36.dp.toPx() }
            val collapsed by remember { derivedStateOf { st.firstVisibleItemIndex > 0 || st.firstVisibleItemScrollOffset > thr } }
            val u = info
            val list = remember(repos, q) { (repos ?: emptyList()).filter { it.s("name").contains(q, true) || it.s("description").contains(q, true) } }
            LazyColumn(
                Modifier.fillMaxSize(), state = st,
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = statusTop(), bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(26.dp)).padding(vertical = 22.dp, horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Avatar(u?.s("avatar_url") ?: "", tick, login, 92.dp)
                        Spacer(Modifier.height(12.dp))
                        val shown = u?.s("name").orEmpty().ifEmpty { login }
                        T(shown, 24, FontWeight.Bold, ls = -0.3f, align = TextAlign.Center, max = 2)
                        T("@$login", 15, color = P.accent, max = 1)
                        val bio = u?.s("bio").orEmpty()
                        if (bio.isNotEmpty()) T(bio, 15, color = P.mute, lh = 21f, align = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
                        val facts = listOfNotNull(
                            u?.s("company")?.takeIf { it.isNotEmpty() },
                            u?.s("location")?.takeIf { it.isNotEmpty() },
                            u?.s("blog")?.takeIf { it.isNotEmpty() },
                            u?.s("email")?.takeIf { it.isNotEmpty() },
                            u?.s("twitter_username")?.takeIf { it.isNotEmpty() }?.let { "@$it di X" },
                            u?.s("created_at")?.take(10)?.takeIf { it.isNotEmpty() }?.let { "Bergabung $it" }
                        )
                        facts.forEach { T(it, 13, color = P.mute, align = TextAlign.Center, max = 2, modifier = Modifier.padding(top = 3.dp)) }
                        Spacer(Modifier.height(12.dp))
                        LivePill(synced)
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth().glass(RoundedCornerShape(22.dp)).height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                        Stat(u?.optInt("public_repos") ?: 0, "repo", Modifier.weight(1f))
                        Box(Modifier.width(0.5.dp).fillMaxHeight().padding(vertical = 12.dp).background(P.rule))
                        Stat(u?.optInt("followers") ?: 0, "pengikut", Modifier.weight(1f))
                        Box(Modifier.width(0.5.dp).fillMaxHeight().padding(vertical = 12.dp).background(P.rule))
                        Stat(u?.optInt("following") ?: 0, "mengikuti", Modifier.weight(1f))
                        Box(Modifier.width(0.5.dp).fillMaxHeight().padding(vertical = 12.dp).background(P.rule))
                        Stat(u?.optInt("public_gists") ?: 0, "gist", Modifier.weight(1f))
                    }
                }
                if (err.isNotEmpty()) item { T(err, 13, color = P.danger, modifier = Modifier.padding(start = 6.dp)) }
                item { ELink("Buka di GitHub ↗") { openUrl(ctx, u?.s("html_url")?.ifEmpty { null } ?: "https://github.com/$login") } }
                item { Seg(listOf("README profil", "Project" + (repos?.size?.let { " $it" } ?: "")), sec) { sec = it } }
                if (sec == 0) {
                    if (rdRaw == null) item { LinearProgressIndicator(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill) }
                    else if (rd.isEmpty()) item {
                        T("$login belum punya README profil (repo bernama $login).", 14, color = P.mute, modifier = Modifier.padding(start = 6.dp))
                    }
                    items(if (rdAll) rd else rd.take(80)) { b -> Box(Modifier.padding(horizontal = 6.dp)) { MdView(b) } }
                    if (!rdAll && rd.size > 80) item { EButton("Tampilkan README lengkap", kind = BK.Tinted) { rdAll = true } }
                } else {
                    item { SearchBar(q, { q = it }, hint = "Cari project") }
                    if (repos == null) item { LinearProgressIndicator(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill) }
                    else if (list.isEmpty()) item { T("Tidak ada project.", 14, color = P.mute, modifier = Modifier.padding(start = 6.dp)) }
                    items(list, key = { it.s("full_name") }) { r -> ProjectCard(r) { sel = r } }
                }
            }
            TopBar("@$login", collapsed, Modifier.align(Alignment.TopCenter), leading = { BackButton("Kembali") { close() } })
        }
    }
}
