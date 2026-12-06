package dev.thebjoredcraft.ultimatemoderation.chatlog.command

import dev.thebjoredcraft.ultimatemoderation.chatlog.database.ChatLogRepository
import dev.thebjoredcraft.ultimatemoderation.plugin
import org.bukkit.OfflinePlayer
import org.incendo.cloud.bukkit.parser.OfflinePlayerParser
import org.incendo.cloud.kotlin.coroutines.extension.suspendingHandler
import org.incendo.cloud.kotlin.extension.buildAndRegister

fun chatLogCommand() {
    plugin.commandManager.buildAndRegister("chatlog") {
        permission("ultimatemoderation.command.chatlog")
        required("player", OfflinePlayerParser.offlinePlayerParser())
    }

    plugin.commandManager.buildAndRegister("chatlog") {
        permission("ultimatemoderation.command.chatlog.export")
        required("player", OfflinePlayerParser.offlinePlayerParser())
        literal("#export")

        suspendingHandler { context ->
            val target = context.get<OfflinePlayer>("player")
            val chatLog = ChatLogRepository.getMessages(target.uniqueId)

            if (chatLog.isEmpty()) {
                context.sender().sendRichFailure("${target.name} has no chatlog.")
                return@suspendingHandler
            }

            val content = chatLog.joinToString("\n") { message ->
                "[${message.timestamp}] ${message.senderName}: ${message.message}"
            }
        }
    }
}