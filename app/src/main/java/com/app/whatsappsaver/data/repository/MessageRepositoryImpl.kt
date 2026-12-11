package com.app.whatsappsaver.data.repository

import com.app.whatsappsaver.data.local.MessageDao
import com.app.whatsappsaver.data.local.MessageEntity
import com.app.whatsappsaver.domain.model.DeletedMessage
import com.app.whatsappsaver.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class MessageRepositoryImpl @Inject constructor(
    private val messageDao: MessageDao
) : MessageRepository {

    override fun getAllMessages(): Flow<List<DeletedMessage>> {
        return messageDao.getAllMessages().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertMessage(message: DeletedMessage) {
        messageDao.insertMessage(MessageEntity.fromDomain(message))
    }

    override suspend fun deleteMessage(id: Long) {
        messageDao.deleteMessage(id)
    }

    override suspend fun clearAllMessages() {
        messageDao.clearAllMessages()
    }

    override suspend fun getMessagesForExport(): List<DeletedMessage> {
        return messageDao.getAllForExport().map { it.toDomain() }
    }

    override suspend fun restoreMessages(messages: List<DeletedMessage>) {
        messageDao.insertAll(messages.map { MessageEntity.fromDomain(it) })
    }
}
