package com.budgetbuddy.android.data.api

import com.budgetbuddy.android.data.model.ChangePasswordRequest
import com.budgetbuddy.android.data.model.ChangePasswordResponse
import com.budgetbuddy.android.data.model.MonthlySalaryResponse
import com.budgetbuddy.android.data.model.UpdateUserRequest
import com.budgetbuddy.android.data.model.UpdateUserResponse
import com.budgetbuddy.android.data.model.UserDetailsResponse
import com.budgetbuddy.android.data.model.UserExistsResponse
import com.budgetbuddy.android.data.model.ValidateUserDetailsRequest
import com.budgetbuddy.android.data.model.ValidateUserDetailsResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UsersApiService {
    @GET("api/users/{username}/details")
    suspend fun getUserDetails(@Path("username") username: String): UserDetailsResponse

    @GET("api/users/{username}/exists")
    suspend fun userExists(@Path("username") username: String): UserExistsResponse

    @GET("api/users/{username}/monthly-salary")
    suspend fun monthlySalary(@Path("username") username: String): MonthlySalaryResponse

    @POST("api/users/validate")
    suspend fun validateDetails(@Body request: ValidateUserDetailsRequest): ValidateUserDetailsResponse

    @POST("api/users/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): ChangePasswordResponse

    @PUT("api/users/update")
    suspend fun updateUser(@Body request: UpdateUserRequest): UpdateUserResponse
}
