package com.example.lawconnect_v0

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lawconnect_v0.data.CaseEntity
import com.example.lawconnect_v0.data.LeadEntity
import com.example.lawconnect_v0.data.LegalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CaseViewModel(private val repository: LegalRepository) : ViewModel() {

    private val _postStatus = MutableStateFlow<PostResult>(PostResult.Idle)
    val postStatus: StateFlow<PostResult> = _postStatus

    private val _requestStatus = MutableStateFlow<RequestResult>(RequestResult.Idle)
    val requestStatus: StateFlow<RequestResult> = _requestStatus

    fun postCase(case: CaseEntity) {
        _postStatus.value = PostResult.Loading
        viewModelScope.launch {
            val success = repository.createCase(case)
            if (success) {
                _postStatus.value = PostResult.Success
            } else {
                _postStatus.value = PostResult.Error("A case with this title already exists.")
            }
        }
    }

    fun getAvailableCases(expertise: String, isStudent: Boolean, userId: Int): Flow<List<CaseEntity>> {
        return repository.getAvailableCases(expertise, isStudent, userId)
    }

    fun getCasesByClientId(clientId: Int): Flow<List<CaseEntity>> {
        return repository.getCasesByClientId(clientId)
    }

    suspend fun getCaseById(caseId: Int): CaseEntity? {
        return repository.getCaseById(caseId)
    }

    fun getCaseByIdFlow(caseId: Int): Flow<CaseEntity?> {
        return repository.getCaseByIdFlow(caseId)
    }

    fun getLeadsForCase(caseId: Int): Flow<List<LeadEntity>> {
        return repository.getLeadsForCase(caseId)
    }

    fun getLeadsByApplicantId(userId: Int): Flow<List<LeadEntity>> {
        return repository.getLeadsByApplicantId(userId)
    }

    fun getLeadsByReceiverId(userId: Int): Flow<List<LeadEntity>> {
        return repository.getLeadsByReceiverId(userId)
    }

    fun getIncomingRequests(userId: Int): Flow<List<LeadEntity>> {
        return repository.getIncomingRequests(userId)
    }

    suspend fun getLeadForUserAndCase(userId: Int, caseId: Int): LeadEntity? {
        return repository.getLeadForUserAndCase(userId, caseId)
    }

    suspend fun getDirectLead(applicantId: Int, receiverId: Int): LeadEntity? {
        return repository.getDirectLead(applicantId, receiverId)
    }

    fun applyForCase(caseId: Int, applicantId: Int) {
        viewModelScope.launch {
            if (repository.hasAlreadyApplied(caseId, applicantId)) {
                _requestStatus.value = RequestResult.Error("Request already exists.")
                return@launch
            }
            val lead = LeadEntity(caseId = caseId, applicantId = applicantId, initiatedByClient = false)
            repository.applyForCase(lead)
            _requestStatus.value = RequestResult.Success
        }
    }

    fun requestLawyerService(clientId: Int, lawyerId: Int, caseId: Int = 0, offeredBudget: Double? = null) {
        viewModelScope.launch {
            if (caseId != 0 && repository.hasAlreadyApplied(caseId, lawyerId)) {
                _requestStatus.value = RequestResult.Error("Request already exists.")
                return@launch
            }
            if (caseId == 0 && repository.hasAlreadyRequestedDirectly(lawyerId, clientId)) {
                _requestStatus.value = RequestResult.Error("Request already exists.")
                return@launch
            }
            
            val lead = LeadEntity(
                applicantId = lawyerId, 
                receiverId = clientId, 
                caseId = caseId, 
                offeredBudget = offeredBudget,
                status = "PENDING",
                initiatedByClient = true,
                clientConfirmed = true // Client already confirmed by sending the invite
            )
            repository.applyForCase(lead)
            _requestStatus.value = RequestResult.Success
        }
    }

    fun updateLeadStatus(leadId: Int, status: String, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.updateLeadStatus(leadId, status)
            onComplete?.invoke()
        }
    }

    fun confirmLead(leadId: Int, isClient: Boolean, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.confirmLead(leadId, isClient)
            onComplete?.invoke()
        }
    }

    fun closeCase(caseId: Int, outcome: String, onComplete: (() -> Unit)? = null) {
        viewModelScope.launch {
            val case = repository.getCaseById(caseId) ?: return@launch
            val professionalId = case.finalizedWithId ?: return@launch
            
            repository.updateCaseStatus(caseId, outcome)
            if (outcome == "WON") {
                repository.incrementWins(professionalId)
            } else if (outcome == "LOST") {
                repository.incrementLosses(professionalId)
            }
            onComplete?.invoke()
        }
    }

    fun resetPostStatus() {
        _postStatus.value = PostResult.Idle
    }

    fun resetRequestStatus() {
        _requestStatus.value = RequestResult.Idle
    }

    sealed class PostResult {
        object Idle : PostResult()
        object Loading : PostResult()
        object Success : PostResult()
        data class Error(val message: String) : PostResult()
    }

    sealed class RequestResult {
        object Idle : RequestResult()
        object Success : RequestResult()
        data class Error(val message: String) : RequestResult()
    }
}
