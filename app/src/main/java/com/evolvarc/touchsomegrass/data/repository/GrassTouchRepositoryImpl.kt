package com.evolvarc.touchsomegrass.data.repository

import com.evolvarc.touchsomegrass.data.local.dao.GrassTouchDao
import com.evolvarc.touchsomegrass.data.local.entity.GrassTouchEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GrassTouchRepositoryImpl @Inject constructor(
    private val grassTouchDao: GrassTouchDao
) : GrassTouchRepository {
    
    override suspend fun insertGrassTouch(grassTouch: GrassTouchEntity) {
        grassTouchDao.insertGrassTouch(grassTouch)
    }
    
    override fun getAllGrassTouches(): Flow<List<GrassTouchEntity>> {
        return grassTouchDao.getAllGrassTouches()
    }
    
    override suspend fun getGrassTouchesForDate(date: String): List<GrassTouchEntity> {
        return grassTouchDao.getGrassTouchesForDate(date)
    }
    
    override suspend fun getGrassTouchCountForDate(date: String): Int {
        return grassTouchDao.getGrassTouchCountForDate(date)
    }
    
    override suspend fun getTotalGrassTouchCount(): Int {
        return grassTouchDao.getTotalGrassTouchCount()
    }
    
    override suspend fun getLastGrassTouch(): GrassTouchEntity? {
        return grassTouchDao.getLastGrassTouch()
    }
    
    override fun getGrassTouchesForDateRange(startDate: String, endDate: String): Flow<List<GrassTouchEntity>> {
        return grassTouchDao.getGrassTouchesForDateRange(startDate, endDate)
    }
    
    override suspend fun getGrassTouchCountForRange(startDate: String, endDate: String): Int {
        return grassTouchDao.getGrassTouchCountForRange(startDate, endDate)
    }
    
    override suspend fun deleteAllGrassTouches() {
        grassTouchDao.deleteAllGrassTouches()
    }
}
