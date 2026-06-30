package com.example.moneyguru.data.repository

import com.example.moneyguru.domain.model.Message
import com.google.firebase.firestore.FirebaseFirestore

class ChatRepository {

    private val db = FirebaseFirestore.getInstance()

    fun sendMessage(chatId: String, message: Message) {

        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .add(message)

    }

    fun listenMessages(
        chatId: String,
        onResult: (List<Message>) -> Unit
    ) {

        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { value, _ ->

                val messages =
                    value?.toObjects(Message::class.java)
                        ?: emptyList()

                onResult(messages)

            }

    }
}