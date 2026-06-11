package com.example.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "study_progress")
data class StudyProgress(
    @PrimaryKey val chapterId: String,
    val categoryId: String,
    val subjectId: String,
    val chapterTitle: String,
    val currentProgressPercent: Int, // 0 to 100
    val lastReadTimestamp: Long,
    val ratingProgress: Float = 0f,
    val isBookmarked: Boolean = false,
    val personalNotes: String = ""
) : Serializable

@Entity(tableName = "quiz_results")
data class QuizResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val quizId: String,
    val quizTitle: String,
    val category: String,
    val subject: String,
    val score: Int,
    val totalQuestions: Int,
    val dateTaken: Long,
    val timeSpentSeconds: Int,
    val isMockTest: Boolean = false
) : Serializable

@Entity(tableName = "offline_chapters")
data class OfflineChapter(
    @PrimaryKey val chapterId: String,
    val title: String,
    val subjectId: String,
    val categoryId: String,
    val downloadTimestamp: Long,
    val localFilePath: String = ""
) : Serializable

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val email: String,
    val displayName: String,
    val phoneOtp: String = "",
    val isLoggedIn: Boolean = false,
    val dailyStreak: Int = 0,
    val totalExperiencePoints: Int = 0,
    val lastActiveTimestamp: Long = 0L,
    val examGoal: String = ""
) : Serializable

@Entity(tableName = "local_pdf_books")
data class LocalPdfBook(
    @PrimaryKey val id: String,
    val title: String,
    val subject: String,
    val category: String,
    val author: String,
    val filePath: String, // Path to local storage PDF file
    val fileSize: Long,
    val dateAdded: Long,
    val lastPageRead: Int = 0,
    val totalPages: Int = 0
) : Serializable
