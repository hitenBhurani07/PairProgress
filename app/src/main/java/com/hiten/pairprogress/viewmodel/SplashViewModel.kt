package com.hiten.pairprogress.viewmodel

import androidx.lifecycle.ViewModel
import com.hiten.pairprogress.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    fun isLoggedIn(): Boolean = authRepository.currentUserId != null
}
