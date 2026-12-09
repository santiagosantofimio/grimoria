package io.github.santiagosantofimio.grimoria.registry;

import java.util.function.Supplier;

public final class RegistryEntry<T> implements Supplier<T> {

    private T value;

    public void set(T value) {
        this.value = value;
    }

    @Override
    public T get() {
        if (value == null) {
            throw new IllegalStateException("Registry entry read before registration");
        }
        return value;
    }
}
