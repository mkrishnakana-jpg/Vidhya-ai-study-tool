package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.VidyaViewModel
import com.example.ui.theme.SecondarySaffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: VidyaViewModel,
    onNavigate: (String) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    var showEditDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("👤 Student Profile & Settings", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                actions = {
                    IconButton(onClick = { onNavigate("admin") }) {
                        Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = "Admin Panel", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = userProfile?.name?.take(1) ?: "S",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(userProfile?.name ?: "Student Name", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                            Text("${userProfile?.classOrCollege ?: "12th Grade"} • ${userProfile?.targetExam ?: "JEE Main"}", style = MaterialTheme.typography.bodyMedium)
                            Text("Target: ${userProfile?.targetScoreRank ?: "AIR < 1000"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Profile")
                        }
                    }
                }
            }

            // 3-Day Pro Trial & Subscription Tier Card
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.WorkspacePremium, contentDescription = null, tint = SecondarySaffron)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("3-DAY PRO TRIAL ACTIVE 🎉", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text("${userProfile?.trialDaysRemaining ?: 3} Days Left", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                        }
                        Text("Unlocked: Unlimited AI Teacher, Step PYQ Solver, Adaptive Roadmaps, and Study Rooms.", style = MaterialTheme.typography.bodySmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { onNavigate("subscription") }) {
                                Text("Manage Subscription Plan →")
                            }
                        }
                    }
                }
            }

            // Gen-Z Gamification Stats Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🔥 Gen-Z Learning Level & Gamification", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            GamificationBadge("Streak", "${userProfile?.currentStreak ?: 14} Days 🔥")
                            GamificationBadge("Level", "Level ${userProfile?.userLevel ?: 4} 🏆")
                            GamificationBadge("XP", "${userProfile?.userXp ?: 1250} XP ⭐")
                        }
                    }
                }
            }

            // Student Onboarding Overview Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("🎯 Personalization & Prep Settings", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Divider()
                        ProfileDetailRow("Target Exam", userProfile?.targetExam ?: "JEE Main & Advanced")
                        ProfileDetailRow("Current Level", userProfile?.prepLevel ?: "Intermediate")
                        ProfileDetailRow("Daily Available Hours", "${userProfile?.dailyHoursGoal ?: 8} Hours/Day")
                        ProfileDetailRow("Exam Date", userProfile?.examDate ?: "2026-05-15")
                        ProfileDetailRow("Strong Subjects", userProfile?.strongSubjects ?: "Physics, Math")
                        ProfileDetailRow("Weak Subjects", userProfile?.weakSubjects ?: "Organic Chemistry, Electrostatics")
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { onNavigate("onboarding") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Tune, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Re-run AI Coaching Setup Wizard")
                        }
                    }
                }
            }

            // AI Usage Tracker Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("📊 AI Usage Tracker", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("Remaining AI Prompts Today: ${userProfile?.remainingAiDoubtsToday ?: 50} / 50", style = MaterialTheme.typography.bodyMedium)
                        LinearProgressIndicator(
                            progress = { (userProfile?.remainingAiDoubtsToday ?: 50) / 50f },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }

            // Admin Panel Quick Link
            item {
                OutlinedButton(
                    onClick = { onNavigate("admin") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open Admin Moderation & Management Panel")
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            current = userProfile,
            onDismiss = { showEditDialog = false },
            onSave = { name, exam, cls, level, target, hours, strong, weak, date ->
                viewModel.saveStudentProfile(name, exam, cls, level, target, hours, strong, weak, date)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun GamificationBadge(title: String, value: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.padding(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.labelSmall)
            Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
fun ProfileDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun EditProfileDialog(
    current: com.example.data.db.UserProfileEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, exam: String, cls: String, level: String, target: String, hours: Int, strong: String, weak: String, date: String) -> Unit
) {
    var name by remember { mutableStateOf(current?.name ?: "") }
    var exam by remember { mutableStateOf(current?.targetExam ?: "JEE Main & Advanced") }
    var cls by remember { mutableStateOf(current?.classOrCollege ?: "12th Grade") }
    var level by remember { mutableStateOf(current?.prepLevel ?: "Intermediate") }
    var target by remember { mutableStateOf(current?.targetScoreRank ?: "AIR < 1000") }
    var hours by remember { mutableStateOf((current?.dailyHoursGoal ?: 8).toString()) }
    var strong by remember { mutableStateOf(current?.strongSubjects ?: "Physics, Math") }
    var weak by remember { mutableStateOf(current?.weakSubjects ?: "Organic Chemistry") }
    var date by remember { mutableStateOf(current?.examDate ?: "2026-05-15") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Student Profile", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(320.dp)
            ) {
                item { OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = exam, onValueChange = { exam = it }, label = { Text("Target Exam (JEE Main, UPSC, etc.)") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = cls, onValueChange = { cls = it }, label = { Text("Class / College") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("Preparation Level") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target Score / Rank") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = hours, onValueChange = { hours = it }, label = { Text("Available Study Hours/Day") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = strong, onValueChange = { strong = it }, label = { Text("Strong Subjects") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = weak, onValueChange = { weak = it }, label = { Text("Weak Subjects") }, modifier = Modifier.fillMaxWidth()) }
                item { OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Exam Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth()) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hrsInt = hours.toIntOrNull() ?: 8
                    onSave(name, exam, cls, level, target, hrsInt, strong, weak, date)
                }
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
