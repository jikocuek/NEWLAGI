@file:OptIn(ExperimentalTextApi::class)

package com.gitpush.app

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
    val fill: Color, val bar: Color, val dark: Boolean
)

// Liquid Glass: permukaan translusen di atas latar berwarna, tepi spekular, kontras tinggi untuk teks.
val LightPal = Pal(
    bg = Color(0xFFF1F2F4), card = Color(0xFFFFFFFF), ink = Color(0xFF0B0B12), mute = Color(0xFF6B6F7B),
    rule = Color(0x1F3C3C43), accent = Color(0xFF3558D4), danger = Color(0xFFFF3B30), green = Color(0xFF34C759),
    orange = Color(0xFFFF9500), indigo = Color(0xFF5856D6), fill = Color(0x1F767680), bar = Color(0xEBF1F2F4), dark = false
)
val DarkPal = Pal(
    bg = Color(0xFF15181E), card = Color(0xFF1E222B), ink = Color(0xFFFFFFFF), mute = Color(0xFF9EA0AD),
    rule = Color(0x29FFFFFF), accent = Color(0xFF6C8CFF), danger = Color(0xFFFF453A), green = Color(0xFF30D158),
    orange = Color(0xFFFF9F0A), indigo = Color(0xFF5E5CE6), fill = Color(0x33767680), bar = Color(0xEB1E222B), dark = true
)
val LocalPal = staticCompositionLocalOf { LightPal }
val P: Pal @Composable @ReadOnlyComposable get() = LocalPal.current

/**
 * Permukaan "Liquid Glass". Semua gradien & outline dihitung SEKALI per ukuran (drawWithCache),
 * jadi scroll dan animasi tidak membuat objek baru tiap frame. Bayangan hanya bila diminta.
 */
@Composable
fun Modifier.glass(shape: Shape, elevation: Dp = 0.dp, strong: Boolean = false): Modifier {
    val fill = if (strong) P.bar else P.card
    return this.clip(shape).background(fill).border(1.dp, P.rule, shape)
}

/** Latar polos: konten yang jadi pusat perhatian. */
@Composable
fun Backdrop(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(P.bg))
}

val Jk = FontFamily(
    listOf(400, 500, 600, 700, 800).map { w ->
        Font(R.font.plus_jakarta_sans, FontWeight(w), FontStyle.Normal, variationSettings = FontVariation.Settings(FontWeight(w), FontStyle.Normal))
    }
)
val Mono = FontFamily.Monospace

private const val MAX_FILE = 40L * 1024 * 1024
private val Ease = FastOutSlowInEasing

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
    family: FontFamily = Jk, ls: Float = 0f, lh: Float = 0f,
    max: Int = Int.MAX_VALUE, align: TextAlign? = null, modifier: Modifier = Modifier
) = Text(
    text, modifier, color = color, fontSize = size.sp, fontWeight = weight, fontFamily = family,
    letterSpacing = ls.sp, lineHeight = if (lh > 0f) lh.sp else TextUnit.Unspecified,
    textAlign = align, maxLines = max, overflow = TextOverflow.Ellipsis
)

/** Staggered fade + gentle rise on first composition. */
@Composable
fun Modifier.reveal(i: Int = 0): Modifier {
    if (!Cfg.anim) return this
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (i < 8) delay(i * 60L); shown = true }
    val a by animateFloatAsState(if (shown) 1f else 0f, tween(450, easing = Ease), label = "reveal")
    return this.graphicsLayer {
        alpha = a; translationY = (1f - a) * 28.dp.toPx()
        rotationX = (1f - a) * -22f; cameraDistance = 14f * density
        scaleX = .94f + .06f * a; scaleY = .94f + .06f * a
    }
}

/** Tap target: springy scale (buttons) or iOS gray highlight (list rows, hl = true). Semua state dibaca di fase draw/layer. */
@Composable
fun Modifier.pressable(enabled: Boolean = true, scale: Float = .97f, hl: Boolean = false, onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s = animateFloatAsState(if (pressed && !hl) scale else 1f, spring(dampingRatio = .72f, stiffness = 700f), label = "press")
    val ink = P.ink
    val hc = animateFloatAsState(if (pressed && hl) 1f else 0f, tween(140), label = "hl")
    return this.graphicsLayer { scaleX = s.value; scaleY = s.value }
        .drawBehind { if (hc.value > 0f) drawRect(ink.copy(.08f * hc.value)) }
        .clickable(interactionSource = src, indication = null, enabled = enabled, onClick = onClick)
}

// ---------- Glyphs (SF-Symbols-like, drawn with Canvas) ----------

enum class G { Folder, Doc, Lock, Globe, Star, Up, Person, Trash, Search, Next, Check, Plus, Bolt, Gear, Info }

@Composable
fun Glyph(g: G, color: Color, sz: Dp = 22.dp, filled: Boolean = false, modifier: Modifier = Modifier) {
    Canvas(modifier.size(sz)) {
        val s = this.size.minDimension
        val sw = maxOf(s * .09f, 1.6.dp.toPx())
        val st = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun poly(vararg p: Pair<Float, Float>): Path = Path().apply {
            p.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * s, y * s) else lineTo(x * s, y * s) }
            close()
        }
        fun shape(p: Path) { drawPath(p, color, style = st); if (filled) drawPath(p, color) }
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, Offset(x1 * s, y1 * s), Offset(x2 * s, y2 * s), sw, StrokeCap.Round)
        when (g) {
            G.Folder -> shape(poly(.1f to .2f, .38f to .2f, .48f to .32f, .9f to .32f, .9f to .8f, .1f to .8f))
            G.Doc -> {
                shape(poly(.24f to .1f, .58f to .1f, .8f to .32f, .8f to .9f, .24f to .9f))
                if (!filled) { line(.38f, .56f, .66f, .56f); line(.38f, .72f, .66f, .72f) }
            }
            G.Lock -> {
                drawRoundRect(color, Offset(s * .2f, s * .44f), Size(s * .6f, s * .44f), CornerRadius(s * .1f), style = if (filled) Fill else st)
                drawArc(color, 180f, 180f, false, Offset(s * .3f, s * .16f), Size(s * .4f, s * .56f), style = st)
            }
            G.Globe -> {
                drawCircle(color, s * .38f, Offset(s * .5f, s * .5f), style = st)
                drawOval(color, Offset(s * .34f, s * .12f), Size(s * .32f, s * .76f), style = st)
                line(.12f, .5f, .88f, .5f)
            }
            G.Star -> {
                val p = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) .44f else .19f
                    val a = -PI / 2 + i * PI / 5
                    val x = (.5f + r * cos(a).toFloat()) * s
                    val y = (.53f + r * sin(a).toFloat()) * s
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close(); shape(p)
            }
            G.Up -> { line(.5f, .84f, .5f, .18f); line(.24f, .42f, .5f, .16f); line(.76f, .42f, .5f, .16f) }
            G.Person -> {
                drawCircle(color, s * .18f, Offset(s * .5f, s * .32f), style = if (filled) Fill else st)
                drawArc(color, 180f, 180f, filled, Offset(s * .18f, s * .6f), Size(s * .64f, s * .64f), style = if (filled) Fill else st)
            }
            G.Trash -> {
                line(.2f, .28f, .8f, .28f); line(.4f, .28f, .4f, .16f); line(.4f, .16f, .6f, .16f); line(.6f, .16f, .6f, .28f)
                shape(poly(.28f to .36f, .72f to .36f, .67f to .88f, .33f to .88f))
            }
            G.Search -> {
                drawCircle(color, s * .27f, Offset(s * .44f, s * .44f), style = st)
                line(.65f, .65f, .86f, .86f)
            }
            G.Next -> { line(.36f, .16f, .64f, .5f); line(.64f, .5f, .36f, .84f) }
            G.Check -> { line(.18f, .52f, .42f, .76f); line(.42f, .76f, .84f, .26f) }
            G.Plus -> { line(.5f, .16f, .5f, .84f); line(.16f, .5f, .84f, .5f) }
            G.Bolt -> shape(poly(.58f to .08f, .24f to .54f, .48f to .54f, .4f to .92f, .76f to .44f, .52f to .44f))
            G.Gear -> {
                drawCircle(color, s * .15f, Offset(s * .5f, s * .5f), style = st)
                drawCircle(color, s * .30f, Offset(s * .5f, s * .5f), style = st)
                for (i in 0 until 8) {
                    val a = i * PI / 4
                    val c = cos(a).toFloat(); val d = sin(a).toFloat()
                    drawLine(color, Offset((.5f + .30f * c) * s, (.5f + .30f * d) * s),
                        Offset((.5f + .43f * c) * s, (.5f + .43f * d) * s), sw * 1.25f, StrokeCap.Round)
                }
            }
            G.Info -> {
                drawCircle(color, s * .40f, Offset(s * .5f, s * .5f), style = st)
                line(.5f, .46f, .5f, .72f)
                drawCircle(color, sw * .75f, Offset(s * .5f, s * .31f))
            }
        }
        Unit
    }
}

