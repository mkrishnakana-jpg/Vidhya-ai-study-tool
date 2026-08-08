package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weak_topics")
data class WeakTopicEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subject: String,      // Mathematics, Physics, Chemistry, CS
    val topicName: String,    // "Definite Integration & Area Under Curve"
    val accuracyPercentage: Int, // e.g. 42%
    val priorityLevel: String,  // HIGH, MEDIUM, LOW
    val recommendedAction: String, // "Solve 20 PYQs on Newton-Leibniz formula"
    val isResolved: Boolean = false
)
