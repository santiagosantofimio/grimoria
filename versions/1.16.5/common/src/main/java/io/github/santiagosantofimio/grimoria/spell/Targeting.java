package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class Targeting {

    private Targeting() {
    }

    public static boolean canHarm(ServerPlayer caster, Entity target) {
        if (target == caster || !(target instanceof LivingEntity) || target.isSpectator()) {
            return false;
        }
        if (target instanceof Player) {
            return GrimoriaConfig.get().spellsDamagePlayers() && caster.canHarmPlayer((Player) target);
        }
        return true;
    }
}
