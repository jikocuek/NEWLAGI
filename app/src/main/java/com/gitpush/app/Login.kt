package com.gitpush.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Login(loading: Boolean, err: String, onLogin: (String) -> Unit) {
    var t by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AppIcon(52.dp)
                Spacer(Modifier.width(12.dp))
                T("GitPush", 20, FontWeight.ExtraBold)
            }
            Cube3D(Modifier.fillMaxWidth().height(200.dp))
            T("Kirim kode\ndari ponsel.", 40, FontWeight.ExtraBold, ls = -1.2f, lh = 44f)
            Spacer(Modifier.height(28.dp))
            CommitRail(listOf("Pilih file atau ZIP", "Jadi satu commit", "Push ke GitHub"))
            Spacer(Modifier.height(36.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                T("Token GitHub", 14, FontWeight.SemiBold)
                val field = RoundedCornerShape(14.dp)
                Box(
                    Modifier.fillMaxWidth().clip(field)
                        .background(P.card)
                        .border(1.dp, P.rule, field)
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    if (t.isEmpty()) T("ghp_xxxxxxxxxxxx", 16, color = P.mute, family = Mono, max = 1)
                    BasicTextField(
                        t, { t = it.trim() }, singleLine = true,
                        textStyle = TextStyle(color = P.ink, fontSize = 16.sp, fontFamily = Mono),
                        cursorBrush = SolidColor(P.accent),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ELink("Tempel token") { clip.getText()?.let { t = it.text.trim() } }
                    ELink(if (show) "Sembunyikan" else "Tampilkan") { show = !show }
                }
                AnimatedVisibility(err.isNotEmpty(), enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    T(err, 13, color = P.danger)
                }
                EButton(if (loading) "Memeriksa…" else "Masuk", enabled = !loading && t.isNotBlank()) { onLogin(t) }
                T("Token disimpan hanya di perangkat ini.", 12, color = P.mute, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }

            ELink("Buat token baru") { openUrl(ctx, TOKEN_URL) }
        }
    }
}

/** Garis commit: tiga langkah nyata dari file sampai APK. */
@Composable
private fun CommitRail(steps: List<String>) {
    val accent = P.accent
    val hole = P.bg
    Column {
        steps.forEachIndexed { i, label ->
            Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.width(16.dp).fillMaxHeight()) {
                    val x = size.width / 2; val y = size.height / 2; val w = 2.dp.toPx()
                    if (i > 0) drawLine(accent, Offset(x, 0f), Offset(x, y), w)
                    if (i < steps.lastIndex) drawLine(accent, Offset(x, y), Offset(x, size.height), w)
                    drawCircle(accent, 6.dp.toPx(), Offset(x, y))
                    if (i < steps.lastIndex) drawCircle(hole, 3.dp.toPx(), Offset(x, y))
                }
                Spacer(Modifier.width(14.dp))
                T(label, 16, color = P.mute, max = 1)
            }
        }
    }
}
