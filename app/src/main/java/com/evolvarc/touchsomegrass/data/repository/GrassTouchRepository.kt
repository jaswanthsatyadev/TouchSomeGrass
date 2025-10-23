package com.evolvarc.touchsomegrass.data.repository

import com.evolvarc.touchsomegrass.data.local.entity.GrassTouchEntity
import kotlinx.coroutines.flow.Flow

interface GrassTouchRepository {
    suspend fun insertGrassTouch(grassTouch: GrassTouchEntity)
    fun getAllGrassTouches(): Flow<List<GrassTouchEntity>>
    suspend fun getGrassTouchesForDate(date: String): List<GrassTouchEntity>
    suspend fun getGrassTouchCountForDate(date: String): Int
    suspend fun getTotalGrassTouchCount(): Int
    suspend fun getLastGrassTouch(): GrassTouchEntity?
    fun getGrassTouchesForDateRange(startDate: String, endDate: String): Flow<List<GrassTouchEntity>>
    suspend fun getGrassTouchCountForRange(startDate: String, endDate: String): Int
    suspend fun deleteAllGrassTouches()
}
