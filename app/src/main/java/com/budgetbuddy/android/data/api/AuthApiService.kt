package com.budgetbuddy.android.data.api

import com.budgetbuddy.android.data.model.LoginRequest
import com.budgetbuddy.android.data.model.LoginResponse
import com.budgetbuddy.android.data.model.SignupRequest
import com.budgetbuddy.android.data.model.SignupResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("api/auth/signup")
    suspend fun signup(@Body request: SignupRequest): SignupResponse
}
