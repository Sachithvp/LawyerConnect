package com.example.lawconnect_v0.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [UserEntity::class, CaseEntity::class, LeadEntity::class], version = 11, exportSchema = false)
abstract class LegalDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun caseDao(): CaseDao
    abstract fun leadDao(): LeadDao

    companion object {
        @Volatile
        private var INSTANCE: LegalDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): LegalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LegalDatabase::class.java,
                    "legal_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        seedData()
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        seedData()
                    }

                    private fun seedData() {
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                val userDao = database.userDao()
                                val caseDao = database.caseDao()
                                val leadDao = database.leadDao()
                                
                                val admin = userDao.getUserByEmail("admin@legal.com")
                                if (admin == null) {
                                    // --- USERS ---
                                    // Admin account
                                    userDao.insertUser(UserEntity(fullName = "Admin User", email = "admin@legal.com", password = "password", role = "ADMIN", isVerified = true, phone = "1234567890"))
                                    
                                    // 3 Client accounts
                                    userDao.insertUser(UserEntity(fullName = "John Doe", email = "client1@legal.com", password = "password", role = "CLIENT", isVerified = true, phone = "1111111111", address = "123 Main St"))
                                    userDao.insertUser(UserEntity(fullName = "Jane Smith", email = "client2@legal.com", password = "password", role = "CLIENT", isVerified = true, phone = "2222222222", address = "456 Oak Ave"))
                                    userDao.insertUser(UserEntity(fullName = "Robert Brown", email = "client3@legal.com", password = "password", role = "CLIENT", isVerified = true, phone = "3333333333", address = "789 Pine Rd"))
                                    
                                    // 3 Verified Lawyer accounts
                                    userDao.insertUser(UserEntity(fullName = "Adv. Mike Ross", email = "lawyer1@legal.com", password = "password", role = "LAWYER", isVerified = true, phone = "4444444444", expertise = "Criminal", barId = "BAR001", experienceYears = 5, bio = "Specialist in criminal defense and civil rights."))
                                    userDao.insertUser(UserEntity(fullName = "Adv. Harvey Specter", email = "lawyer2@legal.com", password = "password", role = "LAWYER", isVerified = true, phone = "5555555555", expertise = "Corporate", barId = "BAR002", experienceYears = 12, bio = "Top corporate litigator with a focus on mergers and acquisitions."))
                                    userDao.insertUser(UserEntity(fullName = "Adv. Jessica Pearson", email = "lawyer3@legal.com", password = "password", role = "LAWYER", isVerified = true, phone = "6666666666", expertise = "Family", barId = "BAR003", experienceYears = 15, bio = "Expert in family law and mediation."))
                                    
                                    // 2 Verified Law Student accounts
                                    userDao.insertUser(UserEntity(fullName = "Rachel Zane", email = "student1@legal.com", password = "password", role = "STUDENT", isVerified = true, phone = "7777777777", college = "Harvard Law", studentId = "S123", yearOfStudy = 3))
                                    userDao.insertUser(UserEntity(fullName = "Donna Paulsen", email = "student2@legal.com", password = "password", role = "STUDENT", isVerified = true, phone = "8888888888", college = "Columbia Law", studentId = "S456", yearOfStudy = 2))

                                    // --- CASES ---
                                    // Get IDs from generated users (Note: these IDs might shift if not starting fresh, but okay for seeding)
                                    val client1 = userDao.getUserByEmail("client1@legal.com")
                                    val client2 = userDao.getUserByEmail("client2@legal.com")
                                    
                                    if (client1 != null && client2 != null) {
                                        caseDao.createCase(CaseEntity(clientId = client1.id, title = "Traffic Violation Dispute", description = "Received a speeding ticket in a construction zone. Looking for legal advice to contest it.", category = "Criminal", budget = 500.0, studentEligible = true))
                                        caseDao.createCase(CaseEntity(clientId = client1.id, title = "Lease Agreement Review", description = "Need a lawyer to review a commercial lease agreement for my new startup.", category = "Corporate", budget = 1200.0, studentEligible = false))
                                        caseDao.createCase(CaseEntity(clientId = client2.id, title = "Divorce Settlement", description = "Seeking legal representation for an amicable divorce and child custody arrangement.", category = "Family", budget = 3500.0, studentEligible = false))
                                        caseDao.createCase(CaseEntity(clientId = client2.id, title = "Property Dispute", description = "Boundary dispute with a neighbor regarding a shared fence and driveway.", category = "Property", budget = 2000.0, studentEligible = true))
                                    }

                                    // --- LEADS ---
                                    val lawyer1 = userDao.getUserByEmail("lawyer1@legal.com")
                                    val student1 = userDao.getUserByEmail("student1@legal.com")
                                    val trafficCase = caseDao.getCaseById(1) // Assuming sequential IDs for seed
                                    
                                    if (lawyer1 != null && student1 != null && trafficCase != null) {
                                        leadDao.applyForCase(LeadEntity(caseId = trafficCase.id, applicantId = lawyer1.id, status = "PENDING"))
                                        leadDao.applyForCase(LeadEntity(caseId = trafficCase.id, applicantId = student1.id, status = "REVEALED", clientConfirmed = false))
                                    }
                                }
                            }
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
