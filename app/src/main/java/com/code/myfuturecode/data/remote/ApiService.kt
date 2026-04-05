package com.code.myfuturecode.data.remote

import com.code.myfuturecode.model.UserApiResponse
import retrofit2.http.GET

interface ApiService {
    @GET("task/user.json")
    suspend fun getUsers(): UserApiResponse
}