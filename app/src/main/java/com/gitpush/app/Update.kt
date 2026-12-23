package com.gitpush.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class UpdateInfo(val code: Long, val title: String, val notes: String, val apkUrl: String, val size: Long)

/**
 * Pembaruan dari GitHub Releases.
 * APK baru memakai applicationId dan tanda tangan (keystore) yang sama, jadi Android memasangnya
 * sebagai upgrade di tempat: aplikasi lama diganti, data dan login tetap, tidak ada dua aplikasi kembar.
 */
object Updater {
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(60, TimeUnit.SECONDS).build()

    fun currentCode(ctx: Context): Long =
        PackageInfoCompat.getLongVersionCode(ctx.packageManager.getPackageInfo(ctx.packageName, 0))

    /** null = sudah versi terbaru. */
    fun check(ctx: Context, repo: String): UpdateInfo? {
        val r = repo.trim().trim('/')
        if (!Regex("^[\\w.-]+/[\\w.-]+$").matches(r)) throw Exception("Format sumber harus pemilik/nama-repo")
        val b = Request.Builder().url("https://api.github.com/repos/$r/releases/latest")
            .header("Accept", "application/vnd.github+json")
        if (Api.token.isNotEmpty()) b.header("Authorization", "Bearer ${Api.token}")
        http.newCall(b.build()).execute().use { res ->
            val body = res.body?.string() ?: ""
            if (res.code == 404) throw Exception("Belum ada Release di $r, atau token tidak punya akses.")
            if (!res.isSuccessful) {
                val m = runCatching { JSONObject(body).optString("message") }.getOrDefault("")
                throw Exception("${res.code} $m")
            }
            val j = JSONObject(body)
            val tag = j.s("tag_name")
            val code = Regex("(\\d+)\\s*$").find(tag)?.value?.toLongOrNull() ?: 0L
            val assets = j.optJSONArray("assets")
            var apk: JSONObject? = null
            if (assets != null) for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                if (a.s("name").endsWith(".apk", true)) { apk = a; break }
            }
            if (apk == null) throw Exception("Release $tag tidak berisi file APK.")
            if (code <= currentCode(ctx)) return null
            return UpdateInfo(code, j.s("name").ifEmpty { tag }, j.s("body"), apk.s("url"), apk.optLong("size"))
        }
    }

    /** Unduh ke cache dengan nama berbeda tiap build; file .part baru dipakai bila lengkap. */
    fun download(ctx: Context, info: UpdateInfo, onProgress: (Float) -> Unit): File {
        val dir = File(ctx.cacheDir, "updates").apply { mkdirs() }
        val out = File(dir, "Kodex-b${info.code}.apk")
        dir.listFiles()?.forEach { if (it.name != out.name) it.delete() }
        if (out.exists() && out.length() > 100_000 && (info.size <= 0 || out.length() == info.size)) {
            onProgress(1f); return out
        }
        val part = File(dir, out.name + ".part"); part.delete()
        val b = Request.Builder().url(info.apkUrl).header("Accept", "application/octet-stream")
        if (Api.token.isNotEmpty()) b.header("Authorization", "Bearer ${Api.token}")
        http.newCall(b.build()).execute().use { res ->
            if (!res.isSuccessful) throw Exception("Unduh gagal (${res.code})")
            val body = res.body ?: throw Exception("Respons kosong")
            val total = body.contentLength().takeIf { it > 0 } ?: info.size
            body.byteStream().use { inp ->
                part.outputStream().use { o ->
                    val buf = ByteArray(64 * 1024)
                    var done = 0L; var last = 0L
                    while (true) {
                        val n = inp.read(buf)
                        if (n < 0) break
                        o.write(buf, 0, n); done += n
                        val now = System.nanoTime()
                        if (total > 0 && now - last > 80_000_000L) {
                            last = now
                            onProgress((done.toFloat() / total).coerceIn(0f, 1f))
                        }
                    }
                }
            }
        }
        if (part.length() < 100_000) { part.delete(); throw Exception("File unduhan tidak valid") }
        out.delete(); part.renameTo(out)
        onProgress(1f)
        return out
    }

    /** false = izin "pasang aplikasi dari sumber ini" belum diberikan (layar izin dibuka). */
    fun install(ctx: Context, f: File): Boolean {
        if (!ctx.packageManager.canRequestPackageInstalls()) {
            ctx.startActivity(
                Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${ctx.packageName}"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
            return false
        }
        val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fp", f)
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        )
        return true
    }
}

// =====================================================================
//  Layar Pembaruan (full screen)
// =====================================================================

