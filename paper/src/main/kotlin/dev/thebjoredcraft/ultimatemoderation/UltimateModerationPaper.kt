package dev.thebjoredcraft.ultimatemoderation

import com.github.shynixn.mccoroutine.bukkit.SuspendingJavaPlugin
import com.github.shynixn.mccoroutine.bukkit.launch
import dev.thebjoredcraft.ultimatemoderation.auth.AuthListener
import dev.thebjoredcraft.ultimatemoderation.database.DatabaseProvider
import dev.thebjoredcraft.ultimatemoderation.discord.DiscordWebsocketService
import dev.thebjoredcraft.ultimatemoderation.listener.DamageListener
import dev.thebjoredcraft.ultimatemoderation.listener.MoveListener
import dev.thebjoredcraft.ultimatemoderation.listener.SwapOffhandListener
import dev.thebjoredcraft.ultimatemoderation.player.PlayerDisconnectListener
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.argument.BanTypeParser
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.banCommand
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.type.BanType
import dev.thebjoredcraft.ultimatemoderation.spectatemode.SpectateModeService
import dev.thebjoredcraft.ultimatemoderation.staffchat.StaffChatListener
import dev.thebjoredcraft.ultimatemoderation.util.Colors
import dev.thebjoredcraft.ultimatemoderation.util.MessageBuilder
import io.leangen.geantyref.TypeToken
import kotlinx.coroutines.runBlocking
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin.getPlugin
import org.incendo.cloud.execution.ExecutionCoordinator
import org.incendo.cloud.paper.PaperCommandManager

val plugin: UltimateModerationPaper get() = getPlugin(UltimateModerationPaper::class.java)

class UltimateModerationPaper : SuspendingJavaPlugin() {
    override fun onEnable() {
        commandManager.parserRegistry()
            .registerParserSupplier(TypeToken.get(BanType::class.java)) { BanTypeParser }

        banCommand()

        Bukkit.getPluginManager().registerEvents(SwapOffhandListener, this)
        Bukkit.getPluginManager().registerEvents(DamageListener, this)
        Bukkit.getPluginManager().registerEvents(MoveListener, this)
        Bukkit.getPluginManager().registerEvents(StaffChatListener, this)
        Bukkit.getPluginManager().registerEvents(AuthListener, this)
        Bukkit.getPluginManager().registerEvents(PlayerDisconnectListener, this)

        SpectateModeService.startTask()
        DiscordWebsocketService.reload()

        plugin.launch {
            DatabaseProvider.connect()

            DatabaseProvider.loadAccounts()
        }
    }

    override fun onDisable() {
        runBlocking {
            DatabaseProvider.saveAccounts()
        }
    }

    suspend fun reload() {
        DatabaseProvider.saveAccounts()
        DatabaseProvider.loadAccounts()

        DiscordWebsocketService.reload()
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