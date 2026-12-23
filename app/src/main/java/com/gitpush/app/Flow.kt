package com.gitpush.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Satu bagian di halaman Push. */
@Composable
fun PushStep(n: Int, title: String, done: Boolean, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        T("$n. $title" + if (done) "  ✓" else "", 16, FontWeight.SemiBold, if (done) P.accent else P.ink)
        content()
    }
}

/** Ubin pemilih sumber file. */
@Composable
fun SourceTile(g: G, title: String, sub: String, modifier: Modifier = Modifier, onClick: () -> Unit) =
    Column(modifier.pressable(onClick = onClick).glass(RoundedCornerShape(rad(14))).padding(14.dp)) {
        IconTile(g, P.accent, 36.dp)
        Spacer(Modifier.height(10.dp))
        T(title, 15, FontWeight.SemiBold, max = 1)
        T(sub, 12, color = P.mute, max = 2, lh = 16f)
    }
