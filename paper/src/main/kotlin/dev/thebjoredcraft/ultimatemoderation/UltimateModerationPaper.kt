package dev.thebjoredcraft.ultimatemoderation

import com.github.shynixn.mccoroutine.bukkit.SuspendingJavaPlugin
import dev.thebjoredcraft.railway.database.DatabaseConnection
import dev.thebjoredcraft.ultimatemoderation.listener.DamageListener
import dev.thebjoredcraft.ultimatemoderation.listener.MoveListener
import dev.thebjoredcraft.ultimatemoderation.listener.SwapOffhandListener
import dev.thebjoredcraft.ultimatemoderation.player.PlayerDisconnectListener
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.argument.BanTypeParser
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.banCommand
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.banEditCommand
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.unbanCommand
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.type.BanType
import dev.thebjoredcraft.ultimatemoderation.spectatemode.SpectateModeService
import dev.thebjoredcraft.ultimatemoderation.staffchat.StaffChatListener
import dev.thebjoredcraft.ultimatemoderation.util.Colors
import dev.thebjoredcraft.ultimatemoderation.util.MessageBuilder
import io.leangen.geantyref.TypeToken
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin.getPlugin
import org.incendo.cloud.execution.ExecutionCoordinator
import org.incendo.cloud.paper.PaperCommandManager

val plugin: UltimateModerationPaper get() = getPlugin(UltimateModerationPaper::class.java)

class UltimateModerationPaper : SuspendingJavaPlugin() {
    override suspend fun onEnableAsync() {
        commandManager.parserRegistry()
            .registerParserSupplier(TypeToken.get(BanType::class.java)) { BanTypeParser }

        banCommand()
        banEditCommand()
        unbanCommand()

        DatabaseConnection.create(plugin.dataPath)

        Bukkit.getPluginManager().registerEvents(SwapOffhandListener, this)
        Bukkit.getPluginManager().registerEvents(DamageListener, this)
        Bukkit.getPluginManager().registerEvents(MoveListener, this)
        Bukkit.getPluginManager().registerEvents(StaffChatListener, this)
        Bukkit.getPluginManager().registerEvents(PlayerDisconnectListener, this)

        SpectateModeService.startTask()
    }

    override suspend fun onDisableAsync() {
        DatabaseConnection.disconnect()
    }

    val commandManager = PaperCommandManager.builder()
        .executionCoordinator(ExecutionCoordinator.asyncCoordinator())
        .buildOnEnable(this)

    companion object {
        fun send(messageBuilder: MessageBuilder, vararg players: Player) {
            players.forEach { player -> player.sendMessage(Colors.PREFIX.append(messageBuilder.build())) }
        }

        fun disable(reason: String) {
            Bukkit.getConsoleSender()
                .sendMessage(MessageBuilder().withPrefix().error(reason).build())
            Bukkit.getPluginManager().disablePlugin(plugin)
        }
    }
}