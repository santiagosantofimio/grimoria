package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.world.entity.EntitySpawnReason;
import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public final class FamiliarSpell extends Spell {

    private static final int BASE_TICKS = 600;
    private static final double SEARCH_RADIUS = 48.0;

    public FamiliarSpell() {
        super(SpellDefaults.FAMILIAR);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        boolean alreadyOut = !level.getEntitiesOfClass(Wisp.class, caster.getBoundingBox().inflate(SEARCH_RADIUS),
                wisp -> wisp.isAlive() && wisp.isOwnedBy(caster.getUUID())).isEmpty();
        Wisp wisp = alreadyOut ? null : ModEntities.WISP.get().create(level, EntitySpawnReason.MOB_SUMMONED);
        if (wisp == null) {
            return CastResult.NO_EFFECT;
        }
        wisp.snapTo(caster.getX(), caster.getEyeY() + 0.3, caster.getZ(), caster.getYRot(), 0.0F);
        wisp.bind(caster.getUUID(), (int) (BASE_TICKS * power));
        level.addFreshEntity(wisp);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, wisp.getX(), wisp.getY(), wisp.getZ(), 16, 0.3, 0.3, 0.3, 0.02);
        level.playSound(null, caster.blockPosition(), SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.PLAYERS, 1.0F, 1.2F);
        return CastResult.CAST;
    }
}
