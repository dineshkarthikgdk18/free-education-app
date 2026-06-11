package com.example.data.models

import java.io.Serializable

data class ExamCategory(
    val id: String,
    val name: String,
    val fullName: String,
    val icon: String,
    val subjects: List<Subject>
) : Serializable

data class Subject(
    val id: String,
    val name: String,
    val icon: String,
    val textbooks: List<Textbook>,
    val pyqs: List<PyqPaper>,
    val importantQuestions: List<ImportantQuestionGroup>
) : Serializable

data class Textbook(
    val id: String,
    val title: String,
    val author: String,
    val totalChapters: Int,
    val chapters: List<Chapter>
) : Serializable

data class Chapter(
    val id: String,
    val number: Int,
    val title: String,
    val docContent: String, // Full reading HTML or Text content
    val solutions: List<QuestionSolution>,
    val pagesCount: Int = 10
) : Serializable

data class QuestionSolution(
    val question: String,
    val solution: String,
    val tags: List<String> = emptyList()
) : Serializable

data class PyqPaper(
    val id: String,
    val year: Int,
    val examName: String,
    val type: String, // "Regular", "Supplementary"
    val fullDocContent: String,
    val solutions: List<QuestionSolution> = emptyList()
) : Serializable

data class ImportantQuestionGroup(
    val id: String,
    val chapterName: String,
    val weightage: String, // e.g. "8 Marks", "4 Marks"
    val questions: List<QuestionSolution>
) : Serializable

data class Quiz(
    val id: String,
    val title: String,
    val examCategory: String,
    val subject: String,
    val durationMinutes: Int,
    val questions: List<QuizQuestion>,
    val type: String = "quiz" // "quiz" or "mock"
) : Serializable

data class QuizQuestion(
    val id: String,
    val questionText: String,
    val options: List<String>,
    val correctAnswerIndex: Int,
    val explanation: String
) : Serializable
