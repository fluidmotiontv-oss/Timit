package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "super_puff_memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "TIM", "SUPER_PUFF", "SECURITY_CORE"
    val content: String,
    val d9Timestamp: String,
    val gregorianTimeMs: Long = System.currentTimeMillis(),
    val category: String = "CHAT", // "CHAT", "SECURITY_SCAN", "DIRECTIVE", "SYSTEM"
    val isImportant: Boolean = false
)

@Dao
interface MemoryDao {
    @Query("SELECT * FROM super_puff_memories ORDER BY gregorianTimeMs ASC")
    fun getAllMemories(): Flow<List<MemoryEntity>>

    @Query("SELECT * FROM super_puff_memories WHERE isImportant = 1 ORDER BY gregorianTimeMs DESC")
    fun getImportantDirectives(): Flow<List<MemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: MemoryEntity): Long

    @Query("DELETE FROM super_puff_memories WHERE id = :id")
    suspend fun deleteMemory(id: Long)

    @Query("SELECT COUNT(*) FROM super_puff_memories")
    suspend fun getMemoryCount(): Int
}
