package dev.thebjoredcraft.ultimatemoderation.punishment.ban.type

import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration
import org.spongepowered.configurate.objectmapping.ConfigSerializable

@ConfigSerializable
data class BanType(
    val id: String,
    val displayname: String,
    val duration: PunishmentDuration
)