/** Settings-style rounded square with a white glyph. */
@Composable
fun IconTile(g: G, bg: Color, sz: Dp = 30.dp, filled: Boolean = true) {
    Box(Modifier.size(sz).clip(RoundedCornerShape((sz.value * .30f).dp)).background(bg)
        .background(Brush.verticalGradient(listOf(Color.White.copy(.38f), Color.Transparent)))
        .border(0.7.dp, Color.White.copy(.45f), RoundedCornerShape((sz.value * .30f).dp)), contentAlignment = Alignment.Center) {
        Glyph(g, Color.White, sz * .6f, filled)
    }
}

@Composable
fun AppIcon(sz: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(sz).clip(RoundedCornerShape(sz * .26f))) {
        drawRect(Brush.linearGradient(listOf(Color(0xFF263057), Color(0xFF0A0E1C)), Offset.Zero, Offset(size.width, size.height)))
        drawCircle(
            Brush.radialGradient(listOf(Color(0x666C8CFF), Color.Transparent), center, size.width * .58f),
            size.width * .58f, center
        )
        // Koordinat sama dengan ic_fg.xml; yang tampil bagian tengah 72 dari 108
        val k = size.width / 72f
        drawIsoStack(k, -18f * k, -18f * k)
    }
}

// ---------- Navigation chrome ----------

@Composable
fun statusTop(): Dp = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 44.dp

/** Translucent iOS nav bar. The small title fades in once the large title has scrolled away. */
@Composable
fun TopBar(
    title: String, collapsed: Boolean, modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null
) {
    val a by animateFloatAsState(if (collapsed) 1f else 0f, tween(180), label = "tb")
    Column(modifier.fillMaxWidth().background(P.bar.copy(alpha = P.bar.alpha * a)).statusBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(44.dp)) {
            T(title, 17, FontWeight.SemiBold, max = 1, align = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 96.dp).graphicsLayer { alpha = a })
            Box(Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) { leading?.invoke() }
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 20.dp)) { trailing?.invoke() }
        }
        Box(Modifier.fillMaxWidth().height(0.5.dp).graphicsLayer { alpha = a }.background(P.rule))
    }
}

@Composable
fun BackButton(label: String, onClick: () -> Unit) =
    Row(Modifier.pressable(scale = .95f, onClick = onClick).padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Glyph(G.Next, P.accent, 20.dp, modifier = Modifier.graphicsLayer { rotationZ = 180f })
        T(label, 17, color = P.accent, max = 1, modifier = Modifier.widthIn(max = 160.dp))
    }

@Composable
fun PlusButton(onClick: () -> Unit) =
    Box(Modifier.size(32.dp).clip(CircleShape).background(P.accent.copy(.14f)).pressable(scale = .9f, onClick = onClick), contentAlignment = Alignment.Center) {
        Glyph(G.Plus, P.accent, 16.dp)
    }

@Composable
fun LargeTitle(title: String, sub: String? = null, modifier: Modifier = Modifier) =
    Column(modifier.fillMaxWidth().padding(top = 2.dp, bottom = 6.dp).reveal(0)) {
        T(title, 34, FontWeight.Bold, ls = -0.4f, max = 1)
        if (sub != null) T(sub, 15, color = P.mute, modifier = Modifier.padding(top = 2.dp))
    }

@Composable
fun TabBar(tab: Int, onTab: (Int) -> Unit, modifier: Modifier = Modifier) {
    val labels = listOf("Repositori", "Push", "Profil")
    val glyphs = listOf(G.Folder, G.Up, G.Person)
    val haptic = LocalHapticFeedback.current
    Box(modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(
            Modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp), strong = true).padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            labels.forEachIndexed { i, l ->
                val on = tab == i
                val w by animateFloatAsState(if (on) 2.1f else 1f, spring(dampingRatio = .72f, stiffness = 380f), label = "tw")
                val bg by animateColorAsState(if (on) P.accent else Color.Transparent, tween(240), label = "tbg")
                val fg by animateColorAsState(if (on) Color.White else P.mute, tween(240), label = "tfg")
                val flip by animateFloatAsState(if (on) 360f else 0f, tween(600, easing = Ease), label = "flip")
                Row(
                    Modifier.weight(w).height(52.dp).clip(RoundedCornerShape(17.dp)).background(bg)
                        .pressable(scale = .92f) {
                            if (!on) if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTab(i)
                        },
                    horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
                ) {
                    Glyph(glyphs[i], fg, 23.dp, filled = on, modifier = Modifier.graphicsLayer {
                        rotationY = flip; cameraDistance = 12f * density
                    })
                    if (on) {
                        Spacer(Modifier.width(8.dp))
                        T(l, 14, FontWeight.Bold, fg, max = 1)
                    }
                }
            }
        }
    }
}

// ---------- Grouped lists & forms ----------

@Composable
fun Sep(inset: Dp = 16.dp) =
    Box(Modifier.fillMaxWidth().padding(start = inset).height(0.5.dp).background(P.rule))

