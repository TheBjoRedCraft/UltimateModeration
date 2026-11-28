package dev.thebjoredcraft.ultimatemoderation.punishment.ban

import net.kyori.adventure.text.minimessage.MiniMessage

object BanMessages {
    fun buildBanMessage(executedBan: ExecutedBan) =
        MiniMessage.miniMessage().deserialize("<red>You have been banned from this server.")
}