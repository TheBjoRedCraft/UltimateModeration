package dev.thebjoredcraft.ultimatemoderation.punishment.ban.database

import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration
import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentExecution
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.ExecutedBan
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.table.BanNotesTable
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.table.BanTable
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.toList
import org.bukkit.OfflinePlayer
import org.jetbrains.exposed.v1.core.*
import org.jetbrains.exposed.v1.r2dbc.batchInsert
import org.jetbrains.exposed.v1.r2dbc.insertAndGetId
import org.jetbrains.exposed.v1.r2dbc.selectAll
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction
import org.jetbrains.exposed.v1.r2dbc.update
import java.util.*
import kotlin.time.Duration.Companion.milliseconds

object BanRepository {
    suspend fun execute(
        player: OfflinePlayer,
        duration: PunishmentDuration,
        reason: String,
        notes: List<String>,
        executor: PunishmentExecution
    ) = suspendTransaction {
        if (BanTable.selectAll()
                .where { BanTable.playerId eq player.uniqueId and BanTable.unbannedAt.isNull() }
                .firstOrNull() != null
        ) {
            return@suspendTransaction null
        }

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

        return@suspendTransaction ExecutedBan(
            banID = banId,
            playerUuid = player.uniqueId,
            playerName = player.name ?: "Unknown",
            executer = executor,
            duration = duration,
            reason = reason,
            notes = notes
        )
    }

    suspend fun findActiveBan(playerUuid: UUID): ExecutedBan? = suspendTransaction {
        val ban = BanTable
            .selectAll()
            .where { BanTable.playerId eq playerUuid and BanTable.unbannedAt.isNull() }
            .orderBy(BanTable.createdAt, SortOrder.DESC)
            .limit(1)
            .firstOrNull() ?: return@suspendTransaction null

        val notes = BanNotesTable
            .selectAll()
            .where { BanNotesTable.banId eq ban[BanTable.id].value }
            .toList()

        return@suspendTransaction ExecutedBan(
            banID = ban[BanTable.id].value,
            playerUuid = ban[BanTable.playerId],
            playerName = ban[BanTable.playerName],
            executer = PunishmentExecution(
                executorName = ban[BanTable.executorName],
                executorUuid = ban[BanTable.executorUuid],
                createdAt = ban[BanTable.createdAt]
            ),
            duration = PunishmentDuration(ban[BanTable.duration].milliseconds),
            reason = ban[BanTable.reason],
            notes = notes.map { it[BanNotesTable.note] }
        )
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

    suspend fun appendNote(player: OfflinePlayer, executor: PunishmentExecution, note: String) =
        suspendTransaction {
            val ban = BanTable
                .selectAll()
                .where { BanTable.playerId eq player.uniqueId and BanTable.unbannedAt.isNull() }
                .orderBy(BanTable.createdAt, SortOrder.DESC)
                .limit(1)
                .firstOrNull() ?: return@suspendTransaction false

            BanNotesTable.insertAndGetId {
                it[banId] = ban[BanTable.id].value
                it[creatorUuid] = executor.executorUuid
                it[creatorName] = executor.executorName
                it[this.note] = note
            }

            return@suspendTransaction true
        }

    suspend fun updateDuration(
        player: OfflinePlayer,
        duration: ExecutedBan.DurationUpdate,
        executor: PunishmentExecution,
        note: String?
    ) = suspendTransaction {
        val ban = BanTable
            .selectAll()
            .where { BanTable.playerId eq player.uniqueId and BanTable.unbannedAt.isNull() }
            .orderBy(BanTable.createdAt, SortOrder.DESC)
            .limit(1)
            .firstOrNull() ?: return@suspendTransaction false

        val newDuration = when {
            duration.set -> duration.duration.duration
            duration.plus -> ban[BanTable.duration].milliseconds + duration.duration.duration
            else -> ban[BanTable.duration].milliseconds - duration.duration.duration
        }

        BanTable.update({ BanTable.id eq ban[BanTable.id] }) {
            it[this.duration] = newDuration.inWholeMilliseconds
        }

        return@suspendTransaction appendNote(
            player,
            executor,
            buildString {
                append("Updated duration ${if (duration.set) "to" else if (duration.plus) "by +" else "by -"} ${duration.duration.asString()}")

                if (note != null) {
                    append(": $note")
                }
            }
        )
    }

    suspend fun unban(player: OfflinePlayer, execution: PunishmentExecution, note: String?) =
        suspendTransaction {
            val ban = BanTable
                .selectAll()
                .where { BanTable.playerId eq player.uniqueId and BanTable.unbannedAt.isNull() }
                .orderBy(BanTable.createdAt, SortOrder.DESC)
                .limit(1)
                .firstOrNull() ?: return@suspendTransaction false

            BanTable.update({ BanTable.id eq ban[BanTable.id] }) {
                it[unbannedByUuid] = execution.executorUuid
                it[unbannedByName] = execution.executorName
                it[unbannedAt] = execution.createdAt
            }


            if (note != null) {
                BanNotesTable.insertAndGetId {
                    it[banId] = ban[BanTable.id].value
                    it[creatorUuid] = execution.executorUuid
                    it[creatorName] = execution.executorName
                    it[this.note] = "Unbanned: $note"
                }
            }

            return@suspendTransaction true
        }
}