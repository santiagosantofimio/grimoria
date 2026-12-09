package io.github.santiagosantofimio.grimoria.client;

import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public final class ManaHud {

    private static final int BAR_WIDTH = 81;
    private static final int BAR_HEIGHT = 5;
    private static final int BACKGROUND = 0xFF1A1030;
    private static final int FILL = 0xFF9B30FF;
    private static final int FILL_HIGHLIGHT = 0xFFD9A8FF;
    private static final int BORDER = 0xFF000000;
    private static final int TEXT = 0xFFE6D2FF;
    private static final int TEXT_DIM = 0xFF8F7FB0;

    private ManaHud() {
    }

    public static void render(PoseStack stack) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui || !ClientMana.isKnown()) {
            return;
        }
        ItemStack wand = heldWand(player);
        if (wand.isEmpty()) {
            return;
        }
        Optional<Spell> spell = WandItem.selectedSpell(wand);
        double max = ClientMana.max();
        double current = ClientMana.current();
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        int x = width / 2 - BAR_WIDTH / 2;
        int y = height - 59 - 18;
        GuiComponent.fill(stack, x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, BORDER);
        GuiComponent.fill(stack, x, y, x + BAR_WIDTH, y + BAR_HEIGHT, BACKGROUND);
        int filled = (int) Math.round(BAR_WIDTH * Math.max(0.0, Math.min(1.0, current / max)));
        if (filled > 0) {
            GuiComponent.fill(stack, x, y, x + filled, y + BAR_HEIGHT, FILL);
            GuiComponent.fill(stack, x, y, x + filled, y + 1, FILL_HIGHLIGHT);
        }
        Component label = spell.isPresent() ? spell.get().displayName() : new TranslatableComponent("hud.grimoria.no_spell");
        GuiComponent.drawCenteredString(stack, minecraft.font, label, width / 2, y - 11, spell.isPresent() ? TEXT : TEXT_DIM);
        Component amount = new TranslatableComponent("hud.grimoria.mana", (int) current, (int) max);
        GuiComponent.drawCenteredString(stack, minecraft.font, amount, width / 2, y + BAR_HEIGHT + 3, TEXT);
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
