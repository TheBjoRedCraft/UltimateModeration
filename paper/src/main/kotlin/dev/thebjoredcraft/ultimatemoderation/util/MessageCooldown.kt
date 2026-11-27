package dev.thebjoredcraft.ultimatemoderation.util

import com.github.benmanes.caffeine.cache.Caffeine
import com.sksamuel.aedile.core.expireAfterWrite
import java.util.*
import kotlin.time.Duration.Companion.seconds

class MessageCooldown {
    private val cooldowns = Caffeine.newBuilder().expireAfterWrite(1.seconds).build<UUID, Unit>()

    fun trigger(uuid: UUID) = cooldowns.put(uuid, Unit)
    fun test(uuid: UUID): Boolean = cooldowns.getIfPresent(uuid) == null

    fun execute(uuid: UUID, action: () -> Unit) {
        if (test(uuid)) {
            trigger(uuid)
            action()
        }
    }

    companion object {
        fun newInstance() = MessageCooldown()
    }
}