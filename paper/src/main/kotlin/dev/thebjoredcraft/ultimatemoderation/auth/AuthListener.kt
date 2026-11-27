package dev.thebjoredcraft.ultimatemoderation.auth

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent

object AuthListener : Listener {
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        AuthController.logout(event.player)
    }
}