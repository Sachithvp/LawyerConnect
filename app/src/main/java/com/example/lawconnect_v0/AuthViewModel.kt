package com.example.lawconnect_v0

import android.util.Log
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
        // Initial state is loading, but since we don't have persistent sessions in this simple VM yet, 
        // we set it to false after a brief check (or could keep it true until login).
        // If there was a session manager, we'd check it here.
        _isLoading.value = false 
    }

    fun login(email: String, password: String) {
        _isLoading.value = true
        _loginStatus.value = LoginResult.Loading
        viewModelScope.launch {
            try {
                val user = repository.getAuthUser(email, password)
                if (user != null) {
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
                repository.registerUser(user)
                _loginStatus.value = LoginResult.RegisterSuccess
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

    fun getUnverifiedUsers(): Flow<List<UserEntity>> = repository.getUnverifiedUsers()

    fun getVerifiedLawyers(): Flow<List<UserEntity>> = repository.getVerifiedLawyers()

    fun verifyUser(userId: Int) {
        viewModelScope.launch {
            repository.verifyUser(userId)
        }
    }

    suspend fun getUserById(userId: Int): UserEntity? {
        return repository.getUserById(userId)
    }

    fun updateProfile(updatedUser: UserEntity) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.registerUser(updatedUser) // Using insert with REPLACE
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
