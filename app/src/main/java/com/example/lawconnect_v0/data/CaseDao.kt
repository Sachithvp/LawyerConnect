package com.example.lawconnect_v0.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun createCase(caseEntity: CaseEntity)

    @Query("SELECT * FROM cases WHERE category = :expertiseCategory AND status = 'OPEN' AND (isPublic = 1 OR targetLawyerId = :lawyerId)")
    fun getCasesForLawyer(expertiseCategory: String, lawyerId: Int): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE studentEligible = 1 AND status = 'OPEN' AND (isPublic = 1 OR targetLawyerId = :studentId)")
    fun getCasesForStudent(studentId: Int): Flow<List<CaseEntity>>

    @Query("SELECT COUNT(*) FROM cases WHERE title = :title")
    suspend fun checkDuplicateTitle(title: String): Int

    @Query("UPDATE cases SET status = :status WHERE id = :caseId")
    suspend fun updateCaseStatus(caseId: Int, status: String)

    @Query("UPDATE cases SET status = 'FINALIZED', finalizedWithId = :applicantId WHERE id = :caseId")
    suspend fun finalizeCase(caseId: Int, applicantId: Int)

    @Query("SELECT * FROM cases WHERE id = :caseId")
    suspend fun getCaseById(caseId: Int): CaseEntity?

    @Query("SELECT * FROM cases WHERE id = :caseId")
    fun getCaseByIdFlow(caseId: Int): Flow<CaseEntity?>

    @Query("SELECT * FROM cases WHERE clientId = :clientId")
    fun getCasesByClientId(clientId: Int): Flow<List<CaseEntity>>
    
    @Query("SELECT EXISTS(SELECT 1 FROM cases WHERE id = :caseId AND status = 'FINALIZED')")
    suspend fun isCaseFinalized(caseId: Int): Boolean

    @Query("UPDATE cases SET status = :outcome WHERE id = :caseId")
    suspend fun closeCase(caseId: Int, outcome: String)
}
