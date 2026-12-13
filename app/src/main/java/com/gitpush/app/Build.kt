package com.gitpush.app

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipInputStream

/** Status build terbaru + tombol unduh APK hasil GitHub Actions. */
@Composable
fun BuildCard(full: String, branch: String) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var run by remember(full, branch) { mutableStateOf<JSONObject?>(null) }
    var arts by remember(full, branch) { mutableStateOf(listOf<JSONObject>()) }
    var info by remember(full, branch) { mutableStateOf("Memeriksa build…") }
    var busy by remember(full, branch) { mutableStateOf(0L) }
    var err by remember(full, branch) { mutableStateOf("") }

    // Cek ulang tiap 10 detik selama kartu terlihat
    LaunchedEffect(full, branch) {
        while (true) {
            try {
                val r = withContext(Dispatchers.IO) { Api.latestRun(full, branch) }
                if (r == null) {
                    run = null; arts = emptyList(); info = "Belum ada build."
                } else {
                    val done = r.s("status") == "completed"
                    val ok = r.s("conclusion") == "success"
                    arts = if (done && ok) withContext(Dispatchers.IO) { Api.artifacts(full, r.getLong("id")) } else emptyList()
                    run = r
                    info = when {
                        !done -> "Sedang build… tunggu sebentar."
                        !ok -> "Build gagal."
                        arts.isEmpty() -> "Build sukses, tapi tidak ada artifact."
                        else -> "Build sukses. APK siap diunduh."
                    }
                }
            } catch (e: Exception) { info = "Gagal cek build: ${e.message}" }
            delay(10_000)
        }
    }

    Column(
        Modifier.fillMaxWidth().glass(RoundedCornerShape(20.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        T("Hasil Build" + (run?.let { " #${it.optInt("run_number")}" } ?: ""), 17, FontWeight.Bold)
        T(info, 13, color = P.mute)
        arts.forEach { a ->
            val id = a.getLong("id")
            EButton(
                if (busy == id) "Mengunduh…" else "Unduh & pasang ${a.s("name")} (${fmt(a.optLong("size_in_bytes"))})",
                enabled = busy == 0L
            ) {
                scope.launch {
                    busy = id; err = ""
                    try {
                        val apk = withContext(Dispatchers.IO) { downloadApk(ctx, full, id) }
                        installApk(ctx, apk)
                    } catch (e: Exception) { err = e.message ?: "Gagal mengunduh" }
                    busy = 0L
                }
            }
        }
        if (err.isNotEmpty()) T(err, 13, color = P.danger)
        run?.let { r -> ELink("Buka di GitHub ↗") { openUrl(ctx, r.s("html_url")) } }
    }
}

/** Artifact GitHub selalu berbentuk ZIP, jadi APK di dalamnya diekstrak dulu. */
private fun downloadApk(ctx: Context, full: String, id: Long): File {
    val dir = File(ctx.cacheDir, "apk").apply { deleteRecursively(); mkdirs() }
    val zip = File(dir, "artifact.zip")
    Api.download(full, id, zip)
    val apk = File(dir, "build.apk")
    var found = false
    ZipInputStream(zip.inputStream().buffered()).use { z ->
        while (!found) {
            val e = z.nextEntry ?: break
            if (e.name.endsWith(".apk", true)) {
                apk.outputStream().use { z.copyTo(it) }
                found = true
            }
        }
    }
    zip.delete()
    if (!found) throw Exception("Tidak ada file APK di artifact ini")
    return apk
}

private fun installApk(ctx: Context, apk: File) {
    val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", apk)
    ctx.startActivity(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}
