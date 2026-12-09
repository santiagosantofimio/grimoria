package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.world.damagesource.DamageSource;
import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class FireDartSpell extends Spell {

    private static final float BURN_SECONDS = 4.0F;
    private static final double PARTICLE_STEP = 0.75;

    public FireDartSpell() {
        super(SpellDefaults.FIRE_DART);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        Vec3 eye = caster.getEyePosition(1.0F);
        Vec3 farPoint = eye.add(caster.getLookAngle().scale(stats.range()));
        HitResult blockHit = level.clip(new ClipContext(eye, farPoint, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        Vec3 end = blockHit.getType() == HitResult.Type.MISS ? farPoint : blockHit.getLocation();
        AABB sweep = caster.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(caster, eye, end, sweep,
                entity -> !entity.isSpectator() && entity.isPickable() && entity != caster, eye.distanceToSqr(end));
        if (entityHit != null) {
            end = entityHit.getLocation();
            hit(caster, level, entityHit.getEntity(), power);
        }
        drawTrail(level, eye, end);
        level.playSound(null, caster.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.8F, 1.3F);
        return CastResult.CAST;
    }

    private static void hit(ServerPlayer caster, ServerLevel level, Entity target, double power) {
        if (!Targeting.canHarm(caster, target)) {
            return;
        }
        LivingEntity living = (LivingEntity) target;
        living.hurt(DamageSource.indirectMagic(caster, caster), (float) power);
        living.setSecondsOnFire((int) BURN_SECONDS);
    }

    private static void drawTrail(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 path = to.subtract(from);
        double length = path.length();
        if (length < 1.0E-3) {
            return;
        }
        Vec3 step = path.scale(PARTICLE_STEP / length);
        int points = Math.min(48, (int) (length / PARTICLE_STEP));
        Vec3 point = from.add(step);
        for (int i = 0; i < points; i++) {
            level.sendParticles(ParticleTypes.FLAME, point.x, point.y, point.z, 1, 0.0, 0.0, 0.0, 0.0);
            point = point.add(step);
        }
    }
}
