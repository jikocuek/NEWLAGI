package com.gitpush.app

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private class Diff(val added: List<String>, val changed: List<String>, val same: Int, val delete: List<String>)

/** File yang tidak pernah dihapus oleh mode sinkron. */
private fun protectedPath(p: String) = p.startsWith(".github/") || p.endsWith(".keystore")

private fun diff(ctx: Context, full: String, br: String, items: List<Src>, strip: Boolean, folder: String, sync: Boolean): Diff {
    val exec = HashSet<String>()
    val repo: Map<String, String> = try {
        Api.treeShas(full, br, exec) ?: throw Exception("Repo terlalu besar untuk dibandingkan.")
    } catch (e: Api.ApiErr) {
        if (e.code == 409) emptyMap() else throw e    // repo masih kosong
    }
    val added = mutableListOf<String>(); val changed = mutableListOf<String>(); var same = 0
    val picked = HashSet<String>()
    items.forEach { e ->
        val path = effPath(e, strip, folder)
        if (!picked.add(path)) throw Exception("Dua file menuju path yang sama: $path")
        val bytes = e.bytes ?: ctx.contentResolver.openInputStream(e.uri!!)!!.use { it.readBytes() }
        val old = repo[path]
        when {
            old == null -> added.add(path)
            old == Api.gitSha(bytes) && (!Api.isScript(path) || path in exec) -> same++
            else -> changed.add(path)
        }
    }
    val dir = cleanFolder(folder).let { if (it.isEmpty()) "" else "$it/" }
    val delete = if (!sync) emptyList() else repo.keys.filter { it.startsWith(dir) && it !in picked && !protectedPath(it) }.sorted()
    if (delete.isNotEmpty() && changed.isEmpty() && same == 0)
        throw Exception("Tidak ada satu pun file pilihan yang cocok dengan isi repo, jadi strukturnya mungkin salah. Periksa folder tujuan atau kirim sebagai ZIP.")
    if (delete.size > 300)
        throw Exception("${delete.size} file akan dihapus, terlalu banyak untuk diperiksa. Persempit folder tujuan.")
    return Diff(added.sorted(), changed.sorted(), same, delete)
}

/** Ringkasan perubahan; push dari sini hanya menghapus daftar yang ditampilkan. */
@Composable
fun PreviewDialog(full: String, branch: String, vm: PushVM, onDismiss: () -> Unit, onPush: (List<String>) -> Unit) {
    val ctx = LocalContext.current
    var result by remember { mutableStateOf<Diff?>(null) }
    var err by remember { mutableStateOf("") }
    val blocked = vm.sync && vm.skipped > 0
    LaunchedEffect(vm.items, vm.folder, vm.strip, vm.sync, vm.skipped) {
        result = null; err = ""
        if (!blocked) try {
            val items = vm.items; val strip = vm.strip; val folder = vm.folder; val sync = vm.sync
            result = withContext(Dispatchers.IO) { diff(ctx, full, branch, items, strip, folder, sync) }
        } catch (e: kotlin.coroutines.cancellation.CancellationException) { throw e }
        catch (e: Exception) { err = e.message ?: "Gagal membandingkan" }
        catch (e: OutOfMemoryError) { err = "Memori tidak cukup untuk membandingkan." }
    }
    EDialog(onDismiss, sheet = true) {
        T("Pratinjau perubahan", 18, FontWeight.Bold)
        T("$full · $branch", 12, color = P.mute, family = Mono, max = 2)
        val d = result
        if (blocked) T("Mode sinkron diblokir: ${vm.skipped} file tidak ada lagi di daftar pilihan (tidak terbaca atau sudah terkirim), sehingga bisa terhapus keliru. Matikan mode sinkron, atau kosongkan lalu pilih ulang.", 14, color = P.danger, lh = 20f)
        else if (err.isNotEmpty()) T(err, 14, color = P.danger)
        else if (d == null) Loader(Modifier.fillMaxWidth().height(3.dp))
        else {
            T("${d.added.size} baru · ${d.changed.size} berubah · ${d.same} sama · ${d.delete.size} dihapus", 14, FontWeight.SemiBold)
            Files("Akan dihapus", d.delete, true)
            Files("Berubah", d.changed, false)
            Files("Baru", d.added, false)
            val nothing = d.added.isEmpty() && d.changed.isEmpty() && d.delete.isEmpty()
            EButton(
                if (nothing) "Tidak ada perubahan" else if (d.delete.isNotEmpty()) "Push dan hapus ${d.delete.size} file" else "Push sekarang",
                kind = if (d.delete.isNotEmpty()) BK.Danger else BK.Primary, enabled = !nothing
            ) { onPush(d.delete) }
        }
        if (blocked) EButton("Kosongkan pilihan") { vm.items = emptyList(); vm.skipped = 0; vm.note = ""; onDismiss() }
        EButton("Tutup", kind = BK.Tinted) { onDismiss() }
    }
}

@Composable
private fun Files(title: String, list: List<String>, danger: Boolean) {
    if (list.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        T("$title (${list.size})", 13, FontWeight.SemiBold, if (danger) P.danger else P.mute)
        // daftar hapus ditampilkan lengkap (maks 300), daftar lain diringkas
        val max = if (danger) 300 else 40
        list.take(max).forEach { PathText(it) }
        if (list.size > max) T("… +${list.size - max} lainnya", 12, color = P.mute)
    }
}
