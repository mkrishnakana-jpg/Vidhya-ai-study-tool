package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CampusDao {
    @Query("SELECT * FROM campus_notes ORDER BY id DESC")
    fun getAllCampusPosts(): Flow<List<CampusNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampusPost(post: CampusNoteEntity)

    @Query("UPDATE campus_notes SET upvotes = upvotes + 1 WHERE id = :postId")
    suspend fun upvotePost(postId: Long)
}
