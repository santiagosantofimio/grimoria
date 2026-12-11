package io.github.santiagosantofimio.grimoria;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Constants.MOD_ID)
@PrefixGameTestTemplate(false)
public class GrimoriaGameTests {

    @GameTest(template = "empty")
    public static void fireDartDamagesAndIgnitesTarget(GameTestHelper helper) {
        GrimoriaScenarios.fireDartDamagesAndIgnitesTarget(helper);
    }

    @GameTest(template = "empty")
    public static void castFailsWithoutMana(GameTestHelper helper) {
        GrimoriaScenarios.castFailsWithoutMana(helper);
    }

    @GameTest(template = "empty")
    public static void castFailsWhenSpellNotLearned(GameTestHelper helper) {
        GrimoriaScenarios.castFailsWhenSpellNotLearned(helper);
    }

    @GameTest(template = "empty")
    public static void emptyWandDoesNothing(GameTestHelper helper) {
        GrimoriaScenarios.emptyWandDoesNothing(helper);
    }

    @GameTest(template = "empty")
    public static void sneakingCyclesSpell(GameTestHelper helper) {
        GrimoriaScenarios.sneakingCyclesSpell(helper);
    }

    @GameTest(template = "empty")
    public static void remedyHealsAndCharges(GameTestHelper helper) {
        GrimoriaScenarios.remedyHealsAndCharges(helper);
    }

    @GameTest(template = "empty")
    public static void remedyAtFullHealthIsFree(GameTestHelper helper) {
        GrimoriaScenarios.remedyAtFullHealthIsFree(helper);
    }

    @GameTest(template = "empty")
    public static void frostNovaSlowsNearbyMobs(GameTestHelper helper) {
        GrimoriaScenarios.frostNovaSlowsNearbyMobs(helper);
    }

    @GameTest(template = "empty")
    public static void gustPushesMobsInFront(GameTestHelper helper) {
        GrimoriaScenarios.gustPushesMobsInFront(helper);
    }

    @GameTest(template = "empty")
    public static void aegisGrantsAbsorption(GameTestHelper helper) {
        GrimoriaScenarios.aegisGrantsAbsorption(helper);
    }

    @GameTest(template = "empty")
    public static void arcaneLeapMovesPlayerForward(GameTestHelper helper) {
        GrimoriaScenarios.arcaneLeapMovesPlayerForward(helper);
    }

    @GameTest(template = "empty")
    public static void adeptWandIsCheaperThanApprentice(GameTestHelper helper) {
        GrimoriaScenarios.adeptWandIsCheaperThanApprentice(helper);
    }

    @GameTest(template = "empty")
    public static void masteryLevelsUpWithUse(GameTestHelper helper) {
        GrimoriaScenarios.masteryLevelsUpWithUse(helper);
    }

    @GameTest(template = "empty")
    public static void altarStudyConsumesTomeAndLearns(GameTestHelper helper) {
        GrimoriaScenarios.altarStudyConsumesTomeAndLearns(helper);
    }

    @GameTest(template = "empty")
    public static void altarImbuesUpToCapacity(GameTestHelper helper) {
        GrimoriaScenarios.altarImbuesUpToCapacity(helper);
    }

    @GameTest(template = "empty")
    public static void altarRefusesUnlearnedSpells(GameTestHelper helper) {
        GrimoriaScenarios.altarRefusesUnlearnedSpells(helper);
    }

    @GameTest(template = "empty")
    public static void altarStudyImbuesTheWandWaiting(GameTestHelper helper) {
        GrimoriaScenarios.altarStudyImbuesTheWandWaiting(helper);
    }

    @GameTest(template = "empty")
    public static void cycleKeyChangesHeldWandOnly(GameTestHelper helper) {
        GrimoriaScenarios.cycleKeyChangesHeldWandOnly(helper);
    }

