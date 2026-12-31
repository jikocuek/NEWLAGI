package com.gitpush.app

import android.app.Activity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Ikon aplikasi statis (tentang, pembaruan, badge). */
@Composable
fun AppIcon(sz: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(sz), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(sz)) { drawPushLogo(intro = 1f, loop = -1f, withTile = true) }
    }
}


/** Posisi logo di halaman tujuan agar logo dari Splash dapat mendarat mulus di sana. */
object LogoSpot {
    var rect by mutableStateOf<Rect?>(null)
    var flying by mutableStateOf(false)
    var owner by mutableStateOf<Any?>(null)
}
