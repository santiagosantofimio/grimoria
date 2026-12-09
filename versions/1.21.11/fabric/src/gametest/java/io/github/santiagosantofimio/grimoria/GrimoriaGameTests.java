package io.github.santiagosantofimio.grimoria;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

public class GrimoriaGameTests {

    @GameTest
    public void fireDartDamagesAndIgnitesTarget(GameTestHelper helper) {
        GrimoriaScenarios.fireDartDamagesAndIgnitesTarget(helper);
    }

    @GameTest
    public void castFailsWithoutMana(GameTestHelper helper) {
        GrimoriaScenarios.castFailsWithoutMana(helper);
    }

    @GameTest
    public void castFailsWhenSpellNotLearned(GameTestHelper helper) {
        GrimoriaScenarios.castFailsWhenSpellNotLearned(helper);
    }

    @GameTest
    public void emptyWandDoesNothing(GameTestHelper helper) {
        GrimoriaScenarios.emptyWandDoesNothing(helper);
    }

    @GameTest
    public void sneakingCyclesSpell(GameTestHelper helper) {
        GrimoriaScenarios.sneakingCyclesSpell(helper);
    }

    @GameTest
    public void remedyHealsAndCharges(GameTestHelper helper) {
        GrimoriaScenarios.remedyHealsAndCharges(helper);
    }

    @GameTest
    public void remedyAtFullHealthIsFree(GameTestHelper helper) {
        GrimoriaScenarios.remedyAtFullHealthIsFree(helper);
    }

    @GameTest
    public void frostNovaSlowsNearbyMobs(GameTestHelper helper) {
        GrimoriaScenarios.frostNovaSlowsNearbyMobs(helper);
    }

    @GameTest
    public void gustPushesMobsInFront(GameTestHelper helper) {
        GrimoriaScenarios.gustPushesMobsInFront(helper);
    }

    @GameTest
    public void aegisGrantsAbsorption(GameTestHelper helper) {
        GrimoriaScenarios.aegisGrantsAbsorption(helper);
    }

    @GameTest
    public void arcaneLeapMovesPlayerForward(GameTestHelper helper) {
        GrimoriaScenarios.arcaneLeapMovesPlayerForward(helper);
    }

    @GameTest
    public void adeptWandIsCheaperThanApprentice(GameTestHelper helper) {
        GrimoriaScenarios.adeptWandIsCheaperThanApprentice(helper);
    }

    @GameTest
    public void masteryLevelsUpWithUse(GameTestHelper helper) {
        GrimoriaScenarios.masteryLevelsUpWithUse(helper);
    }

    @GameTest
    public void altarStudyConsumesTomeAndLearns(GameTestHelper helper) {
        GrimoriaScenarios.altarStudyConsumesTomeAndLearns(helper);
    }

    @GameTest
    public void altarImbuesUpToCapacity(GameTestHelper helper) {
        GrimoriaScenarios.altarImbuesUpToCapacity(helper);
    }

    @GameTest
    public void altarRefusesUnlearnedSpells(GameTestHelper helper) {
        GrimoriaScenarios.altarRefusesUnlearnedSpells(helper);
    }
}
