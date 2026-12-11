package com.app.whatsappsaver.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.app.whatsappsaver.domain.model.DeletedMessage

@Entity(tableName = "deleted_messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val senderName: String,
    val messageText: String,
    val timestamp: Long,
    val packageName: String
) {
    fun toDomain() = DeletedMessage(id, senderName, messageText, timestamp, packageName)

    companion object {
        fun fromDomain(message: DeletedMessage) = MessageEntity(
            id = message.id,
            senderName = message.senderName,
            messageText = message.messageText,
            timestamp = message.timestamp,
            packageName = message.packageName
        )
    }
}
