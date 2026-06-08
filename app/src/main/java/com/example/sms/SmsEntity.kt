package com.example.sms

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "received_sms")
data class SmsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String,
    val body: String,
    val timestamp: Long,
    val isSynced: Boolean = false,
    val remoteId: String = ""
)

@Dao
interface SmsDao {
    @Query("SELECT * FROM received_sms ORDER BY timestamp DESC")
    fun getAllSmsFlow(): Flow<List<SmsEntity>>

    @Query("SELECT * FROM received_sms WHERE isSynced = 0")
    suspend fun getUnsyncedSms(): List<SmsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSms(sms: SmsEntity): Long

    @Query("UPDATE received_sms SET isSynced = 1, remoteId = :remoteId WHERE id = :id")
    suspend fun markAsSynced(id: Long, remoteId: String)

    @Query("DELETE FROM received_sms")
    suspend fun clearAll()
}

@Database(entities = [SmsEntity::class], version = 1, exportSchema = false)
abstract class SmsDatabase : RoomDatabase() {
    abstract fun smsDao(): SmsDao

    companion object {
        @Volatile
        private var INSTANCE: SmsDatabase? = null

        fun getDatabase(context: Context): SmsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SmsDatabase::class.java,
                    "sms_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
