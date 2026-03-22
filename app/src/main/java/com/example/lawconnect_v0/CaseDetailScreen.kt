package com.example.lawconnect_v0

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
        topBar = { TopAppBar(title = { Text("Case Details") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            if (currentCase != null) {
                val c = currentCase!!
                Text(text = c.title, style = MaterialTheme.typography.headlineMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Category: ${c.category}", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(text = "Description:", style = MaterialTheme.typography.labelLarge)
                Text(text = c.description, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(text = "Budget: $${c.budget}", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(24.dp))

                // Finalized/Closed Logic
                val isClient = currentUser?.id == c.clientId
                
                if (c.status == "FINALIZED" || c.status == "WON" || c.status == "LOST") {
                    val isAcceptedLawyer = currentUser?.id == c.finalizedWithId

                    if (c.status == "FINALIZED") {
                        if (isClient) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Handshake Complete with ${acceptedLawyerEntity?.fullName ?: acceptedLawyerEntity?.email ?: "professional"}. Please mark the outcome once the case is resolved.",
                                        color = Color(0xFF2E7D32)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                        Button(
                                            onClick = { selectedOutcome = "WON"; showOutcomeDialog = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                        ) {
                                            Text("Mark as Won")
                                        }
                                        Button(
                                            onClick = { selectedOutcome = "LOST"; showOutcomeDialog = true },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("Mark as Lost")
                                        }
                                    }
                                }
                            }
                        } else if (isAcceptedLawyer) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                            ) {
                                Text(
                                    modifier = Modifier.padding(16.dp),
                                    text = "Handshake Complete! You have been selected for this case. Contact the client below.",
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        } else {
                             Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Text(
                                    modifier = Modifier.padding(16.dp),
                                    text = "Handshake Complete. This case is currently finalized.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        // WON or LOST status
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (c.status == "WON") Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                            )
                        ) {
                            Text(
                                modifier = Modifier.padding(16.dp),
                                text = "Outcome: ${c.status}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = if (c.status == "WON") Color(0xFF2E7D32) else Color.Red
                            )
                        }
                    }
                }

                if (showOutcomeDialog) {
                    AlertDialog(
                        onDismissRequest = { showOutcomeDialog = false },
                        title = { Text("Confirm Outcome") },
                        text = { Text("Are you sure you want to mark this case as $selectedOutcome? This will close the case and update the professional's public record.") },
                        confirmButton = {
                            Button(onClick = {
                                caseViewModel.closeCase(c.id, selectedOutcome) {
                                    showOutcomeDialog = false
                                }
                            }) { Text("Confirm") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showOutcomeDialog = false }) { Text("Cancel") }
                        }
                    )
                }

                // Contact Information
                val canSeeContactInfo = isClient || 
                                      (leadEntity != null && (leadEntity?.status == "REVEALED" || leadEntity?.status == "CONFIRMED"))

                if (canSeeContactInfo) {
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Contact Information", style = MaterialTheme.typography.titleMedium)
                            
                            if (isClient) {
                                if ((c.status == "FINALIZED" || c.status == "WON" || c.status == "LOST") && acceptedLawyerEntity != null) {
                                    Text("Professional: ${acceptedLawyerEntity?.fullName ?: acceptedLawyerEntity?.email}")
                                    Text("Email: ${acceptedLawyerEntity?.email}")
                                    Text("Phone: ${acceptedLawyerEntity?.phone}")
                                } else {
                                    Text("My Email (Client): ${clientEntity?.email}")
                                    Text("My Phone (Client): ${clientEntity?.phone}")
                                }
                            } else {
                                // Lawyer sees client info
                                Text("Client Name: ${clientEntity?.fullName ?: clientEntity?.email ?: "N/A"}")
                                Text("Client Email: ${clientEntity?.email ?: "N/A"}")
                                Text("Client Phone: ${clientEntity?.phone ?: "N/A"}")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
                
                if (currentUser?.role == "LAWYER" || currentUser?.role == "STUDENT") {
                    if (leadEntity == null) {
                        if (c.status == "OPEN") {
                            Button(
                                onClick = {
                                    caseViewModel.applyForCase(c.id, currentUser?.id ?: 0)
                                    navController.popBackStack()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Apply for Lead")
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (c.status == "OPEN") {
                                Text(text = "Application Status: ${leadEntity?.status}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                
                                if (leadEntity?.status == "PENDING" && leadEntity?.receiverId != 0) {
                                    Button(
                                        onClick = {
                                            caseViewModel.updateLeadStatus(leadEntity!!.id, "REVEALED") {
                                                navController.navigate(Screen.LawyerDashboard.route) {
                                                    popUpTo(Screen.LawyerDashboard.route) { inclusive = true }
                                                }
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    ) {
                                        Text("Accept Private Invite")
                                    }
                                } else if (leadEntity?.status == "REVEALED") {
                                    if (leadEntity?.applicantConfirmed == true) {
                                        Text("Waiting for Client to confirm...", style = MaterialTheme.typography.bodyMedium)
                                    } else {
                                        Button(
                                            onClick = {
                                                caseViewModel.confirmLead(leadEntity!!.id, isClient = false)
                                            },
                                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                        ) {
                                            Text("Confirm Connection")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
