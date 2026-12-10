package io.github.santiagosantofimio.grimoria;

import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import io.github.santiagosantofimio.grimoria.entity.GrimoireWarden;
import io.github.santiagosantofimio.grimoria.entity.RogueMage;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import io.github.santiagosantofimio.grimoria.platform.Services;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public final class ModEntities {

    public static final Supplier<EntityType<Wisp>> WISP = register("wisp",
            () -> EntityType.Builder.of(Wisp::new, MobCategory.AMBIENT).sized(0.5F, 0.5F).clientTrackingRange(8).build(key("wisp")));

    public static final Supplier<EntityType<RogueMage>> ROGUE_MAGE = register("rogue_mage",
            () -> EntityType.Builder.of(RogueMage::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(8).build(key("rogue_mage")));

    public static final Supplier<EntityType<GrimoireWarden>> GRIMOIRE_WARDEN = register("grimoire_warden",
            () -> EntityType.Builder.of(GrimoireWarden::new, MobCategory.MONSTER).sized(1.0F, 3.2F).clientTrackingRange(10).fireImmune().build(key("grimoire_warden")));

    private ModEntities() {
    }

    public static void init() {
    }

    public static void attributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier.Builder> consumer) {
        consumer.accept(WISP.get(), Wisp.createAttributes());
        consumer.accept(ROGUE_MAGE.get(), RogueMage.createAttributes());
        consumer.accept(GRIMOIRE_WARDEN.get(), GrimoireWarden.createAttributes());
    }

    private static ResourceKey<EntityType<?>> key(String name) {
        return ResourceKey.create(Registries.ENTITY_TYPE, Constants.id(name));
    }

    private static <T extends EntityType<?>> Supplier<T> register(String name, Supplier<T> factory) {
        return Services.REGISTRAR.register(BuiltInRegistries.ENTITY_TYPE, Constants.id(name), factory);
    }
}
