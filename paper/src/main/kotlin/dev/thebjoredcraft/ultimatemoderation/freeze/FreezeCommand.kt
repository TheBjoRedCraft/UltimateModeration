package dev.thebjoredcraft.ultimatemoderation.freeze

import dev.jorel.commandapi.CommandAPICommand
import dev.thebjoredcraft.ultimatemoderation.plugin
import org.incendo.cloud.kotlin.extension.buildAndRegister

fun freezeCommand() {
    plugin.commandManager.buildAndRegister("freeze") {
        literal("#list")
        handler { context ->
            
        }
    }
}

class FreezeCommand(commandName: String) : CommandAPICommand(commandName) {
    init {
        withPermission("ultimatemoderation.command.freeze")
        withSubcommands(FreezeListCommand("list"))
        withSubcommands(FreezeToggleCommand("toggle"))
    }
}