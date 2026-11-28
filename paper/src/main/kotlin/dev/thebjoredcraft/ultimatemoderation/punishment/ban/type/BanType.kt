package dev.thebjoredcraft.ultimatemoderation.punishment.ban.type

import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration

data class BanType(
    val id: String,
    val displayname: String,
    val duration: PunishmentDuration
)
