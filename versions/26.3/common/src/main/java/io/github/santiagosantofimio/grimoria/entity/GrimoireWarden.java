package io.github.santiagosantofimio.grimoria.entity;

import net.minecraft.tags.BlockTags;
import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.spell.Aim;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.PowerParticleOption;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class GrimoireWarden extends Monster implements RangedAttackMob {

    private static final String ECHOES = "Echoes";
    private static final float BOLT_DAMAGE = 7.0F;
    private static final float NOVA_DAMAGE = 6.0F;
    private static final double NOVA_RADIUS = 5.0;
    private static final int NOVA_INTERVAL = 120;
    private static final int LEAP_INTERVAL = 160;
    private static final int ECHOES_PER_WAVE = 2;
    private static final int WAVES = 2;

    private final ServerBossEvent bossBar = new ServerBossEvent(UUID.randomUUID(),
            Component.translatable("entity.grimoria.grimoire_warden"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_6);
    private int wavesCalled;

    public GrimoireWarden(EntityType<? extends GrimoireWarden> type, Level level) {
        super(type, level);
        xpReward = 150;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 220.0)
                .add(Attributes.ARMOR, 8.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0, 35, 55, 18.0F));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 20.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void performRangedAttack(LivingEntity target, float distanceFactor) {
        if (!(level() instanceof ServerLevel level) || !hasLineOfSight(target)) {
            return;
        }
        Aim.line(level, PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F), getEyePosition(), Aim.middle(target));
        target.hurt(level.damageSources().indirectMagic(this, this), BOLT_DAMAGE);
        playSound(SoundEvents.EVOKER_CAST_SPELL, 2.0F, 0.7F);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        bossBar.setProgress(getHealth() / getMaxHealth());
        LivingEntity target = getTarget();
        if (target == null) {
            return;
        }
        if (tickCount % NOVA_INTERVAL == 0 && distanceTo(target) <= NOVA_RADIUS) {
            nova(level);
        }
        if (tickCount % LEAP_INTERVAL == 0 && (distanceTo(target) > 12.0F || !hasLineOfSight(target))) {
            leapTo(level, target);
        }
        if (wavesCalled < WAVES && getHealth() < getMaxHealth() * (WAVES - wavesCalled) / (WAVES + 1.0F)) {
            wavesCalled++;
            callEchoes(level, target);
        }
    }

    private void nova(ServerLevel level) {
        for (Player player : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(NOVA_RADIUS),
                player -> !player.isSpectator() && !player.isCreative())) {
            player.hurt(level.damageSources().indirectMagic(this, this), NOVA_DAMAGE);
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
            Vec3 away = player.position().subtract(position()).normalize();
            player.push(away.x, 0.45, away.z);
            player.syncVelocity = true;
        }
        for (int i = 0; i < 48; i++) {
            double angle = 2.0 * Math.PI * i / 48;
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, getX() + Math.cos(angle) * NOVA_RADIUS, getY() + 0.3, getZ() + Math.sin(angle) * NOVA_RADIUS, 1, 0.0, 0.1, 0.0, 0.02);
        }
        playSound(SoundEvents.WARDEN_SONIC_BOOM, 1.0F, 1.4F);
    }

    private void leapTo(ServerLevel level, LivingEntity target) {
        Vec3 behind = target.position().subtract(target.getLookAngle().multiply(3.0, 0.0, 3.0));
        level.sendParticles(ParticleTypes.PORTAL, getX(), getY() + 1.5, getZ(), 30, 0.5, 1.0, 0.5, 0.4);
        if (randomTeleport(behind.x, behind.y, behind.z, false, BlockTags.ENTITIES_CAN_TELEPORT_TO)) {
            playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 0.6F);
        }
    }

    private void callEchoes(ServerLevel level, LivingEntity target) {
        for (int i = 0; i < ECHOES_PER_WAVE; i++) {
            RogueMage echo = ModEntities.ROGUE_MAGE.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            if (echo == null) {
                continue;
            }
            echo.snapTo(getX() + (i == 0 ? 2.0 : -2.0), getY(), getZ(), getYRot(), 0.0F);
            echo.finalizeSpawn(level, level.getCurrentDifficultyAt(blockPosition()), EntitySpawnReason.MOB_SUMMONED, null);
            echo.setTarget(target);
            level.addFreshEntity(echo);
            level.sendParticles(ParticleTypes.WITCH, echo.getX(), echo.getY() + 1.0, echo.getZ(), 20, 0.3, 0.8, 0.3, 0.0);
        }
        playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 2.0F, 0.8F);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt(ECHOES, wavesCalled);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        super.readAdditionalSaveData(tag);
        wavesCalled = tag.getIntOr(ECHOES, 0);
        if (hasCustomName()) {
            bossBar.setName(getDisplayName());
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.EVOKER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }
}