@Composable
fun UpdateScreen(login: String, close: () -> Unit) {
    BackHandler { close() }
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var st by remember { mutableIntStateOf(0) }   // 0 cek, 1 terbaru, 2 tersedia, 3 unduh, 4 siap, 5 galat
    var info by remember { mutableStateOf<UpdateInfo?>(null) }
    var prog by remember { mutableFloatStateOf(0f) }
    var msg by remember { mutableStateOf("") }
    var file by remember { mutableStateOf<File?>(null) }
    val repo = Cfg.updateRepo.ifBlank { "$login/NEWLAGI" }
    val cur = remember { runCatching { Updater.currentCode(ctx) }.getOrDefault(0L) }
    val scroll = rememberScrollState()
    val thr = with(LocalDensity.current) { 36.dp.toPx() }
    val collapsed by remember { derivedStateOf { scroll.value > thr } }
    val top = statusTop()

    fun check() {
        scope.launch {
            st = 0; msg = ""
            try {
                val r = withContext(Dispatchers.IO) { Updater.check(ctx, repo) }
                info = r; st = if (r == null) 1 else 2
            } catch (e: Exception) {
                msg = e.message ?: "Gagal memeriksa"
                st = 5
            }
        }
    }

    fun download() {
        val i = info ?: return
        scope.launch {
            st = 3; prog = 0f; msg = ""
            try {
                val f = withContext(Dispatchers.IO) { Updater.download(ctx, i) { prog = it } }
                file = f; st = 4
                if (!Updater.install(ctx, f)) {
                    msg = "Izinkan Kodex memasang aplikasi, kembali ke sini, lalu tekan Pasang."
                }
            } catch (e: Exception) {
                msg = e.message ?: "Gagal mengunduh"
                st = 5
            }
        }
    }

    LaunchedEffect(Unit) { check() }

    Box(Modifier.fillMaxSize().background(P.bg)) {
        Column(
            Modifier
                .fillMaxSize()
                .rubberBand().verticalScroll(scroll)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(Modifier.height(top - 12.dp))

            // Header hero
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(rad(28)))
                    .background(Brush.linearGradient(listOf(P.green, P.accent)))
                    .padding(22.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(rad(18)))
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Glyph(G.Up, Color.White, 28.dp)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        T("Pembaruan", 24, FontWeight.Bold, Color.White, ls = -0.4f, max = 1)
                        T("Versi $APP_VER · build $cur", 14, color = Color.White.copy(0.85f), max = 1)
                    }
                }
                Spacer(Modifier.height(14.dp))
                T(
                    "Sumber: $repo",
                    13,
                    color = Color.White.copy(0.8f),
                    max = 1
                )
            }

            // Status card
            Group(header = "Status") {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (st) {
                        0 -> {
                            Loader(modifier = Modifier.fillMaxWidth().clip(CircleShape))
                            T(
                                "Memeriksa rilis terbaru…",
                                15,
                                color = P.mute,
                                align = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        1 -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(P.green.copy(0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Glyph(G.Check, P.green, 22.dp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    T("Sudah versi terbaru", 17, FontWeight.SemiBold)
                                    T("Tidak ada pembaruan yang tersedia", 13, color = P.mute)
                                }
                            }
                            EButton("Periksa lagi", kind = BK.Tinted) { check() }
                        }
                        2 -> {
                            val i = info
                            if (i != null) {
                                T(i.title, 18, FontWeight.Bold)
                                T(
                                    "Build ${i.code}" + (if (i.size > 0) " · ${fmt(i.size)}" else ""),
                                    13,
                                    color = P.mute
                                )
                                if (i.notes.isNotBlank()) {
                                    Column(
                                        Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 180.dp)
                                            .clip(RoundedCornerShape(rad(14)))
                                            .background(P.fill)
                                            .verticalScroll(rememberScrollState())
                                            .padding(14.dp)
                                    ) {
                                        T(i.notes.trim(), 13, lh = 19f)
                                    }
                                }
                                T(
                                    "Aplikasi lama diganti di tempat. Data dan login tetap aman.",
                                    12,
                                    color = P.mute
                                )
                                GradientButton("Unduh dan pasang", glyph = G.Up) { download() }
                            }
                        }
                        3 -> {
                            LinearProgressIndicator(
                                progress = { prog },
                                color = P.accent,
                                trackColor = P.fill,
                                modifier = Modifier.fillMaxWidth().clip(CircleShape)
                            )
                            T(
                                "Mengunduh… ${(prog * 100).toInt()}%",
                                15,
                                color = P.mute,
                                align = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        4 -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(P.green.copy(0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Glyph(G.Check, P.green, 22.dp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    T("Unduhan selesai", 17, FontWeight.SemiBold)
                                    T("Siap dipasang sebagai upgrade", 13, color = P.mute)
                                }
                            }
                            if (msg.isNotEmpty()) {
                                T(msg, 13, color = P.orange)
                            }
                            GradientButton("Pasang sekarang", glyph = G.Check) {
                                val f = file
                                if (f != null && !Updater.install(ctx, f)) {
                                    msg = "Izinkan Kodex memasang aplikasi, kembali ke sini, lalu tekan Pasang."
                                }
                            }
                        }
                        else -> {
                            T(msg.ifEmpty { "Terjadi kesalahan" }, 14, color = P.danger)
                            EButton("Coba lagi", kind = BK.Tinted) { check() }
                        }
                    }
                }
            }

            // Info singkat
            Group(
                header = "Catatan",
                footer = "APK baru memakai applicationId dan keystore yang sama, jadi Android memasangnya sebagai upgrade di tempat."
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    T(
                        "Data, token, dan pengaturan tidak hilang saat memperbarui.",
                        14,
                        color = P.mute,
                        lh = 20f
                    )
                }
            }

            Spacer(Modifier.navigationBarsPadding().height(28.dp))
        }

        TopBar(
            "Pembaruan",
            collapsed,
            Modifier.align(Alignment.TopCenter),
            leading = { BackButton("Kembali", close) }
        )
    }
}
