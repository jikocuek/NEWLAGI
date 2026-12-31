package com.gitpush.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun Splash(ready: Boolean, onReveal: () -> Unit, onDone: () -> Unit) {
    val fade = remember { Animatable(1f) }
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(900); shown = true }
    LaunchedEffect(ready, shown) {
        if (ready && shown) { onReveal(); fade.animateTo(0f, tween(260)); onDone() }
    }
    val t = rememberInfiniteTransition(label = "dots")
    Column(
        Modifier.fillMaxSize().alpha(fade.value).background(P.bg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AppIcon(88.dp)
        Spacer(Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { i ->
                val a by t.animateFloat(0.2f, 1f, infiniteRepeatable(tween(480), RepeatMode.Reverse, StartOffset(i * 160)), label = "d$i")
                Box(Modifier.size(8.dp).alpha(a).clip(CircleShape).background(P.accent))
            }
        }
    }
}
