package com.example.lawconnect_v0.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cases",
    indices = [Index(value = ["title"], unique = true)]
)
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

data class CaseWithLeadCount(
    val id: Int,
    val clientId: Int,
    val title: String,
    val description: String,
    val category: String,
    val budget: Double,
    val studentEligible: Boolean,
    val status: String,
    val finalizedWithId: Int?,
    val isPublic: Boolean,
    val targetLawyerId: Int?,
    val leadCount: Int
) {
    fun toEntity() = CaseEntity(id, clientId, title, description, category, budget, studentEligible, status, finalizedWithId, isPublic, targetLawyerId)
}
