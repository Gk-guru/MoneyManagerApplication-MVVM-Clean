package com.example.moneyguru.data.repository

import com.example.moneyguru.domain.model.SchedulingTask
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class SchedulingRepository {

    private val firestore = FirebaseFirestore.getInstance()

    fun getScheduledTasks(
        uid: String,
        onResult: (List<SchedulingTask>) -> Unit
    ) {
        firestore.collection("users")
            .document(uid)
            .collection("scheduledTasks")
            .addSnapshotListener { value, _ ->
                val tasks = value?.documents?.mapNotNull { doc ->
                    doc.toObject(SchedulingTask::class.java)?.apply {
                        id = doc.id
                    }
                } ?: emptyList()
                onResult(tasks)
            }
    }

    suspend fun addSchedulingTask(
        uid: String,
        task: SchedulingTask
    ) {
        firestore.collection("users")
            .document(uid)
            .collection("scheduledTasks")
            .add(task)
            .await()
    }

    suspend fun deleteScheduledTask(
        uid: String,
        taskId: String
    ) {
        firestore.collection("users")
            .document(uid)
            .collection("scheduledTasks")
            .document(taskId)
            .delete()
            .await()
    }
}
