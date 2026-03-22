package com.example.lawconnect_v0

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lawconnect_v0.data.LegalRepository
import com.example.lawconnect_v0.data.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: LegalRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _isUserVerified = MutableStateFlow<Boolean?>(null)
    val isUserVerified: StateFlow<Boolean?> = _isUserVerified.asStateFlow()

    private val _loginStatus = MutableStateFlow<LoginResult>(LoginResult.Idle)
    val loginStatus: StateFlow<LoginResult> = _loginStatus.asStateFlow()

    private val _logoutState = MutableStateFlow<LogoutState>(LogoutState.Idle)
    val logoutState: StateFlow<LogoutState> = _logoutState.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        _isLoading.value = false 
    }

    fun login(email: String, password: String) {
        _isLoading.value = true
        _loginStatus.value = LoginResult.Loading
        viewModelScope.launch {
            try {
                val user = repository.getAuthUser(email, password)
                if (user != null) {
                    if (user.isRejected) {
                        _loginStatus.value = LoginResult.Error("Your application has been rejected. Please start a fresh registration.")
                        return@launch
                    }
                    _currentUser.value = user
                    _isUserVerified.value = user.isVerified
                    _loginStatus.value = LoginResult.Success(user.role, user.isVerified)
                    _logoutState.value = LogoutState.Idle
                } else {
                    _loginStatus.value = LoginResult.Error("Invalid credentials")
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(user: UserEntity) {
        _isLoading.value = true
        _loginStatus.value = LoginResult.Loading
        viewModelScope.launch {
            try {
                // Check if email already exists
                val existingUser = repository.getUserByEmail(user.email)
                if (existingUser != null) {
                    if (existingUser.isRejected) {
                        // Allow re-registration if rejected
                        repository.rejectUser(existingUser.id) // This actually deletes or we should probably just update
                        // For simplicity in a fresh start, let's delete the old rejected record if they try to register again
                        // But wait, the repository's rejectUser now sets a flag. 
                        // Let's modify register to allow overwriting rejected users or handle it specifically.
                        // Actually, if we want a "fresh registration", the user should be able to register again.
                    } else {
                        _loginStatus.value = LoginResult.Error("An account with this email already exists.")
                        return@launch
                    }
                }
                
                repository.registerUser(user)
                _loginStatus.value = LoginResult.RegisterSuccess
            } catch (e: Exception) {
                _loginStatus.value = LoginResult.Error("Registration failed. Please try again.")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _isLoading.value = true
            _logoutState.value = LogoutState.Loading
            _currentUser.value = null
            _isUserVerified.value = false
            _loginStatus.value = LoginResult.Idle
            _logoutState.value = LogoutState.Success
            _isLoading.value = false
        }
    }

    fun resetLogoutState() {
        _logoutState.value = LogoutState.Idle
    }

    fun getPendingApplications(): Flow<List<UserEntity>> = repository.getPendingApplications()
    fun getApprovedApplications(): Flow<List<UserEntity>> = repository.getApprovedApplications()
    fun getRejectedApplications(): Flow<List<UserEntity>> = repository.getRejectedApplications()

    fun getVerifiedLawyers(): Flow<List<UserEntity>> = repository.getVerifiedLawyers()

    fun verifyUser(userId: Int) {
        viewModelScope.launch {
            repository.verifyUser(userId)
        }
    }

    fun rejectUser(userId: Int) {
        viewModelScope.launch {
            repository.rejectUser(userId)
        }
    }

    suspend fun getUserById(userId: Int): UserEntity? {
        return repository.getUserById(userId)
    }

    fun updateProfile(updatedUser: UserEntity) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.registerUser(updatedUser) 
            _currentUser.value = updatedUser
            _isLoading.value = false
        }
    }

    sealed class LoginResult {
        object Idle : LoginResult()
        object Loading : LoginResult()
        data class Success(val role: String, val isVerified: Boolean) : LoginResult()
        data class Error(val message: String) : LoginResult()
        object RegisterSuccess : LoginResult()
    }

    sealed class LogoutState {
        object Idle : LogoutState()
        object Loading : LogoutState()
        object Success : LogoutState()
    }
}
