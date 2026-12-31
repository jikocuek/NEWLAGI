package com.gitpush.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun Welcome(onDone: () -> Unit) {
    Column(Modifier.fillMaxSize().background(P.bg).statusBarsPadding().navigationBarsPadding().padding(28.dp)) {
        Spacer(Modifier.weight(1f))
        AppIcon(72.dp)
        Spacer(Modifier.height(28.dp))
        T("Kirim file ke GitHub dari HP", 30, FontWeight.Bold, P.ink, max = 3)
        Spacer(Modifier.height(12.dp))
        T("Pilih file, folder, atau ZIP. Semuanya masuk dalam satu commit.", 15, color = P.mute, max = 4)
        Spacer(Modifier.weight(1f))
        Box(
            Modifier.fillMaxWidth().height(52.dp).clip(RoundedCornerShape(16.dp)).background(P.accent)
                .pressable(onClick = onDone),
            contentAlignment = Alignment.Center
        ) { T("Mulai", 16, FontWeight.Bold, if (P.dark) Color(0xFF0F1113) else Color.White, max = 1) }
    }
}