@Composable
fun Group(
    header: String? = null, footer: String? = null, modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier.fillMaxWidth()) {
        if (header != null) T(header.uppercase(), 13, color = P.mute, ls = 0.1f, max = 1,
            modifier = Modifier.padding(start = 16.dp, bottom = 7.dp))
        Column(
            Modifier.fillMaxWidth().animateContentSize(spring(dampingRatio = .9f, stiffness = 500f))
                .glass(RoundedCornerShape(24.dp)),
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
    val sh = CircleShape
    val bg = when (kind) { BK.Primary -> P.accent; BK.Danger -> P.danger; BK.Tinted -> P.accent.copy(.14f) }
    val fg = when (kind) { BK.Primary, BK.Danger -> Color.White; BK.Tinted -> P.accent }
    val a by animateFloatAsState(if (enabled) 1f else .4f, tween(200), label = "ba")
    Box(
        modifier.graphicsLayer { alpha = a }.pressable(enabled, onClick = onClick)
            .clip(RoundedCornerShape(14.dp)).background(bg)
            .padding(vertical = 15.dp, horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) { T(text, 16, FontWeight.SemiBold, fg, max = 1) }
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
    val sh = RoundedCornerShape(18.dp)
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
    val x by animateDpAsState(if (on) 20.dp else 0.dp, spring(dampingRatio = .7f, stiffness = 500f), label = "sw")
    val track by animateColorAsState(if (on) P.green else P.mute.copy(.3f), tween(220), label = "st")
    Box(
        Modifier.width(51.dp).height(31.dp).clip(CircleShape).background(track)
            .pressable(scale = 1f) { if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onChange(!on) }
            .padding(2.dp)
    ) {
        Box(Modifier.offset(x = x).size(27.dp).shadow(3.dp, CircleShape).background(Color.White, CircleShape))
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
fun SearchBar(q: String, onQ: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().glass(CircleShape, 4.dp).padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Glyph(G.Search, P.mute, 16.dp)
        Spacer(Modifier.width(8.dp))
        BasicTextField(
            q, onQ, singleLine = true,
            textStyle = TextStyle(color = P.ink, fontSize = 17.sp, fontFamily = Jk),
            cursorBrush = SolidColor(P.accent), modifier = Modifier.weight(1f),
            decorationBox = { inner -> Box { if (q.isEmpty()) T("Cari repository", 17, color = P.mute, max = 1); inner() } }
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
        Crossfade(raw, animationSpec = tween(500), label = "avatar") { b ->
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
fun EDialog(onDismiss: () -> Unit, sheet: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        var vis by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { vis = true }
        val outer = remember { MutableInteractionSource() }
        val inner = remember { MutableInteractionSource() }
        Box(
            Modifier.fillMaxSize().clickable(interactionSource = outer, indication = null) { onDismiss() }
                .imePadding().then(if (sheet) Modifier else Modifier.padding(horizontal = 40.dp)),
            contentAlignment = if (sheet) Alignment.BottomCenter else Alignment.Center
        ) {
            AnimatedVisibility(
                vis,
                enter = if (sheet) slideInVertically(tween(380, easing = Ease)) { it } + fadeIn(tween(200))
                else fadeIn(tween(200)) + scaleIn(spring(dampingRatio = .75f, stiffness = 500f), initialScale = .88f)
            ) {
                if (sheet) Column(
                    Modifier.fillMaxWidth().clickable(interactionSource = inner, indication = null) {}
                        .glass(RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp), 16.dp, strong = true)
                        .navigationBarsPadding().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(Modifier.align(Alignment.CenterHorizontally).width(36.dp).height(5.dp).clip(CircleShape).background(P.mute.copy(.4f)))
                    content()
                }
                else Column(
                    Modifier.widthIn(max = 380.dp).fillMaxWidth().clickable(interactionSource = inner, indication = null) {}
                        .glass(RoundedCornerShape(30.dp), 16.dp, strong = true).padding(22.dp),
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
const val TOKEN_URL = "https://github.com/settings/tokens/new?scopes=repo,workflow,delete_repo&description=GitPush"

// =====================================================================
//  Push models & helpers (logika tidak berubah)
// =====================================================================

class LogLine(val ok: Boolean, val text: String)
class Src(val path: String, val uri: Uri? = null, val bytes: ByteArray? = null, val root: String? = null, val size: Long = 0)

class PushVM {
    var items by mutableStateOf(listOf<Src>())
    var folder by mutableStateOf("")
    var msg by mutableStateOf("Update via GitPush")
    var branch by mutableStateOf("")
    var branchRepo by mutableStateOf("")
    var branches by mutableStateOf(listOf<String>())
    var autoZip by mutableStateOf(true)
    var strip by mutableStateOf(true)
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
fun walk(d: DocumentFile, prefix: String, out: MutableList<Src>): Int {
    var skipped = 0
    d.listFiles().forEach {
        val n = it.name ?: return@forEach
        if (it.isDirectory) { if (n != ".git") skipped += walk(it, "$prefix/$n", out) }
        else if (!isJunk(n)) { if (it.length() > MAX_FILE) skipped++ else out.add(Src("$prefix/$n", it.uri, size = it.length())) }
    }
    return skipped
}

/** Extracts a ZIP in memory, keeping its directory structure. Returns entries + count of skipped (unsafe/too big). */
fun extractZip(ctx: Context, uri: Uri): Pair<List<Src>, Int> {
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
            if (segs.any { it == ".." }) { skipped++; continue }
            val bos = ByteArrayOutputStream(); var over = false
            while (true) {
                val n = z.read(buf); if (n < 0) break
                if (!over) { bos.write(buf, 0, n); if (bos.size() > MAX_FILE) { over = true; bos.reset() } }
            }
            if (over) skipped++ else raw.add(name to bos.toByteArray())
        }
    }
    val tops = raw.map { it.first.substringBefore('/') }.distinct()
    val root = if (raw.isNotEmpty() && tops.size == 1 && raw.all { it.first.contains('/') }) tops[0] else null
    return raw.map { Src(it.first, bytes = it.second, root = root, size = it.second.size.toLong()) } to skipped
}

fun effPath(e: Src, strip: Boolean, folder: String): String {
    var p = e.path
    if (strip && e.root != null && p.startsWith(e.root + "/")) p = p.removePrefix(e.root + "/")
    return listOf(folder.trim('/'), p).filter { it.isNotEmpty() }.joinToString("/")
}

// =====================================================================
//  App shell
// =====================================================================

@Composable
fun App() {
    val ctx = LocalContext.current
    remember { Cfg.load(ctx) }
    LaunchedEffect(Cfg.notifyUpd) { runCatching { UpdateNotifier.schedule(ctx, Cfg.notifyUpd) } }
    val sys = isSystemInDarkTheme()
    val dark = when (Cfg.mode) { 0 -> sys; 1 -> false; else -> true }
    val pal = buildPal(dark, Cfg.mode == 3, Cfg.accent)
    val view = LocalView.current
    SideEffect {
        val w = (ctx as? Activity)?.window
        if (w != null) {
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
            Box(Modifier.fillMaxSize()) { Backdrop(); Root() }
        }
    }
}

/** Kerangka pemuat dengan kilau yang bergerak (shimmer) — digambar di fase draw saja. */
@Composable
fun Skeleton(modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "sk")
    val x = t.animateFloat(-.5f, 1.5f, infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "skx")
    Box(modifier.glass(RoundedCornerShape(24.dp)).drawWithCache {
        val w = size.width
        onDrawWithContent {
            drawContent()
            val cx = x.value * w
            drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(.30f), Color.Transparent), cx - w * .35f, cx + w * .35f))
        }
    })
}

/** Intro singkat: ikon membal masuk, cincin berdenyut, teks naik halus. */
@Composable
fun Splash(onDone: () -> Unit) {
    val sc = remember { Animatable(.55f) }
    val al = remember { Animatable(0f) }
    val tx = remember { Animatable(0f) }
    val pulse = rememberInfiniteTransition(label = "sp")
    val ring = pulse.animateFloat(0f, 1f, infiniteRepeatable(tween(1500, easing = Ease)), label = "ring")
    LaunchedEffect(Unit) {
        launch { al.animateTo(1f, tween(450)) }
        launch { sc.animateTo(1f, spring(dampingRatio = .5f, stiffness = 170f)) }
        delay(320); tx.animateTo(1f, tween(520, easing = Ease))
        delay(650); onDone()
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Aurora(Modifier.fillMaxSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(150.dp)
                        .graphicsLayer { val r = ring.value; scaleX = .72f + .6f * r; scaleY = .72f + .6f * r; alpha = (1f - r) * .55f * al.value }
                        .border(2.dp, P.accent, CircleShape)
                )
                AppIcon(104.dp, Modifier.graphicsLayer { scaleX = sc.value; scaleY = sc.value; alpha = al.value })
            }
            Spacer(Modifier.height(26.dp))
            Column(
                Modifier.graphicsLayer { alpha = tx.value; translationY = (1f - tx.value) * 18.dp.toPx() },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                T("GitPush", 36, FontWeight.Bold, ls = -0.5f)
                Spacer(Modifier.height(4.dp))
                T("Push ke GitHub, mulus.", 16, color = P.mute)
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
    fun login(t: String) {
        scope.launch {
            loading = true; err = ""; Api.token = t.trim()
            try {
                user = withContext(Dispatchers.IO) { Api.me() }
                Vault.save(prefs, t.trim())
            } catch (e: Exception) { err = e.message ?: "Gagal masuk"; Api.token = "" }
            loading = false
        }
    }
    LaunchedEffect(Unit) {
        val t = Vault.load(prefs)
        if (t != null) login(t) else { if (Vault.has(prefs)) Vault.clear(prefs); loading = false }
    }
    val welcomed = remember { prefs.getBoolean("w", false) }
    var stage by remember { mutableIntStateOf(0) }   // 0 splash, 1 welcome, 2 app
    AnimatedContent(
        stage, Modifier.fillMaxSize(),
        transitionSpec = {
            (fadeIn(tween(480, easing = Ease)) + scaleIn(tween(480, easing = Ease), initialScale = .95f)) togetherWith
                (fadeOut(tween(260)) + scaleOut(tween(320, easing = Ease), targetScale = 1.04f))
        },
        label = "stage"
    ) { st ->
        when (st) {
            0 -> Splash { stage = if (welcomed || Vault.has(prefs)) 2 else 1 }
            1 -> Welcome { prefs.edit().putBoolean("w", true).apply(); stage = 2 }
            else -> AnimatedContent(user, transitionSpec = { fadeIn(tween(420, easing = Ease)) togetherWith fadeOut(tween(240)) }, label = "root") { u ->
                if (u == null) Login(loading, err) { login(it) }
                else Main(u) { Vault.clear(prefs); Api.token = ""; user = null; err = "" }
            }
        }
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
    var err by remember { mutableStateOf("") }
    var screen by remember { mutableIntStateOf(0) }      // 0 tidak ada, 1 pengaturan, 2 info developer
    var aboutBack by remember { mutableIntStateOf(0) }
    var showUpd by remember { mutableStateOf(false) }
    var newVer by remember { mutableStateOf<UpdateInfo?>(null) }
    val ctx = LocalContext.current
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val vm = remember { PushVM() }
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
    // Cek pembaruan diam-diam; bila ada rilis baru, tampilkan lembar pembaruan
    LaunchedEffect(Unit) {
        if (Cfg.autoUpdate) {
            delay(2500)
            runCatching { withContext(Dispatchers.IO) { Updater.check(ctx, Cfg.updateRepo.ifBlank { "${u.s("login")}/NEWLAGI" }) } }
                .onSuccess { newVer = it; if (it != null) showUpd = true }
        }
    }
    // Sinkron live: profil (termasuk foto) tiap 20 dtk, daftar repo tiap 40 dtk
    LaunchedEffect(Unit) {
        var n = 0
        while (true) {
            delay(20_000); n++
            if (!Cfg.autoSync) continue
            runCatching { withContext(Dispatchers.IO) { Api.me() } }.onSuccess { me = it; rev++ }
            if (n % 2 == 0) runCatching { withContext(Dispatchers.IO) { Api.repos() } }
                .onSuccess { repos = it; synced = clock.format(Date()) }
        }
    }

    LaunchedEffect(Unit) {
        val sp = ctx.getSharedPreferences("gp", 0)
        sp.edit().putString("login", u.s("login")).apply()
        // Minta izin notifikasi sekali saja (Android 13+)
        if (Build.VERSION.SDK_INT >= 33 && Cfg.notifyUpd && !sp.getBoolean("askn", false) &&
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            sp.edit().putBoolean("askn", true).apply()
            notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    // Notifikasi diketuk -> langsung buka lembar pembaruan
    // File dari menu Bagikan -> buka tab Push
    LaunchedEffect(Incoming.uris) { if (Incoming.uris.isNotEmpty()) { tab = 1; screen = 0; browse = null } }
    LaunchedEffect(Cfg.openUpdate) { if (Cfg.openUpdate) { showUpd = true; Cfg.openUpdate = false } }

    delRepo?.let { r ->
        DeleteRepoDialog(r, onDismiss = { delRepo = null }) {
            val full = r.s("full_name")
            repos = repos.filterNot { it.s("full_name") == full }
            if (sel?.s("full_name") == full) sel = null
            delRepo = null
        }
    }

    if (showUpd) UpdateSheet(me.s("login")) { showUpd = false }

    Box(Modifier.fillMaxSize()) {
    AnimatedContent(
        browse,
        transitionSpec = {
            if (targetState != null)
                (slideInHorizontally(tween(380, easing = Ease)) { it } + fadeIn(tween(200))) togetherWith
                    (slideOutHorizontally(tween(380, easing = Ease)) { -it / 4 } + fadeOut(tween(170)))
            else
                (slideInHorizontally(tween(380, easing = Ease)) { -it / 4 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(380, easing = Ease)) { it } + fadeOut(tween(200)))
        },
        label = "browse"
    ) { b ->
        if (b != null) Browse(b) { browse = null }
        else Box(Modifier.fillMaxSize()) {
            AnimatedContent(
                tab, Modifier.fillMaxSize(),
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(360, easing = Ease)) { dir * it / 3 } + fadeIn(tween(260))) togetherWith
                        (slideOutHorizontally(tween(360, easing = Ease)) { -dir * it / 3 } + fadeOut(tween(160)))
                },
                label = "tab"
            ) { t ->
                when (t) {
                    0 -> ReposTab(me, rev, repos, loading, err, synced, ::reload, onBrowse = { browse = it },
                        onPush = { sel = it; tab = 1 }, onDelete = { delRepo = it })
                    1 -> PushTab(repos, sel, { sel = it }, vm, scope)
                    else -> ProfileTab(me, rev, repos.size, synced, logout,
                        onSettings = { screen = 1 }, onAbout = { aboutBack = 0; screen = 2 },
                        upd = newVer, onUpdate = { showUpd = true })
                }
            }
            TabBar(tab, { tab = it }, Modifier.align(Alignment.BottomCenter))
        }
    }
    AnimatedContent(
        screen, Modifier.fillMaxSize(),
        transitionSpec = {
            if (targetState != 0)
                (slideInHorizontally(tween(380, easing = Ease)) { it } + fadeIn(tween(200))) togetherWith
                    (slideOutHorizontally(tween(380, easing = Ease)) { -it / 4 } + fadeOut(tween(170)))
            else
                (slideInHorizontally(tween(380, easing = Ease)) { -it / 4 } + fadeIn(tween(260))) togetherWith
                    (slideOutHorizontally(tween(380, easing = Ease)) { it } + fadeOut(tween(200)))
        },
        label = "overlay"
    ) { sc ->
        when (sc) {
            1 -> SettingsScreen(login = me.s("login"), close = { screen = 0 }, onAbout = { aboutBack = 1; screen = 2 })
            2 -> AboutScreen(close = { screen = aboutBack })
            else -> Box(Modifier.size(0.dp))
        }
    }
    }
}

// =====================================================================
//  Dashboard (Repositori)
// =====================================================================

@Composable
fun HeroCard(u: JSONObject, rev: Int, total: Int, pub: Int, priv: Int, synced: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(30.dp)
    val a = P.accent; val b = P.indigo
    val shown = u.s("name").ifEmpty { u.s("login") }
    Column(
        modifier.fillMaxWidth().clip(shape)
            .background(a)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(u.s("avatar_url"), rev, shown, 56.dp, border = Color.White.copy(.85f))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                T("Selamat datang,", 13, color = Color.White.copy(.75f), max = 1)
                T(shown, 22, FontWeight.Bold, Color.White, ls = -0.3f, max = 1)
            }
        }
        Spacer(Modifier.height(14.dp))
        LivePill(synced, onDark = true)
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth()) {
            HeroStat(total, "Total", Modifier.weight(1f))
            HeroStat(pub, "Publik", Modifier.weight(1f))
            HeroStat(priv, "Privat", Modifier.weight(1f))
        }
    }
}

@Composable
fun HeroStat(n: Int, label: String, modifier: Modifier = Modifier) {
    val v by animateIntAsState(n, tween(900, easing = Ease), label = "cnt")
    Column(modifier) {
        T("$v", 32, FontWeight.Bold, Color.White, ls = -0.5f, max = 1)
        T(label, 13, color = Color.White.copy(.75f), max = 1)
    }
}

@Composable
fun StatTile(g: G, tint: Color, value: String, label: String, modifier: Modifier = Modifier) =
    Column(modifier.glass(RoundedCornerShape(24.dp)).padding(14.dp)) {
        IconTile(g, tint, 30.dp)
        Spacer(Modifier.height(12.dp))
        T(value, 22, FontWeight.Bold, ls = -0.3f, max = 1)
        T(label, 12, color = P.mute, max = 1)
    }

@Composable
fun LangCard(langs: List<Map.Entry<String, Int>>, modifier: Modifier = Modifier) {
    val total = langs.sumOf { it.value }.coerceAtLeast(1)
    val shown = langs.take(5)
    Column(modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp)).padding(16.dp)) {
        T("Bahasa pemrograman", 15, FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape)) {
            shown.forEach { Box(Modifier.weight(it.value.toFloat()).fillMaxHeight().background(langColor(it.key))) }
        }
        Spacer(Modifier.height(12.dp))
        shown.forEach { e ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(langColor(e.key)))
                Spacer(Modifier.width(10.dp))
                T(e.key, 14, max = 1, modifier = Modifier.weight(1f))
                T("${e.value} repo · ${e.value * 100 / total}%", 13, color = P.mute, max = 1)
            }
        }
    }
}

