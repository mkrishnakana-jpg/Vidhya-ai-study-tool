package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.ui.VidyaViewModel
import com.example.ui.theme.SecondarySaffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: VidyaViewModel,
    onOnboardingComplete: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()

    var step by remember { mutableStateOf(1) }
    val totalSteps = 4

    // Form states
    var name by remember { mutableStateOf(userProfile?.name ?: "Krishna") }
    var classOrCollege by remember { mutableStateOf(userProfile?.classOrCollege ?: "12th Grade") }
    var targetExam by remember { mutableStateOf(userProfile?.targetExam ?: "JEE Main") }
    var prepLevel by remember { mutableStateOf(userProfile?.prepLevel ?: "Intermediate") }
    var targetScoreRank by remember { mutableStateOf(userProfile?.targetScoreRank ?: "AIR < 1000") }
    var dailyHoursGoal by remember { mutableStateOf(userProfile?.dailyHoursGoal ?: 8) }
    var examDate by remember { mutableStateOf(userProfile?.examDate ?: "2026-05-15") }
    var strongSubjects by remember { mutableStateOf(userProfile?.strongSubjects ?: "Physics, Mathematics") }
    var weakSubjects by remember { mutableStateOf(userProfile?.weakSubjects ?: "Organic Chemistry, Electrostatics") }

    val examOptions = listOf("JEE Main", "JEE Advanced", "UPSC", "College/General Studies", "NEET UG")
    val prepLevelOptions = listOf("Beginner", "Intermediate", "Advanced / Revision")
    val classOptions = listOf("11th Grade", "12th Grade", "Dropper / Gap Year", "College Student")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Coach Onboarding", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                },
                actions = {
                    Text(
                        text = "Step $step of $totalSteps",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(end = 16.dp),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Step Progress Bar
                LinearProgressIndicator(
                    progress = { step.toFloat() / totalSteps.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.primary
                )

                AnimatedContent(
                    targetState = step,
                    label = "OnboardingStepAnimation"
                ) { currentStep ->
                    when (currentStep) {
                        1 -> StepBasicInfo(
                            name = name,
                            onNameChange = { name = it },
                            classOrCollege = classOrCollege,
                            onClassChange = { classOrCollege = it },
                            classOptions = classOptions
                        )
                        2 -> StepTargetExam(
                            targetExam = targetExam,
                            onExamChange = { targetExam = it },
                            examOptions = examOptions,
                            prepLevel = prepLevel,
                            onPrepLevelChange = { prepLevel = it },
                            prepLevelOptions = prepLevelOptions,
                            targetScoreRank = targetScoreRank,
                            onTargetScoreRankChange = { targetScoreRank = it }
                        )
                        3 -> StepSchedule(
                            dailyHoursGoal = dailyHoursGoal,
                            onHoursChange = { dailyHoursGoal = it },
                            examDate = examDate,
                            onExamDateChange = { examDate = it }
                        )
                        4 -> StepSubjectsAndWeakness(
                            strongSubjects = strongSubjects,
                            onStrongChange = { strongSubjects = it },
                            weakSubjects = weakSubjects,
                            onWeakChange = { weakSubjects = it }
                        )
                    }
                }
            }

            // Bottom Navigation Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step-- },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Button(
                    onClick = {
                        if (step < totalSteps) {
                            step++
                        } else {
                            // Finish Onboarding
                            viewModel.saveStudentProfile(
                                name = name.ifBlank { "Student" },
                                targetExam = targetExam,
                                classOrCollege = classOrCollege,
                                prepLevel = prepLevel,
                                targetScoreRank = targetScoreRank,
                                dailyHoursGoal = dailyHoursGoal,
                                strongSubjects = strongSubjects,
                                weakSubjects = weakSubjects,
                                examDate = examDate
                            )
                            onOnboardingComplete()
                        }
                    },
                    modifier = Modifier.testTag("onboarding_next_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (step == totalSteps) "Initialize AI Teacher 🎉" else "Next Step")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (step == totalSteps) Icons.Default.CheckCircle else Icons.Default.ArrowForward,
                        contentDescription = null
                    )
                }
            }
        }
    }
}

