package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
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
        if (target instanceof Wisp wisp && wisp.isFamiliar()) {
            return !wisp.isOwnedBy(caster.getUUID()) && GrimoriaConfig.get().spellsDamagePlayers();
        }
        if (target instanceof Player other) {
            return GrimoriaConfig.get().spellsDamagePlayers() && caster.canHarmPlayer(other);
        }
        return true;
    }
}
