package com.gitpush.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

// =====================================================================
//  Penampil file layar penuh: kode berwarna + nomor baris, cari di dalam file,
//  Markdown ter-render, gambar (cubit untuk zoom). Semua di dalam aplikasi, tanpa ke web.
// =====================================================================

private const val MAX_VIEW = 2L * 1024 * 1024
private val ImgExt = setOf("png", "jpg", "jpeg", "gif", "webp", "bmp")
private val PlainExt = setOf("txt", "md", "markdown", "log", "csv", "tsv", "rst", "")

private class HC(val kw: Color, val str: Color, val num: Color, val com: Color, val ann: Color)

private val KW = setOf(
    "val", "var", "fun", "class", "object", "interface", "return", "if", "else", "for", "while", "when", "do", "break", "continue",
    "import", "package", "from", "as", "in", "is", "new", "this", "super", "null", "true", "false", "void", "int", "long", "float",
    "double", "bool", "boolean", "string", "char", "byte", "public", "private", "protected", "static", "final", "const", "let",
    "function", "def", "lambda", "try", "catch", "except", "finally", "throw", "throws", "raise", "async", "await", "yield",
    "switch", "case", "default", "enum", "struct", "impl", "trait", "fn", "mod", "use", "pub", "mut", "self", "None", "True",
    "False", "and", "or", "not", "with", "pass", "global", "extends", "implements", "abstract", "override", "open", "data",
    "sealed", "suspend", "typeof", "instanceof", "namespace", "using", "readonly", "type", "export", "require", "func", "go",
    "defer", "chan", "range", "select", "elif", "echo", "fi", "then", "done", "esac", "unsigned", "signed", "extern", "typedef",
    "sizeof", "template", "typename", "virtual", "inline", "operator", "nullptr", "init", "companion", "lateinit", "by", "where",
    "constructor", "NULL", "nil", "end", "begin", "module", "include", "volatile", "goto", "delete", "extends", "SELECT", "FROM",
    "WHERE", "INSERT", "UPDATE", "CREATE", "TABLE", "JOIN", "ON", "GROUP", "ORDER", "LIMIT"
)

private fun commentPrefix(ext: String): String? = when (ext) {
    "py", "sh", "bash", "zsh", "rb", "yml", "yaml", "toml", "cfg", "ini", "conf", "r", "pl", "mk", "properties", "dockerfile", "gitignore", "env" -> "#"
    "sql", "lua", "hs" -> "--"
    "html", "xml", "svg", "json", "gradle_" -> null
    else -> "//"
}

private fun hasBlock(ext: String) = ext !in setOf("py", "sh", "bash", "zsh", "rb", "yml", "yaml", "toml", "ini", "properties", "json", "cfg", "conf", "env", "lua", "sql", "hs", "r", "pl", "mk")

private fun highlight(lines: List<String>, ext: String, c: HC): List<AnnotatedString> {
    val cp = commentPrefix(ext); val block = hasBlock(ext)
    var inB = false
    val out = ArrayList<AnnotatedString>(lines.size)
    for (line in lines) {
        val n = line.length
        val spans = ArrayList<Triple<Color, Int, Int>>()
        var i = 0
        while (i < n) {
            if (inB) {
                val e = line.indexOf("*/", i)
                if (e < 0) { spans.add(Triple(c.com, i, n)); i = n } else { spans.add(Triple(c.com, i, e + 2)); i = e + 2; inB = false }
                continue
            }
            val ch = line[i]
            if (block && line.startsWith("/*", i)) {
                val e = line.indexOf("*/", i + 2)
                if (e < 0) { spans.add(Triple(c.com, i, n)); i = n; inB = true } else { spans.add(Triple(c.com, i, e + 2)); i = e + 2 }
                continue
            }
            if (cp != null && line.startsWith(cp, i)) { spans.add(Triple(c.com, i, n)); i = n; continue }
            if (ch == '"' || ch == '\'' || ch == '`') {
                var j = i + 1
                while (j < n && line[j] != ch) { if (line[j] == '\\') j++; j++ }
                val end = minOf(j + 1, n)
                spans.add(Triple(c.str, i, end)); i = end; continue
            }
            if (ch.isDigit() && (i == 0 || !(line[i - 1].isLetterOrDigit() || line[i - 1] == '_'))) {
                var j = i
                while (j < n && (line[j].isLetterOrDigit() || line[j] == '.' || line[j] == '_')) j++
                spans.add(Triple(c.num, i, j)); i = j; continue
            }
            if (ch == '@' && i + 1 < n && line[i + 1].isLetter()) {
                var j = i + 1
                while (j < n && (line[j].isLetterOrDigit() || line[j] == '_')) j++
                spans.add(Triple(c.ann, i, j)); i = j; continue
            }
            if (ch.isLetter() || ch == '_') {
                var j = i
                while (j < n && (line[j].isLetterOrDigit() || line[j] == '_')) j++
                if (line.substring(i, j) in KW) spans.add(Triple(c.kw, i, j))
                i = j; continue
            }
            i++
        }
        out.add(buildAnnotatedString {
            append(line)
            spans.forEach { (col, a, b) -> addStyle(SpanStyle(color = col), a, b) }
        })
    }
    return out
}

