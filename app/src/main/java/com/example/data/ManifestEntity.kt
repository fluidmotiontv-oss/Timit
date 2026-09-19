package com.example.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "project_manifests")
data class ManifestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val manifestCode: String, // e.g. "MAN-D9-001"
    val title: String,
    val category: String, // "E_BOOK", "STOREFRONT", "MEDIA_SCRIPT", "COMEDY_LOCALIZATION", "CLOCK_BACKBONE"
    val details: String,
    val status: String = "ACTIVE", // "ACTIVE", "SECURED", "DEPLOYED"
    val metadataJson: String? = null,
    val d9Timestamp: String,
    val gregorianTimeMs: Long = System.currentTimeMillis()
)

@Dao
interface ManifestDao {
    @Query("SELECT * FROM project_manifests ORDER BY gregorianTimeMs DESC")
    fun getAllManifests(): Flow<List<ManifestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertManifest(manifest: ManifestEntity): Long

    @Query("DELETE FROM project_manifests WHERE id = :id")
    suspend fun deleteManifest(id: Long)

    @Query("SELECT COUNT(*) FROM project_manifests")
    suspend fun getManifestCount(): Int
}
