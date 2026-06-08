package com.example.sms

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class FirestoreValueString(val stringValue: String)

@JsonClass(generateAdapter = true)
data class FirestoreValueLong(val integerValue: String)

@JsonClass(generateAdapter = true)
data class FirestoreFields(
    val id: FirestoreValueString,
    val encryptedSender: FirestoreValueString,
    val encryptedBody: FirestoreValueString,
    val timestamp: FirestoreValueLong,
    val deviceName: FirestoreValueString,
    val userId: FirestoreValueString
)

@JsonClass(generateAdapter = true)
data class FirestoreDocumentPayload(
    val fields: FirestoreFields
)

@JsonClass(generateAdapter = true)
data class FirestoreResponse(
    val name: String? = null
)

@JsonClass(generateAdapter = true)
data class FirestoreDocumentDetail(
    val name: String,
    val fields: FirestoreFields
)

@JsonClass(generateAdapter = true)
data class FirestoreCollectionResponse(
    val documents: List<FirestoreDocumentDetail>?
)

interface FirebaseFirestoreApi {
    @POST("projects/{projectId}/databases/(default)/documents/backup_{userId}_sms")
    suspend fun createSmsDocument(
        @Path("projectId") projectId: String,
        @Path("userId") userId: String,
        @Body document: FirestoreDocumentPayload
    ): FirestoreResponse

    @GET("projects/{projectId}/databases/(default)/documents/backup_{userId}_sms")
    suspend fun getSmsDocuments(
        @Path("projectId") projectId: String,
        @Path("userId") userId: String
    ): FirestoreCollectionResponse?

    @DELETE("{docPath}")
    suspend fun deleteSmsDocument(
        @Path("docPath", encoded = true) docPath: String
    ): Map<String, Any>?
}

object FirestoreClientBuilder {
    private const val FIRESTORE_BASE_URL = "https://firestore.googleapis.com/v1/"
    private var cachedApi: FirebaseFirestoreApi? = null

    fun getApi(): FirebaseFirestoreApi {
        if (cachedApi == null) {
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(FIRESTORE_BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()

            cachedApi = retrofit.create(FirebaseFirestoreApi::class.java)
        }
        return cachedApi!!
    }

    /**
     * Extracts Google Cloud project ID from user-configured database URL.
     * E.g. "https://remotesmsbackup-a6bde-default-rtdb.firebaseio.com/" -> "remotesmsbackup-a6bde"
     */
    fun extractProjectId(databaseUrl: String): String {
        return try {
            val clean = databaseUrl.replace("https://", "").replace("http://", "")
            val firstPart = clean.substringBefore(".")
            val projectId = firstPart.replace("-default-rtdb", "")
            if (projectId.isNotEmpty()) projectId else "remotesmsbackup-a6bde"
        } catch (e: Exception) {
            "remotesmsbackup-a6bde"
        }
    }
}
