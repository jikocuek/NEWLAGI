package com.gitpush.app

import androidx.compose.animation.core.spring
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Pola token GitHub: klasik (ghp_, gho_, ghu_) dan fine-grained (github_pat_). */
private val TOKEN_RX = Regex("(?<![A-Za-z0-9_])(gh[pou]_[A-Za-z0-9]{36,}|github_pat_[A-Za-z0-9_]{50,})")

@Composable
fun Login(
    loading: Boolean,
    err: String,
    onRetry: (() -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    onLogin: (String) -> Unit
) {
    var t by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }

    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val src = remember { MutableInteractionSource() }
    val focused by src.collectIsFocusedAsState()
    val borderCol by animateColorAsState(
        when {
            err.isNotEmpty() -> P.danger.copy(0.85f)
            focused -> P.accent
            else -> P.rule
        },
        tween(200, easing = IosEase),
        label = "lf"
    )
    val shake = remember { Animatable(0f) }

    LaunchedEffect(err) {
        if (err.isNotEmpty() && Cfg.anim) {
            if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            listOf(-10f, 10f, -7f, 7f, -3f, 0f).forEach { target ->
                shake.animateTo(target, tween(42))
            }
        }
    }

    // Auto-deteksi token dari papan klip setiap kali jendela kembali fokus
    val focusedWindow = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(focusedWindow) {
        if (!focusedWindow || t.isNotEmpty()) return@LaunchedEffect
        val text = runCatching { clip.getText()?.text }.getOrNull() ?: return@LaunchedEffect
        val skip = ctx.getSharedPreferences("gp", 0).getInt("skip", 0)
        val saved = Vault.accounts(ctx.getSharedPreferences("gp", 0)).values
        TOKEN_RX.find(text)?.let {
            if (it.value.hashCode() != skip && it.value !in saved) {
                t = it.value
                found = true
            }
        }
    }

    val scroll = rememberScrollState()
    val guideRot by animateFloatAsState(if (showGuide) 90f else 0f, tween(220, easing = IosEase), label = "gr")

    val enter = remember { Animatable(if (Cfg.anim) 0f else 1f) }
    LaunchedEffect(Unit) { enter.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = 90f)) }

    Box(Modifier.fillMaxSize()) {
        Aurora(Modifier.fillMaxSize())

        Column(
            Modifier.fillMaxSize().graphicsLayer {
                alpha = enter.value.coerceIn(0f, 1f); translationY = (1f - enter.value) * 90.dp.toPx()
            }.statusBarsPadding().navigationBarsPadding().imePadding()
                .rubberBand().verticalScroll(scroll)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tombol batal di atas bila menambah akun kedua
            if (onCancel != null) {
                Box(Modifier.fillMaxWidth()) {
                    BackButton("Batal") { onCancel() }
                }
            } else {
                Spacer(Modifier.height(14.dp))
            }

            Spacer(Modifier.height(12.dp))
            LogoHero(112.dp, showHalo = true)
            Spacer(Modifier.height(22.dp))

            // Judul & subtitle
            Column(Modifier.fillMaxWidth().reveal(1), horizontalAlignment = Alignment.CenterHorizontally) {
                T(
                    if (onCancel != null) "Tambah Akun GitHub" else "Masuk ke Push",
                    30, FontWeight.ExtraBold, ls = -0.8f, align = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                T(
                    "Hubungkan Personal Access Token untuk mulai push file, folder, dan ZIP dari HP.",
                    14, color = P.mute, lh = 20f, align = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }

            Spacer(Modifier.height(22.dp))

            // Kartu auth utama
            Column(
                Modifier.reveal(2).fillMaxWidth()
                    .graphicsLayer { translationX = shake.value.dp.toPx() }
                    .glass(RoundedCornerShape(rad(24)), strong = true)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconTile(G.Lock, P.accent, 30.dp, filled = true)
                        Spacer(Modifier.width(10.dp))
                        T("Token GitHub", 15, FontWeight.Bold)
                    }
                    Row(
                        Modifier.clip(CircleShape)
                            .background(P.green.copy(0.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(P.green))
                        Spacer(Modifier.width(5.dp))
                        T("AES Lokal", 10, FontWeight.Bold, P.green, max = 1)
                    }
                }

                // Banner deteksi otomatis clipboard
                AnimatedVisibility(
                    found && t.isNotEmpty() && err.isEmpty(),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(P.green.copy(0.12f))
                            .border(0.8.dp, P.green.copy(0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Glyph(G.Check, P.green, 15.dp)
                        Spacer(Modifier.width(8.dp))
                        T("Token terdeteksi dari papan klip & sudah diisi.", 12, FontWeight.SemiBold, P.green, modifier = Modifier.weight(1f))
                    }
                }

                // Field token dengan tombol hapus inline
                val fieldShape = RoundedCornerShape(rad(14))
                Row(
                    Modifier.fillMaxWidth()
                        .clip(fieldShape)
                        .background(P.fill)
                        .border(1.4.dp, borderCol, fieldShape)
                        .padding(start = 14.dp, end = 8.dp, top = 4.dp, bottom = 4.dp)
                        .heightIn(min = 52.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
                        if (t.isEmpty()) T("ghp_xxxxxxxxxxxx", 15, color = P.mute.copy(0.55f), family = Mono, max = 1)
                        BasicTextField(
                            value = t,
                            onValueChange = { t = it.trim(); found = false },
                            singleLine = true,
                            interactionSource = src,
                            textStyle = TextStyle(color = P.ink, fontSize = 15.sp, fontFamily = Mono),
                            cursorBrush = SolidColor(P.accent),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { if (!loading && t.isNotBlank()) onLogin(t) }
                            ),
                            visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (t.isNotEmpty() && !loading) {
                        Box(
                            Modifier.size(30.dp).clip(CircleShape)
                                .background(P.mute.copy(0.18f))
                                .pressable(scale = 0.9f) { t = ""; found = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Glyph(G.Plus, P.mute, 13.dp, modifier = Modifier.graphicsLayer { rotationZ = 45f })
                        }
                    }
                }

                // Aksi cepat: Tempel & Tampilkan
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionPill("Tempel token", Modifier.weight(1f)) {
                        clip.getText()?.let {
                            t = it.text.trim()
                            found = false
                            if (Cfg.haptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                    ActionPill(if (show) "Sembunyikan" else "Tampilkan", Modifier.weight(1f)) {
                        show = !show
                    }
                }

                // Banner error
                AnimatedVisibility(
                    err.isNotEmpty(),
                    enter = expandVertically(tween(220, easing = IosEase)) + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(P.danger.copy(0.12f))
                            .border(0.8.dp, P.danger.copy(0.32f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Glyph(G.Info, P.danger, 16.dp)
                        Spacer(Modifier.width(8.dp))
                        T(err, 12, FontWeight.Medium, P.danger, lh = 17f, modifier = Modifier.weight(1f))
                    }
                }

                AnimatedVisibility(loading, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Loader(Modifier.fillMaxWidth())
                        T("Memverifikasi kredensial dengan GitHub…", 12, color = P.mute, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }

                GradientButton(
                    text = if (loading) "Memeriksa…" else "Masuk ke Akun",
                    enabled = !loading && t.isNotBlank(),
                    glyph = if (loading) G.Bolt else G.Next
                ) { onLogin(t) }

                if (onRetry != null && !loading) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        ELink("Coba lagi dengan token tersimpan", size = 13) { onRetry() }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Akun tersimpan (switch cepat)
            if (onCancel == null && !loading && Accounts.names.isNotEmpty()) {
                Column(Modifier.fillMaxWidth().reveal(3), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    T("Akun tersimpan", 12, FontWeight.SemiBold, P.mute, modifier = Modifier.padding(start = 4.dp))
                    Accounts.names.forEach { name ->
                        Row(
                            Modifier.fillMaxWidth()
                                .glass(RoundedCornerShape(rad(16)), strong = true)
                                .pressable(scale = 0.98f) { Accounts.switch(name) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(34.dp).clip(CircleShape).background(P.accent.copy(0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                T(name.take(1).uppercase(), 14, FontWeight.Bold, P.accent)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                T("@$name", 15, FontWeight.Bold, max = 1)
                                T("Ketuk untuk masuk cepat", 12, color = P.mute, max = 1)
                            }
                            Glyph(G.Next, P.mute, 15.dp)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            // Panduan ringkas pembuatan token (collapsible)
            Column(
                Modifier.reveal(4).fillMaxWidth()
                    .glass(RoundedCornerShape(rad(18)), strong = true)
            ) {
                Row(
                    Modifier.fillMaxWidth()
                        .pressable(hl = true) { showGuide = !showGuide }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Glyph(G.Info, P.accent, 18.dp)
                    Spacer(Modifier.width(10.dp))
                    T("Cara membuat token GitHub", 14, FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    Glyph(G.Next, P.mute, 14.dp, modifier = Modifier.graphicsLayer { rotationZ = guideRot })
                }
                AnimatedVisibility(
                    showGuide,
                    enter = expandVertically(tween(240, easing = IosEase)) + fadeIn(),
                    exit = shrinkVertically(tween(200, easing = IosEase)) + fadeOut()
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Sep(0.dp)
                        GuideStep("1", "Ketuk \"Buat token di GitHub\" di bawah (scope otomatis terisi).")
                        GuideStep("2", "Gulir ke bawah lalu pilih Generate token.")
                        GuideStep("3", "Salin tokennya, lalu kembali ke Push — token terisi otomatis.")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Tombol buka halaman token GitHub
            EButton("Buat token di GitHub ↗", kind = BK.Tinted, modifier = Modifier.reveal(5).fillMaxWidth()) {
                openUrl(ctx, TOKEN_URL)
            }

            Spacer(Modifier.height(18.dp))
            T(
                "Token hanya disimpan terenkripsi di perangkat ini.\nPush v$APP_VER · oleh $DEV_NAME",
                12, color = P.mute.copy(0.75f), align = TextAlign.Center, lh = 18f,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun ActionPill(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(12.dp))
            .background(P.fill)
            .border(0.7.dp, P.rule, RoundedCornerShape(12.dp))
            .pressable(scale = 0.96f, onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        T(label, 13, FontWeight.SemiBold, P.ink, max = 1)
    }
}

@Composable
private fun GuideStep(n: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            Modifier.size(20.dp).clip(CircleShape).background(P.accent.copy(0.16f)),
            contentAlignment = Alignment.Center
        ) {
            T(n, 11, FontWeight.Bold, P.accent)
        }
        Spacer(Modifier.width(10.dp))
        T(text, 13, color = P.mute, lh = 18f, modifier = Modifier.weight(1f))
    }
}
