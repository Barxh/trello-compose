package com.example.trello_compose.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: String = "",
    val title: String = "",
    val cards: List<Card> = emptyList(),
    val position: Int = 0,
    val boardId: String = ""
)
