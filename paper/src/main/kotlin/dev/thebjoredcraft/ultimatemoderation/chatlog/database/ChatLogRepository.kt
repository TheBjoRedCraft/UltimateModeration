package dev.thebjoredcraft.ultimatemoderation.chatlog.database

import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.r2dbc.batchInsert
import org.jetbrains.exposed.v1.r2dbc.insert
import org.jetbrains.exposed.v1.r2dbc.selectAll
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import java.util.*

object ChatLogRepository {
    suspend fun saveMessage(playerUuid: UUID, message: String) = suspendTransaction {
        ChatLogsTable.insert {
            it[ChatLogsTable.playerUuid] = playerUuid
            it[ChatLogsTable.message] = message
        }
    }

    suspend fun batchSaveMessages(messages: List<Pair<UUID, String>>) = suspendTransaction {
        ChatLogsTable.batchInsert(messages) { pair ->
            this[ChatLogsTable.playerUuid] = pair.first
            this[ChatLogsTable.message] = pair.second
        }
    }

    suspend fun getMessages(playerUuid: UUID): List<String> = suspendTransaction {
        ChatLogsTable.selectAll()
            .where(ChatLogsTable.playerUuid eq playerUuid)
            .map { it[ChatLogsTable.message] }.toList()
    }
}