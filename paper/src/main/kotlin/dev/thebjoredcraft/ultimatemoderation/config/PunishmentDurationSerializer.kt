package dev.thebjoredcraft.ultimatemoderation.config

import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration
import org.spongepowered.configurate.ConfigurationNode
import org.spongepowered.configurate.serialize.SerializationException
import org.spongepowered.configurate.serialize.TypeSerializer
import java.lang.reflect.Type

object PunishmentDurationSerializer : TypeSerializer<PunishmentDuration> {
    override fun deserialize(
        type: Type,
        node: ConfigurationNode
    ): PunishmentDuration {
        val value = node.string
            ?: throw SerializationException("Expected a string for PunishmentDuration")

        return try {
            PunishmentDuration.fromString(value)
        } catch (_: Exception) {
            error("Invalid PunishmentDuration: $value")
        }
    }

    override fun serialize(
        type: Type,
        obj: PunishmentDuration?,
        node: ConfigurationNode
    ) {
        node.set(obj?.asString())
    }
}