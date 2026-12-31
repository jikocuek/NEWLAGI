package com.gitpush.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp

/** Hujan konfeti singkat saat push berhasil penuh. Tidak menangkap sentuhan. */
@Composable
fun Confetti() {
    val vm = Push.vm
    val win = !vm.busy && vm.resultUrl.isNotEmpty() && vm.runState != 3 && vm.log.none { !it.ok }
    var was by remember { mutableStateOf(win) }
    val t = remember { Animatable(1f) }
    LaunchedEffect(win) {
        val fresh = win && !was
        was = win
        if (fresh && Cfg.anim) { t.snapTo(0f); t.animateTo(1f, tween(1800, easing = LinearEasing)) }
    }
    if (t.value >= 1f) return
    val colors = listOf(P.accent, P.indigo, P.orange, P.green)
    Canvas(Modifier.fillMaxSize()) {
        val p = t.value
        repeat(70) { i ->
            val x = size.width * ((i * 0.618f) % 1f) + ((i % 7) - 3) * 14.dp.toPx() * p
            val y = size.height * (p * (0.7f + (i % 5) * 0.16f)) - (i % 9) * 18.dp.toPx()
            drawRect(colors[i % colors.size].copy(alpha = (1f - p * p)), Offset(x, y), Size(6.dp.toPx(), 10.dp.toPx()))
        }
    }
}
