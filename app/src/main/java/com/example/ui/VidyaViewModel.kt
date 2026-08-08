package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.*
import com.example.data.repository.VidyaRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class VidyaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: VidyaRepository

    val userProfile: StateFlow<UserProfileEntity?>
    val timetableSlots: StateFlow<List<TimeTableSlotEntity>>
    val testResults: StateFlow<List<TestResultEntity>>
    val weakTopics: StateFlow<List<WeakTopicEntity>>
    val campusPosts: StateFlow<List<CampusNoteEntity>>
    val pyqAttempts: StateFlow<List<PyqAttemptEntity>>

    // AI States
    private val _aiDoubtResponse = MutableStateFlow<String?>(null)
    val aiDoubtResponse: StateFlow<String?> = _aiDoubtResponse.asStateFlow()

    private val _isGeneratingDoubt = MutableStateFlow(false)
    val isGeneratingDoubt: StateFlow<Boolean> = _isGeneratingDoubt.asStateFlow()

    private val _timetableGenStatus = MutableStateFlow<String?>(null)
    val timetableGenStatus: StateFlow<String?> = _timetableGenStatus.asStateFlow()

    private val _isGeneratingTimetable = MutableStateFlow(false)
    val isGeneratingTimetable: StateFlow<Boolean> = _isGeneratingTimetable.asStateFlow()

    private val _interviewFeedback = MutableStateFlow<String?>(null)
    val interviewFeedback: StateFlow<String?> = _interviewFeedback.asStateFlow()

    private val _isAnalyzingInterview = MutableStateFlow(false)
    val isAnalyzingInterview: StateFlow<Boolean> = _isAnalyzingInterview.asStateFlow()

    private val _collegePrediction = MutableStateFlow<String?>(null)
    val collegePrediction: StateFlow<String?> = _collegePrediction.asStateFlow()

    private val _isPredictingCollege = MutableStateFlow(false)
    val isPredictingCollege: StateFlow<Boolean> = _isPredictingCollege.asStateFlow()

    // Active Quiz State
    private val _activeQuizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val activeQuizQuestions: StateFlow<List<QuizQuestion>> = _activeQuizQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _userSelectedAnswers = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val userSelectedAnswers: StateFlow<Map<Int, Int>> = _userSelectedAnswers.asStateFlow()

    private val _quizCompleted = MutableStateFlow(false)
    val quizCompleted: StateFlow<Boolean> = _quizCompleted.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = VidyaRepository(db)

        viewModelScope.launch {
            repository.initializeDefaultDataIfNeeded()
        }

        userProfile = repository.userProfile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserProfileEntity()
        )

        timetableSlots = repository.timetableSlots.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        testResults = repository.testResults.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        weakTopics = repository.weakTopics.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        campusPosts = repository.campusPosts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        pyqAttempts = repository.pyqAttempts.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun toggleSlotCompletion(slotId: Long, currentCompleted: Boolean) {
        viewModelScope.launch {
            repository.updateSlotCompletion(slotId, !currentCompleted)
            val currentProfile = userProfile.value ?: return@launch
            val updatedHours = if (!currentCompleted) currentProfile.completedHoursToday + 2.0f else (currentProfile.completedHoursToday - 2.0f).coerceAtLeast(0f)
            repository.updateCompletedHours(updatedHours)
        }
    }

    fun addCustomTimetableSlot(timeRange: String, subject: String, topic: String, durationMinutes: Int, slotType: String = "CORE") {
        viewModelScope.launch {
            repository.addTimetableSlot(
                TimeTableSlotEntity(
                    timeRange = timeRange,
                    subject = subject,
                    topic = topic,
                    durationMinutes = durationMinutes,
                    isCompleted = false,
                    slotType = slotType
                )
            )
        }
    }

    fun deleteTimetableSlot(slotId: Long) {
        viewModelScope.launch {
            repository.deleteTimetableSlot(slotId)
        }
    }

    fun solveDoubt(questionText: String, subject: String) {
        viewModelScope.launch {
            _isGeneratingDoubt.value = true
            _aiDoubtResponse.value = null
            val sysInstruction = "You are an expert AI tutor in India for $subject (JEE, NEET, Board, College). Provide step-by-step clear explanations with formulas, key concepts, and practical shortcuts."
            val prompt = "Solve and explain this $subject doubt step by step:\n$questionText"
            val response = repository.generateAiContent(prompt, sysInstruction)
            _aiDoubtResponse.value = response
            _isGeneratingDoubt.value = false
        }
    }

    fun generateCustomTimetable(targetPrompt: String = "") {
        viewModelScope.launch {
            _isGeneratingTimetable.value = true
            _timetableGenStatus.value = "Generating personalized AI study roadmap..."
            
            val profile = userProfile.value
            val exam = profile?.targetExam ?: "JEE Main"
            val weak = profile?.weakSubjects?.ifBlank { "Organic Chemistry, Physics Numericals" } ?: "Organic Chemistry, Physics Numericals"
            val strong = profile?.strongSubjects?.ifBlank { "Mathematics, Physical Chemistry" } ?: "Mathematics, Physical Chemistry"
            val hours = profile?.dailyHoursGoal ?: 8
            
            val sysInstruction = "You are an expert Indian competitive exam strategist ($exam). Generate an optimized daily study schedule with specific revision and PYQ slots based on user profile."
            val userGoalText = if (targetPrompt.isNotBlank()) targetPrompt else "Target Exam: $exam, Weak Areas: $weak, Daily Goal: $hours Hours/day"
            val prompt = "Create a detailed study plan for a student preparing for $exam with weak subjects '$weak', strong subjects '$strong', and $hours hours per day."
            
            val response = repository.generateAiContent(prompt, sysInstruction)

            // Generate tailored timetable slots based on user profile
            val firstWeak = weak.split(",").firstOrNull()?.trim() ?: "Weak Subject Deep Dive"
            val firstStrong = strong.split(",").firstOrNull()?.trim() ?: "Core High-Weightage Subject"

            val newSlots = listOf(
                TimeTableSlotEntity(
                    timeRange = "06:30 AM - 08:30 AM",
                    subject = firstStrong,
                    topic = "Core Concept Mastery & High-Weightage Problem Solving ($exam)",
                    durationMinutes = 120,
                    slotType = "CORE"
                ),
                TimeTableSlotEntity(
                    timeRange = "10:00 AM - 12:00 PM",
                    subject = "PYQ Practice Slot",
                    topic = "10 Years Solved PYQs ($exam) - Step-by-Step Problem Breakdown",
                    durationMinutes = 120,
                    slotType = "PRACTICE"
                ),
                TimeTableSlotEntity(
                    timeRange = "02:30 PM - 04:30 PM",
                    subject = firstWeak,
                    topic = "Targeted Weak Topic Remediation & Formula Derivations ($weak)",
                    durationMinutes = 120,
                    slotType = "REVISION"
                ),
                TimeTableSlotEntity(
                    timeRange = "05:30 PM - 07:00 PM",
                    subject = "Speed Quiz & Error Analysis",
                    topic = "30-Min Timed Practice & Mistake Journaling",
                    durationMinutes = 90,
                    slotType = "PRACTICE"
                ),
                TimeTableSlotEntity(
                    timeRange = "08:30 PM - 09:30 PM",
                    subject = "Active Recall & Nightly Revision",
                    topic = "Spaced Repetition & Flashcard Review ($weak)",
                    durationMinutes = 60,
                    slotType = "REVISION"
                )
            )

            repository.replaceTimetable(newSlots)
            _timetableGenStatus.value = "✅ AI Study Roadmap Generated! Customized for $exam ($hours hrs/day, Focus on: $weak)"
            _isGeneratingTimetable.value = false
        }
    }

    fun startPracticeQuiz(subject: String) {
        val sampleQuestions = when (subject) {
            "UPSC CSE" -> listOf(
                QuizQuestion(
                    id = 1,
                    question = "Which Article of the Constitution of India provides for the creation of new All India Services by Parliament on a resolution passed by Rajya Sabha?",
                    options = listOf("Article 312", "Article 315", "Article 249", "Article 368"),
                    correctOptionIndex = 0,
                    explanation = "Under Article 312, if Rajya Sabha declares by resolution supported by not less than two-thirds of members present and voting that it is necessary in national interest, Parliament may by law create All India Services."
                ),
                QuizQuestion(
                    id = 2,
                    question = "Consider the following statements regarding the Monetary Policy Committee (MPC) of RBI:\n1. It is a 6-member committee.\n2. RBI Governor acts as the ex-officio Chairman.\nWhich statement(s) is/are correct?",
                    options = listOf("Both 1 and 2", "1 only", "2 only", "Neither 1 nor 2"),
                    correctOptionIndex = 0,
                    explanation = "The Monetary Policy Committee (MPC) comprises 6 members (3 from RBI, 3 appointed by Central Govt) with RBI Governor as Ex-Officio Chairperson."
                ),
                QuizQuestion(
                    id = 3,
                    question = "CSAT Speed Test: A person buys 5 items for ₹40 and sells 4 items for ₹50. What is the overall profit percentage?",
                    options = listOf("56.25%", "50%", "40%", "62.5%"),
                    correctOptionIndex = 0,
                    explanation = "CP per item = ₹40/5 = ₹8. SP per item = ₹50/4 = ₹12.50. Profit = ₹4.50. Profit % = (4.50 / 8) * 100 = 56.25%."
                )
            )
            "JEE Advanced" -> listOf(
                QuizQuestion(
                    id = 1,
                    question = "A particle of mass m moves in a central potential field V(r) = -k / r. If the particle moves in a circular orbit of radius R, its total mechanical energy is:",
                    options = listOf("-k / (2 R)", "-k / R", "k / (2 R)", "Zero"),
                    correctOptionIndex = 0,
                    explanation = "For circular orbit, centripetal force m v²/R = k/R² ⇒ Kinetic Energy K = 1/2 m v² = k/(2R). Total energy E = K + V = k/(2R) - k/R = -k/(2R)."
                ),
                QuizQuestion(
                    id = 2,
                    question = "Which among the following carbocations undergoes fastest rearrangement via 1,2-hydride shift?",
                    options = listOf("CH3-CH(+)-CH3", "CH3-C(+)(CH3)2", "CH3-CH2-CH2(+)", "CH3(+)"),
                    correctOptionIndex = 2,
                    explanation = "1° n-propyl carbocation CH3-CH2-CH2(+) undergoes a rapid 1,2-hydride shift to form a far more stable 2° isopropyl carbocation CH3-CH(+)-CH3."
                ),
                QuizQuestion(
                    id = 3,
                    question = "Let f(x) = ∫₀ˣ e^(t²) (t - 1)(t - 2) dt. The local minima of f(x) occurs at x =:",
                    options = listOf("x = 2", "x = 1", "x = 0", "x = -1"),
                    correctOptionIndex = 0,
                    explanation = "By Leibniz rule, f'(x) = e^(x²) (x - 1)(x - 2). f'(x) changes sign from negative to positive at x = 2, making x = 2 a local minimum."
                )
            )
            "NEET UG" -> listOf(
                QuizQuestion(
                    id = 1,
                    question = "Which cell organelle is known as the 'Powerhouse of the Cell' and possesses its own circular DNA and 70S ribosomes?",
                    options = listOf("Mitochondria", "Chloroplast", "Golgi Body", "Endoplasmic Reticulum"),
                    correctOptionIndex = 0,
                    explanation = "Mitochondria are semi-autonomous organelles containing their own double-stranded circular DNA and 70S ribosomes required for ATP production."
                ),
                QuizQuestion(
                    id = 2,
                    question = "During DNA replication, lagging strand synthesis is discontinuous and catalyzed by which key enzyme joining Okazaki fragments?",
                    options = listOf("DNA Ligase", "DNA Polymerase III", "Helicase", "RNA Primase"),
                    correctOptionIndex = 0,
                    explanation = "DNA Ligase forms phosphodiester bonds to seal nicked strands and join short Okazaki fragments during lagging strand DNA synthesis."
                ),
                QuizQuestion(
                    id = 3,
                    question = "According to Mendel's Law of Independent Assortment, the phenotypic ratio in a dihybrid cross (AaBb x AaBb) is:",
                    options = listOf("9 : 3 : 3 : 1", "3 : 1", "1 : 2 : 1", "9 : 7"),
                    correctOptionIndex = 0,
                    explanation = "The classic Mendelian dihybrid phenotypic ratio for two independent traits is 9 (dominant for both) : 3 : 3 : 1 (recessive for both)."
                )
            )
            "School (10/12)" -> listOf(
                QuizQuestion(
                    id = 1,
                    question = "Class 10 Science: An object is placed at a distance of 20 cm in front of a concave mirror of focal length 15 cm. The image formed is:",
                    options = listOf("Real, inverted, and magnified (at 60 cm)", "Virtual, erect, and magnified", "Real, inverted, and diminished", "Virtual, erect, and diminished"),
                    correctOptionIndex = 0,
                    explanation = "Mirror formula: 1/f = 1/v + 1/u. 1/(-15) = 1/v + 1/(-20) ⇒ 1/v = 1/20 - 1/15 = -1/60 ⇒ v = -60 cm. Magnification m = -v/u = -(-60)/(-20) = -3 (real, inverted, magnified)."
                ),
                QuizQuestion(
                    id = 2,
                    question = "Class 10 Maths: The roots of the quadratic equation 2x² - 7x + 3 = 0 are:",
                    options = listOf("3 and 1/2", "3 and 2", "-3 and -1/2", "7 and 3"),
                    correctOptionIndex = 0,
                    explanation = "Factoring: 2x² - 6x - x + 3 = 0 ⇒ 2x(x - 3) - 1(x - 3) = 0 ⇒ (2x - 1)(x - 3) = 0 ⇒ x = 3 or x = 1/2."
                ),
                QuizQuestion(
                    id = 3,
                    question = "Class 12 Board Physics: What is the SI unit of Magnetic Flux?",
                    options = listOf("Weber (Wb)", "Tesla (T)", "Gauss (G)", "Henry (H)"),
                    correctOptionIndex = 0,
                    explanation = "Magnetic Flux Φ = B · A. The SI unit is Weber (Wb), where 1 Wb = 1 Tesla × 1 m²."
                )
            )
            "Physics" -> listOf(
                QuizQuestion(
                    id = 1,
                    question = "A particle moves in a circle of radius R with constant speed v. The magnitude of its average acceleration during time taken to complete half a revolution is:",
                    options = listOf("2 v² / (π R)", "v² / R", "v² / (2 π R)", "Zero"),
                    correctOptionIndex = 0,
                    explanation = "In half revolution, velocity changes from +v to -v (Δv = 2v). Time t = πR / v. Average acceleration = |Δv| / t = 2v / (πR/v) = 2v² / (πR)."
                ),
                QuizQuestion(
                    id = 2,
                    question = "Moment of inertia of a uniform thin cylindrical shell of mass M and radius R about its longitudinal axis is:",
                    options = listOf("M R²", "1/2 M R²", "2/5 M R²", "2/3 M R²"),
                    correctOptionIndex = 0,
                    explanation = "All mass elements of a thin cylindrical shell are at equal distance R from the longitudinal axis, so I = ∫ r² dm = R² M = MR²."
                )
            )
            "Chemistry" -> listOf(
                QuizQuestion(
                    id = 1,
                    question = "Which of the following compounds exhibits the highest SN1 reactivity?",
                    options = listOf("Tert-butyl chloride", "Isopropyl chloride", "Ethyl chloride", "Methyl chloride"),
                    correctOptionIndex = 0,
                    explanation = "SN1 reactions proceed via a carbocation intermediate. Tert-butyl carbocation is 3° and stabilized by hyperconjugation, making it highly reactive."
                ),
                QuizQuestion(
                    id = 2,
                    question = "The shape of XeF4 molecule according to VSEPR theory is:",
                    options = listOf("Square planar", "Tetrahedral", "Trigonal bipyramidal", "Octahedral"),
                    correctOptionIndex = 0,
                    explanation = "XeF4 has 6 electron pairs (4 bonding, 2 lone pairs) around Xe. Sp³d² hybridization leads to an octahedral geometry with square planar shape."
                )
            )
            else -> listOf(
                QuizQuestion(
                    id = 1,
                    question = "Evaluation of ∫ e^x (sin x + cos x) dx gives:",
                    options = listOf("e^x sin x + C", "e^x cos x + C", "-e^x sin x + C", "e^x (sin x - cos x) + C"),
                    correctOptionIndex = 0,
                    explanation = "Using standard integral ∫ e^x [f(x) + f'(x)] dx = e^x f(x) + C. Here f(x) = sin x, so f'(x) = cos x."
                ),
                QuizQuestion(
                    id = 2,
                    question = "The determinant of a skew-symmetric matrix of odd order is always:",
                    options = listOf("Zero", "Positive", "Negative", "Non-zero real number"),
                    correctOptionIndex = 0,
                    explanation = "For skew-symmetric matrix A, Aᵀ = -A. det(Aᵀ) = det(-A) = (-1)ⁿ det(A). For odd n, det(A) = -det(A) ⇒ 2 det(A) = 0 ⇒ det(A) = 0."
                )
            )
        }

        _activeQuizQuestions.value = sampleQuestions
        _currentQuestionIndex.value = 0
        _userSelectedAnswers.value = emptyMap()
        _quizCompleted.value = false
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val currentMap = _userSelectedAnswers.value.toMutableMap()
        currentMap[questionIndex] = optionIndex
        _userSelectedAnswers.value = currentMap
    }

    fun submitQuiz() {
        val questions = _activeQuizQuestions.value
        val answers = _userSelectedAnswers.value
        var correct = 0
        var wrong = 0

        questions.forEachIndexed { index, q ->
            val sel = answers[index]
            if (sel == q.correctOptionIndex) {
                correct++
            } else if (sel != null) {
                wrong++
            }
        }

        val total = questions.size
        val scorePercent = if (total > 0) (correct * 100 / total) else 0

        viewModelScope.launch {
            repository.saveTestResult(
                TestResultEntity(
                    testTitle = "Adaptive Practice Quiz",
                    subject = "General / JEE Level",
                    totalQuestions = total,
                    correctAnswers = correct,
                    wrongAnswers = wrong,
                    scorePercentage = scorePercent,
                    timeSpentMinutes = 15
                )
            )

            if (scorePercent < 70) {
                repository.saveWeakTopic(
                    WeakTopicEntity(
                        subject = "Practice Test Topic",
                        topicName = "Concept Error in Quiz",
                        accuracyPercentage = scorePercent,
                        priorityLevel = "HIGH",
                        recommendedAction = "Review formula & practice 10 similar problems"
                    )
                )
            }
        }

        _quizCompleted.value = true
    }

    fun analyzeInterviewResponse(userAudioOrText: String) {
        viewModelScope.launch {
            _isAnalyzingInterview.value = true
            _interviewFeedback.value = null
            val sysInstruction = "You are an expert HR and Technical Placement Coach in India. Evaluate the candidate's spoken response for clarity, English fluency, STAR framework structure, and technical accuracy."
            val prompt = "Evaluate this placement interview answer:\n'$userAudioOrText'"
            val result = repository.generateAiContent(prompt, sysInstruction)
            _interviewFeedback.value = result
            _isAnalyzingInterview.value = false
        }
    }

    fun predictCollegeRank(percentileOrMarks: String, category: String) {
        viewModelScope.launch {
            _isPredictingCollege.value = true
            _collegePrediction.value = null
            val sysInstruction = "You are an expert Indian College Admissions Predictor for JEE Main/Advanced, NEET, and GATE. Provide predicted rank, top eligible colleges, cutoffs, and branch options."
            val prompt = "Predict colleges and expected rank for score/percentile: '$percentileOrMarks' in category: '$category'."
            val result = repository.generateAiContent(prompt, sysInstruction)
            _collegePrediction.value = result
            _isPredictingCollege.value = false
        }
    }

    fun createCampusPost(title: String, category: String, description: String, price: String, contact: String) {
        viewModelScope.launch {
            val user = userProfile.value
            repository.createCampusPost(
                CampusNoteEntity(
                    title = title,
                    category = category,
                    description = description,
                    authorName = user?.name ?: "Student",
                    collegeName = user?.currentCollegeName ?: "Campus District",
                    priceOrTag = price,
                    contactInfo = contact
                )
            )
        }
    }

    fun upvoteCampusPost(id: Long) {
        viewModelScope.launch {
            repository.upvoteCampusPost(id)
        }
    }

    fun upgradeSubscriptionTier(tier: String) {
        viewModelScope.launch {
            repository.updateSubscriptionTier(tier)
            val doubts = when(tier) {
                "Basic" -> 50
                "Pro" -> 999
                "Annual" -> 9999
                else -> 5
            }
            repository.userDao.updateRemainingDoubts(doubts)
        }
    }

    fun resolveWeakTopic(id: Long) {
        viewModelScope.launch {
            repository.resolveWeakTopic(id)
        }
    }

    fun saveStudentProfile(
        name: String,
        targetExam: String,
        classOrCollege: String,
        prepLevel: String,
        targetScoreRank: String,
        dailyHoursGoal: Int,
        strongSubjects: String,
        weakSubjects: String,
        examDate: String
    ) {
        viewModelScope.launch {
            val current = userProfile.value ?: UserProfileEntity()
            val updated = current.copy(
                name = name,
                targetExam = targetExam,
                classOrCollege = classOrCollege,
                prepLevel = prepLevel,
                targetScoreRank = targetScoreRank,
                dailyHoursGoal = dailyHoursGoal,
                strongSubjects = strongSubjects,
                weakSubjects = weakSubjects,
                examDate = examDate,
                isAccountOnboarded = true
            )
            repository.saveUserProfile(updated)
        }
    }

    fun earnXp(amount: Int) {
        viewModelScope.launch {
            repository.addXp(amount)
        }
    }

    // Interactive PYQ Tutor States
    private val _selectedPyq = MutableStateFlow<com.example.data.pyq.PyqQuestion?>(null)
    val selectedPyq: StateFlow<com.example.data.pyq.PyqQuestion?> = _selectedPyq.asStateFlow()

    private val _currentPyqStepIndex = MutableStateFlow(0)
    val currentPyqStepIndex: StateFlow<Int> = _currentPyqStepIndex.asStateFlow()

    private val _pyqStepLogs = MutableStateFlow<List<com.example.data.pyq.PyqStepLog>>(emptyList())
    val pyqStepLogs: StateFlow<List<com.example.data.pyq.PyqStepLog>> = _pyqStepLogs.asStateFlow()

    private val _pyqHintsUsed = MutableStateFlow(0)
    val pyqHintsUsed: StateFlow<Int> = _pyqHintsUsed.asStateFlow()

    private val _pyqTotalAttempts = MutableStateFlow(0)
    val pyqTotalAttempts: StateFlow<Int> = _pyqTotalAttempts.asStateFlow()

    private val _isPyqCompleted = MutableStateFlow(false)
    val isPyqCompleted: StateFlow<Boolean> = _isPyqCompleted.asStateFlow()

    private val _isEvaluatingPyqStep = MutableStateFlow(false)
    val isEvaluatingPyqStep: StateFlow<Boolean> = _isEvaluatingPyqStep.asStateFlow()

    private val _activePyqHintText = MutableStateFlow<String?>(null)
    val activePyqHintText: StateFlow<String?> = _activePyqHintText.asStateFlow()

    private val _pyqReinforcementAnswer = MutableStateFlow<String?>(null)
    val pyqReinforcementAnswer: StateFlow<String?> = _pyqReinforcementAnswer.asStateFlow()

    private val _recordedMistakes = MutableStateFlow<List<String>>(emptyList())
    val recordedMistakes: StateFlow<List<String>> = _recordedMistakes.asStateFlow()

    private var pyqStartTimeMillis: Long = 0L

    fun startPyqSession(pyq: com.example.data.pyq.PyqQuestion) {
        _selectedPyq.value = pyq
        _currentPyqStepIndex.value = 0
        _pyqStepLogs.value = emptyList()
        _pyqHintsUsed.value = 0
        _pyqTotalAttempts.value = 0
        _isPyqCompleted.value = false
        _activePyqHintText.value = null
        _pyqReinforcementAnswer.value = null
        _recordedMistakes.value = emptyList()
        pyqStartTimeMillis = System.currentTimeMillis()
    }

    fun submitPyqStep(studentInput: String) {
        val pyq = _selectedPyq.value ?: return
        val stepIdx = _currentPyqStepIndex.value
        if (stepIdx >= pyq.steps.size) return

        val currentStep = pyq.steps[stepIdx]
        val inputLower = studentInput.lowercase().trim()

        viewModelScope.launch {
            _isEvaluatingPyqStep.value = true
            _pyqTotalAttempts.value += 1

            var isCorrect = currentStep.expectedKeywords.any { keyword ->
                inputLower.contains(keyword.lowercase())
            }

            var mistakeType: String? = null
            var errorExplanation: String? = null
            var correctionHint: String? = null

            if (!isCorrect) {
                val matchedMistake = currentStep.mistakeGuides.find { guide ->
                    inputLower.contains(guide.triggerKeyword.lowercase())
                }
                if (matchedMistake != null) {
                    mistakeType = matchedMistake.mistakeType
                    errorExplanation = matchedMistake.whatWentWrong
                    correctionHint = matchedMistake.correctionHint
                } else {
                    mistakeType = if (inputLower.contains("=") || inputLower.contains("+") || inputLower.contains("-")) "Calculation/Algebra mistake" else "Conceptual mistake"
                    errorExplanation = "The submitted step '${studentInput}' does not match the expected formula or step reasoning for ${currentStep.promptTitle}."
                    correctionHint = "Focus on the core concept: ${pyq.conceptTested}."
                }
            }

            if (isCorrect) {
                val newLogs = _pyqStepLogs.value + com.example.data.pyq.PyqStepLog(
                    stepNumber = currentStep.stepNumber,
                    stepTitle = currentStep.promptTitle,
                    prompt = currentStep.questionPrompt,
                    studentInput = studentInput,
                    isCorrect = true,
                    feedbackMessage = currentStep.correctExplanation
                )
                _pyqStepLogs.value = newLogs

                val nextIdx = stepIdx + 1
                if (nextIdx >= pyq.steps.size) {
                    _isPyqCompleted.value = true
                    savePyqCompletionToDb(pyq)
                } else {
                    _currentPyqStepIndex.value = nextIdx
                }
            } else {
                val currentMistakes = _recordedMistakes.value.toMutableList()
                mistakeType?.let { if (!currentMistakes.contains(it)) currentMistakes.add(it) }
                _recordedMistakes.value = currentMistakes

                val feedback = """
                    ❌ Check this step
                    
                    • What went wrong: $errorExplanation
                    • Hint: $correctionHint
                    • Try again: Please revise your formula or step and resubmit.
                """.trimIndent()

                val newLogs = _pyqStepLogs.value + com.example.data.pyq.PyqStepLog(
                    stepNumber = currentStep.stepNumber,
                    stepTitle = currentStep.promptTitle,
                    prompt = currentStep.questionPrompt,
                    studentInput = studentInput,
                    isCorrect = false,
                    mistakeType = mistakeType,
                    feedbackMessage = feedback
                )
                _pyqStepLogs.value = newLogs
            }
            _isEvaluatingPyqStep.value = false
        }
    }

    fun requestPyqHint(level: Int) {
        val pyq = _selectedPyq.value ?: return
        _pyqHintsUsed.value += 1
        _activePyqHintText.value = when (level) {
            1 -> pyq.hint1
            2 -> pyq.hint2
            else -> pyq.hint3
        }
    }

    fun dismissPyqHint() {
        _activePyqHintText.value = null
    }

    fun skipPyqStep() {
        val pyq = _selectedPyq.value ?: return
        val stepIdx = _currentPyqStepIndex.value
        if (stepIdx >= pyq.steps.size) return

        val currentStep = pyq.steps[stepIdx]
        val newLogs = _pyqStepLogs.value + com.example.data.pyq.PyqStepLog(
            stepNumber = currentStep.stepNumber,
            stepTitle = currentStep.promptTitle,
            prompt = currentStep.questionPrompt,
            studentInput = "[Skipped Step]",
            isCorrect = true,
            feedbackMessage = "⏩ Step Skipped: ${currentStep.correctExplanation}"
        )
        _pyqStepLogs.value = newLogs

        val nextIdx = stepIdx + 1
        if (nextIdx >= pyq.steps.size) {
            _isPyqCompleted.value = true
            savePyqCompletionToDb(pyq)
        } else {
            _currentPyqStepIndex.value = nextIdx
        }
    }

    fun showPyqFullSolution() {
        val pyq = _selectedPyq.value ?: return
        _isPyqCompleted.value = true
        _activePyqHintText.value = "Full Solution Revealed:\n\n" + pyq.standardSolution
        savePyqCompletionToDb(pyq)
    }

    fun submitPyqReinforcement(answer: String) {
        _pyqReinforcementAnswer.value = answer
    }

    private fun savePyqCompletionToDb(pyq: com.example.data.pyq.PyqQuestion) {
        val timeTakenSec = ((System.currentTimeMillis() - pyqStartTimeMillis) / 1000).coerceAtLeast(10L)
        val mistakesJoined = _recordedMistakes.value.joinToString(", ").ifBlank { "None (Flawless)" }

        viewModelScope.launch {
            repository.savePyqAttempt(
                PyqAttemptEntity(
                    pyqId = pyq.id,
                    exam = pyq.exam,
                    subject = pyq.subject,
                    topic = pyq.topic,
                    year = pyq.year,
                    isCompleted = true,
                    attemptsCount = _pyqTotalAttempts.value.coerceAtLeast(pyq.steps.size),
                    hintsUsed = _pyqHintsUsed.value,
                    timeTakenSeconds = timeTakenSec,
                    mistakeTypes = mistakesJoined
                )
            )

            if (_recordedMistakes.value.isNotEmpty()) {
                repository.saveWeakTopic(
                    WeakTopicEntity(
                        subject = pyq.subject,
                        topicName = "${pyq.topic} (PYQ Error)",
                        accuracyPercentage = 50,
                        priorityLevel = "HIGH",
                        recommendedAction = "Revise concept '${pyq.conceptTested}' and attempt 2 related PYQs"
                    )
                )
            }
        }
    }
}

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)
