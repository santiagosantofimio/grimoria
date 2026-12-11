package io.github.santiagosantofimio.grimoria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.mana.MageGear;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

public final class ManaHud {

    private static final int MIN_WIDTH = 96;
    private static final int SLOT = 20;
    private static final int BAR_HEIGHT = 9;
    private static final int MARGIN = 6;
    private static final int HOTBAR_HALF_WIDTH = 91;
    private static final int ABOVE_HOTBAR = 62;
    private static final double TRAIL_PER_MILLI = 0.0006;
    private static final int PANEL = 0xB0140A24;
    private static final int FILL = 0xFF8A3FE6;
    private static final int SHINE = 0xFFC99BFF;
    private static final int TRAIL = 0xFFE8D6FF;
    private static final int TEXT = 0xFFF1E6FF;
    private static final int TEXT_DIM = 0xFFB7A3DC;

    private static double trail;
    private static long lastFrame;

    private ManaHud() {
    }

    public static void render(PoseStack matrices) {
        GuiGraphics graphics = new GuiGraphics(matrices);
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui || !ClientMana.isKnown()) {
            return;
        }
        ItemStack wand = heldWand(player);
        if (!(wand.getItem() instanceof WandItem)) {
            return;
        }
        WandItem item = (WandItem) wand.getItem();
        List<String> imbued = WandItem.imbuedSpells(wand);
        int width = Math.max(MIN_WIDTH, imbued.size() * SLOT);
        int right = graphics.guiWidth() - MARGIN;
        int left = right - width;
        boolean crowded = left < graphics.guiWidth() / 2 + HOTBAR_HALF_WIDTH + 4;
        int bottom = graphics.guiHeight() - (crowded ? ABOVE_HOTBAR : MARGIN);
        int barY = bottom - BAR_HEIGHT;
        drawBar(graphics, minecraft.font, left, barY, width);
        if (imbued.isEmpty()) {
            Component empty = new TranslatableComponent("hud.grimoria.no_spell");
            graphics.drawString(minecraft.font, empty, right - minecraft.font.width(empty), barY - 11, TEXT_DIM);
            return;
        }
        int selected = WandItem.selectedIndex(wand);
        int slotY = barY - SLOT - 2;
        int slotX = right - imbued.size() * SLOT;
        float cooling = player.getCooldowns().getCooldownPercent(item, 0.0F);
        for (int i = 0; i < imbued.size(); i++) {
            Optional<Spell> spell = Spells.byId(imbued.get(i));
            if (spell.isPresent()) {
                drawSlot(graphics, spell.get(), item.tier().costMultiplier() * MageGear.costMultiplier(player) * ClientMana.coreCost(WandItem.core(wand)), slotX + i * SLOT, slotY, i == selected, cooling);
            }
        }
        if (imbued.size() > 1) {
            drawKey(graphics, minecraft.font, slotX - 4, slotY + 6);
        }
        WandItem.selectedSpell(wand).ifPresent(spell -> graphics.drawString(minecraft.font, spell.displayName(),
                right - minecraft.font.width(spell.displayName()), slotY - 11, 0xFF000000 | spell.color()));
    }

    private static void drawSlot(GuiGraphics graphics, Spell spell, double costMultiplier, int x, int y, boolean selected, float cooling) {
        graphics.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, PANEL);
        if (selected) {
            graphics.renderOutline(x, y, SLOT, SLOT, 0xFF000000 | spell.color());
        }
        SpellIcons.draw(graphics, spell, x + 2, y + 2);
        double cost = ClientMana.cost(Spells.indexOf(spell.id())) * costMultiplier;
        if (ClientMana.current() < cost) {
            graphics.fill(x + 2, y + 2, x + SLOT - 2, y + SLOT - 2, 0xA0801828);
        } else if (!selected) {
            graphics.fill(x + 2, y + 2, x + SLOT - 2, y + SLOT - 2, 0x70140A24);
        }
        if (cooling > 0.0F) {
            int covered = (int) Math.ceil((SLOT - 4) * cooling);
            graphics.fill(x + 2, y + SLOT - 2 - covered, x + SLOT - 2, y + SLOT - 2, 0x80FFFFFF);
        }
    }

    private static void drawKey(GuiGraphics graphics, Font font, int right, int y) {
        Component key = ModKeys.CYCLE_SPELL.getTranslatedKeyMessage();
        int left = right - font.width(key) - 4;
        graphics.fill(left, y - 2, right, y + 10, PANEL);
        graphics.drawString(font, key, left + 2, y, TEXT_DIM, false);
    }

    private static void drawBar(GuiGraphics graphics, Font font, int x, int y, int width) {
        double max = ClientMana.max();
        double current = ClientMana.current();
        double ratio = Math.max(0.0, Math.min(1.0, current / max));
        long now = Util.getMillis();
        trail = Math.max(ratio, trail - Math.min(100L, now - lastFrame) * TRAIL_PER_MILLI);
        lastFrame = now;
        graphics.fill(x - 1, y - 1, x + width + 1, y + BAR_HEIGHT + 1, 0xFF000000);
        graphics.fill(x, y, x + width, y + BAR_HEIGHT, 0xFF1A1030);
        graphics.fill(x, y, x + (int) Math.round(width * trail), y + BAR_HEIGHT, TRAIL);
        int filled = (int) Math.round(width * ratio);
        graphics.fill(x, y, x + filled, y + BAR_HEIGHT, FILL);
        graphics.fill(x, y, x + filled, y + 1, SHINE);
        Component amount = new TranslatableComponent("hud.grimoria.mana", (int) current, (int) max);
        graphics.drawString(font, amount, x + (width - font.width(amount)) / 2, y + 1, TEXT);
    }

    private static ItemStack heldWand(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof WandItem) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        return off.getItem() instanceof WandItem ? off : ItemStack.EMPTY;
    }
}