@Composable
fun CardAction(text: String, color: Color, modifier: Modifier = Modifier, onClick: () -> Unit) =
    Box(modifier.height(46.dp).pressable(hl = true, onClick = onClick), contentAlignment = Alignment.Center) {
        T(text, 16, FontWeight.Medium, color, max = 1)
    }

@Composable
fun RepoCard(r: JSONObject, onBrowse: () -> Unit, onPush: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val priv = r.optBoolean("private")
    val lang = r.s("language")
    val tint = if (priv) P.orange else P.accent
    Column(modifier.fillMaxWidth().glass(RoundedCornerShape(24.dp))) {
        Row(Modifier.fillMaxWidth().pressable(hl = true) { onBrowse() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconTile(if (priv) G.Lock else G.Folder, tint, 44.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                T(r.s("name"), 17, FontWeight.SemiBold, ls = -0.2f, max = 1)
                if (r.s("description").isNotEmpty()) T(r.s("description"), 14, color = P.mute, lh = 19f, max = 2)
                Row(Modifier.padding(top = 5.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    T(if (priv) "Privat" else "Publik", 11, FontWeight.SemiBold, tint, max = 1,
                        modifier = Modifier.clip(CircleShape).background(tint.copy(.14f)).padding(horizontal = 8.dp, vertical = 3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Glyph(G.Star, P.orange, 12.dp, filled = true)
                        Spacer(Modifier.width(3.dp))
                        T("${r.optInt("stargazers_count")}", 12, color = P.mute, max = 1)
                    }
                    if (lang.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(langColor(lang)))
                        Spacer(Modifier.width(5.dp))
                        T(lang, 12, color = P.mute, max = 1)
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Glyph(G.Next, P.mute.copy(.6f), 14.dp)
        }
        Sep(0.dp)
        Row(Modifier.fillMaxWidth()) {
            CardAction("Buka", P.accent, Modifier.weight(1f), onBrowse)
            Box(Modifier.width(0.5.dp).height(46.dp).background(P.rule))
            CardAction("Push", P.accent, Modifier.weight(1f), onPush)
            Box(Modifier.width(0.5.dp).height(46.dp).background(P.rule))
            CardAction("Hapus", P.danger, Modifier.weight(1f), onDelete)
        }
    }
}

@Composable
fun ReposTab(
    u: JSONObject, rev: Int, repos: List<JSONObject>, loading: Boolean, err: String, synced: String, reload: () -> Unit,
    onBrowse: (JSONObject) -> Unit, onPush: (JSONObject) -> Unit, onDelete: (JSONObject) -> Unit
) {
    var q by remember { mutableStateOf("") }
    var dlg by remember { mutableStateOf(false) }
    val list = remember(repos, q) { repos.filter { it.s("name").contains(q, true) } }
    val st = rememberLazyListState()
    val thr = with(LocalDensity.current) { 36.dp.toPx() }
    val collapsed by remember { derivedStateOf { st.firstVisibleItemIndex > 0 || st.firstVisibleItemScrollOffset > thr } }
    val top = statusTop()
    if (dlg) CreateRepoDialog({ dlg = false }, { reload() })

    val pub = remember(repos) { repos.count { !it.optBoolean("private") } }
    val stars = remember(repos) { repos.sumOf { it.optInt("stargazers_count") } }
    val kb = remember(repos) { repos.sumOf { it.optLong("size") } }
    val langs = remember(repos) {
        repos.map { it.s("language") }.filter { it.isNotEmpty() }
            .groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(), state = st,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top, bottom = 120.dp)
        ) {
            item { LargeTitle("Repositori", "${repos.size} repository dalam koleksimu") }
            item { HeroCard(u, rev, repos.size, pub, repos.size - pub, synced, Modifier.padding(top = 10.dp).reveal(1)) }
            item {
                Row(Modifier.padding(top = 12.dp).reveal(2), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile(G.Star, P.orange, "$stars", "Bintang", Modifier.weight(1f))
                    StatTile(G.Globe, P.indigo, "${langs.size}", "Bahasa", Modifier.weight(1f))
                    StatTile(G.Folder, P.green, fmt(kb * 1024), "Ukuran", Modifier.weight(1f))
                }
            }
            if (langs.isNotEmpty()) item { LangCard(langs, Modifier.padding(top = 12.dp).reveal(3)) }
            item {
                Column(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(top = 26.dp, bottom = 12.dp), verticalAlignment = Alignment.Bottom) {
                        T("Repository", 22, FontWeight.Bold, ls = -0.3f, modifier = Modifier.weight(1f))
                        T("${list.size}", 15, color = P.mute)
                    }
                    SearchBar(q, { q = it })
                    Spacer(Modifier.height(6.dp))
                    AnimatedVisibility(loading, enter = fadeIn(), exit = fadeOut()) {
                        LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 6.dp).height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill)
                    }
                    AnimatedVisibility(err.isNotEmpty()) { T(err, 13, color = P.danger, modifier = Modifier.padding(vertical = 8.dp)) }
                    Spacer(Modifier.height(8.dp))
                }
            }
            if (loading && repos.isEmpty()) repeat(3) { n ->
                item(key = "sk$n") { Box(Modifier.padding(bottom = 12.dp)) { Skeleton(Modifier.fillMaxWidth().height(108.dp)) } }
            }
            if (list.isEmpty() && !loading) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Glyph(G.Folder, P.mute.copy(.45f), 54.dp)
                    Spacer(Modifier.height(12.dp))
                    T(if (q.isEmpty()) "Belum ada repo" else "Tidak ada hasil", 20, FontWeight.Bold)
                    T(if (q.isEmpty()) "Buat repo pertamamu dengan tombol + di atas." else "Coba kata kunci lain.", 15, color = P.mute, align = TextAlign.Center)
                }
            }
            itemsIndexed(list, key = { _, r -> r.optLong("id") }) { i, r ->
                RepoCard(
                    r, { onBrowse(r) }, { onPush(r) }, { onDelete(r) },
                    Modifier.animateItem().reveal(i).padding(bottom = 12.dp)
                )
            }
        }
        TopBar("Repositori", collapsed, Modifier.align(Alignment.TopCenter), trailing = { PlusButton { dlg = true } })
    }
}

