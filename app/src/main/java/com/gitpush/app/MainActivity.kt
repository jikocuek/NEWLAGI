@file:OptIn(ExperimentalTextApi::class)

package com.gitpush.app

import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.blur
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.ui.graphics.lerp

import androidx.lifecycle.Lifecycle
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.ExperimentalFoundationApi
import android.Manifest
import android.app.Activity
import android.os.Build
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.unit.IntOffset
import kotlin.math.abs
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.unit.Dp
import androidx.documentfile.provider.DocumentFile
import java.text.SimpleDateFormat
import java.util.Date
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.Locale
import java.util.zip.ZipInputStream

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Minta refresh rate tertinggi layar (90/120 Hz) supaya animasi terasa mulus
        runCatching {
            @Suppress("DEPRECATION")
            val best = windowManager.defaultDisplay.supportedModes.maxByOrNull { it.refreshRate }
            if (best != null) window.attributes = window.attributes.also { it.preferredDisplayModeId = best.modeId }
        }
        if (intent?.getBooleanExtra("update", false) == true) Cfg.openUpdate = true
        if (savedInstanceState == null) Incoming.from(intent)
        setContent { App() }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("update", false)) Cfg.openUpdate = true
        Incoming.from(intent)
    }
}

// =====================================================================
//  iOS design system — system colors, grouped lists, large titles
// =====================================================================

@Immutable
class Pal(
    val bg: Color, val card: Color, val ink: Color, val mute: Color, val rule: Color,
    val accent: Color, val danger: Color, val green: Color, val orange: Color, val indigo: Color,
    val fill: Color, val bar: Color, val dark: Boolean,
    val style: Int = 0,                       // 0 iOS, 1 Glass, 2 Clay
    val font: FontFamily = FontFamily.Default, val head: FontFamily = FontFamily.Default   // diisi buildPal
)

// Liquid Glass: permukaan translusen di atas latar berwarna, tepi spekular, kontras tinggi untuk teks.
val LightPal = Pal(
    bg = Color(0xFFF4F7F6), card = Color(0xFFFFFFFF), ink = Color(0xFF0E171D), mute = Color(0xFF5D6E79),
    rule = Color(0x180E171D), accent = Color(0xFF009B72), danger = Color(0xFFD92D20), green = Color(0xFF009B72),
    orange = Color(0xFFD97706), indigo = Color(0xFF0088B8), fill = Color(0x160E171D), bar = Color(0xEBF4F7F6), dark = false
)
val DarkPal = Pal(
    bg = Color(0xFF070B0F), card = Color(0xFF10171F), ink = Color(0xFFF2F6F8), mute = Color(0xFF8396A3),
    rule = Color(0x17FFFFFF), accent = Color(0xFF10E89E), danger = Color(0xFFFF5A52), green = Color(0xFF10E89E),
    orange = Color(0xFFFFA938), indigo = Color(0xFF00C8FF), fill = Color(0x2890A4B4), bar = Color(0xEB0E151D), dark = true
)
val LocalPal = staticCompositionLocalOf { LightPal }
val P: Pal @Composable @ReadOnlyComposable get() = LocalPal.current

/** Radius sudut adaptif mengikuti gaya tema aktif (Modern, Glass, Clay). */
fun rad(base: Int): Dp = when (Cfg.style) {
    1 -> (base + 4).coerceAtMost(32).dp
    2 -> (base + 8).coerceAtMost(36).dp
    else -> base.dp
}

/** Ketebalan garis pemisah tipis sesuai gaya tema aktif. */
fun ruleW(): Dp = if (Cfg.style == 2) 1.dp else 0.7.dp

/** Permukaan kartu sesuai tema dengan efek kedalaman halus. */
@Composable
fun Modifier.glass(shape: Shape, elevation: Dp = 0.dp, strong: Boolean = false): Modifier {
    val base = if (strong) this else this.scrollTilt()
    val dark = P.dark
    return when (Cfg.style) {
        1 -> base.clip(shape)
            .background(if (strong) P.bg.copy(0.95f) else P.card)
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(if (dark) 0.28f else 0.85f),
                        Color.White.copy(0.05f),
                        P.accent.copy(if (dark) 0.14f else 0.18f)
                    )
                ),
                shape
            )
        2 -> base.shadow(8.dp, shape, ambientColor = P.accent.copy(0.16f), spotColor = Color.Black.copy(0.24f)).clip(shape)
            .background(P.card)
            .border(
                2.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(if (dark) 0.16f else 0.95f),
                        Color.Transparent,
                        Color.Black.copy(if (dark) 0.28f else 0.10f)
                    )
                ),
                shape
            )
        else -> base.clip(shape)
            .background(if (strong) P.bar.copy(alpha = 0.98f) else P.card.copy(alpha = if (dark) 0.94f else 0.98f))
            .border(0.8.dp, P.rule, shape)
    }
}

/**
 * Efek scroll sangat halus di lapisan gambar saja (tanpa memicu rekomposisi).
 * Kartu hanya miring tipis saat masuk/keluar tepi layar, sehingga scroll terasa 120Hz mulus.
 */
fun Modifier.scrollTilt(): Modifier = composed {
    if (!Cfg.anim) return@composed Modifier
    val tilt = remember { mutableFloatStateOf(0f) }
    Modifier
        .onGloballyPositioned { c ->
            val root = c.findRootCoordinates()
            val screen = root.size.height.toFloat().coerceAtLeast(1f)
            val y = c.positionInRoot().y
            val h = c.size.height.toFloat()
            val zone = minOf(h, screen * 0.22f).coerceAtLeast(1f)
            val enter = ((y + h - screen) / zone).coerceIn(0f, 1f)
            val leave = (-y / zone).coerceIn(0f, 1f)
            tilt.floatValue = enter - leave
        }
        .graphicsLayer {
            val k = tilt.floatValue
            rotationX = 6f * k
            val z = 1f - 0.025f * kotlin.math.abs(k)
            scaleX = z; scaleY = z
            alpha = 1f - 0.14f * kotlin.math.abs(k)
            compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
            cameraDistance = 16f * density
        }
}

/** Latar layar selaras palet merek (obsidian/light neutral + pendar emerald-cyan lembut). */
fun Modifier.themedBg(): Modifier = composed {
    val bg = P.bg; val st = Cfg.style; val a = P.accent; val b = P.indigo; val dark = P.dark
    Modifier.drawWithCache {
        val al = when (st) {
            1 -> if (dark) 0.26f else 0.22f
            2 -> if (dark) 0.14f else 0.12f
            else -> if (dark) 0.10f else 0.07f
        }
        val blobs = listOf(
            Triple(a, 0.12f, 0.08f),
            Triple(b, 0.94f, 0.42f),
            Triple(a, 0.18f, 0.92f)
        ).map { (c, x, y) ->
            val o = Offset(size.width * x, size.height * y)
            val r = (size.width * 0.85f).coerceAtLeast(1f)
            o to (r to Brush.radialGradient(listOf(c.copy(al), Color.Transparent), o, r))
        }
        onDrawBehind {
            drawRect(bg)
            blobs.forEach { (o, pair) -> drawCircle(pair.second, pair.first, o) }
        }
    }
}

/** Latar polos. */
@Composable
fun Backdrop(modifier: Modifier = Modifier) = Box(modifier.fillMaxSize().themedBg())

val Jk = FontFamily(
    listOf(400, 500, 600, 700, 800).map { w ->
        Font(R.font.plus_jakarta_sans, FontWeight(w), FontStyle.Normal, variationSettings = FontVariation.Settings(FontWeight(w), FontStyle.Normal))
    }
)
val Mono = FontFamily.Monospace

const val MAX_FILE = 40L * 1024 * 1024

// Animasi soft & buttery: damping tinggi = tidak goyang, stiffness sedang = tidak kaku
private val Ease = FastOutSlowInEasing
private val SoftEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)          // ease-out yang sangat halus
private val SoftSpring = spring<Float>(dampingRatio = 1f, stiffness = 260f)
private val PressSpring = spring<Float>(dampingRatio = 1f, stiffness = 600f)
private val SwitchSpring = spring<Float>(dampingRatio = 0.82f, stiffness = 380f)

val Palette = listOf(
    Color(0xFF007AFF), Color(0xFF34C759), Color(0xFFFF9500), Color(0xFFAF52DE),
    Color(0xFFFF2D55), Color(0xFF5AC8FA), Color(0xFF5856D6), Color(0xFFFFCC00)
)

fun langColor(l: String): Color = when (l) {
    "Kotlin" -> Color(0xFFA97BFF); "Java" -> Color(0xFFB07219); "JavaScript" -> Color(0xFFF1E05A)
    "TypeScript" -> Color(0xFF3178C6); "Python" -> Color(0xFF3572A5); "HTML" -> Color(0xFFE34C26)
    "CSS" -> Color(0xFF563D7C); "Shell" -> Color(0xFF89E051); "C++" -> Color(0xFFF34B7D)
    "C" -> Color(0xFF8E8E93); "Go" -> Color(0xFF00ADD8); "Rust" -> Color(0xFFDEA584)
    "Swift" -> Color(0xFFF05138); "Dart" -> Color(0xFF00B4AB); "PHP" -> Color(0xFF4F5D95)
    "Ruby" -> Color(0xFFCC342D)
    else -> Palette[(l.hashCode() and 0x7fffffff) % Palette.size]
}

