package io.github.santiagosantofimio.grimoria.client.guide;

import net.minecraft.client.gui.GuiGraphicsExtractor;

@FunctionalInterface
public interface GuidePage {

    int WIDTH = 124;
    int HEIGHT = 160;

    void draw(GuiGraphicsExtractor graphics, GuideCanvas canvas, int x, int y);
}
