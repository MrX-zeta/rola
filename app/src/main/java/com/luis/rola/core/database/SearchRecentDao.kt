package com.luis.rola.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** Tope de recientes de Buscar (DEC-33). */
const val RECIENTES_MAXIMO = 8

@Dao
abstract class SearchRecentDao {
    /** La más reciente primero. */
    @Query("SELECT media_id FROM search_recents ORDER BY played_at DESC")
    abstract fun ids(): Flow<List<Long>>

    // Si ya estaba, solo cambia su hora y sube.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun upsert(row: SearchRecentEntity)

    // Al deshacer, una que se volvió a reproducir entre tanto conserva su hora nueva.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertAll(rows: List<SearchRecentEntity>)

    @Query("DELETE FROM search_recents WHERE media_id NOT IN (SELECT media_id FROM search_recents ORDER BY played_at DESC LIMIT $RECIENTES_MAXIMO)")
    protected abstract suspend fun trim()

    @Query("SELECT * FROM search_recents WHERE media_id = :mediaId")
    protected abstract suspend fun find(mediaId: Long): SearchRecentEntity?

    @Query("SELECT * FROM search_recents")
    protected abstract suspend fun all(): List<SearchRecentEntity>

    @Delete
    protected abstract suspend fun delete(row: SearchRecentEntity)

    @Query("DELETE FROM search_recents")
    protected abstract suspend fun deleteAll()

    @Transaction
    open suspend fun add(row: SearchRecentEntity) {
        upsert(row)
        trim()
    }

    /** Quita una y la devuelve, para «Deshacer»; `null` si no estaba. */
    @Transaction
    open suspend fun take(mediaId: Long): SearchRecentEntity? = find(mediaId)?.also { delete(it) }

    /** Borra todas y las devuelve, para «Deshacer». */
    @Transaction
    open suspend fun takeAll(): List<SearchRecentEntity> = all().also { deleteAll() }

    /** Devuelve filas con su hora original; el tope se respeta aunque entre tanto se hayan sumado otras. */
    @Transaction
    open suspend fun restore(rows: List<SearchRecentEntity>) {
        insertAll(rows)
        trim()
    }
}
