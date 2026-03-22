package com.example.lawconnect_v0.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(email: String, password: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE isVerified = 0 AND isRejected = 0 AND role != 'ADMIN' AND role != 'CLIENT'")
    fun getPendingApplications(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE isVerified = 1 AND role != 'ADMIN' AND role != 'CLIENT'")
    fun getApprovedApplications(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE isRejected = 1 AND role != 'ADMIN' AND role != 'CLIENT'")
    fun getRejectedApplications(): Flow<List<UserEntity>>

    @Query("UPDATE users SET isVerified = 1, isRejected = 0 WHERE id = :userId")
    suspend fun verifyUser(userId: Int)

    @Query("UPDATE users SET isRejected = 1, isVerified = 0 WHERE id = :userId")
    suspend fun rejectUser(userId: Int)

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: Int): UserEntity?

    @Query("SELECT * FROM users WHERE (role = 'LAWYER' OR role = 'STUDENT') AND isVerified = 1")
    fun getVerifiedLawyers(): Flow<List<UserEntity>>

    @Query("UPDATE users SET casesWon = casesWon + 1 WHERE id = :userId")
    suspend fun incrementWins(userId: Int)

    @Query("UPDATE users SET casesLost = casesLost + 1 WHERE id = :userId")
    suspend fun incrementLosses(userId: Int)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteUser(userId: Int)
}
