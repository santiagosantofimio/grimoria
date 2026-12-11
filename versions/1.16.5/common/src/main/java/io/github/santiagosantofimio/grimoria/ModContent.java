package io.github.santiagosantofimio.grimoria;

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
import io.github.santiagosantofimio.grimoria.item.MageArmorMaterial;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.item.WandTier;
import io.github.santiagosantofimio.grimoria.platform.Services;
import io.github.santiagosantofimio.grimoria.recipe.TomeRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import io.github.santiagosantofimio.grimoria.worldgen.RuinedTowerFeature;
import net.minecraft.core.Registry;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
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
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class ModContent {

    public static final List<Supplier<Item>> TAB_ITEMS = new ArrayList<>();

    public static final Supplier<Block> ARCANE_BRICKS = block("arcane_bricks", () -> new Block(bricks()));
    public static final Supplier<Block> CHISELED_ARCANE_BRICKS = block("chiseled_arcane_bricks", () -> new Block(bricks()));
    public static final Supplier<Block> ARCANE_BRICK_STAIRS = block("arcane_brick_stairs",
            () -> new StairBlock(ARCANE_BRICKS.get().defaultBlockState(), bricks()) {
            });
    public static final Supplier<Block> ARCANE_BRICK_SLAB = block("arcane_brick_slab", () -> new SlabBlock(bricks()));
    public static final Supplier<Block> ARCANE_BRICK_WALL = block("arcane_brick_wall", () -> new WallBlock(bricks()));
    public static final Supplier<Block> ETHER_LAMP = block("ether_lamp",
            () -> new Block(BlockBehaviour.Properties.of(Material.GLASS, MaterialColor.COLOR_MAGENTA).strength(0.4F).lightLevel(state -> 15).sound(SoundType.GLASS)));
    public static final Supplier<Block> ETHER_BLOCK = block("ether_block",
            () -> new Block(BlockBehaviour.Properties.of(Material.STONE, MaterialColor.COLOR_MAGENTA).strength(4.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.GLASS)));
    public static final Supplier<Block> MANA_OBELISK = block("mana_obelisk",
            () -> new ManaObeliskBlock(bricks().noOcclusion().lightLevel(state -> state.getValue(ManaObeliskBlock.CHARGED) ? 10 : 2)));
    public static final Supplier<Block> MOONBLOOM_CROP = Services.REGISTRAR.register(Registry.BLOCK, Constants.id("moonbloom_crop"),
            () -> new MoonbloomCropBlock(BlockBehaviour.Properties.copy(Blocks.WHEAT)));

    public static final Supplier<Block> ARCANE_PEDESTAL = block("arcane_pedestal",
            () -> new PedestalBlock(bricks().noOcclusion().lightLevel(state -> 3)));
    public static final Supplier<BlockEntityType<PedestalBlockEntity>> PEDESTAL_ENTITY = Services.REGISTRAR.register(
            Registry.BLOCK_ENTITY_TYPE, Constants.id("arcane_pedestal"),
            () -> BlockEntityType.Builder.of(Services.PLATFORM::createPedestal, ARCANE_PEDESTAL.get()).build(null));

    public static final Supplier<Item> ETHER_BLOCK_ITEM = () -> Registry.ITEM.get(Constants.id("ether_block"));

    public static final Supplier<Item> GRIMOIRE = item("grimoire", () -> new GrimoireItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final Supplier<Item> ARCHMAGE_SCEPTER = item("archmage_scepter",
            () -> new WandItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant(), WandTier.ARCHMAGE));
    public static final Supplier<Item> MANA_ELIXIR = item("mana_elixir", () -> new ElixirItem(new Item.Properties().stacksTo(16), 50, 0));
    public static final Supplier<Item> GREATER_MANA_ELIXIR = item("greater_mana_elixir",
            () -> new ElixirItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON), 150, 160));
    public static final Supplier<Item> MOONBLOOM_SEEDS = item("moonbloom_seeds", () -> new ItemNameBlockItem(MOONBLOOM_CROP.get(), new Item.Properties()));
    public static final Supplier<Item> MOONBLOOM = item("moonbloom", () -> new LoreItem(new Item.Properties()));
    public static final Supplier<Item> MAGE_CLOTH = item("mage_cloth", () -> new LoreItem(new Item.Properties()));
    public static final Supplier<Item> WISP_ESSENCE = item("wisp_essence", () -> new LoreItem(new Item.Properties()));
    public static final Supplier<Item> ARCANE_SEAL = item("arcane_seal", () -> new LoreItem(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));
    public static final Supplier<Item> ARCANE_HEART = item("arcane_heart", () -> new LoreItem(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    public static final Supplier<Item> EMBER_CORE = core(CoreType.EMBER);
    public static final Supplier<Item> CRYSTAL_CORE = core(CoreType.CRYSTAL);
    public static final Supplier<Item> WIND_CORE = core(CoreType.WIND);
    public static final Supplier<Item> TIME_CORE = core(CoreType.TIME);

    public static final Supplier<Item> MAGE_HOOD = robe("mage_hood", EquipmentSlot.HEAD);
    public static final Supplier<Item> MAGE_ROBE = robe("mage_robe", EquipmentSlot.CHEST);
    public static final Supplier<Item> MAGE_LEGGINGS = robe("mage_leggings", EquipmentSlot.LEGS);
    public static final Supplier<Item> MAGE_BOOTS = robe("mage_boots", EquipmentSlot.FEET);

    public static final Supplier<Item> WISP_SPAWN_EGG = item("wisp_spawn_egg",
            () -> Services.PLATFORM.spawnEgg(ModEntities.WISP::get, 0x2A6B66, 0x6FF2D8, new Item.Properties()));
    public static final Supplier<Item> ROGUE_MAGE_SPAWN_EGG = item("rogue_mage_spawn_egg",
            () -> Services.PLATFORM.spawnEgg(ModEntities.ROGUE_MAGE::get, 0x3A1F2E, 0xE0507A, new Item.Properties()));
    public static final Supplier<Item> GRIMOIRE_WARDEN_SPAWN_EGG = item("grimoire_warden_spawn_egg",
            () -> Services.PLATFORM.spawnEgg(ModEntities.GRIMOIRE_WARDEN::get, 0x140A24, 0xFFD257, new Item.Properties()));

    public static final Supplier<Feature<NoneFeatureConfiguration>> RUINED_TOWER = Services.REGISTRAR.register(
            Registry.FEATURE, Constants.id("ruined_tower"), () -> new RuinedTowerFeature(NoneFeatureConfiguration.CODEC));

    public static final Supplier<RecipeSerializer<ShapelessRecipe>> TOME_RECIPE = Services.REGISTRAR.register(
            Registry.RECIPE_SERIALIZER, Constants.id("tome"), TomeRecipe.Serializer::new);

    private ModContent() {
    }

    public static void init() {
    }

    private static BlockBehaviour.Properties bricks() {
        return BlockBehaviour.Properties.of(Material.STONE, MaterialColor.COLOR_PURPLE).strength(2.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.STONE);
    }

    private static Supplier<Block> block(String name, Supplier<Block> factory) {
        Supplier<Block> block = Services.REGISTRAR.register(Registry.BLOCK, Constants.id(name), factory);
        item(name, () -> new BlockItem(block.get(), new Item.Properties()));
        return block;
    }

    private static Supplier<Item> item(String name, Supplier<Item> factory) {
        Supplier<Item> item = Services.REGISTRAR.register(Registry.ITEM, Constants.id(name), factory);
        TAB_ITEMS.add(item);
        return item;
    }

    private static Supplier<Item> core(CoreType type) {
        return item(type.id() + "_core", () -> new CoreItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON), type));
    }

    public static Item coreItem(CoreType type) {
        switch (type) {
            case EMBER:
                return EMBER_CORE.get();
            case CRYSTAL:
                return CRYSTAL_CORE.get();
            case WIND:
                return WIND_CORE.get();
            case TIME:
                return TIME_CORE.get();
            default:
                return Items.AIR;
        }
    }

    private static Supplier<Item> robe(String name, EquipmentSlot type) {
        return item(name, () -> new MageArmorItem(MageArmorMaterial.INSTANCE, type, new Item.Properties()));
    }
}
