package com.example.sms

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import android.provider.Telephony
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import kotlinx.coroutines.*

class SmsSyncService : Service() {

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)
    private var isReceiverRegistered = false
    private var dynamicSmsReceiver: SmsReceiver? = null

    companion object {
        private const val NOTIFICATION_ID = 8829
        private const val CHANNEL_ID = "SMS_SYNC_SERVICE_CHANNEL"
        private const val ACTION_SYNC_NOW = "com.example.sms.ACTION_SYNC_NOW"
    }

    override fun onCreate() {
        super.onCreate()
        Log.i("SmsSyncService", "SmsSyncService onCreate. Setting up notification channel & registering receiver...")
        createNotificationChannel()
        startForegroundWithNotification()
        registerDynamicReceiver()
    }

    private fun startForegroundWithNotification() {
        try {
            val title = "SMS Active Protection"
            val text = "Continuous SMS synchronization service is active."

            val notificationIntent = Intent(this, MainActivity::class.java)
            val pendingIntent = android.app.PendingIntent.getActivity(
                this,
                0,
                notificationIntent,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
                } else {
                    android.app.PendingIntent.FLAG_UPDATE_CURRENT
                }
            )

            val builder = NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(text)
                .setSmallIcon(android.R.drawable.stat_sys_upload)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)

            startForeground(NOTIFICATION_ID, builder.build())
            Log.i("SmsSyncService", "Background Service successfully promoted to Forensic Foreground Service.")
        } catch (e: Exception) {
            Log.e("SmsSyncService", "Failed to start foreground notification: ${e.localizedMessage}")
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "SmsSync Secure Channel",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors encrypt-secure real-time incoming SMS synchronization stream"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(serviceChannel)
        }
    }

    private fun registerDynamicReceiver() {
        if (!isReceiverRegistered) {
            dynamicSmsReceiver = SmsReceiver()
            val filter = IntentFilter(Telephony.Sms.Intents.SMS_RECEIVED_ACTION).apply {
                priority = 999
            }
            registerReceiver(dynamicSmsReceiver, filter)
            isReceiverRegistered = true
            Log.i("SmsSyncService", "Dynamic SMS BroadcastReceiver successfully registered in background service context.")
        }
    }

    private fun unregisterDynamicReceiver() {
        if (isReceiverRegistered && dynamicSmsReceiver != null) {
            try {
                unregisterReceiver(dynamicSmsReceiver)
            } catch (e: Exception) {
                Log.e("SmsSyncService", "Error unregistering dynamic receiver: ${e.localizedMessage}")
            }
            isReceiverRegistered = false
            dynamicSmsReceiver = null
            Log.i("SmsSyncService", "Dynamic SMS BroadcastReceiver unregistered.")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.i("SmsSyncService", "SmsSyncService received start command.")
        // Ensure service stays promoted and receiver is running
        startForegroundWithNotification()
        registerDynamicReceiver()

        if (intent != null && intent.action == ACTION_SYNC_NOW) {
            val localId = intent.getLongExtra("local_id", -1)
            val sender = intent.getStringExtra("sender") ?: ""
            val body = intent.getStringExtra("body") ?: ""
            val timestamp = intent.getLongExtra("timestamp", 0)
            if (localId != -1L) {
                syncImmediately(localId, sender, body, timestamp)
            }
        }

        return START_STICKY
    }

    private fun syncImmediately(localId: Long, sender: String, body: String, timestamp: Long) {
        serviceScope.launch {
            try {
                val db = SmsDatabase.getDatabase(applicationContext)
                val repository = SmsRepository(db.smsDao(), BackupSettingsManager(applicationContext))
                
                Log.i("SmsSyncService", "Service executing urgent sync task for sender: $sender")
                // Parallel upload to RTDB and Firestore
                val rtdbSuccess = repository.uploadToRemote(localId, sender, body, timestamp)
                val firestoreSuccess = repository.uploadToFirestore(localId, sender, body, timestamp)
                
                Log.i("SmsSyncService", "Sync task done. RTDB status: $rtdbSuccess, Firestore status: $firestoreSuccess")
            } catch (e: Exception) {
                Log.e("SmsSyncService", "Immediate service synchronization failed: ${e.localizedMessage}")
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.i("SmsSyncService", "SmsSyncService onDestroy. Stopping receiver and canceling jobs.")
        unregisterDynamicReceiver()
        serviceJob.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
