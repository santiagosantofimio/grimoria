package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public final class RootsSpell extends Spell {

    private static final int BASE_TICKS = 80;
    private static final int HOLD_AMPLIFIER = 6;

    public RootsSpell() {
        super(SpellDefaults.ROOTS);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        double radius = stats.range();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(radius, 2.0, radius),
                living -> Targeting.canHarm(caster, living) && living.distanceTo(caster) <= radius);
        if (targets.isEmpty()) {
            return CastResult.NO_EFFECT;
        }
        int ticks = (int) (BASE_TICKS * power);
        for (LivingEntity target : targets) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, HOLD_AMPLIFIER));
            target.setDeltaMovement(0.0, Math.min(0.0, target.getDeltaMovement().y), 0.0);
            target.hurtMarked = true;
            level.sendParticles(ParticleTypes.COMPOSTER, target.getX(), target.getY() + 0.3, target.getZ(), 18, 0.4, 0.2, 0.4, 0.0);
        }
        level.playSound(null, caster.blockPosition(), SoundEvents.ROOTS_BREAK, SoundSource.PLAYERS, 2.0F, 0.6F);
        return CastResult.CAST;
    }
}
