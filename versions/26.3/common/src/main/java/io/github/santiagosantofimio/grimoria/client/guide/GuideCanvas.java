package io.github.santiagosantofimio.grimoria.client.guide;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public interface GuideCanvas {

    Font font();

    int mouseX();

    int mouseY();

    default boolean hovering(int x, int y, int width, int height) {
        return mouseX() >= x && mouseY() >= y && mouseX() < x + width && mouseY() < y + height;
    }

    void link(int x, int y, int width, int height, Runnable action);

    void tooltip(Component text);

    void item(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y);

    float zoom();

    int screenX(int bookX);

    int screenY(int bookY);

    void goToSpell(int index);

    void goToChapter(int index);
}
