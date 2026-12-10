package io.github.santiagosantofimio.grimoria.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class ModKeys {

    public static final KeyMapping CYCLE_SPELL = new KeyMapping(
            "key.grimoria.cycle_spell", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.grimoria");

    private ModKeys() {
    }
}
