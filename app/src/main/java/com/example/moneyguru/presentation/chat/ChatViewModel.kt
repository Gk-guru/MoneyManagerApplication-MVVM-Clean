package com.example.moneyguru.presentation.chat

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.moneyguru.domain.model.Message
import com.example.moneyguru.data.repository.ChatRepository

class ChatViewModel : ViewModel() {

    private val repository = ChatRepository()

    var messages by mutableStateOf(listOf<Message>())
        private set

    fun send(chatId: String, message: Message) {
        repository.sendMessage(chatId, message)
    }

    fun load(chatId: String) {
        repository.listenMessages(chatId) {
            messages = it
        }
    }
}