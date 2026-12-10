package io.github.santiagosantofimio.grimoria.entity;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.UUIDUtil;
import io.github.santiagosantofimio.grimoria.spell.Aim;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class Wisp extends Mob {

    private static final String OWNER = "Owner";
    private static final String LIFE = "Life";
    private static final double ATTACK_RANGE = 10.0;
    private static final int ATTACK_INTERVAL = 25;
    private static final float ATTACK_DAMAGE = 3.0F;
    private static final int DRIFT_INTERVAL = 60;

    private static final EntityDataAccessor<Boolean> BOUND = SynchedEntityData.defineId(Wisp.class, EntityDataSerializers.BOOLEAN);

    private UUID owner;
    private int life;
    private Vec3 drift;

    public Wisp(EntityType<? extends Wisp> type, Level level) {
        super(type, level);
        setNoGravity(true);
        xpReward = 2;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0);
    }

    public static boolean canSpawn(EntityType<Wisp> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        return level.getLevel().isDarkOutside() && level.canSeeSky(pos) && random.nextInt(4) == 0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BOUND, false);
    }

    public void bind(UUID ownerId, int ticks) {
        entityData.set(BOUND, true);
        owner = ownerId;
        life = ticks;
    }

    public boolean isFamiliar() {
        return entityData.get(BOUND);
    }

    public boolean isOwnedBy(UUID id) {
        return id.equals(owner);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (owner == null) {
            wander();
            return;
        }
        Player player = level.getPlayerByUUID(owner);
        if (--life <= 0 || player == null || !player.isAlive()) {
            level.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.25, getZ(), 8, 0.2, 0.2, 0.2, 0.01);
            discard();
            return;
        }
        Vec3 shoulder = player.position().add(Math.cos(tickCount * 0.04) * 2.0, player.getBbHeight() + 0.9, Math.sin(tickCount * 0.04) * 2.0);
        if (distanceToSqr(player) > 400.0) {
            teleportTo(shoulder.x, shoulder.y, shoulder.z);
        }
        steer(shoulder, 0.35);
        if (tickCount % ATTACK_INTERVAL == 0) {
            zap(level, player);
        }
    }

    private void zap(ServerLevel level, Player player) {
        level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(ATTACK_RANGE),
                        mob -> mob instanceof Enemy && mob.isAlive() && hasLineOfSight(mob))
                .stream()
                .min((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this)))
                .ifPresent(target -> {
                    Aim.line(level, ParticleTypes.SOUL_FIRE_FLAME, Aim.middle(this), Aim.middle(target));
                    target.hurt(level.damageSources().indirectMagic(this, player), ATTACK_DAMAGE);
                    level.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.8F);
                });
    }

    private void wander() {
        if (drift == null || tickCount % DRIFT_INTERVAL == 0) {
            BlockPos ground = blockPosition().below(3);
            double lift = level().getBlockState(ground).isAir() ? -1.5 : 1.0;
            drift = position().add(random.nextInt(9) - 4, lift * random.nextDouble(), random.nextInt(9) - 4);
        }
        steer(drift, 0.08);
    }

    private void steer(Vec3 goal, double speed) {
        Vec3 path = goal.subtract(position());
        Vec3 wanted = path.lengthSqr() < 0.04 ? Vec3.ZERO : path.normalize().scale(Math.min(speed, path.length() * 0.3));
        setDeltaMovement(getDeltaMovement().scale(0.7).add(wanted.scale(0.3)));
        if (path.horizontalDistanceSqr() > 0.05) {
            setYRot((float) Math.toDegrees(Math.atan2(path.z, path.x)) - 90.0F);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide() && random.nextInt(10) == 0) {
            level().addParticle(ParticleTypes.END_ROD, getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0.0, -0.01, 0.0);
        }
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, DamageSource source) {
        if (owner != null && source.getEntity() != null && source.getEntity().getUUID().equals(owner)) {
            return true;
        }
        return super.isInvulnerableTo(level, source);
    }

    @Override
    protected boolean shouldDropLoot(ServerLevel level) {
        return owner == null && super.shouldDropLoot(level);
    }

    @Override
    public boolean shouldDropExperience() {
        return owner == null && super.shouldDropExperience();
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return owner == null;
    }

    @Override
    public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ALLAY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ALLAY_DEATH;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (owner != null) {
            output.store(OWNER, UUIDUtil.CODEC, owner);
            output.putInt(LIFE, life);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        input.read(OWNER, UUIDUtil.CODEC).ifPresent(saved -> bind(saved, input.getIntOr(LIFE, 0)));
    }
}