@Composable
fun T(
    text: String, size: Int = 17, weight: FontWeight = FontWeight.Normal, color: Color = P.ink,
    family: FontFamily = P.font, ls: Float = 0f, lh: Float = 0f,
    max: Int = Int.MAX_VALUE, align: TextAlign? = null, modifier: Modifier = Modifier
) = Text(
    text, modifier, color = color, fontSize = size.sp, fontWeight = weight, fontFamily = family,
    letterSpacing = ls.sp, lineHeight = if (lh > 0f) lh.sp else TextUnit.Unspecified,
    textAlign = align, maxLines = max, overflow = TextOverflow.Ellipsis
)

/** Masuk bertahap lembut (fade + naik halus), benar-benar mengikuti indeks i. */
@Composable
fun Modifier.reveal(i: Int = 0): Modifier {
    if (!Cfg.anim) return this
    var shown by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!shown) {
            if (i > 0) delay((i.coerceAtMost(8) * 45L))
            shown = true
        }
    }
    val a = animateFloatAsState(
        if (shown) 1f else 0f,
        tween(360, easing = IosEase),
        label = "reveal"
    )
    return this.graphicsLayer {
        val v = a.value
        alpha = v.coerceIn(0f, 1f)
        translationY = (1f - v) * 20.dp.toPx()
        val z = 0.975f + 0.025f * v
        scaleX = z; scaleY = z
        compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
    }
}

/** Tap target: soft spring scale (buttons) atau highlight abu-abu (list rows). */
@Composable
fun Modifier.pressable(enabled: Boolean = true, scale: Float = .97f, hl: Boolean = false, onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s = animateFloatAsState(if (pressed) (if (hl) .975f else scale) else 1f, spring(dampingRatio = .8f, stiffness = 900f), label = "press")
    val ink = P.ink
    val hc = animateFloatAsState(if (pressed && hl) 1f else 0f, tween(120, easing = SoftEase), label = "hl")
    return this.graphicsLayer { scaleX = s.value; scaleY = s.value }
        .drawBehind { if (hc.value > 0f) drawRect(ink.copy(.07f * hc.value)) }
        .clickable(interactionSource = src, indication = null, enabled = enabled, onClick = onClick)
}

// ---------- Glyphs (SF-Symbols-like, drawn with Canvas) ----------

enum class G { Folder, Doc, Lock, Globe, Star, Up, Person, Trash, Search, Next, Check, Plus, Bolt, Gear, Info, Home }

private val IconPaths: Map<G, String> = mapOf(
    G.Folder to "M3 7.5C3 5.8 4.3 4.5 6 4.5H9L11.5 7H18C19.7 7 21 8.3 21 10V16.5C21 18.2 19.7 19.5 18 19.5H6C4.3 19.5 3 18.2 3 16.5Z",
    G.Doc to "M7 3H14L19 8V18.5C19 19.9 17.9 21 16.5 21H7.5C6.1 21 5 19.9 5 18.5V5C5 3.9 5.9 3 7 3ZM14 3V8H19M9 13H15M9 17H13",
    G.Lock to "M8 10.5H16C17.7 10.5 19 11.8 19 13.5V17.5C19 19.2 17.7 20.5 16 20.5H8C6.3 20.5 5 19.2 5 17.5V13.5C5 11.8 6.3 10.5 8 10.5ZM8 10.5V7.5C8 5.3 9.8 3.5 12 3.5C14.2 3.5 16 5.3 16 7.5V10.5",
    G.Globe to "M12 3C17 3 21 7 21 12C21 17 17 21 12 21C7 21 3 17 3 12C3 7 7 3 12 3ZM3.5 12H20.5M12 3C9.5 5.5 8.5 8.5 8.5 12C8.5 15.5 9.5 18.5 12 21C14.5 18.5 15.5 15.5 15.5 12C15.5 8.5 14.5 5.5 12 3",
    G.Star to "M12 3.5L14.6 8.9L20.5 9.7L16.2 13.8L17.3 19.7L12 16.8L6.7 19.7L7.8 13.8L3.5 9.7L9.4 8.9Z",
    G.Up to "M12 15.5V3.5M7 8.5L12 3.5L17 8.5M4 14.5V17C4 18.9 5.6 20.5 7.5 20.5H16.5C18.4 20.5 20 18.9 20 17V14.5",
    G.Person to "M12 3.5C14.2 3.5 16 5.3 16 7.5C16 9.7 14.2 11.5 12 11.5C9.8 11.5 8 9.7 8 7.5C8 5.3 9.8 3.5 12 3.5ZM4.5 20.5C5 16.5 8 14.5 12 14.5C16 14.5 19 16.5 19.5 20.5Z",
    G.Trash to "M4 6.5H20M9 6.5V4.8C9 4 9.6 3.5 10.3 3.5H13.7C14.4 3.5 15 4 15 4.8V6.5M6 6.5L7 18.7C7.1 19.7 8 20.5 9 20.5H15C16 20.5 16.9 19.7 17 18.7L18 6.5M10 10.5V16M14 10.5V16",
    G.Search to "M11 4C14.9 4 18 7.1 18 11C18 14.9 14.9 18 11 18C7.1 18 4 14.9 4 11C4 7.1 7.1 4 11 4ZM16 16L20.5 20.5",
    G.Next to "M9 5L16 12L9 19",
    G.Check to "M4.5 12.5L9.5 17.5L19.5 7",
    G.Plus to "M12 5V19M5 12H19",
    G.Home to "M3.5 10.5L12 3.5L20.5 10.5V18.5C20.5 19.6 19.6 20.5 18.5 20.5H15V14.5H9V20.5H5.5C4.4 20.5 3.5 19.6 3.5 18.5Z",
    G.Bolt to "M13 2.5L4.5 13.5H11L10 21.5L19.5 10H13Z",
    G.Gear to "M4 7H10M16 7H20M13 4C14.7 4 16 5.3 16 7C16 8.7 14.7 10 13 10C11.3 10 10 8.7 10 7C10 5.3 11.3 4 13 4ZM4 17H8M14 17H20M11 14C12.7 14 14 15.3 14 17C14 18.7 12.7 20 11 20C9.3 20 8 18.7 8 17C8 15.3 9.3 14 11 14Z",
    G.Info to "M12 3C17 3 21 7 21 12C21 17 17 21 12 21C7 21 3 17 3 12C3 7 7 3 12 3ZM12 11V16.5M12 7.5V7.6"
)
private val ClosedIcons = setOf(G.Folder, G.Doc, G.Lock, G.Globe, G.Star, G.Person, G.Bolt, G.Info, G.Home)

@Composable
fun Glyph(g: G, color: Color, sz: Dp = 22.dp, filled: Boolean = false, modifier: Modifier = Modifier) {
    val path = remember(g) { androidx.compose.ui.graphics.vector.PathParser().parsePathString(IconPaths.getValue(g)).toPath() }
    androidx.compose.foundation.Canvas(modifier.size(sz)) {
        val k = size.minDimension / 24f
        drawContext.transform.scale(k, k, Offset.Zero)
        // duotone: isi tipis saat aktif, garis tetap tegas
        if (filled && g in ClosedIcons) drawPath(path, color, alpha = .22f)
        drawPath(path, color, style = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 1.9f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        drawContext.transform.scale(1f / k, 1f / k, Offset.Zero)
    }
}

@Composable
fun IconTile(g: G, bg: Color, sz: Dp = 30.dp, filled: Boolean = true) {
    Box(Modifier.size(sz).clip(RoundedCornerShape(rad(8))).background(bg.copy(.14f)), contentAlignment = Alignment.Center) {
        Glyph(g, bg, sz * .6f, filled)
    }
}


// ---------- Navigation chrome ----------

@Composable
fun statusTop(): Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 44.dp


@Composable
fun PlusButton(onClick: () -> Unit) =
    Box(Modifier.size(32.dp).clip(CircleShape).background(P.accent.copy(.14f)).pressable(scale = .9f, onClick = onClick), contentAlignment = Alignment.Center) {
        Glyph(G.Plus, P.accent, 16.dp)
    }

@Composable
fun LargeTitle(title: String, sub: String? = null, modifier: Modifier = Modifier) =
    Column(modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        T(title, 28, FontWeight.Bold, ls = -0.5f, max = 1, family = P.head)
        if (sub != null) T(sub, 14, color = P.mute, modifier = Modifier.padding(top = 2.dp))
    }


// ---------- Grouped lists & forms ----------

@Composable
fun Sep(inset: Dp = 16.dp) =
    Box(Modifier.fillMaxWidth().padding(start = inset).height(ruleW()).background(P.rule))

@Composable
fun Group(
    header: String? = null, footer: String? = null, modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier.fillMaxWidth()) {
        if (header != null) T(header, 13, FontWeight.SemiBold, P.mute, max = 1,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        Column(
            Modifier.fillMaxWidth().animateContentSize(spring(dampingRatio = .9f, stiffness = 500f)).glass(RoundedCornerShape(rad(14))),
            content = content
        )
        if (footer != null) T(footer, 13, color = P.mute, lh = 18f, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 7.dp))
    }
}

