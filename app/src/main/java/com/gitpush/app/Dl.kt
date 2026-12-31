package com.gitpush.app

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Unduh project (ZIP kode sumber) dari GitHub ke folder Download/Push.
 * Berjalan di scope proses + PushService (foreground), jadi lanjut walau aplikasi ditutup.
 */
object Dl {
    var busy by mutableStateOf(false)
    var name by mutableStateOf("")          // owner/repo yang sedang / terakhir diunduh
    var prog by mutableFloatStateOf(0f)     // 0..1, -1 = ukuran tidak diketahui
    var summary by mutableStateOf("")
    var ok by mutableStateOf(false)

    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()

    fun start(ctx: Context, full: String, branch: String) {
        if (busy) return
        val app = ctx.applicationContext
        busy = true; name = full; prog = 0f; summary = ""; ok = false
        runCatching { ContextCompat.startForegroundService(app, Intent(app, PushService::class.java)) }
        Push.scope.launch {
            try {
                val saved = withContext(Dispatchers.IO) { download(app, full, branch) }
                summary = "Tersimpan di $saved"; ok = true
            } catch (x: Exception) {
                summary = "Unduhan $full gagal: ${x.message ?: "kesalahan tak dikenal"}"; ok = false
            } finally { busy = false }
        }
    }

    private fun download(ctx: Context, full: String, branch: String): String {
        val enc = branch.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }
        val b = Request.Builder().url("https://api.github.com/repos/$full/zipball/$enc")
            .header("Accept", "application/vnd.github+json")
        if (Api.token.isNotEmpty()) b.header("Authorization", "Bearer ${Api.token}")
        val fname = (full.replace('/', '-') + "-" + branch.replace('/', '-')).replace(Regex("[^A-Za-z0-9._-]"), "_") + ".zip"
        http.newCall(b.build()).execute().use { res ->
            if (!res.isSuccessful) throw Exception(if (res.code == 404) "repo/branch tidak ditemukan" else "HTTP ${res.code}")
            val body = res.body ?: throw Exception("respons kosong")
            val total = body.contentLength()
            var written = 0L; var last = 0L
            fun copy(out: java.io.OutputStream) {
                body.byteStream().use { inp ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = inp.read(buf); if (n < 0) break
                        out.write(buf, 0, n); written += n
                        val now = System.nanoTime()
                        if (now - last > 150_000_000L) { last = now; prog = if (total > 0) (written.toFloat() / total).coerceIn(0f, 1f) else -1f }
                    }
                }
            }
            val where: String
            if (Build.VERSION.SDK_INT >= 29) {
                val cv = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fname)
                    put(MediaStore.Downloads.MIME_TYPE, "application/zip")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Push")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv) ?: throw Exception("tidak bisa membuat file di Download")
                try {
                    ctx.contentResolver.openOutputStream(uri)!!.use { copy(it) }
                    ctx.contentResolver.update(uri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
                } catch (e: Exception) { runCatching { ctx.contentResolver.delete(uri, null, null) }; throw e }
                where = "Download/Push/$fname"
            } else {
                val dir = File(ctx.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "Push").apply { mkdirs() }
                val f = File(dir, fname)
                try { f.outputStream().use { copy(it) } } catch (e: Exception) { f.delete(); throw e }
                where = f.absolutePath
            }
            prog = 1f
            return "$where (${fmt(written)})"
        }
    }
}
