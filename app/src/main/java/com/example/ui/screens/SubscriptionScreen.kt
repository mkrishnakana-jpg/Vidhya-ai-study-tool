package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.VidyaViewModel
import com.example.ui.theme.SecondarySaffron
import com.example.ui.theme.SecondarySaffronDark
import com.example.ui.theme.SuccessGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionScreen(
    viewModel: VidyaViewModel,
    onBack: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    var selectedPlan by remember { mutableStateOf("Pro") }
    var showCheckoutDialog by remember { mutableStateOf(false) }

    val plans = listOf(
        PlanItem(
            name = "Basic",
            price = "₹99 / month",
            period = "Billed monthly",
            badge = "Essential",
            features = listOf(
                "50 AI Doubts per Day",
                "Unlimited AI Study Timetables",
                "Adaptive Practice Tests & Solutions",
                "Weak Topic Analysis & Flashcards"
            )
        ),
        PlanItem(
            name = "Pro",
            price = "₹199 / month",
            period = "Most Popular for JEE/NEET",
            badge = "🔥 Best Value",
            features = listOf(
                "UNLIMITED AI Doubts & Step-by-Step Solutions",
                "Unlimited Custom AI Timetables",
                "AI College & Rank Predictor (NIRF Cutoffs)",
                "AI Placement & English Interview Practice Coach",
                "Full Access to CampusConnect Notes & Market"
            )
        ),
        PlanItem(
            name = "Annual",
            price = "₹999 / year",
            period = "Save 60% (Only ₹83/month)",
            badge = "🌟 Super Saver",
            features = listOf(
                "ALL Pro Plan Features for 365 Days",
                "AIR All-India Mock Test Series",
                "Offline Download for Timetables & Formulas",
                "Priority Verified Badge on CampusConnect"
            )
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("💎 Choose Subscription Plan", fontWeight = FontWeight.Bold) },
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
            // Active Current Plan Status Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Current Active Plan",
                                style = MaterialTheme.typography.labelSmall
                            )
                            Text(
                                text = "${userProfile?.subscriptionTier ?: "Free"} Plan",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Remaining Doubts Today: ${userProfile?.remainingAiDoubtsToday ?: 5}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SecondarySaffron
                        ) {
                            Text(
                                text = "ACTIVE",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Plan Cards
            items(plans) { plan ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedPlan == plan.name) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
                    ),
                    border = if (selectedPlan == plan.name) ButtonDefaults.outlinedButtonBorder else null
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
                                RadioButton(
                                    selected = selectedPlan == plan.name,
                                    onClick = { selectedPlan = plan.name }
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = plan.name,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SecondarySaffron
                            ) {
                                Text(
                                    text = plan.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = plan.price,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = plan.period,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Divider()

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            plan.features.forEach { feat ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = feat, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        Button(
                            onClick = {
                                selectedPlan = plan.name
                                showCheckoutDialog = true
                            },
                            modifier = Modifier.fillMaxWidth().testTag("upgrade_plan_btn_${plan.name}")
                        ) {
                            Text("Upgrade to ${plan.name} (${plan.price})")
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showCheckoutDialog) {
        AlertDialog(
            onDismissRequest = { showCheckoutDialog = false },
            title = { Text("⚡ Instant UPI Payment Simulation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select Payment Gateway for $selectedPlan Plan:")
                    Text("• Google Pay / PhonePe / PayTM / BHIM UPI", fontWeight = FontWeight.Bold)
                    Text("Amount to Pay: ${plans.find { it.name == selectedPlan }?.price}")
                    Text("Click 'Confirm Payment' to instantly activate your plan.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.upgradeSubscriptionTier(selectedPlan)
                        showCheckoutDialog = false
                    }
                ) {
                    Text("Confirm Payment (Simulated)")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckoutDialog = false }) { Text("Cancel") }
            }
        )
    }
}

data class PlanItem(
    val name: String,
    val price: String,
    val period: String,
    val badge: String,
    val features: List<String>
)
