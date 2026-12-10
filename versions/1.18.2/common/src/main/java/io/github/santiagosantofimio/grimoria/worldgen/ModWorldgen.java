package io.github.santiagosantofimio.grimoria.worldgen;

import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.HeightmapPlacement;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.core.Holder;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.features.OreFeatures;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;

public final class ModWorldgen {

    private static Holder<PlacedFeature> etherOre;
    private static Holder<PlacedFeature> ruinedTower;

    private ModWorldgen() {
    }

    public static synchronized Holder<PlacedFeature> etherOre() {
        if (etherOre == null) {
            List<OreConfiguration.TargetBlockState> targets = List.of(
                    OreConfiguration.target(OreFeatures.STONE_ORE_REPLACEABLES, ModRegistries.ETHER_ORE.get().defaultBlockState()),
                    OreConfiguration.target(OreFeatures.DEEPSLATE_ORE_REPLACEABLES, ModRegistries.DEEPSLATE_ETHER_ORE.get().defaultBlockState()));
            Holder<ConfiguredFeature<OreConfiguration, ?>> configured = FeatureUtils.register("grimoria:ether_ore", Feature.ORE, new OreConfiguration(targets, 6));
            etherOre = PlacementUtils.register("grimoria:ether_ore", configured,
                    CountPlacement.of(3),
                    InSquarePlacement.spread(),
                    HeightRangePlacement.triangle(VerticalAnchor.absolute(-60), VerticalAnchor.absolute(30)),
                    BiomeFilter.biome());
        }
        return etherOre;
    }

    public static synchronized Holder<PlacedFeature> ruinedTower() {
        if (ruinedTower == null) {
            Holder<ConfiguredFeature<NoneFeatureConfiguration, ?>> configured = FeatureUtils.register("grimoria:ruined_tower",
                    ModContent.RUINED_TOWER.get(), NoneFeatureConfiguration.INSTANCE);
            ruinedTower = PlacementUtils.register("grimoria:ruined_tower", configured,
                    RarityFilter.onAverageOnceEvery(220),
                    InSquarePlacement.spread(),
                    HeightmapPlacement.onHeightmap(Heightmap.Types.WORLD_SURFACE_WG),
                    BiomeFilter.biome());
        }
        return ruinedTower;
    }
}
