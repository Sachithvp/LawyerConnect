package com.example.lawconnect_v0

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lawconnect_v0.data.CaseEntity
import com.example.lawconnect_v0.data.UserEntity
import com.example.lawconnect_v0.data.LeadEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardTopAppBar(title: String, navController: NavController, authViewModel: AuthViewModel) {
    val currentUser by authViewModel.currentUser.collectAsState()
    TopAppBar(
        title = { Text(title) },
        actions = {
            IconButton(onClick = {
                currentUser?.id?.let { id ->
                    navController.navigate(Screen.Profile.createRoute(id))
                }
            }) {
                Icon(Icons.Default.AccountCircle, contentDescription = "Profile")
            }
            IconButton(onClick = {
                authViewModel.logout()
            }) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
            }
        }
    )
}

@Composable
fun ClientDashboard(navController: NavController, authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    var showDialog by remember { mutableStateOf(false) }
    val currentUser by authViewModel.currentUser.collectAsState()
    val myCases by caseViewModel.getCasesByClientId(currentUser?.id ?: 0).collectAsState(initial = emptyList())

    Scaffold(
        topBar = { DashboardTopAppBar("Client Dashboard", navController, authViewModel) },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = { navController.navigate(Screen.LawyerDiscovery.route) },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search Professionals")
                }
                Spacer(modifier = Modifier.height(16.dp))
                FloatingActionButton(onClick = { showDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Post Case")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text(text = "Welcome, ${currentUser?.fullName ?: currentUser?.email}", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            
            var selectedTab by remember { mutableIntStateOf(0) }
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("My Cases") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Sent Requests") })
            }

            if (selectedTab == 0) {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 16.dp)) {
                    items(myCases) { case ->
                        val leads by caseViewModel.getLeadsForCase(case.id).collectAsState(initial = emptyList())
                        CaseCard(
                            case = case,
                            leadCount = leads.size,
                            onClick = {
                                navController.navigate(Screen.CaseLeads.createRoute(case.id))
                            }
                        )
                    }
                }
            } else {
                val sentRequests by caseViewModel.getLeadsByReceiverId(currentUser?.id ?: 0).collectAsState(initial = emptyList())
                LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 16.dp)) {
                    items(sentRequests.filter { it.caseId == 0 }) { lead ->
                        DirectLeadItem(lead = lead, authViewModel = authViewModel, caseViewModel = caseViewModel, navController = navController)
                    }
                }
            }
            
            if (showDialog) {
                PostCaseDialog(
                    onDismiss = { showDialog = false },
                    onPost = { case ->
                        caseViewModel.postCase(case.copy(clientId = currentUser?.id ?: 0))
                        showDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun DirectLeadItem(
    lead: LeadEntity, 
    authViewModel: AuthViewModel, 
    caseViewModel: CaseViewModel, 
    navController: NavController, 
    isIncoming: Boolean = false,
    onAccepted: (() -> Unit)? = null
) {
    var otherParty by remember { mutableStateOf<UserEntity?>(null) }
    LaunchedEffect(lead.id) {
        val targetId = if (isIncoming) lead.receiverId else lead.applicantId 
        otherParty = authViewModel.getUserById(if (isIncoming) lead.receiverId else lead.applicantId)
    }

    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = otherParty?.fullName ?: otherParty?.email ?: "Loading...", 
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.clickable { 
                    otherParty?.id?.let { navController.navigate(Screen.Profile.createRoute(it)) }
                }
            )
            Text(text = "Status: ${lead.status}", style = MaterialTheme.typography.bodySmall)
            
            lead.offeredBudget?.let {
                Text(text = "Offered Budget: $$it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }

            if (lead.status == "REVEALED" || lead.status == "CONFIRMED") {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text("Contact: ${otherParty?.phone ?: "N/A"}")
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (isIncoming && lead.status == "PENDING") {
                    Button(onClick = { 
                        caseViewModel.updateLeadStatus(lead.id, "REVEALED") {
                            onAccepted?.invoke()
                        }
                    }) {
                        Text("Accept")
                    }
                } else if (lead.status == "REVEALED") {
                    Button(
                        onClick = { caseViewModel.confirmLead(lead.id, isClient = !isIncoming) }
                    ) {
                        Text(if ((isIncoming && lead.applicantConfirmed) || (!isIncoming && lead.clientConfirmed)) "Waiting..." else "Confirm")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostCaseDialog(onDismiss: () -> Unit, onPost: (CaseEntity) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Criminal") }
    var budget by remember { mutableStateOf("") }
    var studentEligible by remember { mutableStateOf(false) }
    var isPublic by remember { mutableStateOf(true) }
    val categories = listOf("Criminal", "Corporate", "Family", "Property", "Civil")
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post New Case") },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; expanded = false })
                        }
                    }
                }
                
                OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Budget") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = studentEligible, onCheckedChange = { studentEligible = it })
                    Text("Student Eligible")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPublic, onCheckedChange = { isPublic = it })
                    Text("List Publicly")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onPost(CaseEntity(
                    clientId = 0, // Set in dashboard
                    title = title,
                    description = description,
                    category = category,
                    budget = budget.toDoubleOrNull() ?: 0.0,
                    studentEligible = studentEligible,
                    isPublic = isPublic
                ))
            }) { Text("Post") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun LawyerDashboard(navController: NavController, authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val cases by caseViewModel.getAvailableCases(currentUser?.expertise ?: "", false, currentUser?.id ?: 0).collectAsState(initial = emptyList())
    val myLeads by caseViewModel.getLeadsByApplicantId(currentUser?.id ?: 0).collectAsState(initial = emptyList())
    val incomingRequests by caseViewModel.getIncomingRequests(currentUser?.id ?: 0).collectAsState(initial = emptyList())

    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = { DashboardTopAppBar("Lawyer Dashboard", navController, authViewModel) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Available") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("My Apps") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Incoming") })
            }
            when (selectedTab) {
                0 -> DiscoveryDashboard(cases = cases, navController = navController)
                1 -> MyApplicationsList(leads = myLeads, caseViewModel = caseViewModel, navController = navController)
                2 -> {
                    if (incomingRequests.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No incoming requests.")
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            items(incomingRequests) { lead ->
                                if (lead.caseId != 0) {
                                    IncomingCaseLeadItem(
                                        lead = lead, 
                                        caseViewModel = caseViewModel, 
                                        navController = navController,
                                        onAccepted = { selectedTab = 1 }
                                    )
                                } else {
                                    DirectLeadItem(
                                        lead = lead, 
                                        authViewModel = authViewModel, 
                                        caseViewModel = caseViewModel, 
                                        navController = navController, 
                                        isIncoming = true,
                                        onAccepted = { selectedTab = 1 }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IncomingCaseLeadItem(
    lead: LeadEntity, 
    caseViewModel: CaseViewModel, 
    navController: NavController,
    onAccepted: (() -> Unit)? = null
) {
    var caseEntity by remember { mutableStateOf<CaseEntity?>(null) }
    LaunchedEffect(lead.caseId) {
        caseEntity = caseViewModel.getCaseById(lead.caseId)
    }
    
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = caseEntity?.title ?: "Loading...", style = MaterialTheme.typography.titleMedium)
            Text(text = "Private Invite", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            
            lead.offeredBudget?.let {
                Text(text = "Offered Budget: $$it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { navController.navigate(Screen.CaseDetail.createRoute(lead.caseId)) }) {
                    Text("View Details")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { 
                    caseViewModel.updateLeadStatus(lead.id, "REVEALED") {
                        onAccepted?.invoke()
                    }
                }) {
                    Text("Accept")
                }
            }
        }
    }
}

@Composable
fun StudentDashboard(navController: NavController, authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val cases by caseViewModel.getAvailableCases("", true, currentUser?.id ?: 0).collectAsState(initial = emptyList())
    val myLeads by caseViewModel.getLeadsByApplicantId(currentUser?.id ?: 0).collectAsState(initial = emptyList())

    Scaffold(
        topBar = { DashboardTopAppBar("Student Dashboard", navController, authViewModel) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            var selectedTab by remember { mutableIntStateOf(0) }
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Available") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("My Applications") })
            }
            if (selectedTab == 0) {
                DiscoveryDashboard(cases = cases, navController = navController)
            } else {
                MyApplicationsList(leads = myLeads, caseViewModel = caseViewModel, navController = navController)
            }
        }
    }
}

@Composable
fun MyApplicationsList(leads: List<LeadEntity>, caseViewModel: CaseViewModel, navController: NavController) {
    if (leads.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active applications.")
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            items(leads) { lead ->
                var caseEntity by remember { mutableStateOf<CaseEntity?>(null) }
                LaunchedEffect(lead.caseId) {
                    if (lead.caseId != 0) {
                        caseEntity = caseViewModel.getCaseById(lead.caseId)
                    }
                }
                
                if (lead.caseId != 0) {
                    caseEntity?.let {
                        CaseCard(
                            case = it,
                            status = lead.status,
                            onClick = {
                                navController.navigate(Screen.CaseDetail.createRoute(it.id))
                            }
                        )
                    }
                } else {
                    // Direct requests that are now revealed/confirmed
                    Text(text = "Direct Request Status: ${lead.status}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun DiscoveryDashboard(cases: List<CaseEntity>, navController: NavController, modifier: Modifier = Modifier) {
    if (cases.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No cases available.")
        }
    } else {
        Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
            LazyColumn {
                items(cases) { case ->
                    CaseCard(case = case, onClick = {
                        navController.navigate(Screen.CaseDetail.createRoute(case.id))
                    })
                }
            }
        }
    }
}

@Composable
fun CaseCard(case: CaseEntity, leadCount: Int? = null, status: String? = null, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = case.title, style = MaterialTheme.typography.titleLarge)
                if (status != null) {
                    Text(text = status, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
            Text(text = "Category: ${case.category}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Budget: $${case.budget}", style = MaterialTheme.typography.bodySmall)
            if (!case.isPublic) {
                Text(text = "PRIVATE", color = Color.Red, style = MaterialTheme.typography.labelSmall)
            }
            if (leadCount != null) {
                Text(text = "Leads: $leadCount", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
fun AdminDashboard(navController: NavController, authViewModel: AuthViewModel) {
    val unverifiedUsers by authViewModel.getUnverifiedUsers().collectAsState(initial = emptyList())

    Scaffold(
        topBar = { DashboardTopAppBar("Admin Dashboard", navController, authViewModel) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text(text = "Pending Approvals", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))
            
            if (unverifiedUsers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No pending approvals.")
                }
            } else {
                LazyColumn {
                    items(unverifiedUsers) { user ->
                        UserApprovalCard(user = user, onApprove = {
                            authViewModel.verifyUser(user.id)
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun UserApprovalCard(user: UserEntity, onApprove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = user.email, style = MaterialTheme.typography.titleMedium)
                Text(text = "Role: ${user.role}", style = MaterialTheme.typography.bodySmall)
                if (user.role == "LAWYER") {
                    Text(text = "Bar ID: ${user.barId}", style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(onClick = onApprove) {
                Text("Approve")
            }
        }
    }
}
