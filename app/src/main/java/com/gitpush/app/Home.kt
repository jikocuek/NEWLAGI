package com.gitpush.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Dashboard: ringkasan, aksi cepat, build terakhir, repo terbaru, dan bahasa. */
@Composable
fun HomeTab(
    u: JSONObject, rev: Int, repos: List<JSONObject>, loading: Boolean, err: String, synced: String, reload: () -> Unit,
    onBrowse: (JSONObject) -> Unit, onPush: (JSONObject?) -> Unit, onCreate: () -> Unit, onRepos: () -> Unit,
    upd: UpdateInfo?, onUpdate: () -> Unit
) {
    val recent = remember(repos) { repos.sortedByDescending { it.s("pushed_at") } }
    val pub = remember(repos) { repos.count { !it.optBoolean("private") } }
    val kb = remember(repos) { repos.sumOf { it.optLong("size") } }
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
                    .onFailure { failed = it.message ?: "Gagal memuat"; checked = true }
            }
            // lebih sering selama build masih berjalan
            val running = run?.let { it.s("status") != "completed" } == true
            delay(if (running) 8_000L else 40_000L)
        }
    }
    val name = u.s("name").ifEmpty { u.s("login") }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().rubberBand().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.reveal(0), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                T("Halo, $name", 24, FontWeight.Bold, max = 1)
                LivePill(synced)
            }
            Avatar(u.s("avatar_url"), rev, name, 44.dp)
        }
        if (loading) Loader(Modifier.fillMaxWidth().height(3.dp))
        if (err.isNotEmpty()) {
            T(err, 13, color = P.danger)
            ELink("Coba lagi") { reload() }
        }
        if (upd != null) EButton("Pembaruan tersedia · build ${upd.code}", kind = BK.Tinted) { onUpdate() }

        Row(Modifier.reveal(1), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile("${countUp(repos.size)}", "Repositori", Modifier.weight(1f))
            Tile("${countUp(pub)}", "Publik", Modifier.weight(1f))
        }
        Row(Modifier.reveal(2), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile("${countUp(repos.size - pub)}", "Privat", Modifier.weight(1f))
            Tile(fmt(kb * 1024), "Ukuran total", Modifier.weight(1f))
        }
        Row(Modifier.reveal(3), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EButton("Push file", Modifier.weight(1f)) { onPush(null) }
            EButton("Repo baru", Modifier.weight(1f), BK.Tinted) { onCreate() }
        }

        if (last.isNotEmpty()) Group(header = "Build terakhir", modifier = Modifier.reveal(4)) {
            val r = run
            if (failed.isNotEmpty()) Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                T("Gagal memuat build: $failed", 13, color = P.danger, modifier = Modifier.weight(1f))
                ELink("Coba lagi", size = 13) { tick++ }
            }
            if (r == null) { if (failed.isEmpty()) T(if (checked) "Belum ada run GitHub Actions di $last." else "Memeriksa…", 13, color = P.mute, modifier = Modifier.padding(14.dp)) }
            else {
                val done = r.s("status") == "completed"
                val ok = r.s("conclusion") == "success"
                val skipped = r.s("conclusion") in listOf("cancelled", "skipped", "neutral")
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(if (!done || skipped) P.orange else if (ok) P.green else P.danger))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        T(if (!done) "Sedang berjalan" else if (ok) "Build berhasil" else if (r.s("conclusion") == "cancelled") "Build dibatalkan" else if (skipped) "Build dilewati" else "Build gagal (${r.s("conclusion")})", 15, FontWeight.SemiBold)
                        T("$last · ${ago(r.s("created_at"))}", 12, color = P.mute, max = 1)
                    }
                    ELink("Cek", size = 13) { tick++ }
                }
                if (done && !skipped) RunActions(last, r.optLong("id"), ok)
            }
        }

        if (recent.isNotEmpty()) Group(header = "Repo terbaru", modifier = Modifier.reveal(5)) {
            recent.take(4).forEachIndexed { i, r ->
                if (i > 0) Sep()
                ListRow(r.s("name"), sub = ago(r.s("pushed_at")), onClick = { onBrowse(r) },
                    trailing = { ELink("Push", size = 13) { onPush(r) } })
            }
            Sep()
            Box(Modifier.padding(horizontal = 12.dp)) { ELink("Lihat semua repo") { onRepos() } }
        }

        if (langs.isNotEmpty()) Group(header = "Bahasa", modifier = Modifier.reveal(6)) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val top = langs.first().value.toFloat()
                langs.forEach { e ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        T(e.key, 13, max = 1, modifier = Modifier.width(92.dp))
                        Box(Modifier.weight(1f)) {
                            Box(Modifier.fillMaxWidth(e.value / top).height(8.dp).clip(CircleShape).background(langColor(e.key)))
                        }
                        Spacer(Modifier.width(8.dp))
                        T("${e.value}", 12, color = P.mute)
                    }
                }
            }
        }
    }
}

@Composable
private fun Tile(value: String, label: String, modifier: Modifier) =
    Column(modifier.glass(RoundedCornerShape(rad(14))).padding(14.dp)) {
        T(value, 22, FontWeight.Bold, max = 1)
        T(label, 12, color = P.mute, max = 1)
    }
