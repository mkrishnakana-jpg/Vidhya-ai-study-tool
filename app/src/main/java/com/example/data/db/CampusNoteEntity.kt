package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "campus_notes")
data class CampusNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // "Notes", "Used Books", "Internship", "Event", "Discount"
    val description: String,
    val authorName: String,
    val collegeName: String,
    val priceOrTag: String, // "Free PDF", "₹250", "Stipend ₹15,000/mo", "20% OFF"
    val contactInfo: String,
    val upvotes: Int = 12
)
