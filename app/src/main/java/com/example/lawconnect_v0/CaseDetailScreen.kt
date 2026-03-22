package com.example.lawconnect_v0

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lawconnect_v0.data.CaseEntity
import com.example.lawconnect_v0.data.LeadEntity
import com.example.lawconnect_v0.data.UserEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDetailScreen(caseId: Int, navController: NavController, authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    val caseEntityFlow = remember(caseId) { caseViewModel.getCaseByIdFlow(caseId) }
    val currentCase by caseEntityFlow.collectAsState(initial = null)
    
    var leadEntity by remember { mutableStateOf<LeadEntity?>(null) }
    var clientEntity by remember { mutableStateOf<UserEntity?>(null) }
    var acceptedLawyerEntity by remember { mutableStateOf<UserEntity?>(null) }
    val currentUser by authViewModel.currentUser.collectAsState()
    
    var showOutcomeDialog by remember { mutableStateOf(false) }
    var selectedOutcome by remember { mutableStateOf("") }

    LaunchedEffect(currentCase, currentUser?.id) {
        if (currentUser != null && currentCase != null) {
            leadEntity = caseViewModel.getLeadForUserAndCase(currentUser!!.id, caseId)
            clientEntity = authViewModel.getUserById(currentCase!!.clientId)
            if ((currentCase!!.status == "FINALIZED" || currentCase!!.status == "WON" || currentCase!!.status == "LOST") && currentCase!!.finalizedWithId != null) {
                acceptedLawyerEntity = authViewModel.getUserById(currentCase!!.finalizedWithId!!)
            }
        }
    }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("Case Analysis", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White
                )
            ) 
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (currentCase != null) {
                val c = currentCase!!
                
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = c.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = c.category,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        text = "Detailed Brief",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = c.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(
                                text = "Engagement Budget",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$${c.budget}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Operational Status",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = c.status,
                                style = MaterialTheme.typography.headlineSmall,
                                color = when(c.status) {
                                    "WON" -> Color(0xFF22C55E)
                                    "LOST" -> Color(0xFFEF4444)
                                    else -> MaterialTheme.colorScheme.primary
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val isClient = currentUser?.id == c.clientId
                
                if (c.status == "FINALIZED" || c.status == "WON" || c.status == "LOST") {
                    val isAcceptedLawyer = currentUser?.id == c.finalizedWithId

                    if (c.status == "FINALIZED") {
                        if (isClient) {
                            GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                Text(
                                    text = "Handshake established with ${acceptedLawyerEntity?.fullName ?: "Professional"}.",
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "Mark operational outcome upon resolution.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    GradientButton(
                                        text = "Won",
                                        onClick = { selectedOutcome = "WON"; showOutcomeDialog = true },
                                        modifier = Modifier.weight(1f),
                                        brush = AppGradients.Primary
                                    )
                                    Button(
                                        onClick = { selectedOutcome = "LOST"; showOutcomeDialog = true },
                                        modifier = Modifier.weight(1f).height(50.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.2f)),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f))
                                    ) {
                                        Text("Lost", color = Color(0xFFEF4444))
                                    }
                                }
                            }
                        } else if (isAcceptedLawyer) {
                            GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                                Text(
                                    text = "Operational Protocol: Handshake Confirmed. Access client intelligence below.",
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    } else {
                        GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                            Text(
                                text = "Final Outcome: ${c.status}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (c.status == "WON") Color(0xFF22C55E) else Color(0xFFEF4444),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (showOutcomeDialog) {
                    AlertDialog(
                        onDismissRequest = { showOutcomeDialog = false },
                        containerColor = MaterialTheme.colorScheme.surface,
                        title = { Text("Confirm Resolution", fontWeight = FontWeight.Bold, color = Color.White) },
                        text = { Text("Synchronize outcome as $selectedOutcome? This action updates global performance metrics.", color = Color.White.copy(alpha = 0.7f)) },
                        confirmButton = {
                            GradientButton(
                                text = "Confirm",
                                onClick = {
                                    caseViewModel.closeCase(c.id, selectedOutcome) {
                                        showOutcomeDialog = false
                                    }
                                },
                                modifier = Modifier.width(100.dp)
                            )
                        },
                        dismissButton = {
                            TextButton(onClick = { showOutcomeDialog = false }) { Text("Cancel", color = Color.White.copy(alpha = 0.6f)) }
                        },
                        shape = RoundedCornerShape(24.dp)
                    )
                }

                val canSeeContactInfo = isClient || 
                                      (leadEntity != null && (leadEntity?.status == "REVEALED" || leadEntity?.status == "CONFIRMED"))

                if (canSeeContactInfo) {
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text("Communication Channels", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        if (isClient) {
                            if ((c.status == "FINALIZED" || c.status == "WON" || c.status == "LOST") && acceptedLawyerEntity != null) {
                                InfoRow("Professional Entity", acceptedLawyerEntity?.fullName ?: "N/A")
                                InfoRow("Direct Email", acceptedLawyerEntity?.email ?: "N/A")
                                InfoRow("Voice Comm", acceptedLawyerEntity?.phone ?: "N/A")
                            } else {
                                InfoRow("Authorized Email", clientEntity?.email ?: "N/A")
                                InfoRow("Voice Comm", clientEntity?.phone ?: "N/A")
                            }
                        } else {
                            InfoRow("Client Identity", clientEntity?.fullName ?: "N/A")
                            InfoRow("Direct Email", clientEntity?.email ?: "N/A")
                            InfoRow("Voice Comm", clientEntity?.phone ?: "N/A")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                if (currentUser?.role == "LAWYER" || currentUser?.role == "STUDENT") {
                    if (leadEntity == null) {
                        if (c.status == "OPEN") {
                            GradientButton(
                                text = "Request Engagement",
                                onClick = {
                                    caseViewModel.applyForCase(c.id, currentUser?.id ?: 0)
                                    navController.popBackStack()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        if (c.status == "OPEN") {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Engagement Protocol", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(text = leadEntity?.status ?: "", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                
                                if (leadEntity?.status == "PENDING" && leadEntity?.receiverId != 0) {
                                    Spacer(modifier = Modifier.height(20.dp))
                                    GradientButton(
                                        text = "Initialize Connection",
                                        onClick = {
                                            caseViewModel.updateLeadStatus(leadEntity!!.id, "REVEALED") {
                                                navController.navigate(Screen.LawyerDashboard.route) {
                                                    popUpTo(Screen.LawyerDashboard.route) { inclusive = true }
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else if (leadEntity?.status == "REVEALED") {
                                    Spacer(modifier = Modifier.height(20.dp))
                                    if (leadEntity?.applicantConfirmed == true) {
                                        Text("Awaiting Client Verification...", color = Color.White.copy(alpha = 0.6f))
                                    } else {
                                        GradientButton(
                                            text = "Verify Connection",
                                            onClick = {
                                                caseViewModel.confirmLead(leadEntity!!.id, isClient = false)
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            brush = AppGradients.Secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.5f))
        Text(text = value, style = MaterialTheme.typography.bodyLarge, color = Color.White, fontWeight = FontWeight.Medium)
    }
}
