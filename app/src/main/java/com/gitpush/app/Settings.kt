package com.gitpush.app

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.SharedPreferences
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.border
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

const val APP_VER = "10.2"
const val DEV_NAME = "zychocuwek"
const val DEV_TIKTOK = "kizyei"

// =====================================================================
//  Konfigurasi tersimpan (tema, aksen, haptik, sinkron, animasi)
// =====================================================================

/** Urutan: isian pengguna, repo yang membangun APK ini, lalu <login>/NEWLAGI. */
fun updateSource(custom: String, login: String) = custom.ifBlank { BuildConfig.UPDATE_REPO.ifBlank { "${Cfg.owner.ifBlank { login }}/NEWLAGI" } }

class Accent(val name: String, val light: Color, val dark: Color, val pairLight: Color = light, val pairDark: Color = dark)

val Accents = listOf(
    Accent("Zamrud", Color(0xFF009B72), Color(0xFF10E89E), Color(0xFF0088B8), Color(0xFF00C8FF)),
    Accent("Biru", Color(0xFF0A6BFF), Color(0xFF3898FF), Color(0xFF009CB8), Color(0xFF28D6FF)),
    Accent("Tosca", Color(0xFF0096A6), Color(0xFF2CE0EC), Color(0xFF008E6B), Color(0xFF10E89E)),
    Accent("Hijau", Color(0xFF199B55), Color(0xFF3FE08A), Color(0xFF0E8E9E), Color(0xFF24D3DF)),
    Accent("Oranye", Color(0xFFE86F00), Color(0xFFFFA038), Color(0xFFD94A2A), Color(0xFFFF7252)),
    Accent("Pink", Color(0xFFD82E74), Color(0xFFFF6BA3), Color(0xFFEB5757), Color(0xFFFF9070)),
    Accent("Merah", Color(0xFFDC362E), Color(0xFFFF6B61), Color(0xFFE67700), Color(0xFFFFA94D)),
    Accent("Indigo", Color(0xFF3B5BDB), Color(0xFF748FFC), Color(0xFF0C8599), Color(0xFF3BC9DB))
)

val ThemeModes = listOf("Sistem", "Terang", "Gelap", "AMOLED")

object Cfg {
    var mode by mutableIntStateOf(0)          // 0 sistem, 1 terang, 2 gelap, 3 AMOLED
    var accent by mutableIntStateOf(0)
    var style by mutableIntStateOf(0)         // 0 Modern, 1 Glass, 2 Clay
    var haptic by mutableStateOf(true)
    var autoSync by mutableStateOf(true)
    var anim by mutableStateOf(true)
    var autoUpdate by mutableStateOf(true)
    var updateRepo by mutableStateOf("")
    var owner = ""            // akun pertama, sumber pembaruan bawaan
    var notifyUpd by mutableStateOf(true)
    var openUpdate by mutableStateOf(false)   // diset saat notifikasi diketuk (tidak disimpan)
    private var sp: SharedPreferences? = null

    fun load(ctx: Context) {
        if (sp != null) return
        val p = ctx.getSharedPreferences("gp", 0)
        sp = p
        owner = p.getString("uowner", null) ?: p.getString("login", "") ?: ""
        mode = p.getInt("mode", 0).coerceIn(0, 3)
        accent = p.getInt("acc", 0).coerceIn(0, Accents.lastIndex)
        style = p.getInt("sty2", 0).coerceIn(0, 2)
        haptic = p.getBoolean("hap", true)
        autoSync = p.getBoolean("sync", true)
        anim = p.getBoolean("anim", true)
        autoUpdate = p.getBoolean("aupd", true)
        updateRepo = p.getString("urepo", "") ?: ""
        notifyUpd = p.getBoolean("nupd", true)
    }

    fun save() {
        sp?.edit()
            ?.putInt("mode", mode)?.putInt("acc", accent)?.putInt("sty2", style)
            ?.putBoolean("hap", haptic)?.putBoolean("sync", autoSync)?.putBoolean("anim", anim)
            ?.putBoolean("aupd", autoUpdate)?.putString("urepo", updateRepo)?.putBoolean("nupd", notifyUpd)
            ?.apply()
    }

    fun reset() {
        mode = 0; accent = 0; style = 0; haptic = true; autoSync = true; anim = true; autoUpdate = true; updateRepo = ""; notifyUpd = true
        save()
    }
}

