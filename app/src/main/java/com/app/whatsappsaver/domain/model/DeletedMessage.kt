package com.app.whatsappsaver.domain.model

data class DeletedMessage(
    val id: Long = 0,
    val senderName: String,
    val messageText: String,
    val timestamp: Long,
    val packageName: String
)
