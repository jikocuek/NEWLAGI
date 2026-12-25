package com.gitpush.app

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

private val Season.track: Int
    get() = when (this) {
        Season.NewYear -> R.raw.tahunbaru
        Season.Imlek -> R.raw.imlek
        Season.Ramadan -> R.raw.ramadan
        Season.Lebaran -> R.raw.lebaran
        Season.Adha -> R.raw.adha
        Season.Merdeka -> R.raw.merdeka
        Season.Natal -> R.raw.natal
    }

/** Memutar musik musim yang aktif. Berhenti saat aplikasi di latar belakang. */
@Composable
fun SeasonMusic() {
    val ctx = LocalContext.current.applicationContext
    val owner = LocalLifecycleOwner.current
    val track = if (Cfg.music) Cfg.season?.track else null
    DisposableEffect(track, owner) {
        val attr = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        val mp = track?.let { MediaPlayer.create(ctx, it, attr, 0) }?.apply {
            isLooping = true
            setVolume(.35f, .35f)
        }
        val watch = LifecycleEventObserver { _, e ->
            if (e == Lifecycle.Event.ON_START) mp?.start()
            if (e == Lifecycle.Event.ON_STOP) mp?.pause()
        }
        owner.lifecycle.addObserver(watch)
        onDispose {
            owner.lifecycle.removeObserver(watch)
            mp?.release()
        }
    }
}
