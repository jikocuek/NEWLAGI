package com.gitpush.app

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.SharedPreferences
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.graphics.Brush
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

const val APP_VER = "6.0"
const val DEV_NAME = "zychocuwek"
const val DEV_TIKTOK = "kizyei"

// =====================================================================
//  Konfigurasi tersimpan (tema, aksen, haptik, sinkron, animasi)
// =====================================================================

class Accent(val name: String, val light: Color, val dark: Color)

val Accents = listOf(
    Accent("Biru", Color(0xFF3558D4), Color(0xFF6C8CFF)),
    Accent("Ungu", Color(0xFF7C4DFF), Color(0xFFA98BFF)),
    Accent("Pink", Color(0xFFE0307A), Color(0xFFFF6FA5)),
    Accent("Merah", Color(0xFFE5392F), Color(0xFFFF6B61)),
    Accent("Oranye", Color(0xFFF07A00), Color(0xFFFFA038)),
    Accent("Hijau", Color(0xFF1FA05A), Color(0xFF4BDB8A)),
    Accent("Tosca", Color(0xFF0A9EA8), Color(0xFF45D8E2))
)

val ThemeModes = listOf("Sistem", "Terang", "Gelap", "AMOLED")

object Cfg {
    var mode by mutableIntStateOf(0)          // 0 sistem, 1 terang, 2 gelap, 3 AMOLED
    var accent by mutableIntStateOf(0)
    var haptic by mutableStateOf(true)
    var autoSync by mutableStateOf(true)
    var anim by mutableStateOf(true)
    var autoUpdate by mutableStateOf(true)
    var updateRepo by mutableStateOf("")
    var notifyUpd by mutableStateOf(true)
    var openUpdate by mutableStateOf(false)   // diset saat notifikasi diketuk (tidak disimpan)
    private var sp: SharedPreferences? = null

    fun load(ctx: Context) {
        if (sp != null) return
        val p = ctx.getSharedPreferences("gp", 0)
        sp = p
        mode = p.getInt("mode", 0).coerceIn(0, 3)
        accent = p.getInt("acc", 0).coerceIn(0, Accents.lastIndex)
        haptic = p.getBoolean("hap", true)
        autoSync = p.getBoolean("sync", true)
        anim = p.getBoolean("anim", true)
        autoUpdate = p.getBoolean("aupd", true)
        updateRepo = p.getString("urepo", "") ?: ""
        notifyUpd = p.getBoolean("nupd", true)
    }

    fun save() {
        sp?.edit()
            ?.putInt("mode", mode)?.putInt("acc", accent)
            ?.putBoolean("hap", haptic)?.putBoolean("sync", autoSync)?.putBoolean("anim", anim)
            ?.putBoolean("aupd", autoUpdate)?.putString("urepo", updateRepo)?.putBoolean("nupd", notifyUpd)
            ?.apply()
    }

    fun reset() {
        mode = 0; accent = 0; haptic = true; autoSync = true; anim = true; autoUpdate = true; updateRepo = ""; notifyUpd = true
        save()
    }
}

fun buildPal(dark: Boolean, amoled: Boolean, accentIdx: Int): Pal {
    val b = if (dark) DarkPal else LightPal
    val a = Accents[accentIdx.coerceIn(0, Accents.lastIndex)]
    val black = dark && amoled
    return Pal(
        bg = if (black) Color.Black else b.bg,
        card = if (black) Color(0xFF0F0F12) else b.card,
        ink = b.ink, mute = b.mute, rule = b.rule,
        accent = if (dark) a.dark else a.light,
        danger = b.danger, green = b.green, orange = b.orange, indigo = b.indigo,
        fill = b.fill,
        bar = if (black) Color(0xEB0F0F12) else b.bar,
        dark = dark
    )
}

// =====================================================================
//  Komponen kecil
// =====================================================================

