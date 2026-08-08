package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(user: UserProfileEntity)

    @Query("UPDATE user_profile SET completedHoursToday = :hours WHERE id = 1")
    suspend fun updateCompletedHours(hours: Float)

    @Query("UPDATE user_profile SET subscriptionTier = :tier WHERE id = 1")
    suspend fun updateSubscriptionTier(tier: String)

    @Query("UPDATE user_profile SET remainingAiDoubtsToday = :count WHERE id = 1")
    suspend fun updateRemainingDoubts(count: Int)

    @Query("UPDATE user_profile SET userXp = userXp + :xpGained WHERE id = 1")
    suspend fun addXp(xpGained: Int)
}

