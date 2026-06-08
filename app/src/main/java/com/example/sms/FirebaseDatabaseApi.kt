package com.example.sms

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class RemoteSmsPayload(
    val id: String = "",
    val encryptedSender: String,
    val encryptedBody: String,
    val timestamp: Long,
    val deviceName: String
)

interface FirebaseDatabaseApi {
    // Put message with standard REST structure
    @PUT("backup/{userId}/sms/{smsId}.json")
    suspend fun uploadSms(
        @Path("userId") userId: String,
        @Path("smsId") smsId: String,
        @Body sms: RemoteSmsPayload,
        @Query("auth") authToken: String? = null
    ): RemoteSmsPayload

    // Get all backup SMS
    @GET("backup/{userId}/sms.json")
    suspend fun getSmsArchive(
        @Path("userId") userId: String,
        @Query("auth") authToken: String? = null
    ): Map<String, RemoteSmsPayload>?

    // Delete archive entry
    @DELETE("backup/{userId}/sms/{smsId}.json")
    suspend fun deleteSms(
        @Path("userId") userId: String,
        @Path("smsId") smsId: String,
        @Query("auth") authToken: String? = null
    ): Map<String, Any>?
}

object RetrofitClientBuilder {
    private var currentUrl: String = ""
    private var cachedApi: FirebaseDatabaseApi? = null

    // By default, we use a working playground Realtime Database sandbox
    const val DEFAULT_FIREBASE_URL = "https://remotesmsbackup-a6bde-default-rtdb.firebaseio.com/"

    fun getApi(baseUrl: String): FirebaseDatabaseApi {
        var cleanUrl = baseUrl.trim()
        if (cleanUrl.isEmpty()) {
            cleanUrl = DEFAULT_FIREBASE_URL
        }
        if (!cleanUrl.endsWith("/")) {
            cleanUrl = "$cleanUrl/"
        }
        if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
            cleanUrl = "https://$cleanUrl"
        }

        if (cachedApi == null || currentUrl != cleanUrl) {
            currentUrl = cleanUrl
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(cleanUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()

            cachedApi = retrofit.create(FirebaseDatabaseApi::class.java)
        }
        return cachedApi!!
    }
}
