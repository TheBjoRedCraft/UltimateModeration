package dev.thebjoredcraft.ultimatemoderation.listener

import dev.thebjoredcraft.ultimatemoderation.freeze.FreezeService
import dev.thebjoredcraft.ultimatemoderation.util.MessageBuilder
import dev.thebjoredcraft.ultimatemoderation.util.MessageCooldown
import net.kyori.adventure.title.Title
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerMoveEvent

object MoveListener : Listener {
    private val cooldowns = MessageCooldown.newInstance()

    @EventHandler
    fun onMove(event: PlayerMoveEvent) {
        if (FreezeService.isFrozen(event.player)) {
            if (event.hasChangedBlock()) {
                event.isCancelled = true
                event.player.freezeTicks = 300

                cooldowns.execute(event.player.uniqueId) {
                    event.player.showTitle(
                        Title.title(
                            MessageBuilder().error("Du bist eingefroren.").build(),
                            MessageBuilder().info("Bitte melde dich bei einem Teammitglied.")
                                .build()
                        )
                    )
                }
            }
        }
    }
}