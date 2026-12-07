package com.luis.rola.core.lyrics

/** Una línea de letra; [timeMs] nulo en letras sin tiempos. */
data class LrcLine(val timeMs: Long?, val text: String)

data class Lyrics(val lines: List<LrcLine>, val synced: Boolean)

private val TIEMPO = Regex("""^\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
private val ETIQUETA = Regex("""^\[([A-Za-z#]+):(.*)]$""")
private const val MAX_LINEAS = 5_000
private const val MAX_MS = 6 * 3_600_000L

/**
 * Formato LRC (DEC-10): `[mm:ss]`, `[mm:ss.x]`, `[mm:ss.xx]`, `[mm:ss.xxx]`, varias por línea; metadatos ignorados;
 * `[offset:±ms]` resta a todos los tiempos (positivo = la letra sale antes). Sin ninguna etiqueta de tiempo: texto plano.
 */
fun parseLrc(text: String): Lyrics {
    var offset = 0L
    val conTiempo = mutableListOf<LrcLine>()
    val plano = mutableListOf<String>()
    for (cruda in text.lineSequence().take(MAX_LINEAS)) {
        val linea = cruda.trim()
        ETIQUETA.matchEntire(linea)?.let {
            if (it.groupValues[1].equals("offset", ignoreCase = true)) offset = it.groupValues[2].trim().toLongOrNull() ?: offset
            continue
        }
        var resto = linea
        val tiempos = mutableListOf<Long>()
        while (true) {
            val m = TIEMPO.find(resto) ?: break
            val (min, seg, frac) = m.destructured
            tiempos += min.toLong() * 60_000 + seg.toLong() * 1_000 + frac.padEnd(3, '0').toLong()
            resto = resto.substring(m.range.last + 1)
        }
        if (tiempos.isEmpty()) plano += linea else tiempos.forEach { conTiempo += LrcLine(it, resto.trim()) }
    }
    if (conTiempo.isEmpty()) {
        return Lyrics(plano.dropWhile { it.isBlank() }.dropLastWhile { it.isBlank() }.map { LrcLine(null, it) }, synced = false)
    }
    val lineas = conTiempo
        .filter { it.timeMs!! - offset <= MAX_MS }
        .map { it.copy(timeMs = (it.timeMs!! - offset).coerceAtLeast(0)) }
        .sortedBy { it.timeMs }
    return Lyrics(lineas, synced = true)
}

/** Índice de la línea que suena: la última cuyo tiempo ya llegó con el desfase (positivo adelanta); −1 antes de la primera. */
fun activeLine(lines: List<LrcLine>, positionMs: Long, offsetMs: Int): Int =
    lines.indexOfLast { (it.timeMs ?: Long.MAX_VALUE) <= positionMs + offsetMs }
