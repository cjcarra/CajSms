package com.example.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.UserSession
import com.example.sms.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val context = application.applicationContext
    private val database = SmsDatabase.getDatabase(context)
    val settingsManager = BackupSettingsManager(context)
    val userSession = UserSession(context)
    val repository = SmsRepository(database.smsDao(), settingsManager)

    // Sync Preferences State
    private val _isServiceEnabled = MutableStateFlow(settingsManager.isServiceEnabled)
    val isServiceEnabled: StateFlow<Boolean> = _isServiceEnabled.asStateFlow()

    private val _databaseUrl = MutableStateFlow(settingsManager.databaseUrl)
    val databaseUrl: StateFlow<String> = _databaseUrl.asStateFlow()

    private val _encryptionKey = MutableStateFlow(settingsManager.encryptionKey)
    val encryptionKey: StateFlow<String> = _encryptionKey.asStateFlow()

    // Local SMS Flow (Sender history)
    val localSmsList: StateFlow<List<SmsEntity>> = repository.localSmsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Remote archived SMS backup list
    private val _remoteSmsList = MutableStateFlow<List<DecryptedRemoteSms>>(emptyList())
    val remoteSmsList: StateFlow<List<DecryptedRemoteSms>> = _remoteSmsList.asStateFlow()

    private val _isRefreshingRemote = MutableStateFlow(false)
    val isRefreshingRemote: StateFlow<Boolean> = _isRefreshingRemote.asStateFlow()

    // Search and Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Filter results locally matching user query
    val filteredRemoteSmsList: StateFlow<List<DecryptedRemoteSms>> = combine(
        _remoteSmsList,
        _searchQuery
    ) { smsList, query ->
        if (query.isBlank()) {
            smsList
        } else {
            smsList.filter {
                it.sender.contains(query, ignoreCase = true) ||
                it.body.contains(query, ignoreCase = true) ||
                it.deviceName.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        // Initial load of remote database archive
        refreshRemoteArchive()
    }

    fun toggleService(enabled: Boolean) {
        settingsManager.isServiceEnabled = enabled
        _isServiceEnabled.value = enabled
        try {
            val serviceIntent = android.content.Intent(context, SmsSyncService::class.java)
            if (enabled) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
            } else {
                context.stopService(serviceIntent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateSettings(baseUrl: String, keyPhrase: String) {
        settingsManager.databaseUrl = baseUrl
        settingsManager.encryptionKey = keyPhrase
        _databaseUrl.value = baseUrl
        _encryptionKey.value = keyPhrase
        // Refresh cache with newly configured values
        refreshRemoteArchive()
    }

    fun triggerLocalManualSync() {
        viewModelScope.launch {
            repository.syncPendingSms()
            refreshRemoteArchive()
        }
    }

    fun refreshRemoteArchive() {
        viewModelScope.launch {
            _isRefreshingRemote.value = true
            try {
                val archive = repository.fetchRemoteArchive()
                _remoteSmsList.value = archive
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isRefreshingRemote.value = false
            }
        }
    }

    fun deleteRemoteItem(remoteId: String) {
        viewModelScope.launch {
            val success = repository.deleteRemoteSms(remoteId)
            if (success) {
                // Instantly remove from internal list
                _remoteSmsList.value = _remoteSmsList.value.filter { it.remoteId != remoteId }
            }
        }
    }

    fun clearLocalHistory() {
        viewModelScope.launch {
            repository.clearLocalHistory()
        }
    }

    fun loginWithGoogle(email: String, name: String) {
        userSession.loginWithGoogle(email, name)
        // Reload remote database archives specifically for this user
        refreshRemoteArchive()
    }

    fun logout() {
        userSession.logout()
        _remoteSmsList.value = emptyList()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
}
