package com.example.nit3213assignment.data.remote

import com.example.nit3213assignment.model.AuthRequest
import com.example.nit3213assignment.model.AuthResponse
import com.example.nit3213assignment.model.DashboardResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    @POST("sydney/auth")
    suspend fun login(
        @Body request: AuthRequest
    ): AuthResponse

    @GET("dashboard/{keypass}")
    suspend fun getDashboard(
        @Path("keypass") keypass: String
    ): DashboardResponse
}
