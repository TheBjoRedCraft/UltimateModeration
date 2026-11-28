package dev.thebjoredcraft.ultimatemoderation.punishment.ban

import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration
import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentExecution
import java.util.*

data class ExecutedBan(
    val banID: Long,
    val playerUuid: UUID,
    val playerName: String,
    val executer: PunishmentExecution,
    val duration: PunishmentDuration,
    val reason: String,
    val notes: List<String>
)
