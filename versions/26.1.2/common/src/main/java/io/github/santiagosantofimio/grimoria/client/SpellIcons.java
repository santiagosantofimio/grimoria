package io.github.santiagosantofimio.grimoria.client;

import net.minecraft.client.renderer.RenderPipelines;
import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class SpellIcons {

    private SpellIcons() {
    }

    public static void draw(GuiGraphicsExtractor graphics, Spell spell, int x, int y) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, Constants.id("textures/gui/spell/" + spell.id() + ".png"), x, y, 0.0F, 0.0F, 16, 16, 16, 16);
    }
}
