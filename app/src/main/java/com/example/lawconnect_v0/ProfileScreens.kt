package com.example.lawconnect_v0

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lawconnect_v0.data.UserEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(userId: Int, navController: NavController, authViewModel: AuthViewModel) {
    var user by remember { mutableStateOf<UserEntity?>(null) }
    val currentUser by authViewModel.currentUser.collectAsState()
    val isOwnProfile = currentUser?.id == userId

    LaunchedEffect(userId) {
        user = authViewModel.getUserById(userId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                actions = {
                    if (isOwnProfile) {
                        IconButton(onClick = { navController.navigate(Screen.EditProfile.route) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profile")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (user == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = user?.fullName ?: "No Name Provided",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(text = user?.role ?: "", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                
                Spacer(modifier = Modifier.height(16.dp))

                // Bio Section
                Text(text = "About & Achievements", style = MaterialTheme.typography.titleLarge)
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = user?.bio ?: "No bio available.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Role Specific Info
                user?.let {
                    when (it.role) {
                        "LAWYER" -> LawyerInfo(it)
                        "STUDENT" -> StudentInfo(it)
                        "CLIENT" -> ClientInfo(it)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isOwnProfile) {
                    Text(text = "Contact Information (Private)", style = MaterialTheme.typography.titleLarge)
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Email: ${user?.email}")
                            Text("Phone: ${user?.phone}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LawyerInfo(user: UserEntity) {
    Text(text = "Professional Details", style = MaterialTheme.typography.titleLarge)
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Expertise: ${user.expertise ?: "N/A"}")
            Text("Experience: ${user.experienceYears ?: 0} Years")
            Text("Bar ID: ${user.barId ?: "N/A"}")
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Cases Won: ${user.casesWon}", color = Color(0xFF2E7D32))
                Text("Cases Lost: ${user.casesLost}", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun StudentInfo(user: UserEntity) {
    Text(text = "Academic Details", style = MaterialTheme.typography.titleLarge)
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("University: ${user.college ?: "N/A"}")
            Text("Student ID: ${user.studentId ?: "N/A"}")
            Text("Year of Study: ${user.yearOfStudy ?: "N/A"}")
        }
    }
}

@Composable
fun ClientInfo(user: UserEntity) {
    Text(text = "Personal Details", style = MaterialTheme.typography.titleLarge)
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Address: ${user.address ?: "N/A"}")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController, authViewModel: AuthViewModel) {
    val currentUser by authViewModel.currentUser.collectAsState()
    
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var expertise by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var college by remember { mutableStateOf("") }

    // Initialize states when currentUser is available
    LaunchedEffect(currentUser) {
        currentUser?.let {
            if (fullName.isEmpty()) fullName = it.fullName ?: ""
            if (phone.isEmpty()) phone = it.phone
            if (bio.isEmpty()) bio = it.bio ?: ""
            if (address.isEmpty()) address = it.address ?: ""
            if (expertise.isEmpty()) expertise = it.expertise ?: ""
            if (experience.isEmpty()) experience = it.experienceYears?.toString() ?: ""
            if (college.isEmpty()) college = it.college ?: ""
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Edit Profile") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio / Achievements") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
            
            when (currentUser?.role) {
                "CLIENT" -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                }
                "LAWYER" -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = expertise, onValueChange = { expertise = it }, label = { Text("Expertise") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Experience (Years)") }, modifier = Modifier.fillMaxWidth())
                }
                "STUDENT" -> {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = college, onValueChange = { college = it }, label = { Text("College/University") }, modifier = Modifier.fillMaxWidth())
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = {
                    currentUser?.let {
                        val updated = it.copy(
                            fullName = fullName,
                            phone = phone,
                            bio = bio,
                            address = if (it.role == "CLIENT") address else it.address,
                            expertise = if (it.role == "LAWYER") expertise else it.expertise,
                            experienceYears = if (it.role == "LAWYER") experience.toIntOrNull() else it.experienceYears,
                            college = if (it.role == "STUDENT") college else it.college
                        )
                        authViewModel.updateProfile(updated)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Changes")
            }
        }
    }
}
