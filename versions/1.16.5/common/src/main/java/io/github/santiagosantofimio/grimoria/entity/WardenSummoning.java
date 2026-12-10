package io.github.santiagosantofimio.grimoria.entity;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.Feedback;
import io.github.santiagosantofimio.grimoria.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public final class WardenSummoning {

    private static final int DISTANCE = 3;
    private static final double EXCLUSION_RADIUS = 64.0;

    private WardenSummoning() {
    }

    public static boolean attempt(ServerLevel level, ServerPlayer player, BlockPos altar, ItemStack seal) {
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.seal.peaceful"));
            return false;
        }
        if (!level.getEntitiesOfClass(GrimoireWarden.class, player.getBoundingBox().inflate(EXCLUSION_RADIUS)).isEmpty()) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.seal.busy"));
            return false;
        }
        GrimoireWarden warden = ModEntities.GRIMOIRE_WARDEN.get().create(level);
        Optional<BlockPos> spot = freeSpot(level, warden, altar);
        if (warden == null || !spot.isPresent()) {
            Feedback.fail(player, new TranslatableComponent("message.grimoria.seal.no_room"));
            return false;
        }
        BlockPos pos = spot.get();
        warden.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
        warden.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
        warden.setTarget(player.isCreative() ? null : player);
        level.addFreshEntity(warden);
        if (!player.isCreative()) {
            seal.shrink(1);
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5, 200, 0.8, 1.6, 0.8, 0.1);
        level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 0.6F, 1.4F);
        Feedback.success(player, new TranslatableComponent("message.grimoria.seal.summoned"));
        return true;
    }

    private static Optional<BlockPos> freeSpot(ServerLevel level, GrimoireWarden warden, BlockPos altar) {
        if (warden == null) {
            return Optional.empty();
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            for (int lift = 0; lift <= 2; lift++) {
                BlockPos pos = altar.relative(direction, DISTANCE).above(lift);
                warden.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
                if (level.noCollision(warden) && !level.getBlockState(pos.below()).isAir()) {
                    return Optional.of(pos);
                }
            }
        }
        return Optional.empty();
    }
}
