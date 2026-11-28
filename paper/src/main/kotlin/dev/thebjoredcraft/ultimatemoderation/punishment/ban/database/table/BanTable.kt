package dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.table

import dev.thebjoredcraft.railway.database.table.auditable.AuditableLongIdTable
import dev.thebjoredcraft.railway.database.table.column.stringUuid
import dev.thebjoredcraft.railway.database.table.column.time.offsetDateTime

object BanTable : AuditableLongIdTable("um_bans") {
    val playerId = stringUuid("player_uuid")
    val playerName = varchar("player_name", 16)
    val executorName = varchar("executor_name", 16)
    val executorUuid = stringUuid("executor_uuid")
    val duration = long("duration_millis")
    val reason = varchar("reason", 255)
    val unbannedByUuid = stringUuid("unbanned_by_uuid").nullable()
    val unbannedByName = varchar("unbanned_by_name", 16).nullable()
    val unbannedAt = offsetDateTime("unbanned_at").nullable()
}