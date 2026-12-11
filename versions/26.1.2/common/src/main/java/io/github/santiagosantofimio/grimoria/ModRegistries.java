package io.github.santiagosantofimio.grimoria;

import com.mojang.serialization.Codec;
import io.github.santiagosantofimio.grimoria.block.AltarBlock;
import io.github.santiagosantofimio.grimoria.item.SpellTomeItem;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.item.WandTier;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import io.github.santiagosantofimio.grimoria.platform.Services;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.List;
import java.util.function.Supplier;

public final class ModRegistries {

    public static final Supplier<DataComponentType<Integer>> SELECTED_SPELL = Services.REGISTRAR.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE, Constants.id("selected_spell"),
            () -> DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final Supplier<DataComponentType<List<String>>> IMBUED_SPELLS = Services.REGISTRAR.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE, Constants.id("imbued_spells"),
            () -> DataComponentType.<List<String>>builder()
                    .persistent(Codec.STRING.listOf())
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()))
                    .build());

    public static final Supplier<DataComponentType<String>> TOME_SPELL = Services.REGISTRAR.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE, Constants.id("tome_spell"),
            () -> DataComponentType.<String>builder().persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8).build());

    public static final Supplier<DataComponentType<String>> WAND_CORE = Services.REGISTRAR.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE, Constants.id("wand_core"),
            () -> DataComponentType.<String>builder().persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8).build());

    public static final Supplier<DataComponentType<Boolean>> UPGRADED = Services.REGISTRAR.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE, Constants.id("upgraded"),
            () -> DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

    public static final Supplier<Block> ETHER_ORE = Services.REGISTRAR.register(
            BuiltInRegistries.BLOCK, Constants.id("ether_ore"),
            () -> new DropExperienceBlock(UniformInt.of(1, 4), BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).setId(blockKey("ether_ore"))
                    .mapColor(MapColor.STONE).strength(3.0F, 3.0F).requiresCorrectToolForDrops().sound(SoundType.STONE)));

    public static final Supplier<Block> DEEPSLATE_ETHER_ORE = Services.REGISTRAR.register(
            BuiltInRegistries.BLOCK, Constants.id("deepslate_ether_ore"),
            () -> new DropExperienceBlock(UniformInt.of(1, 4), BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK).setId(blockKey("deepslate_ether_ore"))
                    .mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE)));

    public static final Supplier<Block> ARCANE_ALTAR = Services.REGISTRAR.register(
            BuiltInRegistries.BLOCK, Constants.id("arcane_altar"),
            () -> new AltarBlock(BlockBehaviour.Properties.of().setId(blockKey("arcane_altar")).mapColor(MapColor.COLOR_PURPLE).strength(3.5F, 1200.0F)
                    .requiresCorrectToolForDrops().lightLevel(state -> 7).sound(SoundType.AMETHYST)));

    public static final Supplier<Item> ETHER_ORE_ITEM = Services.REGISTRAR.register(
            BuiltInRegistries.ITEM, Constants.id("ether_ore"), () -> new BlockItem(ETHER_ORE.get(), itemProps("ether_ore").useBlockDescriptionPrefix()));

    public static final Supplier<Item> DEEPSLATE_ETHER_ORE_ITEM = Services.REGISTRAR.register(
            BuiltInRegistries.ITEM, Constants.id("deepslate_ether_ore"), () -> new BlockItem(DEEPSLATE_ETHER_ORE.get(), itemProps("deepslate_ether_ore").useBlockDescriptionPrefix()));

    public static final Supplier<Item> ARCANE_ALTAR_ITEM = Services.REGISTRAR.register(
            BuiltInRegistries.ITEM, Constants.id("arcane_altar"), () -> new BlockItem(ARCANE_ALTAR.get(), itemProps("arcane_altar").useBlockDescriptionPrefix().rarity(Rarity.UNCOMMON)));

    public static final Supplier<Item> ETHER_SHARD = Services.REGISTRAR.register(
            BuiltInRegistries.ITEM, Constants.id("ether_shard"), () -> new Item(itemProps("ether_shard")));

    public static final Supplier<Item> ARCANE_DUST = Services.REGISTRAR.register(
            BuiltInRegistries.ITEM, Constants.id("arcane_dust"), () -> new Item(itemProps("arcane_dust")));

    public static final Supplier<Item> SPELL_TOME = Services.REGISTRAR.register(
            BuiltInRegistries.ITEM, Constants.id("spell_tome"), () -> new SpellTomeItem(itemProps("spell_tome").stacksTo(1).rarity(Rarity.RARE)));

    public static final Supplier<Item> APPRENTICE_WAND = Services.REGISTRAR.register(
            BuiltInRegistries.ITEM, Constants.id("apprentice_wand"), () -> new WandItem(itemProps("apprentice_wand").stacksTo(1), WandTier.APPRENTICE));

    public static final Supplier<Item> ADEPT_WAND = Services.REGISTRAR.register(
            BuiltInRegistries.ITEM, Constants.id("adept_wand"), () -> new WandItem(itemProps("adept_wand").stacksTo(1).rarity(Rarity.UNCOMMON), WandTier.ADEPT));

    public static final Supplier<Item> MASTER_STAFF = Services.REGISTRAR.register(
            BuiltInRegistries.ITEM, Constants.id("master_staff"), () -> new WandItem(itemProps("master_staff").stacksTo(1).rarity(Rarity.EPIC), WandTier.MASTER));

    public static final Supplier<MenuType<AltarMenu>> ALTAR_MENU = Services.REGISTRAR.register(
            BuiltInRegistries.MENU, Constants.id("arcane_altar"),
            () -> Services.MENUS.create(AltarMenu::new));

    public static final Supplier<CreativeModeTab> MAIN_TAB = Services.REGISTRAR.register(
            BuiltInRegistries.CREATIVE_MODE_TAB, Constants.id("main"),
            () -> Services.PLATFORM.creativeTabBuilder()
                    .title(Component.translatable("itemGroup.grimoria.main"))
                    .icon(() -> new ItemStack(APPRENTICE_WAND.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(APPRENTICE_WAND.get());
                        output.accept(ADEPT_WAND.get());
                        output.accept(MASTER_STAFF.get());
                        output.accept(ARCANE_ALTAR_ITEM.get());
                        output.accept(ETHER_ORE_ITEM.get());
                        output.accept(DEEPSLATE_ETHER_ORE_ITEM.get());
                        output.accept(ETHER_SHARD.get());
                        output.accept(ARCANE_DUST.get());
                        ModContent.TAB_ITEMS.forEach(item -> output.accept(item.get()));
                        for (Spell spell : Spells.ALL) {
                            ItemStack tome = new ItemStack(SPELL_TOME.get());
                            tome.set(TOME_SPELL.get(), spell.id());
                            output.accept(tome);
                        }
                    })
                    .build());

    private static Item.Properties itemProps(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Constants.id(name)));
    }

    private static ResourceKey<Block> blockKey(String name) {
        return ResourceKey.create(Registries.BLOCK, Constants.id(name));
    }

    private ModRegistries() {
    }

    public static void init() {
    }
}
