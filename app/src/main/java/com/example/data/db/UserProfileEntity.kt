package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Krishna",
    val targetExam: String = "JEE Main & Advanced",
    val classOrCollege: String = "12th Grade / B.Tech Aspirant",
    val prepLevel: String = "Intermediate",
    val targetScoreRank: String = "AIR < 1000 / 99.5 %ile",
    val daysRemaining: Int = 120,
    val examDate: String = "2026-05-15",
    val dailyHoursGoal: Int = 8,
    val completedHoursToday: Float = 4.5f,
    val currentStreak: Int = 14,
    val strongSubjects: String = "Physics, Mathematics",
    val weakSubjects: String = "Organic Chemistry, Electrostatics",
    val subscriptionTier: String = "Pro Trial", // Free, Pro Trial, Pro, Annual
    val isProTrialActive: Boolean = true,
    val trialDaysRemaining: Int = 3,
    val remainingAiDoubtsToday: Int = 50,
    val userXp: Int = 1250,
    val userLevel: Int = 4,
    val collegeBranchPreference: String = "Computer Science / AI",
    val currentCollegeName: String = "IIT Bombay / College Campus",
    val isAccountOnboarded: Boolean = true
)
