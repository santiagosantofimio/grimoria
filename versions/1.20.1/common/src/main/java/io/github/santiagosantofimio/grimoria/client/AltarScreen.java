package io.github.santiagosantofimio.grimoria.client;

import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

public class AltarScreen extends AbstractContainerScreen<AltarMenu> {

    private static final int PANEL = 0xFF2A1A45;
    private static final int PANEL_BORDER = 0xFF9B30FF;
    private static final int SLOT_BACK = 0xFF140A24;
    private static final int SLOT_EDGE = 0xFF5A3A8A;

    private final List<Button> spellButtons = new ArrayList<>();
    private Button studyButton;

    public AltarScreen(AltarMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        spellButtons.clear();
        studyButton = addRenderableWidget(Button.builder(Component.translatable("gui.grimoria.study"), button -> press(AltarMenu.STUDY_BUTTON))
                .bounds(leftPos + 48, topPos + 24, 38, 16)
                .build());
        for (int i = 0; i < Spells.ALL.size(); i++) {
            int buttonId = i + 1;
            Button button = addRenderableWidget(Button.builder(Spells.ALL.get(i).displayName(), pressed -> press(buttonId))
                    .bounds(leftPos + 92, topPos + 8 + i * 12, 76, 11)
                    .build());
            spellButtons.add(button);
        }
        refreshButtons();
    }

    private void press(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private void refreshButtons() {
        for (int i = 0; i < spellButtons.size(); i++) {
            Button button = spellButtons.get(i);
            boolean learned = menu.isLearned(i);
            boolean imbued = menu.isImbued(i);
            button.active = learned && menu.hasWand();
            Component name = Spells.ALL.get(i).displayName();
            button.setMessage(imbued ? Component.literal("✔ ").append(name) : name);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refreshButtons();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, PANEL_BORDER);
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, PANEL);
        for (Slot slot : menu.slots) {
            int x = leftPos + slot.x;
            int y = topPos + slot.y;
            graphics.fill(x - 1, y - 1, x + 17, y + 17, SLOT_EDGE);
            graphics.fill(x, y, x + 16, y + 16, SLOT_BACK);
        }
    }
}
