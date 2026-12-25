package com.gitpush.app

import kotlinx.coroutines.Job
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/**
 * Mesin push. Hidup di scope tingkat proses (bukan di Activity) dan ditemani PushService (foreground),
 * jadi push dan pemantauan Actions tetap jalan walau aplikasi ditutup dari recent apps.
 * State (vm) juga tunggal, sehingga saat aplikasi dibuka lagi tampilannya langsung menyambung.
 */
object Push {
    val vm = PushVM()
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var job: Job? = null

    /** Dipanggil saat keluar akun: hentikan proses dan kosongkan semua sisa data. */
    fun reset() {
        job?.cancel(); vm.watch?.cancel()
        vm.busy = false; vm.watching = false; vm.picking = false
        vm.items = emptyList(); vm.log.clear(); vm.prog = 0f; vm.done = 0; vm.total = 0
        vm.sync = false; vm.skipped = 0; vm.folder = ""; vm.msg = "Update via Kodex"; vm.branch = ""; vm.branchRepo = ""; vm.branches = emptyList()
        vm.note = ""; vm.summary = ""; vm.resultUrl = ""; vm.runState = 0; vm.runText = ""; vm.runUrl = ""; vm.runId = 0L; vm.runRepo = ""
        Incoming.uris = emptyList()
        Celebrate.event = null
    }

    fun start(ctx: Context, full: String, br: String, delete: List<String> = emptyList(), buzz: () -> Unit) {
        if (vm.busy || vm.items.isEmpty()) return
        val app = ctx.applicationContext
        vm.busy = true; vm.log.clear(); vm.prog = 0f; vm.done = 0; vm.resultUrl = ""; vm.summary = ""
        vm.total = vm.items.size
        vm.watch?.cancel(); vm.runState = 0; vm.runId = 0L
        runCatching { ContextCompat.startForegroundService(app, Intent(app, PushService::class.java)) }
        job = scope.launch {
            try { execute(app, full, br, delete, buzz) }
            catch (c: kotlin.coroutines.cancellation.CancellationException) { throw c }
            catch (x: Exception) {
                vm.log.add(LogLine(false, "Push berhenti — ${x.message ?: "gagal"}"))
                vm.summary = "Push gagal: ${x.message ?: "kesalahan tak dikenal"}"
            } finally { vm.busy = false }
        }
    }

