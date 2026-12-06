@file:OptIn(ExperimentalMaterial3Api::class)

package com.hotelcianjur.housekeeping.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hotelcianjur.housekeeping.AppViewModel
import com.hotelcianjur.housekeeping.data.Tx
import com.hotelcianjur.housekeeping.util.formatJam
import com.hotelcianjur.housekeeping.util.fmtHari
import com.hotelcianjur.housekeeping.util.fromPickerMillis
import com.hotelcianjur.housekeeping.util.rupiah
import com.hotelcianjur.housekeeping.util.toPickerMillis
import com.hotelcianjur.housekeeping.util.todayStart

@Composable
fun RiwayatScreen(vm: AppViewModel) {
    val c = Hoci.colors
    var jenis by rememberSaveable { mutableStateOf("ALL") }
    var petugas by rememberSaveable { mutableStateOf("") }
    var showPicker by remember { mutableStateOf(false) }

    val today = todayStart()
    val isToday = vm.day == today
    val users = remember(vm.txs) { vm.txs.map { it.user }.filter { it.isNotBlank() }.distinct().sorted() }
    val activePetugas = if (petugas in users) petugas else ""
    val base = vm.txs.filter { activePetugas.isEmpty() || it.user == activePetugas }
    val masuk = base.filter { it.jenis == "MASUK" }
    val keluar = base.filter { it.jenis == "KELUAR" }
    val list = base.filter { jenis == "ALL" || it.jenis == jenis }

    val rekapBarang = remember(base) {
        val per = LinkedHashMap<String, IntArray>()
        base.forEach {
            val a = per.getOrPut(it.nama) { IntArray(2) }
            if (it.jenis == "MASUK") a[0] += it.jumlah else a[1] += it.jumlah
        }
        per.entries.sortedBy { it.key.lowercase() }
    }
    val rekapPetugas = remember(vm.txs) {
        val per = LinkedHashMap<String, IntArray>()
        vm.txs.forEach {
            val a = per.getOrPut(it.user.ifBlank { "-" }) { IntArray(3) }
            a[0] += 1
            if (it.jenis == "MASUK") a[1] += it.jumlah else a[2] += it.jumlah
        }
        per.entries.sortedByDescending { it.value[0] }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(horizontal = 6.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { vm.shiftDay(-1) }) { Icon(Icons.Rounded.ChevronLeft, "Hari sebelumnya") }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (isToday) Pill("Hari ini", c.goldSoft, c.warn)
                        Text(fmtHari(vm.day), style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                    }
                    IconButton(onClick = { showPicker = true }) { Icon(Icons.Rounded.CalendarMonth, "Pilih tanggal", tint = MaterialTheme.colorScheme.primary) }
                    IconButton(onClick = { vm.shiftDay(1) }, enabled = !isToday) { Icon(Icons.Rounded.ChevronRight, "Hari berikutnya") }
                }
            }
        }
        if (!isToday) {
            item { TextButton(onClick = { vm.selectDay(today) }) { Text("Kembali ke hari ini") } }
        }

        if (users.size > 1) {
            item {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = activePetugas.isEmpty(), onClick = { petugas = "" }, label = { Text("Semua petugas") }, shape = RoundedCornerShape(12.dp))
                    users.forEach { u ->
                        FilterChip(selected = activePetugas == u, onClick = { petugas = u }, label = { Text(u) }, shape = RoundedCornerShape(12.dp))
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Transaksi", "${base.size}", Icons.Rounded.ReceiptLong, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer, Modifier.weight(1f))
                    StatTile("Pengeluaran", rupiah(masuk.sumOf { it.total }), Icons.Rounded.Payments, c.warn, c.warnSoft, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Barang masuk", "${masuk.sumOf { it.jumlah }} pcs", Icons.Rounded.ArrowDownward, c.success, c.successSoft, Modifier.weight(1f))
                    StatTile("Barang keluar", "${keluar.sumOf { it.jumlah }} pcs", Icons.Rounded.ArrowUpward, c.danger, c.dangerSoft, Modifier.weight(1f))
                }
            }
        }

        if (rekapPetugas.isNotEmpty()) {
            item { SectionTitle("Rekap per petugas") }
            item {
                SoftCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        rekapPetugas.forEach { (nama, a) ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Avatar(nama, 34.dp, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                                Column(Modifier.weight(1f)) {
                                    Text(nama, style = MaterialTheme.typography.titleSmall)
                                    Text("${a[0]} transaksi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("+${a[1]}", color = c.success, fontWeight = FontWeight.Bold)
                                Text("−${a[2]}", color = c.danger, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item { SectionTitle("Rekap per barang") }
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                if (rekapBarang.isEmpty()) {
                    EmptyState(Icons.Rounded.History, "Belum ada transaksi", "Tidak ada transaksi di tanggal ini.")
                } else {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                        rekapBarang.forEach { e ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(e.key, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("+${e.value[0]}", color = c.success, fontWeight = FontWeight.Bold)
                                Text("−${e.value[1]}", color = c.danger, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item { SectionTitle("Transaksi") }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "Semua", "MASUK" to "Masuk", "KELUAR" to "Keluar").forEach { (k, label) ->
                    FilterChip(selected = jenis == k, onClick = { jenis = k }, label = { Text(label) }, shape = RoundedCornerShape(12.dp))
                }
            }
        }
        item {
            SoftCard(Modifier.fillMaxWidth()) {
                if (list.isEmpty()) {
                    EmptyState(Icons.Rounded.History, "Belum ada riwayat", "Transaksi akan muncul di sini.")
                } else {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                        list.forEach { t -> TxRow(t) }
                    }
                }
            }
        }
    }

    if (showPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = toPickerMillis(vm.day),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= toPickerMillis(today)
            },
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { vm.selectDay(fromPickerMillis(it)) }
                    showPicker = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Batal") } },
        ) { DatePicker(state = state) }
    }
}

@Composable
private fun TxRow(t: Tx) {
    val c = Hoci.colors
    val masuk = t.jenis == "MASUK"
    Row(
        Modifier.fillMaxWidth().padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(if (masuk) c.successSoft else c.dangerSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (masuk) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                null,
                tint = if (masuk) c.success else c.danger,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(Modifier.weight(1f)) {
            Text("${t.nama} · ${t.jumlah}", style = MaterialTheme.typography.titleSmall)
            val sub = buildString {
                append(formatJam(t.waktu))
                append(" · ").append(t.user)
                if (t.catatan.isNotEmpty()) append(" · ").append(t.catatan)
            }
            Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (masuk && t.total > 0) {
            Text(rupiah(t.total), style = MaterialTheme.typography.labelLarge)
        }
    }
}
