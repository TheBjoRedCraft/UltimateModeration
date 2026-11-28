package dev.thebjoredcraft.ultimatemoderation.punishment

import io.papermc.paper.command.brigadier.CommandSourceStack
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import java.time.OffsetDateTime
import java.util.*

data class PunishmentExecution(
    val executorUuid: UUID,
    val executorName: String,
    val createdAt: OffsetDateTime = OffsetDateTime.now()
) {
    val offlinePlayer get() = Bukkit.getOfflinePlayer(executorUuid)
    fun isServer() = executorUuid == EXECUTOR_SERVER

    companion object {
        val EXECUTOR_SERVER = UUID(0L, 0L)

        fun serverExecution() = PunishmentExecution(
            executorUuid = EXECUTOR_SERVER,
            executorName = "Server"
        )

        fun sourceExecution(stack: CommandSourceStack) = if (stack.sender is Player) {
            PunishmentExecution(
                executorUuid = (stack.sender as Player).uniqueId,
                executorName = stack.sender.name
            )
        } else {
            serverExecution()
        }
    }
}
