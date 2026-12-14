package com.gitpush.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale

// Penyaji Markdown (README/release) dan komponen bersama. Fitur pencarian GitHub sudah dihapus.

fun kfmt(n: Int): String = when {
    n >= 1_000_000 -> String.format(Locale.US, "%.1fM", n / 1_000_000.0)
    n >= 1_000 -> String.format(Locale.US, "%.1fk", n / 1_000.0)
    else -> n.toString()
}

class MdB(val kind: Int, val text: String)   // 0 paragraf, 1-3 judul, 4 butir, 5 kode, 6 kutipan, 7 garis, 8 gambar (url), 9 baris gambar/badge (url dipisah \n)

private val reHtml = Regex("</?[a-zA-Z][^>]*>")
private val reImg = Regex("!\\[[^\\]]*]\\([^)]*\\)")
private val reEmptyLink = Regex("\\[\\s*]\\([^)]*\\)")
private val reLink = Regex("\\[([^\\]]+)]\\([^)]*\\)")
private val reBold = Regex("(\\*\\*|__)(.+?)\\1")
private val reCode = Regex("`([^`]+)`")
private val reMdImg = Regex("!\\[([^\\]]*)]\\(\\s*<?([^)\\s>]+)>?(?:\\s+\"[^\"]*\")?\\s*\\)")
private val reHtmlImg = Regex("<img\\b[^>]*?\\bsrc\\s*=\\s*[\"']([^\"']+)[\"'][^>]*>", RegexOption.IGNORE_CASE)

private fun clean(s: String): String =
    s.replace(reEmptyLink, "").replace(reImg, "").replace(reHtml, "").replace(reLink, "$1").replace(reBold, "$2").replace(reCode, "$1").trim()

/** Ubah alamat gambar README (relatif / absolut) menjadi URL penuh. dir = folder file ini, root = akar branch (keduanya raw.githubusercontent.com). */
private fun resolveUrl(u0: String, dir: String, root: String): String? {
    val u = u0.trim().replace("&amp;", "&")
    return when {
        u.isEmpty() || u.startsWith("data:") -> null
        u.startsWith("http://") || u.startsWith("https://") -> u
        u.startsWith("//") -> "https:$u"
        u.startsWith("/") -> if (root.isEmpty()) null else root + u
        else -> if (dir.isEmpty()) null else dir + u.removePrefix("./")
    }
}

private fun splitImgs(t: String, dir: String, root: String): Pair<String, List<String>> {
    val urls = ArrayList<String>()
    var s = reMdImg.replace(t) { m -> resolveUrl(m.groupValues[2], dir, root)?.let { urls.add(it) }; "" }
    s = reHtmlImg.replace(s) { m -> resolveUrl(m.groupValues[1], dir, root)?.let { urls.add(it) }; "" }
    return s.trim() to urls
}

/** Penyaji Markdown: judul, daftar, kode, kutipan, GAMBAR (termasuk <img>, badge, GIF animasi). dir/root dipakai untuk gambar relatif. */
fun parseMd(src: String, dir: String = "", root: String = ""): List<MdB> {
    val out = mutableListOf<MdB>()
    val para = StringBuilder()
    fun flush() { if (para.isNotBlank()) out.add(MdB(0, para.toString().trim())); para.clear() }
    var code = false
    val codeBuf = StringBuilder()
    val text = src.replace("\r", "").replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
    for (raw in text.split("\n")) {
        val line = raw.trimEnd()
        if (line.trimStart().startsWith("```")) {
            if (code) { out.add(MdB(5, codeBuf.toString().trimEnd())); codeBuf.clear(); code = false }
            else { flush(); code = true }
            continue
        }
        if (code) { codeBuf.appendLine(line); continue }
        val (t, imgs) = splitImgs(line.trim(), dir, root)
        if (imgs.isNotEmpty()) {
            flush()
            if (imgs.size > 1 || Img.isBadge(imgs[0])) out.add(MdB(9, imgs.joinToString("\n"))) else out.add(MdB(8, imgs[0]))
        }
        when {
            t.isEmpty() -> flush()
            t.startsWith("#") -> { flush(); val n = t.takeWhile { it == '#' }.length.coerceIn(1, 3); val x = clean(t.trimStart('#')); if (x.isNotEmpty()) out.add(MdB(n, x)) }
            Regex("^([-*_])\\1{2,}$").matches(t) -> { flush(); out.add(MdB(7, "")) }
            t.startsWith("- ") || t.startsWith("* ") || t.startsWith("+ ") || Regex("^\\d+[.)] .*").matches(t) -> {
                flush(); val x = clean(t.replace(Regex("^([-*+]|\\d+[.)])\\s+"), "")); if (x.isNotEmpty()) out.add(MdB(4, x))
            }
            t.startsWith(">") -> { flush(); val x = clean(t.trimStart('>')); if (x.isNotEmpty()) out.add(MdB(6, x)) }
            t.startsWith("|") -> { flush(); if (!t.replace("|", "").replace("-", "").replace(":", "").isBlank()) out.add(MdB(5, t)) }
            else -> { val x = clean(t); if (x.isNotEmpty()) { if (para.isNotEmpty()) para.append(' '); para.append(x) } }
        }
    }
    flush()
    if (code && codeBuf.isNotBlank()) out.add(MdB(5, codeBuf.toString().trimEnd()))
    return out
}

@Composable
fun MdView(b: MdB) {
    when (b.kind) {
        1 -> T(b.text, 24, FontWeight.Bold, lh = 30f, modifier = Modifier.padding(top = 10.dp))
        2 -> T(b.text, 20, FontWeight.Bold, lh = 26f, modifier = Modifier.padding(top = 8.dp))
        3 -> T(b.text, 17, FontWeight.Bold, lh = 23f, modifier = Modifier.padding(top = 6.dp))
        4 -> Row { T("•", 15, color = P.mute, modifier = Modifier.width(18.dp)); T(b.text, 15, lh = 22f, modifier = Modifier.weight(1f)) }
        5 -> Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(rad(12))).background(P.fill).horizontalScroll(rememberScrollState()).padding(12.dp)) {
            T(b.text, 12, family = Mono, lh = 17f)
        }
        6 -> Row(Modifier.fillMaxWidth()) {
            Box(Modifier.width(3.dp).height(20.dp).clip(CircleShape).background(P.accent.copy(.5f)))
            Spacer(Modifier.width(10.dp)); T(b.text, 15, color = P.mute, lh = 22f)
        }
        7 -> Sep(0.dp)
        8 -> Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(rad(10)))) { NetImage(b.text, blockMod()) }
        9 -> {
            val us = b.text.split("\n")
            val h = if (Img.isBadge(us[0])) badgeH() else 150.dp
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                us.forEach { NetImage(it, rowImgMod(h)) }
            }
        }
        else -> T(b.text, 15, lh = 22f)
    }
}

/** Kontrol segmen ala iOS. */
@Composable
fun Seg(items: List<String>, sel: Int, on: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(rad(14))).background(P.fill).padding(3.dp)) {
        items.forEachIndexed { i, s ->
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(rad(11)))
                    .background(if (i == sel) P.accent else Color.Transparent)
                    .pressable(scale = .97f) { on(i) }.padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) { T(s, 14, FontWeight.SemiBold, if (i == sel) Color.White else P.mute, max = 1) }
        }
    }
}
