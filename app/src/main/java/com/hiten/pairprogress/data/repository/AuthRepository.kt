package com.hiten.pairprogress.data.repository

interface AuthRepository {
    val currentUserId: String?
    suspend fun signUp(email: String, password: String): Result<Unit>
    suspend fun logIn(email: String, password: String): Result<Unit>
    suspend fun pairWithPartner(partnerId: String): Result<Unit>
}
