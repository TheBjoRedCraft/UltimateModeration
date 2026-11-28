package dev.thebjoredcraft.ultimatemoderation.punishment

import org.spongepowered.configurate.objectmapping.ConfigSerializable
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

@ConfigSerializable
data class PunishmentDuration(
    val duration: Duration
) {
    fun asString(): String {
        if (duration.isInfinite()) {
            return "Permanent"
        }

        val days = duration.inWholeDays
        val hours = duration.inWholeHours % 24
        val minutes = duration.inWholeMinutes % 60
        val seconds = duration.inWholeSeconds % 60

        return buildString {
            if (days > 0) append("${days}d ")
            if (hours > 0) append("${hours}h ")
            if (minutes > 0) append("${minutes}m ")
            if (seconds > 0) append("${seconds}s")
        }.trim()
    }

    companion object {
        private val regex = """(\d+)([dhms])""".toRegex()

        fun fromString(durationString: String): PunishmentDuration {
            if (durationString.equals("permanent", ignoreCase = true)) {
                return PunishmentDuration(Duration.INFINITE)
            }

            var totalDuration = Duration.ZERO

            regex.findAll(durationString).forEach { matchResult ->
                val (value, unit) = matchResult.destructured
                val durationValue = value.toLong()

                totalDuration += when (unit) {
                    "d" -> durationValue.days
                    "h" -> durationValue.hours
                    "m" -> durationValue.minutes
                    "s" -> durationValue.seconds
                    else -> error("Invalid duration unit: $unit")
                }
            }

            return PunishmentDuration(totalDuration)
        }
    }
}
