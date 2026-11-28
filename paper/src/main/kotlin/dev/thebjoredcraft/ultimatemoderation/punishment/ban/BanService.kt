package dev.thebjoredcraft.ultimatemoderation.punishment.ban

import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration
import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentExecution
import org.bukkit.OfflinePlayer

object BanService {
    suspend fun execute(
        player: OfflinePlayer,
        duration: PunishmentDuration,
        reason: String,
        notes: List<String>,
        executor: PunishmentExecution
    ): Boolean {

        return true
    }
}