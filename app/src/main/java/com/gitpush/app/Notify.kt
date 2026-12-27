package com.gitpush.app

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/** Notifikasi "versi baru tersedia" + jadwal pengecekan di latar belakang (tiap 1 jam, hanya saat ada internet). */
object UpdateNotifier {
    private const val CH = "updates"

    private fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(CH, "Pembaruan aplikasi", NotificationManager.IMPORTANCE_DEFAULT)
            ch.description = "Pemberitahuan saat versi baru Push tersedia"
            ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    /** false = notifikasi diblokir / izin belum diberikan. */
    fun notify(ctx: Context, info: UpdateInfo): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false
        if (!NotificationManagerCompat.from(ctx).areNotificationsEnabled()) return false
        ensureChannel(ctx)
        val open = Intent(ctx, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra("update", true)
        val pi = PendingIntent.getActivity(ctx, 0, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val text = info.title + (if (info.size > 0) " · ${fmt(info.size)}" else "")
        val n = NotificationCompat.Builder(ctx, CH)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("Pembaruan Push tersedia")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text + "\n" + info.notes.trim().take(240) + "\n\nKetuk untuk memperbarui."))
            .setColor(0xFF087A66.toInt())
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        NotificationManagerCompat.from(ctx).notify(1001, n)
        return true
    }

    /** Tandai "sudah diberi tahu" hanya bila notifikasinya benar-benar tampil. */
    fun notifyOnce(ctx: Context, info: UpdateInfo) {
        val sp = ctx.getSharedPreferences("gp", 0)
        if (info.code > sp.getLong("notified", 0L) && notify(ctx, info)) sp.edit().putLong("notified", info.code).apply()
    }

    fun schedule(ctx: Context, on: Boolean) {
        val wm = WorkManager.getInstance(ctx)
        if (!on) { wm.cancelUniqueWork("upd"); return }
        val req = PeriodicWorkRequestBuilder<UpdateWorker>(1, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        wm.enqueueUniquePeriodicWork("upd", ExistingPeriodicWorkPolicy.UPDATE, req)
    }
}

class UpdateWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        Cfg.load(applicationContext)
        val sp = applicationContext.getSharedPreferences("gp", 0)
        if (!sp.getBoolean("nupd", true)) return Result.success()
        val token = Vault.load(sp) ?: return Result.success()
        val custom = sp.getString("urepo", "") ?: ""
        val login = sp.getString("login", "") ?: ""
        if (custom.isBlank() && BuildConfig.UPDATE_REPO.isBlank() && login.isBlank()) return Result.success()
        val repo = updateSource(custom, login)
        if (Api.token.isEmpty()) Api.token = token
        val info = runCatching { Updater.check(applicationContext, repo) }.getOrNull() ?: return Result.success()
        // satu notifikasi per build baru
        UpdateNotifier.notifyOnce(applicationContext, info)
        return Result.success()
    }
}
