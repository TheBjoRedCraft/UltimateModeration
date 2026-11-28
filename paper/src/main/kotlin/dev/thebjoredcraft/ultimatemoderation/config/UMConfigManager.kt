package dev.thebjoredcraft.ultimatemoderation.config

import dev.thebjoredcraft.railway.config.RailwayConfigFormat
import dev.thebjoredcraft.railway.config.manager.ConfigManager
import dev.thebjoredcraft.railway.config.serializer.RailwayConfigSerializerRegistry
import dev.thebjoredcraft.ultimatemoderation.plugin
import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration

object UMConfigManager {
    val configManager by lazy {
        RailwayConfigSerializerRegistry.register(
            PunishmentDuration::class.java,
            PunishmentDurationSerializer
        )
        ConfigManager.create(
            plugin.dataPath.resolve("config.yml"),
            RailwayConfigFormat.YAML,
            UMConfig()
        )
    }

    fun load() = configManager.load()
    fun reload() = configManager.reload()
}

val config get() = UMConfigManager.configManager.value