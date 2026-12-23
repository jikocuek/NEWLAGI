package com.gitpush.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.border
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** Pemuat sederhana. */
@Composable
fun Loader(modifier: Modifier = Modifier.fillMaxWidth()) =
    androidx.compose.material3.LinearProgressIndicator(modifier = modifier, color = P.accent, trackColor = P.fill)

/** Navigasi bawah datar: Beranda, Repo, Push, Profil. */
@Composable
fun TabBar(tab: Int, onTab: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    Column(Modifier.fillMaxWidth().background(P.card)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(P.rule))
        Row(Modifier.fillMaxWidth().navigationBarsPadding()) {
            listOf("Beranda" to G.Bolt, "Repo" to G.Folder, "Push" to G.Up, "Profil" to G.Person).forEachIndexed { i, item ->
                val c = if (tab == i) P.accent else P.mute
                Column(
                    Modifier.weight(1f).height(60.dp).pressable {
                        if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTab(i)
                    },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                ) {
                    Glyph(item.second, c, 22.dp, filled = tab == i)
                    Spacer(Modifier.height(3.dp))
                    T(item.first, 11, if (tab == i) FontWeight.Bold else FontWeight.Medium, c, max = 1)
                }
            }
        }
    }
}

/** Navbar atas; latar muncul setelah halaman digulir. */
@Composable
fun TopBar(
    title: String, collapsed: Boolean, modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null
) {
    Column(modifier.fillMaxWidth().background(if (collapsed) P.bg else Color.Transparent).statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(44.dp)) {
            if (collapsed) T(title, 16, FontWeight.SemiBold, max = 1, align = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 96.dp))
            Box(Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) { leading?.invoke() }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) { trailing?.invoke() }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(if (collapsed) P.rule else Color.Transparent))
    }
}

@Composable
fun BackButton(label: String, onClick: () -> Unit) =
    Row(Modifier.pressable(onClick = onClick).padding(vertical = 8.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Glyph(G.Next, P.accent, 16.dp, modifier = Modifier.graphicsLayer { rotationZ = 180f })
        Spacer(Modifier.width(4.dp))
        T(label, 15, FontWeight.Medium, P.accent, max = 1, modifier = Modifier.widthIn(max = 130.dp))
    }
