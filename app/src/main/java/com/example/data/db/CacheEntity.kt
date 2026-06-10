package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "api_cache")
data class CacheEntity(
    @PrimaryKey val cacheKey: String,
    val jsonContent: String,
    val createdAt: Long = System.currentTimeMillis()
)
