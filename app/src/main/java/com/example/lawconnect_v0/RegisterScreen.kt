package com.example.lawconnect_v0

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.lawconnect_v0.data.UserEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController, authViewModel: AuthViewModel) {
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
                    )
                }
            }
        }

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
    }
}
