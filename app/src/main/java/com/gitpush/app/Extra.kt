package com.gitpush.app

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Riwayat push disimpan di HP, maksimal 30 entri. */
object History {
    fun list(c: Context): List<JSONObject> = runCatching {
        val a = JSONArray(c.getSharedPreferences("gp", 0).getString("hist", "[]"))
        (0 until a.length()).map { a.getJSONObject(it) }
    }.getOrDefault(emptyList())

    fun add(c: Context, repo: String, branch: String, files: Int) {
        val e = JSONObject().put("repo", repo).put("branch", branch).put("n", files).put("t", System.currentTimeMillis())
        val all = (listOf(e) + list(c)).take(30)
        c.getSharedPreferences("gp", 0).edit().putString("hist", JSONArray(all).toString()).apply()
    }
}

@Composable
fun HistoryCard() {
    val ctx = LocalContext.current
    val all = History.list(ctx)
    if (all.isEmpty()) return
    var open by remember { mutableStateOf(false) }
    val fmt = remember { SimpleDateFormat("d MMM, HH:mm", Locale("id", "ID")) }
    Column(Modifier.fillMaxWidth().glass(RoundedCornerShape(rad(18))).padding(16.dp)) {
        T("Riwayat push", 15, FontWeight.Bold, P.ink)
        (if (open) all else all.take(3)).forEach { e ->
            Column(
                Modifier.fillMaxWidth().pressable { openUrl(ctx, "https://github.com/" + e.optString("repo") + "/commits/" + e.optString("branch")) }
                    .padding(top = 10.dp)
            ) {
                T(e.optString("repo"), 14, FontWeight.Medium, P.ink, max = 1)
                T("${e.optInt("n")} file · ${e.optString("branch")} · ${fmt.format(Date(e.optLong("t")))}", 12, color = P.mute, max = 1)
            }
        }
        if (all.size > 3) ELink(if (open) "Tutup" else "Lihat semua (${all.size})", size = 13) { open = !open }
    }
}

@Composable
fun RenameRepoDialog(repo: JSONObject, onDismiss: () -> Unit, onDone: (JSONObject) -> Unit) {
    val scope = rememberCoroutineScope()
    val old = repo.s("name"); val full = repo.s("full_name")
    var name by remember { mutableStateOf(old) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }
    val valid = name != old && name != "." && name != ".." && Regex("[A-Za-z0-9._-]{1,100}").matches(name)
    EDialog(onDismiss, locked = busy) {
        T("Ubah nama repo", 20, FontWeight.Bold)
        EField(name, { name = it }, "Nama baru", old, mono = true)
        if (err.isNotEmpty()) T(err, 13, color = P.danger)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EButton("Batal", Modifier.weight(1f), BK.Tinted, enabled = !busy) { onDismiss() }
            EButton(if (busy) "Menyimpan…" else "Simpan", Modifier.weight(1f), enabled = valid && !busy) {
                scope.launch {
                    busy = true; err = ""
                    try { onDone(withContext(Dispatchers.IO) { Api.renameRepo(full, name) }) }
                    catch (e: Exception) { err = e.message ?: "Gagal"; busy = false }
                }
            }
        }
    }
}