@Composable
fun VisCard(g: G, title: String, sub: String, on: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (on) P.accent.copy(.14f) else P.fill, tween(220), label = "vb")
    val bd by animateColorAsState(if (on) P.accent else Color.Transparent, tween(220), label = "vd")
    val sh = RoundedCornerShape(18.dp)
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
    EDialog(close, sheet = true) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(P.accent, P.indigo))),
                contentAlignment = Alignment.Center
            ) { Glyph(G.Folder, Color.White, 28.dp, filled = true) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                T("Repository Baru", 22, FontWeight.Bold, ls = -0.3f, max = 1)
                T("Tempat baru untuk kodemu", 14, color = P.mute, max = 1)
            }
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(P.fill).pressable(scale = .9f) { close() },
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
    EDialog(onDismiss) {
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
            EButton("Batal", Modifier.weight(1f), BK.Tinted) { onDismiss() }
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
        if (sel != null && full != null && vm.branchRepo != full) {
            vm.branchRepo = full; vm.branch = defBranch; vm.branches = listOf(defBranch)
            vm.branches = runCatching { withContext(Dispatchers.IO) { Api.branches(full) } }.getOrDefault(listOf(defBranch))
        }
    }

    fun addAll(add: List<Src>, skipped: Int, zips: Int) {
        vm.items = (vm.items + add).distinctBy { (it.root ?: "") + "|" + it.path }
        vm.note = buildString {
            if (zips > 0) append("$zips ZIP diekstrak. ")
            if (skipped > 0) append("$skipped file dilewati (tidak aman / > ${fmt(MAX_FILE)}).")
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
                us.forEach { u ->
                    val (n, sz) = fileInfo(ctx, u)
                    if (isJunk(n)) return@forEach
                    if (auto && n.endsWith(".zip", true)) {
                        try { val r = extractZip(ctx, u); out += r.first; sk += r.second; zips++ } catch (e: Exception) { sk++ }
                    } else if (sz > MAX_FILE) { sk++ }
                    else if (readNow) {
                        try {
                            val b = ctx.contentResolver.openInputStream(u)!!.use { it.readBytes() }
                            if (b.size > MAX_FILE) sk++ else out += Src(n, bytes = b, size = b.size.toLong())
                        } catch (e: Exception) { sk++ }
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
            var sk = 0
            val out = withContext(Dispatchers.IO) {
                val l = mutableListOf<Src>()
                DocumentFile.fromTreeUri(ctx, u)?.let { r -> sk = walk(r, r.name ?: "folder", l) }
                l
            }
            addAll(out, sk, 0)
            vm.picking = false
        }
    }

    /** Pantau run GitHub Actions untuk commit yang baru dikirim (maks ± 5 menit). */
    suspend fun watchRun(repo: String, sha: String) {
        vm.runState = 1; vm.runText = "Menunggu GitHub Actions…"; vm.runUrl = ""
        var seen = false; var miss = 0
        for (i in 0 until 75) {
            delay(4000)
            val runs = runCatching { withContext(Dispatchers.IO) { Api.runs(repo, sha) } }.getOrNull()
            if (runs.isNullOrEmpty()) {
                miss++
                if (!seen && miss >= 6) { vm.runState = 0; return }   // repo tanpa workflow / tanpa akses
                continue
            }
            seen = true; miss = 0
            val active = runs.firstOrNull { it.s("status") != "completed" }
            if (active != null) {
                vm.runText = active.s("name").ifEmpty { "Workflow" } + " — " + (if (active.s("status") == "queued") "mengantre" else "berjalan")
                vm.runUrl = active.s("html_url"); continue
            }
            val bad = runs.firstOrNull { it.s("conclusion") !in listOf("success", "skipped", "neutral") }
            if (bad == null) { vm.runState = 2; vm.runText = "Build berhasil"; vm.runUrl = runs[0].s("html_url") }
            else { vm.runState = 3; vm.runText = "Build gagal (${bad.s("conclusion")})"; vm.runUrl = bad.s("html_url") }
            if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            return
        }
        vm.runText = "Belum selesai — cek langsung di GitHub"; vm.runState = 1
    }

    fun start() {
        if (vm.busy || full == null || vm.items.isEmpty() || sel == null) return
        scope.launch {
            vm.busy = true; vm.log.clear(); vm.prog = 0f; vm.done = 0; vm.resultUrl = ""
            val snap = vm.items; val strip = vm.strip; val folder = vm.folder
            val msg = vm.msg.ifBlank { "Update via GitPush" }
            val br = vm.branch.ifEmpty { defBranch }
            val failed = mutableListOf<Src>()
            val entries = LinkedHashMap<String, String>()   // path -> blob sha
            var unchanged = 0
            vm.watch?.cancel(); vm.runState = 0
            // 0) baca isi branch supaya file yang identik tidak perlu diunggah lagi
            val existing = withContext(Dispatchers.IO) { runCatching { Api.treeShas(full, br) }.getOrNull() }
            // 1) unggah blob paralel (maks 4; file besar satu-satu agar memori aman). Belum ada commit → belum memicu Actions
            val sem = Semaphore(4); val big = Semaphore(1)
            class PRes(val e: Src, val path: String, val sha: String?, val same: Boolean, val err: String?)
            suspend fun work(e: Src, path: String): PRes = withContext(Dispatchers.IO) {
                try {
                    val bytes = e.bytes ?: ctx.contentResolver.openInputStream(e.uri!!)!!.use { it.readBytes() }
                    if (bytes.size > MAX_FILE) PRes(e, path, null, false, "lebih dari ${fmt(MAX_FILE)}")
                    else if (existing != null && existing[path] == Api.gitSha(bytes)) PRes(e, path, null, true, null)
                    else PRes(e, path, Api.blob(full, bytes), false, null)
                } catch (x: Exception) { PRes(e, path, null, false, x.message ?: "gagal") }
            }
            coroutineScope {
                snap.map { e ->
                    async {
                        val path = effPath(e, strip, folder)
                        val r = sem.withPermit { if (e.size > 8L * 1024 * 1024) big.withPermit { work(e, path) } else work(e, path) }
                        // kembali di thread utama: aman memperbarui state
                        when {
                            r.err != null -> { failed.add(e); vm.log.add(LogLine(false, "$path — ${r.err}")) }
                            r.same -> unchanged++
                            else -> { entries[path] = r.sha!!; vm.log.add(LogLine(true, path)) }
                        }
                        vm.done++; vm.prog = vm.done.toFloat() / snap.size * .9f
                    }
                }.awaitAll()
            }
            if (unchanged > 0) vm.log.add(LogLine(true, "$unchanged file sama dengan isi repo — dilewati"))
            // 2) satukan semuanya jadi SATU commit → hanya satu run GitHub Actions
            var commitOk = true
            var newSha: String? = null
            if (entries.isNotEmpty()) {
                try {
                    newSha = withContext(Dispatchers.IO) { Api.commitTree(full, br, msg, entries.toList()) }
                    vm.log.add(LogLine(true, if (newSha == null) "Tidak ada perubahan — commit dilewati" else "1 commit untuk ${entries.size} file (${newSha.take(7)})"))
                } catch (x: Exception) {
                    commitOk = false
                    failed.clear(); failed.addAll(snap)
                    vm.log.add(LogLine(false, "Commit gagal — ${x.message ?: "gagal"}"))
                }
            } else if (failed.isEmpty()) vm.log.add(LogLine(true, "Tidak ada yang perlu dikirim — repo sudah sama"))
            vm.prog = 1f
            val ok = if (commitOk) snap.size - failed.size else 0
            vm.log.add(LogLine(ok == snap.size, "Selesai — $ok dari ${snap.size} berhasil"))
            vm.items = failed
            if (ok > 0) { vm.resultUrl = "https://github.com/$full/tree/$br"; if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
            val watchSha = newSha
            if (watchSha != null) vm.watch = scope.launch { watchRun(full, watchSha) }
            vm.busy = false
        }
    }

    val total = vm.items.sumOf { it.size }
    val ready = full != null && vm.items.isNotEmpty() && !vm.busy && !vm.picking
    val progA by animateFloatAsState(vm.prog, tween(400, easing = Ease), label = "prog")
    val logScroll = rememberScrollState()
    LaunchedEffect(vm.log.size) { logScroll.animateScrollTo(logScroll.maxValue) }

    val scroll = rememberScrollState()
    val thr = with(LocalDensity.current) { 36.dp.toPx() }
    val collapsed by remember { derivedStateOf { scroll.value > thr } }
    val top = statusTop()
    val chev: @Composable () -> Unit = { Glyph(G.Next, P.mute.copy(.6f), 14.dp) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Spacer(Modifier.height(top - 22.dp))
            LargeTitle("Push ke GitHub", "File, folder, atau ZIP — struktur dipertahankan")

            Group(header = "Tujuan", footer = "Folder kosong berarti langsung ke root repository.", modifier = Modifier.reveal(1)) {
                Selector("Repository", full ?: "Pilih", repos.map { it.s("full_name") }) { n ->
                    repos.firstOrNull { it.s("full_name") == n }?.let(onSel)
                }
                if (sel != null) { Sep(); Selector("Branch", vm.branch.ifEmpty { defBranch }, vm.branches) { vm.branch = it } }
                Sep()
                FieldRow("Folder", vm.folder, { vm.folder = it }, "root", mono = true)
                Sep()
                FieldRow("Pesan", vm.msg, { vm.msg = it }, "Update via GitPush")
            }

            Group(header = "Sumber", modifier = Modifier.reveal(2)) {
                ListRow("File atau ZIP", "Pilih beberapa sekaligus", leading = { IconTile(G.Doc, P.accent) }, trailing = chev,
                    onClick = { if (!vm.busy) pickFiles.launch(arrayOf("*/*")) })
                Sep(58.dp)
                ListRow("Folder", "Unggah seluruh isi folder", leading = { IconTile(G.Folder, P.orange) }, trailing = chev,
                    onClick = { if (!vm.busy) pickDir.launch(null) })
                Sep()
                ToggleRow("Ekstrak ZIP otomatis", "ZIP dibuka, isinya dikirim sesuai struktur", vm.autoZip) { vm.autoZip = it }
                AnimatedVisibility(vm.items.any { it.root != null }, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Column {
                        Sep()
                        ToggleRow("Buang folder induk ZIP", "Isi ZIP langsung ke tujuan, tanpa folder pembungkus", vm.strip) { vm.strip = it }
                    }
                }
            }

            Group(header = "File", footer = vm.note.ifEmpty { null }, modifier = Modifier.reveal(3)) {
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
                        ELink("Kosongkan", P.danger) { vm.items = emptyList(); vm.note = ""; showAll = false }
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
                        LinearProgressIndicator(Modifier.fillMaxWidth().height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill)
                        T("Membaca & mengekstrak…", 13, color = P.mute)
                    }
                }
            }

            Column(Modifier.reveal(4), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                EButton(
                    if (vm.busy) "Mengirim ${vm.done}/${vm.items.size}…"
                    else if (full == null) "Pilih repository dulu"
                    else if (vm.items.isEmpty()) "Pilih file dulu"
                    else "Push ${vm.items.size} file",
                    enabled = ready
                ) { start() }
                AnimatedVisibility(vm.busy || vm.prog > 0f, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(P.fill)) {
                        Box(Modifier.fillMaxWidth(progA).fillMaxHeight().clip(CircleShape).background(P.accent))
                    }
                }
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
                    }
                }
                if (vm.resultUrl.isNotEmpty() && !vm.busy) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ELink("Lihat di GitHub ↗") { openUrl(ctx, vm.resultUrl) }
                }
            }
            Spacer(Modifier.height(110.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.ime))
        }
        TopBar("Push", collapsed, Modifier.align(Alignment.TopCenter))
    }
}

