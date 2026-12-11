package com.app.whatsappsaver.feature.home

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.whatsappsaver.domain.model.DeletedMessage
import com.app.whatsappsaver.domain.repository.MessageRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MessageRepository
) : ViewModel() {

    val messages: StateFlow<List<DeletedMessage>> = repository.getAllMessages()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun deleteMessage(id: Long) {
        viewModelScope.launch {
            repository.deleteMessage(id)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearAllMessages()
        }
    }

    fun exportMessages(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val list = repository.getMessagesForExport()
                val json = Gson().toJson(list)
                context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                    OutputStreamWriter(outputStream).use { writer ->
                        writer.write(json)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun importMessages(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    BufferedReader(InputStreamReader(inputStream)).use { reader ->
                        val type = object : TypeToken<List<DeletedMessage>>() {}.type
                        val list: List<DeletedMessage> = Gson().fromJson(reader, type)
                        if (!list.isNullOrEmpty()) {
                            repository.restoreMessages(list)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
