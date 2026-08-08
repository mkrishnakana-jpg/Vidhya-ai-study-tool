package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.TimeTableSlotEntity
import com.example.ui.VidyaViewModel
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    viewModel: VidyaViewModel,
    onBack: () -> Unit
) {
    val slots by viewModel.timetableSlots.collectAsState()
    val isGenerating by viewModel.isGeneratingTimetable.collectAsState()
    val genStatus by viewModel.timetableGenStatus.collectAsState()

    var goalPrompt by remember { mutableStateOf("Preparing for JEE Main with 120 days. Need 8 hrs daily focus.") }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    // Time Management & Timer State
    var timerSeconds by remember { mutableStateOf(25 * 60) }
    var initialTimerSeconds by remember { mutableStateOf(25 * 60) }
    var isTimerRunning by remember { mutableStateOf(false) }
    var isAlarmEnabled by remember { mutableStateOf(true) }
    var isAlarmRinging by remember { mutableStateOf(false) }

    // Custom Timer Input States
    var customHours by remember { mutableStateOf("0") }
    var customMinutes by remember { mutableStateOf("25") }

    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning && timerSeconds > 0) {
            delay(1000L)
            timerSeconds--
        }
        if (timerSeconds <= 0 && isTimerRunning) {
            isTimerRunning = false
            if (isAlarmEnabled) {
                isAlarmRinging = true
            }
        }
    }

    val hrs = timerSeconds / 3600
    val mins = (timerSeconds % 3600) / 60
    val secs = timerSeconds % 60
    val formattedTime = if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Timetable & Time Manager", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddTaskDialog = true }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Custom Task")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddTaskDialog = true },
                icon = { Icon(imageVector = Icons.Default.AddTask, contentDescription = null) },
                text = { Text("Add Task") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_timetable_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Alarm Ringing Alert Banner
            if (isAlarmRinging) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AlarmOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "⏰ Study Timer Completed!",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "Time's up! Take a short break or start your next study task.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Button(
                                onClick = { isAlarmRinging = false },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }

            // Live Focus Time Management Timer Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.HourglassTop, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Time Management Timer",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Alarm", style = MaterialTheme.typography.labelMedium)
                                Switch(
                                    checked = isAlarmEnabled,
                                    onCheckedChange = { isAlarmEnabled = it },
                                    modifier = Modifier.scale(0.8f)
                                )
                            }
                        }

                        // Time Preset Selector Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "15m" to 15 * 60,
                                "25m" to 25 * 60,
                                "45m" to 45 * 60,
                                "60m" to 60 * 60
                            ).forEach { (label, sec) ->
                                FilterChip(
                                    selected = timerSeconds == sec && !isTimerRunning,
                                    onClick = {
                                        isTimerRunning = false
                                        timerSeconds = sec
                                        initialTimerSeconds = sec
                                    },
                                    label = { Text(label, fontSize = 12.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Big Clock Display with Progress Ring
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(160.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                                .padding(8.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = {
                                    if (initialTimerSeconds > 0) timerSeconds.toFloat() / initialTimerSeconds else 0f
                                },
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 8.dp
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = formattedTime,
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                                Text(
                                    text = if (isTimerRunning) "⏳ Focus Active" else "⏸️ Paused",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Remaining Alarm Status Bar
                        if (isAlarmEnabled && timerSeconds > 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Remaining Alarm: ${mins}m ${secs}s remaining",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // Timer Action Buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = { isTimerRunning = !isTimerRunning },
                                modifier = Modifier.testTag("pomodoro_toggle_btn"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isTimerRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Icon(
                                    imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isTimerRunning) "Pause" else "Start Timer")
                            }

                            OutlinedButton(
                                onClick = {
                                    isTimerRunning = false
                                    timerSeconds = initialTimerSeconds
                                }
                            ) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset")
                            }
                        }

                        // Custom Duration Expansion
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customHours,
                                onValueChange = { customHours = it },
                                label = { Text("Hrs") },
                                modifier = Modifier.width(70.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = customMinutes,
                                onValueChange = { customMinutes = it },
                                label = { Text("Mins") },
                                modifier = Modifier.width(70.dp),
                                singleLine = true
                            )
                            ElevatedButton(
                                onClick = {
                                    val h = customHours.toIntOrNull() ?: 0
                                    val m = customMinutes.toIntOrNull() ?: 0
                                    val totalSec = (h * 3600) + (m * 60)
                                    if (totalSec > 0) {
                                        isTimerRunning = false
                                        timerSeconds = totalSec
                                        initialTimerSeconds = totalSec
                                    }
                                }
                            ) {
                                Text("Set Custom")
                            }
                        }
                    }
                }
            }

            // AI Timetable Generator
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "🤖 AI Timetable Planner",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        OutlinedTextField(
                            value = goalPrompt,
                            onValueChange = { goalPrompt = it },
                            label = { Text("Exam Goal / Target Hours / Weak Areas") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("timetable_prompt_field"),
                            maxLines = 2
                        )
                        Button(
                            onClick = { viewModel.generateCustomTimetable(goalPrompt) },
                            enabled = !isGenerating,
                            modifier = Modifier.fillMaxWidth().testTag("regen_timetable_btn")
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Crafting Custom Timetable...")
                            } else {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate Smart Timetable")
                            }
                        }

                        genStatus?.let { status ->
                            Text(
                                text = status,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Timetable Header with Add Task Action
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily Study Schedule (Room DB)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${slots.count { it.isCompleted }} of ${slots.size} tasks completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = { showAddTaskDialog = true }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Task")
                    }
                }
            }

            // List of Timetable Tasks stored in Room Database
            if (slots.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No tasks in today's timetable yet.", fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Tap 'Add Task' above or use AI Generator to build your day's schedule.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                items(slots, key = { it.id }) { slot ->
                    TimetableItemCard(
                        slot = slot,
                        onToggle = { viewModel.toggleSlotCompletion(slot.id, slot.isCompleted) },
                        onDelete = { viewModel.deleteTimetableSlot(slot.id) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // Add Custom Task Dialog to save directly in Room Database
    if (showAddTaskDialog) {
        var newTimeRange by remember { mutableStateOf("07:00 AM - 08:30 AM") }
        var newSubject by remember { mutableStateOf("Physics") }
        var newTopic by remember { mutableStateOf("Concepts & Practice") }
        var newDurationMins by remember { mutableStateOf("90") }
        var newSlotType by remember { mutableStateOf("CORE") }

        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("➕ Add Study Task to Timetable") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTimeRange,
                        onValueChange = { newTimeRange = it },
                        label = { Text("Time Range (e.g. 07:00 AM - 08:30 AM)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newSubject,
                        onValueChange = { newSubject = it },
                        label = { Text("Subject / Category") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newTopic,
                        onValueChange = { newTopic = it },
                        label = { Text("Topic / Learning Goal") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newDurationMins,
                        onValueChange = { newDurationMins = it },
                        label = { Text("Duration (Minutes)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("CORE", "PRACTICE", "REVISION").forEach { type ->
                            FilterChip(
                                selected = newSlotType == type,
                                onClick = { newSlotType = type },
                                label = { Text(type) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val duration = newDurationMins.toIntOrNull() ?: 60
                        viewModel.addCustomTimetableSlot(
                            timeRange = newTimeRange,
                            subject = newSubject,
                            topic = newTopic,
                            durationMinutes = duration,
                            slotType = newSlotType
                        )
                        showAddTaskDialog = false
                    }
                ) {
                    Text("Save to Room DB")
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
