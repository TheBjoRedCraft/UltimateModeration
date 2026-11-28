package dev.thebjoredcraft.ultimatemoderation.punishment.ban

import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration
import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentExecution
import java.time.OffsetDateTime
import java.time.temporal.ChronoUnit
import java.util.*
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

data class ExecutedBan(
    val banID: Long,
    val playerUuid: UUID,
    val playerName: String,
    val executer: PunishmentExecution,
    val duration: PunishmentDuration,
    val reason: String,
    val notes: List<String>
) {
    val remainingDuration: PunishmentDuration
        get() {
            if (duration.duration.isInfinite()) {
                return PunishmentDuration(Duration.INFINITE)
            }

            val expiration =
                executer.createdAt.plus(duration.duration.inWholeMilliseconds, ChronoUnit.MILLIS)
            val remaining = java.time.Duration.between(OffsetDateTime.now(), expiration)
                .toMillis()
                .coerceAtLeast(0)
                .milliseconds

            return PunishmentDuration(remaining)
        }

    data class DurationUpdate(
        val duration: PunishmentDuration,
        val set: Boolean,
        val plus: Boolean
    ) {
        companion object {
            fun fromString(input: String): DurationUpdate {
                val regex = Regex("""([+-]?)(\d+)([dhms])""")
                if (input.equals("permanent", ignoreCase = true)) {
                    return DurationUpdate(
                        duration = PunishmentDuration(Duration.INFINITE),
                        set = true,
                        plus = false
                    )
                }

                val matchResult = regex.matchEntire(input)
                    ?: error("Invalid duration format: $input")

                val (sign, value, unit) = matchResult.destructured
                val durationValue = when (unit) {
                    "d" -> value.toLong().days
                    "h" -> value.toLong().hours
                    "m" -> value.toLong().minutes
                    "s" -> value.toLong().seconds
                    else -> error("Invalid duration unit: $unit")
                }

                return DurationUpdate(
                    duration = PunishmentDuration(durationValue),
                    set = sign.isEmpty(),
                    plus = sign == "+"
                )
            }
        }
    }
}