@Composable
fun ListRow(
    title: String, sub: String? = null, titleColor: Color = P.ink,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val m = if (onClick != null) Modifier.pressable(hl = true, onClick = onClick) else Modifier
    Row(Modifier.fillMaxWidth().then(m).padding(horizontal = 16.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) { leading(); Spacer(Modifier.width(12.dp)) }
        Column(Modifier.weight(1f)) {
            T(title, 17, color = titleColor, max = 1)
            if (sub != null) T(sub, 13, color = P.mute, lh = 17f, max = 2)
        }
        if (trailing != null) { Spacer(Modifier.width(8.dp)); trailing() }
    }
}

@Composable
fun EButton(text: String, modifier: Modifier = Modifier.fillMaxWidth(), kind: BK = BK.Primary, enabled: Boolean = true, onClick: () -> Unit) {
    val a by animateFloatAsState(if (enabled) 1f else .4f, tween(200), label = "ba")
    val bg = when (kind) { BK.Primary -> P.accent; BK.Danger -> P.danger; BK.Tinted -> P.accent.copy(.14f) }
    val fg = when (kind) {
        BK.Tinted -> P.accent
        BK.Danger -> Color.White
        BK.Primary -> if (bg.red * 0.299f + bg.green * 0.587f + bg.blue * 0.114f > 0.58f) Color(0xFF06130E) else Color.White
    }
    Box(modifier.graphicsLayer { alpha = a }.pressable(enabled, onClick = onClick).clip(RoundedCornerShape(rad(14))).background(bg)
        .padding(vertical = 14.dp, horizontal = 22.dp), contentAlignment = Alignment.Center) {
        T(text, 15, FontWeight.Bold, fg, max = 1)
    }
}

enum class BK { Primary, Tinted, Danger }

@Composable
fun ELink(text: String, color: Color = P.accent, modifier: Modifier = Modifier, size: Int = 15, onClick: () -> Unit) =
    T(text, size, FontWeight.Medium, color, max = 1,
        modifier = modifier.pressable(scale = .94f, onClick = onClick).padding(vertical = 8.dp, horizontal = 4.dp))

/** Stacked, filled text field (login, confirmation). */
@Composable
fun EField(
    v: String, on: (String) -> Unit, label: String, hint: String = "", password: Boolean = false,
    mono: Boolean = false, modifier: Modifier = Modifier.fillMaxWidth()
) {
    val src = remember { MutableInteractionSource() }
    val focused by src.collectIsFocusedAsState()
    val line by animateColorAsState(if (focused) P.accent else Color.Transparent, tween(200), label = "fc")
    val sh = RoundedCornerShape(rad(18))
    val fam = if (mono) Mono else Jk
    Column(modifier) {
        T(label, 13, color = P.mute, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
        BasicTextField(
            v, on, singleLine = true, interactionSource = src,
            textStyle = TextStyle(color = P.ink, fontSize = 17.sp, fontFamily = fam),
            cursorBrush = SolidColor(P.accent),
            keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else KeyboardType.Text),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box(Modifier.fillMaxWidth().clip(sh).background(P.fill).border(1.5.dp, line, sh).padding(horizontal = 14.dp, vertical = 13.dp)) {
                    if (v.isEmpty()) T(hint, 17, color = P.mute.copy(.6f), family = fam, max = 1)
                    inner()
                }
            }
        )
    }
}

/** Inline form row: label on the left, right-aligned value (iOS Form). */
@Composable
fun FieldRow(label: String, v: String, on: (String) -> Unit, hint: String = "", mono: Boolean = false, password: Boolean = false) {
    val fam = if (mono) Mono else Jk
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        T(label, 17, max = 1, modifier = Modifier.width(88.dp))
        BasicTextField(
            v, on, singleLine = true,
            textStyle = TextStyle(color = P.ink, fontSize = 17.sp, fontFamily = fam, textAlign = TextAlign.End),
            cursorBrush = SolidColor(P.accent),
            keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else KeyboardType.Text),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    if (v.isEmpty()) T(hint, 17, color = P.mute.copy(.6f), family = fam, align = TextAlign.End, max = 1, modifier = Modifier.fillMaxWidth())
                    inner()
                }
            }
        )
    }
}

@Composable
fun ESwitch(on: Boolean, onChange: (Boolean) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val x by animateDpAsState(if (on) 20.dp else 0.dp, spring(dampingRatio = .82f, stiffness = 380f), label = "sw")
    val track by animateColorAsState(if (on) P.green else P.mute.copy(.3f), tween(200, easing = SoftEase), label = "st")
    Box(
        Modifier.width(51.dp).height(31.dp).clip(CircleShape).background(track)
            .pressable(scale = 1f) { if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onChange(!on) }
            .padding(2.dp)
    ) {
        Box(Modifier.offset(x = x).size(27.dp).shadow(3.dp, CircleShape).background(Color.White, CircleShape), contentAlignment = Alignment.Center) {
            AnimatedVisibility(on, enter = scaleIn(spring(dampingRatio = .5f)) + fadeIn(), exit = scaleOut() + fadeOut()) { Glyph(G.Check, P.green, 14.dp) }
        }
    }
}

@Composable
fun ToggleRow(label: String, sub: String, on: Boolean, onChange: (Boolean) -> Unit) =
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            T(label, 17, max = 1)
            T(sub, 13, color = P.mute, lh = 17f)
        }
        Spacer(Modifier.width(12.dp))
        ESwitch(on, onChange)
    }

