package com.example.lawconnect_v0

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lawconnect_v0.data.CaseEntity
import com.example.lawconnect_v0.data.LeadEntity
import com.example.lawconnect_v0.data.UserEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseLeadsScreen(caseId: Int, navController: NavController, authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    val leads by caseViewModel.getLeadsForCase(caseId).collectAsState(initial = emptyList())
    var caseEntity by remember { mutableStateOf<CaseEntity?>(null) }

    LaunchedEffect(caseId) {
        caseEntity = caseViewModel.getCaseById(caseId)
    }

    // Filter leads if case is finalized
    val displayLeads = if (caseEntity?.status == "FINALIZED" || caseEntity?.status == "WON" || caseEntity?.status == "LOST") {
        leads.filter { it.status == "CONFIRMED" }
    } else {
        leads
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Leads for: ${caseEntity?.title ?: "Loading..."}") })
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            val currentCase = caseEntity
            if (currentCase != null) {
                if (currentCase.status == "FINALIZED") {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Handshake Complete. Case in progress.",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                Button(
                                    onClick = { caseViewModel.closeCase(caseId, "WON") {
                                        navController.popBackStack()
                                    }},
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                                ) {
                                    Text("Win")
                                }
                                Button(
                                    onClick = { caseViewModel.closeCase(caseId, "LOST") {
                                        navController.popBackStack()
                                    }},
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
                                ) {
                                    Text("Loss")
                                }
                            }
                        }
                    }
                } else if (currentCase.status == "WON" || currentCase.status == "LOST") {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            modifier = Modifier.padding(16.dp),
                            text = "Case Closed: ${currentCase.status}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            if (displayLeads.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (caseEntity?.status == "FINALIZED") "No confirmed lead found." else "No leads yet.")
                }
            } else {
                LazyColumn {
                    items(displayLeads) { lead ->
                        LeadItem(
                            lead = lead,
                            caseStatus = caseEntity?.status ?: "OPEN",
                            authViewModel = authViewModel,
                            navController = navController,
                            onAccept = {
                                caseViewModel.updateLeadStatus(lead.id, "REVEALED")
                            },
                            onConfirm = {
                                caseViewModel.confirmLead(lead.id, isClient = true)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LeadItem(
    lead: LeadEntity, 
    caseStatus: String, 
    authViewModel: AuthViewModel, 
    navController: NavController,
    onAccept: () -> Unit, 
    onConfirm: () -> Unit
) {
    var applicant by remember { mutableStateOf<UserEntity?>(null) }

    LaunchedEffect(lead.applicantId) {
        applicant = authViewModel.getUserById(lead.applicantId)
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = applicant?.fullName ?: applicant?.email ?: "Loading...", 
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.clickable { 
                            applicant?.id?.let { navController.navigate(Screen.Profile.createRoute(it)) }
                        }
                    )
                    Text(text = "Role: ${applicant?.role ?: "..."}", style = MaterialTheme.typography.bodySmall)
                    
                    val displayStatus = if ((caseStatus == "FINALIZED" || caseStatus == "WON" || caseStatus == "LOST") && lead.status != "CONFIRMED") {
                        "Closed"
                    } else {
                        "Status: ${lead.status}"
                    }
                    Text(text = displayStatus, style = MaterialTheme.typography.bodySmall)
                }
                
                if (!lead.initiatedByClient && (caseStatus == "OPEN" || caseStatus == "FINALIZED" || lead.status == "CONFIRMED")) {
                    when (lead.status) {
                        "PENDING" -> {
                            Button(onClick = onAccept) {
                                Text("Accept Lead")
                            }
                        }
                        "REVEALED" -> {
                            if (lead.clientConfirmed) {
                                Text("Waiting for Lawyer...", style = MaterialTheme.typography.bodySmall)
                            } else {
                                Button(onClick = onConfirm) {
                                    Text("Confirm")
                                }
                            }
                        }
                        "CONFIRMED" -> {
                            Text(text = "Handshake Complete", color = Color(0xFF2E7D32), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                } else if (lead.initiatedByClient) {
                   if (lead.status == "CONFIRMED") {
                        Text(text = "Handshake Complete", color = Color(0xFF2E7D32), style = MaterialTheme.typography.labelLarge)
                   } else {
                        Text(text = "Private Invite Sent", style = MaterialTheme.typography.labelMedium)
                   }
                }
            }

            // Confidentiality: Show contact info only if REVEALED or CONFIRMED
            if (lead.status == "REVEALED" || lead.status == "CONFIRMED") {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(text = "Contact Information", style = MaterialTheme.typography.labelLarge)
                Text(text = "Phone: ${applicant?.phone ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Email: ${applicant?.email ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
