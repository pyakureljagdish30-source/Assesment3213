package com.example.nit3213assignment.data.repository

import com.example.nit3213assignment.data.remote.ApiService
import com.example.nit3213assignment.model.AuthRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    private val api: ApiService
) {

    suspend fun login(
        username: String,
        password: String
    ) = api.login(
        AuthRequest(username, password)
    )

    suspend fun getDashboard(
        keypass: String
    ) = api.getDashboard(keypass)
}
