package com.example.sms

import android.content.Context
import android.os.Build

class BackupSettingsManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("sms_backup_settings", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_DATABASE_URL = "database_url"
        private const val KEY_ENCRYPTION_KEY = "encryption_key"
        private const val KEY_IS_SERVICE_ENABLED = "is_service_enabled"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_DEVICE_NAME = "device_name"
    }

    var databaseUrl: String
        get() = prefs.getString(KEY_DATABASE_URL, RetrofitClientBuilder.DEFAULT_FIREBASE_URL) ?: RetrofitClientBuilder.DEFAULT_FIREBASE_URL
        set(value) = prefs.edit().putString(KEY_DATABASE_URL, value).apply()

    var encryptionKey: String
        get() = prefs.getString(KEY_ENCRYPTION_KEY, "SecurePassphrase123!") ?: "SecurePassphrase123!"
        set(value) = prefs.edit().putString(KEY_ENCRYPTION_KEY, value).apply()

    var isServiceEnabled: Boolean
        get() = prefs.getBoolean(KEY_IS_SERVICE_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_IS_SERVICE_ENABLED, value).apply()

    var userId: String
        get() = prefs.getString(KEY_USER_ID, "default_user_123") ?: "default_user_123"
        set(value) = prefs.edit().putString(KEY_USER_ID, value).apply()

    var userEmail: String
        get() = prefs.getString(KEY_USER_EMAIL, "demo.user@gmail.com") ?: "demo.user@gmail.com"
        set(value) = prefs.edit().putString(KEY_USER_EMAIL, value).apply()

    var userName: String
        get() = prefs.getString(KEY_USER_NAME, "Demo User") ?: "Demo User"
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    var deviceName: String
        get() = prefs.getString(KEY_DEVICE_NAME, "${Build.MANUFACTURER} ${Build.MODEL}") ?: "${Build.MANUFACTURER} ${Build.MODEL}"
        set(value) = prefs.edit().putString(KEY_DEVICE_NAME, value).apply()

    fun clearUserSettings() {
        prefs.edit()
            .remove(KEY_USER_ID)
            .remove(KEY_USER_EMAIL)
            .remove(KEY_USER_NAME)
            .apply()
    }
}
