package dev.thebjoredcraft.ultimatemoderation

import com.github.shynixn.mccoroutine.folia.SuspendingJavaPlugin
import dev.thebjoredcraft.railway.database.DatabaseConnection
import dev.thebjoredcraft.ultimatemoderation.chatlog.ChatLogListener
import dev.thebjoredcraft.ultimatemoderation.chatlog.ChatMessageCollector
import dev.thebjoredcraft.ultimatemoderation.chatlog.command.chatLogCommand
import dev.thebjoredcraft.ultimatemoderation.chatlog.database.ChatLogsTable
import dev.thebjoredcraft.ultimatemoderation.config.UMConfigManager
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.argument.BanTypeParser
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.banCommand
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.banEditCommand
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.unbanCommand
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.table.BanNotesTable
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.database.table.BanTable
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.listener.BanListener
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.type.BanType
import dev.thebjoredcraft.ultimatemoderation.util.Colors
import dev.thebjoredcraft.ultimatemoderation.util.MessageBuilder
import io.leangen.geantyref.TypeToken
import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin.getPlugin
import org.incendo.cloud.execution.ExecutionCoordinator
import org.incendo.cloud.paper.PaperCommandManager
import org.jetbrains.exposed.v1.r2dbc.SchemaUtils
import org.jetbrains.exposed.v1.r2dbc.transactions.suspendTransaction

val plugin get() = getPlugin(UltimateModerationPaper::class.java)

class UltimateModerationPaper : SuspendingJavaPlugin() {
    lateinit var commandManager: PaperCommandManager<CommandSourceStack>

    override suspend fun onLoadAsync() {
        UMConfigManager.load()
    }

    override suspend fun onEnableAsync() {
        commandManager = PaperCommandManager.builder()
            .executionCoordinator(ExecutionCoordinator.asyncCoordinator())
            .buildOnEnable(this)
        commandManager.parserRegistry()
            .registerParserSupplier(TypeToken.get(BanType::class.java)) { BanTypeParser }

        banCommand()
        banEditCommand()
        unbanCommand()
        chatLogCommand()

        Bukkit.getPluginManager().registerEvents(BanListener, this)
        Bukkit.getPluginManager().registerEvents(ChatLogListener, this)

        DatabaseConnection.create(plugin.dataPath)

        suspendTransaction {
            SchemaUtils.create(BanTable, BanNotesTable, ChatLogsTable)
        }

        ChatMessageCollector.startPush()
    }

    override suspend fun onDisableAsync() {
        ChatMessageCollector.stopPush()
        DatabaseConnection.disconnect()
    }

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