package dev.thebjoredcraft.ultimatemoderation.punishment.ban.command

import dev.thebjoredcraft.ultimatemoderation.plugin
import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentExecution
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.ExecutedBan
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.BanRepository
import org.bukkit.OfflinePlayer
import org.incendo.cloud.bukkit.parser.OfflinePlayerParser
import org.incendo.cloud.kotlin.coroutines.extension.suspendingHandler
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.parser.standard.StringParser.greedyStringParser
import org.incendo.cloud.parser.standard.StringParser.stringParser

fun banEditCommand() {
    plugin.commandManager.buildAndRegister("banedit") {
        permission("ultimatemoderation.command.banedit.note")
        required("player", OfflinePlayerParser.offlinePlayerParser())

        literal("note")

        required("note", greedyStringParser())

        suspendingHandler { context ->
            val player = context.get<OfflinePlayer>("player")
            val note = context.get<String>("note")

            val added = BanRepository.appendNote(
                player,
                PunishmentExecution.sourceExecution(context.sender()),
                note
            )

            if (added) {
                context.sender().sendRichSuccess("Added note to ${player.name}'s ban.")
            } else {
                context.sender().sendRichFailure("${player.name} is not banned.")
            }
        }
    }

    plugin.commandManager.buildAndRegister("banedit") {
        permission("ultimatemoderation.command.banedit.duration")
        required("player", OfflinePlayerParser.offlinePlayerParser())

        literal("duration")

        required("duration", stringParser())

        suspendingHandler { context ->
            val player = context.get<OfflinePlayer>("player")
            val duration = ExecutedBan.DurationUpdate.fromString(
                context.get("duration")
            )

            val updated = BanRepository.updateDuration(
                player,
                duration,
                PunishmentExecution.sourceExecution(context.sender()),
                null
            )

            if (updated) {
                context.sender().sendRichSuccess("Updated ${player.name}'s ban duration.")
            } else {
                context.sender().sendRichFailure("${player.name} is not banned.")
            }
        }
    }
}