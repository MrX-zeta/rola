package com.luis.rola.core.database

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Fila de «Letras descargadas» (SCR-71): sin el contenido, con su tamaño en bytes. */
data class SavedLyricsRow(
    @ColumnInfo(name = "media_id") val mediaId: Long,
    val synced: Boolean,
    val bytes: Long,
)

@Dao
interface LyricsDao {
    @Query("SELECT * FROM lyrics WHERE media_id = :mediaId")
    suspend fun get(mediaId: Long): LyricsEntity?

    @Upsert
    suspend fun upsert(lyrics: LyricsEntity)

    @Query("UPDATE lyrics SET offset_ms = :offsetMs WHERE media_id = :mediaId")
    suspend fun setOffset(mediaId: Long, offsetMs: Int)

    @Query("DELETE FROM lyrics WHERE media_id = :mediaId")
    suspend fun delete(mediaId: Long)

    @Query("DELETE FROM lyrics")
    suspend fun deleteAll()

    @Query("SELECT media_id, synced, LENGTH(CAST(content AS BLOB)) AS bytes FROM lyrics")
    fun saved(): Flow<List<SavedLyricsRow>>
}
