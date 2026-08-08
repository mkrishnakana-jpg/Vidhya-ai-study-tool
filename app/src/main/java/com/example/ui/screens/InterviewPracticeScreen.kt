package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.VidyaViewModel
import com.example.ui.theme.SecondarySaffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InterviewPracticeScreen(
    viewModel: VidyaViewModel,
    onBack: () -> Unit
) {
    var userResponseText by remember { mutableStateOf("") }
    var selectedTopicPrompt by remember { mutableStateOf("Tell me about yourself and your technical projects.") }

    val feedback by viewModel.interviewFeedback.collectAsState()
    val isAnalyzing by viewModel.isAnalyzingInterview.collectAsState()

    val interviewPrompts = listOf(
        "Tell me about yourself and your technical projects.",
        "Explain a challenging bug or problem you solved in your B.Tech project.",
        "Why do you want to join our company as a Software Development Engineer (SDE)?",
        "Describe a situation where you had a conflict in a team project and how you resolved it.",
        "GD Topic: Is AI going to replace entry-level programmers or empower them?"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🗣️ English & Placement Coach", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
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
            // Selected Prompt Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🎯 Active Interview Prompt",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = selectedTopicPrompt,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            // Input Answer & Evaluate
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
                        Text(
                            text = "Type or Speak Your Answer in English",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )

                        OutlinedTextField(
                            value = userResponseText,
                            onValueChange = { userResponseText = it },
                            placeholder = { Text("e.g. Hello, I am Krishna. In my 3rd year project, I built a machine learning model to predict student attendance using Python...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp)
                                .testTag("interview_answer_input"),
                            maxLines = 6,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Button(
                            onClick = {
                                if (userResponseText.isNotBlank()) {
                                    viewModel.analyzeInterviewResponse("Prompt: '$selectedTopicPrompt'\nCandidate Answer: '$userResponseText'")
                                }
                            },
                            enabled = !isAnalyzing && userResponseText.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().testTag("evaluate_answer_btn")
                        ) {
                            if (isAnalyzing) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyzing Grammar, STAR Method & Fluency...")
                            } else {
                                Icon(imageVector = Icons.Default.RecordVoiceOver, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Evaluate Answer & Get Feedback")
                            }
                        }
                    }
                }
            }

            // AI Feedback Results
            feedback?.let { fb ->
                item {
                    Text(
                        text = "📊 AI Fluency & STAR Feedback",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = fb, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Select Alternate Interview Prompts
            item {
                Text(
                    text = "Practice Other Placement Questions",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(interviewPrompts) { p ->
                OutlinedCard(
                    onClick = { selectedTopicPrompt = p },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.ChatBubbleOutline, contentDescription = null, tint = SecondarySaffron)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = p, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        if (selectedTopicPrompt == p) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
