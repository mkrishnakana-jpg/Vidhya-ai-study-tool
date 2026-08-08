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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.VidyaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: VidyaViewModel,
    onBack: () -> Unit
) {
    var selectedAdminTab by remember { mutableStateOf(0) } // 0: Moderation, 1: Pricing & Plans, 2: AI Usage Limits
    val campusPosts by viewModel.campusPosts.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🛠️ Admin Panel & Moderation", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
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
            TabRow(selectedTabIndex = selectedAdminTab) {
                Tab(
                    selected = selectedAdminTab == 0,
                    onClick = { selectedAdminTab = 0 },
                    text = { Text("Moderation") }
                )
                Tab(
                    selected = selectedAdminTab == 1,
                    onClick = { selectedAdminTab = 1 },
                    text = { Text("Pricing & Trial") }
                )
                Tab(
                    selected = selectedAdminTab == 2,
                    onClick = { selectedAdminTab = 2 },
                    text = { Text("AI Limits") }
                )
            }

            when (selectedAdminTab) {
                0 -> AdminModerationTab(posts = campusPosts)
                1 -> AdminPricingTab()
                2 -> AdminAiLimitsTab()
            }
        }
    }
}

@Composable
fun AdminModerationTab(posts: List<com.example.data.db.CampusNoteEntity>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Community Posts & Doubt Flags (${posts.size} Posts)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        }

        items(posts) { post ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(post.title, fontWeight = FontWeight.Bold)
                    Text("Author: ${post.authorName} (${post.collegeName})", style = MaterialTheme.typography.labelSmall)
                    Text(post.description, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = {}) {
                            Text("Approve Post", color = MaterialTheme.colorScheme.primary)
                        }
                        TextButton(onClick = {}) {
                            Text("Delete Post", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPricingTab() {
    var monthlyPrice by remember { mutableStateOf("₹199 / month") }
    var annualPrice by remember { mutableStateOf("₹999 / year") }
    var trialDuration by remember { mutableStateOf("3 Days") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("💳 Subscription Pricing & Pro Trial Config", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = monthlyPrice, onValueChange = { monthlyPrice = it }, label = { Text("Pro Monthly Price") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = annualPrice, onValueChange = { annualPrice = it }, label = { Text("Pro Annual Price") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = trialDuration, onValueChange = { trialDuration = it }, label = { Text("Free Pro Trial Duration") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
            Text("Save Pricing Configuration")
        }
    }
}

@Composable
fun AdminAiLimitsTab() {
    var freeDailyLimit by remember { mutableStateOf("5 Prompts/day") }
    var proDailyLimit by remember { mutableStateOf("50 Prompts/day") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("⚙️ AI Usage & Quota Management", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(value = freeDailyLimit, onValueChange = { freeDailyLimit = it }, label = { Text("Free User Daily AI Limit") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = proDailyLimit, onValueChange = { proDailyLimit = it }, label = { Text("Pro User Daily AI Limit") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
            Text("Update AI Usage Quotas")
        }
    }
}
