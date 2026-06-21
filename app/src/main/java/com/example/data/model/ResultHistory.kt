package com.example.data.model

import androidx.room.*

@Entity(tableName = "result_history")
data class ResultHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "tool_id") val toolId: String,
    @ColumnInfo(name = "tool_name") val toolName: String,
    @ColumnInfo(name = "result") val result: String,
    @ColumnInfo(name = "timestamp") val timestamp: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "details") val details: String? = null
)
