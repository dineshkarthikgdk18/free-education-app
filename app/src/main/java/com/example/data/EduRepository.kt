package com.example.data

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.EduDao
import com.example.data.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

class EduRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    val dao: EduDao = db.eduDao()

    // Dynamic Lists allowing Admin Dashboard to add educational materials & quizzes in real time.
    private val _categories = MutableStateFlow<List<ExamCategory>>(ContentDb.getInitialCategories())
    val categories: StateFlow<List<ExamCategory>> = _categories.asStateFlow()

    private val _quizzes = MutableStateFlow<List<Quiz>>(ContentDb.getInitialQuizzes())
    val quizzes: StateFlow<List<Quiz>> = _quizzes.asStateFlow()

    // --- Dynamic uploads/updates for materials and quizzes (Supports Admin Dashboard) ---
    suspend fun addCustomTextbook(categoryId: String, subjectId: String, textbook: Textbook) = withContext(Dispatchers.Default) {
        val updated = _categories.value.map { category ->
            if (category.id == categoryId) {
                val hasSubject = category.subjects.any { it.id == subjectId }
                val updatedSubjects = if (hasSubject) {
                    category.subjects.map { subject ->
                        if (subject.id == subjectId) {
                            subject.copy(textbooks = subject.textbooks + textbook)
                        } else subject
                    }
                } else {
                    // Create a new subject dynamically
                    val derivedName = when {
                        subjectId.lowercase().endsWith("maths") -> "Mathematics"
                        subjectId.lowercase().endsWith("science") -> "Physical Science"
                        subjectId.lowercase().endsWith("social") -> "Social Studies"
                        subjectId.lowercase().endsWith("english") -> "English"
                        subjectId.lowercase().endsWith("telugu") -> "Telugu"
                        subjectId.lowercase().endsWith("hindi") -> "Hindi"
                        else -> "General Content"
                    }
                    val icon = when {
                        derivedName == "Mathematics" -> "calculate"
                        derivedName == "Physical Science" -> "science"
                        derivedName == "Social Studies" -> "analytics"
                        else -> "book"
                    }
                    category.subjects + Subject(
                        id = subjectId,
                        name = derivedName,
                        icon = icon,
                        textbooks = listOf(textbook),
                        pyqs = emptyList(),
                        importantQuestions = emptyList()
                    )
                }
                category.copy(subjects = updatedSubjects)
            } else category
        }
        _categories.value = updated
    }

    suspend fun addCustomQuiz(quiz: Quiz) = withContext(Dispatchers.Default) {
        _quizzes.value = _quizzes.value + quiz
    }

    // --- Search functionality ---
    fun searchContent(query: String): List<SearchResult> {
        val results = mutableListOf<SearchResult>()
        if (query.isBlank()) return results

        val normalizedQuery = query.trim().lowercase()

        _categories.value.forEach { category ->
            category.subjects.forEach { subject ->
                // Search in textbooks/chapters
                subject.textbooks.forEach { textbook ->
                    if (textbook.title.lowercase().contains(normalizedQuery)) {
                        results.add(SearchResult.TextbookResult(category, subject, textbook))
                    }
                    textbook.chapters.forEach { chapter ->
                        if (chapter.title.lowercase().contains(normalizedQuery) ||
                            chapter.docContent.lowercase().contains(normalizedQuery)) {
                            results.add(SearchResult.ChapterResult(category, subject, textbook, chapter))
                        }
                    }
                }
                // Search in PYQs
                subject.pyqs.forEach { pyq ->
                    if (pyq.examName.lowercase().contains(normalizedQuery) ||
                        pyq.fullDocContent.lowercase().contains(normalizedQuery)) {
                        results.add(SearchResult.PyqResult(category, subject, pyq))
                    }
                }
            }
        }
        return results
    }

    // --- Gemini Support Feature (For AI Prep Agent) ---
    suspend fun askGeminiForDoubt(subject: String, topic: String, query: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            com.example.BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getMockAnswer(subject, topic, query)
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val prompt = """
            You are "EDU-FREE AI Tutor", an expert educational companion helping high-school and college students score exceptional grades in boards and competitive tests.
            A student preparing for the exam is asking a doubt.
            Subject: $subject
            Syllabus Topic/Chapter: $topic
            Student Doubt: $query
            
            Provide a clear, detailed, step-by-step, supportive, and extremely well-formatted academic response. Break it down using bullet points or simple numbered steps where appropriate. Keep explanations encouraging and clear!
        """.trimIndent()

        val jsonBody = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
        }

        val request = Request.Builder()
            .url(url)
            .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext "Error: Request failed code ${response.code}. Here is offline tutor advice: Make sure to carefully review your study material chapter questions and try diagrams."
                }
                val bodyStr = response.body?.string() ?: return@withContext "Could not fetch content."
                val responseJson = JSONObject(bodyStr)
                responseJson.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
            }
        } catch (e: Exception) {
            "Network error: ${e.localizedMessage}. Fallback advice:\n\n${getMockAnswer(subject, topic, query)}"
        }
    }

    private fun getMockAnswer(subject: String, topic: String, query: String): String {
        return """
            📚 *Offline AI Doubt Coach:*
            
            That is an excellent doubt regarding *${topic}* in *${subject}*!
            
            1. **Understand Core Concept**: Often in *${topic}*, students look at the formula bounds. Always write your equations clearly and list all sign boundaries (e.g. Euclidean variables or lens parameters).
            2. **Step-by-step Approach**:
               - Break down of "${query}": Start with what is given in the problem.
               - Separate the constant parameters (weights, coefficients, definitions) from the variables.
               - Formulate the relation or set rule according to standard board textbooks.
            3. **Score Tip**: Board examiners look for clean step-wise derivations with proper labels. Always state: "According to Euclid's division algorithm..." or "By the Mirror formula...".
            
            *Tip: Once you connect your API key in AI Studio, you will get live unlimited responses customized exactly from Gemini model ! Keep learning!*
        """.trimIndent()
    }
}

sealed class SearchResult {
    data class TextbookResult(val category: ExamCategory, val subject: Subject, val textbook: Textbook) : SearchResult()
    data class ChapterResult(val category: ExamCategory, val subject: Subject, val textbook: Textbook, val chapter: Chapter) : SearchResult()
    data class PyqResult(val category: ExamCategory, val subject: Subject, val pyq: PyqPaper) : SearchResult()
}
