package io.github.santiagosantofimio.grimoria.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public final class GuiGraphics extends GuiComponent {

    private final PoseStack pose;
    private final Screen screen;

    public GuiGraphics(PoseStack pose) {
        this(pose, Minecraft.getInstance().screen);
    }

    public GuiGraphics(PoseStack pose, Screen screen) {
        this.pose = pose;
        this.screen = screen;
    }

    public PoseStack pose() {
        return pose;
    }

    public int guiWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    public int guiHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    public void fill(int left, int top, int right, int bottom, int color) {
        GuiComponent.fill(pose, left, top, right, bottom, color);
    }

    public void fillGradient(int left, int top, int right, int bottom, int from, int to) {
        fillGradient(pose, left, top, right, bottom, from, to);
    }

    public void renderOutline(int x, int y, int width, int height, int color) {
        fill(x, y, x + width, y + 1, color);
        fill(x, y + height - 1, x + width, y + height, color);
        fill(x, y + 1, x + 1, y + height - 1, color);
        fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public void drawString(Font font, String text, int x, int y, int color) {
        font.drawShadow(pose, text, x, y, color);
    }

    public void drawString(Font font, Component text, int x, int y, int color) {
        font.drawShadow(pose, text, x, y, color);
    }

    public void drawString(Font font, String text, int x, int y, int color, boolean shadow) {
        if (shadow) {
            font.drawShadow(pose, text, x, y, color);
        } else {
            font.draw(pose, text, x, y, color);
        }
    }

    public void drawString(Font font, Component text, int x, int y, int color, boolean shadow) {
        if (shadow) {
            font.drawShadow(pose, text, x, y, color);
        } else {
            font.draw(pose, text, x, y, color);
        }
    }

    public void drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        if (shadow) {
            font.drawShadow(pose, text, x, y, color);
        } else {
            font.draw(pose, text, x, y, color);
        }
    }

    public void blit(ResourceLocation texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
        blit(texture, x, y, width, height, u, v, width, height, textureWidth, textureHeight);
    }

    public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight,
                     int textureWidth, int textureHeight) {
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        GuiComponent.blit(pose, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
    }

    public void renderItem(ItemStack stack, int x, int y) {
        drawItem(stack, x, y);
    }

    public void renderFakeItem(ItemStack stack, int x, int y) {
        drawItem(stack, x, y);
    }

    private void drawItem(ItemStack stack, int x, int y) {
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.mulPoseMatrix(pose.last().pose());
        RenderSystem.applyModelViewMatrix();
        Minecraft.getInstance().getItemRenderer().renderAndDecorateItem(stack, x, y);
        modelView.popPose();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.enableBlend();
    }

    public void renderTooltip(Font font, ItemStack stack, int x, int y) {
        if (screen != null) {
            screen.renderComponentTooltip(pose, screen.getTooltipFromItem(stack), x, y);
        }
    }

    public void renderTooltip(Font font, Component text, int x, int y) {
        if (screen != null) {
            screen.renderTooltip(pose, text, x, y);
        }
    }
}
