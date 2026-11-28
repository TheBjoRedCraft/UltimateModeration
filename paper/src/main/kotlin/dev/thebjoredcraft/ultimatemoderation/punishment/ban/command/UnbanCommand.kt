package dev.thebjoredcraft.ultimatemoderation.punishment.ban.command

import dev.thebjoredcraft.ultimatemoderation.plugin
import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentExecution
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.BanRepository
import org.bukkit.OfflinePlayer
import org.incendo.cloud.bukkit.parser.OfflinePlayerParser
import org.incendo.cloud.kotlin.coroutines.extension.suspendingHandler
import org.incendo.cloud.kotlin.extension.buildAndRegister
import org.incendo.cloud.parser.standard.StringParser
import kotlin.jvm.optionals.getOrNull

fun unbanCommand() = plugin.commandManager.buildAndRegister("unban") {
    permission("ultimatemoderation.command.unban")
    required("player", OfflinePlayerParser.offlinePlayerParser())
    optional("note", StringParser.greedyStringParser())

    suspendingHandler { context ->
        val player = context.get<OfflinePlayer>("player")
        val note = context.optional<String>("note").getOrNull()

        val unbanned =
            BanRepository.unban(player, PunishmentExecution.sourceExecution(context.sender()), note)

        if (unbanned) {
            context.sender().sendRichSuccess("Unbanned ${player.name}.")
        } else {
            context.sender().sendRichFailure("${player.name} is not banned.")
        }
    }
}