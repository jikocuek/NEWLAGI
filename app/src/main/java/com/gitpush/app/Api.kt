package com.gitpush.app

import android.util.Base64
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

fun JSONObject.s(k: String): String = if (isNull(k)) "" else optString(k)

object Api {
    var token = ""
    private val http = OkHttpClient.Builder().readTimeout(120, TimeUnit.SECONDS).writeTimeout(120, TimeUnit.SECONDS).build()
    private const val B = "https://api.github.com"
    private const val ACC = "application/vnd.github+json"
    private const val RAW = "application/vnd.github.raw+json"

    class ApiErr(val code: Int, msg: String, val wait: Long?, val limited: Boolean) : Exception("$code $msg")

    /** Dengan retry otomatis: 5xx, batas laju GitHub (tunggu <= 60 dtk), dan gangguan jaringan. */
    private fun call(method: String, url: String, body: JSONObject? = null, accept: String = ACC): String {
        var attempt = 0
        // aman diulang: baca, geser ref, dan objek Git (duplikat tidak berefek)
        val safe = method == "GET" || method == "PATCH" || url.contains("/git/")
        while (true) {
            try { return once(method, url, body, accept) }
            catch (e: ApiErr) {
                val retry = (e.limited || (safe && e.code in 500..599)) && attempt < 3 && (e.wait ?: 0L) <= 60_000L
                if (!retry) throw if (e.limited && (e.wait ?: 0L) > 60_000L) Exception("Batas API GitHub tercapai, coba lagi beberapa menit lagi.") else e
                Thread.sleep(e.wait ?: (1500L shl attempt)); attempt++
            } catch (e: java.io.IOException) {
                if (!safe || attempt >= 2) throw e
                Thread.sleep(1500L shl attempt); attempt++
            }
        }
    }

    private fun once(method: String, url: String, body: JSONObject? = null, accept: String = ACC, auth: String = token): String {
        val rb = body?.toString()?.toRequestBody("application/json".toMediaType())
            ?: if (method == "GET") null else "".toRequestBody()
        val req = Request.Builder().url(url)
            .header("Authorization", "Bearer $auth")
            .header("Accept", accept)
            .method(method, rb).build()
        http.newCall(req).execute().use {
            val s = it.body?.string() ?: ""
            if (!it.isSuccessful) {
                val m = runCatching { JSONObject(s).optString("message") }.getOrDefault("")
                val ra = it.header("Retry-After")?.toLongOrNull()?.let { x -> x * 1000 }
                val rem = it.header("x-ratelimit-remaining")
                val reset = it.header("x-ratelimit-reset")?.toLongOrNull()
                val wait = ra ?: if (rem == "0" && reset != null) (reset * 1000 - System.currentTimeMillis() + 500).coerceAtLeast(500L) else null
                val limited = it.code == 429 || (it.code == 403 && (wait != null || m.contains("rate limit", true)))
                throw ApiErr(it.code, m, wait, limited)
            }
            return s
        }
    }

    private fun enc(p: String) = p.split("/").joinToString("/") { URLEncoder.encode(it, "UTF-8").replace("+", "%20") }

    fun me() = JSONObject(call("GET", "$B/user"))
    /** Memeriksa token tanpa mengganti token yang sedang aktif. */
    fun me(t: String) = JSONObject(once("GET", "$B/user", auth = t))
    fun repos(): List<JSONObject> {
        val all = mutableListOf<JSONObject>()
        for (page in 1..10) {
            val a = JSONArray(call("GET", "$B/user/repos?per_page=100&sort=updated&page=$page"))
            all += (0 until a.length()).map { a.getJSONObject(it) }
            if (a.length() < 100) break
        }
        return all
    }
    val imgCache = java.util.concurrent.ConcurrentHashMap<String, android.graphics.Bitmap>()
    fun image(url: String): android.graphics.Bitmap? = runCatching {
        http.newCall(Request.Builder().url(url).build()).execute().use { r ->
            if (!r.isSuccessful) null
            else r.body?.bytes()?.let { android.graphics.BitmapFactory.decodeByteArray(it, 0, it.size) }
        }
    }.getOrNull()?.also { imgCache[url] = it }
    fun deleteRepo(full: String) { call("DELETE", "$B/repos/$full") }
    fun renameRepo(full: String, name: String) = JSONObject(call("PATCH", "$B/repos/$full", JSONObject().put("name", name)))
    fun createRepo(n: String, d: String, priv: Boolean) = JSONObject(call("POST", "$B/user/repos",
        JSONObject().put("name", n).put("description", d).put("private", priv).put("auto_init", true)))
    fun branches(full: String): List<String> {
        val all = mutableListOf<String>()
        for (page in 1..10) {
            val a = JSONArray(call("GET", "$B/repos/$full/branches?per_page=100&page=$page"))
            all += (0 until a.length()).map { a.getJSONObject(it).getString("name") }
            if (a.length() < 100) break
        }
        return all
    }
    fun list(full: String, path: String, branch: String): List<JSONObject> {
        val a = JSONArray(call("GET", "$B/repos/$full/contents/${enc(path)}?ref=${enc(branch)}"))
        return (0 until a.length()).map { a.getJSONObject(it) }
    }
    fun put(full: String, path: String, bytes: ByteArray, msg: String, branch: String) {
        val sha = runCatching { JSONObject(call("GET", "$B/repos/$full/contents/${enc(path)}?ref=${enc(branch)}")).optString("sha") }.getOrNull()
        val body = JSONObject().put("message", msg).put("branch", branch)
            .put("content", Base64.encodeToString(bytes, Base64.NO_WRAP))
        if (!sha.isNullOrEmpty()) body.put("sha", sha)
        call("PUT", "$B/repos/$full/contents/${enc(path)}", body)
    }
    /** Unggah isi file sebagai blob (belum membuat commit). Mengembalikan SHA blob. */
    fun blob(full: String, bytes: ByteArray): String =
        JSONObject(call("POST", "$B/repos/$full/git/blobs",
            JSONObject().put("content", Base64.encodeToString(bytes, Base64.NO_WRAP)).put("encoding", "base64"))).getString("sha")

