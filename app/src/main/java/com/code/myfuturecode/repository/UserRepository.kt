package com.code.myfuturecode.repository

import android.content.Context
import android.util.Log
import com.code.myfuturecode.data.remote.ApiService
import com.code.myfuturecode.local.UserDao
import com.code.myfuturecode.local.UserEntity
import com.code.myfuturecode.utils.NetworkUtils
import com.code.myfuturecode.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class UserRepository(
    private val context: Context,
    private val api: ApiService,
    private val dao: UserDao
) {

    fun getUsers(): Flow<Resource<List<UserEntity>>> = flow {

        emit(Resource.Loading())

        if (NetworkUtils.isInternetAvailable(context)) {

            try {
                val response = api.getUsers()
                Log.d("API_DEBUG", "Full Response: $response")
                Log.d("API_DEBUG", "Users Count: ${response.users.size}")
                val entityList = response.users.map {
                    UserEntity(
                        id = it.id,
                        name = it.name,
                        username = it.username,
                        email = it.email,
                        mobile = it.mobile,
                        age = it.age,
                        gender = it.gender,
                        city = it.city,
                        profileImage = it.profileImage,
                        bio = it.bio,
                        rating = it.rating,
                        followers = it.followers,
                        following = it.following,
                        isOnline = it.isOnline,
                        isVerified = it.isVerified,
                        isPremium = it.isPremium,
                        status = it.status,
                        joinedDate = it.joinedDate
                    )
                }

                dao.insertUsers(entityList)

            } catch (e: Exception) {

                emit(Resource.Error("${e.message}API Failed. Showing Offline Data"))
            }

        } else {

            emit(Resource.Error("No Internet. Showing Cached Data"))
        }

        // Always load from Room (Single Source of Truth)
        emitAll(
            dao.getUsers().map { list ->
                Resource.Success(list)
            }
        )
    }
}