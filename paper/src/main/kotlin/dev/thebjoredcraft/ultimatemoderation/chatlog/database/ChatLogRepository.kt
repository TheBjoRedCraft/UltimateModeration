package dev.thebjoredcraft.ultimatemoderation.chatlog.database

import dev.thebjoredcraft.ultimatemoderation.chatlog.ChatMessageCollector
import dev.thebjoredcraft.ultimatemoderation.chatlog.type.ChatLogEntry
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.r2dbc.batchInsert
import org.jetbrains.exposed.v1.r2dbc.insert
import org.jetbrains.exposed.v1.r2dbc.selectAll
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import java.util.*

object ChatLogRepository {
    suspend fun saveMessage(entry: ChatLogEntry) = suspendTransaction {
        ChatLogsTable.insert {
            it[ChatLogsTable.playerUuid] = entry.senderUuid
            it[ChatLogsTable.playerName] = entry.senderName
            it[ChatLogsTable.createdAt] = entry.createdAt
            it[ChatLogsTable.message] = entry.message
        }
    }

    suspend fun batchSaveMessages(messages: List<ChatLogEntry>) = suspendTransaction {
        ChatLogsTable.batchInsert(messages) { entry ->
            this[ChatLogsTable.playerUuid] = entry.senderUuid
            this[ChatLogsTable.playerName] = entry.senderName
            this[ChatLogsTable.createdAt] = entry.createdAt
            this[ChatLogsTable.message] = entry.message
        }
    }

    suspend fun loadMessages(playerUuid: UUID, limit: Int = Int.MAX_VALUE): List<ChatLogEntry> =
        suspendTransaction {
            ChatLogsTable.selectAll()
                .where(ChatLogsTable.playerUuid eq playerUuid)
                .orderBy(ChatLogsTable.createdAt, SortOrder.DESC)
                .limit(limit)
                .map {
                    ChatLogEntry(
                        createdAt = it[ChatLogsTable.createdAt],
                        senderName = it[ChatLogsTable.playerName],
                        senderUuid = it[ChatLogsTable.playerUuid],
                        message = it[ChatLogsTable.message]
                    )
                }.toList()
        }


    suspend fun getMessages(playerUuid: UUID, limit: Int = Int.MAX_VALUE): List<ChatLogEntry> {
        return ChatMessageCollector.getAll() + loadMessages(playerUuid, limit)
    }
}