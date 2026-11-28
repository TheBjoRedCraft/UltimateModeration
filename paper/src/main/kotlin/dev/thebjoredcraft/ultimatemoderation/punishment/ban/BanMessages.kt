package dev.thebjoredcraft.ultimatemoderation.punishment.ban

import dev.thebjoredcraft.ultimatemoderation.config.config
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

object BanMessages {
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")

    fun buildBanMessage(executedBan: ExecutedBan): Component =
        MiniMessage.miniMessage().deserialize(
            config.banConfig.banMessage
                .replace("%reason%", executedBan.reason)
                .replace("%duration%", executedBan.duration.asString())
                .replace("%executor%", executedBan.executer.executorName)
                .replace("%remaining%", executedBan.remainingDuration.asString())
                .replace(
                    "%expiration%", executedBan.executer.createdAt.plus(
                        executedBan.duration.duration.inWholeMilliseconds,
                        ChronoUnit.MILLIS
                    ).format(dateTimeFormatter)
                )
                .replace("%created_at%", executedBan.executer.createdAt.format(dateTimeFormatter))
                .replace("%banid%", executedBan.banID.toString())
        )
}