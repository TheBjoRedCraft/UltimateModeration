package dev.thebjoredcraft.ultimatemoderation.punishment.ban.command.argument

import dev.thebjoredcraft.ultimatemoderation.config.config
import dev.thebjoredcraft.ultimatemoderation.punishment.ban.type.BanType
import io.papermc.paper.command.brigadier.CommandSourceStack
import org.incendo.cloud.context.CommandContext
import org.incendo.cloud.context.CommandInput
import org.incendo.cloud.parser.ArgumentParseResult
import org.incendo.cloud.parser.ArgumentParser
import org.incendo.cloud.suggestion.SuggestionProvider

object BanTypeParser : ArgumentParser<CommandSourceStack, BanType> {
    override fun parse(
        context: CommandContext<CommandSourceStack>,
        input: CommandInput
    ): ArgumentParseResult<BanType> {
        val id = input.peekString()

        val banType = config.banConfig.banTypes.firstOrNull {
            it.id.equals(id, ignoreCase = true)
        } ?: return ArgumentParseResult.failure(
            IllegalArgumentException("Unknown ban type: $id")
        )

        input.readString()

        return ArgumentParseResult.success(banType)
    }

    override fun suggestionProvider() =
        SuggestionProvider.suggestingStrings<CommandSourceStack>(config.banConfig.banTypes.map { it.id })
}