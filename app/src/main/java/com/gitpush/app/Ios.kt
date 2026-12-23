package com.gitpush.app

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Kurva navigasi ala iOS: cepat di awal, mendarat sangat halus. */
val IosEase = CubicBezierEasing(.32f, .72f, 0f, 1f)
const val IOS_MS = 450

/** Push/pop halaman ala iOS: halaman baru menutup penuh, halaman lama bergeser 30% (parallax). */
fun iosNav(forward: Boolean, depth: Float): ContentTransform {
    val spec = tween<IntOffset>(IOS_MS, easing = IosEase)
    val t = if (forward)
        slideInHorizontally(spec) { it } togetherWith slideOutHorizontally(spec) { -it * 3 / 10 }
    else
        slideInHorizontally(spec) { -it * 3 / 10 } togetherWith slideOutHorizontally(spec) { it }
    t.targetContentZIndex = depth
    return t
}

/** Pantulan karet di ujung scroll seperti iOS (menggantikan efek regang Android). */
@Composable
fun Modifier.rubberBand(): Modifier {
    if (!Cfg.anim) return this
    val scope = rememberCoroutineScope()
    val limit = with(LocalDensity.current) { 220.dp.toPx() }
    val off = remember { mutableFloatStateOf(0f) }
    val conn = remember(limit) {
        object : NestedScrollConnection {
            var job: Job? = null
            fun settle(velocity: Float) {
                job?.cancel()
                job = scope.launch {
                    animate(off.floatValue, 0f, velocity, spring(dampingRatio = 1f, stiffness = 220f)) { v, _ -> off.floatValue = v }
                }
            }
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                job?.cancel()
                val o = off.floatValue
                if (o == 0f || available.y == 0f || sign(available.y) == sign(o)) return Offset.Zero
                val next = o + available.y
                return if (sign(next) != sign(o)) { off.floatValue = 0f; Offset(0f, -o) }
                else { off.floatValue = next; Offset(0f, available.y) }
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y == 0f) return Offset.Zero
                val resist = .5f * (1f - (abs(off.floatValue) / limit).coerceAtMost(1f))
                off.floatValue += available.y * resist
                return Offset(0f, available.y)
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (off.floatValue == 0f) return Velocity.Zero
                settle(available.y * .3f)
                return available
            }
            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (available.y != 0f) settle(available.y * .2f)
                return available
            }
        }
    }
    return this.clipToBounds().nestedScroll(conn).graphicsLayer { translationY = off.floatValue }
}
