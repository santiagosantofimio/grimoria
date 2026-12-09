package io.github.santiagosantofimio.grimoria;

import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Constants {

    public static final String MOD_ID = "grimoria";
    public static final String MOD_NAME = "Grimoria";
    public static final Logger LOG = LogManager.getLogger(MOD_NAME);

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