val StyleNames = listOf("Modern", "Glass", "Clay")

fun buildPal(dark: Boolean, amoled: Boolean, accentIdx: Int, style: Int = 0): Pal {
    val a = Accents[accentIdx.coerceIn(0, Accents.lastIndex)]
    val accent = if (dark) a.dark else a.light
    val indigo = if (dark) a.pairDark else a.pairLight
    val ink = if (dark) Color(0xFFF2F6F8) else Color(0xFF0E171D)
    val bg = when {
        dark && amoled -> Color.Black
        style == 1 -> if (dark) Color(0xFF070D14) else Color(0xFFEAF2F4)
        style == 2 -> if (dark) Color(0xFF141D26) else Color(0xFFEBF2F0)
        else -> if (dark) Color(0xFF070B0F) else Color(0xFFF4F7F6)
    }
    val card = when (style) {
        1 -> if (dark) Color(0x18FFFFFF) else Color(0x9EFFFFFF)
        2 -> if (dark) Color(0xFF1A2530) else Color(0xFFFAFCFB)
        else -> if (dark) Color(0xFF10171F) else Color.White
    }
    return Pal(
        bg = bg, card = card, ink = ink,
        mute = if (dark) Color(0xFF8396A3) else Color(0xFF5D6E79),
        rule = if (dark) Color.White.copy(0.09f) else ink.copy(0.09f),
        accent = accent,
        danger = if (dark) Color(0xFFFF5A52) else Color(0xFFD92D20),
        green = if (dark) Color(0xFF10E89E) else Color(0xFF009B72),
        orange = if (dark) Color(0xFFFFA938) else Color(0xFFD97706),
        indigo = indigo,
        fill = if (dark) Color(0x2890A4B4) else Color(0x160E171D),
        bar = bg.copy(alpha = 0.92f),
        dark = dark, style = style, font = Jk, head = Jk
    )
}

/** Tiga kartu pratinjau untuk memilih tema. */
@Composable
fun ThemePicker() {
    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        StyleNames.forEachIndexed { i, name ->
            val on = Cfg.style == i
            val p = buildPal(P.dark, Cfg.mode == 3, Cfg.accent, i)
            val shape = RoundedCornerShape(if (i == 2) 24.dp else 16.dp)
            Column(Modifier.weight(1f).pressable(scale = 0.94f) { Cfg.style = i; Cfg.save() }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.fillMaxWidth().height(104.dp).clip(shape)
                        .background(if (i == 1) Brush.linearGradient(listOf(p.accent.copy(0.65f), p.indigo.copy(0.65f))) else Brush.linearGradient(listOf(p.bg, p.bg)))
                        .border(if (on) 2.dp else 1.dp, if (on) P.accent else P.rule, shape).padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val inner = RoundedCornerShape(if (i == 2) 20.dp else 11.dp)
                    Box(
                        Modifier.fillMaxWidth().height(58.dp).then(if (i == 2) Modifier.shadow(8.dp, inner) else Modifier)
                            .clip(inner).background(p.card)
                            .border(if (i == 2) 2.dp else 1.dp, Color.White.copy(if (i == 0) 0.1f else 0.45f), inner)
                    )
                    if (on) Glyph(G.Check, p.accent, 22.dp)
                }
                Spacer(Modifier.height(6.dp))
                T(name, 13, if (on) FontWeight.Bold else FontWeight.Medium, if (on) P.ink else P.mute, max = 1)
            }
        }
    }
}

// =====================================================================
//  Komponen kecil
// =====================================================================

/** Kontrol segmen ala iOS. */
@Composable
fun Segmented(options: List<String>, sel: Int, onSel: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(rad(12))).background(P.fill).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEachIndexed { i, o ->
            val on = i == sel
            val bg by animateColorAsState(
                if (on) (if (P.dark) Color(0xFF3A3F4B) else Color.White) else Color.Transparent,
                tween(180, easing = FastOutSlowInEasing), label = "sg"
            )
            Box(
                Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(rad(10))).background(bg)
                    .pressable(scale = .96f) { onSel(i) },
                contentAlignment = Alignment.Center
            ) {
                T(o, 13, if (on) FontWeight.SemiBold else FontWeight.Medium, if (on) P.ink else P.mute, max = 1)
            }
        }
    }
}

