package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.VidyaViewModel
import com.example.ui.theme.SecondarySaffron

data class ChatMessage(
    val id: Long = System.currentTimeMillis(),
    val sender: String, // "AI" or "USER"
    val text: String,
    val time: String = "Just now"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTeacherScreen(
    viewModel: VidyaViewModel,
    onNavigate: (String) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    var userPrompt by remember { mutableStateOf("") }
    var isThinking by remember { mutableStateOf(false) }

    val chatMessages = remember {
        mutableStateListOf(
            ChatMessage(
                sender = "AI",
                text = "Hello ${userProfile?.name ?: "Student"}! 👋 I'm your Personal AI Teacher for ${userProfile?.targetExam ?: "JEE & UPSC"}.\n\nHow can I guide your preparation today? Select an active learning prompt below or ask me any topic!"
            )
        )
    }

    val clipboardManager = LocalClipboardManager.current

    fun sendTeacherPrompt(promptText: String, actionType: String = "General") {
        if (promptText.isBlank()) return
        chatMessages.add(ChatMessage(sender = "USER", text = promptText))
        isThinking = true
        userPrompt = ""

        val sysInstruction = """
            You are an encouraging, expert Indian AI Personal Teacher preparing a student for ${userProfile?.targetExam ?: "JEE Main & Advanced"}.
            Your teaching style is SOCRATIC: Explain core concepts clearly, provide formula derivations, give realistic exam examples, and always ask a quick active recall question back to verify the student's understanding.
            Action Mode: $actionType.
        """.trimIndent()

        // Call AI via coroutine inside ViewModel launcher
        viewModel.solveDoubt(promptText, userProfile?.targetExam ?: "JEE Main")
    }

    val doubtResponse by viewModel.aiDoubtResponse.collectAsState()
    val isGenerating by viewModel.isGeneratingDoubt.collectAsState()

    LaunchedEffect(doubtResponse) {
        if (!doubtResponse.isNullOrBlank() && chatMessages.lastOrNull()?.text != doubtResponse) {
            chatMessages.add(ChatMessage(sender = "AI", text = doubtResponse!!))
            isThinking = false
            viewModel.earnXp(20)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Psychology,
                                    contentDescription = "AI Teacher",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("🤖 AI Personal Teacher", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Target: ${userProfile?.targetExam ?: "JEE Main"} | Socratic Learning", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                actions = {
                    AssistChip(
                        onClick = { onNavigate("subscription") },
                        label = { Text("${userProfile?.remainingAiDoubtsToday ?: 50} Prompts") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = SecondarySaffron) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Socratic Mode Buttons Row
            Text(
                text = "⚡ Quick Teacher Action Modes",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TeacherModeChip("Explain Simply", Icons.Default.Lightbulb, Modifier.weight(1f)) {
                    sendTeacherPrompt("Explain the concept of ${userProfile?.weakSubjects ?: "Rotational Motion"} in simple layperson terms with an analogy.", "Explain Simply")
                }
                TeacherModeChip("Explain Deeply", Icons.Default.Science, Modifier.weight(1f)) {
                    sendTeacherPrompt("Provide a deep mathematical derivation and formulas for ${userProfile?.weakSubjects ?: "Definite Integrals"}.", "Explain Deeply")
                }
                TeacherModeChip("Give Example", Icons.Default.AutoAwesome, Modifier.weight(1f)) {
                    sendTeacherPrompt("Show a fully solved step-by-step example problem for ${userProfile?.targetExam ?: "JEE Main"}.", "Give Example")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TeacherModeChip("Test Me", Icons.Default.Quiz, Modifier.weight(1f)) {
                    sendTeacherPrompt("Ask me a conceptual question on ${userProfile?.strongSubjects ?: "Physics"} to test my understanding.", "Test Me")
                }
                TeacherModeChip("Similar Question", Icons.Default.Difference, Modifier.weight(1f)) {
                    sendTeacherPrompt("Give me a practice problem similar to recent PYQs with options and ask me to solve it.", "Give Similar Question")
                }
                TeacherModeChip("Create Practice", Icons.Default.Assignment, Modifier.weight(1f)) {
                    sendTeacherPrompt("Create a 3-question targeted practice quiz based on my weak topics (${userProfile?.weakSubjects ?: "Organic Chemistry"}).", "Create Practice")
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Conversation Messages Stream
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(chatMessages) { msg ->
                    ChatBubbleItem(
                        message = msg,
                        onCopy = {
                            clipboardManager.setText(AnnotatedString(msg.text))
                        }
                    )
                }

                if (isGenerating) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("AI Teacher is drafting response & active questions...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // Bottom Input Bar
            Surface(
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = userPrompt,
                        onValueChange = { userPrompt = it },
                        placeholder = { Text("Ask your AI Teacher anything...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_teacher_input"),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { sendTeacherPrompt(userPrompt, "User Question") },
                        enabled = userPrompt.isNotBlank() && !isGenerating,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (userPrompt.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .testTag("send_ai_teacher_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send Prompt",
                            tint = if (userPrompt.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TeacherModeChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), maxLines = 1)
    }
}

@Composable
fun ChatBubbleItem(
    message: ChatMessage,
    onCopy: () -> Unit
) {
    val isAi = message.sender == "AI"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isAi) Arrangement.Start else Arrangement.End
    ) {
        Card(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isAi) 4.dp else 16.dp,
                bottomEnd = if (isAi) 16.dp else 4.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isAi) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isAi) "🤖 AI Personal Teacher" else "👤 You",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isAi) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary
                    )
                    if (isAi) {
                        IconButton(onClick = onCopy, modifier = Modifier.size(24.dp)) {
                            Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isAi) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}
