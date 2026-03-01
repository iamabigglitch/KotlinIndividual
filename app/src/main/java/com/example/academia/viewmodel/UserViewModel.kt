package com.example.academia.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.academia.model.UserModel
import com.example.academia.repository.UserRepo
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UserViewModel(private val repo: UserRepo) : ViewModel() {

    private val _user = MutableStateFlow<UserModel?>(null)
    val user: StateFlow<UserModel?> get() = _user

    private val _allUsers = MutableStateFlow<List<UserModel>>(emptyList())
    val allUsers: StateFlow<List<UserModel>> get() = _allUsers

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> get() = _loading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> get() = _errorMessage

    fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        _loading.value = true
        repo.login(email, password) { success, msg ->
            _loading.value = false
            callback(success, msg)
        }
    }

    fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit) {
        _loading.value = true
        repo.register(email, password) { success, msg, uid ->
            _loading.value = false
            callback(success, msg, uid)
        }
    }

    fun addUserToDatabase(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {
        repo.addUserToDatabase(userId, model, callback)
    }

    fun updateProfile(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {
        _loading.value = true
        repo.updateProfile(userId, model) { success, msg ->
            _loading.value = false
            callback(success, msg)
        }
    }

    fun deleteAccount(userId: String, callback: (Boolean, String) -> Unit) {
        repo.deleteAccount(userId, callback)
    }

    fun getUserById(userId: String) {
        _loading.value = true
        repo.getUserById(userId) { success, msg, data ->
            _loading.value = false
            _user.value = if (success) data else null
            if (!success) _errorMessage.value = msg
        }
    }

    fun getAllUsers() {
        _loading.value = true
        repo.getAllUser { success, msg, data ->
            _loading.value = false
            _allUsers.value = if (success) data ?: emptyList() else emptyList()
            if (!success) _errorMessage.value = msg
        }
    }

    fun getCurrentUser(): FirebaseUser? = repo.getCurrentUser()

    fun logOut(callback: (Boolean, String) -> Unit) {
        repo.logOut { success, msg ->
            if (success) _user.value = null
            callback(success, msg)
        }
    }

    fun forgotPassword(email: String, callback: (Boolean, String) -> Unit) {
        repo.Forgetpassword(email, callback)
    }
}

class UserViewModelFactory(private val repo: UserRepo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UserViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}