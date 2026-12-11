package io.github.santiagosantofimio.grimoria.ritual;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import io.github.santiagosantofimio.grimoria.item.MageArmorItem;
import io.github.santiagosantofimio.grimoria.item.StackData;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ChatType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class RitualEffects {

    private static final long DAY = 24000L;
    private static final long NIGHT_START = 13000L;
    private static final long NIGHT_END = 23000L;
    private static final int HARVEST_HEIGHT = 2;
    private static final int SPAWN_ATTEMPTS = 24;
    private static final int WISP_CROWD_FACTOR = 3;

    private RitualEffects() {
    }

    static Optional<Component> problem(Ritual ritual, ServerLevel level, BlockPos altar, List<PedestalBlockEntity> pedestals) {
        boolean overworld = level.dimension() == Level.OVERWORLD;
        switch (ritual) {
            case SKY:
                return overworld ? Optional.empty() : failure("no_sky");
            case DAWN:
                if (!overworld) {
                    return failure("no_sky");
                }
                return isNight(level) ? Optional.empty() : failure("not_night");
            case CALL:
                return wispsNear(level, altar) < GrimoriaConfig.get().ritualValue(ritual, "count") * WISP_CROWD_FACTOR
                        ? Optional.empty() : failure("crowded");
            case HARVEST:
                return youngCrops(level, altar).isEmpty() ? failure("no_crops") : Optional.empty();
            default:
                return robe(pedestals).filter(pedestal -> !MageArmorItem.isUpgraded(pedestal.item())).isPresent()
                        ? Optional.empty() : failure("already_woven");
        }
    }

    static void apply(Ritual ritual, ServerLevel level, BlockPos altar, List<PedestalBlockEntity> pedestals) {
        switch (ritual) {
            case SKY:
                turnWeather(level, GrimoriaConfig.get().ritualValue(ritual, "durationTicks"));
                break;
            case DAWN:
                level.setDayTime((level.getDayTime() / DAY + 1L) * DAY);
                level.getServer().getPlayerList().broadcastMessage(new TranslatableComponent("message.grimoria.ritual.dawn_broadcast"), ChatType.SYSTEM, Util.NIL_UUID);
                break;
            case CALL:
                callWisps(level, altar, GrimoriaConfig.get().ritualValue(ritual, "count"));
                break;
            case HARVEST:
                grow(level, altar);
                break;
            default:
                robe(pedestals).ifPresent(pedestal -> {
                    ItemStack woven = pedestal.item().copy();
                    StackData.setUpgraded(woven);
                    pedestal.setItem(woven);
                });
                break;
        }
    }

    private static Optional<Component> failure(String key) {
        return Optional.of(new TranslatableComponent("message.grimoria.ritual." + key));
    }

    private static Optional<PedestalBlockEntity> robe(List<PedestalBlockEntity> pedestals) {
        return pedestals.stream().filter(pedestal -> pedestal.item().getItem() instanceof MageArmorItem).findFirst();
    }

    private static boolean isNight(ServerLevel level) {
        long time = Math.floorMod(level.getDayTime(), DAY);
        return time >= NIGHT_START && time < NIGHT_END;
    }

    private static void turnWeather(ServerLevel level, int ticks) {
        if (level.getLevelData().isRaining()) {
            level.setWeatherParameters(ticks, 0, false, false);
        } else {
            level.setWeatherParameters(0, ticks, true, false);
        }
    }

    private static int wispsNear(ServerLevel level, BlockPos altar) {
        return level.getEntitiesOfClass(Wisp.class, new AABB(altar).inflate(16.0), wisp -> !wisp.isFamiliar()).size();
    }

    private static void callWisps(ServerLevel level, BlockPos altar, int count) {
        int spawned = 0;
        for (int attempt = 0; attempt < SPAWN_ATTEMPTS && spawned < count; attempt++) {
            Wisp wisp = ModEntities.WISP.get().create(level);
            if (wisp == null) {
                return;
            }
            double angle = level.random.nextDouble() * Math.PI * 2.0;
            double distance = 3.0 + level.random.nextDouble() * 4.0;
            double x = altar.getX() + 0.5 + Math.cos(angle) * distance;
            double z = altar.getZ() + 0.5 + Math.sin(angle) * distance;
            wisp.moveTo(x, altar.getY() + 1.0 + level.random.nextInt(2), z, level.random.nextFloat() * 360.0F, 0.0F);
            if (level.noCollision(wisp)) {
                wisp.finalizeSpawn(level, level.getCurrentDifficultyAt(wisp.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
                level.addFreshEntity(wisp);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, wisp.getX(), wisp.getY() + 0.3, wisp.getZ(), 24, 0.2, 0.2, 0.2, 0.05);
                spawned++;
            }
        }
    }

    private static List<BlockPos> youngCrops(ServerLevel level, BlockPos altar) {
        int radius = GrimoriaConfig.get().ritualValue(Ritual.HARVEST, "radius");
        List<BlockPos> crops = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(altar.offset(-radius, -HARVEST_HEIGHT, -radius), altar.offset(radius, HARVEST_HEIGHT, radius))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof CropBlock && !((CropBlock) state.getBlock()).isMaxAge(state)) {
                crops.add(pos.immutable());
            }
        }
        return crops;
    }

    private static void grow(ServerLevel level, BlockPos altar) {
        int stages = GrimoriaConfig.get().ritualValue(Ritual.HARVEST, "stages");
        for (BlockPos pos : youngCrops(level, altar)) {
            BlockState state = level.getBlockState(pos);
            CropBlock crop = (CropBlock) state.getBlock();
            level.setBlock(pos, crop.getStateForAge(Math.min(crop.getMaxAge(), state.getValue(crop.getAgeProperty()) + stages)), 2);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 6, 0.25, 0.2, 0.25, 0.0);
        }
    }
}
