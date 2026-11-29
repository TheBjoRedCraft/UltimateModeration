package dev.thebjoredcraft.ultimatemoderation.punishment.ban.command

import dev.thebjoredcraft.ultimatemoderation.plugin
import org.incendo.cloud.bukkit.parser.OfflinePlayerParser
import org.incendo.cloud.kotlin.extension.buildAndRegister

fun banLogCommand() = plugin.commandManager.buildAndRegister("banlog") {
    permission("ultimatemoderation.command.banlog")
    required("player", OfflinePlayerParser.offlinePlayerParser())
}