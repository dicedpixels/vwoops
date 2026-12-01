package xyz.dicedpixels.vwoops.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.block.Block;
import xyz.dicedpixels.tessel.command.Messages;
import xyz.dicedpixels.vwoops.Holdables;
import xyz.dicedpixels.vwoops.Holdables.Candidate;
import xyz.dicedpixels.vwoops.config.ConfigHolder;

public final class VwoopsCommand {
    private static final SuggestionProvider<CommandSourceStack> ADDABLE_SUGGESTIONS =
        SuggestionProviders.serverOnly((server, _, builder) -> suggestAddable(server, builder));
    private static final SuggestionProvider<CommandSourceStack> CONFIGURED_SUGGESTIONS = SuggestionProviders.serverOnly(
        (server, _, builder) -> SuggestionContext.suggest(Holdables.collectConfiguredIds(server.registryAccess()), builder));
    private static final SimpleCommandExceptionType ERROR_ADD_ALL_FAILED =
        Messages.errorType("commands.vwoops.add.all.failed", "Nothing to add");
    private static final SimpleCommandExceptionType ERROR_ADD_FAILED =
        Messages.errorType("commands.vwoops.add.failed", "Block is already holdable");
    private static final SimpleCommandExceptionType ERROR_ADD_NOT_IN_TAG =
        Messages.errorType("commands.vwoops.add.failed.not_in_tag", "Block is not in #minecraft:enderman_holdable");
    private static final SimpleCommandExceptionType ERROR_REMOVE_ALL_FAILED =
        Messages.errorType("commands.vwoops.remove.all.failed", "Nothing to remove");
    private static final SimpleCommandExceptionType ERROR_REMOVE_FAILED =
        Messages.errorType("commands.vwoops.remove.failed", "Block is not holdable");

    private VwoopsCommand() {
    }

    private static int add(CommandSourceStack source, Reference<Block> block) throws CommandSyntaxException {
        if (!block.is(BlockTags.ENDERMAN_HOLDABLE)) {
            throw ERROR_ADD_NOT_IN_TAG.create();
        }
        if (!Holdables.add(block)) {
            throw ERROR_ADD_FAILED.create();
        }
        ConfigHolder.save();
        Messages.success(source, "commands.vwoops.add.success", "Endermen can now pick up %s", entry(block));
        return Command.SINGLE_SUCCESS;
    }

    private static int addAll(CommandSourceStack source) throws CommandSyntaxException {
        var count = Holdables.addAll(source.getServer().registryAccess());
        if (count == 0) {
            throw ERROR_ADD_ALL_FAILED.create();
        }
        ConfigHolder.save();
        Messages.success(source, "commands.vwoops.add.all.success", "Added %s holdable blocks", count);
        return count;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> edit(String name,
        SuggestionProvider<CommandSourceStack> suggestions, Command<CommandSourceStack> one,
        Command<CommandSourceStack> all) {
        return Commands.literal(name).then(
            Commands.argument("block", ResourceArgument.resource(Registries.BLOCK)).suggests(suggestions).executes(one))
            .then(Commands.literal("*").executes(all));
    }

    private static Component entry(Reference<Block> block) {
        return block.value().getName().withColor(CommonColors.LIGHT_GRAY).withStyle(
            style -> style.withHoverEvent(new ShowText(Component.literal(block.key().identifier().toString()))));
    }

    private static Component entry(Candidate candidate) {
        return candidate.description().withColor(CommonColors.LIGHT_GRAY).withStyle(
            style -> style.withClickEvent(new ClickEvent.SuggestCommand("/vwoops remove " + candidate.id()))
                .withHoverEvent(new ShowText(Component.literal(candidate.id()))));
    }

    private static int list(CommandSourceStack source) {
        var candidates = Holdables.collectConfigured(source.getServer().registryAccess());
        var result = 0;
        if (!candidates.isEmpty()) {
            Messages.send(source, "commands.vwoops.list.list", "Holdable blocks (%s):", candidates.size());
            var message = Component.empty();
            for (var i = 0; i < candidates.size(); i++) {
                if (i > 0) {
                    message.append(Component.literal(", ").withColor(CommonColors.GRAY));
                }
                message.append(entry(candidates.get(i)));
            }
            source.sendSystemMessage(message);
            result = candidates.size();
        } else {
            Messages.send(source, "commands.vwoops.list.none", "No holdable blocks");
        }
        return result;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("vwoops").requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
            .then(edit("add", ADDABLE_SUGGESTIONS,
                context -> add(context.getSource(), ResourceArgument.getResource(context, "block", Registries.BLOCK)),
                context -> addAll(context.getSource()))).then(edit("remove", CONFIGURED_SUGGESTIONS,
                context -> remove(context.getSource(),
                    ResourceArgument.getResource(context, "block", Registries.BLOCK)),
                context -> removeAll(context.getSource())))
            .then(Commands.literal("list").executes(context -> list(context.getSource()))));
    }

    private static int remove(CommandSourceStack source, Reference<Block> block) throws CommandSyntaxException {
        if (!Holdables.remove(block)) {
            throw ERROR_REMOVE_FAILED.create();
        }
        ConfigHolder.save();
        Messages.success(source, "commands.vwoops.remove.success", "Endermen can no longer pick up %s", entry(block));
        return Command.SINGLE_SUCCESS;
    }

    private static int removeAll(CommandSourceStack source) throws CommandSyntaxException {
        var count = Holdables.clear();
        if (count == 0) {
            throw ERROR_REMOVE_ALL_FAILED.create();
        }
        ConfigHolder.save();
        Messages.success(source, "commands.vwoops.remove.all.success", "Removed %s holdable blocks", count);
        return count;
    }

    private static CompletableFuture<Suggestions> suggestAddable(MinecraftServer server, SuggestionsBuilder builder) {
        return SuggestionContext.suggest(Holdables.collectAddable(server.registryAccess()), builder);
    }
}
