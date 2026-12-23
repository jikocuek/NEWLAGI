package com.gitpush.app

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** File yang dikirim dari aplikasi lain lewat menu Bagikan; dikonsumsi oleh tab Push. */
object Incoming {
    var uris by mutableStateOf<List<Uri>>(emptyList())

    fun from(i: Intent?) {
        if (i == null) return
        if (i.action != Intent.ACTION_SEND && i.action != Intent.ACTION_SEND_MULTIPLE) return
        val l = LinkedHashSet<Uri>()
        val many = i.action == Intent.ACTION_SEND_MULTIPLE
        runCatching {
            @Suppress("DEPRECATION")
            if (many) i.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)?.let { l.addAll(it) }
            else i.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)?.let { l.add(it) }
        }
        i.clipData?.let { c -> for (k in 0 until c.itemCount) c.getItemAt(k).uri?.let { l.add(it) } }
        if (l.isNotEmpty()) uris = l.toList()
    }
}
