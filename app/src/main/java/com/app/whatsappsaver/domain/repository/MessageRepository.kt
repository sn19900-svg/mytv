package com.app.whatsappsaver.domain.repository

import com.app.whatsappsaver.domain.model.DeletedMessage
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    fun getAllMessages(): Flow<List<DeletedMessage>>
    suspend fun insertMessage(message: DeletedMessage)
    suspend fun deleteMessage(id: Long)
    suspend fun clearAllMessages()
    suspend fun getMessagesForExport(): List<DeletedMessage>
    suspend fun restoreMessages(messages: List<DeletedMessage>)
}