@Composable
fun AccentPicker() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
    ) {
        Accents.forEachIndexed { i, a ->
            val on = Cfg.accent == i
            val sc by animateFloatAsState(if (on) 1f else .86f, spring(dampingRatio = .82f, stiffness = 360f), label = "ac")
            Box(
                Modifier.size(34.dp).graphicsLayer { scaleX = sc; scaleY = sc }
                    .clip(CircleShape).background(if (P.dark) a.dark else a.light)
                    .pressable(scale = .9f) { Cfg.accent = i; Cfg.save() },
                contentAlignment = Alignment.Center
            ) {
                if (on) Glyph(G.Check, Color.White, 18.dp)
            }
        }
    }
}

// =====================================================================
//  Layar Pengaturan
// =====================================================================

@Composable
fun SettingsScreen(login: String, close: () -> Unit, onAbout: () -> Unit, onUpdate: () -> Unit) {
    BackHandler { close() }
    val ctx = LocalContext.current
    val code = remember { runCatching { Updater.currentCode(ctx) }.getOrDefault(0L) }
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val scroll = rememberScrollState()
    val thr = with(LocalDensity.current) { 36.dp.toPx() }
    val collapsed by remember { derivedStateOf { scroll.value > thr } }
    val top = statusTop()
    Box(Modifier.fillMaxSize().themedBg()) {
        Column(
            Modifier.fillMaxSize().rubberBand().verticalScroll(scroll).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(top - 20.dp))
            LargeTitle("Pengaturan", "Tampilan, perilaku, dan pembaruan")

            // —— Tema & Aksen ——
            Group(
                header = "Tema",
                footer = "AMOLED memakai hitam pekat, hemat baterai di layar OLED.",
                modifier = Modifier.reveal(1)
            ) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Segmented(ThemeModes, Cfg.mode) { Cfg.mode = it; Cfg.save() }
                }
                Sep()
                Row(
                    Modifier.fillMaxWidth().padding(start = 16.dp, top = 10.dp, end = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    T("Warna aksen", 16, FontWeight.Medium, modifier = Modifier.weight(1f))
                    T(Accents[Cfg.accent].name, 14, color = P.mute)
                }
                AccentPicker()
            }

            // —— Gaya tampilan ——
            Group(
                header = "Pilihan tema",
                footer = when (Cfg.style) {
                    1 -> "Glassmorphism: kartu kaca tembus pandang di atas warna bergradasi."
                    2 -> "Claymorphism: bentuk empuk dan timbul seperti tanah liat."
                    else -> "iOS: bersih dan lembut dengan sudut membulat."
                },
                modifier = Modifier.reveal(2)
            ) { ThemePicker() }

            // —— Umum ——
            Group(header = "Umum", modifier = Modifier.reveal(3)) {
                ToggleRow("Getaran haptik", "Getar halus saat menekan tombol", Cfg.haptic) { Cfg.haptic = it; Cfg.save() }
                Sep()
                ToggleRow("Animasi & efek gerak", "Motion grafik, efek kartu, dan animasi masuk", Cfg.anim) { Cfg.anim = it; Cfg.save() }
                Sep()
                ToggleRow("Sinkron otomatis", "Perbarui profil dan repo di latar belakang", Cfg.autoSync) { Cfg.autoSync = it; Cfg.save() }
            }

            Box(Modifier.reveal(6).padding(top = 4.dp)) {
                EButton("Setel ulang pengaturan", kind = BK.Tinted) { Cfg.reset() }
            }
            Spacer(Modifier.navigationBarsPadding().height(28.dp))
        }
        TopBar("Pengaturan", collapsed, Modifier.align(Alignment.TopCenter), leading = { BackButton("Profil", close) })
    }
}

// =====================================================================
//  Layar Info Developer (gaya editorial)
// =====================================================================

