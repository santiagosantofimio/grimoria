package io.github.santiagosantofimio.grimoria.platform;

import io.github.santiagosantofimio.grimoria.platform.services.IRegistrar;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

public class FabricRegistrar implements IRegistrar {

    @Override
    public <T, V extends T> Supplier<V> register(Registry<T> registry, Identifier id, Supplier<V> factory) {
        V value = factory.get();
        Registry.register(registry, id, value);
        return () -> value;
    }
}
