package dev.thebjoredcraft.ultimatemoderation.chatlog

import com.github.shynixn.mccoroutine.folia.scope
import dev.thebjoredcraft.kcoms.api.common.corountine.runAtFixedRate
import dev.thebjoredcraft.ultimatemoderation.chatlog.database.ChatLogRepository
import dev.thebjoredcraft.ultimatemoderation.chatlog.type.ChatLogEntry
import dev.thebjoredcraft.ultimatemoderation.plugin
import kotlinx.coroutines.Job
import org.bukkit.entity.Player
import java.time.OffsetDateTime
import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.seconds

object ChatMessageCollector {
    private lateinit var job: Job
    private val messageQueue = ConcurrentHashMap.newKeySet<ChatLogEntry>()

    fun queue(player: Player, message: String, createdAt: OffsetDateTime) {
        messageQueue.add(
            ChatLogEntry(
                createdAt = createdAt,
                senderName = player.name,
                senderUuid = player.uniqueId,
                message = message
            )
        )
    }

    fun getAll() = messageQueue.toList()

    fun startPush() {
        job = plugin.scope.runAtFixedRate(5.seconds) {
            val messages = messageQueue.toList()

            if (messages.isEmpty()) {
                return@runAtFixedRate
            }

            ChatLogRepository.batchSaveMessages(messages)
            messageQueue.removeAll(messages.toSet())
        }
    }

    suspend fun stopPush() {
        job.cancel()
        job.join()
    }
}
