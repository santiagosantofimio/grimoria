package io.github.santiagosantofimio.grimoria;

import io.github.santiagosantofimio.grimoria.block.AltarBlock;
import io.github.santiagosantofimio.grimoria.item.SpellTomeItem;
import io.github.santiagosantofimio.grimoria.item.StackData;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.item.WandTier;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import io.github.santiagosantofimio.grimoria.platform.Services;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.core.Registry;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.OreBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ModRegistries {

    public static final Supplier<Block> ETHER_ORE = Services.REGISTRAR.register(
            Registry.BLOCK, Constants.id("ether_ore"),
            () -> new OreBlock(BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK)
                    .strength(3.0F, 3.0F).requiresCorrectToolForDrops().sound(SoundType.STONE), UniformInt.of(1, 4)));

    public static final Supplier<Block> DEEPSLATE_ETHER_ORE = Services.REGISTRAR.register(
            Registry.BLOCK, Constants.id("deepslate_ether_ore"),
            () -> new OreBlock(BlockBehaviour.Properties.copy(Blocks.AMETHYST_BLOCK)
                    .strength(4.5F, 3.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE), UniformInt.of(1, 4)));

    public static final Supplier<Block> ARCANE_ALTAR = Services.REGISTRAR.register(
            Registry.BLOCK, Constants.id("arcane_altar"),
            () -> new AltarBlock(BlockBehaviour.Properties.of(Material.STONE, MaterialColor.COLOR_PURPLE).strength(3.5F, 1200.0F)
                    .requiresCorrectToolForDrops().lightLevel(state -> 7).sound(SoundType.AMETHYST)));

    public static final Supplier<Item> ETHER_ORE_ITEM = Services.REGISTRAR.register(
            Registry.ITEM, Constants.id("ether_ore"), () -> new BlockItem(ETHER_ORE.get(), new Item.Properties()));

    public static final Supplier<Item> DEEPSLATE_ETHER_ORE_ITEM = Services.REGISTRAR.register(
            Registry.ITEM, Constants.id("deepslate_ether_ore"), () -> new BlockItem(DEEPSLATE_ETHER_ORE.get(), new Item.Properties()));

    public static final Supplier<Item> ARCANE_ALTAR_ITEM = Services.REGISTRAR.register(
            Registry.ITEM, Constants.id("arcane_altar"), () -> new BlockItem(ARCANE_ALTAR.get(), new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final Supplier<Item> ETHER_SHARD = Services.REGISTRAR.register(
            Registry.ITEM, Constants.id("ether_shard"), () -> new Item(new Item.Properties()));

    public static final Supplier<Item> ARCANE_DUST = Services.REGISTRAR.register(
            Registry.ITEM, Constants.id("arcane_dust"), () -> new Item(new Item.Properties()));

    public static final Supplier<Item> SPELL_TOME = Services.REGISTRAR.register(
            Registry.ITEM, Constants.id("spell_tome"), () -> new SpellTomeItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final Supplier<Item> APPRENTICE_WAND = Services.REGISTRAR.register(
            Registry.ITEM, Constants.id("apprentice_wand"), () -> new WandItem(new Item.Properties().stacksTo(1), WandTier.APPRENTICE));

    public static final Supplier<Item> ADEPT_WAND = Services.REGISTRAR.register(
            Registry.ITEM, Constants.id("adept_wand"), () -> new WandItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON), WandTier.ADEPT));

    public static final Supplier<Item> MASTER_STAFF = Services.REGISTRAR.register(
            Registry.ITEM, Constants.id("master_staff"), () -> new WandItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC), WandTier.MASTER));

    public static final Supplier<MenuType<AltarMenu>> ALTAR_MENU = Services.REGISTRAR.register(
            Registry.MENU, Constants.id("arcane_altar"),
            () -> Services.MENUS.create(AltarMenu::new));

    public static final Supplier<CreativeModeTab> MAIN_TAB = Services.TABS.create(
            Constants.id("main"),
            () -> new ItemStack(APPRENTICE_WAND.get()),
            () -> {
                List<ItemStack> stacks = new ArrayList<>();
                stacks.add(new ItemStack(APPRENTICE_WAND.get()));
                stacks.add(new ItemStack(ADEPT_WAND.get()));
                stacks.add(new ItemStack(MASTER_STAFF.get()));
                stacks.add(new ItemStack(ARCANE_ALTAR_ITEM.get()));
                stacks.add(new ItemStack(ETHER_ORE_ITEM.get()));
                stacks.add(new ItemStack(DEEPSLATE_ETHER_ORE_ITEM.get()));
                stacks.add(new ItemStack(ETHER_SHARD.get()));
                stacks.add(new ItemStack(ARCANE_DUST.get()));
                ModContent.TAB_ITEMS.forEach(item -> stacks.add(new ItemStack(item.get())));
                for (Spell spell : Spells.ALL) {
                    ItemStack tome = new ItemStack(SPELL_TOME.get());
                    StackData.setTomeSpell(tome, spell.id());
                    stacks.add(tome);
                }
                return stacks;
            });

    private ModRegistries() {
    }

    public static void init() {
    }
}
