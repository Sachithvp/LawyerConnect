package com.example.lawconnect_v0.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val password: String,
    val phone: String,
    val role: String, // CLIENT, LAWYER, STUDENT, ADMIN
    val isVerified: Boolean = false,
    val isRejected: Boolean = false,
    
    // Lawyer specific
    val barId: String? = null,
    val experienceYears: Int? = null,
    val expertise: String? = null,
    
    // Student specific
    val college: String? = null,
    val studentId: String? = null,
    val yearOfStudy: Int? = null,
    
    // Client specific
    val address: String? = null,
    
    val casesWon: Int = 0,
    val casesLost: Int = 0,
    
    val bio: String? = null,
    val fullName: String? = null
)
