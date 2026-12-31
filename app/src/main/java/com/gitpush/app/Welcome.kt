package com.gitpush.app

import androidx.compose.foundation.shape.CircleShape
import kotlin.math.sin
import kotlin.math.cos
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun Welcome(onDone: () -> Unit) {
    val intro = remember { Animatable(if (Cfg.anim) 0f else 1f) }
    LaunchedEffect(Unit) { intro.animateTo(1f, tween(2200, easing = LinearEasing)) }
    fun at(start: Float, len: Float = 0.25f) = FastOutSlowInEasing.transform(((intro.value - start) / len).coerceIn(0f, 1f))
    fun Modifier.enter(start: Float) = graphicsLayer {
        val v = at(start); alpha = v; translationY = (1f - v) * 16.dp.toPx()
    }
    Box(Modifier.fillMaxSize()) {
        Aurora(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp)) {
            Row(Modifier.enter(0f), verticalAlignment = Alignment.CenterVertically) {
                AppIcon(36.dp)
                Spacer(Modifier.width(10.dp))
                T("Push", 18, FontWeight.Bold, P.ink)
            }
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(Modifier.fillMaxWidth().enter(0.1f).glass(RoundedCornerShape(20.dp)).padding(20.dp)) {
                    T("main", 13, FontWeight.SemiBold, P.mute, family = Mono)
                    listOf("MainActivity.kt", "build.gradle.kts", "AndroidManifest.xml").forEachIndexed { i, name ->
                        Row(Modifier.fillMaxWidth().padding(top = 16.dp).enter(0.2f + i * 0.12f), verticalAlignment = Alignment.CenterVertically) {
                            T(name, 14, FontWeight.Medium, P.ink, family = Mono, max = 1, modifier = Modifier.weight(1f))
                            Box(
                                Modifier.size(10.dp).graphicsLayer { val v = at(0.55f + i * 0.1f, 0.1f); scaleX = v; scaleY = v }
                                    .clip(CircleShape).background(P.accent)
                            )
                        }
                    }
                    Box(Modifier.padding(top = 20.dp).fillMaxWidth().height(4.dp).clip(CircleShape).background(P.rule)) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(at(0.5f, 0.45f)).background(P.accent))
                    }
                }
            }
            T("Kelola repositori dari ponsel", 30, FontWeight.Bold, P.ink, lh = 36f, max = 3, modifier = Modifier.enter(0.3f))
            Spacer(Modifier.height(28.dp))
            Box(
                Modifier.fillMaxWidth().enter(0.4f).height(52.dp).clip(RoundedCornerShape(14.dp)).background(P.accent)
                    .pressable(onClick = onDone),
                contentAlignment = Alignment.Center
            ) { T("Mulai", 16, FontWeight.SemiBold, if (P.dark) Color(0xFF0F1113) else Color.White, max = 1) }
        }
    }
}
