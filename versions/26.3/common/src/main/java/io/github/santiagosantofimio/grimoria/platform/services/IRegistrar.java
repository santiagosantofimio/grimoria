package io.github.santiagosantofimio.grimoria.platform.services;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

public interface IRegistrar {

    <T, V extends T> Supplier<V> register(Registry<T> registry, Identifier id, Supplier<V> factory);
}
