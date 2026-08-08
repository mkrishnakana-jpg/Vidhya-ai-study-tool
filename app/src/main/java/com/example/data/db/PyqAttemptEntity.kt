package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pyq_attempts")
data class PyqAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val pyqId: String,
    val exam: String,
    val subject: String,
    val topic: String,
    val year: Int,
    val isCompleted: Boolean,
    val attemptsCount: Int,
    val hintsUsed: Int,
    val timeTakenSeconds: Long,
    val mistakeTypes: String, // Comma-separated mistake types
    val timestamp: Long = System.currentTimeMillis()
)
