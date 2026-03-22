package com.example.lawconnect_v0

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.lawconnect_v0.data.CaseEntity
import com.example.lawconnect_v0.data.UserEntity
import com.example.lawconnect_v0.data.LeadEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardTopAppBar(title: String, navController: NavController, authViewModel: AuthViewModel) {
    val currentUser by authViewModel.currentUser.collectAsState()
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        ),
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
        },
        modifier = Modifier.background(
            Brush.verticalGradient(
                listOf(MaterialTheme.colorScheme.background, Color.Transparent)
            )
        )
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            content()
        }
    }
}

@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    brush: Brush = AppGradients.Primary
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush),
            contentAlignment = Alignment.Center
        ) {
            Text(text, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }
    }
}

@Composable
fun ClientDashboard(navController: NavController, authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    var showDialog by remember { mutableStateOf(false) }
    val currentUser by authViewModel.currentUser.collectAsState()
    val myCases by caseViewModel.getCasesByClientId(currentUser?.id ?: 0).collectAsState(initial = emptyList())

    Scaffold(
        topBar = { DashboardTopAppBar("LegalConnect", navController, authViewModel) },
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = { navController.navigate(Screen.LawyerDiscovery.route) },
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Discovery")
                }
                Spacer(modifier = Modifier.height(16.dp))
                FloatingActionButton(
                    onClick = { showDialog = true },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Case")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text(
                text = "Welcome, ${currentUser?.fullName ?: "Legal User"}",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Text(
                text = "Manage your legal requests",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            var selectedTab by remember { mutableIntStateOf(0) }
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                divider = {},
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("My Cases", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Network", fontWeight = FontWeight.Bold) }
                )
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
        otherParty = authViewModel.getUserById(if (isIncoming) lead.applicantId else lead.receiverId)
    }

    GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = otherParty?.fullName ?: otherParty?.email ?: "Legal Professional", 
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
            modifier = Modifier.clickable { 
                otherParty?.id?.let { navController.navigate(Screen.Profile.createRoute(it)) }
            }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.secondary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = lead.status,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        lead.offeredBudget?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Budget Offering: $$it",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
        }

        if (lead.status == "REVEALED" || lead.status == "CONFIRMED") {
            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.White.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Contact: ${otherParty?.phone ?: "N/A"}", color = Color.White.copy(alpha = 0.7f))
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.End) {
            if (isIncoming && lead.status == "PENDING") {
                GradientButton(text = "Accept", onClick = { 
                    caseViewModel.updateLeadStatus(lead.id, "REVEALED") {
                        onAccepted?.invoke()
                    }
                }, modifier = Modifier.width(120.dp))
            } else if (lead.status == "REVEALED") {
                GradientButton(
                    text = if ((isIncoming && lead.applicantConfirmed) || (!isIncoming && lead.clientConfirmed)) "Syncing..." else "Confirm",
                    onClick = { caseViewModel.confirmLead(lead.id, isClient = !isIncoming) },
                    modifier = Modifier.width(140.dp)
                )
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
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Initiate New Case", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column {
                OutlinedTextField(
                    value = title, 
                    onValueChange = { title = it }, 
                    label = { Text("Title") }, 
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = description, 
                    onValueChange = { description = it }, 
                    label = { Text("Description") }, 
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Legal Field") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedTextColor = Color.White,
                            focusedTextColor = Color.White,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                        )
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; expanded = false })
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = budget, 
                    onValueChange = { budget = it }, 
                    label = { Text("Budget Allocation ($)") }, 
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                    )
                )
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
                    Checkbox(checked = studentEligible, onCheckedChange = { studentEligible = it })
                    Text("Allow Student Assistance", color = Color.White)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPublic, onCheckedChange = { isPublic = it })
                    Text("Broadcast to Marketplace", color = Color.White)
                }
            }
        },
        confirmButton = {
            GradientButton(
                text = "Broadcast Case",
                onClick = {
                    onPost(CaseEntity(
                        clientId = 0,
                        title = title,
                        description = description,
                        category = category,
                        budget = budget.toDoubleOrNull() ?: 0.0,
                        studentEligible = studentEligible,
                        isPublic = isPublic
                    ))
                },
                modifier = Modifier.fillMaxWidth()
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.White.copy(alpha = 0.6f)) }
        },
        shape = RoundedCornerShape(24.dp)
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
        topBar = { DashboardTopAppBar("Pro Console", navController, authViewModel) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                divider = {},
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Discover", fontWeight = FontWeight.Bold) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Assignments", fontWeight = FontWeight.Bold) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Direct", fontWeight = FontWeight.Bold) })
            }
            when (selectedTab) {
                0 -> DiscoveryDashboard(cases = cases, navController = navController)
                1 -> MyApplicationsList(leads = myLeads, caseViewModel = caseViewModel, navController = navController, authViewModel = authViewModel)
                2 -> {
                    if (incomingRequests.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No incoming direct requests.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    
    GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(text = caseEntity?.title ?: "Secure Case", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text("Priority Invite", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
        }
        
        lead.offeredBudget?.let {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Engagement: $$it", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { navController.navigate(Screen.CaseDetail.createRoute(lead.caseId)) }) {
                Text("Analyze Details", color = Color.White.copy(alpha = 0.7f))
            }
            Spacer(modifier = Modifier.width(12.dp))
            GradientButton(
                text = "Accept",
                onClick = { 
                    caseViewModel.updateLeadStatus(lead.id, "REVEALED") {
                        onAccepted?.invoke()
                    }
                },
                modifier = Modifier.width(100.dp),
                brush = AppGradients.Secondary
            )
        }
    }
}

@Composable
fun StudentDashboard(navController: NavController, authViewModel: AuthViewModel, caseViewModel: CaseViewModel) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val cases by caseViewModel.getAvailableCases("", true, currentUser?.id ?: 0).collectAsState(initial = emptyList())
    val myLeads by caseViewModel.getLeadsByApplicantId(currentUser?.id ?: 0).collectAsState(initial = emptyList())

    Scaffold(
        topBar = { DashboardTopAppBar("Student Hub", navController, authViewModel) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            var selectedTab by remember { mutableIntStateOf(0) }
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary,
                divider = {},
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Available", fontWeight = FontWeight.Bold) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("My Apps", fontWeight = FontWeight.Bold) })
            }
            if (selectedTab == 0) {
                DiscoveryDashboard(cases = cases, navController = navController)
            } else {
                MyApplicationsList(leads = myLeads, caseViewModel = caseViewModel, navController = navController, authViewModel = authViewModel)
            }
        }
    }
}

