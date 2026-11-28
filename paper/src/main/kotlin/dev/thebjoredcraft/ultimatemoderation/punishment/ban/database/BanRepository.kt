package dev.thebjoredcraft.ultimatemoderation.punishment.ban.database

import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration
import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentExecution
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.ExecutedBan
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.table.BanNotesTable
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.table.BanTable
import kotlinx.coroutines.flow.toList
import org.bukkit.OfflinePlayer
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.r2dbc.batchInsert
import org.jetbrains.exposed.v1.r2dbc.insertAndGetId
import org.jetbrains.exposed.v1.r2dbc.selectAll
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import kotlin.time.Duration.Companion.milliseconds

object BanRepository {
    suspend fun execute(
        player: OfflinePlayer,
        duration: PunishmentDuration,
        reason: String,
        notes: List<String>,
        executor: PunishmentExecution
    ) = suspendTransaction {
        val banId = BanTable.insertAndGetId {
            it[playerId] = player.uniqueId
            it[playerName] = player.name ?: "Unknown"
            it[executorName] = executor.executorName
            it[executorUuid] = executor.executorUuid
            it[this.duration] = duration.duration.inWholeMilliseconds
            it[this.reason] = reason
            it[createdAt] = executor.createdAt
        }.value

        BanNotesTable.batchInsert(notes) { note ->
            this[BanNotesTable.banId] = banId
            this[BanNotesTable.creatorUuid] = executor.executorUuid
            this[BanNotesTable.creatorName] = executor.executorName
            this[BanNotesTable.note] = note
        }
    }

    suspend fun findAll(player: OfflinePlayer): List<ExecutedBan> = suspendTransaction {
        val bans = BanTable
            .selectAll()
            .where { BanTable.playerId eq player.uniqueId }
            .toList()

        val banIds = bans.map { it[BanTable.id].value }

        val notes = if (banIds.isEmpty()) {
            emptyList()
        } else {
            BanNotesTable
                .selectAll()
                .where { BanNotesTable.banId inList banIds }
                .toList()
        }

        val notesByBanId = notes.groupBy { it[BanNotesTable.banId] }

        bans.map { ban ->
            val banId = ban[BanTable.id].value

            ExecutedBan(
                banID = banId,
                playerUuid = ban[BanTable.playerId],
                playerName = ban[BanTable.playerName],
                executer = PunishmentExecution(
                    executorName = ban[BanTable.executorName],
                    executorUuid = ban[BanTable.executorUuid],
                    createdAt = ban[BanTable.createdAt]
                ),
                duration = PunishmentDuration(
                    ban[BanTable.duration].milliseconds
                ),
                reason = ban[BanTable.reason],
                notes = notesByBanId[banId]
                    ?.map { it[BanNotesTable.note] }
                    ?: emptyList()
            )
        }
    }
}