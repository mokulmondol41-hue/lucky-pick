package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.FavoriteTool
import com.example.data.model.ResultHistory

@Database(entities = [ResultHistory::class, FavoriteTool::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract val resultDao: ResultDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lucky_pick_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
