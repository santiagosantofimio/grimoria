package io.github.santiagosantofimio.grimoria;

import com.mojang.authlib.GameProfile;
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
}
