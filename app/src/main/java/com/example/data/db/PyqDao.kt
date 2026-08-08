package com.example.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PyqDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: PyqAttemptEntity)

    @Query("SELECT * FROM pyq_attempts ORDER BY timestamp DESC")
    fun getAllAttempts(): Flow<List<PyqAttemptEntity>>

    @Query("SELECT * FROM pyq_attempts WHERE exam = :exam ORDER BY timestamp DESC")
    fun getAttemptsByExam(exam: String): Flow<List<PyqAttemptEntity>>

    @Query("DELETE FROM pyq_attempts")
    suspend fun clearAllAttempts()
}
