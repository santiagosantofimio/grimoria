package io.github.santiagosantofimio.grimoria;

import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import io.github.santiagosantofimio.grimoria.block.ManaObeliskBlock;
import io.github.santiagosantofimio.grimoria.block.MoonbloomCropBlock;
import io.github.santiagosantofimio.grimoria.block.PedestalBlock;
import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import io.github.santiagosantofimio.grimoria.item.CoreItem;
import io.github.santiagosantofimio.grimoria.item.CoreType;
import io.github.santiagosantofimio.grimoria.item.ElixirItem;
import io.github.santiagosantofimio.grimoria.item.GrimoireItem;
import io.github.santiagosantofimio.grimoria.item.LoreItem;
import io.github.santiagosantofimio.grimoria.item.MageArmorItem;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.item.WandTier;
import io.github.santiagosantofimio.grimoria.platform.Services;
import io.github.santiagosantofimio.grimoria.worldgen.RuinedTowerFeature;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ModContent {

    public static final List<Supplier<Item>> TAB_ITEMS = new ArrayList<>();

    private static final int ROBE_DURABILITY = 15;

    public static final Supplier<Block> ARCANE_BRICKS = block("arcane_bricks", () -> new Block(bricks("arcane_bricks")));
    public static final Supplier<Block> CHISELED_ARCANE_BRICKS = block("chiseled_arcane_bricks", () -> new Block(bricks("chiseled_arcane_bricks")));
    public static final Supplier<Block> ARCANE_BRICK_STAIRS = block("arcane_brick_stairs",
            () -> new StairBlock(ARCANE_BRICKS.get().defaultBlockState(), bricks("arcane_brick_stairs")) {
            });
    public static final Supplier<Block> ARCANE_BRICK_SLAB = block("arcane_brick_slab", () -> new SlabBlock(bricks("arcane_brick_slab")));
    public static final Supplier<Block> ARCANE_BRICK_WALL = block("arcane_brick_wall", () -> new WallBlock(bricks("arcane_brick_wall")));
    public static final Supplier<Block> ETHER_LAMP = block("ether_lamp",
            () -> new Block(BlockBehaviour.Properties.of().setId(blockKey("ether_lamp")).mapColor(MapColor.COLOR_MAGENTA).strength(0.4F).lightLevel(state -> 15).sound(SoundType.GLASS)));
    public static final Supplier<Block> ETHER_BLOCK = block("ether_block",
            () -> new Block(BlockBehaviour.Properties.of().setId(blockKey("ether_block")).mapColor(MapColor.COLOR_MAGENTA).strength(4.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST)));
    public static final Supplier<Block> MANA_OBELISK = block("mana_obelisk",
            () -> new ManaObeliskBlock(bricks("mana_obelisk").noOcclusion().lightLevel(state -> state.getValue(ManaObeliskBlock.CHARGED) ? 10 : 2)));
    public static final Supplier<Block> MOONBLOOM_CROP = Services.REGISTRAR.register(BuiltInRegistries.BLOCK, Constants.id("moonbloom_crop"),
            () -> new MoonbloomCropBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT).setId(blockKey("moonbloom_crop"))));

    public static final Supplier<Block> ARCANE_PEDESTAL = block("arcane_pedestal",
            () -> new PedestalBlock(bricks("arcane_pedestal").noOcclusion().lightLevel(state -> 3)));
    public static final Supplier<BlockEntityType<PedestalBlockEntity>> PEDESTAL_ENTITY = Services.REGISTRAR.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, Constants.id("arcane_pedestal"),
            () -> Services.PLATFORM.blockEntityType(PedestalBlockEntity::new, ARCANE_PEDESTAL.get()));

    public static final Supplier<Item> ETHER_BLOCK_ITEM = () -> BuiltInRegistries.ITEM.getValue(Constants.id("ether_block"));

    public static final Supplier<Item> GRIMOIRE = item("grimoire", () -> new GrimoireItem(props("grimoire").stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> ARCHMAGE_SCEPTER = item("archmage_scepter",
            () -> new WandItem(props("archmage_scepter").stacksTo(1).rarity(Rarity.EPIC).fireResistant(), WandTier.ARCHMAGE));
    public static final Supplier<Item> MANA_ELIXIR = item("mana_elixir", () -> new ElixirItem(props("mana_elixir").stacksTo(16), 50, 0));
    public static final Supplier<Item> GREATER_MANA_ELIXIR = item("greater_mana_elixir",
            () -> new ElixirItem(props("greater_mana_elixir").stacksTo(16).rarity(Rarity.UNCOMMON), 150, 160));
    public static final Supplier<Item> MOONBLOOM_SEEDS = item("moonbloom_seeds", () -> new BlockItem(MOONBLOOM_CROP.get(), props("moonbloom_seeds").useItemDescriptionPrefix()));
    public static final Supplier<Item> MOONBLOOM = item("moonbloom", () -> new LoreItem(props("moonbloom")));
    public static final Supplier<Item> MAGE_CLOTH = item("mage_cloth", () -> new LoreItem(props("mage_cloth")));
    public static final Supplier<Item> WISP_ESSENCE = item("wisp_essence", () -> new LoreItem(props("wisp_essence")));
    public static final Supplier<Item> ARCANE_SEAL = item("arcane_seal", () -> new LoreItem(props("arcane_seal").stacksTo(16).rarity(Rarity.RARE)));
    public static final Supplier<Item> ARCANE_HEART = item("arcane_heart", () -> new LoreItem(props("arcane_heart").rarity(Rarity.EPIC).fireResistant()));

    public static final Supplier<Item> EMBER_CORE = core(CoreType.EMBER);
    public static final Supplier<Item> CRYSTAL_CORE = core(CoreType.CRYSTAL);
    public static final Supplier<Item> WIND_CORE = core(CoreType.WIND);
    public static final Supplier<Item> TIME_CORE = core(CoreType.TIME);

    public static final Supplier<Item> MAGE_HOOD = robe("mage_hood", ArmorType.HELMET);
    public static final Supplier<Item> MAGE_ROBE = robe("mage_robe", ArmorType.CHESTPLATE);
    public static final Supplier<Item> MAGE_LEGGINGS = robe("mage_leggings", ArmorType.LEGGINGS);
    public static final Supplier<Item> MAGE_BOOTS = robe("mage_boots", ArmorType.BOOTS);

    public static final Supplier<Item> WISP_SPAWN_EGG = item("wisp_spawn_egg",
            () -> new SpawnEggItem(props("wisp_spawn_egg").spawnEgg(ModEntities.WISP.get())));
    public static final Supplier<Item> ROGUE_MAGE_SPAWN_EGG = item("rogue_mage_spawn_egg",
            () -> new SpawnEggItem(props("rogue_mage_spawn_egg").spawnEgg(ModEntities.ROGUE_MAGE.get())));
    public static final Supplier<Item> GRIMOIRE_WARDEN_SPAWN_EGG = item("grimoire_warden_spawn_egg",
            () -> new SpawnEggItem(props("grimoire_warden_spawn_egg").spawnEgg(ModEntities.GRIMOIRE_WARDEN.get())));

    public static final Supplier<Feature<NoneFeatureConfiguration>> RUINED_TOWER = Services.REGISTRAR.register(
            BuiltInRegistries.FEATURE, Constants.id("ruined_tower"), () -> new RuinedTowerFeature(NoneFeatureConfiguration.CODEC));

    private ModContent() {
    }

    public static void init() {
    }

    private static BlockBehaviour.Properties bricks(String name) {
        return BlockBehaviour.Properties.of().setId(blockKey(name)).mapColor(MapColor.COLOR_PURPLE).strength(2.0F, 6.0F)
                .requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS);
    }

    private static ResourceKey<Block> blockKey(String name) {
        return ResourceKey.create(Registries.BLOCK, Constants.id(name));
    }

    private static Item.Properties props(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Constants.id(name)));
    }

    private static Supplier<Block> block(String name, Supplier<Block> factory) {
        Supplier<Block> block = Services.REGISTRAR.register(BuiltInRegistries.BLOCK, Constants.id(name), factory);
        item(name, () -> new BlockItem(block.get(), props(name).useBlockDescriptionPrefix()));
        return block;
    }

    private static Supplier<Item> item(String name, Supplier<Item> factory) {
        Supplier<Item> item = Services.REGISTRAR.register(BuiltInRegistries.ITEM, Constants.id(name), factory);
        TAB_ITEMS.add(item);
        return item;
    }

    private static Supplier<Item> core(CoreType type) {
        String name = type.id() + "_core";
        return item(name, () -> new CoreItem(props(name).stacksTo(16).rarity(Rarity.UNCOMMON), type));
    }

    public static Item coreItem(CoreType type) {
        return switch (type) {
            case EMBER -> EMBER_CORE.get();
            case CRYSTAL -> CRYSTAL_CORE.get();
            case WIND -> WIND_CORE.get();
            case TIME -> TIME_CORE.get();
            case NONE -> Items.AIR;
        };
    }

    private static Supplier<Item> robe(String name, ArmorType type) {
        return item(name, () -> new MageArmorItem(props(name).humanoidArmor(robeMaterial(), type)));
    }

    private static ArmorMaterial robeMaterial() {
        return new ArmorMaterial(ROBE_DURABILITY,
                Map.of(ArmorType.HELMET, 2, ArmorType.CHESTPLATE, 5, ArmorType.LEGGINGS, 4, ArmorType.BOOTS, 2, ArmorType.BODY, 5),
                25, SoundEvents.ARMOR_EQUIP_LEATHER, 0.0F, 0.0F,
                TagKey.create(Registries.ITEM, Constants.id("repairs_mage_armor")),
                ResourceKey.create(EquipmentAssets.ROOT_ID, Constants.id("mage")));
    }
}
