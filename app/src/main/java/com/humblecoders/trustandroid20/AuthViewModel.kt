package com.humblecoders.trustandroid20

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel(){
    private val userRepository: UserRepository

    init {
        userRepository = UserRepository(
            FirebaseAuth.getInstance(),
            Injection.instance()
        )
    }

    private val _authResult = MutableLiveData<Result<Boolean>>()
    val authResult: LiveData<Result<Boolean>> get() = _authResult

    private val _authResult2 = MutableLiveData<Result<Boolean>>()
    val authResult2: LiveData<Result<Boolean>> get() = _authResult2

    fun login(email: String, password: String) {
        viewModelScope.launch {
            val result = userRepository.login(email, password)
            if (result is Result.Success) {
                _authResult2.value = Result.Success(true)
            } else {
                _authResult2.value = Result.Error(Exception("Login failed"))
            }
        }
    }

    fun signUp(email: String, password: String, name: String, mobile: String) {
        viewModelScope.launch {
            val result = userRepository.signUp(email, password, name, mobile)
            _authResult.value = result

            if (result is Result.Success) {
                _authResult.value = Result.Success(true)
            } else {
                val errorMessage = (result as? Result.Error)?.exception?.message
                if (errorMessage == "Email already exists") {
                    _authResult.value = Result.Error(Exception("Email already exists"))
                } else {
                    _authResult.value = Result.Error(Exception("Signup failed"))
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                FirebaseAuth.getInstance().signOut()
                // Clear any cached data if needed
                val prefs = MainActivity.getSharedPreferences()
                prefs?.edit()?.apply {
                    putBoolean("is_logged_in", false)
                    remove("username")
                    apply()
                }
            } catch (e: Exception) {
                // Handle logout error if needed
            }
        }
    }
}