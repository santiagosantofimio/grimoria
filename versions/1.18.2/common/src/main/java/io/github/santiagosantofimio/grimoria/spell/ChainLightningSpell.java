package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.world.damagesource.DamageSource;
import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class ChainLightningSpell extends Spell {

    private static final int MAX_TARGETS = 4;
    private static final double JUMP_RANGE = 6.0;
    private static final float DECAY = 0.75F;

    public ChainLightningSpell() {
        super(SpellDefaults.CHAIN_LIGHTNING);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        Optional<LivingEntity> first = Aim.target(level, caster, stats.range(), living -> Targeting.canHarm(caster, living));
        if (first.isEmpty()) {
            return CastResult.NO_EFFECT;
        }
        Set<LivingEntity> struck = new HashSet<>();
        LivingEntity current = first.get();
        Vec3 from = caster.getEyePosition().add(0.0, -0.3, 0.0);
        float damage = (float) power;
        while (current != null && struck.size() < MAX_TARGETS) {
            struck.add(current);
            Aim.line(level, ParticleTypes.ELECTRIC_SPARK, from, Aim.middle(current));
            current.hurt(DamageSource.indirectMagic(caster, caster), damage);
            from = Aim.middle(current);
            damage *= DECAY;
            LivingEntity origin = current;
            current = level.getEntitiesOfClass(LivingEntity.class, origin.getBoundingBox().inflate(JUMP_RANGE),
                            living -> living.isAlive() && !struck.contains(living) && Targeting.canHarm(caster, living) && origin.hasLineOfSight(living))
                    .stream().min((a, b) -> Double.compare(a.distanceToSqr(origin), b.distanceToSqr(origin))).orElse(null);
        }
        level.playSound(null, caster.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 0.4F, 1.8F);
        return CastResult.CAST;
    }
}
