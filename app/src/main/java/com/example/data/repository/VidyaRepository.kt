package com.example.data.repository

import com.example.data.api.GeminiApiClient
import com.example.data.db.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class VidyaRepository(
    private val db: AppDatabase
) {
    val userDao: UserDao = db.userDao()
    val studyPlanDao: StudyPlanDao = db.studyPlanDao()
    val testDao: TestDao = db.testDao()
    val weakTopicDao: WeakTopicDao = db.weakTopicDao()
    val campusDao: CampusDao = db.campusDao()
    val pyqDao: PyqDao = db.pyqDao()

    val userProfile: Flow<UserProfileEntity?> = userDao.getUserProfile()
    val timetableSlots: Flow<List<TimeTableSlotEntity>> = studyPlanDao.getAllSlots()
    val testResults: Flow<List<TestResultEntity>> = testDao.getAllTestResults()
    val weakTopics: Flow<List<WeakTopicEntity>> = weakTopicDao.getAllWeakTopics()
    val campusPosts: Flow<List<CampusNoteEntity>> = campusDao.getAllCampusPosts()
    val pyqAttempts: Flow<List<PyqAttemptEntity>> = pyqDao.getAllAttempts()

    suspend fun initializeDefaultDataIfNeeded() {
        val currentUser = userDao.getUserProfile().firstOrNull()
        if (currentUser == null) {
            userDao.saveUserProfile(UserProfileEntity(name = "Krishna"))
        } else if (currentUser.name.contains("Rahul")) {
            userDao.saveUserProfile(currentUser.copy(name = "Krishna"))
        }

        val slots = studyPlanDao.getAllSlots().firstOrNull()
        if (slots.isNullOrEmpty()) {
            studyPlanDao.insertSlots(
                listOf(
                    TimeTableSlotEntity(
                        timeRange = "06:00 AM - 08:30 AM",
                        subject = "Mathematics",
                        topic = "Definite Integration & Area Under Curves (JEE Level)",
                        durationMinutes = 150,
                        isCompleted = true,
                        slotType = "CORE"
                    ),
                    TimeTableSlotEntity(
                        timeRange = "09:00 AM - 11:30 AM",
                        subject = "Physics",
                        topic = "Rotational Mechanics & Moment of Inertia PYQs",
                        durationMinutes = 150,
                        isCompleted = false,
                        slotType = "CORE"
                    ),
                    TimeTableSlotEntity(
                        timeRange = "01:30 PM - 03:30 PM",
                        subject = "Chemistry",
                        topic = "Organic Reactions Mechanism & Electrophilic Substitution",
                        durationMinutes = 120,
                        isCompleted = false,
                        slotType = "CORE"
                    ),
                    TimeTableSlotEntity(
                        timeRange = "04:30 PM - 06:00 PM",
                        subject = "Speed Quiz",
                        topic = "30-Min Mixed Mock Test & Error Log",
                        durationMinutes = 90,
                        isCompleted = false,
                        slotType = "PRACTICE"
                    ),
                    TimeTableSlotEntity(
                        timeRange = "08:00 PM - 09:30 PM",
                        subject = "Revision",
                        topic = "Formula Sheet Active Recall & Weak Topics",
                        durationMinutes = 90,
                        isCompleted = false,
                        slotType = "REVISION"
                    )
                )
            )
        }

        val tests = testDao.getAllTestResults().firstOrNull()
        if (tests.isNullOrEmpty()) {
            testDao.insertTestResult(
                TestResultEntity(
                    testTitle = "JEE Advanced Physics Full Mock #1",
                    subject = "Physics",
                    totalQuestions = 30,
                    correctAnswers = 24,
                    wrongAnswers = 6,
                    scorePercentage = 80,
                    timeSpentMinutes = 60
                )
            )
            testDao.insertTestResult(
                TestResultEntity(
                    testTitle = "Maths Calculus Chapterwise Speed Test",
                    subject = "Mathematics",
                    totalQuestions = 20,
                    correctAnswers = 13,
                    wrongAnswers = 7,
                    scorePercentage = 65,
                    timeSpentMinutes = 40
                )
            )
        }

        val topics = weakTopicDao.getAllWeakTopics().firstOrNull()
        if (topics.isNullOrEmpty()) {
            weakTopicDao.insertWeakTopic(
                WeakTopicEntity(
                    subject = "Mathematics",
                    topicName = "Integration by Parts & Reductions",
                    accuracyPercentage = 45,
                    priorityLevel = "HIGH",
                    recommendedAction = "Solve 15 PYQs on ILATE rule and reduction formulas"
                )
            )
            weakTopicDao.insertWeakTopic(
                WeakTopicEntity(
                    subject = "Physics",
                    topicName = "Rotational Dynamics & Rolling Friction",
                    accuracyPercentage = 52,
                    priorityLevel = "HIGH",
                    recommendedAction = "Watch 3D animation concept video and practice 10 problems"
                )
            )
            weakTopicDao.insertWeakTopic(
                WeakTopicEntity(
                    subject = "Chemistry",
                    topicName = "Thermodynamics & Work Done Calculations",
                    accuracyPercentage = 60,
                    priorityLevel = "MEDIUM",
                    recommendedAction = "Revise Isothermal and Adiabatic process formulas"
                )
            )
        }

        val posts = campusDao.getAllCampusPosts().firstOrNull()
        if (posts.isNullOrEmpty()) {
            campusDao.insertCampusPost(
                CampusNoteEntity(
                    title = "B.Tech CSE Semester 4 Algorithms & Data Structures Handwritten Notes",
                    category = "Notes",
                    description = "Complete clean handwritten notes covering Graph Algorithms, Dynamic Programming, and Tree Traversals with diagrammatic proofs.",
                    authorName = "Ananya Roy (IIT Bombay)",
                    collegeName = "IIT Bombay",
                    priceOrTag = "Free PDF",
                    contactInfo = "ananya.cse@iitb.ac.in",
                    upvotes = 34
                )
            )
            campusDao.insertCampusPost(
                CampusNoteEntity(
                    title = "HC Verma Concepts of Physics Vol 1 & 2 (Mint Condition)",
                    category = "Used Books",
                    description = "Original HCV physics set with no missing pages. Perfect for JEE Main/Advanced aspirants.",
                    authorName = "Vikas Kumar",
                    collegeName = "NIT Trichy",
                    priceOrTag = "₹350 (Set)",
                    contactInfo = "WhatsApp: 9876543210",
                    upvotes = 19
                )
            )
            campusDao.insertCampusPost(
                CampusNoteEntity(
                    title = "Summer AI/ML Research Internship Opportunity",
                    category = "Internship",
                    description = "Remote 8-week research internship in Computer Vision and Gemini API apps. Stipend provided with certificate.",
                    authorName = "Dr. S. Mehta",
                    collegeName = "BITS Pilani",
                    priceOrTag = "Stipend ₹18,000/mo",
                    contactInfo = "apply@bits-ai-lab.in",
                    upvotes = 52
                )
            )
            campusDao.insertCampusPost(
                CampusNoteEntity(
                    title = "Annual National Tech Fest 'Technoid 2026' Hackathon",
                    category = "Event",
                    description = "36-Hour Hackathon with ₹2 Lakh prize pool, free food, and swag kits. Open to all college students across India.",
                    authorName = "Student Council",
                    collegeName = "Delhi Technological University (DTU)",
                    priceOrTag = "Reg. Free",
                    contactInfo = "hackathon@dtu.ac.in",
                    upvotes = 41
                )
            )
            campusDao.insertCampusPost(
                CampusNoteEntity(
                    title = "Student Flat 20% OFF on Laptops & Tech Accessories",
                    category = "Discount",
                    description = "Exclusive student discount at Campus Tech Store near Main Gate with valid College ID card.",
                    authorName = "Campus Tech Shop",
                    collegeName = "College Campus District",
                    priceOrTag = "20% OFF",
                    contactInfo = "Show Student ID at billing counter",
                    upvotes = 28
                )
            )
        }
    }

    suspend fun generateAiContent(prompt: String, systemInstruction: String? = null): String {
        return GeminiApiClient.generateContent(prompt, systemInstruction)
    }

    suspend fun updateSlotCompletion(slotId: Long, isCompleted: Boolean) {
        studyPlanDao.updateSlotCompletion(slotId, isCompleted)
    }

    suspend fun addTimetableSlot(slot: TimeTableSlotEntity) {
        studyPlanDao.insertSlot(slot)
    }

    suspend fun deleteTimetableSlot(slotId: Long) {
        studyPlanDao.deleteSlot(slotId)
    }

    suspend fun updateSubscriptionTier(tier: String) {
        userDao.updateSubscriptionTier(tier)
    }

    suspend fun updateCompletedHours(hours: Float) {
        userDao.updateCompletedHours(hours)
    }

    suspend fun saveTestResult(result: TestResultEntity) {
        testDao.insertTestResult(result)
    }

    suspend fun saveWeakTopic(topic: WeakTopicEntity) {
        weakTopicDao.insertWeakTopic(topic)
    }

    suspend fun resolveWeakTopic(id: Long) {
        weakTopicDao.updateResolvedStatus(id, true)
    }

    suspend fun createCampusPost(post: CampusNoteEntity) {
        campusDao.insertCampusPost(post)
    }

    suspend fun upvoteCampusPost(id: Long) {
        campusDao.upvotePost(id)
    }

    suspend fun replaceTimetable(newSlots: List<TimeTableSlotEntity>) {
        studyPlanDao.clearAllSlots()
        studyPlanDao.insertSlots(newSlots)
    }

    suspend fun savePyqAttempt(attempt: PyqAttemptEntity) {
        pyqDao.insertAttempt(attempt)
    }

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        userDao.saveUserProfile(profile)
    }

    suspend fun addXp(amount: Int) {
        userDao.addXp(amount)
    }
}
