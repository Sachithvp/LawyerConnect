package com.example.lawconnect_v0

import androidx.compose.foundation.layout.*
<<<<<<< HEAD
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
=======
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
<<<<<<< HEAD
import androidx.compose.ui.text.font.FontWeight
=======
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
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

<<<<<<< HEAD
    val successColor = Color(0xFF22C55E)
    val errorColor = Color(0xFFEF4444)

=======
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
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
<<<<<<< HEAD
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
=======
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
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840

                // Finalized/Closed Logic
                val isClient = currentUser?.id == c.clientId
                
                if (c.status == "FINALIZED" || c.status == "WON" || c.status == "LOST") {
                    val isAcceptedLawyer = currentUser?.id == c.finalizedWithId

                    if (c.status == "FINALIZED") {
                        if (isClient) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
<<<<<<< HEAD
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
=======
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
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                                        ) {
                                            Text("Mark as Won")
                                        }
                                        Button(
                                            onClick = { selectedOutcome = "LOST"; showOutcomeDialog = true },
<<<<<<< HEAD
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = errorColor),
                                            shape = MaterialTheme.shapes.medium
=======
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                                        ) {
                                            Text("Mark as Lost")
                                        }
                                    }
                                }
                            }
                        } else if (isAcceptedLawyer) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
<<<<<<< HEAD
                                colors = CardDefaults.cardColors(containerColor = successColor.copy(alpha = 0.1f)),
                                shape = MaterialTheme.shapes.medium
=======
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                            ) {
                                Text(
                                    modifier = Modifier.padding(16.dp),
                                    text = "Handshake Complete! You have been selected for this case. Contact the client below.",
<<<<<<< HEAD
                                    color = successColor,
                                    fontWeight = FontWeight.Medium
=======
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
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                                )
                            }
                        }
                    } else {
                        // WON or LOST status
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(
<<<<<<< HEAD
                                containerColor = if (c.status == "WON") successColor.copy(alpha = 0.1f) else errorColor.copy(alpha = 0.1f)
                            ),
                            shape = MaterialTheme.shapes.medium
=======
                                containerColor = if (c.status == "WON") Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                            )
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                        ) {
                            Text(
                                modifier = Modifier.padding(16.dp),
                                text = "Outcome: ${c.status}",
                                style = MaterialTheme.typography.headlineSmall,
<<<<<<< HEAD
                                color = if (c.status == "WON") successColor else errorColor,
                                fontWeight = FontWeight.Bold
=======
                                color = if (c.status == "WON") Color(0xFF2E7D32) else Color.Red
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                            )
                        }
                    }
                }

                if (showOutcomeDialog) {
                    AlertDialog(
                        onDismissRequest = { showOutcomeDialog = false },
<<<<<<< HEAD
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
=======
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
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                val canSeeContactInfo = isClient || 
                                      (leadEntity != null && (leadEntity?.status == "REVEALED" || leadEntity?.status == "CONFIRMED"))

                if (canSeeContactInfo) {
<<<<<<< HEAD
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
=======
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
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                            }
                        }
                    }
                }

<<<<<<< HEAD
                Spacer(modifier = Modifier.height(32.dp))
=======
                Spacer(modifier = Modifier.weight(1f))
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                
                if (currentUser?.role == "LAWYER" || currentUser?.role == "STUDENT") {
                    if (leadEntity == null) {
                        if (c.status == "OPEN") {
                            Button(
                                onClick = {
                                    caseViewModel.applyForCase(c.id, currentUser?.id ?: 0)
                                    navController.popBackStack()
                                },
<<<<<<< HEAD
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                shape = MaterialTheme.shapes.medium
                            ) {
                                Text("Apply for Lead", style = MaterialTheme.typography.titleMedium)
=======
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Apply for Lead")
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            if (c.status == "OPEN") {
<<<<<<< HEAD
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
=======
                                Text(text = "Application Status: ${leadEntity?.status}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                                
                                if (leadEntity?.status == "PENDING" && leadEntity?.receiverId != 0) {
                                    Button(
                                        onClick = {
                                            caseViewModel.updateLeadStatus(leadEntity!!.id, "REVEALED") {
                                                navController.navigate(Screen.LawyerDashboard.route) {
                                                    popUpTo(Screen.LawyerDashboard.route) { inclusive = true }
                                                }
                                            }
                                        },
<<<<<<< HEAD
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
=======
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                    ) {
                                        Text("Accept Private Invite")
                                    }
                                } else if (leadEntity?.status == "REVEALED") {
                                    if (leadEntity?.applicantConfirmed == true) {
                                        Text("Waiting for Client to confirm...", style = MaterialTheme.typography.bodyMedium)
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                                    } else {
                                        Button(
                                            onClick = {
                                                caseViewModel.confirmLead(leadEntity!!.id, isClient = false)
                                            },
<<<<<<< HEAD
                                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp).height(56.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                            shape = MaterialTheme.shapes.medium
                                        ) {
                                            Text("Confirm Connection", style = MaterialTheme.typography.titleMedium)
=======
                                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                                        ) {
                                            Text("Confirm Connection")
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
<<<<<<< HEAD
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
=======
                    CircularProgressIndicator()
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                }
            }
        }
    }
}
<<<<<<< HEAD

@Composable
fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
    }
}
=======
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
