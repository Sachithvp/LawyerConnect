package com.example.lawconnect_v0.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cases")
data class CaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientId: Int,
    val title: String,
    val description: String,
    val category: String,
    val budget: Double,
    val studentEligible: Boolean = false,
    val status: String = "OPEN", // OPEN, FINALIZED, CLOSED
    val finalizedWithId: Int? = null,
    val isPublic: Boolean = true,
    val targetLawyerId: Int? = null
)
