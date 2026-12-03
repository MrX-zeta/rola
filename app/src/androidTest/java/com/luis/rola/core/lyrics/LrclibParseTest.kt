package com.luis.rola.core.lyrics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** En el emulador porque org.json es un stub en la JVM. Respuestas inventadas (INV-10). */
class LrclibParseTest {

    private val objeto = """
        {"id": 42, "trackName": "Inventada", "artistName": "Nadie", "albumName": "Disco", "duration": 201.5,
         "instrumental": false, "plainLyrics": "la la", "syncedLyrics": "[00:01.00] la la"}
    """

    @Test
    fun objetoCompleto() = assertEquals(
        LrclibResult(42, "Inventada", "Nadie", "Disco", 201.5, false, "[00:01.00] la la", "la la"),
        parseGet(objeto),
    )

    @Test
    fun nulosDeJsonSonNulos() {
        val r = parseGet("""{"id": 1, "trackName": "A", "artistName": "B", "albumName": null, "duration": null,
            "instrumental": true, "plainLyrics": null, "syncedLyrics": null}""")!!
        assertNull(r.album)
        assertNull(r.durationS)
        assertNull(r.synced)
        assertTrue(r.instrumental)
    }

    @Test
    fun faltantesOTiposErroneosNoSonResultado() {
        assertNull(parseGet("""{"trackName": "A", "artistName": "B"}"""))
        assertNull(parseGet("""{"id": "no", "trackName": "A", "artistName": "B"}"""))
        assertNull(parseGet("<html>"))
    }

    @Test
    fun busquedaOmiteLosIlegibles() {
        assertEquals(listOf(42L), parseSearch("[$objeto, {\"id\": 3}]").map { it.id })
        assertTrue(parseSearch("[]").isEmpty())
        assertTrue(parseSearch("{}").isEmpty())
    }
}
