package com.example.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val settingsManager = BackupSettingsManager(context)
        // If user disabled SMS synching service, skip processing
        if (!settingsManager.isServiceEnabled) {
            Log.d("SmsReceiver", "SMS sync daemon is disabled by user.")
            return
        }

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isEmpty()) return

        Log.i("SmsReceiver", "SMS Broadcast intercepted! Total messages: ${messages.size}")

        // Retrieve instances
        val database = SmsDatabase.getDatabase(context)
        val smsDao = database.smsDao()
        val repository = SmsRepository(smsDao, settingsManager)

        // Broadcast receivers are short-lived. We must use goAsync() to run coroutines!
        val pendingResult = goAsync()
        val scope = CoroutineScope(Dispatchers.IO)

        scope.launch {
            try {
                for (msg in messages) {
                    val sender = msg.displayOriginatingAddress ?: "Unknown"
                    val body = msg.displayMessageBody ?: ""
                    val timestamp = msg.timestampMillis

                    Log.d("SmsReceiver", "New SMS from $sender. Length: ${body.length}")

                    // 1. Store in local sqlite database
                    val insertedId = repository.saveSmsLocally(sender, body, timestamp)

                    // 2. Invoke SmsSyncService to safely process the encrypted uploads
                    var serviceStarted = false
                    try {
                        val serviceIntent = Intent(context, SmsSyncService::class.java).apply {
                            action = "com.example.sms.ACTION_SYNC_NOW"
                            putExtra("local_id", insertedId)
                            putExtra("sender", sender)
                            putExtra("body", body)
                            putExtra("timestamp", timestamp)
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            context.startForegroundService(serviceIntent)
                        } else {
                            context.startService(serviceIntent)
                        }
                        serviceStarted = true
                        Log.i("SmsReceiver", "Delegated sync for Local ID $insertedId to Background Service.")
                    } catch (serviceException: Exception) {
                        Log.w("SmsReceiver", "Unable to start background service: ${serviceException.localizedMessage}. Falling back to inline sync.")
                    }

                    // 3. Fallback inline upload to RTDB and Firestore if service not started
                    if (!serviceStarted) {
                        val syncSuccessRtdb = repository.uploadToRemote(insertedId, sender, body, timestamp)
                        val syncSuccessFirestore = repository.uploadToFirestore(insertedId, sender, body, timestamp)
                        Log.i("SmsReceiver", "Local ID $insertedId fallback synchronization status -> RTDB: $syncSuccessRtdb, Firestore: $syncSuccessFirestore")
                    }
                }
            } catch (e: Exception) {
                Log.e("SmsReceiver", "Error receiving incoming SMS: ${e.localizedMessage}")
            } finally {
                pendingResult.finish()
            }
        }
    }
}
