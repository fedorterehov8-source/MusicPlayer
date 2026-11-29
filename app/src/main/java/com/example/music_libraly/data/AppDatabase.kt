package com.example.music_libraly.com.example.music_libraly.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [MusicalCompositionEntity::class, PlaylistEntity::class],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun musicalCompositionDao(): MusicalCompositionDao
    abstract fun playlistDao(): PlaylistDao
}

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // В SQLite нельзя просто удалить колонку, нужно пересоздать таблицу
        // 1. Создаем временную таблицу с новой структурой
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS `compositions_new` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `author_name` TEXT NOT NULL,
                `music_name` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `music_genre` TEXT NOT NULL,
                `playlistId` INTEGER,
                `audioUri` TEXT,
                `coverUri` TEXT
            )
        """.trimIndent())

        // 2. Копируем данные из старой таблицы (без duration)
        database.execSQL("""
            INSERT INTO `compositions_new` (`id`, `author_name`, `music_name`, `description`, `music_genre`, `playlistId`, `audioUri`, `coverUri`)
            SELECT `id`, `author_name`, `music_name`, `description`, `music_genre`, `playlistId`, `audioUri`, `coverUri`
            FROM `compositions`
        """.trimIndent())

        // 3. Удаляем старую таблицу
        database.execSQL("DROP TABLE `compositions`")

        // 4. Переименовываем новую таблицу
        database.execSQL("ALTER TABLE `compositions_new` RENAME TO `compositions`")

        // 5. Восстанавливаем индекс для playlistId
        database.execSQL("CREATE INDEX IF NOT EXISTS `index_compositions_playlistId` ON `compositions` (`playlistId`)")
    }

}