/** Row that expands inline into a checkmark list. */
@Composable
fun Selector(label: String, value: String, options: List<String>, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val rot by animateFloatAsState(if (open) 90f else 0f, tween(260, easing = Ease), label = "rot")
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().pressable(hl = true) { open = !open }.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            T(label, 17, max = 1)
            Spacer(Modifier.width(12.dp))
            T(value, 17, color = P.mute, max = 1, align = TextAlign.End, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(6.dp))
            Glyph(G.Next, P.mute.copy(.7f), 14.dp, modifier = Modifier.graphicsLayer { rotationZ = rot })
        }
        AnimatedVisibility(
            open,
            enter = expandVertically(tween(260, easing = Ease)) + fadeIn(tween(260)),
            exit = shrinkVertically(tween(220, easing = Ease)) + fadeOut(tween(140))
        ) {
            Column(Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState())) {
                options.forEach { o ->
                    Sep()
                    Row(
                        Modifier.fillMaxWidth().pressable(hl = true) { onPick(o); open = false }.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        T(o, 16, if (o == value) FontWeight.SemiBold else FontWeight.Normal,
                            if (o == value) P.accent else P.ink, max = 1, modifier = Modifier.weight(1f))
                        if (o == value) Glyph(G.Check, P.accent, 18.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(q: String, onQ: (String) -> Unit, modifier: Modifier = Modifier, hint: String = "Cari repository") {
    Row(
        modifier.fillMaxWidth().glass(RoundedCornerShape(rad(12))).padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Glyph(G.Search, P.mute, 16.dp)
        Spacer(Modifier.width(8.dp))
        BasicTextField(
            q, onQ, singleLine = true,
            textStyle = TextStyle(color = P.ink, fontSize = 17.sp, fontFamily = Jk),
            cursorBrush = SolidColor(P.accent), modifier = Modifier.weight(1f),
            decorationBox = { inner -> Box { if (q.isEmpty()) T(hint, 17, color = P.mute, max = 1); inner() } }
        )
        if (q.isNotEmpty()) Box(
            Modifier.size(18.dp).clip(CircleShape).background(P.mute.copy(.55f)).pressable { onQ("") },
            contentAlignment = Alignment.Center
        ) { Glyph(G.Plus, Color.White, 10.dp, modifier = Modifier.graphicsLayer { rotationZ = 45f }) }
    }
}

@Composable
fun Avatar(url: String, rev: Int, name: String, size: Dp, border: Color? = null, modifier: Modifier = Modifier) {
    val full = if (url.isEmpty()) "" else if (url.contains("?")) "$url&s=320" else "$url?s=320"
    var raw by remember(full) { mutableStateOf(Api.imgCache[full]) }
    LaunchedEffect(full, rev) {
        if (full.isNotEmpty()) {
            val nb = withContext(Dispatchers.IO) { Api.image(full) }
            if (nb != null && raw?.sameAs(nb) != true) raw = nb
        }
    }
    Box(
        modifier.size(size).clip(CircleShape).background(P.accent.copy(.15f))
            .then(if (border != null) Modifier.border(2.dp, border, CircleShape) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(raw, animationSpec = tween(200), label = "avatar") { b ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (b != null) {
                    val ib = remember(b) { b.asImageBitmap() }
                    Image(bitmap = ib, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                } else T(name.take(1).uppercase(), (size.value * 0.4f).toInt(), FontWeight.Bold, P.accent)
            }
        }
    }
}

@Composable
fun LivePill(synced: String, onDark: Boolean = false) {
    val t = rememberInfiniteTransition(label = "live")
    val a by t.animateFloat(.35f, 1f, infiniteRepeatable(tween(900, easing = Ease), RepeatMode.Reverse), label = "la")
    Row(
        Modifier.clip(CircleShape).background(if (onDark) Color.White.copy(.18f) else P.fill).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(7.dp).graphicsLayer { alpha = a }.clip(CircleShape).background(P.green))
        Spacer(Modifier.width(6.dp))
        T(if (synced.isEmpty()) "Menyinkronkan…" else "Live · $synced", 12, FontWeight.Medium, if (onDark) Color.White else P.mute, max = 1)
    }
}

/** Centered alert (sheet = false) or bottom sheet (sheet = true). */
@Composable
fun EDialog(onDismiss: () -> Unit, sheet: Boolean = false, locked: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    var vis by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    // locked = proses sedang berjalan, dialog tidak boleh ditutup
    val dismiss: () -> Unit = { if (!locked) scope.launch { vis = false; delay(200); onDismiss() } }
    Dialog(onDismissRequest = dismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        LaunchedEffect(Unit) { vis = true }
        val drag = remember { Animatable(0f) }
        val outer = remember { MutableInteractionSource() }
        val inner = remember { MutableInteractionSource() }
        Box(
            Modifier.fillMaxSize().clickable(interactionSource = outer, indication = null) { dismiss() }
                .imePadding().then(if (sheet) Modifier else Modifier.padding(horizontal = 40.dp)),
            contentAlignment = if (sheet) Alignment.BottomCenter else Alignment.Center
        ) {
            AnimatedVisibility(
                vis,
                enter = if (sheet) slideInVertically(tween(IOS_MS, easing = IosEase)) { it }
                    else fadeIn(tween(220, easing = IosEase)) + scaleIn(tween(300, easing = IosEase), initialScale = 1.08f),
                exit = if (sheet) slideOutVertically(tween(200, easing = IosEase)) { it } else fadeOut(tween(180))
            ) {
                if (sheet) Column(
                    Modifier.fillMaxWidth().graphicsLayer { translationY = drag.value }
                        .clickable(interactionSource = inner, indication = null) {}
                        .glass(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp), 16.dp, strong = true)
                        .navigationBarsPadding().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Geser gagang ke bawah untuk menutup, seperti sheet iOS
                    Box(Modifier.fillMaxWidth().height(24.dp).draggable(
                        rememberDraggableState { d -> scope.launch { drag.snapTo((drag.value + d).coerceAtLeast(0f)) } },
                        Orientation.Vertical,
                        onDragStopped = { v -> if (drag.value > 180f || v > 1200f) dismiss() else drag.animateTo(0f, spring(dampingRatio = 1f, stiffness = 400f)) }
                    ), contentAlignment = Alignment.Center) {
                        Box(Modifier.width(36.dp).height(5.dp).clip(CircleShape).background(P.mute.copy(.4f)))
                    }
                    content()
                }
                else Column(
                    Modifier.widthIn(max = 380.dp).fillMaxWidth().clickable(interactionSource = inner, indication = null) {}
                        .glass(RoundedCornerShape(rad(16)), 16.dp, strong = true).padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp), content = content
                )
            }
        }
    }
}

@Composable
fun PathText(p: String) {
    val mute = P.mute; val ink = P.ink
    val i = p.lastIndexOf('/')
    val s = buildAnnotatedString {
        if (i >= 0) withStyle(SpanStyle(color = mute)) { append(p.substring(0, i + 1)) }
        withStyle(SpanStyle(color = ink)) { append(p.substring(i + 1)) }
    }
    Text(s, fontSize = 13.sp, fontFamily = Mono, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

fun fmt(b: Long): String = when {
    b < 1024 -> "$b B"
    b < 1024 * 1024 -> "${b / 1024} KB"
    else -> String.format(Locale.US, "%.1f MB", b / 1048576.0)
}

fun openUrl(ctx: Context, url: String) = ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
const val TOKEN_URL = "https://github.com/settings/tokens/new?scopes=repo,workflow,delete_repo&description=Push"

// =====================================================================
//  Push models & helpers (logika tidak berubah)
// =====================================================================

class LogLine(val ok: Boolean, val text: String)
class Src(val path: String, val uri: Uri? = null, val bytes: ByteArray? = null, val root: String? = null, val size: Long = 0)

class PushVM {
    var items by mutableStateOf(listOf<Src>())
    var folder by mutableStateOf("")
    var msg by mutableStateOf("Update via Push")
    var branch by mutableStateOf("")
    var branchRepo by mutableStateOf("")
    var branches by mutableStateOf(listOf<String>())
    var autoZip by mutableStateOf(true)
    var runId by mutableStateOf(0L)
    var runRepo by mutableStateOf("")
    var strip by mutableStateOf(true)
    var sync by mutableStateOf(false)          // hapus file repo yang tidak ikut dipilih
    var skipped by mutableIntStateOf(0)        // file yang tidak terbaca; mode sinkron diblokir bila > 0
    var busy by mutableStateOf(false)
    var picking by mutableStateOf(false)
    var prog by mutableFloatStateOf(0f)
    var done by mutableIntStateOf(0)
    var note by mutableStateOf("")
    var resultUrl by mutableStateOf("")
    val log = mutableStateListOf<LogLine>()
    var runState by mutableIntStateOf(0)      // 0 tidak ada, 1 berjalan, 2 sukses, 3 gagal
    var runText by mutableStateOf("")
    var runUrl by mutableStateOf("")
    var watch: Job? = null
    var total by mutableIntStateOf(0)
    var summary by mutableStateOf("")
    var watching by mutableStateOf(false)
}

fun isJunk(n: String) = n == ".DS_Store" || n == "Thumbs.db" || n == "desktop.ini"

fun fileInfo(ctx: Context, uri: Uri): Pair<String, Long> {
    var name = "file"; var size = 0L
    ctx.contentResolver.query(uri, null, null, null, null)?.use {
        if (it.moveToFirst()) {
            val ni = it.getColumnIndex(OpenableColumns.DISPLAY_NAME); if (ni >= 0) it.getString(ni)?.let { n -> name = n }
            val si = it.getColumnIndex(OpenableColumns.SIZE); if (si >= 0 && !it.isNull(si)) size = it.getLong(si)
        }
    }
    return name to size
}

/** Mengembalikan jumlah file yang dilewati (terlalu besar). Folder .git dan file sampah sistem diabaikan. */
fun walk(d: DocumentFile, prefix: String, out: MutableList<Src>, root: String? = null): Int {
    var skipped = 0
    d.listFiles().forEach {
        val n = it.name ?: run { skipped++; return@forEach }
        if (it.isDirectory) { if (n != ".git") skipped += walk(it, "$prefix/$n", out, root) }
        else if (!isJunk(n)) { if (it.length() > MAX_FILE) skipped++ else out.add(Src("$prefix/$n", it.uri, root = root, size = it.length())) }
    }
    return skipped
}

/** Extracts a ZIP in memory, keeping its directory structure. Returns entries + count of skipped (unsafe/too big). */
/** Folder sumber (src, app, …) bukan pembungkus proyek, jadi jangan dibuang. */
val KEEP_DIRS = setOf("src", "app", ".github", "docs", "lib", "public", "assets", "res", "gradle", "scripts", "server", "client", "web", "test", "tests", "api")

/** Batas total isi file yang ditampung di memori, supaya tidak force close. */
val MAX_TOTAL: Long get() = minOf(150L * 1024 * 1024, Runtime.getRuntime().maxMemory() / 3)

fun extractZip(ctx: Context, uri: Uri, budget: Long = MAX_TOTAL): Pair<List<Src>, Int> {
    var used = 0L
    val raw = mutableListOf<Pair<String, ByteArray>>()
    var skipped = 0
    val ins = ctx.contentResolver.openInputStream(uri) ?: return emptyList<Src>() to 1
    ZipInputStream(ins.buffered()).use { z ->
        val buf = ByteArray(16 * 1024)
        while (true) {
            val ze = z.nextEntry ?: break
            if (ze.isDirectory) continue
            val name = ze.name.replace('\\', '/').trimStart('/')
            val segs = name.split('/')
            if (name.isEmpty() || segs[0] == "__MACOSX" || segs.last() == ".DS_Store" || segs.last() == "Thumbs.db") continue
            if (segs.any { it == ".git" }) continue
            if (segs.any { it == ".." }) { skipped++; continue }
            val bos = ByteArrayOutputStream(); var over = false
            while (true) {
                val n = z.read(buf); if (n < 0) break
                if (!over) { bos.write(buf, 0, n); if (bos.size() > MAX_FILE || used + bos.size() > budget) { over = true; bos.reset() } }
            }
            if (over) skipped++ else { used += bos.size(); raw.add(name to bos.toByteArray()) }
        }
    }
    val tops = raw.map { it.first.substringBefore('/') }.distinct()
    val root = if (raw.isNotEmpty() && tops.size == 1 && tops[0] !in KEEP_DIRS && raw.all { it.first.contains('/') }) tops[0] else null
    return raw.map { Src(it.first, bytes = it.second, root = root, size = it.second.size.toLong()) } to skipped
}

/** Rapikan folder tujuan: spasi, "\\", "//" dan "./" dibuang. */
fun cleanFolder(f: String) = f.replace('\\', '/').split('/').map { it.trim() }.filter { it.isNotEmpty() && it != "." }.joinToString("/")

fun effPath(e: Src, strip: Boolean, folder: String): String {
    var p = e.path
    if (strip && e.root != null && p.startsWith(e.root + "/")) p = p.removePrefix(e.root + "/")
    return listOf(cleanFolder(folder), p).filter { it.isNotEmpty() }.joinToString("/")
}

// =====================================================================
//  App shell
// =====================================================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun App() {
    val ctx = LocalContext.current
    remember { Cfg.load(ctx) }
    LaunchedEffect(Cfg.notifyUpd) { runCatching { UpdateNotifier.schedule(ctx, Cfg.notifyUpd) } }
    val sys = isSystemInDarkTheme()
    val dark = when (Cfg.mode) { 0 -> sys; 1 -> false; else -> true }
    val pal = buildPal(dark, Cfg.mode == 3, Cfg.accent, Cfg.style)
    val view = LocalView.current
    SideEffect {
        val w = (ctx as? Activity)?.window
        if (w != null) {
            w.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(pal.bg.toArgb()))
            val c = WindowCompat.getInsetsController(w, view)
            c.isAppearanceLightStatusBars = !dark
            c.isAppearanceLightNavigationBars = !dark
        }
    }
    val scheme = if (dark) darkColorScheme(primary = pal.accent, background = pal.bg, surface = pal.card)
    else lightColorScheme(primary = pal.accent, background = pal.bg, surface = pal.card)
    CompositionLocalProvider(
        LocalPal provides pal,
        LocalTextSelectionColors provides TextSelectionColors(pal.accent, pal.accent.copy(.25f))
    ) {
        MaterialTheme(colorScheme = scheme) {
            CompositionLocalProvider(LocalOverscrollConfiguration provides null) {
                Box(Modifier.fillMaxSize()) { Backdrop(); Root() }
            }
        }
    }
}



@Composable
fun Root() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("gp", 0) }
    var user by remember { mutableStateOf<JSONObject?>(null) }
    var loading by remember { mutableStateOf(Vault.has(prefs)) }
    var err by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var adding by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    fun login(t: String) {
        job?.cancel()
        job = scope.launch {
            loading = true; err = ""
            try {
                val token = t.trim()
                val me = withContext(Dispatchers.IO) { Api.me(token) }
                if (user != null && user?.s("login") != me.s("login")) Push.reset()
                Api.token = token
                Vault.save(prefs, token)
                val all = Vault.accounts(prefs) + (me.s("login") to token)
                Vault.putAccounts(prefs, all)
                Accounts.names = all.keys.sorted()
                if (Cfg.owner.isBlank()) { Cfg.owner = me.s("login"); prefs.edit().putString("uowner", Cfg.owner).apply() }
                user = me; adding = false
            } catch (c: kotlin.coroutines.cancellation.CancellationException) {
                throw c
            } catch (e: Exception) {
                err = e.message ?: "Gagal masuk"
                if (user != null && !adding) toast(ctx, err)
            }
            loading = false
        }
    }
    fun cancelAdd() { job?.cancel(); loading = false; err = ""; adding = false }
    // daftar akun dimuat sejak awal, supaya bisa dipilih walau token aktif sudah kedaluwarsa
    remember { Accounts.names = Vault.accounts(prefs).keys.sorted() }
    // token yang baru dikeluarkan tidak diisi otomatis lagi dari papan klip
    fun forget(token: String?) { if (token != null) prefs.edit().putInt("skip", token.hashCode()).apply() }
    LaunchedEffect(Unit) {
        val t = Vault.load(prefs)
        if (t != null) login(t) else { if (Vault.has(prefs)) Vault.clear(prefs); loading = false }
    }
    fun busy() = (loading || Push.vm.busy).also { if (it) toast(ctx, "Tunggu proses yang sedang berjalan selesai.") }
    Accounts.add = { if (!busy()) { err = ""; adding = true } }
    Accounts.switch = { name -> if (!busy()) Vault.accounts(prefs)[name]?.let { login(it) } }
    Accounts.remove = { name ->
        forget(Vault.accounts(prefs)[name])
        val all = Vault.accounts(prefs) - name
        Vault.putAccounts(prefs, all)
        Accounts.names = all.keys.sorted()
    }
    val welcomed = remember { prefs.getBoolean("w89", false) }
    var stage by remember { mutableIntStateOf(if (welcomed) 2 else 1) }   // 1 welcome, 2 app
    var booting by remember { mutableStateOf(true) }
    var reveal by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
    if (reveal) AnimatedContent(
        stage, Modifier.fillMaxSize(),
        transitionSpec = {
            (fadeIn(tween(340, easing = IosEase)) + scaleIn(tween(340, easing = IosEase), initialScale = 0.98f)) togetherWith
                fadeOut(tween(240, easing = IosEase))
        },
        label = "stage"
    ) { st ->
        when (st) {
            1 -> Welcome { prefs.edit().putBoolean("w89", true).apply(); stage = 2 }
            else -> AnimatedContent(
                user,
                transitionSpec = {
                    (fadeIn(tween(320, easing = IosEase)) + scaleIn(tween(320, easing = IosEase), initialScale = 0.98f)) togetherWith
                        fadeOut(tween(200, easing = IosEase))
                },
                label = "root"
            ) { u ->
                if (u == null) Login(loading, err, onRetry = if (err.isNotEmpty() && Vault.has(prefs)) ({ Vault.load(prefs)?.let { login(it) }; Unit }) else null) { login(it) }
                else Main(u) {
                    // Keluar hanya menghapus akun aktif; bila masih ada akun lain, langsung beralih.
                    if (!busy()) {
                        forget(Api.token)
                        val rest = Vault.accounts(prefs) - u.s("login")
                        Vault.putAccounts(prefs, rest); Accounts.names = rest.keys.sorted()
                        Push.reset(); Vault.clear(prefs); Api.token = ""; err = ""
                        val next = rest.values.firstOrNull()
                        user = null
                        if (next != null) login(next)
                    }
                }
            }
        }
    }
    AnimatedVisibility(
        adding,
        enter = slideInVertically(tween(IOS_MS, easing = IosEase)) { it / 6 } + fadeIn(tween(240, easing = IosEase)),
        exit = slideOutVertically(tween(240, easing = IosEase)) { it / 6 } + fadeOut(tween(200, easing = IosEase))
    ) {
        BackHandler { cancelAdd() }
        Box(Modifier.fillMaxSize().themedBg().pointerInput(Unit) { detectTapGestures { } }) {
            Login(loading, err, onCancel = { cancelAdd() }) { login(it) }
        }
    }
    if (booting) Splash(ready = !loading, onReveal = { reveal = true }, onDone = { booting = false })
    }
}