/** Kontrol segmen ala iOS. */
@Composable
fun Segmented(options: List<String>, sel: Int, onSel: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(P.fill).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEachIndexed { i, o ->
            val on = i == sel
            val bg by animateColorAsState(
                if (on) (if (P.dark) Color(0xFF3A3F4B) else Color.White) else Color.Transparent,
                tween(200), label = "sg"
            )
            Box(
                Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(10.dp)).background(bg)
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
            val sc by animateFloatAsState(if (on) 1f else .84f, spring(dampingRatio = .6f, stiffness = 500f), label = "ac")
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
fun SettingsScreen(login: String, close: () -> Unit, onAbout: () -> Unit) {
    BackHandler { close() }
    val ctx = LocalContext.current
    val code = remember { runCatching { Updater.currentCode(ctx) }.getOrDefault(0L) }
    var showUpd by remember { mutableStateOf(false) }
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val scroll = rememberScrollState()
    val thr = with(LocalDensity.current) { 36.dp.toPx() }
    val collapsed by remember { derivedStateOf { scroll.value > thr } }
    val top = statusTop()
    Box(Modifier.fillMaxSize().background(P.bg)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(top - 20.dp))
            LargeTitle("Pengaturan", "Atur tampilan dan perilaku aplikasi")

            Group(
                header = "Tema",
                footer = "AMOLED memakai hitam pekat, hemat baterai di layar OLED.",
                modifier = Modifier.reveal(1)
            ) {
                Box(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Segmented(ThemeModes, Cfg.mode) { Cfg.mode = it; Cfg.save() }
                }
                Sep()
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    T("Warna aksen", 17, modifier = Modifier.weight(1f))
                    T(Accents[Cfg.accent].name, 15, color = P.mute, modifier = Modifier.padding(end = 16.dp))
                }
                AccentPicker()
            }

            Group(header = "Umum", modifier = Modifier.reveal(2)) {
                ToggleRow("Getaran haptik", "Getar halus saat menekan tombol", Cfg.haptic) { Cfg.haptic = it; Cfg.save() }
                Sep()
                ToggleRow("Animasi masuk", "Elemen muncul dengan efek bertahap", Cfg.anim) { Cfg.anim = it; Cfg.save() }
                Sep()
                ToggleRow("Sinkron otomatis", "Perbarui profil dan repo di latar belakang", Cfg.autoSync) { Cfg.autoSync = it; Cfg.save() }
            }

            Group(
                header = "Pembaruan",
                footer = "Mengambil rilis terbaru dari GitHub. APK baru menimpa yang lama di tempat (paket dan tanda tangan sama), jadi data dan login tidak hilang.",
                modifier = Modifier.reveal(3)
            ) {
                ListRow(
                    "Periksa pembaruan", sub = "Versi $APP_VER · build $code",
                    leading = { IconTile(G.Up, P.green) },
                    trailing = { Glyph(G.Next, P.mute.copy(.6f), 14.dp) }, onClick = { showUpd = true }
                )
                Sep(58.dp)
                FieldRow("Sumber", Cfg.updateRepo, { Cfg.updateRepo = it.trim(); Cfg.save() }, "$login/NEWLAGI", mono = true)
                Sep()
                ToggleRow("Cek otomatis", "Periksa rilis baru saat aplikasi dibuka", Cfg.autoUpdate) { Cfg.autoUpdate = it; Cfg.save() }
                Sep()
                ToggleRow("Notifikasi pembaruan", "Beri tahu saat ada versi baru, juga saat aplikasi tertutup", Cfg.notifyUpd) {
                    Cfg.notifyUpd = it; Cfg.save()
                    if (it && Build.VERSION.SDK_INT >= 33) notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                Sep(58.dp)
                ListRow(
                    "Kirim notifikasi uji", leading = { IconTile(G.Bolt, P.orange) },
                    onClick = { UpdateNotifier.notify(ctx, UpdateInfo(0L, "Contoh pembaruan", "Ini notifikasi uji.", "", 0L)) }
                )
            }

            Group(header = "Tentang", modifier = Modifier.reveal(4)) {
                ListRow(
                    "Info Developer", sub = "$DEV_NAME · TikTok @$DEV_TIKTOK",
                    leading = { IconTile(G.Info, P.orange) },
                    trailing = { Glyph(G.Next, P.mute.copy(.6f), 14.dp) }, onClick = onAbout
                )
                Sep(58.dp)
                ListRow("Versi", leading = { IconTile(G.Bolt, P.indigo) }, trailing = { T(APP_VER, 17, color = P.mute) })
            }

            Box(Modifier.reveal(5)) {
                EButton("Setel ulang pengaturan", kind = BK.Tinted) { Cfg.reset() }
            }
            Spacer(Modifier.navigationBarsPadding().height(28.dp))
        }
        TopBar("Pengaturan", collapsed, Modifier.align(Alignment.TopCenter), leading = { BackButton("Profil", close) })
        if (showUpd) UpdateSheet(login) { showUpd = false }
    }
}

