package com.gitpush.app
import androidx.compose.foundation.background

import android.app.Activity
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/** Ikon aplikasi statis (login, welcome, tentang). */
@Composable
fun AppIcon(sz: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(sz)) {
        val s = size.minDimension
        drawTile(center, s, .28f)
        val k = s / 72f
        drawMark(k, center.x - 54f * k, center.y - 54f * k)
    }
}

/** Layar muat singkat: logo statis sampai data siap. */
@Composable
fun Splash(ready: Boolean, onReveal: () -> Unit, onDone: () -> Unit) {
    androidx.compose.runtime.LaunchedEffect(ready) { if (ready) { onReveal(); onDone() } }
    Box(Modifier.fillMaxSize().background(P.bg), contentAlignment = Alignment.Center) { AppIcon(72.dp) }
}