    /**
     * Satukan semua blob menjadi SATU commit lalu geser branch ke commit itu.
     * Hasilnya hanya satu push event → hanya satu run GitHub Actions.
     * Mengembalikan SHA commit baru, atau null bila tidak ada perubahan sama sekali.
     */
    fun commitTree(full: String, branch: String, msg: String, entries: List<Pair<String, String>>, exec: Set<String> = emptySet(), delete: List<String> = emptyList()): String? {
        var last: Exception? = null
        val ref = "$B/repos/$full/git/refs/heads/${enc(branch)}"
        repeat(2) {
            try {
                val parent = JSONObject(call("GET", ref)).getJSONObject("object").getString("sha")
                val baseTree = JSONObject(call("GET", "$B/repos/$full/git/commits/$parent")).getJSONObject("tree").getString("sha")
                val arr = JSONArray()
                entries.forEach { (path, sha) ->
                    arr.put(JSONObject().put("path", path).put("mode", if (path in exec || isScript(path)) "100755" else "100644").put("type", "blob").put("sha", sha))
                }
                delete.forEach { path ->
                    arr.put(JSONObject().put("path", path).put("mode", "100644").put("type", "blob").put("sha", JSONObject.NULL))
                }
                val tree = JSONObject(call("POST", "$B/repos/$full/git/trees",
                    JSONObject().put("base_tree", baseTree).put("tree", arr))).getString("sha")
                if (tree == baseTree) return null
                val commit = JSONObject(call("POST", "$B/repos/$full/git/commits",
                    JSONObject().put("message", msg).put("tree", tree).put("parents", JSONArray().put(parent)))).getString("sha")
                call("PATCH", ref, JSONObject().put("sha", commit))
                return commit
            } catch (e: Exception) { last = e; Thread.sleep(800) }
        }
        throw last ?: Exception("commit gagal")
    }

    /** gradlew dan skrip shell harus bisa dijalankan di GitHub Actions. */
    fun isScript(path: String) = path.substringAfterLast('/') == "gradlew" || path.endsWith(".sh")

    /** Repo tanpa commit menolak Git Data API, jadi buat commit awal (README) dulu. */
    fun initIfEmpty(full: String) {
        try { call("GET", "$B/repos/$full/commits?per_page=1") }
        catch (e: ApiErr) {
            if (e.code != 409) throw e
            val text = "# " + full.substringAfter('/') + "\n"
            call("PUT", "$B/repos/$full/contents/README.md", JSONObject().put("message", "Initial commit")
                .put("content", Base64.encodeToString(text.toByteArray(), Base64.NO_WRAP)))
        }
    }

    /** README mentah (teks). Kosong bila repo tidak punya README. */
    fun readme(full: String, branch: String): String =
        try { call("GET", "$B/repos/$full/readme?ref=${enc(branch)}", accept = RAW) } catch (e: ApiErr) { if (e.code == 404) "" else throw e }

    /** Isi file mentah (teks). */
    fun fileText(full: String, path: String, branch: String): String =
        call("GET", "$B/repos/$full/contents/${enc(path)}?ref=${enc(branch)}", accept = RAW)