@Composable
fun StepBasicInfo(
    name: String,
    onNameChange: (String) -> Unit,
    classOrCollege: String,
    onClassChange: (String) -> Unit,
    classOptions: List<String>
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "👋 Welcome! Let's Personalize Your AI Teacher",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Tell us a bit about yourself so the AI can craft adaptive study plans and step-by-step PYQ guidance.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Your Full Name") },
            leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null) },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_name_input"),
            shape = RoundedCornerShape(12.dp)
        )

        Text("Select Your Current Grade / Status", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            classOptions.forEach { cls ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onClassChange(cls) },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (classOrCollege == cls) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = classOrCollege == cls,
                            onClick = { onClassChange(cls) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(cls, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun StepTargetExam(
    targetExam: String,
    onExamChange: (String) -> Unit,
    examOptions: List<String>,
    prepLevel: String,
    onPrepLevelChange: (String) -> Unit,
    prepLevelOptions: List<String>,
    targetScoreRank: String,
    onTargetScoreRankChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "🎯 What is Your Target Exam?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        OptInExamGrid(examOptions = examOptions, selected = targetExam, onSelect = onExamChange)

        Text("Current Preparation Level", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            prepLevelOptions.forEach { lvl ->
                FilterChip(
                    selected = prepLevel == lvl,
                    onClick = { onPrepLevelChange(lvl) },
                    label = { Text(lvl) }
                )
            }
        }

        OutlinedTextField(
            value = targetScoreRank,
            onValueChange = onTargetScoreRankChange,
            label = { Text("Target Score or Rank Goal (e.g. AIR < 500)") },
            leadingIcon = { Icon(imageVector = Icons.Default.EmojiEvents, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun OptInExamGrid(
    examOptions: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        examOptions.forEach { exam ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(exam) },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected == exam) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (selected == exam) Icons.Default.CheckCircle else Icons.Default.School,
                        contentDescription = null,
                        tint = if (selected == exam) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(exam, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun StepSchedule(
    dailyHoursGoal: Int,
    onHoursChange: (Int) -> Unit,
    examDate: String,
    onExamDateChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "📅 Study Time & Exam Countdown",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text("Available Daily Study Hours: $dailyHoursGoal Hours/Day", fontWeight = FontWeight.SemiBold)
        Slider(
            value = dailyHoursGoal.toFloat(),
            onValueChange = { onHoursChange(it.toInt()) },
            valueRange = 2f..14f,
            steps = 11,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = examDate,
            onValueChange = onExamDateChange,
            label = { Text("Target Exam Date (YYYY-MM-DD)") },
            leadingIcon = { Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    "The AI planner will automatically split your $dailyHoursGoal daily hours across core concepts, PYQs, and weak topic revision slots.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun StepSubjectsAndWeakness(
    strongSubjects: String,
    onStrongChange: (String) -> Unit,
    weakSubjects: String,
    onWeakChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "🧠 Strong & Weak Subject Focus",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = strongSubjects,
            onValueChange = onStrongChange,
            label = { Text("Strong Subjects / Topics (e.g. Physics, Calculus)") },
            leadingIcon = { Icon(imageVector = Icons.Default.ThumbUp, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedTextField(
            value = weakSubjects,
            onValueChange = onWeakChange,
            label = { Text("Weak Subjects / Mistake Prone Topics") },
            leadingIcon = { Icon(imageVector = Icons.Default.ReportProblem, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("🚀 Ready to Unlock Your AI Learning Coach!", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(modifier = Modifier.height(4.dp))
                Text("With these preferences, your Socratic AI Teacher, Step-by-Step PYQ Tutor, and Adaptive Roadmap will be configured instantly.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
