package io.github.santiagosantofimio.grimoria.client.guide;

import io.github.santiagosantofimio.grimoria.client.GuiGraphics;

@FunctionalInterface
public interface GuidePage {

    int WIDTH = 124;
    int HEIGHT = 160;

    void draw(GuiGraphics graphics, GuideCanvas canvas, int x, int y);
}
