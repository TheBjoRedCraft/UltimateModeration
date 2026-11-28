package dev.thebjoredcraft.ultimatemoderation.config

import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.type.BanType
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import kotlin.time.Duration.Companion.days

@ConfigSerializable
data class UMConfig(
    val banConfig: BanConfig = BanConfig()
) {
    @ConfigSerializable
    data class BanConfig(
        val banTypes: List<BanType> = listOf(
            BanType(
                id = "hacking",
                displayname = "Cheating",
                duration = PunishmentDuration(7.days)
            ),
            BanType(
                id = "chat",
                displayname = "Hate speech",
                duration = PunishmentDuration(3.days)
            ),
            BanType(
                id = "exploiting",
                displayname = "Exploiting",
                duration = PunishmentDuration(30.days)
            )
        ),
        val banMessage: String = "<br><red><b>YOU HAVE BEEN BANNED FROM THIS SERVER</b><br><br>Due to a violation of the server guidelines, you have been<br>blocked from accessing this server.<br><br><red>Reason: %reason%<br><br><gray>Date: %created_at%<br>Expiration: %expiration% (in %remaining%)<br><br><br><white>If you believe this is a mistake, <br>please open an ban appeal in our discord <gray>(%banid%)<br><br><white>discord.gg/myserver"
    )
}
