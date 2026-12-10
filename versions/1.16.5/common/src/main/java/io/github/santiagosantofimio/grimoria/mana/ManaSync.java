package io.github.santiagosantofimio.grimoria.mana;

import java.util.stream.Collectors;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.network.ManaSyncPayload;
import io.github.santiagosantofimio.grimoria.platform.Services;
import io.github.santiagosantofimio.grimoria.spell.Mastery;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public final class ManaSync {

    private ManaSync() {
    }

    public static void send(ServerPlayer player, ManaPool pool) {
        if (player.connection == null) {
            return;
        }
        Services.NETWORK.sendManaSync(player, new ManaSyncPayload(pool.mana(), GrimoriaConfig.get().manaMax(), GrimoriaConfig.get().manaRegenPerTick(), costs(player), learnedMask(player)));
    }

    public static void send(ServerPlayer player) {
        send(player, ManaStorage.get(player.getLevel()).poolOf(player));
    }

    private static int learnedMask(ServerPlayer player) {
        SpellbookStorage book = SpellbookStorage.get(player.getLevel());
        int mask = 0;
        for (int i = 0; i < Spells.ALL.size(); i++) {
            if (book.isLearned(player, Spells.ALL.get(i).id())) {
                mask |= 1 << i;
            }
        }
        return mask;
    }

    private static List<Integer> costs(ServerPlayer player) {
        SpellbookStorage book = SpellbookStorage.get(player.getLevel());
        return Spells.ALL.stream().map(spell -> cost(book, player, spell)).collect(Collectors.toList());
    }

    private static int cost(SpellbookStorage book, ServerPlayer player, Spell spell) {
        return (int) Math.round(spell.stats().manaCost() * Mastery.costMultiplier(book.level(player, spell.id())) * 10.0);
    }
}