    /** Isi file mentah sebagai byte (teks, gambar, atau biner). */
    fun fileBytes(full: String, path: String, branch: String): ByteArray {
        val req = Request.Builder().url("$B/repos/$full/contents/${enc(path)}?ref=${enc(branch)}")
            .header("Authorization", "Bearer $token").header("Accept", RAW).build()
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) {
                val m = runCatching { JSONObject(r.body?.string() ?: "").optString("message") }.getOrDefault("")
                throw Exception("${r.code} $m")
            }
            return r.body?.bytes() ?: ByteArray(0)
        }
    }

    /** path -> sha blob untuk seluruh isi branch; null bila tidak bisa dibaca / terpotong (repo terlalu besar). */
    fun treeShas(full: String, branch: String, exec: MutableSet<String>? = null): Map<String, String>? {
        // lewat SHA tree, supaya nama branch berisi "/" (mis. fitur/x) tetap terbaca
        val head = JSONObject(call("GET", "$B/repos/$full/git/ref/heads/${enc(branch)}")).getJSONObject("object").getString("sha")
        val root = JSONObject(call("GET", "$B/repos/$full/git/commits/$head")).getJSONObject("tree").getString("sha")
        val j = JSONObject(call("GET", "$B/repos/$full/git/trees/$root?recursive=1"))
        if (j.optBoolean("truncated")) return null
        val a = j.getJSONArray("tree")
        val m = HashMap<String, String>()
        for (i in 0 until a.length()) {
            val o = a.getJSONObject(i)
            if (o.s("type") == "blob") { m[o.s("path")] = o.s("sha"); if (o.s("mode") == "100755") exec?.add(o.s("path")) }
        }
        return m
    }

    /** SHA-1 blob gaya git, supaya file yang tidak berubah bisa dilewati tanpa diunggah. */
    fun gitSha(bytes: ByteArray): String {
        val md = java.security.MessageDigest.getInstance("SHA-1")
        md.update("blob ${bytes.size}\u0000".toByteArray()); md.update(bytes)
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    /** Run GitHub Actions untuk satu commit. */
    fun runs(full: String, sha: String): List<JSONObject> {
        val a = JSONObject(call("GET", "$B/repos/$full/actions/runs?head_sha=$sha&per_page=10")).optJSONArray("workflow_runs") ?: return emptyList()
        return (0 until a.length()).map { a.getJSONObject(it) }
    }

    var myLogin = ""
    private fun uq(x: String) = URLEncoder.encode(x, "UTF-8").replace("+", "%20")

    /** Info repo terbaru (bintang, fork, izin push, dst). */
    fun repoInfo(full: String) = JSONObject(call("GET", "$B/repos/$full"))

    fun releases(full: String): List<JSONObject> {
        val a = JSONArray(call("GET", "$B/repos/$full/releases?per_page=30"))
        return (0 until a.length()).map { a.getJSONObject(it) }
    }

    /** Simpan satu file ke branch. sha = versi file yang dibuka (null untuk file baru). Mengembalikan SHA baru. */
    fun putSha(full: String, path: String, bytes: ByteArray, msg: String, branch: String, sha: String?): String {
        val body = JSONObject().put("message", msg).put("branch", branch)
            .put("content", Base64.encodeToString(bytes, Base64.NO_WRAP))
        if (!sha.isNullOrEmpty()) body.put("sha", sha)
        return JSONObject(call("PUT", "$B/repos/$full/contents/${enc(path)}", body)).optJSONObject("content")?.s("sha") ?: ""
    }

    fun delete(full: String, path: String, sha: String, msg: String, branch: String) {
        call("DELETE", "$B/repos/$full/contents/${enc(path)}",
            JSONObject().put("message", msg).put("sha", sha).put("branch", branch))
    }

    fun latestRun(full: String): org.json.JSONObject? =
        JSONObject(call("GET", "$B/repos/$full/actions/runs?per_page=1")).optJSONArray("workflow_runs")?.optJSONObject(0)

    private fun objects(json: String, key: String): List<JSONObject> {
        val a = JSONObject(json).optJSONArray(key) ?: return emptyList()
        return (0 until a.length()).map { a.getJSONObject(it) }
    }
    fun jobs(full: String, runId: Long) = objects(call("GET", "$B/repos/$full/actions/runs/$runId/jobs?per_page=50"), "jobs")
    fun jobLog(full: String, jobId: Long): String = call("GET", "$B/repos/$full/actions/jobs/$jobId/logs")
    fun artifacts(full: String, runId: Long) = objects(call("GET", "$B/repos/$full/actions/runs/$runId/artifacts"), "artifacts")

    /** Unduh biner ke file. OkHttp tidak meneruskan token saat redirect ke host lain. */
    fun download(url: String, out: java.io.File) {
        val req = Request.Builder().url(url).header("Authorization", "Bearer $token").header("Accept", ACC).build()
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) throw Exception("Unduhan gagal (${r.code})")
            val body = r.body ?: throw Exception("Unduhan kosong")
            out.outputStream().use { body.byteStream().copyTo(it) }
        }
    }
}