// =====================================================================
//  Browse
// =====================================================================

@Composable
fun Browse(repo: JSONObject, close: () -> Unit) {
    val full = repo.s("full_name"); val br = repo.s("default_branch")
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var path by remember { mutableStateOf("") }
    var list by remember { mutableStateOf(listOf<JSONObject>()) }
    var err by remember { mutableStateOf("") }
    var fetching by remember { mutableStateOf(true) }
    var del by remember { mutableStateOf<JSONObject?>(null) }
    var tick by remember { mutableIntStateOf(0) }
    fun up() { if (path.isEmpty()) close() else path = path.substringBeforeLast('/', "") }
    BackHandler { up() }
    LaunchedEffect(path, tick) {
        err = ""; fetching = true
        try {
            list = withContext(Dispatchers.IO) { Api.list(full, path, br) }.sortedBy { if (it.s("type") == "dir") 0 else 1 }
        } catch (e: Exception) { err = e.message ?: "Gagal"; list = emptyList() }
        fetching = false
    }
    val listAlpha by animateFloatAsState(if (fetching) .35f else 1f, tween(250), label = "la")
    val st = rememberLazyListState()
    val thr = with(LocalDensity.current) { 36.dp.toPx() }
    val collapsed by remember { derivedStateOf { st.firstVisibleItemIndex > 0 || st.firstVisibleItemScrollOffset > thr } }
    val top = statusTop()
    val backLabel = if (path.isEmpty()) "Repositori" else path.substringBeforeLast('/', "").substringAfterLast('/').ifEmpty { repo.s("name") }

    del?.let { f ->
        var busy by remember { mutableStateOf(false) }
        EDialog({ del = null }) {
            T("Hapus file ini?", 20, FontWeight.Bold, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            T(f.s("path"), 13, color = P.mute, family = Mono, lh = 18f, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                EButton("Batal", Modifier.weight(1f), BK.Tinted) { del = null }
                EButton(if (busy) "Menghapus…" else "Hapus", Modifier.weight(1f), BK.Danger, enabled = !busy) {
                    scope.launch {
                        busy = true
                        try { withContext(Dispatchers.IO) { Api.delete(full, f.s("path"), f.s("sha"), "Delete via GitPush", br) }; tick++ }
                        catch (e: Exception) { err = e.message ?: "Gagal" }
                        del = null
                    }
                }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(), state = st,
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top, bottom = 40.dp)
        ) {
            item {
                Column(Modifier.fillMaxWidth()) {
                    LargeTitle(repo.s("name"), (if (path.isEmpty()) "/" else "/$path") + " · " + br)
                    AnimatedVisibility(fetching) {
                        LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 6.dp).height(3.dp).clip(CircleShape), color = P.accent, trackColor = P.fill)
                    }
                    AnimatedVisibility(err.isNotEmpty()) { T(err, 13, color = P.danger, modifier = Modifier.padding(vertical = 8.dp)) }
                    Spacer(Modifier.height(10.dp))
                }
            }
            if (list.isEmpty() && !fetching && err.isEmpty()) item {
                Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Glyph(G.Folder, P.mute.copy(.45f), 54.dp)
                    Spacer(Modifier.height(10.dp))
                    T("Folder kosong", 20, FontWeight.Bold)
                }
            }
            itemsIndexed(list, key = { _, f -> f.s("path") }) { i, f ->
                val dir = f.s("type") == "dir"
                val r = 14.dp
                val shape = RoundedCornerShape(
                    topStart = if (i == 0) r else 0.dp, topEnd = if (i == 0) r else 0.dp,
                    bottomStart = if (i == list.lastIndex) r else 0.dp, bottomEnd = if (i == list.lastIndex) r else 0.dp
                )
                Column(Modifier.fillMaxWidth().graphicsLayer { alpha = listAlpha }.animateItem().glass(shape)) {
                    Row(
                        Modifier.fillMaxWidth()
                            .pressable(hl = true) { if (dir) path = f.s("path") else openUrl(ctx, f.s("html_url")) }
                            .padding(start = 16.dp, end = 12.dp, top = 11.dp, bottom = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dir) Glyph(G.Folder, P.accent, 28.dp, filled = true) else Glyph(G.Doc, P.mute, 26.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            T(f.s("name"), 17, max = 1)
                            if (!dir) T(fmt(f.optLong("size")), 13, color = P.mute, max = 1)
                        }
                        if (dir) Glyph(G.Next, P.mute.copy(.6f), 14.dp) else ELink("Hapus", P.danger) { del = f }
                    }
                    if (i != list.lastIndex) Sep(58.dp)
                }
            }
            item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars)) }
        }
        TopBar(repo.s("name"), collapsed, Modifier.align(Alignment.TopCenter), leading = { BackButton(backLabel) { up() } })
    }
}

