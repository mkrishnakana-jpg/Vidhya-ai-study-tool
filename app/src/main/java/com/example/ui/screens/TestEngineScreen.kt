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
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TestEngineScreen(
    viewModel: VidyaViewModel,
    onBack: () -> Unit
) {
    val questions by viewModel.activeQuizQuestions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val userAnswers by viewModel.userSelectedAnswers.collectAsState()
    val quizCompleted by viewModel.quizCompleted.collectAsState()
    val testResults by viewModel.testResults.collectAsState()

    var selectedSubjectTab by remember { mutableStateOf("Physics") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📝 Personalized Speed Tests", fontWeight = FontWeight.Bold) },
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
            // Subject Selectors for New Test
            if (questions.isEmpty() || quizCompleted) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "🚀 Launch New Practice Mock Test",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Select subject to generate AI Speed CBT Test with instant evaluation & detailed solutions.",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            ScrollableTabRow(
                                selectedTabIndex = listOf("UPSC CSE", "JEE Advanced", "NEET UG", "School (10/12)", "Physics", "Chemistry", "Mathematics").indexOf(selectedSubjectTab).coerceAtLeast(0),
                                modifier = Modifier.fillMaxWidth(),
                                edgePadding = 0.dp
                            ) {
                                listOf("UPSC CSE", "JEE Advanced", "NEET UG", "School (10/12)", "Physics", "Chemistry", "Mathematics").forEach { subj ->
                                    Tab(
                                        selected = selectedSubjectTab == subj,
                                        onClick = { selectedSubjectTab = subj },
                                        text = { Text(subj, fontWeight = if (selectedSubjectTab == subj) FontWeight.Bold else FontWeight.Normal) }
                                    )
                                }
                            }

                            Button(
                                onClick = { viewModel.startPracticeQuiz(selectedSubjectTab) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("start_test_btn")
                            ) {
                                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Start $selectedSubjectTab Test (Timed CBT)")
                            }
                        }
                    }
                }
            }

            // Live Quiz Runner Mode
            if (questions.isNotEmpty() && !quizCompleted) {
                val currentQuestion = questions.getOrNull(currentIndex)
                currentQuestion?.let { q ->
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Question ${currentIndex + 1} of ${questions.size}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    AssistChip(
                                        onClick = {},
                                        label = { Text("⏱️ 15:00 Mins Left") }
                                    )
                                }

                                Text(
                                    text = q.question,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    q.options.forEachIndexed { optIndex, optionText ->
                                        val isSelected = userAnswers[currentIndex] == optIndex
                                        OutlinedCard(
                                            onClick = { viewModel.selectQuizAnswer(currentIndex, optIndex) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.outlinedCardColors(
                                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = isSelected,
                                                    onClick = { viewModel.selectQuizAnswer(currentIndex, optIndex) }
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = optionText, style = MaterialTheme.typography.bodyMedium)
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Button(
                                        onClick = { viewModel.submitQuiz() },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        modifier = Modifier.testTag("submit_test_btn")
                                    ) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Submit Test")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Completed Quiz Score Analysis
            if (quizCompleted && questions.isNotEmpty()) {
                item {
                    val correctCount = questions.indices.count { idx -> userAnswers[idx] == questions[idx].correctOptionIndex }
                    val scorePct = (correctCount * 100 / questions.size)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "🎉 Test Submitted Successfully!",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Score: $scorePct% ($correctCount / ${questions.size} Correct)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Detailed Solutions & Explanations",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                items(questions) { q ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "Q: ${q.question}", fontWeight = FontWeight.Bold)
                            Text(
                                text = "✅ Correct Answer: ${q.options[q.correctOptionIndex]}",
                                color = SuccessGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "💡 Solution: ${q.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Past Test Results History
            item {
                Text(
                    text = "Historical Test Analytics",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            items(testResults) { res ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = res.testTitle, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${res.subject} • ${res.correctAnswers}/${res.totalQuestions} Correct • ${res.timeSpentMinutes} mins",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (res.scorePercentage >= 75) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "${res.scorePercentage}%",
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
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
