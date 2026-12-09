package com.luis.rola.core.media

import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.provider.MediaStore.Audio.Media
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Inserta un WAV en silencio de [segundos] en Music/RolaPrueba y devuelve su id en el MediaStore. */
fun ContentResolver.insertarWav(titulo: String, segundos: Int): Long {
    val uri = insert(
        Media.EXTERNAL_CONTENT_URI,
        ContentValues().apply {
            put(Media.DISPLAY_NAME, "$titulo.wav")
            put(Media.MIME_TYPE, "audio/x-wav")
            put(Media.RELATIVE_PATH, "Music/RolaPrueba")
            put(Media.IS_PENDING, 1)
        },
    )!!
    val datos = 8_000 * segundos
    val wav = ByteBuffer.allocate(44 + datos).order(ByteOrder.LITTLE_ENDIAN).apply {
        put("RIFF".toByteArray()).putInt(36 + datos).put("WAVEfmt ".toByteArray())
        putInt(16).putShort(1).putShort(1).putInt(8_000).putInt(8_000).putShort(1).putShort(8)
        put("data".toByteArray()).putInt(datos)
        put(ByteArray(datos) { 128.toByte() })
    }.array()
    openOutputStream(uri)!!.use { it.write(wav) }
    update(uri, ContentValues().apply { put(Media.IS_PENDING, 0) }, null, null)
    return ContentUris.parseId(uri)
}
