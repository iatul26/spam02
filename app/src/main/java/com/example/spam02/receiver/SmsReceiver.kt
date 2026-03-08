package com.artex.droidaudit.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import com.artex.droidaudit.data.AppDatabase
import com.artex.droidaudit.data.SmsLog
import com.artex.droidaudit.ml.DetectionEngine
import com.artex.droidaudit.data.ThreatLevel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SmsReceiver : BroadcastReceiver() {

    private var detectionEngine: DetectionEngine? = null

    override fun onReceive(context: Context, intent: Intent) {

        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {

            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)

            if (detectionEngine == null) {
                // Use applicationContext for background tasks to avoid leaks
                detectionEngine = DetectionEngine(context.applicationContext)
            }

            // FIX: goAsync() MUST be called exactly once before any looping
            val pendingResult = goAsync()

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getDatabase(context.applicationContext)

                    for (sms in messages) {
                        // Safety check for malformed carrier PDUs
                        if (sms == null) continue

                        val sender = sms.displayOriginatingAddress ?: "Unknown"
                        val messageBody = sms.displayMessageBody ?: ""

                        val detectedThreat = detectionEngine!!.analyzeMessage(messageBody)

                        Log.d("SmsReceiver", "Analyzed SMS from $sender -> Result: $detectedThreat")

                        val logEntry = SmsLog(
                            sender = sender,
                            message = messageBody,
                            threatLevel = detectedThreat,
                            timestamp = System.currentTimeMillis()
                        )

                        db.smsDao().insertLog(logEntry)

                        if (detectedThreat != ThreatLevel.SAFE) {
                            val notifier = NotificationHelper(context.applicationContext)
                            notifier.showThreatAlert(sender, detectedThreat)
                        }
                    }

                } catch (e: Exception) {
                    Log.e("SmsReceiver", "Error processing SMS", e)
                } finally {
                    // FIX: Finish exactly once after all messages are processed
                    pendingResult.finish()
                }
            }
        }
    }
}