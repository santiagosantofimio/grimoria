package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.platform.services.IRegistrar;
import io.github.santiagosantofimio.grimoria.registry.RegistryEntry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class ForgeRegistrar implements IRegistrar {

    private static final class Pending {

        private final ResourceLocation id;
        private final Supplier<?> factory;
        private final RegistryEntry<Object> entry;

        private Pending(ResourceLocation id, Supplier<?> factory, RegistryEntry<Object> entry) {
            this.id = id;
            this.factory = factory;
            this.entry = entry;
        }
    }

    private static final Map<Class<?>, List<Pending>> PENDING = new HashMap<>();

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void onRegister(RegistryEvent.Register event) {
        List<Pending> pending = PENDING.get(event.getGenericType());
        if (pending == null) {
            return;
        }
        IForgeRegistry registry = event.getRegistry();
        for (Pending item : pending) {
            Object value = item.factory.get();
            ((IForgeRegistryEntry) value).setRegistryName(item.id);
            registry.register((IForgeRegistryEntry) value);
            item.entry.set(value);
        }
    }

    private static Class<?> typeOf(Registry<?> registry) {
        if (registry == Registry.BLOCK) {
            return Block.class;
        }
        if (registry == Registry.ITEM) {
            return Item.class;
        }
        if (registry == Registry.MENU) {
            return MenuType.class;
        }
        if (registry == Registry.ENTITY_TYPE) {
            return EntityType.class;
        }
        if (registry == Registry.FEATURE) {
            return Feature.class;
        }
        if (registry == Registry.BLOCK_ENTITY_TYPE) {
            return BlockEntityType.class;
        }
        if (registry == Registry.RECIPE_SERIALIZER) {
            return RecipeSerializer.class;
        }
        throw new IllegalArgumentException("Unsupported registry " + registry.key());
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T, V extends T> Supplier<V> register(Registry<T> registry, ResourceLocation id, Supplier<V> factory) {
        RegistryEntry<V> entry = new RegistryEntry<>();
        PENDING.computeIfAbsent(typeOf(registry), key -> new ArrayList<>()).add(new Pending(id, factory, (RegistryEntry) entry));
        return entry;
    }
}
