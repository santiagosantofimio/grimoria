package io.github.santiagosantofimio.grimoria.client.guide;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import io.github.santiagosantofimio.grimoria.Constants;
import io.github.santiagosantofimio.grimoria.ModContent;
import io.github.santiagosantofimio.grimoria.ModRegistries;
import io.github.santiagosantofimio.grimoria.config.GrimoriaConfig;
import io.github.santiagosantofimio.grimoria.ritual.Ritual;
import io.github.santiagosantofimio.grimoria.client.ClientMana;
import io.github.santiagosantofimio.grimoria.client.SpellIcons;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import io.github.santiagosantofimio.grimoria.client.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public final class GuidePages {

    public static final int INK = 0xFF3B2A1E;
    public static final int INK_SOFT = 0xFF7A6247;
    public static final int ACCENT = 0xFF5B2C86;
    private static final int LINE = 10;
    private static final int TEXT_TOP = 18;
    private static final int LINES_PER_PAGE = 14;

    private GuidePages() {
    }

    private static void centered(GuiGraphics graphics, Font font, Component text, int x, int y, int color) {
        graphics.drawString(font, text, x + (GuidePage.WIDTH - font.width(text)) / 2, y, color, false);
    }

    private static void heading(GuiGraphics graphics, Font font, Component text, int x, int y) {
        centered(graphics, font, text, x, y + 1, ACCENT);
        int middle = x + GuidePage.WIDTH / 2;
        graphics.fill(middle - 44, y + 12, middle + 44, y + 13, 0x806B4A2A);
        graphics.fill(middle - 2, y + 10, middle + 2, y + 15, ACCENT);
    }

    private static void big(GuiGraphics graphics, Font font, Component text, int x, int y, float scale, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x + GuidePage.WIDTH / 2.0F, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, text, -font.width(text) / 2, 0, color, false);
        graphics.pose().popPose();
    }

    public static void art(GuiGraphics graphics, String name, int x, int y, int size) {
        graphics.blit(Constants.id("textures/gui/guide/" + name + ".png"), x, y, size, size, 0.0F, 0.0F, 192, 192, 192, 192);
    }

    private static float bob(float amplitude) {
        return Mth.sin(Util.getMillis() / 500.0F) * amplitude;
    }

    public static GuidePage cover() {
        return (graphics, canvas, x, y) -> {
            Font font = canvas.font();
            big(graphics, font, new TranslatableComponent("item.grimoria.grimoire"), x, y + 6, 2.0F, ACCENT);
            centered(graphics, font, new TranslatableComponent("guide.grimoria.subtitle"), x, y + 27, INK_SOFT);
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, bob(2.0F), 0.0F);
            art(graphics, "altar", x + 20, y + 42, 84);
            graphics.pose().popPose();
            int line = y + 134;
            for (FormattedCharSequence text : font.split(new TranslatableComponent("guide.grimoria.welcome"), GuidePage.WIDTH)) {
                graphics.drawString(font, text, x + (GuidePage.WIDTH - font.width(text)) / 2, line, INK, false);
                line += LINE;
            }
        };
    }

    public static GuidePage index(List<String> chapters) {
        return (graphics, canvas, x, y) -> {
            Font font = canvas.font();
            heading(graphics, font, new TranslatableComponent("guide.grimoria.contents"), x, y);
            for (int i = 0; i < chapters.size(); i++) {
                int cellX = x + i % 2 * 62;
                int cellY = y + 18 + i / 2 * 36;
                boolean hovered = canvas.hovering(cellX, cellY, 62, 36);
                if (hovered) {
                    graphics.fill(cellX + 2, cellY, cellX + 60, cellY + 35, 0x305B2C86);
                }
                art(graphics, chapters.get(i), cellX + 18, cellY + (hovered ? -1 : 1), 26);
                Component title = new TranslatableComponent("guide.grimoria." + chapters.get(i) + ".title");
                graphics.drawString(font, title, cellX + 31 - font.width(title) / 2, cellY + 27, hovered ? ACCENT : INK, false);
                int target = i;
                canvas.link(cellX, cellY, 62, 36, () -> canvas.goToChapter(target));
            }
        };
    }

    public static GuidePage chapterOpening(String chapter) {
        return (graphics, canvas, x, y) -> {
            Font font = canvas.font();
            big(graphics, font, new TranslatableComponent("guide.grimoria." + chapter + ".title"), x, y + 4, 1.5F, ACCENT);
            graphics.fill(x + 22, y + 20, x + GuidePage.WIDTH - 22, y + 21, 0x806B4A2A);
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, bob(1.5F), 0.0F);
            art(graphics, chapter, x + 6, y + 30, 112);
            graphics.pose().popPose();
        };
    }

    public static GuidePage tip(String chapter) {
        return (graphics, canvas, x, y) -> {
            Font font = canvas.font();
            heading(graphics, font, new TranslatableComponent("guide.grimoria.tip"), x, y);
            List<FormattedCharSequence> lines = font.split(new TranslatableComponent("guide.grimoria." + chapter + ".tip"), GuidePage.WIDTH - 16);
            int top = y + 60 - lines.size() * LINE / 2;
            graphics.fill(x + 4, top - 8, x + GuidePage.WIDTH - 4, top + lines.size() * LINE + 6, 0x30795A36);
            graphics.fill(x + 4, top - 8, x + 6, top + lines.size() * LINE + 6, ACCENT);
            for (int i = 0; i < lines.size(); i++) {
                graphics.drawString(font, lines.get(i), x + 12, top + i * LINE, INK, false);
            }
            graphics.pose().pushPose();
            graphics.pose().translate(0.0F, bob(1.0F), 0.0F);
            art(graphics, chapter, x + GuidePage.WIDTH / 2 - 20, y + 114, 40);
            graphics.pose().popPose();
        };
    }

    public static List<GuidePage> text(Font font, Component heading, String key) {
        List<FormattedCharSequence> lines = font.split(new TranslatableComponent(key), GuidePage.WIDTH);
        List<GuidePage> pages = new ArrayList<>();
        for (int first = 0; first < lines.size(); first += LINES_PER_PAGE) {
            List<FormattedCharSequence> slice = lines.subList(first, Math.min(lines.size(), first + LINES_PER_PAGE));
            pages.add((graphics, canvas, x, y) -> {
                heading(graphics, canvas.font(), heading, x, y);
                for (int i = 0; i < slice.size(); i++) {
                    graphics.drawString(canvas.font(), slice.get(i), x, y + TEXT_TOP + i * LINE, INK, false);
                }
            });
        }
        return pages;
    }

    public static final class Step {

        private final Supplier<ItemStack> icon;
        private final String key;

        public Step(Supplier<ItemStack> icon, String key) {
            this.icon = icon;
            this.key = key;
        }

        public Supplier<ItemStack> icon() {
            return icon;
        }

        public String key() {
            return key;
        }
    }

    public static GuidePage steps(List<Step> steps) {
        return (graphics, canvas, x, y) -> {
            Font font = canvas.font();
            heading(graphics, font, new TranslatableComponent("guide.grimoria.steps"), x, y);
            for (int i = 0; i < steps.size(); i++) {
                int rowY = y + 20 + i * 35;
                graphics.fill(x, rowY, x + 22, rowY + 22, 0x40795A36);
                canvas.item(graphics, steps.get(i).icon().get(), x + 3, rowY + 3);
                graphics.drawString(font, Integer.toString(i + 1), x + 25, rowY, ACCENT, false);
                List<FormattedCharSequence> lines = font.split(new TranslatableComponent(steps.get(i).key()), GuidePage.WIDTH - 34);
                for (int line = 0; line < Math.min(3, lines.size()); line++) {
                    graphics.drawString(font, lines.get(line), x + 33, rowY + line * LINE, INK, false);
                }
                if (i < steps.size() - 1) {
                    graphics.fill(x + 10, rowY + 24, x + 12, rowY + 33, 0x80795A36);
                }
            }
        };
    }

    public static GuidePage ritual(Ritual ritual) {
        return (graphics, canvas, x, y) -> {
            Font font = canvas.font();
            heading(graphics, font, new TranslatableComponent("ritual.grimoria." + ritual.id()), x, y);
            int middle = x + GuidePage.WIDTH / 2;
            List<ItemStack> offerings = new ArrayList<>();
            ritual.ingredients().forEach(item -> offerings.add(new ItemStack(item)));
            if (ritual.needsRobe()) {
                offerings.add(0, new ItemStack(ModContent.MAGE_ROBE.get()));
            }
            int[][] spots = {{0, -26}, {26, 0}, {0, 26}, {-26, 0}};
            int centre = y + 56;
            graphics.fill(middle - 1, centre - 26, middle + 1, centre + 26, 0x40795A36);
            graphics.fill(middle - 26, centre - 1, middle + 26, centre + 1, 0x40795A36);
            graphics.fill(middle - 10, centre - 10, middle + 10, centre + 10, 0xFF5B2C86);
            canvas.item(graphics, new ItemStack(ModRegistries.ARCANE_ALTAR_ITEM.get()), middle - 8, centre - 8);
            for (int i = 0; i < spots.length; i++) {
                int slotX = middle + spots[i][0] - 9;
                int slotY = centre + spots[i][1] - 9;
                graphics.fill(slotX, slotY, slotX + 18, slotY + 18, 0xFFE4CFA0);
                canvas.item(graphics, offerings.get(i), slotX + 1, slotY + 1);
            }
            centered(graphics, font, new TranslatableComponent("guide.grimoria.ritual_cost", Math.round(GrimoriaConfig.get().ritualManaCost(ritual))), x, y + 96, INK_SOFT);
            List<FormattedCharSequence> lines = font.split(new TranslatableComponent("ritual.grimoria." + ritual.id() + ".text"), GuidePage.WIDTH);
            for (int i = 0; i < Math.min(5, lines.size()); i++) {
                graphics.drawString(font, lines.get(i), x, y + 109 + i * LINE, INK, false);
            }
        };
    }

    public static GuidePage recipes(String... ids) {
        return (graphics, canvas, x, y) -> {
            for (int i = 0; i < ids.length; i++) {
                recipe(graphics, canvas, ids[i], x, y + i * 80);
            }
        };
    }

    private static Optional<? extends Recipe<?>> recipe(String id) {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level == null ? Optional.empty() : minecraft.level.getRecipeManager().byKey(Constants.id(id));
    }

    private static ItemStack current(Ingredient ingredient) {
        ItemStack[] options = ingredient.getItems();
        return options.length == 0 ? ItemStack.EMPTY : options[(int) (Util.getMillis() / 1000L % options.length)];
    }

    private static void recipe(GuiGraphics graphics, GuideCanvas canvas, String id, int x, int y) {
        Optional<? extends Recipe<?>> found = recipe(id);
        Minecraft minecraft = Minecraft.getInstance();
        if (!found.isPresent() || minecraft.level == null) {
            return;
        }
        Recipe<?> recipe = found.get();
        ItemStack result = recipe.getResultItem();
        Font font = canvas.font();
        Component name = result.getHoverName();
        centered(graphics, font, new TextComponent(font.plainSubstrByWidth(name.getString(), GuidePage.WIDTH)), x, y + 1, ACCENT);
        List<Ingredient> ingredients = recipe.getIngredients();
        int width = recipe instanceof ShapedRecipe ? ((ShapedRecipe) recipe).getWidth() : 3;
        for (int cell = 0; cell < 9; cell++) {
            int slotX = x + 8 + cell % 3 * 19;
            int slotY = y + 13 + cell / 3 * 19;
            graphics.fill(slotX, slotY, slotX + 18, slotY + 18, 0x40795A36);
        }
        for (int i = 0; i < ingredients.size(); i++) {
            int column = i % width;
            int row = i / width;
            canvas.item(graphics, current(ingredients.get(i)), x + 9 + column * 19, y + 14 + row * 19);
        }
        graphics.drawString(font, "➜", x + 72, y + 37, INK_SOFT, false);
        graphics.fill(x + 88, y + 29, x + 114, y + 55, 0x665B2C86);
        graphics.fill(x + 90, y + 31, x + 112, y + 53, 0xFFF3E2BC);
        canvas.item(graphics, result, x + 93, y + 34);
        if (result.getCount() > 1) {
            graphics.drawString(font, "x" + result.getCount(), x + 96, y + 58, INK, false);
        }
    }

    public static GuidePage spellIndex() {
        return (graphics, canvas, x, y) -> {
            heading(graphics, canvas.font(), new TranslatableComponent("guide.grimoria.pick_spell"), x, y);
            for (int i = 0; i < Spells.ALL.size(); i++) {
                Spell spell = Spells.ALL.get(i);
                int cellX = x + 8 + i % 3 * 38;
                int cellY = y + 22 + i / 3 * 34;
                boolean hovered = canvas.hovering(cellX, cellY, 30, 30);
                graphics.fill(cellX, cellY, cellX + 30, cellY + 30, hovered ? 0xFF000000 | spell.color() : 0xFF5A3F28);
                graphics.fill(cellX + 2, cellY + 2, cellX + 28, cellY + 28, 0xFF241536);
                SpellIcons.draw(graphics, spell, cellX + 7, cellY + 7);
                if (ClientMana.isLearned(i)) {
                    graphics.pose().pushPose();
                    graphics.pose().translate(0.0F, 0.0F, 200.0F);
                    graphics.drawString(canvas.font(), "✔", cellX + 22, cellY + 21, 0xFF7CE38B, true);
                    graphics.pose().popPose();
                }
                if (hovered) {
                    canvas.tooltip(spell.coloredName());
                }
                int target = i;
                canvas.link(cellX, cellY, 30, 30, () -> canvas.goToSpell(target));
            }
        };
    }

    public static GuidePage spell(int index) {
        return (graphics, canvas, x, y) -> {
            Spell spell = Spells.ALL.get(index);
            Font font = canvas.font();
            int middle = x + GuidePage.WIDTH / 2;
            graphics.fill(middle - 23, y + 2, middle + 23, y + 48, 0xFF000000 | spell.color());
            graphics.fill(middle - 21, y + 4, middle + 21, y + 46, 0xFF241536);
            graphics.pose().pushPose();
            graphics.pose().translate(middle - 16.0F, y + 9.0F + bob(1.0F), 0.0F);
            graphics.pose().scale(2.0F, 2.0F, 1.0F);
            SpellIcons.draw(graphics, spell, 0, 0);
            graphics.pose().popPose();
            centered(graphics, font, spell.displayName(), x, y + 53, ACCENT);
            List<FormattedCharSequence> lines = font.split(spell.description(), GuidePage.WIDTH);
            for (int i = 0; i < Math.min(4, lines.size()); i++) {
                graphics.drawString(font, lines.get(i), x + (GuidePage.WIDTH - font.width(lines.get(i))) / 2, y + 65 + i * LINE, INK, false);
            }
            String seconds = String.format("%.1f", spell.stats().cooldownTicks() / 20.0);
            long cost = Math.round(ClientMana.cost(index) > 0.0 ? ClientMana.cost(index) : spell.stats().manaCost());
            centered(graphics, font, new TranslatableComponent("gui.grimoria.numbers", cost, seconds), x, y + 108, INK_SOFT);
            graphics.fill(x + 10, y + 119, x + GuidePage.WIDTH - 10, y + 120, 0x806B4A2A);
            recipe("tome_" + spell.id()).ifPresent(tome -> {
                List<Ingredient> ingredients = tome.getIngredients();
                for (int i = 0; i < ingredients.size(); i++) {
                    int slotX = middle - ingredients.size() * 10 + i * 20;
                    graphics.fill(slotX, y + 124, slotX + 18, y + 142, 0x40795A36);
                    canvas.item(graphics, current(ingredients.get(i)), slotX + 1, y + 125);
                }
            });
            boolean learned = ClientMana.isLearned(index);
            Component state = new TranslatableComponent(learned ? "guide.grimoria.learned" : "guide.grimoria.not_learned");
            centered(graphics, font, state, x, y + 148, learned ? 0xFF2F7D3A : INK_SOFT);
        };
    }

    private static void portrait(GuiGraphics graphics, LivingEntity shown, int x, int y, float scale) {
        RenderSystem.pushMatrix();
        RenderSystem.multMatrix(graphics.pose().last().pose());
        RenderSystem.translatef(x, y, 1050.0F);
        RenderSystem.scalef(1.0F, 1.0F, -1.0F);
        PoseStack local = new PoseStack();
        local.translate(0.0, 0.0, 1000.0);
        local.scale(scale, scale, scale);
        local.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
        local.mulPose(Vector3f.XP.rotationDegrees(-6.0F));
        EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        dispatcher.setRenderShadow(false);
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        RenderSystem.runAsFancy(() -> dispatcher.render(shown, 0.0, 0.0, 0.0, 0.0F, 1.0F, local, buffers, 15728880));
        buffers.endBatch();
        dispatcher.setRenderShadow(true);
        RenderSystem.popMatrix();
        Lighting.setupFor3DItems();
    }

    public static GuidePage creature(String key, Supplier<LivingEntity> entity, float scale, float rise, List<Supplier<ItemStack>> drops) {
        return (graphics, canvas, x, y) -> {
            Font font = canvas.font();
            LivingEntity shown = entity.get();
            heading(graphics, font, new TranslatableComponent("entity.grimoria." + key), x, y);
            int middle = x + GuidePage.WIDTH / 2;
            graphics.fill(x + 8, y + 18, x + GuidePage.WIDTH - 8, y + 90, 0x30795A36);
            graphics.fill(middle - 24, y + 84, middle + 24, y + 87, 0x40000000);
            if (shown != null) {
                float turn = 180.0F + Mth.sin(Util.getMillis() / 1400.0F) * 35.0F;
                shown.yBodyRot = turn;
                shown.yRot = turn;
                shown.yHeadRot = turn;
                shown.yHeadRotO = turn;
                shown.tickCount = (int) (Util.getMillis() / 50L);
                portrait(graphics, shown, middle, y + 85 - (int) (rise * scale), scale);
                centered(graphics, font, new TranslatableComponent("guide.grimoria.health", (int) shown.getMaxHealth()), x, y + 93, 0xFF9B2C3F);
            }
            List<FormattedCharSequence> lines = font.split(new TranslatableComponent("guide.grimoria." + key + ".text"), GuidePage.WIDTH);
            for (int i = 0; i < Math.min(4, lines.size()); i++) {
                graphics.drawString(font, lines.get(i), x, y + 105 + i * LINE, INK, false);
            }
            graphics.drawString(font, new TranslatableComponent("guide.grimoria.drops"), x, y + 149, INK_SOFT, false);
            int dropX = x + GuidePage.WIDTH - drops.size() * 18;
            for (int i = 0; i < drops.size(); i++) {
                canvas.item(graphics, drops.get(i).get(), dropX + i * 18, y + 144);
            }
        };
    }
}
