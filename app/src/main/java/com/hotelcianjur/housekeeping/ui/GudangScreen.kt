@file:OptIn(ExperimentalMaterial3Api::class)

package com.hotelcianjur.housekeeping.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hotelcianjur.housekeeping.AppViewModel
import com.hotelcianjur.housekeeping.GudangEntry
import com.hotelcianjur.housekeeping.LOW_STOCK
import com.hotelcianjur.housekeeping.data.Item
import com.hotelcianjur.housekeeping.util.rupiah

@Composable
fun GudangScreen(vm: AppViewModel) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(0) }
    var sheetItemId by rememberSaveable { mutableStateOf<String?>(null) }
    var showQueue by rememberSaveable { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val c = Hoci.colors

    val all = vm.items
    val low = all.count { it.stok in 1..LOW_STOCK }
    val empty = all.count { it.stok == 0 }
    val maxStok = all.maxOfOrNull { it.stok } ?: 0
    val shown = all.filter {
        it.nama.contains(query.trim(), ignoreCase = true) && when (filter) {
            1 -> it.stok in 1..LOW_STOCK
            2 -> it.stok == 0
            else -> true
        }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MiniStat("Jenis barang", "${all.size}", Icons.Rounded.Inventory2, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f))
                    MiniStat("Menipis", "$low", Icons.Rounded.Warning, c.warn, c.warnSoft, Modifier.weight(1f))
                    MiniStat("Habis", "$empty", Icons.Rounded.ErrorOutline, c.danger, c.dangerSoft, Modifier.weight(1f))
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Cari barang di gudang…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) { Icon(Icons.Rounded.Close, "Hapus pencarian") }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                )
            }
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Semua (${all.size})", "Menipis ($low)", "Habis ($empty)").forEachIndexed { i, label ->
                        FilterChip(selected = filter == i, onClick = { filter = i }, label = { Text(label) }, shape = RoundedCornerShape(12.dp))
                    }
                }
            }
            if (!vm.loadedOnce) {
                items(5) { SkeletonCard() }
            }
            if (vm.loadedOnce && shown.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Rounded.Inventory2,
                        if (all.isEmpty()) "Belum ada jenis barang" else "Tidak ada yang cocok",
                        if (all.isEmpty()) "Admin bisa menambahkannya dari tab Barang." else "Coba kata kunci atau filter lain.",
                    )
                }
            }
            items(shown, key = { it.id }) { item ->
                ItemCard(
                    item = item,
                    maxStok = maxStok,
                    onOpen = { sheetItemId = item.id },
                    onMove = { jenis ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        vm.quickMove(item.id, jenis)
                    },
                )
            }
        }

        AnimatedVisibility(
            visible = vm.gudangQueue.isNotEmpty(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
        ) {
            Surface(
                onClick = { showQueue = true },
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier.size(30.dp).clip(CircleShape).background(c.gold),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${vm.gudangQueue.size}", color = c.onGold, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Siap dicatat ke gudang", style = MaterialTheme.typography.titleSmall)
                        Text("Tap untuk cek dan simpan semua", style = MaterialTheme.typography.labelSmall)
                    }
                    Icon(Icons.Rounded.ChevronRight, null)
                }
            }
        }
    }

    val sheetItem = all.firstOrNull { it.id == sheetItemId }
    if (sheetItem != null) {
        ItemSheet(
            item = sheetItem,
            onDismiss = { sheetItemId = null },
            onAdd = { jenis, jumlah, harga, catatan ->
                vm.addGudang(sheetItem, jenis, jumlah, harga, catatan)
                sheetItemId = null
            },
        )
    }
    if (showQueue) {
        QueueSheet(vm, onDismiss = { showQueue = false })
    }
}

@Composable
private fun ItemCard(item: Item, maxStok: Int, onOpen: () -> Unit, onMove: (String) -> Unit) {
    val c = Hoci.colors
    val tint = when {
        item.stok == 0 -> c.danger
        item.stok <= LOW_STOCK -> c.warn
        else -> c.success
    }
    val soft = when {
        item.stok == 0 -> c.dangerSoft
        item.stok <= LOW_STOCK -> c.warnSoft
        else -> c.successSoft
    }
    val label = when {
        item.stok == 0 -> "Habis"
        item.stok <= LOW_STOCK -> "Stok menipis"
        else -> ""
    }
    val progress by animateFloatAsState(
        targetValue = if (maxStok == 0) 0f else (item.stok.toFloat() / maxStok).coerceIn(0f, 1f),
        label = "stokProgress",
    )

    SoftCard(Modifier.fillMaxWidth(), onClick = onOpen) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(soft), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Inventory2, null, tint = tint)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(item.nama, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (label.isNotEmpty()) Pill(label, soft, tint)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(99.dp)),
                    color = tint,
                    trackColor = soft,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                IconButton(onClick = { onMove("KELUAR") }, enabled = item.stok > 0) {
                    Icon(Icons.Rounded.Remove, "Keluar 1", tint = if (item.stok > 0) c.danger else MaterialTheme.colorScheme.outline)
                }
                AnimatedContent(
                    targetState = item.stok,
                    transitionSpec = { (scaleIn(initialScale = 1.4f) + fadeIn()) togetherWith fadeOut() },
                    label = "qty",
                    modifier = Modifier.width(34.dp),
                ) { q ->
                    Text(
                        "$q",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (q == 0) c.danger else MaterialTheme.colorScheme.onSurface,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                }
                FilledIconButton(
                    onClick = { onMove("MASUK") },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Icon(Icons.Rounded.Add, "Masuk 1")
                }
            }
        }
    }
}

