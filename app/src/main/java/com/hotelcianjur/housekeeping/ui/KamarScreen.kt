@file:OptIn(ExperimentalMaterial3Api::class)

package com.hotelcianjur.housekeeping.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KingBed
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hotelcianjur.housekeeping.AppViewModel
import com.hotelcianjur.housekeeping.RoomDraft
import com.hotelcianjur.housekeeping.RoomEntry
import com.hotelcianjur.housekeeping.RoomGroup
import com.hotelcianjur.housekeeping.data.Item
import com.hotelcianjur.housekeeping.parseRoomNumbers
import com.hotelcianjur.housekeeping.roomGroups
import com.hotelcianjur.housekeeping.util.fmtHariPendek
import com.hotelcianjur.housekeeping.util.formatJam
import com.hotelcianjur.housekeeping.util.todayStart

@Composable
fun KamarScreen(vm: AppViewModel) {
    val c = Hoci.colors
    var showPicker by remember { mutableStateOf(false) }
    var copyDraftId by remember { mutableStateOf<String?>(null) }
    var copyGroup by remember { mutableStateOf<RoomGroup?>(null) }
    val groups = remember(vm.txs) { roomGroups(vm.txs) }

    // Cek kecukupan stok untuk SEMUA kamar di daftar sekaligus.
    val need = HashMap<String, Int>()
    for (d in vm.roomDrafts) for (e in d.items) need[e.itemId] = (need[e.itemId] ?: 0) + e.jumlah
    val shortages = ArrayList<String>()
    for (entry in need.entries) {
        val it0 = vm.items.firstOrNull { x -> x.id == entry.key } ?: continue
        if (entry.value > it0.stok) shortages.add("${it0.nama}: butuh ${entry.value}, stok ${it0.stok}")
    }
    var totalBarang = 0
    for (d in vm.roomDrafts) for (e in d.items) totalBarang += e.jumlah

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // ---------- 1. Tambah kamar ----------
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Rounded.KingBed, null, tint = MaterialTheme.colorScheme.primary) }
                        Column {
                            Text("Tambah kamar", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Isi nomor, pilih barang, lalu tambahkan",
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
                        label = { Text("Nomor kamar") },
                        placeholder = { Text("001") },
                        shape = RoundedCornerShape(14.dp),
                    )

                    if (vm.roomQueue.isEmpty()) {
                        Text(
                            "Belum ada barang. Tap tombol di bawah untuk memilih barang dan jumlahnya.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            vm.roomQueue.toList().forEachIndexed { idx, e ->
                                Row(
                                    Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        e.nama,
                                        Modifier.weight(1f),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    IconButton(onClick = { vm.roomDec(idx) }) { Icon(Icons.Rounded.Remove, "Kurangi") }
                                    Text(
                                        "${e.jumlah}",
                                        Modifier.width(28.dp),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    IconButton(onClick = { vm.roomInc(idx) }) { Icon(Icons.Rounded.Add, "Tambah") }
                                    IconButton(onClick = { vm.roomRemove(idx) }) { Icon(Icons.Rounded.Delete, "Hapus", tint = c.danger) }
                                }
                            }
                        }
                    }

                    BigOutlinedButton(
                        text = if (vm.roomQueue.isEmpty()) "Pilih barang" else "Ubah pilihan barang",
                        icon = Icons.Rounded.Inventory2,
                        onClick = { showPicker = true },
                    )
                    BigButton(
                        text = "Tambahkan kamar",
                        icon = Icons.Rounded.AddCircle,
                        enabled = vm.roomNumber.isNotBlank() && vm.roomQueue.isNotEmpty(),
                        onClick = { vm.addRoomDraft() },
                    )
                }
            }
        }

        // ---------- 2. Daftar kamar siap dicatat ----------
        item {
            AnimatedVisibility(visible = vm.roomDrafts.isNotEmpty()) {
                SoftCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Daftar kamar", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${vm.roomDrafts.size} kamar · $totalBarang barang",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = { vm.clearDrafts() }) { Text("Hapus semua") }
                        }

                        vm.roomDrafts.toList().forEach { d ->
                            DraftRow(
                                d = d,
                                onCopy = { copyDraftId = d.id },
                                onEdit = { vm.editDraft(d.id) },
                                onDelete = { vm.removeDraft(d.id) },
                            )
                        }

                        if (shortages.isNotEmpty()) {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .background(c.dangerSoft, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text("Stok tidak cukup", color = c.danger, fontWeight = FontWeight.Bold)
                                shortages.forEach { Text("• $it", color = c.danger, style = MaterialTheme.typography.bodySmall) }
                            }
                        }

                        OutlinedTextField(
                            value = vm.roomNote,
                            onValueChange = { if (it.length <= 120) vm.roomNote = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Catatan (opsional)") },
                            placeholder = { Text("Contoh: restock pagi") },
                            shape = RoundedCornerShape(14.dp),
                        )
                        BigButton(
                            text = "Catat ${vm.roomDrafts.size} kamar",
                            icon = Icons.Rounded.Save,
                            loading = vm.submitting,
                            enabled = shortages.isEmpty(),
                            onClick = { vm.submitRooms() },
                        )
                        Text(
                            "Stok gudang baru berkurang setelah tombol ini ditekan.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        // ---------- 3. Riwayat kamar ----------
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
            RoomGroupCard(groups[gi]) { copyGroup = groups[gi] }
        }
    }

    if (showPicker) {
        PickerSheet(
            all = vm.items,
            current = vm.roomQueue.toList(),
            onDismiss = { showPicker = false },
            onApply = {
                vm.setRoomItems(it)
                showPicker = false
            },
        )
    }

    val cd = vm.roomDrafts.firstOrNull { it.id == copyDraftId }
    if (cd != null) {
        CopyDialog(
            title = "Salin Kamar ${cd.nomor}",
            itemsText = cd.items.joinToString(", ") { "${it.nama} ${it.jumlah}" },
            onDismiss = { copyDraftId = null },
            onConfirm = { raw ->
                vm.copyDraft(cd.id, raw)
                copyDraftId = null
            },
        )
    }
    val cg = copyGroup
    if (cg != null) {
        CopyDialog(
            title = "Salin ${cg.label}",
            itemsText = cg.items.joinToString(", ") { "${it.first} ${it.second}" },
            onDismiss = { copyGroup = null },
            onConfirm = { raw ->
                vm.copyHistory(cg, raw)
                copyGroup = null
            },
        )
    }
}

