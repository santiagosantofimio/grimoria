package io.github.santiagosantofimio.grimoria.network;

import io.github.santiagosantofimio.grimoria.Constants;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public final class CycleSpellPayload {

    public static final ResourceLocation ID = Constants.id("cycle_spell");
    public static final CycleSpellPayload INSTANCE = new CycleSpellPayload();

    private CycleSpellPayload() {
    }

    public static CycleSpellPayload read(FriendlyByteBuf buffer) {
        return INSTANCE;
    }

    public void write(FriendlyByteBuf buffer) {
    }
}
