package com.example.data.local

import androidx.room.*
import com.example.data.models.OfflineChapter
import com.example.data.models.QuizResult
import com.example.data.models.StudyProgress
import com.example.data.models.UserProfile
import com.example.data.models.LocalPdfBook
import kotlinx.coroutines.flow.Flow

@Dao
interface EduDao {

    // --- Study Progress Queries ---
    @Query("SELECT * FROM study_progress ORDER BY lastReadTimestamp DESC")
    fun getAllProgressFlow(): Flow<List<StudyProgress>>

    @Query("SELECT * FROM study_progress WHERE chapterId = :chapterId LIMIT 1")
    suspend fun getProgressForChapter(chapterId: String): StudyProgress?

    @Query("SELECT * FROM study_progress WHERE isBookmarked = 1 ORDER BY lastReadTimestamp DESC")
    fun getBookmarkedProgressFlow(): Flow<List<StudyProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProgress(progress: StudyProgress)

    @Query("UPDATE study_progress SET isBookmarked = :bookmarked WHERE chapterId = :chapterId")
    suspend fun updateBookmark(chapterId: String, bookmarked: Boolean)

    @Query("UPDATE study_progress SET personalNotes = :notes WHERE chapterId = :chapterId")
    suspend fun updateNotes(chapterId: String, notes: String)

    // --- Quiz Results Queries ---
    @Query("SELECT * FROM quiz_results ORDER BY dateTaken DESC")
    fun getAllQuizResultsFlow(): Flow<List<QuizResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveQuizResult(result: QuizResult)

    @Query("SELECT SUM(score) FROM quiz_results")
    fun getTotalScoreFlow(): Flow<Int?>

    // --- Offline Chapters Queries ---
    @Query("SELECT * FROM offline_chapters ORDER BY downloadTimestamp DESC")
    fun getAllOfflineChaptersFlow(): Flow<List<OfflineChapter>>

    @Query("SELECT EXISTS(SELECT 1 FROM offline_chapters WHERE chapterId = :chapterId)")
    fun isChapterDownloadedFlow(chapterId: String): Flow<Boolean>

    @Query("SELECT * FROM offline_chapters WHERE chapterId = :chapterId LIMIT 1")
    suspend fun getOfflineChapter(chapterId: String): OfflineChapter?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveOfflineChapter(chapter: OfflineChapter)

    @Query("DELETE FROM offline_chapters WHERE chapterId = :chapterId")
    suspend fun deleteOfflineChapter(chapterId: String)

    // --- User Profile Queries ---
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile LIMIT 1")
    suspend fun getUserProfile(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserProfile(profile: UserProfile)

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()

    // --- Local PDF Books Queries ---
    @Query("SELECT * FROM local_pdf_books ORDER BY dateAdded DESC")
    fun getAllLocalPdfBooksFlow(): Flow<List<LocalPdfBook>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveLocalPdfBook(book: LocalPdfBook)

    @Query("DELETE FROM local_pdf_books WHERE id = :id")
    suspend fun deleteLocalPdfBook(id: String)

    @Query("UPDATE local_pdf_books SET lastPageRead = :page WHERE id = :id")
    suspend fun updatePdfLastPageRead(id: String, page: Int)
}
