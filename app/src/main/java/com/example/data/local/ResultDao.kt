package com.example.data.local

import androidx.room.*
import com.example.data.model.FavoriteTool
import com.example.data.model.ResultHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface ResultDao {
    @Query("SELECT * FROM result_history ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<ResultHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: ResultHistory)

    @Query("DELETE FROM result_history WHERE id = :id")
    suspend fun deleteHistoryItem(id: Int)

    @Query("DELETE FROM result_history")
    suspend fun clearHistory()

    @Query("SELECT * FROM favorite_tools")
    fun getFavoriteTools(): Flow<List<FavoriteTool>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteTool)

    @Query("DELETE FROM favorite_tools WHERE toolId = :toolId")
    suspend fun deleteFavorite(toolId: String)
}
