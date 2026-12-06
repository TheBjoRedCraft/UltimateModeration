package dev.thebjoredcraft.ultimatemoderation.chatlog.type

import java.time.OffsetDateTime
import java.util.*

data class ChatLogEntry(
    val createdAt: OffsetDateTime,
    val senderName: String,
    val senderUuid: UUID,
    val message: String
)
