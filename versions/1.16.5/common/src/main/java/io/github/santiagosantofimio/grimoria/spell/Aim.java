package io.github.santiagosantofimio.grimoria.spell;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.function.Predicate;

public final class Aim {

    private static final double PARTICLE_STEP = 0.6;
    private static final int MAX_POINTS = 48;

    private Aim() {
    }

    public static Optional<LivingEntity> target(ServerLevel level, LivingEntity caster, double range, Predicate<LivingEntity> allowed) {
        Vec3 eye = caster.getEyePosition(1.0F);
        Vec3 farPoint = eye.add(caster.getLookAngle().scale(range));
        HitResult blockHit = level.clip(new ClipContext(eye, farPoint, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        Vec3 end = blockHit.getType() == HitResult.Type.MISS ? farPoint : blockHit.getLocation();
        AABB sweep = caster.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(caster, eye, end, sweep,
                entity -> entity != caster && entity instanceof LivingEntity && entity.isAlive() && allowed.test((LivingEntity) entity), eye.distanceToSqr(end));
        return hit == null ? Optional.empty() : Optional.of((LivingEntity) hit.getEntity());
    }

    public static Vec3 middle(LivingEntity entity) {
        return entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0);
    }

    public static void line(ServerLevel level, ParticleOptions particle, Vec3 from, Vec3 to) {
        Vec3 path = to.subtract(from);
        double length = path.length();
        if (length < 1.0E-3) {
            return;
        }
        Vec3 step = path.scale(PARTICLE_STEP / length);
        int points = Math.min(MAX_POINTS, (int) (length / PARTICLE_STEP));
        Vec3 point = from.add(step);
        for (int i = 0; i < points; i++) {
            level.sendParticles(particle, point.x, point.y, point.z, 1, 0.0, 0.0, 0.0, 0.0);
            point = point.add(step);
        }
    }
}
