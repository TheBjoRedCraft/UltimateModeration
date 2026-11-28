package dev.thebjoredcraft.ultimatemoderation.punishment.ban.listener

import dev.thebjoredcraft.ultimatemoderation.punishment.ban.BanMessages
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.BanRepository
import kotlinx.coroutines.runBlocking
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.AsyncPlayerPreLoginEvent

object BanListener : Listener {
    @EventHandler
    fun onPlayerPreLogin(event: AsyncPlayerPreLoginEvent) {
        runBlocking {
            val activeBan = BanRepository.findActiveBan(event.uniqueId)

            if (activeBan != null) {
                event.disallow(
                    AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                    BanMessages.buildBanMessage(activeBan)
                )
            }
        }
    }
}