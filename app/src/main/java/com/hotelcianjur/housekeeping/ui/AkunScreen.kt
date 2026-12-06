@file:OptIn(ExperimentalMaterial3Api::class)

package com.hotelcianjur.housekeeping.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hotelcianjur.housekeeping.AppViewModel

@Composable
fun AkunScreen(vm: AppViewModel) {
    val c = Hoci.colors
    val s = vm.session
    val uri = LocalUriHandler.current
    var confirmLogout by remember { mutableStateOf(false) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Avatar(s?.username ?: "", 72.dp, c.gold, c.onGold)
                    Text(s?.username ?: "", style = MaterialTheme.typography.titleLarge)
                    if (s?.isAdmin == true) Pill("Admin", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                    else Pill("Staf housekeeping", c.successSoft, c.success)
                    Text(
                        "Semua barang masuk, keluar, dan distribusi kamar yang kamu catat tersimpan atas nama ${s?.username ?: "kamu"}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Cara pakai", style = MaterialTheme.typography.titleMedium)
                    Step("Gudang", "Tap + atau − untuk catat 1 pcs cepat (ada tombol Batal). Tap kartu barang untuk catat banyak sekaligus, lalu simpan dari bar di bawah.")
                    Step("Kamar", "Isi nomor kamar, pilih barang dan jumlah, lalu Tambahkan kamar. Tap Salin untuk membuat kamar lain dengan isi sama (bisa banyak sekaligus, mis. 101-105). Stok baru berkurang setelah Catat.")
                    Step("Riwayat", "Pantau rekap harian. Filter per petugas supaya ketahuan siapa yang menginput.")
                    Step("Tarik layar", "Tarik ke bawah di layar mana pun untuk muat ulang data.")
                }
            }
        }

        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Menemukan bug atau error?", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Kirim pesan langsung ke Instagram kami.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    BigOutlinedButton("DM @shann.ood", { uri.openUri("https://instagram.com/shann.ood") }, icon = Icons.Rounded.Send)
                }
            }
        }

        item {
            BigOutlinedButton("Keluar dari akun", { confirmLogout = true }, icon = Icons.AutoMirrored.Rounded.Logout, danger = true)
        }
        item {
            Text(
                "HOCI Housekeeping · Versi 2.0.0",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            )
        }
    }

    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            title = { Text("Keluar dari akun?") },
            text = { Text("Daftar yang belum dicatat di HP ini akan hilang.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmLogout = false
                    vm.logout()
                }) { Text("Keluar", color = c.danger) }
            },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text("Batal") } },
        )
    }
}

@Composable
private fun Step(title: String, body: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("•", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
