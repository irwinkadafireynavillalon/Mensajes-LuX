package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.example.data.KdfMessagingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Real device BroadcastReceiver for incoming SMS.
 * Automatically intercepts incoming SMS, submits it to SpamAiDetector
 * (Gemini Flash Cloud AI or local model), isolates spam in the Spam folder,
 * or routes clean messages to the main Inbox.
 */
class SmsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            if (!messages.isNullOrEmpty()) {
                val sender = messages.firstOrNull()?.originatingAddress ?: "+52 Desconocido"
                val body = messages.joinToString("") { it.messageBody ?: "" }
                if (body.isNotBlank()) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val repo = KdfMessagingRepository(context.applicationContext)
                            repo.scanIncomingMessage(text = body, sender = sender)
                        } catch (_: Exception) {
                            // Suppress background receiver exceptions
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
            }
        }
    }
}