// =====================================================================
//  Layar Info Developer (gaya editorial)
// =====================================================================

@Composable
fun AboutScreen(close: () -> Unit) {
    BackHandler { close() }
    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    val scroll = rememberScrollState()
    val thr = with(LocalDensity.current) { 80.dp.toPx() }
    val collapsed by remember { derivedStateOf { scroll.value > thr } }
    val top = statusTop()
    Box(Modifier.fillMaxSize().background(P.bg)) {
        Column(Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 24.dp)) {
            Spacer(Modifier.height(top + 6.dp))

            Column(Modifier.reveal(0)) {
                T("TENTANG", 12, FontWeight.Bold, P.accent, ls = 2.4f)
                Spacer(Modifier.height(10.dp))
                T("Dibuat oleh\nsatu orang,\nuntuk kamu.", 40, FontWeight.Bold, family = FontFamily.Serif, ls = -0.6f, lh = 45f)
            }
            Spacer(Modifier.height(22.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(P.ink.copy(.85f)))
            Spacer(Modifier.height(18.dp))

            Row(Modifier.reveal(1).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                AppIcon(56.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    T("GitPush", 22, FontWeight.Bold, family = FontFamily.Serif)
                    T("Versi $APP_VER", 14, color = P.mute)
                }
            }
            Spacer(Modifier.height(14.dp))
            T(
                "Push file dan folder ke GitHub langsung dari ponsel. Tanpa terminal, tanpa ribet.",
                18, FontWeight.Medium, P.ink.copy(.8f), family = FontFamily.Serif, lh = 26f,
                modifier = Modifier.reveal(2)
            )

            Spacer(Modifier.height(30.dp))
            T("DEVELOPER", 12, FontWeight.Bold, P.mute, ls = 2.4f, modifier = Modifier.padding(bottom = 10.dp))

            Row(
                Modifier.reveal(3).fillMaxWidth().glass(RoundedCornerShape(26.dp)).padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(72.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(P.accent, P.indigo))),
                    contentAlignment = Alignment.Center
                ) {
                    T("Z", 34, FontWeight.Bold, Color.White, family = FontFamily.Serif)
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    T(DEV_NAME, 26, FontWeight.Bold, family = FontFamily.Serif, ls = -0.3f, max = 1)
                    T("Developer & desainer", 14, color = P.mute)
                    Spacer(Modifier.height(6.dp))
                    T("TikTok @$DEV_TIKTOK", 14, FontWeight.SemiBold, P.accent, max = 1)
                }
            }

            Spacer(Modifier.height(20.dp))
            Box(Modifier.reveal(4)) { TikTokButton(DEV_TIKTOK) { openUrl(ctx, "https://www.tiktok.com/@$DEV_TIKTOK") } }

            Spacer(Modifier.height(26.dp))
            T(
                "© 2026 $DEV_NAME · Dibuat dengan ♥ di Indonesia", 12, color = P.mute,
                align = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.navigationBarsPadding().height(32.dp))
        }
        TopBar("Info Developer", collapsed, Modifier.align(Alignment.TopCenter), leading = { BackButton("Kembali", close) })
    }
}
