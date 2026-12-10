package io.github.santiagosantofimio.grimoria.platform.services;

import net.minecraft.world.item.CreativeModeTab;


import java.nio.file.Path;

public interface IPlatformHelper {

    String getPlatformName();

    boolean isModLoaded(String modId);

    boolean isDevelopmentEnvironment();

    Path configDir();

    default String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }

    CreativeModeTab.Builder creativeTabBuilder();

}
