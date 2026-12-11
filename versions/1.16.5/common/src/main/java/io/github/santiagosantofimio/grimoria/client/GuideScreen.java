package io.github.santiagosantofimio.grimoria.client;

import java.util.Arrays;
import net.minecraft.network.chat.TranslatableComponent;
import com.mojang.blaze3d.vertex.PoseStack;
import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.ModEntities;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.client.guide.GuideCanvas;
import io.github.santiagosantofimio.grimoria.client.guide.GuidePage;
import io.github.santiagosantofimio.grimoria.client.guide.GuidePages;
import io.github.santiagosantofimio.grimoria.ritual.Ritual;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class GuideScreen extends Screen implements GuideCanvas {

    private static final int BOOK_WIDTH = 320;
    private static final int BOOK_HEIGHT = 204;
    private static final int TABS_HEIGHT = 20;
    private static final int LEFT_PAGE_X = 24;
    private static final int RIGHT_PAGE_X = 172;
    private static final int PAGE_Y = 18;
    private static final int TURN_MILLIS = 240;
    private static final double MAX_SCALE = 1.7;
    private static final List<String> CHAPTERS = Arrays.asList("start", "altar", "spells", "wands", "alchemy", "robes", "creatures", "warden");
    private static final int[] RIBBONS = {0xFF6B3FA0, 0xFF3F6FA0, 0xFF8A3FE6, 0xFFB0552F, 0xFF9C7A2E, 0xFF2F7D6A, 0xFF8E3563, 0xFF3F8A4A, 0xFF8A2F2F};

    private static final class Link {

        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final Runnable action;

        public Link(int x, int y, int width, int height, Runnable action) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.action = action;
        }

        public int x() {
            return x;
        }

        public int y() {
            return y;
        }

        public int width() {
            return width;
        }

        public int height() {
            return height;
        }

        public Runnable action() {
            return action;
        }
    }

    private static int spread;

    private final List<GuidePage> pages = new ArrayList<>();
    private final List<Integer> chapterStarts = new ArrayList<>();
    private final List<Link> links = new ArrayList<>();
    private int firstSpellPage;
    private float scale;
    private int originX;
    private int originY;
    private int bookMouseX;
    private int bookMouseY;
    private Component hoveredText;
    private ItemStack hoveredStack = ItemStack.EMPTY;
    private long turnStarted;
    private int turnDirection;

    private GuideScreen() {
        super(new TranslatableComponent("item.grimoria.grimoire"));
    }

    public static void open() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 0.8F));
        minecraft.setScreen(new GuideScreen());
    }

    @Override
    protected void init() {
        double pixel = minecraft.getWindow().getGuiScale();
        double fit = Math.min(MAX_SCALE, Math.min((width - 16.0) / BOOK_WIDTH, (height - 8.0) / (BOOK_HEIGHT + TABS_HEIGHT)));
        scale = (float) Math.max(1.0, Math.floor(fit * pixel) / pixel);
        originX = Math.round((width - BOOK_WIDTH * scale) / 2.0F);
        originY = Math.round((height - (BOOK_HEIGHT + TABS_HEIGHT) * scale) / 2.0F + TABS_HEIGHT * scale);
        build();
        spread = Mth.clamp(spread, 0, lastSpread());
    }

    private void build() {
        pages.clear();
        chapterStarts.clear();
        pages.add(GuidePages.cover());
        pages.add(GuidePages.index(CHAPTERS));
        for (String chapter : CHAPTERS) {
            if (pages.size() % 2 == 1) {
                pages.add(GuidePages.tip(CHAPTERS.get(chapterStarts.size() - 1)));
            }
            chapterStarts.add(pages.size());
            pages.add(GuidePages.chapterOpening(chapter));
            fill(chapter);
        }
    }

    private void fill(String chapter) {
        Component title = new TranslatableComponent("guide.grimoria." + chapter + ".title");
        String body = "guide.grimoria." + chapter + ".text";
        switch (chapter) {
            case "start": {
                pages.add(GuidePages.steps(Arrays.asList(
                        new GuidePages.Step(stack(ModRegistries.ETHER_SHARD), "guide.grimoria.step.mine"),
                        new GuidePages.Step(stack(ModRegistries.APPRENTICE_WAND), "guide.grimoria.step.wand"),
                        new GuidePages.Step(stack(ModRegistries.ARCANE_ALTAR_ITEM), "guide.grimoria.step.altar"),
                        new GuidePages.Step(stack(ModRegistries.SPELL_TOME), "guide.grimoria.step.tome"))));
                pages.addAll(GuidePages.text(font, title, body));
                pages.add(GuidePages.recipes("apprentice_wand", "arcane_dust"));
                break;
            }
            case "altar": {
                pages.addAll(GuidePages.text(font, title, body));
                pages.add(GuidePages.recipes("arcane_altar", "grimoire"));
                pages.addAll(GuidePages.text(font, new TranslatableComponent("guide.grimoria.rituals.title"), "guide.grimoria.rituals.text"));
                pages.add(GuidePages.recipes("arcane_pedestal"));
                for (Ritual ritual : Ritual.values()) {
                    pages.add(GuidePages.ritual(ritual));
                }
                break;
            }
            case "spells": {
                pages.add(GuidePages.spellIndex());
                if (pages.size() % 2 == 1) {
                    pages.addAll(GuidePages.text(font, title, body));
                }
                firstSpellPage = pages.size();
                for (int i = 0; i < Spells.ALL.size(); i++) {
                    pages.add(GuidePages.spell(i));
                }
                break;
            }
            case "wands": {
                pages.addAll(GuidePages.text(font, title, body));
                pages.add(GuidePages.recipes("apprentice_wand", "adept_wand"));
                pages.add(GuidePages.recipes("master_staff", "archmage_scepter"));
                pages.addAll(GuidePages.text(font, new TranslatableComponent("guide.grimoria.cores.title"), "guide.grimoria.cores.text"));
                pages.add(GuidePages.recipes("ember_core", "crystal_core"));
                pages.add(GuidePages.recipes("wind_core", "time_core"));
                break;
            }
            case "alchemy": {
                pages.addAll(GuidePages.text(font, title, body));
                pages.add(GuidePages.recipes("moonbloom_seeds", "mana_elixir"));
                pages.add(GuidePages.recipes("greater_mana_elixir", "mana_obelisk"));
                break;
            }
            case "robes": {
                pages.addAll(GuidePages.text(font, title, body));
                pages.add(GuidePages.recipes("mage_cloth", "mage_hood"));
                pages.add(GuidePages.recipes("mage_robe", "mage_leggings"));
                pages.add(GuidePages.recipes("mage_boots"));
                break;
            }
            case "creatures": {
                pages.add(GuidePages.creature("wisp", creature(() -> ModEntities.WISP.get().create(minecraft.level)), 55.0F, 0.28F,
                        Arrays.asList(stack(ModContent.WISP_ESSENCE))));
                pages.add(GuidePages.creature("rogue_mage", creature(() -> ModEntities.ROGUE_MAGE.get().create(minecraft.level)), 29.0F, 0.0F,
                        Arrays.asList(stack(ModRegistries.ARCANE_DUST), stack(ModContent.MAGE_CLOTH), stack(ModRegistries.SPELL_TOME))));
                break;
            }
            default: {
                pages.add(GuidePages.creature("grimoire_warden", creature(() -> ModEntities.GRIMOIRE_WARDEN.get().create(minecraft.level)), 17.5F, 0.0F,
                        Arrays.asList(stack(ModContent.ARCANE_HEART), stack(ModRegistries.SPELL_TOME), stack(ModContent.ETHER_BLOCK_ITEM))));
                pages.addAll(GuidePages.text(font, title, body));
                pages.add(GuidePages.recipes("arcane_seal", "archmage_scepter"));
                break;
            }
        }
    }

    private static Supplier<ItemStack> stack(Supplier<Item> item) {
        return () -> new ItemStack(item.get());
    }

    private static Supplier<LivingEntity> creature(Supplier<? extends LivingEntity> factory) {
        LivingEntity[] cache = new LivingEntity[1];
        return () -> {
            if (cache[0] == null && Minecraft.getInstance().level != null) {
                cache[0] = factory.get();
            }
            return cache[0];
        };
    }

    private int lastSpread() {
        return (pages.size() - 1) / 2;
    }

    private void show(int target, boolean animate) {
        int next = Mth.clamp(target, 0, lastSpread());
        if (next == spread) {
            return;
        }
        turnDirection = next > spread ? 1 : -1;
        turnStarted = animate ? Util.getMillis() : 0L;
        spread = next;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    @Override
    public void goToSpell(int index) {
        show((firstSpellPage + index) / 2, true);
    }

    @Override
    public void goToChapter(int index) {
        show(chapterStarts.get(index) / 2, true);
    }

    @Override
    public Font font() {
        return font;
    }

    @Override
    public int mouseX() {
        return bookMouseX;
    }

    @Override
    public int mouseY() {
        return bookMouseY;
    }

    @Override
    public void link(int x, int y, int width, int height, Runnable action) {
        links.add(new Link(x, y, width, height, action));
    }

    @Override
    public void tooltip(Component text) {
        hoveredText = text;
    }

    @Override
    public void item(GuiGraphics graphics, ItemStack stack, int x, int y) {
        if (stack.isEmpty()) {
            return;
        }
        graphics.renderItem(stack, x, y);
        if (hovering(x, y, 16, 16)) {
            hoveredStack = stack;
        }
    }

    @Override
    public void render(PoseStack matrices, int mouseX, int mouseY, float partialTick) {
        GuiGraphics graphics = new GuiGraphics(matrices);
        renderBackground(matrices);
        links.clear();
        hoveredText = null;
        hoveredStack = ItemStack.EMPTY;
        bookMouseX = (int) Math.floor((mouseX - originX) / scale);
        bookMouseY = (int) Math.floor((mouseY - originY) / scale);
        graphics.pose().pushPose();
        graphics.pose().translate(originX, originY, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        drawRibbons(graphics);
        graphics.blit(Constants.id("textures/gui/guide/book.png"), 0, 0, BOOK_WIDTH, BOOK_HEIGHT, 0.0F, 0.0F, 640, 408, 640, 408);
        drawPage(graphics, spread * 2, LEFT_PAGE_X);
        drawPage(graphics, spread * 2 + 1, RIGHT_PAGE_X);
        drawCorners(graphics);
        drawTurningLeaf(graphics);
        graphics.pose().popPose();
        if (!hoveredStack.isEmpty()) {
            graphics.renderTooltip(font, hoveredStack, mouseX, mouseY);
        } else if (hoveredText != null) {
            graphics.renderTooltip(font, hoveredText, mouseX, mouseY);
        }
    }

    private void drawPage(GuiGraphics graphics, int index, int x) {
        if (index >= pages.size()) {
            return;
        }
        pages.get(index).draw(graphics, this, x, PAGE_Y);
        if (index > 1) {
            String number = Integer.toString(index - 1);
            graphics.drawString(font, number, x + (GuidePage.WIDTH - font.width(number)) / 2, PAGE_Y + GuidePage.HEIGHT + 3, GuidePages.INK_SOFT, false);
        }
    }

    private int currentChapter() {
        int found = -1;
        for (int i = 0; i < chapterStarts.size(); i++) {
            if (chapterStarts.get(i) <= spread * 2) {
                found = i;
            }
        }
        return found;
    }

    private void drawRibbons(GuiGraphics graphics) {
        List<Item> icons = Arrays.asList(ModContent.GRIMOIRE.get(), ModRegistries.ETHER_SHARD.get(), ModRegistries.ARCANE_ALTAR_ITEM.get(),
                ModRegistries.SPELL_TOME.get(), ModRegistries.APPRENTICE_WAND.get(), ModContent.MANA_ELIXIR.get(), ModContent.MAGE_ROBE.get(),
                ModContent.WISP_ESSENCE.get(), ModContent.ARCANE_HEART.get());
        int selected = currentChapter() + 1;
        for (int i = 0; i < icons.size(); i++) {
            boolean left = i < 5;
            int x = left ? 30 + i * 24 : 174 + (i - 5) * 28;
            boolean hovered = hovering(x, -TABS_HEIGHT, 22, TABS_HEIGHT + 6);
            int y = i == selected ? -18 : hovered ? -15 : -11;
            graphics.fill(x, y, x + 22, 14, 0xFF1A1024);
            graphics.fill(x + 1, y + 1, x + 21, 14, RIBBONS[i]);
            graphics.fill(x + 1, y + 1, x + 21, y + 2, 0x50FFFFFF);
            graphics.renderItem(new ItemStack(icons.get(i)), x + 3, y + 1);
            int chapter = i - 1;
            if (hovered) {
                tooltip(chapter < 0 ? new TranslatableComponent("guide.grimoria.contents") : new TranslatableComponent("guide.grimoria." + CHAPTERS.get(chapter) + ".title"));
            }
            link(x, -TABS_HEIGHT, 22, TABS_HEIGHT + 6, () -> show(chapter < 0 ? 0 : chapterStarts.get(chapter) / 2, true));
        }
    }

    private void drawCorners(GuiGraphics graphics) {
        if (spread > 0) {
            corner(graphics, 18, "◀", -1);
        }
        if (spread < lastSpread()) {
            corner(graphics, BOOK_WIDTH - 36, "▶", 1);
        }
    }

    private void corner(GuiGraphics graphics, int x, String arrow, int step) {
        int y = BOOK_HEIGHT - 28;
        boolean hovered = hovering(x, y, 18, 16);
        graphics.fill(x, y, x + 18, y + 14, hovered ? 0xFF5B2C86 : 0x805A3F28);
        graphics.drawString(font, arrow, x + (18 - font.width(arrow)) / 2, y + 3, 0xFFFFF2D2, false);
        link(x, y, 18, 16, () -> show(spread + step, true));
    }

    private void drawTurningLeaf(GuiGraphics graphics) {
        long elapsed = Util.getMillis() - turnStarted;
        if (elapsed >= TURN_MILLIS) {
            return;
        }
        float eased = 1.0F - (float) Math.pow(1.0F - elapsed / (float) TURN_MILLIS, 3.0);
        float edge = turnDirection > 0 ? 1.0F - 2.0F * eased : 2.0F * eased - 1.0F;
        int spine = BOOK_WIDTH / 2;
        int reach = Math.round(edge * 142.0F);
        int from = Math.min(spine, spine + reach);
        int to = Math.max(spine, spine + reach);
        int lift = Math.round((1.0F - Math.abs(edge)) * 5.0F);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 400.0F);
        graphics.fill(from, 12 - lift, to, 187 - lift, 0xFFF1E2C0);
        graphics.fill(spine + reach - 1, 12 - lift, spine + reach + 1, 187 - lift, 0xFFB89A6A);
        graphics.fillGradient(from, 187 - lift, to, 190, 0x40000000, 0x00000000);
        graphics.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = (int) Math.floor((mouseX - originX) / scale);
        int y = (int) Math.floor((mouseY - originY) / scale);
        for (Link link : links) {
            if (x >= link.x() && y >= link.y() && x < link.x() + link.width() && y < link.y() + link.height()) {
                link.action().run();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        if (scrollY != 0.0) {
            show(spread + (scrollY < 0.0 ? 1 : -1), true);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_D) {
            show(spread + 1, false);
            return true;
        }
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_A) {
            show(spread - 1, false);
            return true;
        }
        if (key == GLFW.GLFW_KEY_HOME) {
            show(0, false);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
