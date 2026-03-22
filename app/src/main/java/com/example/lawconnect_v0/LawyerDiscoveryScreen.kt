package com.example.lawconnect_v0

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lawconnect_v0.data.UserEntity
import com.example.lawconnect_v0.data.LeadEntity
import com.example.lawconnect_v0.data.CaseEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LawyerDiscoveryScreen(navController: NavController, authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    val professionals by authViewModel.getVerifiedLawyers().collectAsState(initial = emptyList())
    val currentUser by authViewModel.currentUser.collectAsState()
    val requestStatus by caseViewModel.requestStatus.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(requestStatus) {
        if (requestStatus is CaseViewModel.RequestResult.Error) {
            Toast.makeText(context, (requestStatus as CaseViewModel.RequestResult.Error).message, Toast.LENGTH_SHORT).show()
            caseViewModel.resetRequestStatus()
        } else if (requestStatus is CaseViewModel.RequestResult.Success) {
            Toast.makeText(context, "Request sent successfully!", Toast.LENGTH_SHORT).show()
            caseViewModel.resetRequestStatus()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Discover Professionals") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            if (professionals.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No verified professionals found.")
                }
            } else {
                LazyColumn {
                    items(professionals) { professional ->
                        ProfessionalCard(
                            professional = professional,
                            currentUserId = currentUser?.id ?: 0,
                            caseViewModel = caseViewModel
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfessionalCard(professional: UserEntity, currentUserId: Int, caseViewModel: CaseViewModel) {
    var showDialog by remember { mutableStateOf(false) }
    val clientCases by caseViewModel.getCasesByClientId(currentUserId).collectAsState(initial = emptyList())

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = professional.email, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                
                // Role Badge
                Surface(
                    color = if (professional.role == "STUDENT") Color(0xFF4CAF50) else Color(0xFF2196F3),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = if (professional.role == "STUDENT") "Law Student" else "Professional Lawyer",
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            
            professional.expertise?.let {
                Text(text = "Expertise: $it", style = MaterialTheme.typography.bodyMedium)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = { showDialog = true },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Request Service")
            }
        }
    }

    if (showDialog) {
        RequestServiceDialog(
            cases = clientCases,
            onDismiss = { showDialog = false },
            onSendRequest = { caseId, budget ->
                caseViewModel.requestLawyerService(currentUserId, professional.id, caseId, budget)
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestServiceDialog(
    cases: List<CaseEntity>,
    onDismiss: () -> Unit,
    onSendRequest: (Int, Double?) -> Unit
) {
    var selectedCase by remember { mutableStateOf<CaseEntity?>(null) }
    var budget by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Private Request") },
        text = {
            Column {
                Text("Select a case for this professional:", style = MaterialTheme.typography.labelMedium)
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedCase?.title ?: "Select Case",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        cases.forEach { kase ->
                            DropdownMenuItem(
                                text = { Text(kase.title) },
                                onClick = {
                                    selectedCase = kase
                                    budget = kase.budget.toString()
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = budget,
                    onValueChange = { budget = it },
                    label = { Text("Offered Budget ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSendRequest(selectedCase?.id ?: 0, budget.toDoubleOrNull())
                },
                enabled = selectedCase != null || budget.isNotEmpty()
            ) {
                Text("Send Request")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
