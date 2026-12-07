package com.luis.rola.core.lyrics

import kotlin.math.abs
import kotlin.math.roundToInt

private val RUIDO = Regex(
    """\s*[(\[][^)\]]*\b(official|oficial|video|v[ií]deo|audio|lyrics?|letra|visuali[sz]er|hd|hq|4k|remaster(ed)?|mv)\b[^)\]]*[)\]]""",
    RegexOption.IGNORE_CASE,
)
private val INVITADO = Regex("""\s+(ft\.?|feat\.?|featuring)\s+.*$""", RegexOption.IGNORE_CASE)

/** Limpieza de DEC-11 antes de buscar. Devuelve título y artista (el de «Artista - Título» si no había). */
fun cleanTitle(title: String, artist: String?): Pair<String, String?> {
    var t = RUIDO.replace(title, "")
    var a = artist
    val guion = t.indexOf(" - ")
    if (guion > 0) {
        val izquierda = t.substring(0, guion).trim()
        if (a == null || izquierda.equals(a, ignoreCase = true)) {
            a = a ?: izquierda
            t = t.substring(guion + 3)
        }
    }
    t = INVITADO.replace(t, "").replace(Regex("""\s+"""), " ").trim()
    return t.ifEmpty { title.trim() } to a
}

/** Segundos que la letra dura de más (+) o de menos (−) respecto a la canción; `null` si la letra no trae duración. */
fun durationDiff(songMs: Long, lyricsS: Double?): Int? = lyricsS?.let { (it - songMs / 1000.0).roundToInt() }

/** «Cambiar letra» aparece si difieren más de 2 s (DEC-11). */
fun needsChange(songMs: Long, lyricsS: Double?): Boolean = lyricsS != null && abs(lyricsS - songMs / 1000.0) > 2

/** Más parecida primero; sin duración al final; ante empate, sincronizada antes que solo texto. */
fun sortByMatch(results: List<LrclibResult>, songMs: Long): List<LrclibResult> = results.sortedWith(
    compareBy({ r -> r.durationS?.let { abs(it - songMs / 1000.0) } ?: Double.MAX_VALUE }, { if (it.synced != null) 0 else 1 }),
)
