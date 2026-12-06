package com.hotelcianjur.housekeeping

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hotelcianjur.housekeeping.data.Api
import com.hotelcianjur.housekeeping.data.Item
import com.hotelcianjur.housekeeping.data.Session
import com.hotelcianjur.housekeeping.data.SessionStore
import com.hotelcianjur.housekeeping.data.Tx
import com.hotelcianjur.housekeeping.data.parseItems
import com.hotelcianjur.housekeeping.data.parseTx
import com.hotelcianjur.housekeeping.util.addDays
import com.hotelcianjur.housekeeping.util.isoUtc
import com.hotelcianjur.housekeeping.util.startOfDay
import com.hotelcianjur.housekeeping.util.todayStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.util.UUID

const val LOW_STOCK = 5

data class GudangEntry(
    val uid: String,
    val itemId: String,
    val nama: String,
    val jenis: String,
    val jumlah: Int,
    val harga: Long,
    val catatan: String,
)

data class RoomEntry(val itemId: String, val nama: String, val jumlah: Int)

data class RoomGroup(
    val label: String,
    val waktu: String,
    val user: String,
    val items: List<Pair<String, Int>>,
)

class UiEvent(
    val message: String,
    val isError: Boolean = false,
    val undoLabel: String? = null,
    val undo: (() -> Unit)? = null,
)

private val KAMAR_RE = Regex("^kamar\\s+", RegexOption.IGNORE_CASE)

