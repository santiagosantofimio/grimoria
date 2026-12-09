package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.item.WandTier;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class SpellCaster {

    public static final int FAILED = -1;

    private SpellCaster() {
    }

    public static int tryCast(ServerPlayer player, ServerLevel level, Spell spell, WandTier tier) {
        SpellbookStorage book = SpellbookStorage.get(level);
        if (!book.isLearned(player, spell.id())) {
            player.displayClientMessage(new TranslatableComponent("message.grimoria.not_learned", spell.displayName()), true);
            return FAILED;
        }
        SpellStats stats = spell.stats();
        int masteryLevel = book.level(player, spell.id());
        double cost = stats.manaCost() * tier.costMultiplier() * Mastery.costMultiplier(masteryLevel);
        ManaPool pool = ManaStorage.get(level).poolOf(player);
        if (pool.mana() < cost) {
            player.displayClientMessage(new TranslatableComponent("message.grimoria.no_mana", spell.displayName(), (int) Math.ceil(cost), (int) pool.mana()), true);
            return FAILED;
        }
        double power = stats.power() * tier.powerMultiplier() * Mastery.powerMultiplier(masteryLevel);
        CastResult result = spell.cast(player, level, power, stats);
        if (result == CastResult.NO_EFFECT) {
            player.displayClientMessage(new TranslatableComponent("message.grimoria.no_effect", spell.displayName()), true);
            return FAILED;
        }
        pool.trySpend(cost, level.getGameTime());
        int uses = book.addUse(player, spell.id());
        int newLevel = Mastery.levelFor(uses);
        if (newLevel > masteryLevel) {
            player.displayClientMessage(new TranslatableComponent("message.grimoria.mastery_up", spell.displayName(), newLevel), false);
        }
        ManaSync.send(player, pool);
        return Math.max(1, (int) Math.round(stats.cooldownTicks() * tier.cooldownMultiplier()));
    }
}
