@file:OptIn(ExperimentalMaterial3Api::class)

package com.hotelcianjur.housekeeping.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.KingBed
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hotelcianjur.housekeeping.AppViewModel
import com.hotelcianjur.housekeeping.RoomGroup
import com.hotelcianjur.housekeeping.roomGroups
import com.hotelcianjur.housekeeping.util.formatJam
import com.hotelcianjur.housekeeping.util.fmtHariPendek
import com.hotelcianjur.housekeeping.util.todayStart
import kotlinx.coroutines.launch

@Composable
fun KamarScreen(vm: AppViewModel) {
    val c = Hoci.colors
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var qty by rememberSaveable { mutableStateOf("1") }
    var expanded by remember { mutableStateOf(false) }

    val selected = vm.items.firstOrNull { it.id == selectedId } ?: vm.items.firstOrNull()
    val groups = remember(vm.txs) { roomGroups(vm.txs) }
    val nomor = vm.roomNumber.trim()

    LazyColumn(
        Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Rounded.KingBed, null, tint = MaterialTheme.colorScheme.primary) }
                        Column {
                            Text("Barang keluar kamar", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Stok gudang otomatis berkurang",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    OutlinedTextField(
                        value = vm.roomNumber,
                        onValueChange = { vm.roomNumber = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Nomor / nama kamar") },
                        placeholder = { Text("101, 205, Suite A") },
                        shape = RoundedCornerShape(14.dp),
                    )
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = selected?.let { "${it.nama} (stok ${it.stok})" } ?: "Belum ada data barang",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih barang") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            vm.items.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text("${opt.nama}  ·  stok ${opt.stok}") },
                                    onClick = {
                                        selectedId = opt.id
                                        expanded = false
                                    },
                                )
                            }
                        }
                    }
                    QuickChips(listOf(1, 5, 10, 50, 100)) { qty = it.toString() }
                    QtyStepper(qty, { qty = it }, "Jumlah keluar")
                    BigOutlinedButton(
                        text = "Tambahkan ke daftar kamar",
                        icon = Icons.Rounded.AddCircle,
                        onClick = {
                            val sel = selected
                            val n = qty.toIntOrNull() ?: 0
                            if (sel != null && n >= 1) {
                                vm.addRoom(sel, n)
                                qty = "1"
                            }
                        },
                    )
                }
            }
        }

        item {
            AnimatedVisibility(visible = vm.roomQueue.isNotEmpty()) {
                SoftCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                if (nomor.isNotEmpty()) "Daftar barang · Kamar $nomor" else "Daftar barang kamar",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = { vm.roomQueue.clear() }) { Text("Hapus semua") }
                        }
                        vm.roomQueue.toList().forEachIndexed { idx, e ->
                            Row(
                                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(e.nama, style = MaterialTheme.typography.titleSmall)
                                    Text("Keluar untuk kamar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                FilledTonalIconButton(onClick = { vm.roomDec(idx) }) { Icon(Icons.Rounded.Remove, "Kurangi") }
                                Text("${e.jumlah}", Modifier.width(30.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
                                FilledTonalIconButton(onClick = { vm.roomInc(idx) }) { Icon(Icons.Rounded.Add, "Tambah") }
                                IconButton(onClick = { vm.roomRemove(idx) }) { Icon(Icons.Rounded.Close, "Hapus", tint = c.danger) }
                            }
                        }
                        BigButton(
                            text = "Catat barang keluar kamar",
                            icon = Icons.Rounded.Save,
                            loading = vm.submitting,
                            onClick = { vm.submitRoom() },
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
        }

        item {
            val hari = if (vm.day == todayStart()) "hari ini" else fmtHariPendek(vm.day)
            SectionTitle("Riwayat kamar · $hari")
        }
        if (groups.isEmpty()) {
            item {
                SoftCard(Modifier.fillMaxWidth()) {
                    EmptyState(Icons.Rounded.KingBed, "Belum ada catatan", "Catatan barang keluar kamar akan muncul di sini.")
                }
            }
        }
        items(groups.size) { gi ->
            RoomGroupCard(groups[gi]) {
                vm.copyRoom(groups[gi])
                scope.launch { listState.animateScrollToItem(0) }
            }
        }
    }
}

@Composable
private fun RoomGroupCard(g: RoomGroup, onCopy: () -> Unit) {
    SoftCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(g.label, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${formatJam(g.waktu)} · oleh ${g.user}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalButton(onClick = onCopy, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Rounded.ContentCopy, null, Modifier.size(16.dp))
                    androidx.compose.foundation.layout.Spacer(Modifier.width(6.dp))
                    Text("Copy")
                }
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                g.items.forEach { (nama, jml) ->
                    Row(Modifier.fillMaxWidth()) {
                        Text(nama, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text("$jml pcs", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