@Composable
fun FileViewer(full: String, branch: String, file: JSONObject, onClose: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val name = file.s("name"); val path = file.s("path")
    val ext = name.substringAfterLast('.', "").lowercase().let { if (name.startsWith(".") && it == name.drop(1).lowercase()) it else it }
    val isMd = ext == "md" || ext == "markdown"

    var state by remember(path) { mutableIntStateOf(0) }       // 0 memuat, 1 teks, 2 gambar, 3 galat
    var err by remember(path) { mutableStateOf("") }
    var lines by remember(path) { mutableStateOf(listOf<String>()) }
    var fullText by remember(path) { mutableStateOf("") }
    var hl by remember(path) { mutableStateOf<List<AnnotatedString>?>(null) }
    var bmp by remember(path) { mutableStateOf<Bitmap?>(null) }
    var wrap by remember { mutableStateOf(true) }
    var fs by remember { mutableIntStateOf(12) }
    var md by remember(path) { mutableStateOf(isMd) }
    var searching by remember(path) { mutableStateOf(false) }
    var q by remember(path) { mutableStateOf("") }
    var cur by remember(path) { mutableIntStateOf(0) }
    var toast by remember(path) { mutableStateOf("") }

    val hc = HC(P.accent, P.green, P.orange, P.mute, P.indigo)
    val dark = P.dark

    LaunchedEffect(path) {
        val size = file.optLong("size")
        if (size > MAX_VIEW) { err = "File ${fmt(size)} terlalu besar untuk pratinjau (maks ${fmt(MAX_VIEW)})."; state = 3; return@LaunchedEffect }
        try {
            val b = withContext(Dispatchers.IO) { Api.fileBytes(full, path, branch) }
            if (ext in ImgExt) {
                val bm = withContext(Dispatchers.Default) {
                    val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(b, 0, b.size, o)
                    var s = 1
                    while (o.outWidth / s > 2048 || o.outHeight / s > 2048) s *= 2
                    BitmapFactory.decodeByteArray(b, 0, b.size, BitmapFactory.Options().apply { inSampleSize = s })
                }
                if (bm != null) { bmp = bm; state = 2 } else { err = "Gambar tidak bisa dibaca."; state = 3 }
            } else {
                val probe = minOf(b.size, 8000)
                var bin = false
                for (k in 0 until probe) if (b[k].toInt() == 0) { bin = true; break }
                if (bin) { err = "Ini file biner (${fmt(b.size.toLong())}), tidak bisa ditampilkan sebagai teks."; state = 3 }
                else {
                    val t = String(b, Charsets.UTF_8).replace("\r\n", "\n").replace('\r', '\n')
                    fullText = t
                    lines = t.split('\n').map { if (it.length > 3000) it.take(3000) + "…" else it }
                    state = 1
                }
            }
        } catch (e: Exception) { err = e.message ?: "Gagal membuka file"; state = 3 }
    }
    LaunchedEffect(lines, dark) {
        hl = null
        if (state == 1 && ext !in PlainExt && lines.size <= 15000) hl = withContext(Dispatchers.Default) { highlight(lines, ext, hc) }
    }

    val matches = remember(q, lines) {
        if (q.length < 2) emptyList() else lines.indices.filter { lines[it].contains(q, ignoreCase = true) }
    }
    val matchSet = remember(matches) { matches.toHashSet() }
    val ls = rememberLazyListState()
    fun jump(d: Int) {
        if (matches.isEmpty()) return
        cur = ((cur + d) % matches.size + matches.size) % matches.size
        scope.launch { ls.animateScrollToItem(matches[cur]) }
    }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(P.bg).systemBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(end = 16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                BackButton("Tutup") { onClose() }
                Column(Modifier.weight(1f)) {
                    T(name, 16, FontWeight.Bold, max = 1)
                    T(path + " · " + fmt(file.optLong("size")) + (if (state == 1) " · ${lines.size} baris" else ""), 11, color = P.mute, family = Mono, max = 1)
                }
            }
            Sep(0.dp)
            if (state == 1) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    if (isMd) ELink(if (md) "Lihat kode" else "Lihat tampilan", size = 14) { md = !md }
                    if (!(isMd && md)) {
                        ELink(if (searching) "Tutup cari" else "Cari", size = 14) { searching = !searching; if (!searching) q = "" }
                        ELink(if (wrap) "Bungkus ✓" else "Bungkus", size = 14) { wrap = !wrap }
                        ELink("A−", size = 14) { fs = (fs - 1).coerceAtLeast(9) }
                        ELink("A+", size = 14) { fs = (fs + 1).coerceAtMost(20) }
                    }
                    ELink(if (toast.isNotEmpty()) toast else "Salin", size = 14) {
                        val t = if (fullText.length > 500_000) fullText.take(500_000) else fullText
                        runCatching {
                            (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText(name, t))
                            toast = if (fullText.length > 500_000) "Disalin (dipotong) ✓" else "Disalin ✓"
                        }
                    }
                }
                if (searching && !(isMd && md)) Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 9.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    SearchBar(q, { q = it; cur = 0 }, Modifier.weight(1f), hint = "Cari di file ini")
                    Spacer(Modifier.width(10.dp))
                    T(if (q.length < 2) "" else if (matches.isEmpty()) "0" else "${cur + 1}/${matches.size}", 13, FontWeight.Medium, P.mute, max = 1)
                    Spacer(Modifier.width(10.dp))
                    ELink("↑", size = 18) { jump(-1) }
                    Spacer(Modifier.width(12.dp))
                    ELink("↓", size = 18) { jump(1) }
                }
                Sep(0.dp)
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when (state) {
                    0 -> LinearProgressIndicator(Modifier.fillMaxWidth().padding(20.dp).height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill)
                    3 -> Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        T(err, 15, color = P.danger, lh = 21f)
                        ELink("Buka di GitHub ↗") { openUrl(ctx, file.s("html_url")) }
                    }
                    2 -> {
                        val b = bmp
                        if (b != null) {
                            var scale by remember { mutableFloatStateOf(1f) }
                            var off by remember { mutableStateOf(Offset.Zero) }
                            Box(
                                Modifier.fillMaxSize().clipToBounds().pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        scale = (scale * zoom).coerceIn(1f, 6f)
                                        off = if (scale <= 1f) Offset.Zero else off + pan
                                    }
                                }
                            ) {
                                Image(
                                    b.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = scale; scaleY = scale; translationX = off.x; translationY = off.y }
                                )
                                T("${b.width}×${b.height} · cubit untuk zoom", 11, color = P.mute, modifier = Modifier.padding(12.dp))
                            }
                        }
                    }
                    else -> if (md) {
                        val blocks = remember(fullText) { parseMd(fullText.take(200_000)) }
                        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(blocks) { b -> MdView(b) }
                        }
                    } else BoxWithConstraints(Modifier.fillMaxSize()) {
                        val digits = lines.size.toString().length
                        val gut = (digits * fs * 0.62f + 14f).dp
                        val maxLen = remember(lines) { minOf(lines.maxOfOrNull { it.length } ?: 0, 3000) }
                        val contentW = (gut + 20.dp + (maxLen * fs * 0.62f).dp)
                        val w = if (wrap) maxWidth else maxOf(maxWidth, contentW)
                        Box(Modifier.fillMaxSize().then(if (wrap) Modifier else Modifier.horizontalScroll(rememberScrollState()))) {
                            LazyColumn(Modifier.width(w).fillMaxSize(), state = ls, contentPadding = PaddingValues(vertical = 8.dp)) {
                                itemsIndexed(lines) { i, line ->
                                    val bg = if (i in matchSet) P.accent.copy(if (matches.getOrNull(cur) == i) .30f else .13f) else Color.Transparent
                                    Row(Modifier.fillMaxWidth().background(bg)) {
                                        Text(
                                            (i + 1).toString(), Modifier.width(gut).padding(end = 8.dp), color = P.mute.copy(.75f),
                                            fontSize = fs.sp, fontFamily = Mono, lineHeight = (fs * 1.5f).sp, textAlign = TextAlign.End, softWrap = false
                                        )
                                        Text(
                                            hl?.getOrNull(i) ?: AnnotatedString(line.ifEmpty { " " }), Modifier.weight(1f).padding(end = 12.dp),
                                            color = P.ink, fontSize = fs.sp, fontFamily = Mono, lineHeight = (fs * 1.5f).sp, softWrap = wrap
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
