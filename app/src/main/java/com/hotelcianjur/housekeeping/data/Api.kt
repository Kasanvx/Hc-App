package com.hotelcianjur.housekeeping.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class Item(val id: String, val nama: String, val stok: Int)

data class Tx(
    val nama: String,
    val jenis: String,
    val jumlah: Int,
    val total: Double,
    val user: String,
    val waktu: String,
    val catatan: String,
)

data class Session(val token: String, val username: String, val role: String) {
    val isAdmin: Boolean get() = role == "admin"
}

class ApiResult(val ok: Boolean, val error: String?, val json: JSONObject?)

private fun JSONObject.str(key: String): String =
    if (isNull(key)) "" else optString(key, "")

fun parseItems(j: JSONObject): List<Item> {
    val a = j.optJSONArray("items") ?: return emptyList()
    val out = ArrayList<Item>(a.length())
    for (i in 0 until a.length()) {
        val o = a.optJSONObject(i) ?: continue
        out.add(Item(o.str("id"), o.str("nama"), o.optInt("stok", 0)))
    }
    return out
}

fun parseTx(j: JSONObject): List<Tx> {
    val a = j.optJSONArray("transaksi") ?: return emptyList()
    val out = ArrayList<Tx>(a.length())
    for (i in 0 until a.length()) {
        val o = a.optJSONObject(i) ?: continue
        out.add(
            Tx(
                nama = o.str("nama"),
                jenis = o.str("jenis"),
                jumlah = o.optInt("jumlah", 0),
                total = o.optDouble("total", 0.0),
                user = o.str("user"),
                waktu = o.str("waktu"),
                catatan = o.str("catatan"),
            )
        )
    }
    return out
}

object Api {
    private const val BASE_URL = "https://khasan.site/api/hk"

    suspend fun call(action: String, token: String?, body: Map<String, Any?> = emptyMap()): ApiResult =
        withContext(Dispatchers.IO) {
            try {
                val payload = JSONObject()
                payload.put("action", action)
                if (token != null) payload.put("token", token)
                for ((k, v) in body) payload.put(k, v)

                val conn = URL(BASE_URL).openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.connectTimeout = 15000
                conn.readTimeout = 20000
                conn.doOutput = true
                // Sama persis dengan fetch() versi web: body JSON sebagai text/plain.
                conn.setRequestProperty("Content-Type", "text/plain;charset=UTF-8")
                conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }

                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                conn.disconnect()

                if (code !in 200..299) {
                    return@withContext ApiResult(false, "Server error ($code).", null)
                }
                val json = JSONObject(text)
                val err = if (json.isNull("error")) "" else json.optString("error", "")
                ApiResult(json.optBoolean("ok", false), err.ifBlank { null }, json)
            } catch (e: Exception) {
                ApiResult(false, "Tidak bisa terhubung ke server. Cek koneksi internet.", null)
            }
        }
}

class SessionStore(ctx: Context) {
    private val sp = ctx.getSharedPreferences("hoci_s", Context.MODE_PRIVATE)

    fun load(): Session? {
        val t = sp.getString("token", null) ?: return null
        return Session(t, sp.getString("username", "") ?: "", sp.getString("role", "") ?: "")
    }

    fun save(s: Session) {
        sp.edit().putString("token", s.token).putString("username", s.username).putString("role", s.role).apply()
    }

    fun clear() {
        sp.edit().clear().apply()
    }
}
