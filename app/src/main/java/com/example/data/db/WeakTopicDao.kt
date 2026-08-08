package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WeakTopicDao {
    @Query("SELECT * FROM weak_topics ORDER BY isResolved ASC, accuracyPercentage ASC")
    fun getAllWeakTopics(): Flow<List<WeakTopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeakTopic(topic: WeakTopicEntity)

    @Query("UPDATE weak_topics SET isResolved = :isResolved WHERE id = :topicId")
    suspend fun updateResolvedStatus(topicId: Long, isResolved: Boolean)
}