// =====================================================================
//  Profile
// =====================================================================

@Composable
fun Stat(n: Int, label: String, modifier: Modifier = Modifier) =
    Column(modifier.padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        T("$n", 22, FontWeight.Bold, ls = -0.3f, max = 1)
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
            Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(top - 20.dp))
            LargeTitle("Profil")
            if (upd != null) {
                Row(
                    Modifier.fillMaxWidth().reveal(1).pressable(onClick = onUpdate).clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(listOf(P.green, P.accent))).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(.22f)), contentAlignment = Alignment.Center) {
                        Glyph(G.Up, Color.White, 22.dp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        T("Pembaruan tersedia", 16, FontWeight.Bold, Color.White, max = 1)
                        T("Build ${upd.code} · ketuk untuk memasang", 13, color = Color.White.copy(.85f), max = 1)
                    }
                    Glyph(G.Next, Color.White, 16.dp)
                }
            }
            Column(
                Modifier.fillMaxWidth().reveal(1).glass(RoundedCornerShape(26.dp)).padding(vertical = 24.dp, horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Avatar(u.s("avatar_url"), rev, shown, 96.dp)
                Spacer(Modifier.height(14.dp))
                T(shown, 24, FontWeight.Bold, ls = -0.3f, align = TextAlign.Center, max = 1)
                T("@${u.s("login")}", 15, color = P.accent, max = 1)
                if (u.s("bio").isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    T(u.s("bio"), 15, color = P.mute, lh = 21f, align = TextAlign.Center)
                }
                Spacer(Modifier.height(12.dp))
                LivePill(synced)
            }
            Row(
                Modifier.fillMaxWidth().reveal(2).glass(RoundedCornerShape(22.dp)).height(IntrinsicSize.Min),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Stat(total, "repo", Modifier.weight(1f))
                Box(Modifier.width(0.5.dp).fillMaxHeight().padding(vertical = 12.dp).background(P.rule))
                Stat(u.optInt("followers"), "pengikut", Modifier.weight(1f))
                Box(Modifier.width(0.5.dp).fillMaxHeight().padding(vertical = 12.dp).background(P.rule))
                Stat(u.optInt("following"), "mengikuti", Modifier.weight(1f))
            }
            Group(modifier = Modifier.reveal(3)) {
                ListRow(
                    "Buka profil GitHub", leading = { IconTile(G.Globe, P.accent) },
                    trailing = { Glyph(G.Next, P.mute.copy(.6f), 14.dp) }, onClick = { openUrl(ctx, u.s("html_url")) }
                )
            }
            Group(modifier = Modifier.reveal(4)) {
                ListRow(
                    "Pengaturan", leading = { IconTile(G.Gear, P.indigo) },
                    trailing = { Glyph(G.Next, P.mute.copy(.6f), 14.dp) }, onClick = onSettings
                )
                Sep(58.dp)
                ListRow(
                    "Info Developer", leading = { IconTile(G.Info, P.orange) },
                    trailing = { Glyph(G.Next, P.mute.copy(.6f), 14.dp) }, onClick = onAbout
                )
            }
            Group(footer = "GitPush $APP_VER · Token tersimpan terenkripsi di perangkat ini.", modifier = Modifier.reveal(5)) {
                Box(Modifier.fillMaxWidth().pressable(hl = true) { logout() }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    T("Keluar", 17, FontWeight.Medium, P.danger)
                }
            }
            Spacer(Modifier.height(110.dp))
        }
        TopBar("Profil", collapsed, Modifier.align(Alignment.TopCenter))
    }
}