    @GameTest(template = "empty")
    public static void everySpellHasATomeRecipe(GameTestHelper helper) {
        GrimoriaScenarios.everySpellHasATomeRecipe(helper);
    }

    @GameTest(template = "empty")
    public static void elixirRestoresMana(GameTestHelper helper) {
        GrimoriaScenarios.elixirRestoresMana(helper);
    }

    @GameTest(template = "empty")
    public static void robesRaiseMaximumMana(GameTestHelper helper) {
        GrimoriaScenarios.robesRaiseMaximumMana(helper);
    }

    @GameTest(template = "empty")
    public static void familiarSummonsOnlyOneWisp(GameTestHelper helper) {
        GrimoriaScenarios.familiarSummonsOnlyOneWisp(helper);
    }

    @GameTest(template = "empty")
    public static void chainLightningJumpsBetweenMobs(GameTestHelper helper) {
        GrimoriaScenarios.chainLightningJumpsBetweenMobs(helper);
    }

    @GameTest(template = "empty")
    public static void sealSummonsTheWarden(GameTestHelper helper) {
        GrimoriaScenarios.sealSummonsTheWarden(helper);
    }

    @GameTest(template = "empty")
    public static void obeliskRefillsManaOnce(GameTestHelper helper) {
        GrimoriaScenarios.obeliskRefillsManaOnce(helper);
    }

    @GameTest(template = "empty")
    public static void lootAndRecipeDataIsLoaded(GameTestHelper helper) {
        GrimoriaScenarios.lootAndRecipeDataIsLoaded(helper);
    }

    @GameTest(template = "empty")
    public static void crystalCoreLowersCost(GameTestHelper helper) {
        GrimoriaScenarios.crystalCoreLowersCost(helper);
    }

    @GameTest(template = "empty")
    public static void altarKeepsTheCoreInTheWand(GameTestHelper helper) {
        GrimoriaScenarios.altarKeepsTheCoreInTheWand(helper);
    }

    @GameTest(template = "empty")
    public static void shiftClickingTheWandKeepsOneCore(GameTestHelper helper) {
        GrimoriaScenarios.shiftClickingTheWandKeepsOneCore(helper);
    }

    @GameTest(template = "empty")
    public static void takingTheCoreOutEmptiesTheWand(GameTestHelper helper) {
        GrimoriaScenarios.takingTheCoreOutEmptiesTheWand(helper);
    }

    @GameTest(template = "empty")
    public static void pedestalHoldsAndReturnsAnItem(GameTestHelper helper) {
        GrimoriaScenarios.pedestalHoldsAndReturnsAnItem(helper);
    }

    @GameTest(template = "empty")
    public static void unknownOfferingsDoNothing(GameTestHelper helper) {
        GrimoriaScenarios.unknownOfferingsDoNothing(helper);
    }

    @GameTest(template = "empty")
    public static void weaveRitualUpgradesTheRobe(GameTestHelper helper) {
        GrimoriaScenarios.weaveRitualUpgradesTheRobe(helper);
    }

    @GameTest(template = "empty")
    public static void ritualWithoutManaKeepsOfferings(GameTestHelper helper) {
        GrimoriaScenarios.ritualWithoutManaKeepsOfferings(helper);
    }

    @GameTest(template = "empty")
    public static void harvestRitualGrowsCrops(GameTestHelper helper) {
        GrimoriaScenarios.harvestRitualGrowsCrops(helper);
    }

    @GameTest(template = "empty")
    public static void callingRitualBringsWisps(GameTestHelper helper) {
        GrimoriaScenarios.callingRitualBringsWisps(helper);
    }

    @GameTest(template = "empty")
    public static void skyRitualTurnsTheWeather(GameTestHelper helper) {
        GrimoriaScenarios.skyRitualTurnsTheWeather(helper);
    }

    @GameTest(template = "empty")
    public static void dawnRitualSkipsTheNight(GameTestHelper helper) {
        GrimoriaScenarios.dawnRitualSkipsTheNight(helper);
    }
}
