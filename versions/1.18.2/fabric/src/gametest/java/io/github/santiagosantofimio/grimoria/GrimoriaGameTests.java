package io.github.santiagosantofimio.grimoria;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class GrimoriaGameTests implements FabricGameTest {

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void fireDartDamagesAndIgnitesTarget(GameTestHelper helper) {
        GrimoriaScenarios.fireDartDamagesAndIgnitesTarget(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void castFailsWithoutMana(GameTestHelper helper) {
        GrimoriaScenarios.castFailsWithoutMana(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void castFailsWhenSpellNotLearned(GameTestHelper helper) {
        GrimoriaScenarios.castFailsWhenSpellNotLearned(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void emptyWandDoesNothing(GameTestHelper helper) {
        GrimoriaScenarios.emptyWandDoesNothing(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void sneakingCyclesSpell(GameTestHelper helper) {
        GrimoriaScenarios.sneakingCyclesSpell(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void remedyHealsAndCharges(GameTestHelper helper) {
        GrimoriaScenarios.remedyHealsAndCharges(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void remedyAtFullHealthIsFree(GameTestHelper helper) {
        GrimoriaScenarios.remedyAtFullHealthIsFree(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void frostNovaSlowsNearbyMobs(GameTestHelper helper) {
        GrimoriaScenarios.frostNovaSlowsNearbyMobs(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void gustPushesMobsInFront(GameTestHelper helper) {
        GrimoriaScenarios.gustPushesMobsInFront(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void aegisGrantsAbsorption(GameTestHelper helper) {
        GrimoriaScenarios.aegisGrantsAbsorption(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void arcaneLeapMovesPlayerForward(GameTestHelper helper) {
        GrimoriaScenarios.arcaneLeapMovesPlayerForward(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void adeptWandIsCheaperThanApprentice(GameTestHelper helper) {
        GrimoriaScenarios.adeptWandIsCheaperThanApprentice(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void masteryLevelsUpWithUse(GameTestHelper helper) {
        GrimoriaScenarios.masteryLevelsUpWithUse(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void altarStudyConsumesTomeAndLearns(GameTestHelper helper) {
        GrimoriaScenarios.altarStudyConsumesTomeAndLearns(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void altarImbuesUpToCapacity(GameTestHelper helper) {
        GrimoriaScenarios.altarImbuesUpToCapacity(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void altarRefusesUnlearnedSpells(GameTestHelper helper) {
        GrimoriaScenarios.altarRefusesUnlearnedSpells(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void altarStudyImbuesTheWandWaiting(GameTestHelper helper) {
        GrimoriaScenarios.altarStudyImbuesTheWandWaiting(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void cycleKeyChangesHeldWandOnly(GameTestHelper helper) {
        GrimoriaScenarios.cycleKeyChangesHeldWandOnly(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void everySpellHasATomeRecipe(GameTestHelper helper) {
        GrimoriaScenarios.everySpellHasATomeRecipe(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void elixirRestoresMana(GameTestHelper helper) {
        GrimoriaScenarios.elixirRestoresMana(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void robesRaiseMaximumMana(GameTestHelper helper) {
        GrimoriaScenarios.robesRaiseMaximumMana(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void familiarSummonsOnlyOneWisp(GameTestHelper helper) {
        GrimoriaScenarios.familiarSummonsOnlyOneWisp(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void chainLightningJumpsBetweenMobs(GameTestHelper helper) {
        GrimoriaScenarios.chainLightningJumpsBetweenMobs(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void sealSummonsTheWarden(GameTestHelper helper) {
        GrimoriaScenarios.sealSummonsTheWarden(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void obeliskRefillsManaOnce(GameTestHelper helper) {
        GrimoriaScenarios.obeliskRefillsManaOnce(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void lootAndRecipeDataIsLoaded(GameTestHelper helper) {
        GrimoriaScenarios.lootAndRecipeDataIsLoaded(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void crystalCoreLowersCost(GameTestHelper helper) {
        GrimoriaScenarios.crystalCoreLowersCost(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void altarKeepsTheCoreInTheWand(GameTestHelper helper) {
        GrimoriaScenarios.altarKeepsTheCoreInTheWand(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void shiftClickingTheWandKeepsOneCore(GameTestHelper helper) {
        GrimoriaScenarios.shiftClickingTheWandKeepsOneCore(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void takingTheCoreOutEmptiesTheWand(GameTestHelper helper) {
        GrimoriaScenarios.takingTheCoreOutEmptiesTheWand(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void pedestalHoldsAndReturnsAnItem(GameTestHelper helper) {
        GrimoriaScenarios.pedestalHoldsAndReturnsAnItem(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void unknownOfferingsDoNothing(GameTestHelper helper) {
        GrimoriaScenarios.unknownOfferingsDoNothing(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void weaveRitualUpgradesTheRobe(GameTestHelper helper) {
        GrimoriaScenarios.weaveRitualUpgradesTheRobe(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void ritualWithoutManaKeepsOfferings(GameTestHelper helper) {
        GrimoriaScenarios.ritualWithoutManaKeepsOfferings(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void harvestRitualGrowsCrops(GameTestHelper helper) {
        GrimoriaScenarios.harvestRitualGrowsCrops(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void callingRitualBringsWisps(GameTestHelper helper) {
        GrimoriaScenarios.callingRitualBringsWisps(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void skyRitualTurnsTheWeather(GameTestHelper helper) {
        GrimoriaScenarios.skyRitualTurnsTheWeather(helper);
    }

    @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
    public static void dawnRitualSkipsTheNight(GameTestHelper helper) {
        GrimoriaScenarios.dawnRitualSkipsTheNight(helper);
    }
}
