package io.github.santiagosantofimio.grimoria.worldgen;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public final class ModWorldgen {

    public static final ResourceLocation ETHER_ORE_ID = Constants.id("ether_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ETHER_ORE_KEY = ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, ETHER_ORE_ID);

    private static ConfiguredFeature<?, ?> etherOre;

    private ModWorldgen() {
    }

    public static synchronized ConfiguredFeature<?, ?> etherOre() {
        if (etherOre == null) {
            etherOre = Feature.ORE
                    .configured(new OreConfiguration(OreConfiguration.Predicates.NATURAL_STONE, ModRegistries.ETHER_ORE.get().defaultBlockState(), 6))
                    .range(30)
                    .squared()
                    .count(3);
            Registry.register(BuiltinRegistries.CONFIGURED_FEATURE, ETHER_ORE_ID, etherOre);
        }
        return etherOre;
    }
}
