package com.gitpush.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
    val src = remember { MutableInteractionSource() }
    val focused by src.collectIsFocusedAsState()
    val line by animateColorAsState(if (focused) P.accent else P.rule, tween(200), label = "lf")

    Box(Modifier.fillMaxSize()) {
        Aurora(Modifier.fillMaxSize())
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IsoStack(Modifier.size(230.dp).reveal(0))
            T("GitPush", 40, FontWeight.ExtraBold, ls = -1f, modifier = Modifier.reveal(1))
            Spacer(Modifier.height(4.dp))
            T(
                "Push file dan folder ke GitHub,\ndari ponsel, mulus.", 16, color = P.mute,
                align = TextAlign.Center, lh = 22f, modifier = Modifier.reveal(2)
            )
            Spacer(Modifier.height(18.dp))
            Row(Modifier.reveal(3), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LoginChip(G.Doc, "Pilih file")
                LoginChip(G.Bolt, "1 commit")
                LoginChip(G.Up, "Push")
            }
            Spacer(Modifier.height(22.dp))

            Column(
                Modifier.reveal(4).fillMaxWidth().glass(RoundedCornerShape(rad(28))).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Glyph(G.Lock, P.accent, 17.dp)
                    Spacer(Modifier.width(8.dp))
                    T("Token GitHub", 15, FontWeight.SemiBold)
                }
                val field = RoundedCornerShape(rad(16))
                Box(
                    Modifier.fillMaxWidth().clip(field).background(P.fill)
                        .border(1.5.dp, line, field).padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    if (t.isEmpty()) T("ghp_xxxxxxxxxxxx", 16, color = P.mute.copy(.6f), family = Mono, max = 1)
                    BasicTextField(
                        t, { t = it.trim() }, singleLine = true, interactionSource = src,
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
                if (loading) Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { LogoLoader(40.dp) }
                GradientButton(if (loading) "Memeriksa…" else "Masuk", enabled = !loading && t.isNotBlank(), glyph = G.Next) { onLogin(t) }
            }

            Spacer(Modifier.height(8.dp))
            T("Token disimpan terenkripsi di perangkat ini.", 12, color = P.mute, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            ELink("Buat token baru") { openUrl(ctx, TOKEN_URL) }
            T("oleh $DEV_NAME", 12, color = P.mute.copy(.8f), modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
        }
    }
}

@Composable
private fun LoginChip(g: G, label: String) =
    Row(
        Modifier.clip(CircleShape).background(P.fill).padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Glyph(g, P.accent, 14.dp)
        Spacer(Modifier.width(6.dp))
        T(label, 12, FontWeight.SemiBold, max = 1)
    }
