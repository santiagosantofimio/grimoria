package io.github.santiagosantofimio.grimoria.spell;

import io.github.santiagosantofimio.grimoria.config.SpellDefaults;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ArcaneLeapSpell extends Spell {

    private static final double STEP = 0.5;
    private static final double MIN_DISTANCE = 1.5;

    public ArcaneLeapSpell() {
        super(SpellDefaults.ARCANE_LEAP);
    }

    @Override
    public CastResult cast(ServerPlayer caster, ServerLevel level, double power, SpellStats stats) {
        Vec3 start = caster.position();
        Vec3 eye = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        double reach = stats.range() * power;
        HitResult hit = level.clip(new ClipContext(eye, eye.add(look.scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        double distance = hit.getType() == HitResult.Type.MISS ? reach : eye.distanceTo(hit.getLocation()) - 0.6;
        Vec3 destination = null;
        for (double d = distance; d >= MIN_DISTANCE; d -= STEP) {
            Vec3 candidate = start.add(look.x * d, look.y * d, look.z * d);
            if (isSafe(level, caster, candidate)) {
                destination = candidate;
                break;
            }
        }
        if (destination == null) {
            return CastResult.NO_EFFECT;
        }
        level.sendParticles(ParticleTypes.PORTAL, start.x, start.y + 1.0, start.z, 20, 0.3, 0.6, 0.3, 0.2);
        caster.teleportTo(destination.x, destination.y, destination.z);
        caster.fallDistance = 0.0F;
        level.sendParticles(ParticleTypes.PORTAL, destination.x, destination.y + 1.0, destination.z, 20, 0.3, 0.6, 0.3, 0.2);
        level.playSound(null, BlockPos.containing(destination), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.2F);
        return CastResult.CAST;
    }

    private static boolean isSafe(ServerLevel level, ServerPlayer caster, Vec3 position) {
        if (position.y < level.getMinBuildHeight() + 1 || position.y > level.getMaxBuildHeight() - 2) {
            return false;
        }
        if (!level.getWorldBorder().isWithinBounds(position.x, position.z)) {
            return false;
        }
        BlockPos feet = BlockPos.containing(position);
        BlockPos below = feet.below();
        boolean clear = level.noCollision(caster, caster.getBoundingBox().move(position.subtract(caster.position())));
        boolean harmless = level.getFluidState(feet).isEmpty() && !level.getFluidState(feet.above()).is(FluidTags.LAVA)
                && level.getBlockState(feet).getFluidState().isEmpty();
        boolean supported = !level.getBlockState(below).getCollisionShape(level, below).isEmpty()
                || !level.getBlockState(below.below()).getCollisionShape(level, below.below()).isEmpty();
        return clear && harmless && supported;
    }
}