@Composable
private fun ItemSheet(
    item: Item,
    onDismiss: () -> Unit,
    onAdd: (jenis: String, jumlah: Int, harga: Long, catatan: String) -> Unit,
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var jenis by remember { mutableStateOf("MASUK") }
    var qty by remember { mutableStateOf("1") }
    var harga by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val n = qty.toIntOrNull() ?: 0
    val h = harga.toLongOrNull() ?: 0L
    val over = jenis == "KELUAR" && n > item.stok
    val c = Hoci.colors

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column {
                Text(item.nama, style = MaterialTheme.typography.titleLarge)
                Text("Stok saat ini: ${item.stok}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(selected = jenis == "MASUK", onClick = { jenis = "MASUK" }, shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("Masuk") }
                SegmentedButton(selected = jenis == "KELUAR", onClick = { jenis = "KELUAR" }, shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("Keluar") }
            }
            QuickChips(listOf(1, 5, 10, 50, 100)) { qty = it.toString() }
            QtyStepper(qty, { qty = it }, "Jumlah")
            if (over) {
                Text("Jumlah melebihi stok (${item.stok}).", color = c.danger, style = MaterialTheme.typography.bodySmall)
            }
            AnimatedVisibility(visible = jenis == "MASUK") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = harga,
                        onValueChange = { harga = it.filter { ch -> ch.isDigit() }.take(10) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Harga satuan (Rp)") },
                        placeholder = { Text("0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                    )
                    if (h > 0 && n > 0) {
                        Text(
                            "Total ($n × ${rupiah(h.toDouble())}): ${rupiah((h * n).toDouble())}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 200) note = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Catatan (opsional)") },
                shape = RoundedCornerShape(14.dp),
            )
            BigButton(
                text = "Tambahkan ke daftar",
                icon = Icons.Rounded.AddCircle,
                enabled = n >= 1 && !over,
                onClick = { onAdd(jenis, n, if (jenis == "MASUK") h else 0L, note.trim()) },
            )
        }
    }
}

@Composable
private fun QueueSheet(vm: AppViewModel, onDismiss: () -> Unit) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    LaunchedEffect(vm.gudangQueue.size) { if (vm.gudangQueue.isEmpty()) onDismiss() }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Daftar siap dicatat (${vm.gudangQueue.size})", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TextButton(onClick = { vm.gudangQueue.clear() }) { Text("Kosongkan") }
            }
            Column(Modifier.heightIn(max = 340.dp).verticalScroll(rememberScrollState())) {
                vm.gudangQueue.toList().forEach { e -> QueueRow(e) { vm.removeGudang(e.uid) } }
            }
            Spacer(Modifier.size(12.dp))
            BigButton("Catat semua ke gudang", { vm.submitGudang() }, loading = vm.submitting, icon = Icons.Rounded.Check)
        }
    }
}

@Composable
private fun QueueRow(e: GudangEntry, onDelete: () -> Unit) {
    val c = Hoci.colors
    val masuk = e.jenis == "MASUK"
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(if (masuk) c.successSoft else c.dangerSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(if (masuk) Icons.Rounded.Add else Icons.Rounded.Remove, null, tint = if (masuk) c.success else c.danger, modifier = Modifier.size(18.dp))
        }
        Column(Modifier.weight(1f)) {
            Text("${e.nama} · ${e.jumlah} pcs", style = MaterialTheme.typography.titleSmall)
            val extra = buildString {
                append(if (masuk) "Masuk" else "Keluar")
                if (e.harga > 0) append(" · ").append(rupiah((e.harga * e.jumlah).toDouble()))
                if (e.catatan.isNotEmpty()) append(" · ").append(e.catatan)
            }
            Text(extra, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, "Hapus", tint = c.danger) }
    }
}
