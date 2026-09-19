package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/**
 * SecurityLogs entity to store persistent interaction history, security events,
 * and bodyguard event logs, ensuring persistence required for the Super Puff persona.
 */
@Entity(tableName = "security_logs")
data class SecurityLogs(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventType: String, // "INTERACTION", "PERIMETER_SCAN", "SHIELD_ALERT", "PROTOCOL_ACTIVATION", "TEMPORAL_SYNC"
    val actor: String, // "SUPER_PUFF", "TIM", "SECURITY_CORE", "SYSTEM"
    val summary: String,
    val details: String,
    val securityLevel: String = "INFO", // "INFO", "GUARD_SECURE", "TACTICAL", "ALERT"
    val d9Timestamp: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Dao
interface SecurityLogsDao {

    // --- Insertion Methods ---

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SecurityLogs): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(logs: List<SecurityLogs>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLogs(vararg logs: SecurityLogs)

    // --- Retrieval Methods Ordered by Dragon 9 Temporal Timestamp ---

    /**
     * Retrieves all security logs ordered by the Dragon 9 temporal timestamp (newest first).
     */
    @Query("SELECT * FROM security_logs ORDER BY d9Timestamp DESC, timestampMs DESC")
    fun getLogsOrderedByDragon9Timestamp(): Flow<List<SecurityLogs>>

    /**
     * Retrieves all security logs ordered by the Dragon 9 temporal timestamp (chronological, oldest first).
     */
    @Query("SELECT * FROM security_logs ORDER BY d9Timestamp ASC, timestampMs ASC")
    fun getLogsOrderedByDragon9TimestampAsc(): Flow<List<SecurityLogs>>

    /**
     * One-shot fetch of logs ordered by Dragon 9 temporal timestamp.
     */
    @Query("SELECT * FROM security_logs ORDER BY d9Timestamp DESC, timestampMs DESC")
    suspend fun getLogsOrderedByDragon9TimestampList(): List<SecurityLogs>

    /**
     * Default stream of all security logs ordered by Dragon 9 temporal timestamp.
     */
    @Query("SELECT * FROM security_logs ORDER BY d9Timestamp DESC, timestampMs DESC")
    fun getAllSecurityLogs(): Flow<List<SecurityLogs>>

    /**
     * Retrieves recent security logs up to the specified limit ordered by Dragon 9 temporal timestamp.
     */
    @Query("SELECT * FROM security_logs ORDER BY d9Timestamp DESC, timestampMs DESC LIMIT :limit")
    fun getRecentLogs(limit: Int): Flow<List<SecurityLogs>>

    /**
     * Retrieves logs filtered by event type ordered by Dragon 9 temporal timestamp.
     */
    @Query("SELECT * FROM security_logs WHERE eventType = :eventType ORDER BY d9Timestamp DESC, timestampMs DESC")
    fun getLogsByEventType(eventType: String): Flow<List<SecurityLogs>>

    /**
     * Retrieves logs filtered by actor ordered by Dragon 9 temporal timestamp.
     */
    @Query("SELECT * FROM security_logs WHERE actor = :actor ORDER BY d9Timestamp DESC, timestampMs DESC")
    fun getLogsByActor(actor: String): Flow<List<SecurityLogs>>

    /**
     * Returns total count of logs in the security vault.
     */
    @Query("SELECT COUNT(*) FROM security_logs")
    suspend fun getLogCount(): Int

    // --- Deletion Methods to Manage Database Size ---

    /**
     * Trims older logs to maintain a maximum database capacity.
     * Deletes all logs outside the newest :maxLogsToKeep entries.
     */
    @Query("DELETE FROM security_logs WHERE id NOT IN (SELECT id FROM (SELECT id FROM security_logs ORDER BY d9Timestamp DESC, timestampMs DESC LIMIT :maxLogsToKeep))")
    suspend fun trimOlderLogs(maxLogsToKeep: Int): Int

    /**
     * Deletes the oldest N logs to free up storage space.
     */
    @Query("DELETE FROM security_logs WHERE id IN (SELECT id FROM (SELECT id FROM security_logs ORDER BY d9Timestamp ASC, timestampMs ASC LIMIT :count))")
    suspend fun deleteOldestLogs(count: Int): Int

    /**
     * Deletes logs older than a given epoch millisecond timestamp.
     */
    @Query("DELETE FROM security_logs WHERE timestampMs < :cutoffTimestampMs")
    suspend fun deleteLogsOlderThan(cutoffTimestampMs: Long): Int

    /**
     * Deletes logs older than a specific Dragon 9 temporal timestamp string.
     */
    @Query("DELETE FROM security_logs WHERE d9Timestamp < :cutoffD9Timestamp")
    suspend fun deleteLogsOlderThanD9Timestamp(cutoffD9Timestamp: String): Int

    /**
     * Deletes a single log by its primary key ID.
     */
    @Query("DELETE FROM security_logs WHERE id = :id")
    suspend fun deleteLogById(id: Long): Int

    /**
     * Clears all security logs from the vault.
     */
    @Query("DELETE FROM security_logs")
    suspend fun clearAllLogs(): Int

    /**
     * Helper to insert a log and automatically prune older logs beyond maxCapacity.
     */
    @Transaction
    suspend fun insertAndManageSize(log: SecurityLogs, maxLogsToKeep: Int = 500): Long {
        val insertedId = insertLog(log)
        trimOlderLogs(maxLogsToKeep)
        return insertedId
    }
}
