package dev.uniqol.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeaturePolicyTest {
    @Test
    void crouchGrowthRequiresCropCooldownAndSneaking() {
        assertTrue(FeaturePolicy.shouldGrow(true, true, true, 40, 20, 20));
        assertFalse(FeaturePolicy.shouldGrow(true, false, true, 40, 20, 20));
        assertFalse(FeaturePolicy.shouldGrow(true, true, false, 40, 20, 20));
        assertFalse(FeaturePolicy.shouldGrow(true, true, true, 39, 20, 20));
        assertFalse(FeaturePolicy.shouldGrow(true, true, true, 40, 20, 21));
        assertFalse(FeaturePolicy.shouldGrow(true, true, true, 40, 20, 0));
    }

    @Test
    void harvestingRequiresAnEnabledMatureEditableCrop() {
        assertTrue(FeaturePolicy.shouldHarvest(true, true, true, true));
        assertFalse(FeaturePolicy.shouldHarvest(false, true, true, true));
        assertFalse(FeaturePolicy.shouldHarvest(true, false, true, true));
        assertFalse(FeaturePolicy.shouldHarvest(true, true, false, true));
        assertFalse(FeaturePolicy.shouldHarvest(true, true, true, false));
    }

    @Test
    void areaHarvestRequiresAutomationEnabledSatchelMatureCropAndPermission() {
        assertTrue(FeaturePolicy.shouldHarvestArea(true, true, true, true));
        assertFalse(FeaturePolicy.shouldHarvestArea(false, true, true, true));
        assertFalse(FeaturePolicy.shouldHarvestArea(true, false, true, true));
        assertFalse(FeaturePolicy.shouldHarvestArea(true, true, false, true));
        assertFalse(FeaturePolicy.shouldHarvestArea(true, true, true, false));
    }

    @Test
    void treeFellingRequiresCrouchingAnAxeLogsAndBlockPermission() {
        assertTrue(FeaturePolicy.shouldFellTree(true, true, true, true, true));
        assertFalse(FeaturePolicy.shouldFellTree(false, true, true, true, true));
        assertFalse(FeaturePolicy.shouldFellTree(true, false, true, true, true));
        assertFalse(FeaturePolicy.shouldFellTree(true, true, false, true, true));
        assertFalse(FeaturePolicy.shouldFellTree(true, true, true, false, true));
        assertFalse(FeaturePolicy.shouldFellTree(true, true, true, true, false));
    }

    @Test
    void mobDropCollectionRequiresPlayerKillHeldPouchAndDrops() {
        assertTrue(FeaturePolicy.shouldCollectMobDrops(true, true, true, true));
        assertFalse(FeaturePolicy.shouldCollectMobDrops(false, true, true, true));
        assertFalse(FeaturePolicy.shouldCollectMobDrops(true, false, true, true));
        assertFalse(FeaturePolicy.shouldCollectMobDrops(true, true, false, true));
        assertFalse(FeaturePolicy.shouldCollectMobDrops(true, true, true, false));
    }

    @Test
    void cookingRequiresEnabledKitRawFoodAndSufficientFuel() {
        assertTrue(FeaturePolicy.shouldCookFood(true, true, true, true));
        assertFalse(FeaturePolicy.shouldCookFood(false, true, true, true));
        assertFalse(FeaturePolicy.shouldCookFood(true, false, true, true));
        assertFalse(FeaturePolicy.shouldCookFood(true, true, false, true));
        assertFalse(FeaturePolicy.shouldCookFood(true, true, true, false));
    }

    @Test
    void portableProcessingRequiresInputAndEnoughPowerForTheBatch() {
        assertTrue(FeaturePolicy.shouldProcessBatch(true, true, true, true));
        assertFalse(FeaturePolicy.shouldProcessBatch(false, true, true, true));
        assertFalse(FeaturePolicy.shouldProcessBatch(true, false, true, true));
        assertFalse(FeaturePolicy.shouldProcessBatch(true, true, false, true));
        assertFalse(FeaturePolicy.shouldProcessBatch(true, true, true, false));
    }

    @Test
    void fuelRequirementRoundsUpAndRejectsInvalidBatchSizes() {
        assertEquals(0, FeaturePolicy.fuelUnitsForBatch(0, 8));
        assertEquals(0, FeaturePolicy.fuelUnitsForBatch(1, 0));
        assertEquals(1, FeaturePolicy.fuelUnitsForBatch(1, 8));
        assertEquals(1, FeaturePolicy.fuelUnitsForBatch(8, 8));
        assertEquals(2, FeaturePolicy.fuelUnitsForBatch(9, 8));
    }

    @Test
    void energyRequirementScalesPerItemAndRejectsInvalidBatches() {
        assertEquals(0, FeaturePolicy.energyUnitsForBatch(0, 100));
        assertEquals(0, FeaturePolicy.energyUnitsForBatch(4, 0));
        assertEquals(100, FeaturePolicy.energyUnitsForBatch(1, 100));
        assertEquals(900, FeaturePolicy.energyUnitsForBatch(9, 100));
    }

    @Test
    void automationBatchCountIsBoundedByWorkResourcesAndConfiguredCap() {
        assertEquals(4, FeaturePolicy.boundedBatchCount(10, 4, 8));
        assertEquals(3, FeaturePolicy.boundedBatchCount(3, 10, 8));
        assertEquals(2, FeaturePolicy.boundedBatchCount(10, 10, 2));
        assertEquals(0, FeaturePolicy.boundedBatchCount(-2, 10, 8));
        assertEquals(0, FeaturePolicy.boundedBatchCount(10, -1, 8));
        assertEquals(0, FeaturePolicy.boundedBatchCount(10, 10, -1));
    }

    @Test
    void repairAmountIsQuarterDurabilityAndNeverOverRepairs() {
        assertEquals(0, FeaturePolicy.repairAmount(0, 100));
        assertEquals(0, FeaturePolicy.repairAmount(10, 0));
        assertEquals(1, FeaturePolicy.repairAmount(1, 100));
        assertEquals(25, FeaturePolicy.repairAmount(80, 100));
        assertEquals(10, FeaturePolicy.repairAmount(10, 100));
    }

    @Test
    void batchCanUseEitherCompleteEnergyOrFuelSupply() {
        assertTrue(FeaturePolicy.hasBatchPower(true, false));
        assertTrue(FeaturePolicy.hasBatchPower(false, true));
        assertTrue(FeaturePolicy.hasBatchPower(true, true));
        assertFalse(FeaturePolicy.hasBatchPower(false, false));
    }

    @Test
    void seededHarvestRequiresASeedOnlyWhenReservationIsEnabled() {
        assertTrue(FeaturePolicy.shouldHarvestWithReservedSeed(false, false));
        assertTrue(FeaturePolicy.shouldHarvestWithReservedSeed(true, true));
        assertFalse(FeaturePolicy.shouldHarvestWithReservedSeed(true, false));
    }

    @Test
    void automaticCombatHonorsPlayerInputReachAndAttackCooldown() {
        assertTrue(FeaturePolicy.shouldAutoAttack(true, true, true, true, true));
        assertFalse(FeaturePolicy.shouldAutoAttack(true, false, true, true, true));
        assertFalse(FeaturePolicy.shouldAutoAttack(true, true, true, false, true));
        assertFalse(FeaturePolicy.shouldAutoAttack(true, true, true, true, false));
    }

    @Test
    void shieldOnlyRaisesForThreatWhenShieldCanBeUsed() {
        assertTrue(FeaturePolicy.shouldRaiseShield(true, true, true, false, false));
        assertFalse(FeaturePolicy.shouldRaiseShield(true, false, true, false, false));
        assertFalse(FeaturePolicy.shouldRaiseShield(true, true, false, false, false));
        assertFalse(FeaturePolicy.shouldRaiseShield(true, true, true, false, true));
    }

    @Test
    void starterAutomationRunsOnlyWhenReadyAndWorkExists() {
        assertTrue(FeaturePolicy.shouldRunAutomation(true, true, 200, 100, 100));
        assertFalse(FeaturePolicy.shouldRunAutomation(true, false, 200, 100, 100));
        assertFalse(FeaturePolicy.shouldRunAutomation(true, true, 199, 100, 100));
        assertFalse(FeaturePolicy.shouldRunAutomation(true, true, 200, 100, 0));
    }
}