package io.github.santiagosantofimio.grimoria;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.mana.ManaSync;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PlayerJoin {

    private PlayerJoin() {
    }

    public static void handle(ServerPlayer player) {
        ManaSync.send(player);
        if (GrimoriaConfig.get().giveGuideOnFirstJoin() && SpellbookStorage.get(player.getLevel()).claimGuide(player)) {
            ItemStack guide = new ItemStack(ModContent.GRIMOIRE.get());
            if (!player.getInventory().add(guide)) {
                player.drop(guide, false);
            }
            Feedback.success(player, new TranslatableComponent("message.grimoria.welcome"));
        }
    }
}
