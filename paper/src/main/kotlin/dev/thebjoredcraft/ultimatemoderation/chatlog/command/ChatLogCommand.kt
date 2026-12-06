package dev.thebjoredcraft.ultimatemoderation.chatlog.command

import dev.thebjoredcraft.ultimatemoderation.chatlog.ChatLogExporter
import dev.thebjoredcraft.ultimatemoderation.chatlog.database.ChatLogRepository
import dev.thebjoredcraft.ultimatemoderation.plugin
import dev.thebjoredcraft.ultimatemoderation.util.PREFIX
import org.bukkit.OfflinePlayer
import org.incendo.cloud.bukkit.parser.OfflinePlayerParser
import org.incendo.cloud.kotlin.coroutines.extension.suspendingHandler
import org.incendo.cloud.kotlin.extension.buildAndRegister
import java.time.format.DateTimeFormatter

private val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")

fun chatLogCommand() {
    plugin.commandManager.buildAndRegister("chatlog") {
        permission("ultimatemoderation.command.chatlog")
        required("player", OfflinePlayerParser.offlinePlayerParser())

        suspendingHandler { context ->
            val target = context.get<OfflinePlayer>("player")
            val chatLog = ChatLogRepository.getAllMessages(target.uniqueId, 50)

            if (chatLog.isEmpty()) {
                context.sender().sender.sendRichMessage("$PREFIX <red>${target.name} has no chatlog.")
                return@suspendingHandler
            }

            context.sender()
                .sender.sendRichMessage(
                    "$PREFIX Chatlog for ${target.name}:\n" + chatLog.joinToString(
                        "\n$PREFIX "
                    ) { entry ->
                        "[${entry.createdAt.format(formatter)}] ${entry.senderName}: ${entry.message}"
                    })
        }
    }

    plugin.commandManager.buildAndRegister("chatlog") {
        permission("ultimatemoderation.command.chatlog.export")
        required("player", OfflinePlayerParser.offlinePlayerParser())
        literal("#export")

        suspendingHandler { context ->
            val target = context.get<OfflinePlayer>("player")
            val chatLog = ChatLogRepository.getAllMessages(target.uniqueId)

            if (chatLog.isEmpty()) {
                context.sender().sender.sendRichMessage("$PREFIX <red>${target.name} has no chatlog.")
                return@suspendingHandler
            }

            val content = chatLog.joinToString("\n") { entry ->
                "[${entry.createdAt.format(formatter)}] ${entry.senderName}: ${entry.message}"
            }

            val link = ChatLogExporter.upload(content)
            context.sender().sender.sendRichMessage("$PREFIX View chatlog for ${target.name} here: <click:open_url:'$link'>$link</click>")
        }
    }
}