fun roomGroups(txs: List<Tx>): List<RoomGroup> {
    val map = LinkedHashMap<String, MutableList<Tx>>()
    for (t in txs) {
        if (t.jenis == "KELUAR" && KAMAR_RE.containsMatchIn(t.catatan)) {
            map.getOrPut(t.catatan.trim()) { mutableListOf() }.add(t)
        }
    }
    return map.map { (label, list) ->
        val sums = LinkedHashMap<String, Int>()
        for (t in list) sums[t.nama] = (sums[t.nama] ?: 0) + t.jumlah
        RoomGroup(label, list.first().waktu, list.first().user, sums.map { it.key to it.value })
    }
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val store = SessionStore(app)

    var session by mutableStateOf(store.load())
        private set
    var items by mutableStateOf<List<Item>>(emptyList())
        private set
    var txs by mutableStateOf<List<Tx>>(emptyList())
        private set
    var day by mutableStateOf(todayStart())
        private set
    var loading by mutableStateOf(false)
        private set
    var loginBusy by mutableStateOf(false)
        private set
    var loginError by mutableStateOf<String?>(null)
        private set
    var submitting by mutableStateOf(false)
        private set

    var roomNumber by mutableStateOf("")
    val gudangQueue = mutableStateListOf<GudangEntry>()
    val roomQueue = mutableStateListOf<RoomEntry>()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val busy = mutableSetOf<String>()
    private var syncJob: Job? = null

    private fun emit(msg: String, error: Boolean = false, undo: (() -> Unit)? = null) {
        _events.tryEmit(UiEvent(msg, error, if (undo != null) "Batal" else null, undo))
    }

    private suspend fun call(action: String, body: Map<String, Any?> = emptyMap()) =
        Api.call(action, session?.token, body)

    /* ---------- sesi ---------- */

    fun login(username: String, password: String) {
        if (loginBusy) return
        loginError = null
        loginBusy = true
        viewModelScope.launch {
            val r = Api.call("login", null, mapOf("username" to username.trim(), "password" to password))
            loginBusy = false
            val j = r.json
            if (!r.ok || j == null) {
                loginError = r.error ?: "Gagal masuk."
                return@launch
            }
            val s = Session(j.optString("token"), j.optString("username", username.trim()), j.optString("role"))
            store.save(s)
            session = s
            day = todayStart()
            load()
        }
    }

    fun logout() {
        val t = session?.token
        if (t != null) viewModelScope.launch { Api.call("logout", t) }
        endSession()
    }

    private fun endSession() {
        store.clear()
        session = null
        items = emptyList()
        txs = emptyList()
        gudangQueue.clear()
        roomQueue.clear()
        roomNumber = ""
    }

    /* ---------- data ---------- */

    fun load(silent: Boolean = false) {
        if (session == null) return
        val want = day
        if (!silent) loading = true
        viewModelScope.launch {
            val r = call("data", mapOf("from" to isoUtc(want), "to" to isoUtc(addDays(want, 1))))
            if (!silent) loading = false
            if (want != day) return@launch
            val j = r.json
            val err = r.error
            if (r.ok && j != null) {
                items = parseItems(j)
                txs = parseTx(j)
            } else if (err == "SESI_HABIS") {
                emit("Sesi habis, silakan masuk lagi.", true)
                endSession()
            } else if (err != null) {
                emit(err, true)
            }
        }
    }

    fun selectDay(ms: Long) {
        val d = startOfDay(ms)
        if (d > todayStart() || d == day) return
        day = d
        load()
    }

    fun shiftDay(n: Int) = selectDay(addDays(day, n))

    /* ---------- gudang: +1 / -1 cepat ---------- */

    fun quickMove(id: String, jenis: String, isUndo: Boolean = false) {
        if (!busy.add(id)) return
        val nama = items.firstOrNull { it.id == id }?.nama ?: "Barang"
        viewModelScope.launch {
            val r = call(
                "move",
                mapOf(
                    "itemId" to id,
                    "jenis" to jenis,
                    "jumlah" to 1,
                    "harga" to 0,
                    "catatan" to (if (isUndo) "Batal input cepat" else ""),
                ),
            )
            busy.remove(id)
            val j = r.json
            if (!r.ok || j == null) {
                emit(r.error ?: "Gagal mencatat.", true)
                return@launch
            }
            val stok = j.optInt("stok")
            items = items.map { if (it.id == id) it.copy(stok = stok) else it }
            if (isUndo) {
                emit("Dibatalkan · stok $nama kembali $stok")
            } else {
                val back = if (jenis == "MASUK") "KELUAR" else "MASUK"
                val label = if (jenis == "MASUK") "+1 masuk" else "−1 keluar"
                emit("$nama: $label · stok $stok", false) { quickMove(id, back, true) }
            }
            syncJob?.cancel()
            syncJob = viewModelScope.launch {
                delay(650)
                load(true)
            }
        }
    }

    /* ---------- gudang: antrean ---------- */

    fun addGudang(item: Item, jenis: String, jumlah: Int, harga: Long, catatan: String) {
        gudangQueue.add(GudangEntry(UUID.randomUUID().toString(), item.id, item.nama, jenis, jumlah, harga, catatan))
        emit("${item.nama} ($jumlah) ditambahkan ke daftar.")
    }

    fun removeGudang(uid: String) {
        gudangQueue.removeAll { it.uid == uid }
    }

    fun submitGudang() {
        if (gudangQueue.isEmpty() || submitting) return
        submitting = true
        val snapshot = gudangQueue.toList()
        viewModelScope.launch {
            val okIds = mutableSetOf<String>()
            var firstErr: String? = null
            for (e in snapshot) {
                val r = call(
                    "move",
                    mapOf("itemId" to e.itemId, "jenis" to e.jenis, "jumlah" to e.jumlah, "harga" to e.harga, "catatan" to e.catatan),
                )
                if (r.ok) okIds.add(e.uid) else if (firstErr == null) firstErr = r.error
            }
            submitting = false
            gudangQueue.removeAll { it.uid in okIds }
            val gagal = snapshot.size - okIds.size
            if (gagal == 0) emit("${okIds.size} item berhasil dicatat ke gudang.")
            else emit("${okIds.size} berhasil, $gagal gagal (${firstErr ?: "error"}).", true)
            load(true)
        }
    }

    /* ---------- kamar ---------- */

    fun addRoom(item: Item, jumlah: Int) {
        val idx = roomQueue.indexOfFirst { it.itemId == item.id }
        if (idx >= 0) roomQueue[idx] = roomQueue[idx].copy(jumlah = roomQueue[idx].jumlah + jumlah)
        else roomQueue.add(RoomEntry(item.id, item.nama, jumlah))
        emit("${item.nama} ($jumlah) masuk daftar kamar.")
    }

    fun roomInc(i: Int) {
        if (i in roomQueue.indices) roomQueue[i] = roomQueue[i].copy(jumlah = roomQueue[i].jumlah + 1)
    }

    fun roomDec(i: Int) {
        if (i !in roomQueue.indices) return
        if (roomQueue[i].jumlah > 1) roomQueue[i] = roomQueue[i].copy(jumlah = roomQueue[i].jumlah - 1)
        else roomQueue.removeAt(i)
    }

    fun roomRemove(i: Int) {
        if (i in roomQueue.indices) roomQueue.removeAt(i)
    }

    fun submitRoom() {
        val nomor = roomNumber.trim()
        if (nomor.isEmpty()) {
            emit("Isi nomor kamar terlebih dahulu!", true)
            return
        }
        if (roomQueue.isEmpty() || submitting) return
        submitting = true
        val label = if (KAMAR_RE.containsMatchIn(nomor)) nomor else "Kamar $nomor"
        val snapshot = roomQueue.toList()
        viewModelScope.launch {
            val okIds = mutableSetOf<String>()
            var firstErr: String? = null
            for (e in snapshot) {
                val r = call(
                    "move",
                    mapOf("itemId" to e.itemId, "jenis" to "KELUAR", "jumlah" to e.jumlah, "harga" to 0, "catatan" to label),
                )
                if (r.ok) okIds.add(e.itemId) else if (firstErr == null) firstErr = r.error
            }
            submitting = false
            roomQueue.removeAll { it.itemId in okIds }
            val gagal = snapshot.size - okIds.size
            if (gagal == 0) {
                roomNumber = ""
                emit("${okIds.size} barang untuk $label berhasil dicatat!")
            } else {
                emit("${okIds.size} berhasil, $gagal gagal (${firstErr ?: "error"}).", true)
            }
            load(true)
        }
    }

    fun copyRoom(g: RoomGroup) {
        roomQueue.clear()
        for ((nama, jumlah) in g.items) {
            val found = items.firstOrNull { it.nama == nama } ?: continue
            roomQueue.add(RoomEntry(found.id, found.nama, jumlah))
        }
        roomNumber = ""
        emit("Isi ${g.label} disalin! Isi nomor kamar baru dan edit jika perlu.")
    }

    /* ---------- master barang (admin) ---------- */

    fun addItem(nama: String, onDone: () -> Unit) {
        val n = nama.trim()
        if (n.isEmpty()) return
        viewModelScope.launch {
            val r = call("addItem", mapOf("nama" to n))
            if (!r.ok) {
                emit(r.error ?: "Gagal menambah jenis barang.", true)
                return@launch
            }
            emit("Jenis barang ditambahkan.")
            onDone()
            load(true)
        }
    }

    fun deleteItem(item: Item) {
        viewModelScope.launch {
            val r = call("deleteItem", mapOf("itemId" to item.id))
            if (!r.ok) {
                emit(r.error ?: "Gagal menghapus.", true)
                return@launch
            }
            emit("Jenis barang dihapus.")
            load(true)
        }
    }
}
