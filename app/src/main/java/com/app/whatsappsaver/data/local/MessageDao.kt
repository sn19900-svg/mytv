package com.app.whatsappsaver.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM deleted_messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("DELETE FROM deleted_messages WHERE id = :id")
    suspend fun deleteMessage(id: Long)

    @Query("DELETE FROM deleted_messages")
    suspend fun clearAllMessages()

    @Query("SELECT * FROM deleted_messages")
    suspend fun getAllForExport(): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<MessageEntity>)
}
