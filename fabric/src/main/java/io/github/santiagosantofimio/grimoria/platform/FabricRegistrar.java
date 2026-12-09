package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.platform.services.IRegistrar;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

public class FabricRegistrar implements IRegistrar {

    @Override
    public <T, V extends T> Supplier<V> register(Registry<T> registry, ResourceLocation id, Supplier<V> factory) {
        V value = factory.get();
        Registry.register(registry, id, value);
        return () -> value;
    }
}
