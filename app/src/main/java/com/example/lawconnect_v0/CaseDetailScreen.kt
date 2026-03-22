package com.example.lawconnect_v0

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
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

    val successColor = Color(0xFF22C55E)
    val errorColor = Color(0xFFEF4444)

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
                title = { Text("Case Details", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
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
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = c.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = c.category,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Description",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = c.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(
                                    text = "Budget",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$${c.budget}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                                Text(
                                    text = "Status",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = c.status,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = when(c.status) {
                                        "OPEN" -> successColor
                                        "WON" -> successColor
                                        "LOST" -> errorColor
                                        else -> MaterialTheme.colorScheme.primary
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Finalized/Closed Logic
                val isClient = currentUser?.id == c.clientId
                
                if (c.status == "FINALIZED" || c.status == "WON" || c.status == "LOST") {
                    val isAcceptedLawyer = currentUser?.id == c.finalizedWithId

                    if (c.status == "FINALIZED") {
                        if (isClient) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = successColor.copy(alpha = 0.1f)),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Handshake Complete with ${acceptedLawyerEntity?.fullName ?: acceptedLawyerEntity?.email ?: "professional"}.",
                                        fontWeight = FontWeight.SemiBold,
                                        color = successColor
                                    )
                                    Text(
                                        text = "Please mark the outcome once the case is resolved.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = successColor
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { selectedOutcome = "WON"; showOutcomeDialog = true },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = successColor),
                                            shape = MaterialTheme.shapes.medium
                                        ) {
                                            Text("Mark as Won")
                                        }
                                        Button(
                                            onClick = { selectedOutcome = "LOST"; showOutcomeDialog = true },
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = errorColor),
                                            shape = MaterialTheme.shapes.medium
                                        ) {
                                            Text("Mark as Lost")
                                        }
                                    }
                                }
                            }
                        } else if (isAcceptedLawyer) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = successColor.copy(alpha = 0.1f)),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text(
                                    modifier = Modifier.padding(16.dp),
                                    text = "Handshake Complete! You have been selected for this case. Contact the client below.",
                                    color = successColor,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    } else {
                        // WON or LOST status
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (c.status == "WON") successColor.copy(alpha = 0.1f) else errorColor.copy(alpha = 0.1f)
                            ),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text(
                                modifier = Modifier.padding(16.dp),
                                text = "Outcome: ${c.status}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (c.status == "WON") successColor else errorColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (showOutcomeDialog) {
                    AlertDialog(
                        onDismissRequest = { showOutcomeDialog = false },
                        title = { Text("Confirm Outcome", fontWeight = FontWeight.Bold) },
                        text = { Text("Are you sure you want to mark this case as $selectedOutcome? This will close the case and update the professional's public record.") },
                        confirmButton = {
                            Button(
                                onClick = {
                                    caseViewModel.closeCase(c.id, selectedOutcome) {
                                        showOutcomeDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) { Text("Confirm") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showOutcomeDialog = false }) { Text("Cancel") }
                        },
                        shape = MaterialTheme.shapes.large
                    )
                }

                // Contact Information Card
                val canSeeContactInfo = isClient || 
                                      (leadEntity != null && (leadEntity?.status == "REVEALED" || leadEntity?.status == "CONFIRMED"))

                if (canSeeContactInfo) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Contact Information", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            if (isClient) {
                                if ((c.status == "FINALIZED" || c.status == "WON" || c.status == "LOST") && acceptedLawyerEntity != null) {
                                    InfoRow("Professional", acceptedLawyerEntity?.fullName ?: acceptedLawyerEntity?.email ?: "N/A")
                                    InfoRow("Email", acceptedLawyerEntity?.email ?: "N/A")
                                    InfoRow("Phone", acceptedLawyerEntity?.phone ?: "N/A")
                                } else {
                                    InfoRow("My Email", clientEntity?.email ?: "N/A")
                                    InfoRow("My Phone", clientEntity?.phone ?: "N/A")
                                }
                            } else {
                                InfoRow("Client Name", clientEntity?.fullName ?: clientEntity?.email ?: "N/A")
                                InfoRow("Client Email", clientEntity?.email ?: "N/A")
                                InfoRow("Client Phone", clientEntity?.phone ?: "N/A")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                if (currentUser?.role == "LAWYER" || currentUser?.role == "STUDENT") {
                    if (leadEntity == null) {
                        if (c.status == "OPEN") {
                            Button(
                                onClick = {
                                    caseViewModel.applyForCase(c.id, currentUser?.id ?: 0)
                                    navController.popBackStack()
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Apply for Lead", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (c.status == "OPEN") {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(text = "Application Status", style = MaterialTheme.typography.labelLarge)
                                        Text(text = leadEntity?.status ?: "", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                    }
                                }
                                
                                if (leadEntity?.status == "PENDING" && leadEntity?.receiverId != 0) {
                                    Button(
                                        onClick = {
                                            caseViewModel.updateLeadStatus(leadEntity!!.id, "REVEALED") {
                                                navController.navigate(Screen.LawyerDashboard.route) {
                                                    popUpTo(Screen.LawyerDashboard.route) { inclusive = true }
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(56.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        shape = MaterialTheme.shapes.medium
                                    ) {
                                        Text("Accept Private Invite", style = MaterialTheme.typography.titleMedium)
                                    }
                                } else if (leadEntity?.status == "REVEALED") {
                                    if (leadEntity?.applicantConfirmed == true) {
                                        Text(
                                            "Waiting for Client to confirm...", 
                                            modifier = Modifier.padding(top = 16.dp),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Button(
                                            onClick = {
                                                caseViewModel.confirmLead(leadEntity!!.id, isClient = false)
                                            },
                                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(56.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                            shape = MaterialTheme.shapes.medium
                                        ) {
                                            Text("Confirm Connection", style = MaterialTheme.typography.titleMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
    }
}
