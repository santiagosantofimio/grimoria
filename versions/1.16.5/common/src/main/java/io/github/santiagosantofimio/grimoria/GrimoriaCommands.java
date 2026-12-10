package io.github.santiagosantofimio.grimoria;

import net.minecraft.network.chat.TranslatableComponent;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

public final class GrimoriaCommands {

    private GrimoriaCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("grimoria")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("reload").executes(GrimoriaCommands::reload))
                .then(Commands.literal("learn")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("spell", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(Spells.ALL.stream().map(Spell::id), builder))
                                        .executes(context -> change(context, true)))))
                .then(Commands.literal("forget")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("spell", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(Spells.ALL.stream().map(Spell::id), builder))
                                        .executes(context -> change(context, false))))));
    }

    private static int reload(CommandContext<CommandSourceStack> context) {
        GrimoriaConfig.load();
        context.getSource().sendSuccess(new TranslatableComponent("commands.grimoria.reload"), true);
        return 1;
    }

    private static int change(CommandContext<CommandSourceStack> context, boolean learn) throws CommandSyntaxException {
        String spellId = StringArgumentType.getString(context, "spell");
        Optional<Spell> spell = Spells.byId(spellId);
        if (!spell.isPresent()) {
            context.getSource().sendFailure(new TranslatableComponent("commands.grimoria.unknown_spell", spellId));
            return 0;
        }
        int changed = 0;
        for (ServerPlayer player : EntityArgument.getPlayers(context, "targets")) {
            SpellbookStorage book = SpellbookStorage.get(player.getLevel());
            boolean result = learn ? book.learn(player, spellId) : book.forget(player, spellId);
            if (result) {
                ManaSync.send(player);
                changed++;
                String key = learn ? "commands.grimoria.learned" : "commands.grimoria.forgot";
                context.getSource().sendSuccess(new TranslatableComponent(key, player.getDisplayName(), spell.get().displayName()), true);
            }
        }
        return changed;
    }
}
