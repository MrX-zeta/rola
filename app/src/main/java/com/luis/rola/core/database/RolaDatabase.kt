package com.luis.rola.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteEntity::class, PlaylistEntity::class, PlaylistSongEntity::class,
        PlayHistoryEntity::class, QueueEntity::class, LyricsEntity::class,
    ],
    version = 3,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)], // solo agregan tablas
)
abstract class RolaDatabase : RoomDatabase() {
    abstract fun favorites(): FavoriteDao
    abstract fun playlists(): PlaylistDao
    abstract fun history(): HistoryDao
    abstract fun queue(): QueueDao
    abstract fun lyrics(): LyricsDao
}
