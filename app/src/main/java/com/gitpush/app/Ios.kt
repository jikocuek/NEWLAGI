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

/** Kurva navigasi halus: akselerasi instan, deselerasi sutra tanpa pantulan berlebih. */
val IosEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
val EmphasizedEase = CubicBezierEasing(0.2f, 0f, 0f, 1f)
const val IOS_MS = 320

/** Push/pop halaman ala iOS modern: parallax halus + scale & fade lembut. */
fun iosNav(forward: Boolean, depth: Float): ContentTransform {
    val slideSpec = tween<IntOffset>(IOS_MS, easing = IosEase)
    val fadeSpec = tween<Float>(IOS_MS - 40, easing = IosEase)
    val t = if (forward) {
        (slideInHorizontally(slideSpec) { it } + fadeIn(tween(180, easing = LinearOutSlowInEasing))) togetherWith
            (slideOutHorizontally(slideSpec) { -it / 4 } + scaleOut(tween(IOS_MS, easing = IosEase), targetScale = 0.96f) + fadeOut(fadeSpec))
    } else {
        (slideInHorizontally(slideSpec) { -it / 4 } + scaleIn(tween(IOS_MS, easing = IosEase), initialScale = 0.96f) + fadeIn(fadeSpec)) togetherWith
            (slideOutHorizontally(slideSpec) { it } + fadeOut(tween(IOS_MS - 60, easing = FastOutLinearInEasing)))
    }
    t.targetContentZIndex = depth
    return t
}

/** Transisi antar tab utama: geser halus tipis + crossfade tanpa lompatan keras. */
fun tabNav(forward: Boolean): ContentTransform {
    val dir = if (forward) 1 else -1
    val offsetSpec = tween<IntOffset>(280, easing = IosEase)
    val fadeSpec = tween<Float>(220, easing = IosEase)
    return (slideInHorizontally(offsetSpec) { (it * 0.14f).toInt() * dir } +
        fadeIn(fadeSpec) +
        scaleIn(tween(280, easing = IosEase), initialScale = 0.985f)) togetherWith
        (slideOutHorizontally(offsetSpec) { -(it * 0.10f).toInt() * dir } +
            fadeOut(tween(160, easing = FastOutLinearInEasing)))
}

/** Pantulan karet progresif di ujung scroll — mulus 120Hz tanpa jitter. */
@Composable
fun Modifier.rubberBand(): Modifier {
    if (!Cfg.anim) return this
    val scope = rememberCoroutineScope()
    val limit = with(LocalDensity.current) { 180.dp.toPx() }
    val off = remember { mutableFloatStateOf(0f) }
    val conn = remember(limit) {
        object : NestedScrollConnection {
            var job: Job? = null
            fun settle(velocity: Float) {
                job?.cancel()
                job = scope.launch {
                    animate(
                        initialValue = off.floatValue,
                        targetValue = 0f,
                        initialVelocity = velocity,
                        animationSpec = spring(dampingRatio = 0.92f, stiffness = 260f)
                    ) { v, _ -> off.floatValue = v }
                }
            }
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                val o = off.floatValue
                if (o == 0f || available.y == 0f || sign(available.y) == sign(o)) return Offset.Zero
                job?.cancel()
                val next = o + available.y
                return if (sign(next) != sign(o)) {
                    off.floatValue = 0f
                    Offset(0f, -o)
                } else {
                    off.floatValue = next
                    Offset(0f, available.y)
                }
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y == 0f) return Offset.Zero
                job?.cancel()
                val ratio = (abs(off.floatValue) / limit).coerceIn(0f, 1f)
                val resist = 0.42f * (1f - ratio) * (1f - ratio)
                off.floatValue += available.y * resist
                return Offset(0f, available.y)
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (abs(off.floatValue) < 0.5f) {
                    off.floatValue = 0f
                    return Velocity.Zero
                }
                settle(available.y * 0.25f)
                return available
            }
            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (abs(off.floatValue) > 0.5f || abs(available.y) > 40f) {
                    settle((available.y * 0.12f).coerceIn(-600f, 600f))
                }
                return Velocity.Zero
            }
        }
    }
    return this.clipToBounds().nestedScroll(conn).graphicsLayer { translationY = off.floatValue }
}
