package com.luis.rola.core.data

import android.database.sqlite.SQLiteException
import com.luis.rola.core.database.SearchRecentDao
import com.luis.rola.core.database.SearchRecentEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Recientes de Buscar (DEC-33, TBL-SEARCH-RECENTS): solo canciones, nunca lo que se escribió. */
class SearchRecents(
    private val dao: SearchRecentDao,
    songs: Flow<List<Song>>,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    /** La más reciente primero; las que ya no están en el teléfono no se ven. */
    val songs: Flow<List<Song>> = combine(dao.ids(), songs) { ids, all -> existing(ids, all.associateBy { it.id }) }

    suspend fun record(mediaId: Long) {
        // Disco lleno: se pierde la reciente, no la música.
        try {
            dao.add(SearchRecentEntity(mediaId, clock()))
        } catch (_: SQLiteException) {
        }
    }

    /** Quita una; devuelve cómo deshacerlo, o `null` si el disco falló (no se quitó nada). */
    suspend fun remove(mediaId: Long): (suspend () -> Unit)? = undoable { listOfNotNull(dao.take(mediaId)) }

    /** Quita todas; devuelve cómo deshacerlo, o `null` si el disco falló. */
    suspend fun clear(): (suspend () -> Unit)? = undoable { dao.takeAll() }

    private suspend fun undoable(take: suspend () -> List<SearchRecentEntity>): (suspend () -> Unit)? = try {
        val rows = take()
        suspend {
            try {
                dao.restore(rows)
            } catch (_: SQLiteException) { // disco lleno: se pierde el «Deshacer», no la app
            }
        }
    } catch (_: SQLiteException) {
        null
    }
}
