package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.ui.platform.LocalContext
import java.util.Locale
import com.example.data.db.PyqAttemptEntity
import com.example.data.pyq.PyqDatabase
import com.example.data.pyq.PyqQuestion
import com.example.ui.VidyaViewModel
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PyqTutorScreen(
    viewModel: VidyaViewModel,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Solve & Practice, 1: Progress & Analytics
    var selectedExamFilter by remember { mutableStateOf("All") }

    val selectedPyq by viewModel.selectedPyq.collectAsState()
    val currentStepIdx by viewModel.currentPyqStepIndex.collectAsState()
    val stepLogs by viewModel.pyqStepLogs.collectAsState()
    val hintsUsed by viewModel.pyqHintsUsed.collectAsState()
    val isCompleted by viewModel.isPyqCompleted.collectAsState()
    val isEvaluating by viewModel.isEvaluatingPyqStep.collectAsState()
    val activeHintText by viewModel.activePyqHintText.collectAsState()
    val pyqAttempts by viewModel.pyqAttempts.collectAsState()

    var studentInput by remember { mutableStateOf("") }
    var showHintDialog by remember { mutableStateOf(false) }
    var hintLevelSelected by remember { mutableStateOf(1) }

    val clipboardManager = LocalClipboardManager.current

    val examsList = listOf("All", "JEE Main", "JEE Advanced", "UPSC CSE", "NEET UG")

    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    var voiceSpeechStatus by remember { mutableStateOf<String?>(null) }

    val voiceIntentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListening = false
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                studentInput = if (studentInput.isBlank()) spokenText else "$studentInput $spokenText"
                voiceSpeechStatus = "✅ Voice step captured: \"$spokenText\""
            } else {
                voiceSpeechStatus = "No speech recognized. Please try again."
            }
        } else {
            voiceSpeechStatus = "Voice input cancelled."
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isListening = true
            voiceSpeechStatus = "🎙️ Listening... Speak your reasoning step now!"
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your step reasoning or formula")
            }
            try {
                voiceIntentLauncher.launch(intent)
            } catch (e: Exception) {
                isListening = false
                voiceSpeechStatus = "Speech recognition is not available on this device."
            }
        } else {
            voiceSpeechStatus = "Microphone permission required for voice input."
        }
    }

    fun startVoiceRecognition() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            isListening = true
            voiceSpeechStatus = "🎙️ Listening... Speak your reasoning step now!"
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your step reasoning or formula")
            }
            try {
                voiceIntentLauncher.launch(intent)
            } catch (e: Exception) {
                isListening = false
                voiceSpeechStatus = "Speech recognition activity not found. Type your step directly."
            }
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AI PYQ Step Tutor", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Interactive personal teacher for PYQs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.startPyqSession(PyqDatabase.samplePyqs.random()) }) {
                        Icon(imageVector = Icons.Default.Shuffle, contentDescription = "Random PYQ")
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
            // Main Tab Switcher
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Practice & Solve") },
                    icon = { Icon(imageVector = Icons.Default.Psychology, contentDescription = null) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Progress & Analytics") },
                    icon = { Icon(imageVector = Icons.Default.Analytics, contentDescription = null) }
                )
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> -width } + fadeOut()
                        )
                    } else {
                        (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                            slideOutHorizontally { width -> width } + fadeOut()
                        )
                    }
                },
                label = "TabContentTransition",
                modifier = Modifier.weight(1f)
            ) { tabIdx ->
                if (tabIdx == 0) {
                // Practice & Solve View
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    // Exam Filter Chips Row
                    item {
                        Column {
                            Text("Select Target Competitive Exam:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                examsList.forEach { exam ->
                                    FilterChip(
                                        selected = selectedExamFilter == exam,
                                        onClick = { selectedExamFilter = exam },
                                        label = { Text(exam, fontSize = 12.sp) }
                                    )
                                }
                            }
                        }
                    }

                    // If no question is active, show Question Selector Cards
                    if (selectedPyq == null) {
                        item {
                            Text(
                                text = "Select Authentic Previous Year Question (PYQ):",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        val filteredPyqs = PyqDatabase.getPyqsByExam(selectedExamFilter)
                        items(filteredPyqs, key = { it.id }) { pyq ->
                            PyqSelectorCard(
                                pyq = pyq,
                                onSelect = { viewModel.startPyqSession(pyq) }
                            )
                        }
                    } else {
                        val pyq = selectedPyq!!

                        // Header Bar for Active PYQ Session
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = MaterialTheme.colorScheme.primary
                                        ) {
                                            Text(
                                                text = "${pyq.exam} ${pyq.year} • ${pyq.subject}",
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        TextButton(onClick = { viewModel.startPyqSession(pyq) }) {
                                            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Restart", style = MaterialTheme.typography.labelSmall)
                                        }

                                        OutlinedButton(
                                            onClick = { viewModel.startPyqSession(PyqDatabase.samplePyqs.filter { it.id != pyq.id }.random()) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("Change Question", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = pyq.topic,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Tested Concept: ${pyq.conceptTested}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )

                                    // Progress Bar
                                    Spacer(modifier = Modifier.height(12.dp))
                                    val totalSteps = pyq.steps.size
                                    val stepNum = (currentStepIdx + 1).coerceAtMost(totalSteps)
                                    val progressFraction = if (isCompleted) 1.0f else currentStepIdx.toFloat() / totalSteps

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isCompleted) "Status: Completed ✅" else "Step $stepNum of $totalSteps",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${(progressFraction * 100).toInt()}% Solved",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { progressFraction },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Authentic Question Statement Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Official PYQ Statement",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = pyq.questionText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        lineHeight = 22.sp
                                    )

                                    pyq.options?.let { options ->
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            options.forEachIndexed { idx, opt ->
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = MaterialTheme.colorScheme.surface,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = "${('A' + idx)}. $opt",
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Past Step Conversation Log
                        if (stepLogs.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Interactive Solving History:",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            items(
                                items = stepLogs,
                                key = { "${it.stepNumber}_${it.studentInput.hashCode()}_${it.feedbackMessage.hashCode()}" }
                            ) { log ->
                                AnimatedVisibility(
                                    visible = true,
                                    enter = fadeIn() + expandVertically() + slideInVertically { it / 3 },
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    StepLogCard(log = log)
                                }
                            }
                        }

                        // Current Active Step Challenge Card (When not completed)
                        if (!isCompleted && currentStepIdx < pyq.steps.size) {
                            item {
                                AnimatedContent(
                                    targetState = currentStepIdx,
                                    transitionSpec = {
                                        (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                                            slideOutHorizontally { width -> -width } + fadeOut()
                                        )
                                    },
                                    label = "ActiveStepCardTransition"
                                ) { targetStepIdx ->
                                    if (targetStepIdx < pyq.steps.size) {
                                        val activeStep = pyq.steps[targetStepIdx]

                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = MaterialTheme.colorScheme.secondary
                                                    ) {
                                                        Text(
                                                            text = "Step ${activeStep.stepNumber}",
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = MaterialTheme.colorScheme.onSecondary,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = activeStep.promptTitle,
                                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                                    )
                                                }

                                                Text(
                                                    text = "🤖 AI Teacher: \"${activeStep.questionPrompt}\"",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                                )

                                                // Voice Input Status Banner
                                                AnimatedVisibility(
                                                    visible = voiceSpeechStatus != null || isListening,
                                                    enter = fadeIn() + expandVertically(),
                                                    exit = fadeOut() + shrinkVertically()
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = if (isListening) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Mic,
                                                                    contentDescription = null,
                                                                    tint = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                                                    modifier = Modifier.size(18.dp)
                                                                )
                                                                Spacer(modifier = Modifier.width(8.dp))
                                                                Text(
                                                                    text = voiceSpeechStatus ?: "🎙️ Tap mic to speak reasoning aloud",
                                                                    style = MaterialTheme.typography.labelMedium,
                                                                    fontWeight = FontWeight.SemiBold
                                                                )
                                                            }
                                                            if (voiceSpeechStatus != null) {
                                                                IconButton(onClick = { voiceSpeechStatus = null }, modifier = Modifier.size(24.dp)) {
                                                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(14.dp))
                                                                }
                                                            }
                                                        }
                                                    }
                                                }

                                                OutlinedTextField(
                                                    value = studentInput,
                                                    onValueChange = { studentInput = it },
                                                    placeholder = { Text("Write formula, value, or speak step reasoning...") },
                                                    modifier = Modifier.fillMaxWidth().testTag("student_step_input"),
                                                    singleLine = false,
                                                    maxLines = 3,
                                                    trailingIcon = {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            if (studentInput.isNotBlank()) {
                                                                IconButton(onClick = { studentInput = "" }) {
                                                                    Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                                                                }
                                                            }
                                                            IconButton(
                                                                onClick = { startVoiceRecognition() },
                                                                modifier = Modifier.testTag("voice_mic_btn")
                                                            ) {
                                                                Icon(
                                                                    imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                                                                    contentDescription = "Speak Step",
                                                                    tint = if (isListening) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                                                )
                                                            }
                                                        }
                                                    }
                                                )

                                                // Action Button Bar
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Button(
                                                        onClick = {
                                                            if (studentInput.isNotBlank()) {
                                                                viewModel.submitPyqStep(studentInput)
                                                                studentInput = ""
                                                                voiceSpeechStatus = null
                                                            }
                                                        },
                                                        enabled = !isEvaluating && studentInput.isNotBlank(),
                                                        modifier = Modifier.weight(1.4f).testTag("submit_step_btn")
                                                    ) {
                                                        if (isEvaluating) {
                                                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                                        } else {
                                                            Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text("Submit")
                                                        }
                                                    }

                                                    FilledTonalButton(
                                                        onClick = { startVoiceRecognition() },
                                                        modifier = Modifier.weight(1.1f).testTag("speak_step_btn")
                                                    ) {
                                                        Icon(imageVector = Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Speak 🎙️")
                                                    }

                                                    OutlinedButton(
                                                        onClick = { showHintDialog = true },
                                                        modifier = Modifier.weight(0.9f).testTag("hint_btn")
                                                    ) {
                                                        Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(2.dp))
                                                        Text("Hint")
                                                    }
                                                }

                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    TextButton(onClick = { viewModel.skipPyqStep() }) {
                                                        Text("⏩ Skip Step", style = MaterialTheme.typography.labelSmall)
                                                    }
                                                    TextButton(onClick = { viewModel.showPyqFullSolution() }) {
                                                        Text("🔑 Show Full Solution", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Post-Solving Completion & Celebration Card
                        if (isCompleted) {
                            item {
                                AnimatedVisibility(
                                    visible = isCompleted,
                                    enter = fadeIn() + expandVertically() + slideInVertically { it / 2 },
                                    exit = fadeOut() + shrinkVertically()
                                ) {
                                    PyqCompletionSummaryCard(
                                        pyq = pyq,
                                        hintsUsed = hintsUsed,
                                        logs = stepLogs,
                                        onReinforceSubmit = { viewModel.submitPyqReinforcement(it) }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Progress & Analytics Dashboard View
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    item {
                        PyqAnalyticsDashboard(attempts = pyqAttempts)
                    }
                }
            }
            }
        }
    }

    // 3-Level Hint System Dialog
    if (showHintDialog) {
        AlertDialog(
            onDismissRequest = { showHintDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("3-Level Adaptive Hint System")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select hint level based on how stuck you are:")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("1: Small Clue", "2: Concept Formula", "3: Detailed Breakdown").forEachIndexed { idx, label ->
                            FilterChip(
                                selected = hintLevelSelected == (idx + 1),
                                onClick = {
                                    hintLevelSelected = idx + 1
                                    viewModel.requestPyqHint(idx + 1)
                                },
                                label = { Text(label, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = activeHintText != null,
                        enter = fadeIn() + expandVertically() + slideInVertically { -it / 2 },
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        activeHintText?.let { hintMsg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = hintMsg,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showHintDialog = false }) {
                    Text("Got it!")
                }
            }
        )
    }
}

@Composable
fun PyqSelectorCard(
    pyq: PyqQuestion,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${pyq.exam} ${pyq.year}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = pyq.subject,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer
                ) {
                    Text(
                        text = pyq.difficulty,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            Text(
                text = pyq.topic,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )

            Text(
                text = pyq.questionText,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${pyq.steps.size} Guided Solving Steps",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                Button(
                    onClick = onSelect,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Solve Step-by-Step")
                }
            }
        }
    }
}

@Composable
fun StepLogCard(log: com.example.data.pyq.PyqStepLog) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (log.isCorrect) SuccessGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = log.stepTitle,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = if (log.isCorrect) "🟢 Correct Step" else "🔴 Needs Correction",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (log.isCorrect) SuccessGreen else MaterialTheme.colorScheme.error
                )
            }

            Text(
                text = "Your Answer: \"${log.studentInput}\"",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = log.feedbackMessage,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun PyqCompletionSummaryCard(
    pyq: PyqQuestion,
    hintsUsed: Int,
    logs: List<com.example.data.pyq.PyqStepLog>,
    onReinforceSubmit: (String) -> Unit
) {
    var reinforcementSelected by remember { mutableStateOf<Int?>(null) }
    var showSolutionTab by remember { mutableStateOf("standard") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "PYQ Completed ✅",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Great job working through the reasoning steps!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            // Stats Grid Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Exam & Year:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text("${pyq.exam} ${pyq.year}", style = MaterialTheme.typography.labelSmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subject & Chapter:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text("${pyq.subject} • ${pyq.topic}", style = MaterialTheme.typography.labelSmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Concept Tested:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text(pyq.conceptTested, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Hints Used:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text("$hintsUsed hint(s)", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // Reinforcement Learning Check
            pyq.followUpQuestion?.let { followUp ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Help, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "What did you learn? (Concept Check)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Text(
                            text = followUp.question,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            followUp.options.forEachIndexed { idx, optionText ->
                                FilterChip(
                                    selected = reinforcementSelected == idx,
                                    onClick = {
                                        reinforcementSelected = idx
                                        onReinforceSubmit(optionText)
                                    },
                                    label = { Text(optionText, fontSize = 12.sp) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = reinforcementSelected != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            reinforcementSelected?.let { selIdx ->
                                Text(
                                    text = if (selIdx == followUp.correctIndex) "✅ Correct! ${followUp.explanation}" else "❌ ${followUp.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selIdx == followUp.correctIndex) SuccessGreen else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Multiple Solution Approaches Accordion
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Want to see another solution approach?",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("standard" to "Standard", "shortcut" to "Shortcut ⚡", "conceptual" to "Conceptual 🧠").forEach { (key, label) ->
                        FilterChip(
                            selected = showSolutionTab == key,
                            onClick = { showSolutionTab = key },
                            label = { Text(label, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                AnimatedContent(
                    targetState = showSolutionTab,
                    transitionSpec = {
                        (fadeIn() + expandVertically()).togetherWith(fadeOut() + shrinkVertically())
                    },
                    label = "SolutionApproachTransition"
                ) { tabKey ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val activeSolutionText = when (tabKey) {
                            "shortcut" -> pyq.shortcutSolution ?: pyq.standardSolution
                            "conceptual" -> pyq.conceptualSolution ?: pyq.standardSolution
                            else -> pyq.standardSolution
                        }
                        Text(
                            text = activeSolutionText,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PyqAnalyticsDashboard(attempts: List<PyqAttemptEntity>) {
    val totalAttempts = attempts.size
    val totalHints = attempts.sumOf { it.hintsUsed }
    val avgHints = if (totalAttempts > 0) String.format("%.1f", totalHints.toFloat() / totalAttempts) else "0.0"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Analytics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PYQ Step Tutor Progress & Mastery",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            // Stats Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("PYQs Solved", style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = "$totalAttempts",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Avg Hints / Q", style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = avgHints,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Personalized Recommendation Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "🤖 Personalized AI Coach Insight",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "You are demonstrating high accuracy in Definite Integration and Article 312 Polity questions! Recommend practicing 2 JEE Advanced Rotational Dynamics PYQs next.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // History Log
            Text("Recent PYQ Solving Attempts:", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

            if (attempts.isEmpty()) {
                Text("No past PYQ attempts recorded yet. Start practicing in the first tab!", style = MaterialTheme.typography.bodySmall)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    attempts.forEach { att ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${att.exam} ${att.year} • ${att.subject}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(att.topic, style = MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("🟢 Completed", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                    Text("${att.hintsUsed} hints used", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
