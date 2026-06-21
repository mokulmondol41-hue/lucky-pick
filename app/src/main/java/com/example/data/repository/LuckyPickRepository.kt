package com.example.data.repository

import com.example.data.local.ResultDao
import com.example.data.model.FavoriteTool
import com.example.data.model.ResultHistory
import kotlinx.coroutines.flow.Flow

class LuckyPickRepository(private val resultDao: ResultDao) {
    val allHistory: Flow<List<ResultHistory>> = resultDao.getAllHistory()
    val favoriteTools: Flow<List<FavoriteTool>> = resultDao.getFavoriteTools()

    suspend fun insertHistory(item: ResultHistory) {
        resultDao.insertHistory(item)
    }

    suspend fun deleteHistoryItem(id: Int) {
        resultDao.deleteHistoryItem(id)
    }

    suspend fun clearHistory() {
        resultDao.clearHistory()
    }

    suspend fun insertFavorite(toolId: String) {
        resultDao.insertFavorite(FavoriteTool(toolId, true))
    }

    suspend fun deleteFavorite(toolId: String) {
        resultDao.deleteFavorite(toolId)
    }
}
