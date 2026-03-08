package com.artex.droidaudit.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SmsDao {

    // Inserts a new SMS log. If an identical ID exists, it replaces it.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: SmsLog)

    // Retrieves all logs, sorted with the newest ones at the top.
    // Returning a Flow means the UI will automatically update when a new SMS arrives!
    @Query("SELECT * FROM sms_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<SmsLog>>

    // Counts every SMS that has been processed by the app.
    @Query("SELECT COUNT(*) FROM sms_logs")
    fun getTotalScanned(): Flow<Int>

    // Counts only the messages that were flagged as SPAM or PHISHING.
    @Query("SELECT COUNT(*) FROM sms_logs WHERE threatLevel != 'SAFE'")
    fun getThreatsBlocked(): Flow<Int>
}