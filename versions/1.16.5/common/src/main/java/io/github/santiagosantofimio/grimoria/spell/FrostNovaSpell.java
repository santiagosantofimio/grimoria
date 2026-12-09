package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.world.damagesource.DamageSource;
import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

public final class FrostNovaSpell extends Spell {

    private static final int BASE_SLOW_TICKS = 100;
    private static final int RING_POINTS = 32;
    private static final float DAMAGE = 2.0F;

    public FrostNovaSpell() {
        super(SpellDefaults.FROST_NOVA);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        double radius = stats.range();
        AABB area = caster.getBoundingBox().inflate(radius, 2.0, radius);
        int slowTicks = (int) (BASE_SLOW_TICKS * power);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, entity -> Targeting.canHarm(caster, entity))) {
            if (target.distanceTo(caster) <= radius) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, slowTicks, 1));
                target.hurt(DamageSource.indirectMagic(caster, caster), DAMAGE);
            }
        }
        for (int i = 0; i < RING_POINTS; i++) {
            double angle = 2.0 * Math.PI * i / RING_POINTS;
            level.sendParticles(ParticleTypes.ITEM_SNOWBALL, caster.getX() + Math.cos(angle) * radius, caster.getY() + 0.2, caster.getZ() + Math.sin(angle) * radius, 1, 0.0, 0.1, 0.0, 0.02);
        }
        level.playSound(null, caster.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
        return CastResult.CAST;
    }
}
