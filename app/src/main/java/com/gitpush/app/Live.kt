package com.gitpush.app

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.math.PI
import kotlin.math.sin

private enum class St { Idle, Work, Done, Fail }

private fun stateOf(o: JSONObject): St = when {
    o.s("status") == "in_progress" -> St.Work
    o.s("status") != "completed" -> St.Idle
    o.s("conclusion") in listOf("success", "skipped", "neutral") -> St.Done
    else -> St.Fail
}

@Composable
private fun stColor(s: St): Color = when (s) { St.Idle -> P.mute; St.Work -> P.accent; St.Done -> P.green; St.Fail -> P.danger }

/** Kantor AI: empat agen yang statusnya mengikuti proses push dan GitHub Actions yang asli. */
@Composable
fun LiveTab(repos: List<JSONObject>, vm: PushVM) {
    val full = vm.repo.ifEmpty { repos.maxByOrNull { it.s("pushed_at") }?.s("full_name") ?: "" }
    var run by remember(full) { mutableStateOf<JSONObject?>(null) }
    var jobs by remember(full) { mutableStateOf(listOf<JSONObject>()) }
    var note by remember(full) { mutableStateOf("Menghubungkan…") }
    // polling langsung ke GitHub selama halaman ini terbuka
    LaunchedEffect(full) {
        while (full.isNotEmpty()) {
            try {
                val (r, j) = withContext(Dispatchers.IO) {
                    val r = Api.lastRun(full)
                    r to (if (r != null) Api.jobs(full, r.getLong("id")) else emptyList())
                }
                run = r; jobs = j
                note = if (r == null) "Repo ini belum punya GitHub Actions." else ""
            } catch (c: kotlinx.coroutines.CancellationException) { throw c }
            catch (e: Exception) { note = e.message ?: "Gagal memuat" }
            delay(if (vm.busy || run?.s("status") != "completed") 4000L else 15000L)
        }
    }

    val build = run?.let { stateOf(it) } ?: St.Idle
    val pushFail = vm.summary.startsWith("Push gagal")
    val scan = when { vm.busy && vm.done == 0 -> St.Work; vm.busy || vm.summary.isNotEmpty() -> St.Done; else -> St.Idle }
    val upload = when { vm.busy && vm.done in 1 until vm.total -> St.Work; pushFail -> St.Fail; vm.summary.isNotEmpty() || (vm.busy && vm.done >= vm.total) -> St.Done; else -> St.Idle }
    val commit = when { vm.busy && vm.total > 0 && vm.done >= vm.total -> St.Work; vm.log.any { it.text.startsWith("Commit gagal") } -> St.Fail; vm.resultUrl.isNotEmpty() -> St.Done; else -> St.Idle }
    val agents = listOf(
        Triple("Pemindai", "Membaca isi repo", scan),
        Triple("Kurir", if (vm.total > 0) "${vm.done}/${vm.total} file" else "Mengunggah file", upload),
        Triple("Penyusun", "Membuat commit", commit),
        Triple("Pembangun", run?.s("name")?.ifEmpty { null } ?: "GitHub Actions", build)
    )
    val tick = rememberInfiniteTransition(label = "office")
    val ph = tick.animateFloat(0f, (2 * PI).toFloat(), infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "ph")

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = statusTop(), bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { LargeTitle("Kantor AI", full.ifEmpty { "Belum ada repo" }) }
        item(key = "office") {
            val colors = listOf(Color(0xFF4C8DF6), Color(0xFFF0883E), Color(0xFFA371F7), P.accent)
            Office3D(agents.mapIndexed { n, (name, _, st) -> Worker(name, if (st == St.Fail) P.danger else colors[n], st == St.Work, st == St.Done) })
        }
        item(key = "status") {
            Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(rad(26))).padding(horizontal = 18.dp, vertical = 8.dp)) {
                agents.forEach { (name, task, st) ->
                    Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            T(name, 14, FontWeight.Bold, max = 1)
                            T(task, 12, color = P.mute, max = 1)
                        }
                        T(when (st) { St.Idle -> "Menunggu"; St.Work -> "Bekerja"; St.Done -> "Selesai"; St.Fail -> "Gagal" }, 12, FontWeight.Bold, stColor(st), max = 1)
                    }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(rad(26))).padding(18.dp).animateContentSize()) {
                T("Proses build", 17, FontWeight.Bold)
                if (note.isNotEmpty()) T(note, 13, color = P.mute, modifier = Modifier.padding(top = 6.dp))
                jobs.forEach { job ->
                    T(job.s("name"), 14, FontWeight.Bold, stColor(stateOf(job)), max = 1, modifier = Modifier.padding(top = 12.dp))
                    val steps = job.optJSONArray("steps")
                    for (k in 0 until (steps?.length() ?: 0)) {
                        val step = steps!!.getJSONObject(k)
                        val s = stateOf(step)
                        val c = stColor(s)
                        Row(Modifier.padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                            Canvas(Modifier.size(10.dp)) {
                                drawCircle(c, alpha = if (s == St.Work) .55f + .45f * sin(ph.value) else 1f)
                            }
                            Spacer(Modifier.width(10.dp))
                            T(step.s("name"), 13, color = if (s == St.Idle) P.mute else P.ink, max = 1)
                        }
                    }
                }
            }
        }
        if (vm.log.isNotEmpty()) item {
            Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(rad(26))).padding(18.dp).animateContentSize()) {
                T("Aktivitas push", 17, FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                vm.log.takeLast(8).forEach { T(it.text, 12, color = if (it.ok) P.mute else P.danger, family = Mono, max = 1) }
            }
        }
    }
}
