package dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.table

import dev.thebjoredcraft.railway.database.table.auditable.AuditableLongIdTable
import dev.thebjoredcraft.railway.database.table.column.stringUuid

object BanNotesTable : AuditableLongIdTable("um_ban_notes") {
    val banId = long("ban_id").references(BanTable.id)
    val creatorUuid = stringUuid("creator_uuid")
    val creatorName = varchar("creator_name", 16)
    val note = largeText("note")
}