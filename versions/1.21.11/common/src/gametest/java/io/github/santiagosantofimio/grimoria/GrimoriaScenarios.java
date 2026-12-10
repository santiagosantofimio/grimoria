package io.github.santiagosantofimio.grimoria;

import java.util.Optional;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import io.github.santiagosantofimio.grimoria.entity.Wisp;
import io.github.santiagosantofimio.grimoria.entity.WardenSummoning;
import io.github.santiagosantofimio.grimoria.entity.GrimoireWarden;
import io.github.santiagosantofimio.grimoria.block.ManaObeliskBlock;
import io.github.santiagosantofimio.grimoria.spell.Spells;
import io.github.santiagosantofimio.grimoria.spell.Spell;
import io.github.santiagosantofimio.grimoria.item.SpellTomeItem;
import io.github.santiagosantofimio.grimoria.item.WandItem;
import io.github.santiagosantofimio.grimoria.mana.ManaPool;
import io.github.santiagosantofimio.grimoria.mana.ManaStorage;
import io.github.santiagosantofimio.grimoria.menu.AltarMenu;
import io.github.santiagosantofimio.grimoria.spell.SpellbookStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class GrimoriaScenarios {

    private GrimoriaScenarios() {
    }

    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.snapTo(helper.absoluteVec(new Vec3(4.5, 2.0, 1.5)));
        player.setYRot(0.0F);
        player.setXRot(0.0F);
        return player;
    }

    private static ServerPlayer armed(GameTestHelper helper, Item wandItem, String... spells) {
        ServerPlayer player = player(helper);
        ItemStack wand = new ItemStack(wandItem);
        wand.set(ModRegistries.IMBUED_SPELLS.get(), List.of(spells));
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
        helper.assertTrue(zombie.getHealth() < before, "zombie should have been damaged");
        helper.assertTrue(zombie.getRemainingFireTicks() > 0, "zombie should be on fire");
        helper.assertTrue(Math.abs(mana(helper, player) - 88.0) < 0.5, "mana should drop by 12");
        helper.assertTrue(player.getCooldowns().isOnCooldown(new ItemStack(ModRegistries.APPRENTICE_WAND.get())), "wand should be on cooldown");
        helper.succeed();
    }

    public static void castFailsWithoutMana(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 6));
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(ManaPool.DEFAULT_MAX, helper.getLevel().getGameTime());
        float before = zombie.getHealth();
        cast(helper, player);
        helper.assertTrue(zombie.getHealth() == before, "zombie must be untouched without mana");
        helper.assertTrue(!player.getCooldowns().isOnCooldown(new ItemStack(ModRegistries.APPRENTICE_WAND.get())), "no cooldown without a cast");
        helper.succeed();
    }

    public static void castFailsWhenSpellNotLearned(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart");
        SpellbookStorage.get(helper.getLevel()).forget(player, "fire_dart");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 6));
        float before = zombie.getHealth();
        cast(helper, player);
        helper.assertTrue(zombie.getHealth() == before, "unlearned spell must not fire");
        helper.assertTrue(Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "no mana spent");
        helper.succeed();
    }

    public static void emptyWandDoesNothing(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get());
        cast(helper, player);
        helper.assertTrue(Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "no mana spent by an empty wand");
        helper.succeed();
    }

    public static void sneakingCyclesSpell(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart", "remedy");
        ItemStack wand = player.getMainHandItem();
        helper.assertTrue(WandItem.selectedSpell(wand).orElseThrow().id().equals("fire_dart"), "starts on fire dart");
        player.setShiftKeyDown(true);
        cast(helper, player);
        helper.assertTrue(WandItem.selectedSpell(wand).orElseThrow().id().equals("remedy"), "sneak use selects remedy");
        helper.assertTrue(Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "cycling costs no mana");
        helper.succeed();
    }

    public static void remedyHealsAndCharges(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        player.setHealth(6.0F);
        cast(helper, player);
        helper.assertTrue(player.getHealth() > 13.5F && player.getHealth() < 14.5F, "remedy should heal 8");
        helper.assertTrue(Math.abs(mana(helper, player) - 80.0) < 0.5, "remedy costs 20 mana");
        helper.succeed();
    }

    public static void remedyAtFullHealthIsFree(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        cast(helper, player);
        helper.assertTrue(Math.abs(mana(helper, player) - ManaPool.DEFAULT_MAX) < 0.5, "no mana spent at full health");
        helper.assertTrue(!player.getCooldowns().isOnCooldown(new ItemStack(ModRegistries.APPRENTICE_WAND.get())), "no cooldown");
        helper.succeed();
    }

    public static void frostNovaSlowsNearbyMobs(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "frost_nova");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
        cast(helper, player);
        helper.assertTrue(zombie.hasEffect(MobEffects.SLOWNESS), "zombie should be slowed");
        helper.assertTrue(Math.abs(mana(helper, player) - 75.0) < 0.5, "frost nova costs 25 mana");
        helper.succeed();
    }

    public static void gustPushesMobsInFront(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "gust");
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
        cast(helper, player);
        helper.assertTrue(zombie.getDeltaMovement().z > 0.5, "zombie should be pushed away");
        helper.succeed();
    }

    public static void aegisGrantsAbsorption(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "aegis");
        cast(helper, player);
        helper.assertTrue(player.hasEffect(MobEffects.ABSORPTION), "player should have absorption");
        helper.assertTrue(Math.abs(mana(helper, player) - 70.0) < 0.5, "aegis costs 30 mana");
        helper.succeed();
    }

    public static void arcaneLeapMovesPlayerForward(GameTestHelper helper) {
        floor(helper);
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "arcane_leap");
        double before = player.getZ();
        cast(helper, player);
        helper.assertTrue(player.getZ() > before + 3.0, "player should have leapt forward");
        helper.succeed();
    }

    public static void adeptWandIsCheaperThanApprentice(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.ADEPT_WAND.get(), "remedy");
        player.setHealth(6.0F);
        cast(helper, player);
        helper.assertTrue(Math.abs(mana(helper, player) - 83.0) < 0.5, "adept wand reduces remedy cost to 17");
        helper.succeed();
    }

    public static void masteryLevelsUpWithUse(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "remedy");
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        helper.assertTrue(book.level(player, "remedy") == 1, "starts at level 1");
        for (int i = 0; i < 25; i++) {
            book.addUse(player, "remedy");
        }
        helper.assertTrue(book.level(player, "remedy") == 2, "25 uses reach level 2");
        player.setHealth(6.0F);
        cast(helper, player);
        helper.assertTrue(Math.abs(mana(helper, player) - 82.0) < 0.5, "level 2 reduces cost by 10 percent");
        helper.succeed();
    }

    private static ItemStack tome(String spell) {
        ItemStack tome = new ItemStack(ModRegistries.SPELL_TOME.get());
        tome.set(ModRegistries.TOME_SPELL.get(), spell);
        return tome;
    }

    public static void altarStudyConsumesTomeAndLearns(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.TOME_SLOT).set(tome("gust"));
        SpellbookStorage book = SpellbookStorage.get(helper.getLevel());
        helper.assertTrue(!book.isLearned(player, "gust"), "not known before studying");
        menu.clickMenuButton(player, AltarMenu.STUDY_BUTTON);
        helper.assertTrue(book.isLearned(player, "gust"), "studying teaches the spell");
        helper.assertTrue(menu.getSlot(AltarMenu.TOME_SLOT).getItem().isEmpty(), "tome is consumed");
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
        helper.assertTrue(imbued.size() == 2, "apprentice wand holds only 2 spells, got " + imbued.size());
        helper.assertTrue(imbued.contains("fire_dart") && imbued.contains("remedy"), "first two spells imbued");
        helper.succeed();
    }

    public static void altarRefusesUnlearnedSpells(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.WAND_SLOT).set(new ItemStack(ModRegistries.APPRENTICE_WAND.get()));
        menu.clickMenuButton(player, 1);
        helper.assertTrue(WandItem.imbuedSpells(menu.getSlot(AltarMenu.WAND_SLOT).getItem()).isEmpty(), "unlearned spell is not imbued");
        helper.succeed();
    }

    public static void altarStudyImbuesTheWandWaiting(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        AltarMenu menu = new AltarMenu(1, player.getInventory());
        menu.getSlot(AltarMenu.TOME_SLOT).set(tome("aegis"));
        menu.getSlot(AltarMenu.WAND_SLOT).set(new ItemStack(ModRegistries.APPRENTICE_WAND.get()));
        menu.clickMenuButton(player, AltarMenu.STUDY_BUTTON);
        ItemStack wand = menu.getSlot(AltarMenu.WAND_SLOT).getItem();
        helper.assertTrue(WandItem.imbuedSpells(wand).equals(List.of("aegis")), "studied spell goes into the wand");
        helper.succeed();
    }

    public static void cycleKeyChangesHeldWandOnly(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "fire_dart", "remedy");
        helper.assertTrue(WandItem.cycleHeld(player), "held wand cycles");
        helper.assertTrue(WandItem.selectedSpell(player.getMainHandItem()).orElseThrow().id().equals("remedy"), "moved to remedy");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertTrue(!WandItem.cycleHeld(player), "nothing to cycle without a wand");
        helper.succeed();
    }

    public static void everySpellHasATomeRecipe(GameTestHelper helper) {
        for (Spell spell : Spells.ALL) {
            ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, Constants.id("tome_" + spell.id()));
            Optional<RecipeHolder<?>> found = helper.getLevel().getServer().getRecipeManager().byKey(key);
            helper.assertTrue(found.isPresent(), "missing tome recipe for " + spell.id());
            ItemStack result = ((CraftingRecipe) found.orElseThrow().value()).assemble(CraftingInput.EMPTY, helper.getLevel().registryAccess());
            helper.assertTrue(SpellTomeItem.spellId(result).equals(spell.id()), "tome recipe must carry " + spell.id());
        }
        helper.succeed();
    }

    public static void elixirRestoresMana(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(80.0, helper.getLevel().getGameTime());
        ItemStack elixir = new ItemStack(ModContent.MANA_ELIXIR.get());
        elixir.getItem().finishUsingItem(elixir, helper.getLevel(), player);
        helper.assertTrue(Math.abs(mana(helper, player) - 70.0) < 0.5, "elixir restores 50 mana");
        helper.succeed();
    }

    public static void robesRaiseMaximumMana(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModContent.MAGE_HOOD.get()));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ModContent.MAGE_ROBE.get()));
        double max = ManaStorage.get(helper.getLevel()).poolOf(player).max();
        helper.assertTrue(Math.abs(max - 150.0) < 0.5, "two pieces add 50 max mana, got " + max);
        helper.succeed();
    }

    public static void familiarSummonsOnlyOneWisp(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "familiar");
        cast(helper, player);
        player.getCooldowns().removeCooldown(player.getCooldowns().getCooldownGroup(player.getMainHandItem()));
        cast(helper, player);
        List<Wisp> wisps = helper.getLevel().getEntitiesOfClass(Wisp.class, player.getBoundingBox().inflate(8.0), wisp -> wisp.isOwnedBy(player.getUUID()));
        helper.assertTrue(wisps.size() == 1, "one familiar per caster, got " + wisps.size());
        helper.assertTrue(Math.abs(mana(helper, player) - 55.0) < 1.0, "only the first cast is paid");
        wisps.forEach(Wisp::discard);
        helper.succeed();
    }

    public static void chainLightningJumpsBetweenMobs(GameTestHelper helper) {
        ServerPlayer player = armed(helper, ModRegistries.APPRENTICE_WAND.get(), "chain_lightning");
        Zombie first = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 2, 5));
        Zombie second = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(6, 2, 6));
        float before = second.getHealth();
        cast(helper, player);
        helper.assertTrue(first.getHealth() < first.getMaxHealth(), "aimed zombie is struck");
        helper.assertTrue(second.getHealth() < before, "lightning jumps to the neighbour");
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
        helper.assertTrue(summoned && wardens.size() == 1, "seal wakes one warden");
        helper.succeed();
    }

    public static void obeliskRefillsManaOnce(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        BlockPos pos = new BlockPos(4, 2, 3);
        helper.setBlock(pos, ModContent.MANA_OBELISK.get());
        ManaStorage.get(helper.getLevel()).poolOf(player).trySpend(90.0, helper.getLevel().getGameTime());
        helper.useBlock(pos, player);
        helper.assertTrue(Math.abs(mana(helper, player) - 85.0) < 0.5, "obelisk restores 75 mana");
        helper.assertTrue(!helper.getBlockState(pos).getValue(ManaObeliskBlock.CHARGED), "obelisk is spent");
        helper.succeed();
    }

    public static void lootAndRecipeDataIsLoaded(GameTestHelper helper) {
        for (String table : List.of("entities/wisp", "entities/rogue_mage", "entities/grimoire_warden", "chests/ruined_tower", "chests/tome_pool", "blocks/moonbloom_crop")) {
            ResourceKey<LootTable> key = ResourceKey.create(Registries.LOOT_TABLE, Constants.id(table));
            helper.assertTrue(helper.getLevel().getServer().reloadableRegistries().getLootTable(key) != LootTable.EMPTY, "missing loot table " + table);
        }
        long recipes = helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
                .filter(holder -> holder.id().identifier().getNamespace().equals(Constants.MOD_ID)).count();
        helper.assertTrue(recipes == 37, "expected 37 recipes, got " + recipes);
        helper.succeed();
    }
}
