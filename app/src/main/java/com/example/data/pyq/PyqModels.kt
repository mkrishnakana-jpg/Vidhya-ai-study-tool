package com.example.data.pyq

data class PyqQuestion(
    val id: String,
    val exam: String, // "JEE Main", "JEE Advanced", "UPSC CSE", "NEET UG", "Class 10/12"
    val year: Int,
    val paperSession: String? = null,
    val subject: String,
    val topic: String,
    val difficulty: String, // "Moderate", "Hard", "Advanced", "Master"
    val questionText: String,
    val options: List<String>? = null,
    val correctOptionIndex: Int? = null,
    val steps: List<PyqStep>,
    val hint1: String, // Level 1: Direction clue
    val hint2: String, // Level 2: Concept/Formula hint
    val hint3: String, // Level 3: Detailed step-by-step breakdown
    val conceptTested: String,
    val standardSolution: String,
    val shortcutSolution: String? = null,
    val conceptualSolution: String? = null,
    val examOrientedSolution: String? = null,
    val followUpQuestion: FollowUpQuestion? = null
)

data class PyqStep(
    val stepNumber: Int,
    val promptTitle: String,
    val questionPrompt: String,
    val expectedKeywords: List<String>,
    val correctExplanation: String,
    val mistakeGuides: List<MistakeGuide> = emptyList()
)

data class MistakeGuide(
    val triggerKeyword: String,
    val mistakeType: String, // "Conceptual mistake", "Formula mistake", "Calculation mistake", etc.
    val whatWentWrong: String,
    val correctionHint: String
)

data class FollowUpQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class PyqStepLog(
    val stepNumber: Int,
    val stepTitle: String,
    val prompt: String,
    val studentInput: String,
    val isCorrect: Boolean,
    val mistakeType: String? = null,
    val feedbackMessage: String
)

data class StepEvaluationResult(
    val isCorrect: Boolean,
    val mistakeType: String? = null,
    val feedbackMessage: String,
    val nextPrompt: String? = null
)
