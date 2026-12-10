package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.platform.Services;

public class CommonClass {

    public static void init() {
        GrimoriaConfig.load();
        ModEntities.init();
        ModContent.init();
        ModRegistries.init();
        Constants.LOG.info("Grimoria cargado en {} ({})", Services.PLATFORM.getPlatformName(), Services.PLATFORM.getEnvironmentName());
    }
}
