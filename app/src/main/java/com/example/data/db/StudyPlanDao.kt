package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyPlanDao {
    @Query("SELECT * FROM timetable_slots ORDER BY id ASC")
    fun getAllSlots(): Flow<List<TimeTableSlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlots(slots: List<TimeTableSlotEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlot(slot: TimeTableSlotEntity)

    @Query("UPDATE timetable_slots SET isCompleted = :isCompleted WHERE id = :slotId")
    suspend fun updateSlotCompletion(slotId: Long, isCompleted: Boolean)

    @Query("DELETE FROM timetable_slots WHERE id = :slotId")
    suspend fun deleteSlot(slotId: Long)

    @Query("DELETE FROM timetable_slots")
    suspend fun clearAllSlots()
}
