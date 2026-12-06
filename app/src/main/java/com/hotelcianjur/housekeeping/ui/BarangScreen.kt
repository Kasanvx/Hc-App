@file:OptIn(ExperimentalMaterial3Api::class)

package com.hotelcianjur.housekeeping.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.hotelcianjur.housekeeping.AppViewModel
import com.hotelcianjur.housekeeping.data.Item

@Composable
fun BarangScreen(vm: AppViewModel) {
    val c = Hoci.colors
    val admin = vm.session?.isAdmin == true
    var nama by rememberSaveable { mutableStateOf("") }
    var toDelete by remember { mutableStateOf<Item?>(null) }
    val add = {
        if (nama.isNotBlank()) vm.addItem(nama) { nama = "" }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (admin) {
            item {
                SoftCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Tambah jenis barang", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = nama,
                            onValueChange = { nama = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Nama jenis barang baru") },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { add() }),
                            shape = RoundedCornerShape(14.dp),
                        )
                        BigButton("Tambah jenis barang", { add() }, enabled = nama.isNotBlank(), icon = Icons.Rounded.AddCircle)
                    }
                }
            }
        } else {
            item {
                Text(
                    "Hanya admin yang bisa menambah atau menghapus jenis barang.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }

        item { SectionTitle("Daftar jenis barang (${vm.items.size})") }

        if (vm.items.isEmpty()) {
            item { SoftCard(Modifier.fillMaxWidth()) { EmptyState(Icons.Rounded.Category, "Belum ada jenis barang", "Tambahkan jenis barang pertama.") } }
        }
        items(vm.items, key = { it.id }) { item ->
            SoftCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Rounded.Inventory2, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp)) }
                    Column(Modifier.weight(1f)) {
                        Text(item.nama, style = MaterialTheme.typography.titleSmall)
                        Text("Stok ${item.stok}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (admin) {
                        IconButton(onClick = { toDelete = item }) { Icon(Icons.Rounded.Delete, "Hapus", tint = c.danger) }
                    }
                }
            }
        }
    }

    val target = toDelete
    if (target != null) {
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Hapus jenis barang?") },
            text = { Text("\"${target.nama}\" akan dihapus dari daftar. Riwayat transaksi tetap tersimpan.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteItem(target)
                    toDelete = null
                }) { Text("Hapus", color = c.danger) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Batal") } },
        )
    }
}
