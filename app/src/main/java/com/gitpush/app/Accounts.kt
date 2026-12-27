package com.gitpush.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Daftar akun yang tersimpan. Aksinya diisi oleh Root. */
object Accounts {
    var names by mutableStateOf(listOf<String>())
    var add: () -> Unit = {}
    var switch: (String) -> Unit = {}
    var remove: (String) -> Unit = {}
}

/** Kartu di Profil: ganti, tambah, dan hapus akun. */
@Composable
fun AccountsGroup(current: String) {
    Group(header = "Akun", footer = "Ketuk akun untuk beralih.") {
        Accounts.names.forEach { name ->
            val on = name.equals(current, ignoreCase = true)
            ListRow(
                "@$name", sub = if (on) "Sedang dipakai" else null,
                leading = { IconTile(G.Person, if (on) P.green else P.indigo) },
                trailing = {
                    if (on) Glyph(G.Check, P.green, 18.dp)
                    else ELink("Hapus", P.danger) { Accounts.remove(name) }
                },
                onClick = if (on) null else ({ Accounts.switch(name) })
            )
            Sep(58.dp)
        }
        Box(Modifier.fillMaxWidth().pressable(hl = true) { Accounts.add() }.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
            T("Tambah akun", 16, FontWeight.SemiBold, P.accent)
        }
    }
}