@Composable
private fun DraftRow(d: RoomDraft, onCopy: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val c = Hoci.colors
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(14.dp))
            .padding(start = 12.dp, top = 8.dp, bottom = 12.dp, end = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Pill("Kamar ${d.nomor}", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
            Spacer(Modifier.weight(1f))
            FilledTonalButton(onClick = onCopy, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Rounded.ContentCopy, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Salin")
            }
            IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, "Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, "Hapus", tint = c.danger) }
        }
        Text(
            d.items.joinToString(", ") { "${it.nama} ${it.jumlah}" },
            modifier = Modifier.padding(end = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun RoomGroupCard(g: RoomGroup, onCopy: () -> Unit) {
    SoftCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(g.label, style = MaterialTheme.typography.titleMedium)
                    val sub = buildString {
                        append(formatJam(g.waktu)).append(" · oleh ").append(g.user)
                        if (g.note.isNotEmpty()) append(" · ").append(g.note)
                    }
                    Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(onClick = onCopy, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Rounded.ContentCopy, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Salin")
                }
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                g.items.forEach { pair ->
                    Row(Modifier.fillMaxWidth()) {
                        Text(pair.first, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text("${pair.second} pcs", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun CopyDialog(title: String, itemsText: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var raw by remember { mutableStateOf("") }
    val parsed = parseRoomNumbers(raw)
    val hint = if (parsed.isEmpty()) {
        "Pisahkan dengan koma atau spasi, atau pakai rentang 101-105."
    } else {
        val more = if (parsed.size > 8) " …" else ""
        "${parsed.size} kamar: " + parsed.take(8).joinToString(", ") + more
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Isi barang sama, nomor kamar beda:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(itemsText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = raw,
                    onValueChange = { raw = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nomor kamar tujuan") },
                    placeholder = { Text("002, 003 atau 101-105") },
                    supportingText = { Text(hint) },
                    shape = RoundedCornerShape(14.dp),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(raw) }, enabled = parsed.isNotEmpty()) { Text("Salin") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
    )
}

@Composable
private fun PickerSheet(
    all: List<Item>,
    current: List<RoomEntry>,
    onDismiss: () -> Unit,
    onApply: (List<RoomEntry>) -> Unit,
) {
    val c = Hoci.colors
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val qtys = remember {
        val m = mutableStateMapOf<String, Int>()
        for (e in current) m[e.itemId] = e.jumlah
        m
    }
    var q by remember { mutableStateOf("") }
    val shown = all.filter { it.nama.contains(q.trim(), ignoreCase = true) }
    val picked = all.count { (qtys[it.id] ?: 0) > 0 }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Pilih barang dan jumlah", style = MaterialTheme.typography.titleLarge)
            Text(
                "Tap + untuk menambah jumlah. Contoh: sabun 2, sampo 2.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
                value = q,
                onValueChange = { q = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Cari barang…") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                shape = RoundedCornerShape(14.dp),
            )
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 380.dp)) {
                items(shown, key = { it.id }) { item ->
                    val n = qtys[item.id] ?: 0
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(item.nama, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                "Stok ${item.stok}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (item.stok == 0) c.danger else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        FilledTonalIconButton(onClick = { qtys[item.id] = maxOf(0, n - 1) }, enabled = n > 0) {
                            Icon(Icons.Rounded.Remove, "Kurangi")
                        }
                        Text(
                            "$n",
                            Modifier.width(32.dp),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (n > 0) FontWeight.Bold else FontWeight.Normal,
                        )
                        FilledIconButton(onClick = { qtys[item.id] = minOf(item.stok, n + 1) }, enabled = n < item.stok) {
                            Icon(Icons.Rounded.Add, "Tambah")
                        }
                    }
                }
            }
            BigButton(
                text = if (picked == 0) "Selesai" else "Selesai ($picked barang)",
                onClick = {
                    val result = ArrayList<RoomEntry>()
                    for (it0 in all) {
                        val n = qtys[it0.id] ?: 0
                        if (n > 0) result.add(RoomEntry(it0.id, it0.nama, n))
                    }
                    onApply(result)
                },
            )
        }
    }
}
