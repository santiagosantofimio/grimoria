package io.github.santiagosantofimio.grimoria.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;

import java.util.function.IntConsumer;

final class SpellCard extends AbstractButton {

    static final int SIZE = 24;

    private final AltarMenu menu;
    private final Spell spell;
    private final int index;
    private final IntConsumer press;

    SpellCard(int x, int y, AltarMenu menu, Spell spell, int index, IntConsumer press) {
        super(x, y, SIZE, SIZE, spell.displayName());
        this.menu = menu;
        this.spell = spell;
        this.index = index;
        this.press = press;
    }

    Spell spell() {
        return spell;
    }

    int index() {
        return index;
    }

    int order() {
        return WandItem.imbuedSpells(menu.wand()).indexOf(spell.id());
    }

    boolean wandFull() {
        return menu.wand().getItem() instanceof WandItem wand && WandItem.imbuedSpells(menu.wand()).size() >= wand.tier().capacity();
    }

    boolean contains(int mouseX, int mouseY) {
        return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    void refresh() {
        active = menu.isLearned(index) && menu.wand().getItem() instanceof WandItem && (order() >= 0 || !wandFull());
    }

    @Override
    public void onPress() {
        press.accept(index + 1);
    }

    @Override
    public void renderButton(PoseStack matrices, int mouseX, int mouseY, float partialTick) {
        GuiGraphics graphics = new GuiGraphics(matrices);
        Font font = Minecraft.getInstance().font;
        boolean learned = menu.isLearned(index);
        int order = order();
        int x = this.x;
        int y = this.y;
        boolean hovered = contains(mouseX, mouseY) || isFocused();
        int edge = order >= 0 ? 0xFF000000 | spell.color() : hovered ? 0xFFE6D2FF : 0xFF4A3277;
        graphics.fill(x + 1, y + 1, x + SIZE - 1, y + SIZE - 1, edge);
        graphics.fill(x + 2, y + 2, x + SIZE - 2, y + SIZE - 2, hovered ? 0xFF3A2561 : 0xFF1D1235);
        if (order >= 0) {
            graphics.fill(x + 2, y + 2, x + SIZE - 2, y + SIZE - 2, 0x50000000 | spell.color());
        }
        SpellIcons.draw(graphics, spell, x + 4, y + 4);
        if (!learned) {
            graphics.fill(x + 2, y + 2, x + SIZE - 2, y + SIZE - 2, 0xC81D1235);
            graphics.drawString(font, "?", x + 10, y + 8, 0xFF8F7FB0, false);
        }
        if (order >= 0) {
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, 0.0F, 200.0F);
            graphics.drawString(font, Integer.toString(order + 1), x + SIZE - 8, y + SIZE - 10, 0xFFFFFFFF, true);
            graphics.pose().popPose();
        }
    }

    @Override
    public void updateNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
