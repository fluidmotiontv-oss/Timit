package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MemoryEntity::class,
        LedgerEntity::class,
        ManifestEntity::class,
        SecurityLogs::class
    ],
    version = 2,
    exportSchema = false
)
abstract class SuperPuffDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
    abstract fun ledgerDao(): LedgerDao
    abstract fun manifestDao(): ManifestDao
    abstract fun securityLogsDao(): SecurityLogsDao

    companion object {
        @Volatile
        private var INSTANCE: SuperPuffDatabase? = null

        fun getDatabase(context: Context): SuperPuffDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SuperPuffDatabase::class.java,
                    "super_puff_guardian_vault.db"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
