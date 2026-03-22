package com.example.lawconnect_v0.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "leads")
data class LeadEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val caseId: Int = 0, // 0 if direct request to a person
    val applicantId: Int, // The professional (Lawyer/Student) being applied or requested
    val receiverId: Int = 0, // The client (if caseId is 0 or it's a private invite)
    val status: String = "PENDING", // PENDING, REVEALED, CONFIRMED
    val clientConfirmed: Boolean = false,
    val applicantConfirmed: Boolean = false,
    val offeredBudget: Double? = null,
    val initiatedByClient: Boolean = false
)
