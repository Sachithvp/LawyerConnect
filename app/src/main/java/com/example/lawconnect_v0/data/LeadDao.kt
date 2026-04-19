package com.example.lawconnect_v0.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface LeadDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun applyForCase(lead: LeadEntity): Long

    @Query("UPDATE leads SET status = :status WHERE id = :leadId")
    suspend fun updateLeadStatus(leadId: Int, status: String)

    @Query("SELECT COUNT(*) FROM leads WHERE applicantId = :applicantId AND status = 'PENDING'")
    suspend fun getActiveLeadsCount(applicantId: Int): Int

    @Query("SELECT leads.* FROM leads JOIN users ON leads.applicantId = users.id WHERE leads.caseId = :caseId AND leads.caseId != 0 AND users.role != 'CLIENT'")
    fun getLeadsForCase(caseId: Int): Flow<List<LeadEntity>>

    @Query("SELECT * FROM leads WHERE applicantId = :userId AND (receiverId = 0 OR status != 'PENDING')")
    fun getLeadsByApplicantId(userId: Int): Flow<List<LeadEntity>>

    @Query("SELECT * FROM leads WHERE receiverId = :userId")
    fun getLeadsByReceiverId(userId: Int): Flow<List<LeadEntity>>

    @Query("SELECT * FROM leads WHERE applicantId = :userId AND receiverId != 0 AND status = 'PENDING'")
    fun getIncomingRequests(userId: Int): Flow<List<LeadEntity>>

    @Query("SELECT * FROM leads WHERE applicantId = :userId AND caseId = :caseId LIMIT 1")
    suspend fun getLeadForUserAndCase(userId: Int, caseId: Int): LeadEntity?

    @Query("SELECT * FROM leads WHERE applicantId = :applicantId AND receiverId = :receiverId AND caseId = 0 LIMIT 1")
    suspend fun getDirectLead(applicantId: Int, receiverId: Int): LeadEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM leads WHERE caseId = :caseId AND applicantId = :userId)")
    suspend fun hasAlreadyApplied(caseId: Int, userId: Int): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM leads WHERE caseId = 0 AND applicantId = :applicantId AND receiverId = :receiverId)")
    suspend fun hasAlreadyRequestedDirectly(applicantId: Int, receiverId: Int): Boolean

    @Query("UPDATE leads SET clientConfirmed = :confirmed WHERE id = :leadId")
    suspend fun updateClientConfirmation(leadId: Int, confirmed: Boolean)

    @Query("UPDATE leads SET applicantConfirmed = :confirmed WHERE id = :leadId")
    suspend fun updateApplicantConfirmation(leadId: Int, confirmed: Boolean)

    @Query("SELECT * FROM leads WHERE id = :leadId")
    suspend fun getLeadById(leadId: Int): LeadEntity?
}
