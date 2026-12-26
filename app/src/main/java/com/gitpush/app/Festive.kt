package com.gitpush.app

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.dp
import kotlin.math.*

@Composable
fun MascotStage(modifier: Modifier = Modifier, hide: Boolean = false, peek: Boolean = false, wave: Boolean = false) {
    Box(modifier, contentAlignment = Alignment.Center) { Mascot(Modifier.fillMaxSize(), hide, peek, wave) }
}
