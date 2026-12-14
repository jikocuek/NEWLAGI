package com.gitpush.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Foreground service pendamping Push: menjaga proses tetap hidup selama push dan pemantauan Actions,
 * menampilkan progres di notifikasi, lalu notifikasi hasil di akhir. Pekerjaan sebenarnya ada di [Push].
 */
class PushService : Service() {
    private var monitor: Job? = null

    override fun onBind(i: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        ensureChannel(this)
        val first = build("Mengirim file ke GitHub…", 0, true)
        if (Build.VERSION.SDK_INT >= 29) startForeground(FG_ID, first, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        else startForeground(FG_ID, first)
        if (monitor?.isActive == true) return START_NOT_STICKY
        val vm = Push.vm
        val nm = getSystemService(NotificationManager::class.java)
        monitor = Push.scope.launch {
            var sawPush = false; var sawDl = false
            while (vm.busy || vm.watching || Dl.busy) {
                if (vm.busy || vm.watching) sawPush = true
                if (Dl.busy) sawDl = true
                val text = when {
                    vm.busy -> "Mengirim ${vm.done}/${vm.total} file…"
                    Dl.busy -> "Mengunduh ${Dl.name}" + (if (Dl.prog >= 0f) " · ${(Dl.prog * 100).toInt()}%" else "…")
                    else -> vm.runText.ifEmpty { "Memantau GitHub Actions…" }
                }
                val pct = if (vm.busy) (vm.prog * 100).toInt() else if (Dl.busy) (Dl.prog * 100).toInt() else 0
                runCatching { nm.notify(FG_ID, build(text, pct.coerceAtLeast(0), vm.busy || Dl.busy)) }
                delay(700)
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            val tail = if (vm.runState == 2 || vm.runState == 3) " · " + vm.runText else ""
            val parts = mutableListOf<String>()
            if (sawPush) parts += vm.summary.ifEmpty { "Push selesai" } + tail
            if (sawDl) parts += Dl.summary
            val done = parts.joinToString("\n").ifEmpty { "Selesai" }
            runCatching { nm.notify(DONE_ID, build(done, 0, false, finished = true)) }
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun build(text: String, pct: Int, ongoing: Boolean, finished: Boolean = false): Notification {
        val open = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pi = PendingIntent.getActivity(this, 1, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val b = NotificationCompat.Builder(this, CH)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle(if (finished) "GitPush selesai" else "GitPush sedang bekerja")
            .setContentText(text)
            .setColor(0xFF3558D4.toInt())
            .setContentIntent(pi)
            .setOnlyAlertOnce(true)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setOngoing(ongoing)
            .setAutoCancel(!ongoing)
        if (ongoing) b.setProgress(100, pct, pct <= 0)
        return b.build()
    }

    companion object {
        private const val CH = "push"
        private const val FG_ID = 2001
        private const val DONE_ID = 2002

        fun ensureChannel(ctx: Context) {
            if (Build.VERSION.SDK_INT >= 26) {
                val ch = NotificationChannel(CH, "Proses push", NotificationManager.IMPORTANCE_LOW)
                ch.description = "Progres dan hasil push ke GitHub"
                ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
            }
        }
    }
}