// =====================================================================
//  Login
// =====================================================================

@Composable
fun Feature(g: G, tint: Color, title: String, desc: String) =
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconTile(g, tint, 44.dp)
        Spacer(Modifier.width(14.dp))
        Column {
            T(title, 16, FontWeight.SemiBold)
            T(desc, 14, color = P.mute, lh = 19f)
        }
    }

// =====================================================================
//  Main shell
// =====================================================================

@Composable
fun Main(u: JSONObject, logout: () -> Unit) {
    val scope = rememberCoroutineScope()
    var me by remember { mutableStateOf(u) }
    var rev by remember { mutableIntStateOf(0) }
    var synced by remember { mutableStateOf("") }
    var tab by remember { mutableIntStateOf(0) }
    var repos by remember { mutableStateOf(listOf<JSONObject>()) }
    var sel by remember { mutableStateOf<JSONObject?>(null) }
    var browse by remember { mutableStateOf<JSONObject?>(null) }
    var delRepo by remember { mutableStateOf<JSONObject?>(null) }
    var loading by remember { mutableStateOf(false) }
    var createDlg by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }
    var screen by remember { mutableIntStateOf(0) }      // 0 tidak ada, 1 pengaturan, 2 tentang, 3 pembaruan
    var aboutBack by remember { mutableIntStateOf(0) }
    var updateBack by remember { mutableIntStateOf(0) }
    var newVer by remember { mutableStateOf<UpdateInfo?>(null) }
    val ctx = LocalContext.current
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val vm = Push.vm
    val clock = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }
    fun reload() {
        scope.launch {
            loading = true; err = ""
            try { repos = withContext(Dispatchers.IO) { Api.repos() }; synced = clock.format(Date()) }
            catch (e: Exception) { err = e.message ?: "Gagal memuat" }
            loading = false
        }
    }
    LaunchedEffect(Unit) { reload() }
    // Cek pembaruan diam-diam; bila ada rilis baru, tampilkan banner di Beranda dan Profil
    LaunchedEffect(Unit) {
        delay(2500)
        while (true) {
            if (Cfg.autoUpdate) {
                runCatching { withContext(Dispatchers.IO) { Updater.check(ctx, updateSource(Cfg.updateRepo, u.s("login"))) } }
                    .onSuccess { found -> newVer = found; if (found != null && Cfg.notifyUpd) UpdateNotifier.notifyOnce(ctx, found) }
            }
            delay(10 * 60_000L)   // cek lagi tiap 10 menit selama aplikasi hidup
        }
    }
    // Sinkron live: profil (termasuk foto) tiap 20 dtk, daftar repo tiap 40 dtk
    LaunchedEffect(Unit) {
        var n = 0
        while (true) {
            delay(20_000); n++
            if (!Cfg.autoSync) continue
            if ((ctx as? ComponentActivity)?.lifecycle?.currentState?.isAtLeast(Lifecycle.State.STARTED) == false) continue
            runCatching { withContext(Dispatchers.IO) { Api.me() } }.onSuccess { me = it; if (n % 30 == 0) rev++ }
            if (n % 2 == 0) runCatching { withContext(Dispatchers.IO) { Api.repos() } }
                .onSuccess { repos = it; synced = clock.format(Date()) }
        }
    }

    LaunchedEffect(Unit) {
        val sp = ctx.getSharedPreferences("gp", 0)
        sp.edit().putString("login", u.s("login")).apply()
        Api.myLogin = u.s("login")
        // Minta izin notifikasi sekali saja (Android 13+)
        if (Build.VERSION.SDK_INT >= 33 && Cfg.notifyUpd && !sp.getBoolean("askn", false) &&
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            sp.edit().putBoolean("askn", true).apply()
            notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // Notifikasi diketuk -> langsung buka layar pembaruan
    // File dari menu Bagikan -> buka tab Push
    LaunchedEffect(Incoming.uris) { if (Incoming.uris.isNotEmpty()) { tab = 2; screen = 0; browse = null } }
    LaunchedEffect(Cfg.openUpdate) { if (Cfg.openUpdate) { updateBack = 0; screen = 3; Cfg.openUpdate = false } }

    if (createDlg) CreateRepoDialog({ createDlg = false }, { tab = 1; reload() })

    delRepo?.let { r ->
        DeleteRepoDialog(r, onDismiss = { delRepo = null }) {
            val full = r.s("full_name")
            repos = repos.filterNot { it.s("full_name") == full }
            if (sel?.s("full_name") == full) sel = null
            delRepo = null
        }
    }

    val holder = rememberSaveableStateHolder()
    Box(Modifier.fillMaxSize()) {
        Backdrop()
        AnimatedContent(browse, transitionSpec = { iosNav(targetState != null, if (targetState != null) 1f else 0f) }, label = "browse") { b ->
            if (b != null) Box(Modifier.fillMaxSize().themedBg()) { RepoDetail(b, "Kembali") { browse = null } }
            else Box(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxSize()) {
                    AnimatedContent(
                        tab, Modifier.fillMaxSize().nestedScroll(NavScroll),
                        transitionSpec = { tabNav(targetState > initialState) },
                        label = "tab"
                    ) { t ->
                    holder.SaveableStateProvider(t) {
                        when (t) {
                            0 -> HomeTab(me, rev, repos, loading, err, synced, ::reload,
                                onBrowse = { browse = it }, onPush = { if (it != null) sel = it; tab = 2 },
                                onCreate = { createDlg = true }, onRepos = { tab = 1 },
                                upd = newVer, onUpdate = { updateBack = 0; screen = 3 },
                                onSettings = { screen = 1 }, onAbout = { aboutBack = 0; screen = 2 })
                            1 -> ReposTab(repos, loading, err, ::reload, onBrowse = { browse = it },
                                onPush = { sel = it; tab = 2 }, onDelete = { delRepo = it }, onCreate = { createDlg = true })
                            2 -> PushTab(repos, sel, { sel = it }, vm, scope)
                            else -> ProfileTab(me, rev, repos.size, synced, logout,
                                onSettings = { screen = 1 }, onAbout = { aboutBack = 0; screen = 2 },
                                upd = newVer, onUpdate = { updateBack = 0; screen = 3 })
                        }
                    }
                    }
                }
                Box(Modifier.align(Alignment.BottomCenter)) { TabBar(tab) { tab = it } }
            }
        }
        BackHandler(enabled = screen == 0 && browse == null && tab != 0) { tab = 0 }
        AnimatedContent(
            screen, Modifier.fillMaxSize(),
            transitionSpec = {
                fun depth(x: Int) = if (x == 0) 0 else if (x == 1) 1 else 2
                iosNav(depth(targetState) > depth(initialState), depth(targetState).toFloat())
            },
            label = "overlay"
        ) { sc ->
            if (sc == 0) Box(Modifier.fillMaxSize())
            else Box(Modifier.fillMaxSize().themedBg().pointerInput(Unit) { detectTapGestures { } }) {
                when (sc) {
                    1 -> SettingsScreen(
                        login = me.s("login"),
                        close = { screen = 0 },
                        onAbout = { aboutBack = 1; screen = 2 },
                        onUpdate = { updateBack = 1; screen = 3 }
                    )
                    2 -> AboutScreen(close = { screen = aboutBack })
                    else -> UpdateScreen(login = me.s("login"), close = { screen = updateBack })
                }
            }
        }
    }
}

