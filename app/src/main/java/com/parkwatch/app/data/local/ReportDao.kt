package com.parkwatch.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * ReportDao — Acceso a datos de Room.
 *
 * Usa Flow<List<ReportEntity>> para que Room notifique cambios
 * automáticamente a los observadores (ViewModel → UI).
 */
@Dao
interface ReportDao {

    @Query("SELECT * FROM reports ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ReportEntity>>

    @Query("SELECT * FROM reports WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ReportEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM reports WHERE id = :id)")
    suspend fun existsById(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(report: ReportEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reports: List<ReportEntity>)

    @Update
    suspend fun update(report: ReportEntity)

    @Query("DELETE FROM reports WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM reports WHERE isPendingSync = 1")
    suspend fun getPendingSync(): List<ReportEntity>

    @Query("DELETE FROM reports")
    suspend fun deleteAll()
}
