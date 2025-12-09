package com.example.trello_compose.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Card(
    val id : String = "",
    val name: String = "",
    val description: String = "",
    val labelColor: String = "",
    val assignedTo: List<User> = emptyList(),
    val dueDate: Long = 0L,
    val position: Int = 0,
    val taskId: String = ""
)