// =====================================================================
//  Dashboard (Repositori)
// =====================================================================

/** "2 jam lalu" dari waktu ISO GitHub; kosong bila tidak terbaca. */
fun ago(iso: String): String = runCatching {
    val m = (System.currentTimeMillis() - java.time.Instant.parse(iso).toEpochMilli()) / 60_000
    when {
        m < 1 -> "baru saja"
        m < 60 -> "$m menit lalu"
        m < 1440 -> "${m / 60} jam lalu"
        m < 43_200 -> "${m / 1440} hari lalu"
        m < 525_600 -> "${m / 43_200} bulan lalu"
        else -> "${m / 525_600} tahun lalu"
    }
}.getOrDefault("")

@Composable
fun VisCard(g: G, title: String, sub: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (on) P.accent.copy(.14f) else P.fill, tween(220), label = "vb")
    val bd by animateColorAsState(if (on) P.accent else Color.Transparent, tween(220), label = "vd")
    val sh = RoundedCornerShape(rad(18))
    Column(modifier.pressable(scale = .97f, onClick = onClick).clip(sh).background(bg).border(1.5.dp, bd, sh).padding(14.dp)) {
        Glyph(g, if (on) P.accent else P.mute, 24.dp, filled = on)
        Spacer(Modifier.height(8.dp))
        T(title, 16, FontWeight.Bold, max = 1)
        T(sub, 12, color = P.mute, lh = 16f)
    }
}

@Composable
fun CreateRepoDialog(close: () -> Unit, done: () -> Unit) {
    var n by remember { mutableStateOf("") }; var d by remember { mutableStateOf("") }
    var p by remember { mutableStateOf(false) }; var err by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val nm = n.trim()
    val valid = nm.isNotEmpty() && Regex("^[A-Za-z0-9._-]+$").matches(nm)
    val scope = rememberCoroutineScope()
    fun go() {
        if (!valid || busy) return
        scope.launch {
            busy = true; err = ""
            try { withContext(Dispatchers.IO) { Api.createRepo(nm, d.trim(), p) }; done(); close() }
            catch (e: Exception) { err = e.message ?: "Gagal"; busy = false }
        }
    }
    EDialog(close, sheet = true, locked = busy) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(rad(12))).background(P.accent),
                contentAlignment = Alignment.Center
            ) { Glyph(G.Folder, Color.White, 28.dp, filled = true) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                T("Repository Baru", 22, FontWeight.Bold, ls = -0.3f, max = 1)
                T("Tempat baru untuk kodemu", 14, color = P.mute, max = 1)
            }
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(P.fill).pressable(scale = .9f) { if (!busy) close() },
                contentAlignment = Alignment.Center
            ) { Glyph(G.Plus, P.mute, 16.dp, modifier = Modifier.graphicsLayer { rotationZ = 45f }) }
        }
        Column {
            EField(n, { n = it }, "Nama repository", "nama-repo", mono = true)
            AnimatedVisibility(nm.isNotEmpty()) {
                T(
                    if (valid) "Format nama valid" else "Hanya huruf, angka, titik, minus, dan garis bawah",
                    12, color = if (valid) P.green else P.danger, modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                )
            }
        }
        EField(d, { d = it }, "Deskripsi (opsional)", "Apa isi repo ini?")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            VisCard(G.Globe, "Publik", "Semua orang bisa melihat", !p, Modifier.weight(1f)) { p = false }
            VisCard(G.Lock, "Privat", "Hanya kamu yang bisa melihat", p, Modifier.weight(1f)) { p = true }
        }
        AnimatedVisibility(err.isNotEmpty()) { T(err, 13, color = P.danger, modifier = Modifier.padding(horizontal = 4.dp)) }
        GradientButton(if (busy) "Membuat…" else "Buat Repository", enabled = valid && !busy, glyph = G.Plus) { go() }
    }
}

