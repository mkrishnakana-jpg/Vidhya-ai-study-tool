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
import com.example.data.db.WeakTopicEntity
import com.example.ui.VidyaViewModel
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: VidyaViewModel,
    onBack: () -> Unit
) {
    val weakTopics by viewModel.weakTopics.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var activeCardIndex by remember { mutableStateOf(0) }
    var showAnswer by remember { mutableStateOf(false) }

    val flashcards = listOf(
        Flashcard(
            subject = "Physics",
            topic = "Rotational Dynamics",
            question = "What is the Moment of Inertia of a thin uniform rod of length L and mass M about its center?",
            answer = "I = (1/12) M L². About one end, I = (1/3) M L²."
        ),
        Flashcard(
            subject = "Mathematics",
            topic = "Calculus",
            question = "What is the formula for Integration by Parts?",
            answer = "∫ u dv = u v - ∫ v du (Select 'u' using ILATE rule)."
        ),
        Flashcard(
            subject = "Chemistry",
            topic = "Organic Chemistry",
            question = "What is the product when Benzene reacts with CH₃Cl in presence of Anhydrous AlCl₃?",
            answer = "Toluene (Friedel-Crafts Alkylation Reaction)."
        ),
        Flashcard(
            subject = "Physics",
            topic = "Electrostatics",
            question = "What is Gauss's Law in Electrostatics?",
            answer = "Total electric flux through any closed surface is ∮ E · dA = Q_enclosed / ε₀."
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📊 Weak Topics & Active Recall", fontWeight = FontWeight.Bold) },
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
            // Study Goals & Progress Metrics
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "🎯 Syllabus Coverage & Study Analytics",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Based on your 120-Day Goal for ${userProfile?.targetExam ?: "JEE Main"}:",
                            style = MaterialTheme.typography.bodySmall
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Overall Target Progress", fontWeight = FontWeight.SemiBold)
                            Text("68%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        LinearProgressIndicator(
                            progress = { 0.68f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Spaced Repetition Active Recall Flashcard
            item {
                Text(
                    text = "📚 Spaced Repetition Flashcard",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            item {
                val currentCard = flashcards[activeCardIndex % flashcards.size]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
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
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "${currentCard.subject} • ${currentCard.topic}",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Card ${activeCardIndex + 1} of ${flashcards.size}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }

                        Text(
                            text = currentCard.question,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )

                        if (showAnswer) {
                            Divider()
                            Text(
                                text = "💡 Answer: ${currentCard.answer}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SuccessGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                onClick = { showAnswer = !showAnswer },
                                modifier = Modifier.testTag("reveal_answer_btn")
                            ) {
                                Icon(
                                    imageVector = if (showAnswer) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (showAnswer) "Hide Answer" else "Reveal Answer")
                            }

                            Button(
                                onClick = {
                                    showAnswer = false
                                    activeCardIndex = (activeCardIndex + 1) % flashcards.size
                                }
                            ) {
                                Text("Next Card →")
                            }
                        }
                    }
                }
            }

            // Weak Topic List
            item {
                Text(
                    text = "🎯 AI Detected Weak Topics",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(weakTopics) { topic ->
                WeakTopicCard(
                    topic = topic,
                    onResolve = { viewModel.resolveWeakTopic(topic.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun WeakTopicCard(
    topic: WeakTopicEntity,
    onResolve: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (topic.isResolved) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = topic.topicName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when (topic.priorityLevel) {
                        "HIGH" -> ErrorRed.copy(alpha = 0.2f)
                        "MEDIUM" -> WarningOrange.copy(alpha = 0.2f)
                        else -> SuccessGreen.copy(alpha = 0.2f)
                    }
                ) {
                    Text(
                        text = "${topic.priorityLevel} PRIORITY",
                        style = MaterialTheme.typography.labelSmall,
                        color = when (topic.priorityLevel) {
                            "HIGH" -> ErrorRed
                            "MEDIUM" -> WarningOrange
                            else -> SuccessGreen
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Accuracy: ${topic.accuracyPercentage}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(12.dp))
                LinearProgressIndicator(
                    progress = { topic.accuracyPercentage / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp),
                    color = if (topic.accuracyPercentage < 50) ErrorRed else WarningOrange
                )
            }

            Text(
                text = "📌 Action: ${topic.recommendedAction}",
                style = MaterialTheme.typography.bodyMedium
            )

            if (!topic.isResolved) {
                TextButton(
                    onClick = onResolve,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(imageVector = Icons.Default.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mark Mastered")
                }
            }
        }
    }
}

data class Flashcard(
    val subject: String,
    val topic: String,
    val question: String,
    val answer: String
)
