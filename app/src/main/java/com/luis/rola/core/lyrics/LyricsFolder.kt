package com.luis.rola.core.lyrics

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import androidx.core.net.toUri

/** Carpeta de letras elegida por el usuario (DEC-10). */
interface LyricsFolder {
    /** Contenido del `.lrc` con el mismo nombre base que [audioFileName], o `null`. */
    suspend fun find(folderUri: String, audioFileName: String): String?

    /** Nombre de la carpeta; `null` si ya no hay acceso (permiso revocado o carpeta borrada). */
    suspend fun name(folderUri: String): String?
}

/** Storage Access Framework sin librerías (research §4). Llamar fuera del hilo principal. */
class SafLyricsFolder(private val context: Context) : LyricsFolder {

    override suspend fun find(folderUri: String, audioFileName: String): String? = runCatching {
        val arbol = folderUri.toUri()
        val buscado = audioFileName.substringBeforeLast('.') + ".lrc"
        val hijos = DocumentsContract.buildChildDocumentsUriUsingTree(arbol, DocumentsContract.getTreeDocumentId(arbol))
        // shortcut: solo el primer nivel de la carpeta, sin subcarpetas; ampliar si Brian lo pide.
        val id = context.contentResolver.query(hijos, arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME), null, null, null)
            ?.use { c ->
                generateSequence { if (c.moveToNext()) c else null }
                    .firstOrNull { it.getString(1).equals(buscado, ignoreCase = true) }
                    ?.getString(0)
            } ?: return@runCatching null
        val bytes = context.contentResolver.openInputStream(DocumentsContract.buildDocumentUriUsingTree(arbol, id))?.use {
            readCapped(it, MAX_LETRA_BYTES + 1)
        } ?: return@runCatching null
        // Validación (INV-10): ni enorme ni binario.
        bytes.takeIf { it.size <= MAX_LETRA_BYTES && 0.toByte() !in it }?.toString(Charsets.UTF_8)?.removePrefix("\uFEFF")
    }.getOrNull()

    override suspend fun name(folderUri: String): String? = runCatching {
        val arbol = folderUri.toUri()
        val raiz = DocumentsContract.buildDocumentUriUsingTree(arbol, DocumentsContract.getTreeDocumentId(arbol))
        context.contentResolver.query(raiz, arrayOf(Document.COLUMN_DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) it.getString(0) else null }
    }.getOrNull()
}

/** Lee hasta [max] bytes (InputStream.readNBytes es de API 33). Sirve igual para archivos y respuestas de red. */
internal fun readCapped(input: java.io.InputStream, max: Int): ByteArray {
    val out = java.io.ByteArrayOutputStream()
    val buf = ByteArray(8 * 1024)
    while (out.size() < max) {
        val n = input.read(buf, 0, minOf(buf.size, max - out.size()))
        if (n < 0) break
        out.write(buf, 0, n)
    }
    return out.toByteArray()
}
