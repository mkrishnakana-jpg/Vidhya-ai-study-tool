package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.TimeTableSlotEntity
import com.example.data.pyq.PyqDatabase
import com.example.ui.VidyaViewModel
import com.example.ui.theme.SecondarySaffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    viewModel: VidyaViewModel,
    onNavigate: (String) -> Unit
) {
    var selectedLearnTab by remember { mutableStateOf(0) } // 0: AI Roadmap & Planner, 1: Step PYQ Solver, 2: Practice & Mock Tests
    val userProfile by viewModel.userProfile.collectAsState()
    val slots by viewModel.timetableSlots.collectAsState()
    val weakTopics by viewModel.weakTopics.collectAsState()

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var newSubject by remember { mutableStateOf("Physics") }
    var newTopic by remember { mutableStateOf("") }
    var newTimeRange by remember { mutableStateOf("04:00 PM - 05:00 PM") }
    var newSlotType by remember { mutableStateOf("CORE") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("📚 Learn & Adaptive Planner", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Target: ${userProfile?.targetExam ?: "JEE Main"} | ${userProfile?.daysRemaining ?: 120} Days Left", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    IconButton(onClick = { onNavigate("analytics") }) {
                        Icon(imageVector = Icons.Default.BarChart, contentDescription = "Analytics")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Learn Sub-Tabs
            TabRow(selectedTabIndex = selectedLearnTab) {
                Tab(
                    selected = selectedLearnTab == 0,
                    onClick = { selectedLearnTab = 0 },
                    text = { Text("📅 AI Roadmap", fontWeight = FontWeight.Bold) },
                    icon = { Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null) }
                )
                Tab(
                    selected = selectedLearnTab == 1,
                    onClick = { selectedLearnTab = 1 },
                    text = { Text("🧩 PYQ Solver", fontWeight = FontWeight.Bold) },
                    icon = { Icon(imageVector = Icons.Default.Psychology, contentDescription = null) }
                )
                Tab(
                    selected = selectedLearnTab == 2,
                    onClick = { selectedLearnTab = 2 },
                    text = { Text("📝 Mock Tests", fontWeight = FontWeight.Bold) },
                    icon = { Icon(imageVector = Icons.Default.Assignment, contentDescription = null) }
                )
            }

            when (selectedLearnTab) {
                0 -> RoadmapPlannerTab(
                    viewModel = viewModel,
                    slots = slots,
                    weakTopics = weakTopics,
                    onNavigate = onNavigate,
                    onOpenAddTask = { showAddTaskDialog = true }
                )
                1 -> StepPyqSolverTab(
                    viewModel = viewModel,
                    onNavigate = onNavigate
                )
                2 -> PracticeMockTestsTab(
                    viewModel = viewModel,
                    onNavigate = onNavigate
                )
            }
        }
    }

    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Add Smart Planner Task", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newSubject,
                        onValueChange = { newSubject = it },
                        label = { Text("Subject (Physics, Math, etc.)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newTopic,
                        onValueChange = { newTopic = it },
                        label = { Text("Topic / Activity") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newTimeRange,
                        onValueChange = { newTimeRange = it },
                        label = { Text("Time Range (e.g. 03:00 PM - 04:15 PM)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Task Type", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = newSlotType == "CORE",
                            onClick = { newSlotType = "CORE" },
                            label = { Text("Study") }
                        )
                        FilterChip(
                            selected = newSlotType == "REVISION",
                            onClick = { newSlotType = "REVISION" },
                            label = { Text("Revision") }
                        )
                        FilterChip(
                            selected = newSlotType == "PRACTICE",
                            onClick = { newSlotType = "PRACTICE" },
                            label = { Text("PYQs/Quiz") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTopic.isNotBlank()) {
                            viewModel.addCustomTimetableSlot(
                                timeRange = newTimeRange,
                                subject = newSubject,
                                topic = newTopic,
                                durationMinutes = 60,
                                slotType = newSlotType
                            )
                            showAddTaskDialog = false
                            newTopic = ""
                        }
                    }
                ) {
                    Text("Add Task")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun RoadmapPlannerTab(
    viewModel: VidyaViewModel,
    slots: List<TimeTableSlotEntity>,
    weakTopics: List<com.example.data.db.WeakTopicEntity>,
    onNavigate: (String) -> Unit,
    onOpenAddTask: () -> Unit
) {
    var planViewMode by remember { mutableStateOf("Daily") } // Daily, Weekly, Monthly
    val userProfile by viewModel.userProfile.collectAsState()
    val isGenerating by viewModel.isGeneratingTimetable.collectAsState()
    val statusMsg by viewModel.timetableGenStatus.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // AI Roadmap Generator Card with User Profile Integration
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("🤖 AI Study Roadmap Generator", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Text(
                                userProfile?.targetExam ?: "JEE Main",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        "Customized for your profile: ${userProfile?.dailyHoursGoal ?: 8} hrs/day • Focus on Weak Topics (${userProfile?.weakSubjects ?: "Organic Chem, Electrostatics"})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    if (statusMsg != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                        ) {
                            Text(
                                text = statusMsg ?: "",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(8.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.generateCustomTimetable() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generate_ai_roadmap_btn"),
                        enabled = !isGenerating,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generating Personalized Roadmap...")
                        } else {
                            Icon(imageVector = Icons.Default.Psychology, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate AI Plan (PYQs & Revision)", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // View Mode Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = planViewMode == "Daily",
                        onClick = { planViewMode = "Daily" },
                        label = { Text("Daily Plan") }
                    )
                    FilterChip(
                        selected = planViewMode == "Weekly",
                        onClick = { planViewMode = "Weekly" },
                        label = { Text("Weekly Plan") }
                    )
                    FilterChip(
                        selected = planViewMode == "Monthly",
                        onClick = { planViewMode = "Monthly" },
                        label = { Text("Monthly Milestones") }
                    )
                }
                IconButton(onClick = onOpenAddTask) {
                    Icon(imageVector = Icons.Default.AddCircle, contentDescription = "Add Task", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // AI Recommendation Card
        if (weakTopics.isNotEmpty()) {
            item {
                val topWeak = weakTopics.first()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("💡 AI Smart Recommendation", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        }
                        Text(
                            text = "You scored ${topWeak.accuracyPercentage}% in '${topWeak.topicName}'. I recommend adding a 45-min revision slot tomorrow.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = {
                                viewModel.addCustomTimetableSlot(
                                    timeRange = "07:00 PM - 07:45 PM",
                                    subject = topWeak.subject,
                                    topic = "AI Targeted Revision: ${topWeak.topicName}",
                                    durationMinutes = 45,
                                    slotType = "REVISION"
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add 45-Min Slot to Plan")
                        }
                    }
                }
            }
        }

        if (planViewMode == "Daily") {
            item {
                Text("Today's Timetable Tasks", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
            items(slots) { slot ->
                TimetableItemCard(
                    slot = slot,
                    onToggle = { viewModel.toggleSlotCompletion(slot.id, slot.isCompleted) },
                    onDelete = { viewModel.deleteTimetableSlot(slot.id) }
                )
            }
        } else if (planViewMode == "Weekly") {
            item {
                WeeklyRoadmapCard(userProfile = userProfile)
            }
        } else {
            item {
                MonthlyMilestonesCard()
            }
        }
    }
}

@Composable
fun StepPyqSolverTab(
    viewModel: VidyaViewModel,
    onNavigate: (String) -> Unit
) {
    val pyqs = PyqDatabase.samplePyqs

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🧩 Solve With AI (Interactive Step-by-Step)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Select a question to start. AI checks your reasoning at each step, gives hints, and detects errors.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        items(pyqs) { pyq ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.startPyqSession(pyq)
                        onNavigate("pyq_tutor")
                    },
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text("${pyq.exam} • ${pyq.year}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                        }
                        Text(pyq.difficulty, style = MaterialTheme.typography.labelSmall, color = SecondarySaffron)
                    }
                    Text("${pyq.subject} : ${pyq.topic}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text(pyq.questionText, maxLines = 2, style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Start Step-by-Step AI Solver", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun PracticeMockTestsTab(
    viewModel: VidyaViewModel,
    onNavigate: (String) -> Unit
) {
    val subjects = listOf("JEE Advanced", "UPSC CSE", "NEET UG", "School (10/12)", "Physics", "Chemistry")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📝 Personalized Practice & CBT Mock Engine", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Timed Speed Quizzes with real-time scoring, accuracy analysis, and weak topic auto-tagging.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        items(subjects) { subj ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.startPracticeQuiz(subj)
                        onNavigate("test")
                    },
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.AssignmentTurnedIn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("$subj Speed Quiz", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("3 Timed Questions • Exam-Level CBT", style = MaterialTheme.typography.bodySmall)
                    }
                    Button(onClick = {
                        viewModel.startPracticeQuiz(subj)
                        onNavigate("test")
                    }) {
                        Text("Start Test")
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyRoadmapCard(userProfile: com.example.data.db.UserProfileEntity?) {
    val exam = userProfile?.targetExam ?: "JEE Main"
    val weak = userProfile?.weakSubjects?.ifBlank { "Organic Chemistry" } ?: "Organic Chemistry"
    val strong = userProfile?.strongSubjects?.ifBlank { "Physics & Math" } ?: "Physics & Math"
    val hours = userProfile?.dailyHoursGoal ?: 8

    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🗓️ Weekly Plan ($exam)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text("$hours hrs/day", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontWeight = FontWeight.Bold)
                }
            }

            Text("Structured with dedicated CORE study, weak subject REVISION, and PYQ practice slots:", style = MaterialTheme.typography.bodySmall)

            val daysPlan = listOf(
                "Mon" to Pair("🎯 CORE: $strong (Concepts)", "🔄 REVISION: $weak (Formula Sheet)"),
                "Tue" to Pair("📚 PYQ PRACTICE: 15 Solved $exam Questions", "🎯 CORE: Problem Sets & Mechanics"),
                "Wed" to Pair("🔄 REVISION: $weak (NCERT & Error Log)", "🎯 CORE: Advanced Practice"),
                "Thu" to Pair("📚 PYQ PRACTICE: $exam Past Paper Sectional", "🔄 REVISION: Active Recall & Flashcards"),
                "Fri" to Pair("🎯 CORE: Comprehensive Theory & Derivations", "📚 PYQ PRACTICE: Timed Speed Drills"),
                "Sat" to Pair("🔄 REVISION: High-Weightage Weak Topics ($weak)", "📝 PRACTICE: Full Chapter Quiz"),
                "Sun" to Pair("📝 MOCK TEST: Weekly CBT Exam (3 Hours)", "📊 ANALYTICS: Error Log Review & AI Sync")
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                daysPlan.forEach { (day, slotsPair) ->
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(day, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("• ${slotsPair.first}", style = MaterialTheme.typography.bodySmall)
                            Text("• ${slotsPair.second}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyMilestonesCard() {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("🏆 Monthly Milestones", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("• Month 1: Complete Calculus & Mechanics (Goal: 85% accuracy)")
            Text("• Month 2: Complete Organic Chemistry & Electrodynamics")
            Text("• Month 3: Full Syllabus 10 Years PYQs Marathon & Mock Series")
        }
    }
}
