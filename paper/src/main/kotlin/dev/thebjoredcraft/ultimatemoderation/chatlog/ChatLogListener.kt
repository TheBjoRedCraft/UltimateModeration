package dev.thebjoredcraft.ultimatemoderation.chatlog

import io.papermc.paper.event.player.AsyncChatEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

object ChatLogListener : Listener {
    @EventHandler
    fun onAsyncChat(event: AsyncChatEvent) {
        ChatMessageCollector.queue(event.player.uniqueId, event.signedMessage().message())
    }
}