@Composable
fun DeleteRepoDialog(repo: JSONObject, onDismiss: () -> Unit, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val name = repo.s("name"); val full = repo.s("full_name")
    var typed by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }
    EDialog(onDismiss, locked = busy) {
        T("Hapus $name?", 20, FontWeight.Bold, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        T("$full beserta seluruh file, issue, dan riwayat commit akan dihapus permanen. Tindakan ini tidak bisa dibatalkan.",
            14, color = P.mute, lh = 20f, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        EField(typed, { typed = it }, "Ketik \"$name\" untuk konfirmasi", name, mono = true)
        AnimatedVisibility(err.isNotEmpty(), enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                T(err, 13, color = P.danger)
                if (err.startsWith("403") || err.startsWith("404")) {
                    T("Token kemungkinan belum punya scope delete_repo.", 13, color = P.mute)
                    ELink("Buat token baru ↗") { openUrl(ctx, TOKEN_URL) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            EButton("Batal", Modifier.weight(1f), BK.Tinted, enabled = !busy) { onDismiss() }
            EButton(if (busy) "Menghapus…" else "Hapus", Modifier.weight(1f), BK.Danger, enabled = typed == name && !busy) {
                scope.launch {
                    busy = true; err = ""
                    try { withContext(Dispatchers.IO) { Api.deleteRepo(full) }; onDone() }
                    catch (e: Exception) { err = e.message ?: "Gagal"; busy = false }
                }
            }
        }
    }
}

// =====================================================================
//  Push (with ZIP auto-extract)
// =====================================================================

@Composable
fun PushTab(repos: List<JSONObject>, sel: JSONObject?, onSel: (JSONObject) -> Unit, vm: PushVM, scope: CoroutineScope) {
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showAll by remember { mutableStateOf(false) }
    val full = sel?.s("full_name")
    val defBranch = sel?.s("default_branch")?.ifEmpty { "main" } ?: "main"

    LaunchedEffect(full) {
        if (sel != null && full != null) {
            if (vm.branchRepo != full) { vm.branchRepo = full; vm.branch = defBranch; vm.branches = listOf(defBranch) }
            // belum termuat (gagal / terpotong pindah tab): coba lagi
            if (vm.branches.size <= 1) runCatching { withContext(Dispatchers.IO) { Api.branches(full) } }
                .onSuccess { if (it.isNotEmpty()) vm.branches = it }
        }
    }

    fun addAll(add: List<Src>, skipped: Int, zips: Int) {
        vm.skipped += skipped
        val merged = LinkedHashMap<String, Src>()
        val old: List<Src> = vm.items
        val all: List<Src> = old + add
        all.forEach { x: Src -> merged[(x.root ?: "") + "|" + x.path] = x }   // pilihan terbaru menang
        val replaced = all.size - merged.size
        vm.items = merged.values.toList()
        if (add.isNotEmpty() && !vm.busy) {
            vm.prog = 0f; vm.done = 0; vm.resultUrl = ""; vm.log.clear()
            if (!vm.watching) vm.runState = 0
        }
        vm.note = buildString {
            if (zips > 0) append("$zips ZIP diekstrak. ")
            if (replaced > 0) append("$replaced file bernama sama diganti dengan yang terbaru. ")
            if (skipped > 0) append("$skipped file dilewati (tidak aman, > ${fmt(MAX_FILE)}, atau total terlalu besar).")
        }.trim()
    }

    /** readNow = true untuk file dari menu Bagikan: isi dibaca sekarang karena izin baca uri-nya sementara. */
    fun ingest(us: List<Uri>, readNow: Boolean) {
        if (us.isEmpty()) return
        scope.launch {
            vm.picking = true
            val auto = vm.autoZip
            val res = withContext(Dispatchers.IO) {
                val out = mutableListOf<Src>(); var sk = 0; var zips = 0
                var held = vm.items.sumOf { it.bytes?.size?.toLong() ?: 0L }
                us.forEach { u ->
                    if (!readNow) runCatching { ctx.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                    val (n, sz) = runCatching { fileInfo(ctx, u) }.getOrElse { sk++; return@forEach }
                    if (isJunk(n)) return@forEach
                    if (auto && n.endsWith(".zip", true)) {
                        try { val r = extractZip(ctx, u, (MAX_TOTAL - held).coerceAtLeast(0L)); out += r.first; held += r.first.sumOf { it.size }; sk += r.second; zips++ }
                        catch (e: Exception) { sk++ } catch (e: OutOfMemoryError) { sk++ }
                    } else if (sz > MAX_FILE) { sk++ }
                    else if (readNow) {
                        try {
                            val b = ctx.contentResolver.openInputStream(u)!!.use { it.readBytes() }
                            if (b.size > MAX_FILE || held + b.size > MAX_TOTAL) sk++ else { held += b.size; out += Src(n, bytes = b, size = b.size.toLong()) }
                        } catch (e: Exception) { sk++ } catch (e: OutOfMemoryError) { sk++ }
                    } else { out += Src(n, u, size = sz) }
                }
                Triple(out, sk, zips)
            }
            addAll(res.first, res.second, res.third)
            vm.picking = false
        }
    }
    val pickFiles = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { us -> ingest(us, false) }
    LaunchedEffect(Incoming.uris) {
        val us = Incoming.uris
        if (us.isNotEmpty()) { Incoming.uris = emptyList(); ingest(us, true) }
    }
    val pickDir = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { u ->
        if (u != null) scope.launch {
            vm.picking = true
            runCatching { ctx.contentResolver.takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            var sk = 0
            val out = withContext(Dispatchers.IO) {
                val l = mutableListOf<Src>()
                runCatching {
                    DocumentFile.fromTreeUri(ctx, u)?.let { r ->
                        val top = r.name ?: "folder"
                        sk = walk(r, top, l, top.takeIf { it !in KEEP_DIRS })
                    }
                }.onFailure { sk++ }   // folder tidak terbaca: jangan force close
                l
            }
            addAll(out, sk, 0)
            vm.picking = false
        }
    }

    var preview by remember { mutableStateOf(false) }

    fun start(delete: List<String> = emptyList()) {
        if (vm.busy || full == null || vm.items.isEmpty() || sel == null) return
        // Push berjalan di Push (proses-wide) + foreground service, jadi tetap lanjut walau aplikasi ditutup
        Push.start(ctx, full, vm.branch.ifEmpty { defBranch }, delete) { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
    }

    val total = vm.items.sumOf { it.size }
    val ready = full != null && vm.items.isNotEmpty() && !vm.busy && !vm.picking
    if (preview && full != null) PreviewDialog(full, vm.branch.ifEmpty { defBranch }, vm, onDismiss = { preview = false }) { del ->
        preview = false; start(del)
    }
    val logScroll = rememberScrollState()
    LaunchedEffect(vm.log.size) { logScroll.animateScrollTo(logScroll.maxValue) }

    val scroll = rememberScrollState()
    val thr = with(LocalDensity.current) { 36.dp.toPx() }
    val collapsed by remember { derivedStateOf { scroll.value > thr } }
    val top = statusTop()
    val chev: @Composable () -> Unit = { Glyph(G.Next, P.mute.copy(.6f), 14.dp) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().rubberBand().verticalScroll(scroll).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Spacer(Modifier.height(top - 22.dp))
            LargeTitle("Push", "Tiga langkah sampai jadi satu commit")

            PushStep(1, "Pilih file", vm.items.isNotEmpty(), Modifier.reveal(1)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SourceTile(G.Doc, "File / ZIP", "Bisa pilih banyak", Modifier.weight(1f)) { if (!vm.busy) pickFiles.launch(arrayOf("*/*")) }
                    SourceTile(G.Folder, "Folder", "Seluruh isinya", Modifier.weight(1f)) { if (!vm.busy) pickDir.launch(null) }
                }
            Group(footer = vm.note.ifEmpty { null }) {
                if (vm.items.isEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Glyph(G.Doc, P.mute.copy(.45f), 36.dp)
                        Spacer(Modifier.height(8.dp))
                        T("Belum ada file dipilih", 15, color = P.mute)
                    }
                } else {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        T("${vm.items.size}", 34, FontWeight.Bold, ls = -0.5f, max = 1)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            T("file siap dikirim", 15, FontWeight.Medium, max = 1)
                            if (total > 0) T(fmt(total), 13, color = P.mute, max = 1)
                        }
                        ELink("Kosongkan", P.danger) { vm.items = emptyList(); vm.note = ""; vm.skipped = 0; showAll = false }
                    }
                    Sep()
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        vm.items.take(if (showAll) 200 else 8).forEach { PathText(effPath(it, vm.strip, vm.folder)) }
                        if (vm.items.size > 8) ELink(if (showAll) "Ringkas" else "Tampilkan lebih banyak") { showAll = !showAll }
                        if (showAll && vm.items.size > 200) T("… +${vm.items.size - 200} lainnya", 13, color = P.mute, family = Mono)
                    }
                }
                AnimatedVisibility(vm.picking) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Loader(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape))
                        T("Membaca & mengekstrak…", 13, color = P.mute)
                    }
                }
            }

                Group {
                ToggleRow("Ekstrak ZIP otomatis", "ZIP dibuka, isinya dikirim sesuai struktur", vm.autoZip) { vm.autoZip = it }
                AnimatedVisibility(vm.items.any { it.root != null }, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Column {
                        Sep()
                        ToggleRow("Buang folder induk", "Isi ZIP / folder langsung ke tujuan, tanpa folder pembungkus", vm.strip) { vm.strip = it }
                    }
                }
                }
            }

            PushStep(2, "Tentukan tujuan", full != null, Modifier.reveal(2)) {
            Group(footer = "Folder kosong berarti langsung ke root repository.") {
                Selector("Repository", full ?: "Pilih", repos.map { it.s("full_name") }) { n ->
                    repos.firstOrNull { it.s("full_name") == n }?.let(onSel)
                }
                if (sel != null) { Sep(); Selector("Branch", vm.branch.ifEmpty { defBranch }, vm.branches) { vm.branch = it } }
                Sep()
                FieldRow("Folder", vm.folder, { vm.folder = it }, "root", mono = true)
                Sep()
                FieldRow("Pesan", vm.msg, { vm.msg = it }, "Update via Push")
                Sep()
                ToggleRow("Mode sinkron", "Hapus file di folder tujuan yang tidak ada di pilihanmu", vm.sync) { vm.sync = it }
            }

            }

            PushStep(3, "Kirim", vm.resultUrl.isNotEmpty() && !vm.busy, Modifier.reveal(3), last = true) {
                                val finished = vm.resultUrl.isNotEmpty() && !vm.busy
                AnimatedVisibility(vm.busy || finished, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    PushFlight(vm.busy, finished, vm.prog)
                }
                EButton(
                    if (vm.busy) "Mengirim ${vm.done}/${vm.items.size}…"
                    else if (full == null) "Pilih repository dulu"
                    else if (vm.items.isEmpty()) "Pilih file dulu"
                    else if (vm.sync) "Pratinjau & push"
                    else "Push ${vm.items.size} file",
                    modifier = Modifier.fillMaxWidth().then(Modifier.clip(RoundedCornerShape(rad(12))).shimmer(ready)),
                    enabled = ready
                ) { if (vm.sync) preview = true else start() }
                if (!vm.sync) EButton("Pratinjau perubahan", kind = BK.Tinted, enabled = ready) { preview = true }
                AnimatedVisibility(vm.log.isNotEmpty(), enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Group(header = "Laporan") {
                        Column(
                            Modifier.fillMaxWidth().heightIn(max = 240.dp).verticalScroll(logScroll).padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            vm.log.forEach { l ->
                                Row {
                                    T(if (l.ok) "✓" else "✕", 13, FontWeight.Bold, if (l.ok) P.green else P.danger, modifier = Modifier.width(18.dp))
                                    T(l.text, 12, color = if (l.ok) P.ink else P.danger, family = Mono, lh = 17f, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                AnimatedVisibility(vm.runState != 0, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Group(header = "GitHub Actions") {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            T(when (vm.runState) { 2 -> "✓"; 3 -> "✕"; else -> "●" }, 15, FontWeight.Bold,
                                when (vm.runState) { 2 -> P.green; 3 -> P.danger; else -> P.orange }, modifier = Modifier.width(22.dp))
                            T(vm.runText, 14, FontWeight.Medium, modifier = Modifier.weight(1f))
                            if (vm.runUrl.isNotEmpty()) ELink("Buka ↗") { openUrl(ctx, vm.runUrl) }
                        }
                        if ((vm.runState == 2 || vm.runState == 3) && vm.runId > 0L) RunActions(vm.runRepo, vm.runId, vm.runState == 2)
                    }
                }
                if (vm.resultUrl.isNotEmpty() && !vm.busy) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ELink("Lihat di GitHub ↗") { openUrl(ctx, vm.resultUrl) }
                }
                        }
            Spacer(Modifier.height(120.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.ime))
        }
        TopBar("Push", collapsed, Modifier.align(Alignment.TopCenter))
    }
}

// =====================================================================
//  Profile
// =====================================================================

@Composable
fun Stat(n: Int, label: String, modifier: Modifier = Modifier) =
    Column(modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        var mulai by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { mulai = true }
        val angka by animateFloatAsState(if (mulai) n.toFloat() else 0f, tween(900), label = "angka")
        T("${angka.toInt()}", 22, FontWeight.Bold, ls = -0.3f, max = 1)
        T(label, 12, color = P.mute, max = 1)
    }

@Composable
fun ProfileTab(u: JSONObject, rev: Int, total: Int, synced: String, logout: () -> Unit, onSettings: () -> Unit, onAbout: () -> Unit, upd: UpdateInfo?, onUpdate: () -> Unit) {
    val ctx = LocalContext.current
    val shown = u.s("name").ifEmpty { u.s("login") }
    val scroll = rememberScrollState()
    val thr = with(LocalDensity.current) { 36.dp.toPx() }
    val collapsed by remember { derivedStateOf { scroll.value > thr } }
    val top = statusTop()
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().rubberBand().verticalScroll(scroll).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(top - 20.dp))
            LargeTitle("Profil")
            Column(Modifier.fillMaxWidth().reveal(1).glass(RoundedCornerShape(rad(20))).padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SpinRing(72.dp) {
                        Avatar(u.s("avatar_url"), rev, shown, 60.dp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        T(shown, 21, FontWeight.ExtraBold, ls = -0.3f, max = 1)
                        T("@${u.s("login")}", 14, color = P.mute, max = 1)
                    }
                }
                if (u.s("bio").isNotEmpty()) T(u.s("bio"), 14, color = P.mute, lh = 20f, modifier = Modifier.padding(top = 12.dp))
                Spacer(Modifier.height(10.dp))
                Sep(0.dp)
                Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Stat(total, "repo", Modifier.weight(1f))
                    Stat(u.optInt("followers"), "pengikut", Modifier.weight(1f))
                    Stat(u.optInt("following"), "mengikuti", Modifier.weight(1f))
                }
            }
            AccountsGroup(u.s("login"))
            Group(modifier = Modifier.reveal(3)) {
                ListRow(
                    "Pembaruan aplikasi",
                    sub = if (upd != null) "Build ${upd.code} tersedia" else "Versi $APP_VER (terbaru)",
                    leading = { IconTile(G.Up, if (upd != null) P.orange else P.green) },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (upd != null) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(P.orange))
                                Spacer(Modifier.width(8.dp))
                            }
                            Glyph(G.Next, P.mute.copy(.6f), 14.dp)
                        }
                    },
                    onClick = onUpdate
                )
            }
            Group(modifier = Modifier.reveal(4)) {
                ListRow(
                    "Pengaturan", leading = { IconTile(G.Gear, P.indigo) },
                    trailing = { Glyph(G.Next, P.mute.copy(.6f), 14.dp) }, onClick = onSettings
                )
                Sep(58.dp)
                ListRow(
                    "Tentang Aplikasi", leading = { IconTile(G.Info, P.orange) },
                    trailing = { Glyph(G.Next, P.mute.copy(.6f), 14.dp) }, onClick = onAbout
                )
            }
            Group(footer = "Push $APP_VER · Token tersimpan terenkripsi di perangkat ini.", modifier = Modifier) {
                Box(Modifier.fillMaxWidth().pressable(hl = true) { logout() }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    T("Keluar", 17, FontWeight.Medium, P.danger)
                }
            }
            Spacer(Modifier.height(120.dp))
        }
        TopBar("Profil", collapsed, Modifier.align(Alignment.TopCenter))
    }
}

fun toast(ctx: Context, m: String) = android.widget.Toast.makeText(ctx.applicationContext, m, android.widget.Toast.LENGTH_SHORT).show()
