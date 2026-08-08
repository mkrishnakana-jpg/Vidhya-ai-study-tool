package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.VidyaViewModel
import com.example.ui.theme.SecondarySaffron

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoubtSolverScreen(
    viewModel: VidyaViewModel,
    onBack: () -> Unit
) {
    var doubtText by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("Mathematics") }
    var copyStatus by remember { mutableStateOf<String?>(null) }

    val doubtResponse by viewModel.aiDoubtResponse.collectAsState()
    val isGenerating by viewModel.isGeneratingDoubt.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    val subjects = listOf("Mathematics", "Physics", "Chemistry", "Biology", "UPSC CSE", "JEE Advanced", "NEET UG", "Class 10/12", "Aptitude / Quant")

    val popularPresets = when(selectedSubject) {
        "UPSC CSE" -> listOf(
            "Explain Article 312 regarding All India Services and Rajya Sabha power",
            "What is Monetary Policy Committee (MPC) structure and function?",
            "Key differences between Fundamental Rights and Directive Principles"
        )
        "JEE Advanced" -> listOf(
            "Derive total mechanical energy of particle in central potential V(r) = -k/r",
            "Why do primary carbocations undergo 1,2-hydride shift rapidly?",
            "How to evaluate definite integrals using Leibniz Integral Rule?"
        )
        "NEET UG" -> listOf(
            "Explain structure and function of Mitochondria and 70S ribosomes",
            "Role of DNA Ligase during lagging strand Okazaki fragment joining",
            "Mendel's Law of Independent Assortment with 9:3:3:1 ratio"
        )
        "Class 10/12" -> listOf(
            "Concave mirror numerical: Object at 20cm, f = 15cm, find image distance v",
            "Solve quadratic equation 2x² - 7x + 3 = 0 step by step",
            "What is SI unit of Magnetic Flux and relationship with Tesla?"
        )
        "Physics" -> listOf(
            "Find moment of inertia of a uniform solid sphere about its tangent",
            "Explain Faraday's Law of Electromagnetic Induction with formula",
            "Derive velocity of satellite in circular orbit around Earth"
        )
        "Chemistry" -> listOf(
            "Explain difference between SN1 and SN2 reaction mechanisms",
            "How to balance redox reaction using ion-electron method?",
            "What is Hund's Rule of maximum multiplicity with example?"
        )
        "Biology" -> listOf(
            "Explain light reaction vs dark reaction in photosynthesis",
            "Difference between DNA and RNA replication mechanisms",
            "Structure and function of nephron in human kidney"
        )
        "Aptitude / Quant" -> listOf(
            "Shortcut trick for compound interest for 3 years",
            "How to solve time and work efficiency problems quickly?",
            "Permutation & Combination formulas for circular arrangements"
        )
        else -> listOf(
            "Integrate ∫ x e^x dx step by step with ILATE rule",
            "Find derivative of sin⁻¹(2x / (1 + x²)) with respect to x",
            "Solve matrix equation A² - 5A + 7I = 0 to find A⁻¹"
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🤖 AI Doubt Solver", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    AssistChip(
                        onClick = {},
                        label = { Text("${userProfile?.remainingAiDoubtsToday ?: 5} Doubts Left Today") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = SecondarySaffron)
                        },
                        modifier = Modifier.padding(end = 8.dp)
                    )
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
            // Subject Chips Row
            item {
                Text(
                    text = "Select Exam / Subject Category",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(subjects) { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { selectedSubject = subj },
                            label = { Text(subj) },
                            leadingIcon = if (selectedSubject == subj) {
                                { Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
            }

            // Input Card with Paste and Clear buttons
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ask Any Concept, Formula, or Problem",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(
                                    onClick = {
                                        val clipboardText = clipboardManager.getText()?.text
                                        if (!clipboardText.isNullOrBlank()) {
                                            doubtText = clipboardText
                                        }
                                    }
                                ) {
                                    Icon(imageVector = Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Paste", style = MaterialTheme.typography.labelSmall)
                                }
                                if (doubtText.isNotBlank()) {
                                    IconButton(
                                        onClick = { doubtText = "" },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear Text", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = doubtText,
                            onValueChange = { doubtText = it },
                            placeholder = { Text("Type your $selectedSubject doubt or paste question text here...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 100.dp)
                                .testTag("doubt_input_field"),
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Button(
                            onClick = {
                                if (doubtText.isNotBlank()) {
                                    viewModel.solveDoubt(doubtText, selectedSubject)
                                }
                            },
                            enabled = !isGenerating && doubtText.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ask_ai_doubt_btn")
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyzing Doubt with Gemini AI...")
                            } else {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Solve Doubt Step-by-Step")
                            }
                        }
                    }
                }
            }

            // Popular Doubt Presets
            item {
                Text(
                    text = "Popular $selectedSubject Questions",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            items(popularPresets) { preset ->
                OutlinedCard(
                    onClick = {
                        doubtText = preset
                        viewModel.solveDoubt(preset, selectedSubject)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = SecondarySaffron)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = preset, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null)
                    }
                }
            }

            // Answer Result Card with Copy Action
            doubtResponse?.let { answer ->
                item {
                    Text(
                        text = "AI Solution & Concept Breakdown",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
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
                                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Step-by-Step Explanation",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(answer))
                                        copyStatus = "Copied to Clipboard!"
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(copyStatus ?: "Copy", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Divider()
                            Text(
                                text = answer,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.3f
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

