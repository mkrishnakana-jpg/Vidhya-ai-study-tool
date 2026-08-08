package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timetable_slots")
data class TimeTableSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timeRange: String, // e.g. "06:00 AM - 08:30 AM"
    val subject: String,   // Physics, Chemistry, Mathematics, Mock Test, Active Recall
    val topic: String,     // e.g. "Rotational Motion & Inertia Problems"
    val durationMinutes: Int,
    val isCompleted: Boolean = false,
    val slotType: String = "CORE" // CORE, PRACTICE, REVISION, BREAK
)
