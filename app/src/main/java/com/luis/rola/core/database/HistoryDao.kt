package com.luis.rola.core.database

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** Cuántas veces y cuándo por última vez sonó una canción. */
data class PlayStats(
    @ColumnInfo(name = "media_id") val mediaId: Long,
    val plays: Int,
    @ColumnInfo(name = "last_played_at") val lastPlayedAt: Long,
)

/** Tope del historial (DEC-32): se quedan las más recientes. */
const val HISTORIAL_MAXIMO = 5_000

@Dao
abstract class HistoryDao {
    @Insert
    protected abstract suspend fun insert(play: PlayHistoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertAll(rows: List<PlayHistoryEntity>)

    @Query("DELETE FROM play_history WHERE id NOT IN (SELECT id FROM play_history ORDER BY played_at DESC, id DESC LIMIT $HISTORIAL_MAXIMO)")
    protected abstract suspend fun trim()

    @Query("SELECT * FROM play_history")
    protected abstract suspend fun all(): List<PlayHistoryEntity>

    @Query("DELETE FROM play_history")
    protected abstract suspend fun deleteAll()

    @Transaction
    open suspend fun add(play: PlayHistoryEntity) {
        insert(play)
        trim()
    }

    /** Borra todo y devuelve lo borrado, para «Deshacer». */
    @Transaction
    open suspend fun takeAll(): List<PlayHistoryEntity> = all().also { deleteAll() }

    /** Devuelve filas borradas con su id y fecha; una escucha nueva no choca (id mayor). */
    @Transaction
    open suspend fun restore(rows: List<PlayHistoryEntity>) {
        insertAll(rows)
        trim()
    }

    @Query("SELECT media_id, COUNT(*) AS plays, MAX(played_at) AS last_played_at FROM play_history GROUP BY media_id")
    abstract fun stats(): Flow<List<PlayStats>>
}