@Composable
fun MyApplicationsList(leads: List<LeadEntity>, caseViewModel: CaseViewModel, navController: NavController, authViewModel: AuthViewModel) {
    if (leads.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No active applications.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                    DirectLeadItem(lead = lead, authViewModel = authViewModel, caseViewModel = caseViewModel, navController = navController)
                }
            }
        }
    }
}

@Composable
fun DiscoveryDashboard(cases: List<CaseEntity>, navController: NavController, modifier: Modifier = Modifier) {
    if (cases.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No assignments available at this time.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    GlassCard(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).clickable { onClick() }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = case.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = case.category, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (status != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = status, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Engagement: ", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "$${case.budget}", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
        }
        if (!case.isPublic) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "INTERNAL PRIVATE", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
        }
        if (leadCount != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Pro Applicants: $leadCount", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
fun AdminDashboard(navController: NavController, authViewModel: AuthViewModel) {
    val unverifiedUsers by authViewModel.getUnverifiedUsers().collectAsState(initial = emptyList())

    Scaffold(
        topBar = { DashboardTopAppBar("Admin Control", navController, authViewModel) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            Text(text = "Verification Queue", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))
            
            if (unverifiedUsers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("System fully verified.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    GlassCard(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = user.fullName ?: user.email, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = user.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = user.role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
                if (user.role == "LAWYER") {
                    Text(text = "Bar Identification: ${user.barId}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.6f))
                }
            }
            GradientButton(
                text = "Verify",
                onClick = onApprove,
                modifier = Modifier.width(90.dp),
                brush = AppGradients.Primary
            )
        }
    }
}
