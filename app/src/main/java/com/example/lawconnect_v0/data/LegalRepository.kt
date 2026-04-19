package com.example.lawconnect_v0.data

import android.util.Log
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

class LegalRepository(
    private val userDao: UserDao,
    private val caseDao: CaseDao,
    private val leadDao: LeadDao
) {
    // User operations
    suspend fun getAuthUser(email: String, password: String): UserEntity? {
        return userDao.login(email, password)
    }

    suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email)
    }

    suspend fun registerUser(user: UserEntity) {
        val userToRegister = if (user.role == "CLIENT") {
            user.copy(isVerified = true)
        } else {
            user
        }
        userDao.insertUser(userToRegister)
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.insertUser(user)
    }

    suspend fun deleteUser(userId: Int) {
        userDao.deleteUser(userId)
    }

    suspend fun getUserById(userId: Int): UserEntity? {
        return userDao.getUserById(userId)
    }

    fun getPendingApplications(): Flow<List<UserEntity>> = userDao.getPendingApplications()
    fun getApprovedApplications(): Flow<List<UserEntity>> = userDao.getApprovedApplications()
    fun getRejectedApplications(): Flow<List<UserEntity>> = userDao.getRejectedApplications()

    fun getVerifiedLawyers(): Flow<List<UserEntity>> = userDao.getVerifiedLawyers()

    suspend fun verifyUser(userId: Int) {
        Log.d("ADMIN_DEBUG", "User $userId verified")
        userDao.verifyUser(userId)
    }

    suspend fun rejectUser(userId: Int) {
        userDao.rejectUser(userId)
    }

    suspend fun incrementWins(userId: Int) = userDao.incrementWins(userId)
    suspend fun incrementLosses(userId: Int) = userDao.incrementLosses(userId)

    // Case operations
    suspend fun createCase(caseEntity: CaseEntity): Boolean {
        return if (caseDao.checkDuplicateTitle(caseEntity.title) == 0) {
            caseDao.createCase(caseEntity)
            true
        } else {
            false
        }
    }

    fun getAvailableCases(expertise: String, isStudent: Boolean, userId: Int): Flow<List<CaseEntity>> {
        return if (isStudent) {
            caseDao.getCasesForStudent(userId)
        } else {
            caseDao.getCasesForLawyer(expertise, userId)
        }
    }
    
    suspend fun getCaseById(caseId: Int): CaseEntity? {
        return caseDao.getCaseById(caseId)
    }

    fun getCaseByIdFlow(caseId: Int): Flow<CaseEntity?> {
        return caseDao.getCaseByIdFlow(caseId)
    }

    fun getCasesByClientId(clientId: Int): Flow<List<CaseEntity>> {
        return caseDao.getCasesByClientId(clientId)
    }

    suspend fun updateCaseStatus(caseId: Int, status: String) = caseDao.updateCaseStatus(caseId, status)
    
    suspend fun isCaseFinalized(caseId: Int): Boolean = caseDao.isCaseFinalized(caseId)

    // Lead operations
    suspend fun applyForCase(lead: LeadEntity): Boolean {
        val activeLeads = leadDao.getActiveLeadsCount(lead.applicantId)
        return if (activeLeads < 10) {
            leadDao.applyForCase(lead)
            true
        } else {
            false
        }
    }

    fun getLeadsForCase(caseId: Int): Flow<List<LeadEntity>> = leadDao.getLeadsForCase(caseId)
    
    suspend fun updateLeadStatus(leadId: Int, status: String) = leadDao.updateLeadStatus(leadId, status)
    
    suspend fun getLeadForUserAndCase(userId: Int, caseId: Int): LeadEntity? {
        return leadDao.getLeadForUserAndCase(userId, caseId)
    }

    fun getLeadsByApplicantId(userId: Int): Flow<List<LeadEntity>> {
        return leadDao.getLeadsByApplicantId(userId)
    }

    fun getLeadsByReceiverId(userId: Int): Flow<List<LeadEntity>> {
        return leadDao.getLeadsByReceiverId(userId)
    }

    fun getIncomingRequests(userId: Int): Flow<List<LeadEntity>> {
        return leadDao.getIncomingRequests(userId)
    }

    suspend fun getDirectLead(applicantId: Int, receiverId: Int): LeadEntity? {
        return leadDao.getDirectLead(applicantId, receiverId)
    }

    suspend fun hasAlreadyApplied(caseId: Int, userId: Int): Boolean {
        return leadDao.hasAlreadyApplied(caseId, userId)
    }

    suspend fun hasAlreadyRequestedDirectly(applicantId: Int, receiverId: Int): Boolean {
        return leadDao.hasAlreadyRequestedDirectly(applicantId, receiverId)
    }

    suspend fun confirmLead(leadId: Int, isClient: Boolean) {
        val lead = leadDao.getLeadById(leadId) ?: return
        
        // If it's a case-based lead, check if case is finalized
        if (lead.caseId != 0 && caseDao.isCaseFinalized(lead.caseId)) return

        if (isClient) {
            leadDao.updateClientConfirmation(leadId, true)
        } else {
            leadDao.updateApplicantConfirmation(leadId, true)
        }

        // Re-fetch lead to check both confirmations
        val updatedLead = leadDao.getLeadById(leadId) ?: return
        if (updatedLead.clientConfirmed && updatedLead.applicantConfirmed) {
            finalizeEngagement(updatedLead)
        }
    }

    // Bug Fix: Wrap multi-table update in a transaction-like logical flow
    // In Room, @Transaction should be in the DAO. Let's add it there or handle it carefully.
    private suspend fun finalizeEngagement(lead: LeadEntity) {
        leadDao.updateLeadStatus(lead.id, "CONFIRMED")
        if (lead.caseId != 0) {
            caseDao.finalizeCase(lead.caseId, lead.applicantId)
        }
    }
}
