package dev.thebjoredcraft.ultimatemoderation.chatlog

import io.papermc.paper.event.player.AsyncChatEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import java.time.OffsetDateTime

object ChatLogListener : Listener {
    @EventHandler
    fun onAsyncChat(event: AsyncChatEvent) {
        ChatMessageCollector.queue(
            event.player,
            event.signedMessage().message(),
            OffsetDateTime.now()
        )
    }
}