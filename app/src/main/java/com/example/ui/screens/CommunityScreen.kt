package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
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
import com.example.data.db.CampusNoteEntity
import com.example.ui.VidyaViewModel
import com.example.ui.theme.SecondarySaffron

data class StudyGroupItem(
    val id: String,
    val name: String,
    val category: String,
    val membersCount: Int,
    val description: String,
    val isJoined: Boolean = false
)

data class StudyRoomItem(
    val id: String,
    val title: String,
    val topic: String,
    val roomType: String, // "Text", "Audio", "Video"
    val activeCount: Int,
    val isJoined: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    viewModel: VidyaViewModel,
    onNavigate: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Feed & Doubts, 1: Study Groups, 2: Study Rooms, 3: Admin & Safety
    val campusPosts by viewModel.campusPosts.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var showCreatePostDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("👥 Student Community & Rooms", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Peer support, doubts, study groups & virtual classrooms", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                actions = {
                    IconButton(onClick = { showCreatePostDialog = true }) {
                        Icon(imageVector = Icons.Default.PostAdd, contentDescription = "Create Post", tint = MaterialTheme.colorScheme.primary)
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
            // Tab Switcher
            ScrollableTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Feed & Doubts", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Study Groups", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Virtual Rooms", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("🔒 Safety & Admin", fontWeight = FontWeight.Bold) }
                )
            }

            when (selectedTab) {
                0 -> CommunityFeedTab(
                    posts = campusPosts,
                    onUpvote = { id -> viewModel.upvoteCampusPost(id) },
                    onCreatePostClick = { showCreatePostDialog = true }
                )
                1 -> StudyGroupsTab()
                2 -> VirtualStudyRoomsTab()
                3 -> SafetyAdminTab()
            }
        }
    }

    if (showCreatePostDialog) {
        CreateCommunityPostDialog(
            onDismiss = { showCreatePostDialog = false },
            onSubmit = { title: String, cat: String, desc: String, tag: String, contact: String ->
                viewModel.createCampusPost(title, cat, desc, tag, contact)
                showCreatePostDialog = false
            }
        )
    }
}

@Composable
fun CommunityFeedTab(
    posts: List<CampusNoteEntity>,
    onUpvote: (Long) -> Unit,
    onCreatePostClick: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = listOf("All", "Physics", "Chemistry", "Mathematics", "UPSC", "Coding", "College", "Productivity", "Motivation")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Category Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        val filteredPosts = if (selectedCategory == "All") posts else posts.filter { it.category.contains(selectedCategory, ignoreCase = true) }

        items(filteredPosts) { post ->
            CommunityPostCard(post = post, onUpvote = { onUpvote(post.id) })
        }
    }
}

@Composable
fun CommunityPostCard(
    post: CampusNoteEntity,
    onUpvote: () -> Unit
) {
    var isBestAnswer by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(post.authorName.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(post.authorName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        Text(post.collegeName, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(post.category, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }

            Text(post.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Text(post.description, style = MaterialTheme.typography.bodyMedium)

            if (isBestAnswer) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Verified, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Best Answer Marked ✅", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onUpvote,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(imageVector = Icons.Default.ThumbUp, contentDescription = "Upvote", modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${post.upvotes} Upvotes")
                }

                TextButton(onClick = { isBestAnswer = !isBestAnswer }) {
                    Text(if (isBestAnswer) "Unmark Best" else "Mark Best Answer")
                }
            }
        }
    }
}

@Composable
fun StudyGroupsTab() {
    val sampleGroups = remember {
        mutableStateListOf(
            StudyGroupItem("1", "JEE Advanced 2027 Aspirants", "JEE Main/Adv", 482, "Targeting AIR < 1000. Daily 10 PYQs solving and weekly mock tests discussion."),
            StudyGroupItem("2", "JEE Physics Problem Solvers", "Physics", 215, "Focusing on HCV, Irodov & Past 15 Years JEE Advanced Physics questions."),
            StudyGroupItem("3", "UPSC CSE Beginners 2026/27", "UPSC", 630, "GS Paper 1, Polity, NCERT Notes sharing and daily answer writing practice.")
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(sampleGroups) { grp ->
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                        Text(grp.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text("${grp.membersCount} Members", style = MaterialTheme.typography.labelSmall, color = SecondarySaffron)
                    }
                    Text(grp.description, style = MaterialTheme.typography.bodyMedium)
                    Button(
                        onClick = {
                            val idx = sampleGroups.indexOf(grp)
                            if (idx != -1) {
                                sampleGroups[idx] = grp.copy(isJoined = !grp.isJoined, membersCount = if (!grp.isJoined) grp.membersCount + 1 else grp.membersCount - 1)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (grp.isJoined) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                            contentColor = if (grp.isJoined) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(if (grp.isJoined) "Joined ✅ (Group Chat Active)" else "Join Study Group")
                    }
                }
            }
        }
    }
}

@Composable
fun VirtualStudyRoomsTab() {
    var inRoomId by remember { mutableStateOf<String?>(null) }
    var isMuted by remember { mutableStateOf(false) }
    var isHandRaised by remember { mutableStateOf(false) }

    val sampleRooms = remember {
        listOf(
            StudyRoomItem("r1", "Late Night Quiet Study Room 🌙", "Silent Pomodoro • Text/Audio", "Audio", 18),
            StudyRoomItem("r2", "JEE Calculus & Integration Discussion 🧮", "Live Doubt Solving & Whiteboard", "Video", 7),
            StudyRoomItem("r3", "UPSC Daily Answer Writing Room 📜", "GS Paper 2 Analysis", "Text", 24)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (inRoomId != null) {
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
                                Icon(imageVector = Icons.Default.Videocam, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("LIVE Virtual Study Room Connected", fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { inRoomId = null }) {
                                Icon(imageVector = Icons.Default.CallEnd, contentDescription = "Leave", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(onClick = { isMuted = !isMuted }) {
                                Icon(imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isMuted) "Unmute" else "Muted")
                            }
                            Button(onClick = { isHandRaised = !isHandRaised }) {
                                Icon(imageVector = Icons.Default.PanTool, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isHandRaised) "Lower Hand" else "Raise Hand ✋")
                            }
                        }
                    }
                }
            }
        }

        items(sampleRooms) { room ->
            Card(
                modifier = Modifier.fillMaxWidth(),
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
                        Text(room.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(room.roomType, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Text("Topic: ${room.topic}", style = MaterialTheme.typography.bodyMedium)
                    Text("🔴 ${room.activeCount} Students Studying Live", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Button(
                        onClick = { inRoomId = room.id },
                        enabled = inRoomId != room.id
                    ) {
                        Text(if (inRoomId == room.id) "Connected" else "Join Virtual Study Room")
                    }
                }
            }
        }
    }
}

@Composable
fun SafetyAdminTab() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("🔒 Community Safety & Moderation Controls", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text("• Report/Block abusive users or spam instantly.")
            Text("• Strict automated content moderation filters harassment and illegal material.")
            Text("• Zero personal contact info exposure for student privacy.")
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(imageVector = Icons.Default.Report, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Report Community Issue / Violation")
            }
        }
    }
}

@Composable
fun CreateCommunityPostDialog(
    onDismiss: () -> Unit,
    onSubmit: (title: String, category: String, desc: String, price: String, contact: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Physics") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Community Post / Ask Doubt", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title / Question") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (Physics, Math, UPSC, etc.)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Detailed Description / Steps Tried") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSubmit(title, category, description, "Free", "Campus Group")
                    }
                }
            ) {
                Text("Post to Community")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