@Composable
fun AboutScreen(close: () -> Unit) {
    BackHandler { close() }
    val ctx = LocalContext.current
    val code = remember { runCatching { Updater.currentCode(ctx) }.getOrDefault(0L) }
    val scroll = rememberScrollState()
    val thr = with(LocalDensity.current) { 120.dp.toPx() }
    val collapsed by remember { derivedStateOf { scroll.value > thr } }
    val top = statusTop()
    Box(Modifier.fillMaxSize().themedBg()) {
        Column(
            Modifier.fillMaxSize().rubberBand().verticalScroll(scroll).padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(top))
            Column(Modifier.reveal(0), horizontalAlignment = Alignment.CenterHorizontally) {
                AppIcon(104.dp)
                Spacer(Modifier.height(14.dp))
                T("Push", 32, FontWeight.ExtraBold, ls = -0.8f)
                T("Versi $APP_VER · build $code", 14, color = P.mute)
                Spacer(Modifier.height(10.dp))
                T("Push file dan folder ke GitHub langsung dari ponsel.", 15, color = P.mute, align = TextAlign.Center, lh = 22f)
            }
            Group(header = "Apa yang baru di $APP_VER", modifier = Modifier.reveal(1)) { NewList(WHATS_NEW) }
            Group(header = "Tentang", modifier = Modifier.reveal(2)) {
                T("Push mengirim file, folder, atau ZIP dari HP ke repository GitHub dalam satu commit, tanpa komputer. Token tersimpan terenkripsi di perangkat.",
                    15, lh = 22f, modifier = Modifier.fillMaxWidth().padding(16.dp))
            }
            Group(header = "Fitur", modifier = Modifier.reveal(3)) {
                ListRow("Push file, folder, dan ZIP", leading = { IconTile(G.Up, P.accent) })
                Sep(58.dp)
                ListRow("Pratinjau perubahan dan mode sinkron", leading = { IconTile(G.Doc, P.green) })
                Sep(58.dp)
                ListRow("Kelola repo dan branch", leading = { IconTile(G.Folder, P.accent) })
                Sep(58.dp)
                ListRow("Pantau build GitHub Actions", leading = { IconTile(G.Bolt, P.orange) })
            }
            Box(Modifier.reveal(2)) { TikTokButton(DEV_TIKTOK) { openUrl(ctx, "https://www.tiktok.com/@$DEV_TIKTOK") } }
            T("© 2026 $DEV_NAME · Dibuat di Indonesia", 12, color = P.mute, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.navigationBarsPadding().height(32.dp))
        }
        TopBar("Tentang Aplikasi", collapsed, Modifier.align(Alignment.TopCenter), leading = { BackButton("Kembali", close) })
    }
}

val WHATS_NEW = listOf(
    "Logo baru Push dengan animasi Kinetic Ascent",
    "Layar loading APK, Welcome 4 halaman & Login baru",
    "Transisi halaman, tab bar meluncur & scroll lebih mulus",
    "Beranda & daftar repo dengan tema obsidian-emerald baru"
)

/** Daftar poin perubahan, dipakai halaman Tentang dan Pembaruan. */
@Composable
fun NewList(items: List<String>) =
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.forEach {
            Row {
                Glyph(G.Check, P.accent, 16.dp)
                Spacer(Modifier.width(12.dp))
                T(it, 15, lh = 20f, modifier = Modifier.weight(1f))
            }
        }
    }

/** Pengaturan pembaruan, tampil di halaman Pembaruan (bukan di Pengaturan). */
@Composable
fun UpdatePrefs(login: String) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val notifPerm = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) {}
            Group(
                header = "Atur pembaruan",
                footer = "APK baru menimpa yang lama di tempat (paket & tanda tangan sama). Data dan login tetap aman.",
                modifier = Modifier
            ) {
                FieldRow("Sumber", Cfg.updateRepo, { Cfg.updateRepo = it.trim(); Cfg.save() }, updateSource("", login), mono = true)
                Sep()
                ToggleRow("Cek otomatis", "Periksa rilis baru saat aplikasi dibuka", Cfg.autoUpdate) {
                    Cfg.autoUpdate = it; Cfg.save()
                }
                Sep()
                ToggleRow("Notifikasi pembaruan", "Beri tahu saat ada versi baru, juga saat aplikasi tertutup", Cfg.notifyUpd) {
                    Cfg.notifyUpd = it; Cfg.save()
                    if (it && Build.VERSION.SDK_INT >= 33) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                Sep(58.dp)
                ListRow(
                    "Kirim notifikasi uji",
                    leading = { IconTile(G.Bolt, P.orange) },
                    onClick = {
                        if (!UpdateNotifier.notify(ctx, UpdateInfo(0L, "Contoh pembaruan", "Ini notifikasi uji.", "", 0L))) {
                            // diblokir: buka pengaturan notifikasi aplikasi
                            ctx.startActivity(android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, ctx.packageName))
                        }
                    }
                )
            }
}
