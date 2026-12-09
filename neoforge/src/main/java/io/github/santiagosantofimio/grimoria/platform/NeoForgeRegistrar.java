package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.platform.services.IRegistrar;
import io.github.santiagosantofimio.grimoria.registry.RegistryEntry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class NeoForgeRegistrar implements IRegistrar {

    private static final List<Consumer<RegisterEvent>> PENDING = new ArrayList<>();

    public static void onRegister(RegisterEvent event) {
        PENDING.forEach(action -> action.accept(event));
    }

    @Override
    public <T, V extends T> Supplier<V> register(Registry<T> registry, ResourceLocation id, Supplier<V> factory) {
        RegistryEntry<V> entry = new RegistryEntry<>();
        PENDING.add(event -> event.register(registry.key(), id, () -> {
            V value = factory.get();
            entry.set(value);
            return value;
        }));
        return entry;
    }
}
