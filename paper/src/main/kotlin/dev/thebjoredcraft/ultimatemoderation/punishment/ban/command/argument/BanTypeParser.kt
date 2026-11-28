package dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.argument

import dev.thebjoredcraft.ultimatemoderation.punishment.PunishmentDuration
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.type.BanType
import io.papermc.paper.command.brigadier.CommandSourceStack
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput
import org.incendo.cloud.parser.ArgumentParseResult
import org.incendo.cloud.parser.ArgumentParser
import org.incendo.cloud.suggestion.SuggestionProvider
import kotlin.time.Duration.Companion.days

private val banTypes = listOf(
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
)

object BanTypeParser : ArgumentParser<CommandSourceStack, BanType> {
    override fun parse(
        context: CommandContext<CommandSourceStack>,
        input: CommandInput
    ): ArgumentParseResult<BanType> {
        val id = input.peekString()

        val banType = banTypes.firstOrNull {
            it.id.equals(id, ignoreCase = true)
        } ?: return ArgumentParseResult.failure(
            IllegalArgumentException("Unknown ban type: $id")
        )

        input.readString()

        return ArgumentParseResult.success(banType)
    }

    override fun suggestionProvider() =
        SuggestionProvider.suggestingStrings<CommandSourceStack>(banTypes.map { it.id })
}