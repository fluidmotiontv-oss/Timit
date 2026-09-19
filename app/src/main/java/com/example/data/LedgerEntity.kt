package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "economic_ledger_entries")
data class LedgerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val entryType: String, // "CREDIT", "DEBIT", "ASSET_REGISTRATION", "NODE_YIELD"
    val currency: String = "NEC", // "NEC" (Native Electronic Currency), "D9_CREDITS"
    val amount: Double,
    val description: String,
    val assetManifestRef: String? = null,
    val digitalSignature: String, // Cryptographic hash/signature
    val d9Timestamp: String,
    val gregorianTimeMs: Long = System.currentTimeMillis()
)

@Dao
interface LedgerDao {
    @Query("SELECT * FROM economic_ledger_entries ORDER BY gregorianTimeMs DESC")
    fun getAllEntries(): Flow<List<LedgerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: LedgerEntity): Long

    @Query("SELECT SUM(amount) FROM economic_ledger_entries WHERE entryType = 'CREDIT' AND currency = 'NEC'")
    fun getTotalNecCredits(): Flow<Double?>

    @Query("SELECT SUM(amount) FROM economic_ledger_entries WHERE entryType = 'DEBIT' AND currency = 'NEC'")
    fun getTotalNecDebits(): Flow<Double?>

    @Query("SELECT COUNT(*) FROM economic_ledger_entries")
    suspend fun getEntryCount(): Int
}
