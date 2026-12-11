package io.github.santiagosantofimio.grimoria.client;

import net.minecraft.network.chat.TranslatableComponent;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.item.CoreType;
import io.github.santiagosantofimio.grimoria.item.SpellTomeItem;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import io.github.santiagosantofimio.grimoria.spell.Mastery;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AltarScreen extends AbstractContainerScreen<AltarMenu> {

    private static final int PANEL = 0xFF2A1A45;
    private static final int PANEL_EDGE = 0xFF9B30FF;
    private static final int PANEL_SHINE = 0xFF4C2F7A;
    private static final int SLOT_BACK = 0xFF140A24;
    private static final int SLOT_EDGE = 0xFF6A47A0;
    private static final int TITLE = 0xFFF1E6FF;
    private static final int LABEL = 0xFFB7A3DC;
    private static final int STATUS_BACK = 0xFF1D1235;
    private static final int CARDS_X = 90;
    private static final int CARDS_Y = 18;
    private static final int CARD_COLUMNS = 6;
    private static final int DETAILS_Y = 69;
    private static final int DETAILS_WIDTH = 144;
    private static final int STATUS_Y = 125;

    private final List<SpellCard> cards = new ArrayList<>();
    private Button studyButton;

    public AltarScreen(AltarMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 248;
        this.imageHeight = 224;
    }

    @Override
    protected void init() {
        super.init();
        cards.clear();
        studyButton = addButton(new Button(leftPos + 32, topPos + AltarMenu.TOME_Y - 2, 52, 20, new TranslatableComponent("gui.grimoria.study"), button -> press(AltarMenu.STUDY_BUTTON)));
        for (int i = 0; i < Spells.ALL.size(); i++) {
            cards.add(addButton(new SpellCard(leftPos + CARDS_X + i % CARD_COLUMNS * SpellCard.SIZE, topPos + CARDS_Y + i / CARD_COLUMNS * SpellCard.SIZE, menu, Spells.ALL.get(i), i, this::press)));
        }
        refresh();
    }

    private void press(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private Optional<Spell> tomeSpell() {
        return Spells.byId(SpellTomeItem.spellId(menu.tome()));
    }

    private void refresh() {
        studyButton.active = tomeSpell().map(spell -> !menu.isLearned(Spells.indexOf(spell.id()))).orElse(false);
        cards.forEach(SpellCard::refresh);
    }

    @Override
    public void tick() {
        super.tick();
        refresh();
    }

    @Override
    public void render(PoseStack stack, int mouseX, int mouseY, float partialTick) {
        renderBackground(stack);
        super.render(stack, mouseX, mouseY, partialTick);
        renderTooltip(stack, mouseX, mouseY);
    }

    private Optional<SpellCard> described(int mouseX, int mouseY) {
        Optional<SpellCard> hovered = cards.stream().filter(card -> card.contains(mouseX, mouseY)).findFirst();
        if (hovered.isPresent()) {
            return hovered;
        }
        return tomeSpell().map(spell -> cards.get(Spells.indexOf(spell.id())));
    }

    private void renderDetails(GuiGraphics graphics, int mouseX, int mouseY) {
        Optional<SpellCard> found = described(mouseX, mouseY);
        if (!found.isPresent()) {
            long known = cards.stream().filter(card -> menu.isLearned(card.index())).count();
            graphics.drawString(font, new TranslatableComponent("gui.grimoria.known_count", known, cards.size()), CARDS_X + 3, DETAILS_Y + 2, LABEL, false);
            return;
        }
        SpellCard card = found.get();
        int index = card.index();
        graphics.drawString(font, card.spell().displayName(), CARDS_X + 3, DETAILS_Y + 2, 0xFF000000 | card.spell().color(), false);
        List<FormattedCharSequence> description = font.split(card.spell().description(), DETAILS_WIDTH);
        for (int line = 0; line < Math.min(3, description.size()); line++) {
            graphics.drawString(font, description.get(line), CARDS_X + 3, DETAILS_Y + 13 + line * 9, LABEL, false);
        }
        if (!menu.isLearned(index)) {
            return;
        }
        int uses = menu.uses(index);
        int level = Mastery.levelFor(uses);
        String seconds = String.format("%.1f", menu.cooldownTicks(index) / 20.0);
        graphics.drawString(font, new TranslatableComponent("gui.grimoria.numbers", menu.cost(index), seconds), CARDS_X + 3, DETAILS_Y + 42, 0xFF6FC3FF, false);
        for (int pip = 0; pip < Mastery.MAX_LEVEL; pip++) {
            int pipX = CARDS_X + DETAILS_WIDTH - 14 + pip * 5;
            graphics.fill(pipX, DETAILS_Y + 3, pipX + 4, DETAILS_Y + 9, pip < level ? 0xFFFFD257 : 0xFF4A3A6E);
        }
    }

    private Component status(int mouseX, int mouseY) {
        for (SpellCard card : cards) {
            if (card.contains(mouseX, mouseY)) {
                return cardStatus(card);
            }
        }
        if (hoveredSlot != null && hoveredSlot.index == AltarMenu.CORE_SLOT) {
            boolean ready = menu.wand().getItem() instanceof WandItem;
            return new TranslatableComponent(ready ? "gui.grimoria.status.core" : "gui.grimoria.status.core_needs_wand");
        }
        if (tomeSpell().isPresent()) {
            Spell spell = tomeSpell().get();
            String key = menu.isLearned(Spells.indexOf(spell.id())) ? "gui.grimoria.status.known" : "gui.grimoria.status.study";
            return new TranslatableComponent(key, spell.coloredName());
        }
        if (!(menu.wand().getItem() instanceof WandItem)) {
            return new TranslatableComponent("gui.grimoria.status.empty");
        }
        boolean any = cards.stream().anyMatch(card -> menu.isLearned(card.index()));
        return new TranslatableComponent(any ? "gui.grimoria.status.choose" : "gui.grimoria.status.no_spells");
    }

    private Component cardStatus(SpellCard card) {
        if (!menu.isLearned(card.index())) {
            return new TranslatableComponent("gui.grimoria.status.locked", card.spell().coloredName());
        }
        if (!(menu.wand().getItem() instanceof WandItem)) {
            return new TranslatableComponent("gui.grimoria.status.need_wand");
        }
        if (card.order() >= 0) {
            return new TranslatableComponent("gui.grimoria.status.remove", card.spell().coloredName());
        }
        if (card.wandFull()) {
            return new TranslatableComponent("gui.grimoria.status.full").withStyle(ChatFormatting.RED);
        }
        return new TranslatableComponent("gui.grimoria.status.add", card.spell().coloredName());
    }

    @Override
    protected void renderBg(PoseStack matrices, float partialTick, int mouseX, int mouseY) {
        GuiGraphics graphics = new GuiGraphics(matrices);
        graphics.fill(leftPos - 2, topPos - 2, leftPos + imageWidth + 2, topPos + imageHeight + 2, 0xFF12091F);
        graphics.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, PANEL_EDGE);
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, PANEL);
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, PANEL_SHINE);
        graphics.fill(leftPos + 6, topPos + STATUS_Y, leftPos + imageWidth - 6, topPos + STATUS_Y + 13, STATUS_BACK);
        for (Slot slot : menu.slots) {
            int x = leftPos + slot.x;
            int y = topPos + slot.y;
            graphics.fill(x - 1, y - 1, x + 17, y + 17, SLOT_EDGE);
            graphics.fill(x, y, x + 16, y + 16, SLOT_BACK);
        }
        graphics.fill(leftPos + CARDS_X, topPos + DETAILS_Y, leftPos + CARDS_X + DETAILS_WIDTH + 6, topPos + STATUS_Y - 3, STATUS_BACK);
        ghost(graphics, AltarMenu.TOME_SLOT, new ItemStack(ModRegistries.SPELL_TOME.get()));
        ghost(graphics, AltarMenu.WAND_SLOT, new ItemStack(ModRegistries.APPRENTICE_WAND.get()));
        ghost(graphics, AltarMenu.CORE_SLOT, new ItemStack(ModContent.EMBER_CORE.get()));
    }

    private void ghost(GuiGraphics graphics, int slotIndex, ItemStack stack) {
        Slot slot = menu.slots.get(slotIndex);
        if (slot.hasItem()) {
            return;
        }
        graphics.renderFakeItem(stack, leftPos + slot.x, topPos + slot.y);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 200.0F);
        graphics.fill(leftPos + slot.x, topPos + slot.y, leftPos + slot.x + 16, topPos + slot.y + 16, 0xB0140A24);
        graphics.pose().popPose();
    }

    @Override
    protected void renderLabels(PoseStack matrices, int mouseX, int mouseY) {
        GuiGraphics graphics = new GuiGraphics(matrices);
        graphics.drawString(font, title, 8, 7, TITLE, false);
        graphics.drawString(font, new TranslatableComponent("gui.grimoria.tome"), 11, AltarMenu.TOME_Y - 11, LABEL, false);
        graphics.drawString(font, new TranslatableComponent("gui.grimoria.wand"), 11, AltarMenu.WAND_Y - 11, LABEL, false);
        if (menu.wand().getItem() instanceof WandItem) {
            WandItem wand = (WandItem) menu.wand().getItem();
            int used = WandItem.imbuedSpells(menu.wand()).size();
            graphics.drawString(font, used + "/" + wand.tier().capacity(), 34, AltarMenu.WAND_Y + 1, TITLE, false);
            for (int i = 0; i < wand.tier().capacity(); i++) {
                graphics.fill(34 + i * 7, AltarMenu.WAND_Y + 11, 39 + i * 7, AltarMenu.WAND_Y + 15, i < used ? PANEL_EDGE : SLOT_BACK);
            }
        }
        graphics.drawString(font, new TranslatableComponent("gui.grimoria.core"), 11, AltarMenu.CORE_Y - 11, LABEL, false);
        CoreType core = WandItem.core(menu.wand());
        if (core != CoreType.NONE) {
            graphics.drawString(font, new TranslatableComponent("core.grimoria." + core.id()), 34, AltarMenu.CORE_Y + 4, TITLE, false);
        }
        renderDetails(graphics, mouseX, mouseY);
        Component status = status(mouseX, mouseY);
        graphics.drawString(font, status, (imageWidth - font.width(status)) / 2, STATUS_Y + 3, TITLE, false);
    }
}
