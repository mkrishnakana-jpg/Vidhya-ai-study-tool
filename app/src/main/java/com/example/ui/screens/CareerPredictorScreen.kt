package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerPredictorScreen(
    viewModel: VidyaViewModel,
    onBack: () -> Unit
) {
    var scoreInput by remember { mutableStateOf("98.5 Percentile") }
    var selectedCategory by remember { mutableStateOf("General") }

    val prediction by viewModel.collegePrediction.collectAsState()
    val isPredicting by viewModel.isPredictingCollege.collectAsState()

    val topColleges = listOf(
        CollegeInfo("IIT Bombay", "NIRF #1", "Computer Science / AI", "JEE Adv Rank < 68", "Avg ₹32 LPA"),
        CollegeInfo("IIT Delhi", "NIRF #2", "Electrical / Data Science", "JEE Adv Rank < 185", "Avg ₹28 LPA"),
        CollegeInfo("NIT Trichy", "NIRF #8", "CSE / ECE", "JEE Main Percentile > 99.2", "Avg ₹22 LPA"),
        CollegeInfo("BITS Pilani", "Private #1", "B.E. Computer Science", "BITSAT Score > 330", "Avg ₹24 LPA")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("💼 College & Career Predictor", fontWeight = FontWeight.Bold) },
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
            // Predictor Input Card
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
                            text = "🏛️ JEE / NEET Rank & College Predictor",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Enter your expected JEE Main percentile, NEET marks, or BITSAT score to predict top eligible colleges & branches.",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        OutlinedTextField(
                            value = scoreInput,
                            onValueChange = { scoreInput = it },
                            label = { Text("Expected Percentile or Marks") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("score_input_field"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("General", "OBC-NCL", "EWS", "SC/ST").forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat) }
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.predictCollegeRank(scoreInput, selectedCategory) },
                            enabled = !isPredicting && scoreInput.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().testTag("predict_college_btn")
                        ) {
                            if (isPredicting) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyzing Cutoffs & NIRF Ranks...")
                            } else {
                                Icon(imageVector = Icons.Default.School, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Predict Eligible Colleges")
                            }
                        }
                    }
                }
            }

            // AI Prediction Result
            prediction?.let { result ->
                item {
                    Text(
                        text = "🎯 AI Cutoff & Branch Analysis",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = result, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            // Top Premier Colleges Explorer
            item {
                Text(
                    text = "🌟 Top Indian Institutions & Cutoffs",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            items(topColleges.size) { idx ->
                val col = topColleges[idx]
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = col.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = col.rank,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(text = "Top Stream: ${col.topStream}", style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Cutoff: ${col.cutoff}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = col.avgPackage, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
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

data class CollegeInfo(
    val name: String,
    val rank: String,
    val topStream: String,
    val cutoff: String,
    val avgPackage: String
)
