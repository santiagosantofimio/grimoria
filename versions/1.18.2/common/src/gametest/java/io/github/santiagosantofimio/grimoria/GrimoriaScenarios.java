package io.github.santiagosantofimio.grimoria;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.authlib.GameProfile;
import io.github.santiagosantofimio.grimoria.block.PedestalBlockEntity;
import io.github.santiagosantofimio.grimoria.item.CoreType;
import io.github.santiagosantofimio.grimoria.item.MageArmorItem;
import io.github.santiagosantofimio.grimoria.ritual.Rituals;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.entity.EquipmentSlot;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import io.github.santiagosantofimio.grimoria.entity.WardenSummoning;
import io.github.santiagosantofimio.grimoria.entity.GrimoireWarden;
import io.github.santiagosantofimio.grimoria.block.ManaObeliskBlock;
import net.minecraft.gametest.framework.GameTestAssertException;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.item.SpellTomeItem;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.item.StackData;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

public final class GrimoriaScenarios {

    private GrimoriaScenarios() {
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) {
            helper.fail(message);
        }
    }

    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer player = new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), new GameProfile(UUID.randomUUID(), "grimoria-test"));
        player.connection = new ServerGamePacketListenerImpl(helper.getLevel().getServer(), new Connection(PacketFlow.SERVERBOUND), player);
        player.moveTo(helper.absoluteVec(new Vec3(4.5, 2.0, 1.5)));
        player.setYRot(0.0F);
        player.setXRot(0.0F);
        return player;
    }

    private static ServerPlayer armed(GameTestHelper helper, Item wandItem, String... spells) {
        ServerPlayer player = player(helper);
        ItemStack wand = new ItemStack(wandItem);
        StackData.setImbuedSpells(wand, List.of(spells));
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        for (String spell : spells) {
            book.learn(player, spell);
        }
        return player;
    }

    private static void cast(GameTestHelper helper, ServerPlayer player) {
        player.getMainHandItem().getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
    }

    private static double mana(GameTestHelper helper, ServerPlayer player) {
        return ManaStorage.get(helper.getLevel()).poolOf(player).mana();
    }

    private static void floor(GameTestHelper helper) {
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
    }

    public static void fireDartDamagesAndIgnitesTarget(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 6));
        float before = zombie.getHealth();
        cast(helper, player);
        check(helper, zombie.getHealth() < before, "zombie should have been damaged");
        check(helper, zombie.getRemainingFireTicks() > 0, "zombie should be on fire");
        check(helper, Math.abs(mana(helper, player) - 88.0) < 0.5, "mana should drop by 12");
        check(helper, player.getCooldowns().isOnCooldown(ModRegistries.APPRENTICE_WAND.get()), "wand should be on cooldown");
        helper.succeed();
    }

    public static void castFailsWithoutMana(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 6));
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(ManaPool.DEFAULT_MAX, helper.getLevel().getGameTime());
        float before = zombie.getHealth();
        cast(helper, player);
        check(helper, zombie.getHealth() == before, "zombie must be untouched without mana");
        check(helper, !player.getCooldowns().isOnCooldown(ModRegistries.APPRENTICE_WAND.get()), "no cooldown without a cast");
        helper.succeed();
    }

    public static void castFailsWhenSpellNotLearned(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        SpellbookStorage.get(helper.getLevel()).forget(player, "fire_dart");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 6));
        float before = zombie.getHealth();
        cast(helper, player);
        check(helper, zombie.getHealth() == before, "unlearned spell must not fire");
        check(helper, Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "no mana spent");
        helper.succeed();
    }

    public static void emptyWandDoesNothing(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get());
        cast(helper, player);
        check(helper, Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "no mana spent by an empty wand");
        helper.succeed();
    }

    public static void sneakingCyclesSpell(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart", "remedy");
        ItemStack wand = player.getMainHandItem();
        check(helper, WandItem.selectedSpell(wand).orElseThrow().id().equals("fire_dart"), "starts on fire dart");
        player.setShiftKeyDown(true);
        cast(helper, player);
        check(helper, WandItem.selectedSpell(wand).orElseThrow().id().equals("remedy"), "sneak use selects remedy");
        check(helper, Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "cycling costs no mana");
        helper.succeed();
    }

    public static void remedyHealsAndCharges(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        player.setHealth(6.0F);
        cast(helper, player);
        check(helper, player.getHealth() > 13.5F && player.getHealth() < 14.5F, "remedy should heal 8");
        check(helper, Math.abs(mana(helper, player) - 80.0) < 0.5, "remedy costs 20 mana");
        helper.succeed();
    }

    public static void remedyAtFullHealthIsFree(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        cast(helper, player);
        check(helper, Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "no mana spent at full health");
        check(helper, !player.getCooldowns().isOnCooldown(ModRegistries.APPRENTICE_WAND.get()), "no cooldown");
        helper.succeed();
    }

    public static void frostNovaSlowsNearbyMobs(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "frost_nova");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
        cast(helper, player);
        check(helper, zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "zombie should be slowed");
        check(helper, Math.abs(mana(helper, player) - 75.0) < 0.5, "frost nova costs 25 mana");
        helper.succeed();
    }

    public static void gustPushesMobsInFront(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "gust");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
        cast(helper, player);
        check(helper, zombie.getDeltaMovement().z > 0.5, "zombie should be pushed away");
        helper.succeed();
    }

    public static void aegisGrantsAbsorption(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "aegis");
        cast(helper, player);
        check(helper, player.hasEffect(MobEffects.ABSORPTION), "player should have absorption");
        check(helper, Math.abs(mana(helper, player) - 70.0) < 0.5, "aegis costs 30 mana");
        helper.succeed();
    }

    public static void arcaneLeapMovesPlayerForward(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "arcane_leap");
        double before = player.getZ();
        cast(helper, player);
        check(helper, player.getZ() > before + 3.0, "player should have leapt forward");
        helper.succeed();
    }

    public static void adeptWandIsCheaperThanApprentice(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.ADEPT_WAND.get(), "remedy");
        player.setHealth(6.0F);
        cast(helper, player);
        check(helper, Math.abs(mana(helper, player) - 83.0) < 0.5, "adept wand reduces remedy cost to 17");
        helper.succeed();
    }

    public static void masteryLevelsUpWithUse(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        check(helper, book.level(player, "remedy") == 1, "starts at level 1");
        for (int i = 0; i < 25; i++) {
            book.addUse(player, "remedy");
        }
        check(helper, book.level(player, "remedy") == 2, "25 uses reach level 2");
        player.setHealth(6.0F);
        cast(helper, player);
        check(helper, Math.abs(mana(helper, player) - 82.0) < 0.5, "level 2 reduces cost by 10 percent");
        helper.succeed();
    }

    private static ItemStack tome(String spell) {
        ItemStack tome = new ItemStack(ModRegistries.SPELL_TOME.get());
        StackData.setTomeSpell(tome, spell);
        return tome;
    }

    public static void altarStudyConsumesTomeAndLearns(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.TOME_SLOT).set(tome("gust"));
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        check(helper, !book.isLearned(player, "gust"), "not known before studying");
        menu.clickMenuButton(player, AltarMenu.STUDY_BUTTON);
        check(helper, book.isLearned(player, "gust"), "studying teaches the spell");
        check(helper, menu.getSlot(AltarMenu.TOME_SLOT).getItem().isEmpty(), "tome is consumed");
        helper.succeed();
    }

    public static void altarImbuesUpToCapacity(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        book.learn(player, "fire_dart");
        book.learn(player, "remedy");
        book.learn(player, "gust");
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.WAND_SLOT).set(new ItemStack(ModRegistries.APPRENTICE_WAND.get()));
        menu.clickMenuButton(player, 1);
        menu.clickMenuButton(player, 4);
        menu.clickMenuButton(player, 5);
        List<String> imbued = WandItem.imbuedSpells(menu.getSlot(AltarMenu.WAND_SLOT).getItem());
        check(helper, imbued.size() == 2, "apprentice wand holds only 2 spells, got " + imbued.size());
        check(helper, imbued.contains("fire_dart") && imbued.contains("remedy"), "first two spells imbued");
        helper.succeed();
    }

    public static void altarRefusesUnlearnedSpells(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.WAND_SLOT).set(new ItemStack(ModRegistries.APPRENTICE_WAND.get()));
        menu.clickMenuButton(player, 1);
        check(helper, WandItem.imbuedSpells(menu.getSlot(AltarMenu.WAND_SLOT).getItem()).isEmpty(), "unlearned spell is not imbued");
        helper.succeed();
    }

    public static void altarStudyImbuesTheWandWaiting(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.TOME_SLOT).set(tome("aegis"));
        menu.getSlot(AltarMenu.WAND_SLOT).set(new ItemStack(ModRegistries.APPRENTICE_WAND.get()));
        menu.clickMenuButton(player, AltarMenu.STUDY_BUTTON);
        ItemStack wand = menu.getSlot(AltarMenu.WAND_SLOT).getItem();
        check(helper, WandItem.imbuedSpells(wand).equals(List.of("aegis")), "studied spell goes into the wand");
        helper.succeed();
    }

    public static void cycleKeyChangesHeldWandOnly(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart", "remedy");
        check(helper, WandItem.cycleHeld(player), "held wand cycles");
        check(helper, WandItem.selectedSpell(player.getMainHandItem()).orElseThrow().id().equals("remedy"), "moved to remedy");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        check(helper, !WandItem.cycleHeld(player), "nothing to cycle without a wand");
        helper.succeed();
    }

    public static void everySpellHasATomeRecipe(GameTestHelper helper) {
        for (Spell spell : Spells.ALL) {
            ItemStack result = helper.getLevel().getRecipeManager().byKey(Constants.id("tome_" + spell.id()))
                    .orElseThrow(() -> new GameTestAssertException("missing tome recipe for " + spell.id()))
                    .getResultItem();
            check(helper, SpellTomeItem.spellId(result).equals(spell.id()), "tome recipe must carry " + spell.id());
        }
        helper.succeed();
    }

    public static void elixirRestoresMana(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(80.0, helper.getLevel().getGameTime());
        ItemStack elixir = new ItemStack(ModContent.MANA_ELIXIR.get());
        elixir.getItem().finishUsingItem(elixir, helper.getLevel(), player);
        check(helper, Math.abs(mana(helper, player) - 70.0) < 0.5, "elixir restores 50 mana");
        helper.succeed();
    }

    public static void robesRaiseMaximumMana(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModContent.MAGE_HOOD.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModContent.MAGE_ROBE.get()));
        double max = ManaStorage.get(helper.getLevel()).poolOf(player).max();
        check(helper, Math.abs(max - 150.0) < 0.5, "two pieces add 50 max mana, got " + max);
        helper.succeed();
    }

    public static void familiarSummonsOnlyOneWisp(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "familiar");
        cast(helper, player);
        player.getCooldowns().removeCooldown(ModRegistries.APPRENTICE_WAND.get());
        cast(helper, player);
        List<Wisp> wisps = helper.getLevel().getEntitiesOfClass(Wisp.class, player.getBoundingBox().inflate(8.0), wisp -> wisp.isOwnedBy(player.getUUID()));
        check(helper, wisps.size() == 1, "one familiar per caster, got " + wisps.size());
        check(helper, Math.abs(mana(helper, player) - 55.0) < 1.0, "only the first cast is paid");
        wisps.forEach(Wisp::discard);
        helper.succeed();
    }

    public static void chainLightningJumpsBetweenMobs(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "chain_lightning");
        Zombie first = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 5));
        Zombie second = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(6, 2, 6));
        float before = second.getHealth();
        cast(helper, player);
        check(helper, first.getHealth() < first.getMaxHealth(), "aimed zombie is struck");
        check(helper, second.getHealth() < before, "lightning jumps to the neighbour");
        helper.succeed();
    }

    public static void sealSummonsTheWarden(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper);
        BlockPos altar = new BlockPos(4, 2, 4);
        helper.setBlock(altar, ModRegistries.ARCANE_ALTAR.get());
        ItemStack seal = new ItemStack(ModContent.ARCANE_SEAL.get());
        boolean summoned = WardenSummoning.attempt(helper.getLevel(), player, helper.absolutePos(altar), seal);
        List<GrimoireWarden> wardens = helper.getLevel().getEntitiesOfClass(GrimoireWarden.class, player.getBoundingBox().inflate(16.0));
        wardens.forEach(GrimoireWarden::discard);
        check(helper, summoned && wardens.size() == 1, "seal wakes one warden");
        helper.succeed();
    }

    public static void obeliskRefillsManaOnce(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        BlockPos pos = new BlockPos(4, 2, 3);
        helper.setBlock(pos, ModContent.MANA_OBELISK.get());
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(90.0, helper.getLevel().getGameTime());
        BlockPos absolute = helper.absolutePos(pos);
        helper.getBlockState(pos).use(helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.NORTH, absolute, false));
        check(helper, Math.abs(mana(helper, player) - 85.0) < 0.5, "obelisk restores 75 mana");
        check(helper, !helper.getBlockState(pos).getValue(ManaObeliskBlock.CHARGED), "obelisk is spent");
        helper.succeed();
    }

    public static void lootAndRecipeDataIsLoaded(GameTestHelper helper) {
        for (String table : List.of("entities/wisp", "entities/rogue_mage", "entities/grimoire_warden", "chests/ruined_tower", "chests/tome_pool", "blocks/moonbloom_crop")) {
            check(helper, helper.getLevel().getServer().getLootTables().get(Constants.id(table)) != LootTable.EMPTY, "missing loot table " + table);
        }
        long recipes = helper.getLevel().getRecipeManager().getRecipeIds().filter(id -> id.getNamespace().equals(Constants.MOD_ID)).count();
        check(helper, recipes == 42, "expected 42 recipes, got " + recipes);
        helper.succeed();
    }

    private static final BlockPos ALTAR = new BlockPos(4, 2, 4);
    private static final List<BlockPos> PEDESTALS = List.of(new BlockPos(4, 2, 2), new BlockPos(6, 2, 4), new BlockPos(4, 2, 6), new BlockPos(2, 2, 4));

    private static void circle(GameTestHelper helper, ItemStack... offerings) {
        floor(helper);
        helper.setBlock(ALTAR, ModRegistries.ARCANE_ALTAR.get());
        for (int i = 0; i < PEDESTALS.size(); i++) {
            helper.setBlock(PEDESTALS.get(i), ModContent.ARCANE_PEDESTAL.get());
            if (i < offerings.length) {
                pedestal(helper, i).setItem(offerings[i]);
            }
        }
    }

    private static void use(GameTestHelper helper, BlockPos pos, ServerPlayer player) {
        BlockPos absolute = helper.absolutePos(pos);
        helper.getBlockState(pos).use(helper.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absolute), Direction.NORTH, absolute, false));
    }

    private static ServerPlayer joined(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        helper.getLevel().addNewPlayer(player);
        return player;
    }

    private static PedestalBlockEntity pedestal(GameTestHelper helper, int index) {
        return (PedestalBlockEntity) helper.getBlockEntity(PEDESTALS.get(index));
    }

    private static boolean perform(GameTestHelper helper, ServerPlayer player) {
        return Rituals.attempt(helper.getLevel(), player, helper.absolutePos(ALTAR));
    }

    private static ItemStack of(Item item) {
        return new ItemStack(item);
    }

    public static void crystalCoreLowersCost(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        StackData.setCore(player.getMainHandItem(), "crystal");
        player.setHealth(6.0F);
        cast(helper, player);
        check(helper, Math.abs(mana(helper, player) - 85.0) < 0.5, "crystal core makes remedy cost 15");
        check(helper, player.getHealth() > 12.8F && player.getHealth() < 13.6F, "crystal core heals 10 percent less");
        helper.succeed();
    }

    public static void altarKeepsTheCoreInTheWand(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.WAND_SLOT).set(of(ModRegistries.APPRENTICE_WAND.get()));
        menu.getSlot(AltarMenu.CORE_SLOT).set(of(ModContent.CRYSTAL_CORE.get()));
        ItemStack wand = menu.getSlot(AltarMenu.WAND_SLOT).getItem();
        check(helper, WandItem.core(wand) == CoreType.CRYSTAL, "socketed core is stored in the wand");
        menu.getSlot(AltarMenu.WAND_SLOT).set(ItemStack.EMPTY);
        check(helper, menu.core().isEmpty(), "core leaves with its wand");
        menu.getSlot(AltarMenu.WAND_SLOT).set(wand);
        check(helper, menu.core().is(ModContent.CRYSTAL_CORE.get()), "core shows again");
        menu.removed(player);
        check(helper, player.getInventory().countItem(ModContent.CRYSTAL_CORE.get()) == 0, "closing must not duplicate the core");
        check(helper, player.getInventory().countItem(ModRegistries.APPRENTICE_WAND.get()) == 1, "wand comes back");
        helper.succeed();
    }

    public static void shiftClickingTheWandKeepsOneCore(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.WAND_SLOT).set(of(ModRegistries.APPRENTICE_WAND.get()));
        menu.getSlot(AltarMenu.CORE_SLOT).set(of(ModContent.TIME_CORE.get()));
        menu.quickMoveStack(player, AltarMenu.WAND_SLOT);
        check(helper, menu.core().isEmpty(), "core slot is cleared");
        check(helper, player.getInventory().countItem(ModContent.TIME_CORE.get()) == 0, "no loose core");
        boolean kept = player.getInventory().items.stream().anyMatch(stack -> WandItem.core(stack) == CoreType.TIME);
        check(helper, kept, "wand keeps the core");
        helper.succeed();
    }

    public static void takingTheCoreOutEmptiesTheWand(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        ItemStack wand = of(ModRegistries.APPRENTICE_WAND.get());
        StackData.setCore(wand, "ember");
        menu.getSlot(AltarMenu.WAND_SLOT).set(wand);
        menu.quickMoveStack(player, AltarMenu.CORE_SLOT);
        check(helper, WandItem.core(wand) == CoreType.NONE, "wand is empty after taking the core");
        check(helper, player.getInventory().countItem(ModContent.EMBER_CORE.get()) == 1, "player gets the core");
        helper.succeed();
    }

    public static void pedestalHoldsAndReturnsAnItem(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = player(helper);
        BlockPos pos = new BlockPos(4, 2, 3);
        helper.setBlock(pos, ModContent.ARCANE_PEDESTAL.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.FEATHER, 3));
        use(helper, pos, player);
        PedestalBlockEntity pedestal = (PedestalBlockEntity) helper.getBlockEntity(pos);
        check(helper, pedestal.item().is(Items.FEATHER) && pedestal.item().getCount() == 1, "one feather is offered");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        use(helper, pos, player);
        check(helper, pedestal.item().isEmpty(), "empty hand takes it back");
        check(helper, player.getInventory().countItem(Items.FEATHER) >= 1, "feather returns to the player");
        helper.succeed();
    }

    public static void unknownOfferingsDoNothing(GameTestHelper helper) {
        circle(helper, of(Items.DIRT), of(Items.FEATHER));
        ServerPlayer player = player(helper);
        check(helper, !perform(helper, player), "no ritual matches");
        check(helper, pedestal(helper, 0).item().is(Items.DIRT), "offering stays");
        helper.succeed();
    }

    public static void weaveRitualUpgradesTheRobe(GameTestHelper helper) {
        circle(helper, of(ModContent.MAGE_ROBE.get()), of(ModContent.ETHER_BLOCK_ITEM.get()), of(ModRegistries.ARCANE_DUST.get()), of(ModContent.WISP_ESSENCE.get()));
        ServerPlayer player = joined(helper);
        check(helper, perform(helper, player), "weaving starts");
        check(helper, !pedestal(helper, 1).item().isEmpty(), "nothing is consumed at the start");
        helper.runAfterDelay(80, () -> {
            ItemStack robe = pedestal(helper, 0).item();
            check(helper, MageArmorItem.isUpgraded(robe), "robe is upgraded and stays on its pedestal");
            check(helper, pedestal(helper, 1).item().isEmpty() && pedestal(helper, 3).item().isEmpty(), "offerings are consumed");
            check(helper, mana(helper, player) < 40.0, "weaving costs 70 mana");
            player.setItemSlot(EquipmentSlot.CHEST, robe.copy());
            double max = ManaStorage.get(helper.getLevel()).poolOf(player).max();
            check(helper, Math.abs(max - 140.0) < 0.5, "woven robe adds 40 max mana, got " + max);
            helper.succeed();
        });
    }

    public static void ritualWithoutManaKeepsOfferings(GameTestHelper helper) {
        circle(helper, of(ModContent.MOONBLOOM.get()), of(Items.BONE_BLOCK), of(Items.WHEAT_SEEDS), of(ModRegistries.ARCANE_DUST.get()));
        helper.setBlock(new BlockPos(5, 1, 5), Blocks.FARMLAND);
        helper.setBlock(new BlockPos(5, 2, 5), Blocks.WHEAT);
        ServerPlayer player = joined(helper);
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(ManaPool.DEFAULT_MAX, helper.getLevel().getGameTime());
        perform(helper, player);
        helper.runAfterDelay(80, () -> {
            check(helper, pedestal(helper, 0).item().is(ModContent.MOONBLOOM.get()), "offerings stay without mana");
            helper.succeed();
        });
    }

    public static void harvestRitualGrowsCrops(GameTestHelper helper) {
        circle(helper, of(ModContent.MOONBLOOM.get()), of(Items.BONE_BLOCK), of(Items.WHEAT_SEEDS), of(ModRegistries.ARCANE_DUST.get()));
        BlockPos crop = new BlockPos(5, 2, 5);
        helper.setBlock(crop.below(), Blocks.FARMLAND);
        helper.setBlock(crop, Blocks.WHEAT);
        ServerPlayer player = joined(helper);
        perform(helper, player);
        helper.runAfterDelay(80, () -> {
            check(helper, helper.getBlockState(crop).getValue(CropBlock.AGE) >= 3, "wheat grows three stages");
            check(helper, pedestal(helper, 0).item().isEmpty(), "offerings are consumed");
            helper.succeed();
        });
    }

    public static void callingRitualBringsWisps(GameTestHelper helper) {
        circle(helper, of(ModRegistries.ARCANE_DUST.get()), of(ModRegistries.ARCANE_DUST.get()), of(ModContent.MOONBLOOM.get()), of(Items.GLOWSTONE_DUST));
        ServerPlayer player = joined(helper);
        perform(helper, player);
        helper.runAfterDelay(70, () -> {
            List<Wisp> wisps = helper.getLevel().getEntitiesOfClass(Wisp.class, player.getBoundingBox().inflate(12.0), wisp -> !wisp.isFamiliar());
            int found = wisps.size();
            wisps.forEach(Wisp::discard);
            check(helper, found >= 3, "three wisps answer, got " + found);
            helper.succeed();
        });
    }

    public static void skyRitualTurnsTheWeather(GameTestHelper helper) {
        circle(helper, of(ModRegistries.ETHER_SHARD.get()), of(ModRegistries.ARCANE_DUST.get()), of(Items.INK_SAC), of(Items.FEATHER));
        ServerPlayer player = joined(helper);
        helper.getLevel().setWeatherParameters(6000, 0, false, false);
        perform(helper, player);
        helper.runAfterDelay(70, () -> {
            boolean raining = helper.getLevel().getLevelData().isRaining();
            helper.getLevel().setWeatherParameters(6000, 0, false, false);
            check(helper, raining, "rain was called");
            helper.succeed();
        });
    }

    public static void dawnRitualSkipsTheNight(GameTestHelper helper) {
        circle(helper, of(ModContent.MOONBLOOM.get()), of(ModRegistries.ETHER_SHARD.get()), of(Items.GLOWSTONE_DUST), of(Items.CLOCK));
        ServerPlayer player = joined(helper);
        helper.getLevel().setDayTime(18000L);
        perform(helper, player);
        helper.runAfterDelay(70, () -> {
            long time = helper.getLevel().getDayTime() % 24000L;
            check(helper, time < 200L, "it is dawn, got " + time);
            helper.succeed();
        });
    }
}
