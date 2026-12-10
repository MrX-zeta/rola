package com.luis.rola.core.lyrics

import kotlin.math.abs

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

/** Más de 2 s de diferencia (DEC-11): sin la marca «Igual» en «Cambiar letra». */
fun needsChange(songMs: Long, lyricsS: Double?): Boolean = lyricsS != null && abs(lyricsS - songMs / 1000.0) > 2

/** Más parecida primero; sin duración al final; ante empate, sincronizada antes que solo texto. */
fun sortByMatch(results: List<LrclibResult>, songMs: Long): List<LrclibResult> = results.sortedWith(
    compareBy({ r -> r.durationS?.let { abs(it - songMs / 1000.0) } ?: Double.MAX_VALUE }, { if (it.synced != null) 0 else 1 }),
)

/** La misma fila para el usuario (DEC-39): título, artista, tipo y duración (±1 s). Una instrumental no tapa a una con texto. */
fun LrclibResult.sameVersion(o: LrclibResult): Boolean =
    title.equals(o.title, ignoreCase = true) && artist.equals(o.artist, ignoreCase = true) &&
        (synced != null) == (o.synced != null) && (plain != null || synced != null) == (o.plain != null || o.synced != null) &&
        if (durationS == null || o.durationS == null) durationS == o.durationS else abs(durationS - o.durationS) <= 1

/** Deja la primera de cada grupo de versiones repetidas, en el mismo orden. */
fun collapseRepeated(results: List<LrclibResult>): List<LrclibResult> =
    results.fold(emptyList()) { quedan, r -> if (quedan.any(r::sameVersion)) quedan else quedan + r }
