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
}
