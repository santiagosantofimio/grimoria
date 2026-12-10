package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;

public final class MagnetSpell extends Spell {

    private static final int MAX_PULLED = 64;

    public MagnetSpell() {
        super(SpellDefaults.MAGNET);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        List<Entity> loot = level.getEntities(caster, caster.getBoundingBox().inflate(stats.range() * power),
                entity -> entity.isAlive() && (entity instanceof ItemEntity || entity instanceof ExperienceOrb));
        if (loot.isEmpty()) {
            return CastResult.NO_EFFECT;
        }
        loot.stream().limit(MAX_PULLED).forEach(entity -> {
            Aim.line(level, ParticleTypes.ENCHANT, entity.position(), Aim.middle(caster));
            entity.teleportTo(caster.getX(), caster.getY() + 0.2, caster.getZ());
            if (entity instanceof ItemEntity) {
                ItemEntity item = (ItemEntity) entity;
                item.setNoPickUpDelay();
            }
        });
        level.playSound(null, caster.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.8F, 1.8F);
        return CastResult.CAST;
    }
}
