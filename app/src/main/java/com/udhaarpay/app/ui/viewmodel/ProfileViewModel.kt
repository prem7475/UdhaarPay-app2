package com.udhaarpay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udhaarpay.app.data.local.dao.UserProfileDao
import com.udhaarpay.app.data.local.entities.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userProfileDao: UserProfileDao,
) : ViewModel() {

    val profile: StateFlow<UserProfile?> =
        userProfileDao.getAll()
            .map { it.firstOrNull() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        seedIfEmpty()
    }

    fun saveProfile(updated: UserProfile) {
        viewModelScope.launch {
            if (updated.userId == 0L) userProfileDao.insert(updated) else userProfileDao.update(updated)
        }
    }

    private fun seedIfEmpty() {
        viewModelScope.launch(Dispatchers.IO) {
            if (userProfileDao.getAll().first().isNotEmpty()) return@launch
            userProfileDao.insert(
                UserProfile(
                    fullName = "Amit Sharma",
                    email = "amit.sharma@email.com",
                    phone = "+91 98765 43210",
                    city = "Mumbai",
                    state = "Maharashtra",
                    kycStatus = "VERIFIED",
                    kycDate = System.currentTimeMillis(),
                ),
            )
        }
    }
}

