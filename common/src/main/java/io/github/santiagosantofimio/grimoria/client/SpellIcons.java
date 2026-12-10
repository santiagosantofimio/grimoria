package io.github.santiagosantofimio.grimoria.client;

import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import net.minecraft.client.gui.GuiGraphics;

public final class SpellIcons {

    private SpellIcons() {
    }

    public static void draw(GuiGraphics graphics, Spell spell, int x, int y) {
        graphics.blit(Constants.id("textures/gui/spell/" + spell.id() + ".png"), x, y, 0.0F, 0.0F, 16, 16, 16, 16);
    }
}
