package com.code.myfuturecode.ui.userlist

import android.app.Application
import androidx.lifecycle.*
import com.code.myfuturecode.data.remote.RetrofitClient
import com.code.myfuturecode.local.AppDatabase
import com.code.myfuturecode.local.UserEntity
import com.code.myfuturecode.repository.UserRepository
import com.code.myfuturecode.utils.Resource
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).userDao()
    private val repository = UserRepository(
        application,
        RetrofitClient.api,
        dao
    )

    // Loading state for DataBinding
    val isLoading = MutableLiveData<Boolean>()

    // Two-way binding for search
    val searchQuery = MutableLiveData<String>()


    private val _users = MutableLiveData<Resource<List<UserEntity>>>()
    val users: LiveData<Resource<List<UserEntity>>> = _users

    init {
        fetchUsers()
        observeSearch()
    }

    private fun fetchUsers() {
        viewModelScope.launch {
            repository.getUsers().collectLatest { result ->
                when (result) {
                    is Resource.Loading -> {
                        isLoading.value = true
                    }

                    is Resource.Success -> {
                        isLoading.value = false
                        _users.value = result
                    }

                    is Resource.Error -> {
                        isLoading.value = false
                        _users.value = result
                    }
                }
            }
        }
    }

    private fun observeSearch() {
        searchQuery.observeForever { query ->
            viewModelScope.launch {
                dao.searchUsers("%$query%").collectLatest { list ->
                    _users.value = Resource.Success(list)
                }
            }
        }
    }
}