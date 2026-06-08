package com.example.sms

import android.content.Context
import android.util.Log
import com.example.security.SmsEncryptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID

class SmsRepository(
    private val smsDao: SmsDao,
    private val settingsManager: BackupSettingsManager
) {
    val localSmsFlow: Flow<List<SmsEntity>> = smsDao.getAllSmsFlow()

    suspend fun saveSmsLocally(sender: String, body: String, timestamp: Long): Long {
        return withContext(Dispatchers.IO) {
            val localSms = SmsEntity(
                sender = sender,
                body = body,
                timestamp = timestamp,
                isSynced = false
            )
            val insertedId = smsDao.insertSms(localSms)
            Log.d("SmsRepository", "Saved SMS locally with ID: $insertedId")
            insertedId
        }
    }

    /**
     * Uploads a message to the online database with robust AES encryption.
     */
    suspend fun uploadToRemote(
        localId: Long,
        sender: String,
        body: String,
        timestamp: Long
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val encKey = settingsManager.encryptionKey
                val encSender = SmsEncryptor.encrypt(sender, encKey)
                val encBody = SmsEncryptor.encrypt(body, encKey)

                val payload = RemoteSmsPayload(
                    id = UUID.randomUUID().toString(),
                    encryptedSender = encSender,
                    encryptedBody = encBody,
                    timestamp = timestamp,
                    deviceName = settingsManager.deviceName
                )

                val api = RetrofitClientBuilder.getApi(settingsManager.databaseUrl)
                // Use originalId or incremented timestamps as path key for ordered REST structure
                val pathSmsId = "${timestamp}_${(1000..9999).random()}"
                
                api.uploadSms(
                    userId = settingsManager.userId,
                    smsId = pathSmsId,
                    sms = payload
                )

                // Mark as synced locally
                smsDao.markAsSynced(localId, pathSmsId)
                Log.i("SmsRepository", "Successfully backed up SMS to online database")
                true
            } catch (e: Exception) {
                Log.e("SmsRepository", "Failed uploading SMS to database: ${e.localizedMessage}")
                false
            }
        }
    }

    /**
     * Uploads a message to the online Firestore database with robust AES encryption.
     */
    suspend fun uploadToFirestore(
        localId: Long,
        sender: String,
        body: String,
        timestamp: Long
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val encKey = settingsManager.encryptionKey
                val encSender = SmsEncryptor.encrypt(sender, encKey)
                val encBody = SmsEncryptor.encrypt(body, encKey)

                val projectId = FirestoreClientBuilder.extractProjectId(settingsManager.databaseUrl)
                val userId = settingsManager.userId

                val payload = FirestoreDocumentPayload(
                    fields = FirestoreFields(
                        id = FirestoreValueString(UUID.randomUUID().toString()),
                        encryptedSender = FirestoreValueString(encSender),
                        encryptedBody = FirestoreValueString(encBody),
                        timestamp = FirestoreValueLong(timestamp.toString()),
                        deviceName = FirestoreValueString(settingsManager.deviceName),
                        userId = FirestoreValueString(userId)
                    )
                )

                val api = FirestoreClientBuilder.getApi()
                api.createSmsDocument(projectId, userId, payload)

                // Mark as synced locally
                smsDao.markAsSynced(localId, "firestore_${timestamp}")
                Log.i("SmsRepository", "Successfully backed up SMS to online Firestore database")
                true
            } catch (e: Exception) {
                Log.e("SmsRepository", "Failed uploading SMS to Firestore: ${e.localizedMessage}")
                false
            }
        }
    }

    /**
     * Synthetically loops and synchornizes any local, unsynced messages in the background.
     */
    suspend fun syncPendingSms(): Int {
        return withContext(Dispatchers.IO) {
            val unsyncedList = smsDao.getUnsyncedSms()
            var count = 0
            for (sms in unsyncedList) {
                val successRtdb = uploadToRemote(sms.id, sms.sender, sms.body, sms.timestamp)
                val successFirestore = uploadToFirestore(sms.id, sms.sender, sms.body, sms.timestamp)
                if (successRtdb || successFirestore) count++
            }
            count
        }
    }

    /**
     * Fetches, decrypts, and outputs remote archive entries from the online database.
     */
    suspend fun fetchRemoteArchive(): List<DecryptedRemoteSms> = withContext(Dispatchers.IO) {
        val rtdbList = try {
            val api = RetrofitClientBuilder.getApi(settingsManager.databaseUrl)
            val remoteMap = api.getSmsArchive(settingsManager.userId)
            val list = mutableListOf<DecryptedRemoteSms>()
            val encKey = settingsManager.encryptionKey
            if (remoteMap != null) {
                for ((remoteKey, payload) in remoteMap) {
                    val decSender = SmsEncryptor.decrypt(payload.encryptedSender, encKey)
                    val decBody = SmsEncryptor.decrypt(payload.encryptedBody, encKey)
                    list.add(
                        DecryptedRemoteSms(
                            remoteId = remoteKey,
                            sender = decSender,
                            body = decBody,
                            timestamp = payload.timestamp,
                            deviceName = payload.deviceName,
                            isDecryptionSuccessful = !decSender.contains("[Decryption Error") && !decSender.contains("[Decryption Failed")
                        )
                    )
                }
            }
            list
        } catch (e: Exception) {
            Log.e("SmsRepository", "Error fetching RTDB archive: ${e.localizedMessage}")
            emptyList()
        }

        val firestoreList = fetchFirestoreArchive()

        // Combine and sort by descending timestamp (newest first)
        val combined = (rtdbList + firestoreList).sortedByDescending { it.timestamp }
        combined
    }

    /**
     * Fetches, decrypts, and outputs remote archive entries from the Google Firestore database.
     */
    suspend fun fetchFirestoreArchive(): List<DecryptedRemoteSms> = withContext(Dispatchers.IO) {
        try {
            val projectId = FirestoreClientBuilder.extractProjectId(settingsManager.databaseUrl)
            val userId = settingsManager.userId
            val api = FirestoreClientBuilder.getApi()
            val response = api.getSmsDocuments(projectId, userId) ?: return@withContext emptyList()
            val documents = response.documents ?: return@withContext emptyList()

            val decryptedList = mutableListOf<DecryptedRemoteSms>()
            val encKey = settingsManager.encryptionKey

            for (doc in documents) {
                val encSender = doc.fields.encryptedSender.stringValue
                val encBody = doc.fields.encryptedBody.stringValue
                val tsString = doc.fields.timestamp.integerValue
                val ts = tsString.toLongOrNull() ?: 0L
                val devName = doc.fields.deviceName.stringValue
                
                val decSender = SmsEncryptor.decrypt(encSender, encKey)
                val decBody = SmsEncryptor.decrypt(encBody, encKey)

                // Use the full resource name path as remoteId so we can delete it directly
                val remoteId = doc.name

                decryptedList.add(
                    DecryptedRemoteSms(
                        remoteId = remoteId,
                        sender = decSender,
                        body = decBody,
                        timestamp = ts,
                        deviceName = devName,
                        isDecryptionSuccessful = !decSender.contains("[Decryption Error") && !decSender.contains("[Decryption Failed")
                    )
                )
            }
            decryptedList
        } catch (e: Exception) {
            Log.e("SmsRepository", "Error fetching Firestore archive: ${e.localizedMessage}")
            emptyList()
        }
    }

    suspend fun deleteRemoteSms(remoteId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            if (remoteId.startsWith("projects/")) {
                val api = FirestoreClientBuilder.getApi()
                api.deleteSmsDocument(remoteId)
                true
            } else {
                val api = RetrofitClientBuilder.getApi(settingsManager.databaseUrl)
                api.deleteSms(settingsManager.userId, remoteId)
                true
            }
        } catch (e: Exception) {
            Log.e("SmsRepository", "Error deleting remote entry: ${e.localizedMessage}")
            false
        }
    }

    suspend fun clearLocalHistory() {
        withContext(Dispatchers.IO) {
            smsDao.clearAll()
        }
    }
}

/**
 * Convenient visual representation model of an archive SMS decrypted correctly.
 */
data class DecryptedRemoteSms(
    val remoteId: String,
    val sender: String,
    val body: String,
    val timestamp: Long,
    val deviceName: String,
    val isDecryptionSuccessful: Boolean
)
