package com.example.lawconnect_v0

<<<<<<< HEAD
import androidx.compose.foundation.background
=======
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
<<<<<<< HEAD
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
=======
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lawconnect_v0.data.UserEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController, authViewModel: AuthViewModel) {
<<<<<<< HEAD
    var fullName by remember { mutableStateOf("") }
=======
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("CLIENT") }
    
    // Lawyer specific
    var barId by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var expertise by remember { mutableStateOf("") }
    
    // Student specific
    var college by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var yearOfStudy by remember { mutableStateOf("") }
    
    // Client specific
    var address by remember { mutableStateOf("") }

    val roles = listOf("CLIENT", "LAWYER", "STUDENT")
    var expanded by remember { mutableStateOf(false) }

    val loginStatus by authViewModel.loginStatus.collectAsState()

    LaunchedEffect(loginStatus) {
        if (loginStatus is AuthViewModel.LoginResult.RegisterSuccess) {
            navController.navigate(Screen.Login.route) {
                popUpTo(Screen.Register.route) { inclusive = true }
            }
        }
    }

<<<<<<< HEAD
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Join LawConnect",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Create an account to access legal services",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Select Your Role",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Modern Segmented Selector Style for Roles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    roles.forEach { role ->
                        val isSelected = selectedRole == role
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedRole = role },
                            label = { Text(role.lowercase().replaceFirstChar { it.uppercase() }) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dynamic Fields
                when (selectedRole) {
                    "LAWYER" -> {
                        OutlinedTextField(value = barId, onValueChange = { barId = it }, label = { Text("Bar ID Number") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Experience (Years)") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = expertise, onValueChange = { expertise = it }, label = { Text("Expertise (e.g. Criminal, Corporate)") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium)
                    }
                    "STUDENT" -> {
                        OutlinedTextField(value = college, onValueChange = { college = it }, label = { Text("University / College") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = studentId, onValueChange = { studentId = it }, label = { Text("Student Registration ID") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(value = yearOfStudy, onValueChange = { yearOfStudy = it }, label = { Text("Year of Study") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium)
                    }
                    "CLIENT" -> {
                        OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Mailing Address") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, minLines = 2)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                
                Button(
                    onClick = {
                        val newUser = UserEntity(
                            fullName = fullName,
                            email = email,
                            password = password,
                            phone = phone,
                            role = selectedRole,
                            isVerified = false,
                            barId = if (selectedRole == "LAWYER") barId else null,
                            experienceYears = if (selectedRole == "LAWYER") experience.toIntOrNull() else null,
                            expertise = if (selectedRole == "LAWYER") expertise else null,
                            college = if (selectedRole == "STUDENT") college else null,
                            studentId = if (selectedRole == "STUDENT") studentId else null,
                            yearOfStudy = if (selectedRole == "STUDENT") yearOfStudy.toIntOrNull() else null,
                            address = if (selectedRole == "CLIENT") address else null
                        )
                        authViewModel.register(newUser)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Register Now", style = MaterialTheme.typography.titleMedium)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                TextButton(onClick = { navController.navigate(Screen.Login.route) }) {
                    Text("Already have an account? Login", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
                
                if (loginStatus is AuthViewModel.LoginResult.Error) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = (loginStatus as AuthViewModel.LoginResult.Error).message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
=======
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Create Account", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(24.dp))
        
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))

        // Role Selection
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedRole,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Role") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                roles.forEach { role ->
                    DropdownMenuItem(
                        text = { Text(role) },
                        onClick = {
                            selectedRole = role
                            expanded = false
                        }
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
                    )
                }
            }
        }
<<<<<<< HEAD
=======

        Spacer(modifier = Modifier.height(16.dp))

        // Dynamic Fields
        when (selectedRole) {
            "LAWYER" -> {
                OutlinedTextField(value = barId, onValueChange = { barId = it }, label = { Text("Bar ID") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Experience (Years)") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = expertise, onValueChange = { expertise = it }, label = { Text("Expertise") }, modifier = Modifier.fillMaxWidth())
            }
            "STUDENT" -> {
                OutlinedTextField(value = college, onValueChange = { college = it }, label = { Text("University/College") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = studentId, onValueChange = { studentId = it }, label = { Text("Student ID") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = yearOfStudy, onValueChange = { yearOfStudy = it }, label = { Text("Year of Study") }, modifier = Modifier.fillMaxWidth())
            }
            "CLIENT" -> {
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = {
                val newUser = UserEntity(
                    email = email,
                    password = password,
                    phone = phone,
                    role = selectedRole,
                    isVerified = false,
                    barId = if (selectedRole == "LAWYER") barId else null,
                    experienceYears = if (selectedRole == "LAWYER") experience.toIntOrNull() else null,
                    expertise = if (selectedRole == "LAWYER") expertise else null,
                    college = if (selectedRole == "STUDENT") college else null,
                    studentId = if (selectedRole == "STUDENT") studentId else null,
                    yearOfStudy = if (selectedRole == "STUDENT") yearOfStudy.toIntOrNull() else null,
                    address = if (selectedRole == "CLIENT") address else null
                )
                authViewModel.register(newUser)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Register")
        }
        TextButton(onClick = { navController.navigate(Screen.Login.route) }) {
            Text("Already have an account? Login")
        }
>>>>>>> 239e73f3670bc5e79f96b8aa5d6c506603602840
    }
}