    private suspend fun execute(ctx: Context, full: String, br: String, delete: List<String>, buzz: () -> Unit) {
        val snap = vm.items; val strip = vm.strip; val folder = vm.folder
        val msg = vm.msg.ifBlank { "Update via Kodex" }
        val failed = mutableListOf<Src>()
        val entries = LinkedHashMap<String, String>()   // path -> blob sha
        var unchanged = 0
        // dua file menuju path yang sama akan saling menimpa: batalkan sebelum mengirim apa pun
        val clash = snap.groupBy { effPath(it, strip, folder) }.filterValues { it.size > 1 }.keys
        if (clash.isNotEmpty()) {
            clash.take(20).forEach { vm.log.add(LogLine(false, "$it — ada lebih dari satu file menuju path ini")) }
            vm.summary = "Push dibatalkan: ${clash.size} path bentrok. Matikan \"Buang folder induk\" atau kosongkan lalu pilih ulang."
            vm.log.add(LogLine(false, vm.summary))
            return
        }
        // 0) baca isi branch supaya file yang identik tidak perlu diunggah lagi
        val exec = HashSet<String>()
        val existing = withContext(Dispatchers.IO) {
            Api.initIfEmpty(full)
            runCatching { Api.treeShas(full, br, exec) }.getOrNull()
        }
        // 1) unggah blob paralel (maks 4; file besar satu-satu agar memori aman). Belum ada commit → belum memicu Actions
        val sem = Semaphore(4); val big = Semaphore(1)
        class PRes(val e: Src, val path: String, val sha: String?, val same: Boolean, val err: String?)
        suspend fun work(e: Src, path: String): PRes = withContext(Dispatchers.IO) {
            try {
                val bytes = e.bytes ?: ctx.contentResolver.openInputStream(e.uri!!)!!.use { it.readBytes() }
                if (bytes.size > MAX_FILE) PRes(e, path, null, false, "lebih dari ${fmt(MAX_FILE)}")
                else if (existing != null && existing[path] == Api.gitSha(bytes) && (!Api.isScript(path) || path in exec)) PRes(e, path, null, true, null)
                else PRes(e, path, Api.blob(full, bytes), false, null)
            } catch (x: Exception) { PRes(e, path, null, false, x.message ?: "gagal") }
            catch (x: OutOfMemoryError) { PRes(e, path, null, false, "memori tidak cukup untuk file ini") }
        }
        coroutineScope {
            snap.map { e ->
                async {
                    val path = effPath(e, strip, folder)
                    val r = sem.withPermit { if (e.size > 8L * 1024 * 1024) big.withPermit { work(e, path) } else work(e, path) }
                    // kembali di thread utama: aman memperbarui state
                    when {
                        r.err != null -> { failed.add(e); vm.log.add(LogLine(false, "$path — ${r.err}")) }
                        r.same -> unchanged++
                        else -> { entries[path] = r.sha!!; vm.log.add(LogLine(true, path)) }
                    }
                    vm.done++; vm.prog = vm.done.toFloat() / snap.size * .9f
                }
            }.awaitAll()
        }
        if (unchanged > 0) vm.log.add(LogLine(true, "$unchanged file sama dengan isi repo — dilewati"))
        // 2) satukan semuanya jadi SATU commit → hanya satu run GitHub Actions
        var commitOk = true
        // penghapusan hanya dilakukan bila semua file berhasil diunggah
        val remove = if (failed.isEmpty()) delete else emptyList()
        if (delete.isNotEmpty() && remove.isEmpty()) vm.log.add(LogLine(false, "Penghapusan dibatalkan karena ada file yang gagal"))
        var newSha: String? = null
        if (entries.isNotEmpty() || remove.isNotEmpty()) {
            try {
                newSha = withContext(Dispatchers.IO) { Api.commitTree(full, br, msg, entries.toList(), exec, remove) }
                val c = newSha
                vm.log.add(LogLine(true, if (c == null) "Tidak ada perubahan — commit dilewati" else "1 commit: ${entries.size} dikirim, ${remove.size} dihapus (${c.take(7)})"))
            } catch (x: Exception) {
                commitOk = false
                failed.clear(); failed.addAll(snap)
                vm.log.add(LogLine(false, "Commit gagal — ${x.message ?: "gagal"}"))
            }
        } else if (failed.isEmpty()) vm.log.add(LogLine(true, "Tidak ada yang perlu dikirim — repo sudah sama"))
        vm.prog = 1f
        val ok = if (commitOk) snap.size - failed.size else 0
        vm.summary = "Selesai — $ok dari ${snap.size} file berhasil"
        vm.log.add(LogLine(ok == snap.size, vm.summary))
        // sinkron membandingkan seluruh pilihan: bila ada yang gagal, pertahankan semuanya
        if (!(vm.sync && failed.isNotEmpty())) {
            val before = vm.items.size
            vm.items = vm.items.filter { it in failed || it !in snap }
            val removed = before - vm.items.size
            // daftar tinggal sebagian: sinkron diblokir sampai pilihan dikosongkan
            vm.skipped = if (vm.items.isEmpty()) 0 else vm.skipped + removed
        }
        if (commitOk && failed.isEmpty()) vm.sync = false   // sinkron berlaku sekali saja
        if (ok > 0) { vm.resultUrl = "https://github.com/$full/tree/$br"; if (Cfg.haptic) runCatching { buzz() } }
        val watchSha = newSha
        if (watchSha != null && ok == snap.size) Celebrate.show(Win.Push, "$full ($ok file)")
                if (watchSha != null) {
            vm.watching = true
            vm.watch = scope.launch { try { watchRun(full, watchSha, buzz) } finally { vm.watching = false } }
        }
    }

    /** Pantau run GitHub Actions untuk commit yang baru dikirim (maks ± 30 menit). */
    private suspend fun watchRun(repo: String, sha: String, buzz: () -> Unit) {
        vm.runState = 1; vm.runText = "Menunggu GitHub Actions…"; vm.runUrl = ""; vm.runRepo = repo; vm.runId = 0L
        var seen = false; var miss = 0
        for (i in 0 until 450) {
            delay(4000)
            val runs = runCatching { withContext(Dispatchers.IO) { Api.runs(repo, sha) } }.getOrNull()
            if (runs.isNullOrEmpty()) {
                miss++
                if (!seen && miss >= 15) { vm.runState = 0; return }   // repo tanpa workflow / tanpa akses
                continue
            }
            seen = true; miss = 0
            val active = runs.firstOrNull { it.s("status") != "completed" }
            if (active != null) {
                vm.runText = active.s("name").ifEmpty { "Workflow" } + " — " + (if (active.s("status") == "queued") "mengantre" else "berjalan")
                vm.runUrl = active.s("html_url"); continue
            }
            val bad = runs.firstOrNull { it.s("conclusion") !in listOf("success", "skipped", "neutral", "cancelled") }
            vm.runId = (bad ?: runs[0]).optLong("id")
            if (bad == null && runs.any { it.s("conclusion") == "cancelled" }) { vm.runState = 4; vm.runText = "Build dibatalkan"; vm.runUrl = runs[0].s("html_url") }
            else if (bad == null) { vm.runState = 2; vm.runText = "Build berhasil"; vm.runUrl = runs[0].s("html_url") }
            else { vm.runState = 3; vm.runText = "Build gagal (${bad.s("conclusion")})"; vm.runUrl = bad.s("html_url") }
            if (Cfg.haptic) runCatching { buzz() }
            return
        }
        vm.runText = "Belum selesai — cek langsung di GitHub"; vm.runState = 1
    }
}
