package io.github.santiagosantofimio.grimoria.worldgen;

import com.mojang.serialization.Codec;
import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.entity.RogueMage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

public class RuinedTowerFeature extends Feature<NoneFeatureConfiguration> {

    private static final int RADIUS = 4;
    private static final int HEIGHT = 11;
    private static final int MAX_SLOPE = 3;
    private static final int FOUNDATION = 4;
    private static final ResourceKey<LootTable> CHEST = ResourceKey.create(Registries.LOOT_TABLE, Constants.id("chests/ruined_tower"));

    public RuinedTowerFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        if (!isFlatLand(level, origin)) {
            return false;
        }
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                column(level, random, origin, x, z);
            }
        }
        furnish(level, random, origin);
        guard(level, random, origin);
        return true;
    }

    private static boolean isFlatLand(WorldGenLevel level, BlockPos origin) {
        for (int x = -RADIUS; x <= RADIUS; x += RADIUS) {
            for (int z = -RADIUS; z <= RADIUS; z += RADIUS) {
                int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX() + x, origin.getZ() + z);
                if (Math.abs(surface - origin.getY()) > MAX_SLOPE || !level.getFluidState(new BlockPos(origin.getX() + x, surface - 1, origin.getZ() + z)).isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }

    private void column(WorldGenLevel level, RandomSource random, BlockPos origin, int x, int z) {
        int distance = x * x + z * z;
        if (distance > RADIUS * RADIUS + 2) {
            return;
        }
        boolean wall = distance > (RADIUS - 1) * (RADIUS - 1) + 1;
        for (int depth = 1; depth <= FOUNDATION; depth++) {
            setBlock(level, origin.offset(x, -depth, z), masonry(random));
        }
        setBlock(level, origin.offset(x, -1, z), (x + z) % 2 == 0 ? ModContent.ARCANE_BRICKS.get().defaultBlockState() : Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        int broken = wall ? HEIGHT - random.nextInt(5) - (x > 0 && z > 0 ? 3 : 0) : 0;
        for (int y = 0; y < HEIGHT + 1; y++) {
            BlockState state = Blocks.AIR.defaultBlockState();
            boolean door = z == RADIUS && x == 0 && y < 3;
            boolean window = wall && y % 4 == 2 && (x == 0 || z == 0);
            if (wall && y < broken && !door && !window) {
                state = y == 4 || y == 8 ? ModContent.CHISELED_ARCANE_BRICKS.get().defaultBlockState() : masonry(random);
            }
            setBlock(level, origin.offset(x, y, z), state);
        }
    }

    private static BlockState masonry(RandomSource random) {
        int roll = random.nextInt(10);
        if (roll < 5) {
            return ModContent.ARCANE_BRICKS.get().defaultBlockState();
        }
        return roll < 8 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
    }

    private void furnish(WorldGenLevel level, RandomSource random, BlockPos origin) {
        setBlock(level, origin.offset(0, 0, -2), ModRegistries.ARCANE_ALTAR.get().defaultBlockState());
        BlockPos chest = origin.offset(-2, 0, 0);
        setBlock(level, chest, Blocks.CHEST.defaultBlockState());
        RandomizableContainer.setBlockEntityLootTable(level, random, chest, CHEST);
        setBlock(level, origin.offset(2, 0, 0), ModContent.MANA_OBELISK.get().defaultBlockState());
        setBlock(level, origin.offset(-2, 0, -1), Blocks.BOOKSHELF.defaultBlockState());
        setBlock(level, origin.offset(-2, 1, -1), Blocks.BOOKSHELF.defaultBlockState());
        setBlock(level, origin.offset(-1, 0, -2), ModContent.ETHER_LAMP.get().defaultBlockState());
        setBlock(level, origin.offset(1, 0, -2), Blocks.BOOKSHELF.defaultBlockState());
        for (int x = 1; x <= 2; x++) {
            setBlock(level, origin.offset(x, -1, 1), Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 7));
            setBlock(level, origin.offset(x, 0, 1), ModContent.MOONBLOOM_CROP.get().defaultBlockState().setValue(CropBlock.AGE, 3 + random.nextInt(5)));
        }
        setBlock(level, origin.offset(1, -2, 1), Blocks.WATER.defaultBlockState());
    }

    private static void guard(WorldGenLevel level, RandomSource random, BlockPos origin) {
        int guards = 1 + random.nextInt(2);
        for (int i = 0; i < guards; i++) {
            RogueMage mage = ModEntities.ROGUE_MAGE.get().create(level.getLevel(), EntitySpawnReason.STRUCTURE);
            if (mage == null) {
                continue;
            }
            mage.snapTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5 + i, 0.0F, 0.0F);
            mage.finalizeSpawn(level, level.getCurrentDifficultyAt(origin), EntitySpawnReason.STRUCTURE, null);
            mage.setPersistenceRequired();
            level.addFreshEntity(mage);
        }
    }
}
