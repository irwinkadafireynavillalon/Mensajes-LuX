package com.example.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.KdfMessagingRepository
import com.example.data.local.KdfSecureDatabase
import kotlinx.coroutines.flow.first

class SendScheduledMessageWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val messageId = inputData.getLong("message_id", -1L)
        if (messageId == -1L) return Result.failure()

        val database = KdfSecureDatabase.getInstance(applicationContext)
        val dao = database.scheduledMessageDao()
        val repo = KdfMessagingRepository(applicationContext)

        // Fetch message from DB
        val messages = repo.getScheduledMessages().first()
        val scheduledMessage = messages.find { it.id == messageId }

        return if (scheduledMessage != null) {
            // Send the message
            repo.sendMessage(scheduledMessage.conversationId, scheduledMessage.content)
            dao.delete(messageId)
            Result.success()
        } else {
            Result.failure()
        }
    }
}
