package com.gitpush.app

import androidx.compose.animation.AnimatedVisibility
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
    val dark = P.dark
    val float = rememberInfiniteTransition(label = "login").animateFloat(
        -1f, 1f, infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float"
    )

    Box(Modifier.fillMaxSize()) {
        // Gelembung kaca melayang sebagai hiasan
        Orb(150, Color(0xFF0A84FF), Modifier.align(Alignment.TopEnd).graphicsLayer {
            translationX = size.width * .35f; translationY = size.height * .35f + float.value * 14.dp.toPx()
        })
        Orb(110, Color(0xFFBF5AF2), Modifier.align(Alignment.CenterStart).graphicsLayer {
            translationX = -size.width * .45f; translationY = -float.value * 18.dp.toPx()
        })
        Orb(130, Color(0xFF30D5C8), Modifier.align(Alignment.BottomEnd).graphicsLayer {
            translationX = size.width * .30f; translationY = float.value * 12.dp.toPx()
        })

        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier.graphicsLayer { translationY = float.value * 6.dp.toPx() }
                    .glass(RoundedCornerShape(34.dp), 18.dp).padding(16.dp)
            ) { AppIcon(84.dp) }

            Column(Modifier.reveal(0), horizontalAlignment = Alignment.CenterHorizontally) {
                T("GitPush", 36, FontWeight.ExtraBold, ls = -0.8f)
                T("Kirim proyekmu ke GitHub dari ponsel", 15, color = P.mute, align = TextAlign.Center)
            }

            Row(Modifier.reveal(1), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ZIP otomatis", "1 commit", "Unduh APK").forEach {
                    Box(Modifier.glass(CircleShape).padding(horizontal = 12.dp, vertical = 7.dp)) {
                        T(it, 12, FontWeight.SemiBold, max = 1)
                    }
                }
            }

            Column(
                Modifier.fillMaxWidth().reveal(2).glass(RoundedCornerShape(30.dp), 14.dp).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                T("Masuk dengan token", 19, FontWeight.Bold)
                val field = RoundedCornerShape(18.dp)
                Box(
                    Modifier.fillMaxWidth().clip(field)
                        .background(Color.White.copy(if (dark) .08f else .40f))
                        .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(.8f), Color.White.copy(.12f))), field)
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

            ELink("Buat token baru ↗") { openUrl(ctx, TOKEN_URL) }
        }
    }
}

@Composable
private fun Orb(sizeDp: Int, color: Color, modifier: Modifier) {
    Box(
        modifier.size(sizeDp.dp).clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color.White.copy(.45f), color.copy(.35f), color.copy(.08f))))
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(.9f), Color.White.copy(.08f))), CircleShape)
    )
}
