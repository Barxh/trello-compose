package domain.model

import com.example.trello_compose.domain.model.Task
import com.example.trello_compose.domain.model.User
import kotlinx.serialization.Serializable

@Serializable
data class Board(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val image: String = "",
    val members: List<User> = emptyList(),
    val tasks: List<Task> = emptyList(),
    val createdBy: User = User()
)

