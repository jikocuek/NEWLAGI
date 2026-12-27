package com.gitpush.app

import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Token GitHub disimpan terenkripsi (AES-256-GCM, kunci di Android Keystore, tidak bisa diekspor).
 * Token lama yang masih berupa teks biasa (kunci "t") otomatis dimigrasikan saat pertama dibaca.
 */
object Vault {
    private const val ALIAS = "gitpush_token_key"
    private const val NEW = "t2"
    private const val OLD = "t"

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        g.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256).build()
        )
        return g.generateKey()
    }

    private fun seal(plain: String): String {
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.ENCRYPT_MODE, key())
        val out = c.iv + c.doFinal(plain.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(out, Base64.NO_WRAP)
    }

    private fun open(s: String): String? = runCatching {
        val all = Base64.decode(s, Base64.NO_WRAP)
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, all.copyOfRange(0, 12)))
        String(c.doFinal(all.copyOfRange(12, all.size)), Charsets.UTF_8)
    }.getOrNull()

    fun has(sp: SharedPreferences) = sp.contains(NEW) || sp.contains(OLD)

    /** Mengembalikan token, atau null bila tidak ada / tidak bisa didekripsi (mis. data dipulihkan ke perangkat lain). */
    fun load(sp: SharedPreferences): String? {
        sp.getString(NEW, null)?.let { return open(it) }
        val legacy = sp.getString(OLD, null) ?: return null
        save(sp, legacy)          // migrasi: enkripsi lalu hapus teks biasa
        return legacy
    }

    fun save(sp: SharedPreferences, token: String) {
        val sealed = runCatching { seal(token) }.getOrNull()
        // Bila Keystore gagal, token TIDAK ditulis sebagai teks biasa: pengguna cukup masuk lagi.
        sp.edit().apply { remove(OLD); if (sealed != null) putString(NEW, sealed) else remove(NEW) }.apply()
    }

    /** Semua akun (username ke token), disimpan sebagai satu blok terenkripsi. */
    fun accounts(sp: SharedPreferences): Map<String, String> {
        val j = sp.getString("accts", null)?.let { open(it) } ?: return emptyMap()
        return runCatching {
            val o = org.json.JSONObject(j)
            o.keys().asSequence().associateWith { o.getString(it) }
        }.getOrDefault(emptyMap())
    }

    fun putAccounts(sp: SharedPreferences, m: Map<String, String>) {
        val sealed = runCatching { seal(org.json.JSONObject(m).toString()) }.getOrNull() ?: return
        sp.edit().putString("accts", sealed).apply()
    }

    fun clear(sp: SharedPreferences) { sp.edit().remove(NEW).remove(OLD).apply() }
}
