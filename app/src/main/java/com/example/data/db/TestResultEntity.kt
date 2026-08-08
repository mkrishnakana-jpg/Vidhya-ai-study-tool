package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_results")
data class TestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val testTitle: String, // "JEE Advanced Full Physics Mock #3"
    val subject: String,   // Physics, Chemistry, Math, Full Syllabus
    val totalQuestions: Int,
    val correctAnswers: Int,
    val wrongAnswers: Int,
    val scorePercentage: Int,
    val dateTimestamp: Long = System.currentTimeMillis(),
    val timeSpentMinutes: Int
)
