package com.gitpush.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.ZipInputStream

private val stamp = Regex("^\\d{4}-\\d\\d-\\d\\dT[\\d:.]+Z ?")
private val ansi = Regex("\u001B\\[[0-9;]*m")
private val bad = Regex("(^e: )|(\\berror\\b)|FAILURE|What went wrong|Unresolved|Exception|##\\[error\\]", RegexOption.IGNORE_CASE)

/** Baris error dan ekor log dari job yang gagal pada satu run. */
private fun errorLog(full: String, runId: Long): String {
    val job = Api.jobs(full, runId).firstOrNull { it.s("conclusion") !in listOf("success", "skipped", "") }
        ?: return "Tidak ada job yang gagal."
    var step = ""
    job.optJSONArray("steps")?.let { a ->
        for (i in 0 until a.length()) if (a.getJSONObject(i).s("conclusion") == "failure") { step = a.getJSONObject(i).s("name"); break }
    }
    val lines = Api.jobLog(full, job.optLong("id")).lines().map { it.replace(stamp, "").replace(ansi, "") }
    val hits = lines.filter { bad.containsMatchIn(it) }.distinct().take(40)
    return buildString {
        append("Job: ").append(job.s("name")).append('\n')
        if (step.isNotEmpty()) append("Step: ").append(step).append('\n')
        if (hits.isNotEmpty()) append("\n== Baris error ==\n").append(hits.joinToString("\n")).append('\n')
        append("\n== Akhir log ==\n").append(lines.takeLast(40).joinToString("\n"))
    }
}

/** Unduh artifact run, ambil APK pertama di dalamnya. */
private fun fetchApk(ctx: Context, full: String, runId: Long): File {
    val all = Api.artifacts(full, runId).filter { !it.optBoolean("expired") }
    val art = all.firstOrNull { it.s("name").contains("apk", true) } ?: all.firstOrNull()
        ?: throw Exception("Run ini tidak punya artifact (atau sudah kedaluwarsa).")
    val dir = File(ctx.cacheDir, "updates").apply { mkdirs() }
    val zip = File(dir, "artifact-$runId.zip")
    val apk = File(dir, "actions-$runId.apk")
    try {
        Api.download(art.s("archive_download_url"), zip)
        ZipInputStream(zip.inputStream().buffered()).use { z ->
            while (true) {
                val e = z.nextEntry ?: break
                if (!e.isDirectory && e.name.endsWith(".apk", true)) {
                    apk.outputStream().use { z.copyTo(it) }
                    return apk
                }
            }
        }
        throw Exception("Tidak ada file APK di artifact.")
    } finally { zip.delete() }
}

/** Tombol untuk run yang sudah selesai: pasang APK bila berhasil, lihat error bila gagal. */
@Composable
fun RunActions(full: String, runId: Long, success: Boolean) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember(runId) { mutableStateOf(false) }
    var msg by remember(runId) { mutableStateOf("") }
    var log by remember(runId) { mutableStateOf<String?>(null) }
    var apk by remember(runId) { mutableStateOf<File?>(null) }

    if (success) {
        var hasFile by remember(full, runId) { mutableStateOf<Boolean?>(null) }
        LaunchedEffect(full, runId) {
            // bila pengecekan gagal, tombol tetap ditampilkan
            hasFile = runCatching { withContext(Dispatchers.IO) { Api.artifacts(full, runId).any { !it.optBoolean("expired") } } }.getOrDefault(true)
        }
        if (hasFile != true) return
    }

    Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        EButton(
            if (busy) "Memuat…" else if (!success) "Lihat error" else if (apk != null) "Pasang sekarang" else "Unduh dan pasang APK",
            kind = if (success) BK.Primary else BK.Danger, enabled = !busy
        ) {
            val ready = apk?.takeIf { it.exists() }
            if (ready != null) { if (!Updater.install(ctx, ready)) msg = "Izinkan pemasangan, lalu ketuk lagi." }
            else scope.launch {
                busy = true; msg = ""
                try {
                    if (success) {
                        val f = withContext(Dispatchers.IO) { fetchApk(ctx, full, runId) }
                        apk = f
                        if (!Updater.install(ctx, f)) msg = "Izinkan pemasangan, lalu ketuk lagi."
                    } else log = withContext(Dispatchers.IO) { errorLog(full, runId) }
                } catch (e: Exception) { msg = e.message ?: "Gagal" }
                catch (e: OutOfMemoryError) { msg = "Log atau file terlalu besar. Buka di GitHub." }
                busy = false
            }
        }
        if (msg.isNotEmpty()) T(msg, 13, color = P.danger)
    }

    log?.let { text ->
        EDialog({ log = null }, sheet = true) {
            T("Log error", 18, FontWeight.Bold)
            EButton("Salin log", kind = BK.Tinted) {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("log", text))
                toast(ctx, "Log disalin")
            }
            T(text, 11, family = Mono, lh = 15f)
        }
    }
}
