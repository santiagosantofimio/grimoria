package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class GustSpell extends Spell {

    private static final double CONE_COSINE = 0.7;
    private static final double PUSH_STRENGTH = 1.4;
    private static final double LIFT = 0.35;

    public GustSpell() {
        super(SpellDefaults.GUST);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        Vec3 origin = caster.position().add(0.0, caster.getEyeHeight() * 0.5, 0.0);
        Vec3 look = caster.getLookAngle();
        double range = stats.range();
        AABB area = caster.getBoundingBox().inflate(range);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, entity -> Targeting.canHarm(caster, entity))) {
            Vec3 toTarget = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0).subtract(origin);
            double distance = toTarget.length();
            if (distance < 1.0E-3 || distance > range) {
                continue;
            }
            if (toTarget.normalize().dot(look) >= CONE_COSINE) {
                Vec3 push = look.scale(PUSH_STRENGTH * power);
                target.setDeltaMovement(target.getDeltaMovement().add(push.x, LIFT, push.z));
                target.syncVelocity = true;
            }
        }
        for (int i = 1; i <= 6; i++) {
            Vec3 point = origin.add(look.scale(i * range / 6.0));
            level.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z, 3, 0.2 * i, 0.15, 0.2 * i, 0.02);
        }
        level.playSound(null, caster.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.7F);
        return CastResult.CAST;
    }
}
