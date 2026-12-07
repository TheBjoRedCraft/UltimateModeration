package dev.thebjoredcraft.ultimatemoderation.chatlog.command

import dev.thebjoredcraft.kcoms.api.common.text.scheme.Colors
import dev.thebjoredcraft.kcoms.api.common.text.sendText
import dev.thebjoredcraft.ultimatemoderation.chatlog.ChatLogExporter
import dev.thebjoredcraft.ultimatemoderation.chatlog.database.ChatLogRepository
import dev.thebjoredcraft.ultimatemoderation.plugin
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
            val chatLog = ChatLogRepository.getMessages(target.uniqueId, 50)

            if (chatLog.isEmpty()) {
                context.sender().sender.sendText {
                    error("${target.name} has no chatlog.")
                }
                return@suspendingHandler
            }

            context.sender().sender.sendText {
                primary("Chatlog for ")
                colored<Colors.Highlight>(target.name ?: target.uniqueId.toString())
                primary(":")

                chatLog.forEach {
                    appendNewline()
                    primary("[${it.createdAt.format(formatter)}] ")
                    colored<Colors.Highlight>(it.senderName)
                    secondary(": ${it.message}")
                }
            }
        }
    }

    plugin.commandManager.buildAndRegister("chatlog") {
        permission("ultimatemoderation.command.chatlog.export")
        required("player", OfflinePlayerParser.offlinePlayerParser())
        literal("#export")

        suspendingHandler { context ->
            val target = context.get<OfflinePlayer>("player")
            val chatLog = ChatLogRepository.getMessages(target.uniqueId)

            if (chatLog.isEmpty()) {
                context.sender().sender.sendText {
                    error("${target.name} has no chatlog.")
                }
                return@suspendingHandler
            }

            val content = chatLog.joinToString("\n") { entry ->
                "[${entry.createdAt.format(formatter)}] ${entry.senderName}: ${entry.message}"
            }

            val link = ChatLogExporter.upload(content)
            context.sender().sender.sendText {
                primary("View chatlog for ")
                colored<Colors.Highlight>(target.name ?: target.uniqueId.toString())
                primary(" here: ")
                secondary(link) {
                    clickOpensUrl(link)
                }
            }
        }
    }
}