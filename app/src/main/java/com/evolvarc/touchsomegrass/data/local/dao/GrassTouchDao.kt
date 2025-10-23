package com.evolvarc.touchsomegrass.data.local.dao

import androidx.room.*
import com.evolvarc.touchsomegrass.data.local.entity.GrassTouchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GrassTouchDao {
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrassTouch(grassTouch: GrassTouchEntity)
    
    @Query("SELECT * FROM grass_touches ORDER BY timestamp DESC")
    fun getAllGrassTouches(): Flow<List<GrassTouchEntity>>
    
    @Query("SELECT * FROM grass_touches WHERE date = :date ORDER BY timestamp DESC")
    suspend fun getGrassTouchesForDate(date: String): List<GrassTouchEntity>
    
    @Query("SELECT COUNT(*) FROM grass_touches WHERE date = :date")
    suspend fun getGrassTouchCountForDate(date: String): Int
    
    @Query("SELECT COUNT(*) FROM grass_touches")
    suspend fun getTotalGrassTouchCount(): Int
    
    @Query("SELECT * FROM grass_touches ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastGrassTouch(): GrassTouchEntity?
    
    @Query("SELECT * FROM grass_touches WHERE date >= :startDate AND date <= :endDate ORDER BY timestamp DESC")
    fun getGrassTouchesForDateRange(startDate: String, endDate: String): Flow<List<GrassTouchEntity>>
    
    @Query("SELECT COUNT(*) FROM grass_touches WHERE date >= :startDate AND date <= :endDate")
    suspend fun getGrassTouchCountForRange(startDate: String, endDate: String): Int
    
    @Query("DELETE FROM grass_touches")
    suspend fun deleteAllGrassTouches()
}
