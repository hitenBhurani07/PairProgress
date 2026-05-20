package com.hiten.pairprogress.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hiten.pairprogress.data.repository.AuthRepository
import com.hiten.pairprogress.ui.screens.auth.AuthState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AuthViewModel @Inject constructor(
	private val authRepository: AuthRepository
) : ViewModel() {

	// Holds the current state (Loading, Success, Error)
	private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
	val authState: StateFlow<AuthState> = _authState.asStateFlow()

	fun signUp(email: String, password: String) {
		if (email.isBlank() || password.isBlank()) {
			_authState.value = AuthState.Error("Email and password cannot be empty")
			return
		}

		_authState.value = AuthState.Loading

		viewModelScope.launch {
			authRepository.signUp(email, password)
				.onSuccess {
					_authState.value = AuthState.Success
				}
				.onFailure { error ->
					_authState.value = AuthState.Error(error.message ?: "Sign up failed")
				}
		}
	}

	fun logIn(email: String, password: String) {
		if (email.isBlank() || password.isBlank()) {
			_authState.value = AuthState.Error("Email and password cannot be empty")
			return
		}

		_authState.value = AuthState.Loading

		viewModelScope.launch {
			authRepository.logIn(email, password)
				.onSuccess {
					_authState.value = AuthState.Success
				}
				.onFailure { error ->
					_authState.value = AuthState.Error(error.message ?: "Login failed")
				}
		}
	}
}
