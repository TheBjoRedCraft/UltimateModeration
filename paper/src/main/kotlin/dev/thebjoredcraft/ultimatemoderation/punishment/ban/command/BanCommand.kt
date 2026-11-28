package dev.thebjoredcraft.ultimatemoderation.punishment.ban.command

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import dev.thebjoredcraft.ultimatemoderation.plugin
import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration
import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentExecution
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.BanMessages
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.argument.BanTypeParser
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.BanRepository
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.type.BanType
import kotlinx.coroutines.withContext
import org.bukkit.OfflinePlayer
import org.incendo.cloud.bukkit.parser.OfflinePlayerParser
import org.incendo.cloud.kotlin.coroutines.extension.suspendingHandler
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.parser.ParserDescriptor
import org.incendo.cloud.parser.standard.StringParser.greedyStringParser
import org.incendo.cloud.parser.standard.StringParser.stringParser
import kotlin.jvm.optionals.getOrNull

fun banCommand() {
    plugin.commandManager.buildAndRegister("ban") {
        permission("ultimatemoderation.command.ban")
        required("player", OfflinePlayerParser.offlinePlayerParser())
        required("type", ParserDescriptor.of(BanTypeParser, BanType::class.java))
        optional("notes", greedyStringParser())

        suspendingHandler { context ->
            val player = context.get<OfflinePlayer>("player")
            val type = context.get<BanType>("type")
            val note = context.optional<String>("notes")

            val banned = BanRepository.execute(
                player, type.duration, type.displayname, mutableListOf<String>().apply {
                    note.getOrNull()?.let {
                        add(it)
                    }
                },
                PunishmentExecution.sourceExecution(context.sender())
            )

            if (banned != null) {
                player.player?.let {
                    withContext(plugin.entityDispatcher(it)) {
                        it.kick(BanMessages.buildBanMessage(banned))
                    }
                }
                context.sender().sendRichSuccess("Banned ${player.name}.")
            } else {
                context.sender().sendRichFailure("${player.name} is already banned.")
            }
        }
    }

    plugin.commandManager.buildAndRegister("ban") {
        permission("ultimatemoderation.command.ban.custom")
        required("player", OfflinePlayerParser.offlinePlayerParser())

        literal("#custom")

        required("duration", stringParser())
        required("reason", greedyStringParser())

        suspendingHandler { context ->
            val player = context.get<OfflinePlayer>("player")
            val duration = PunishmentDuration.fromString(context.get("duration"))
            val reason = context.get<String>("reason")

            val banned = BanRepository.execute(
                player,
                duration,
                reason,
                listOf(),
                PunishmentExecution.sourceExecution(context.sender())
            )

            if (banned != null) {
                player.player?.let {
                    withContext(plugin.entityDispatcher(it)) {
                        it.kick(BanMessages.buildBanMessage(banned))
                    }
                }
                context.sender().sendRichSuccess("Banned ${player.name}.")
            } else {
                context.sender().sendRichFailure("${player.name} is already banned.")
            }
        }
    }
}