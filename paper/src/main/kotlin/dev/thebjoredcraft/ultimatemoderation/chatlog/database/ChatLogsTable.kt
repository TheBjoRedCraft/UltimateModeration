package dev.thebjoredcraft.ultimatemoderation.chatlog.database

import dev.thebjoredcraft.railway.database.table.auditable.AuditableLongIdTable
import dev.thebjoredcraft.railway.database.table.column.stringUuid

object ChatLogsTable : AuditableLongIdTable("um_chatlogs") {
    val playerUuid = stringUuid("player_uuid")
    val message = largeText("message")
}