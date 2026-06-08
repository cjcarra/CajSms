package com.example.auth

import android.content.Context
import com.example.sms.BackupSettingsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserProfile(
    val id: String,
    val email: String,
    val displayName: String,
    val imageUrl: String? = null
)

class UserSession(context: Context) {
    private val settingsManager = BackupSettingsManager(context)
    
    private val _isLoggedIn = MutableStateFlow(settingsManager.userId.isNotEmpty())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(
        if (settingsManager.userId.isNotEmpty()) {
            UserProfile(
                id = settingsManager.userId,
                email = settingsManager.userEmail,
                displayName = settingsManager.userName
            )
        } else null
    )
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    fun loginWithGoogle(email: String, name: String) {
        val derivedId = "user_" + email.replace(".", "_").replace("@", "_")
        settingsManager.userId = derivedId
        settingsManager.userEmail = email
        settingsManager.userName = name

        _userProfile.value = UserProfile(
            id = derivedId,
            email = email,
            displayName = name
        )
        _isLoggedIn.value = true
    }

    fun logout() {
        settingsManager.clearUserSettings()
        _userProfile.value = null
        _isLoggedIn.value = false
    }
}
