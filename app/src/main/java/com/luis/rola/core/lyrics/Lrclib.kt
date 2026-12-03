package com.luis.rola.core.lyrics

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** Un resultado de LRCLIB ya validado (INV-10). [synced] y [plain] son el texto tal cual; ambos nulos = instrumental. */
data class LrclibResult(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String?,
    val durationS: Double?,
    val instrumental: Boolean,
    val synced: String?,
    val plain: String?,
)

/** Tope de una letra guardada y del archivo .lrc (data-model). */
const val MAX_LETRA_BYTES = 256 * 1024

/**
 * Validación de INV-10: textos de más de 256 KB se descartan; una «sincronizada» sin tiempos válidos pasa a texto plano;
 * duración no positiva = desconocida. `null` si no queda letra ni es instrumental.
 */
fun LrclibResult.validated(): LrclibResult? {
    fun String?.cabe() = this?.takeIf { it.isNotBlank() && it.toByteArray().size <= MAX_LETRA_BYTES }
    var sinc = synced.cabe()
    var plano = plain.cabe()
    if (sinc != null && !parseLrc(sinc).synced) {
        plano = plano ?: sinc
        sinc = null
    }
    val r = copy(durationS = durationS?.takeIf { it > 0 }, synced = sinc, plain = plano)
    return r.takeIf { instrumental || sinc != null || plano != null }
}

sealed interface LrclibOutcome {
    /** Resultados ya validados; nunca vacía. */
    data class Found(val results: List<LrclibResult>) : LrclibOutcome
    data object NotFound : LrclibOutcome
    /** Sin conexión, tiempo agotado o servidor caído: se puede reintentar. */
    data object Offline : LrclibOutcome
}

/** TEC-LRCLIB: la única red de Rola (INV-01). */
interface LyricsClient {
    suspend fun get(title: String, artist: String, album: String?, durationS: Int): LrclibOutcome
    suspend fun search(title: String, artist: String?): LrclibOutcome
}

private const val MAX_RESPUESTA = 512 * 1024
private const val ESPERA_MS = 10_000

/** HTTPS sin librerías (research §1). Solo envía título, artista, álbum y duración, con [userAgent] `Rola/<versión>`. */
class HttpLrclibClient(private val userAgent: String) : LyricsClient {

    override suspend fun get(title: String, artist: String, album: String?, durationS: Int) =
        pedir("get", listOf("track_name" to title, "artist_name" to artist, "album_name" to album, "duration" to "$durationS")) {
            listOfNotNull(parseGet(it))
        }

    override suspend fun search(title: String, artist: String?) =
        pedir("search", listOf("track_name" to title, "artist_name" to artist), ::parseSearch)

    private suspend fun pedir(ruta: String, params: List<Pair<String, String?>>, leer: (String) -> List<LrclibResult>) =
        withContext(Dispatchers.IO) {
            val query = params.filter { it.second != null }.joinToString("&") { (k, v) -> "$k=${URLEncoder.encode(v, "UTF-8")}" }
            try {
                val con = URL("https://lrclib.net/api/$ruta?$query").openConnection() as HttpURLConnection
                try {
                    con.connectTimeout = ESPERA_MS
                    con.readTimeout = ESPERA_MS
                    con.setRequestProperty("User-Agent", userAgent)
                    when (con.responseCode) {
                        200 -> {
                            val cuerpo = con.inputStream.use { readCapped(it, MAX_RESPUESTA + 1) }
                            val r = if (cuerpo.size > MAX_RESPUESTA) emptyList() else leer(cuerpo.toString(Charsets.UTF_8))
                            r.mapNotNull { it.validated() }.ifEmpty { null }?.let { LrclibOutcome.Found(it) } ?: LrclibOutcome.NotFound
                        }
                        429, in 500..599 -> LrclibOutcome.Offline
                        else -> LrclibOutcome.NotFound
                    }
                } finally {
                    con.disconnect()
                }
            } catch (_: IOException) {
                LrclibOutcome.Offline
            }
        }
}

/** `/api/get`: un objeto; `null` si no se puede leer. */
fun parseGet(json: String): LrclibResult? = runCatching { JSONObject(json).aResultado() }.getOrNull()

/** `/api/search`: una lista; los elementos ilegibles se omiten. */
fun parseSearch(json: String): List<LrclibResult> = runCatching {
    val lista = JSONArray(json)
    (0 until lista.length()).mapNotNull { i -> runCatching { lista.getJSONObject(i).aResultado() }.getOrNull() }
}.getOrDefault(emptyList())

private fun JSONObject.aResultado() = LrclibResult(
    id = getLong("id"),
    title = getString("trackName"),
    artist = getString("artistName"),
    album = texto("albumName"),
    durationS = if (isNull("duration")) null else getDouble("duration"),
    instrumental = optBoolean("instrumental"),
    synced = texto("syncedLyrics"),
    plain = texto("plainLyrics"),
)

// optString devuelve "null" para un null de JSON.
private fun JSONObject.texto(clave: String) = if (isNull(clave)) null else getString(clave)
