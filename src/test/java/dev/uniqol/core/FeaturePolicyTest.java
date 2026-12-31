package dev.uniqol.core;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeaturePolicyTest {
    @ParameterizedTest
    @CsvSource({
            "true, true, true, 40, 20, 20, true",
            "true, false, true, 40, 20, 20, false",
            "true, true, false, 40, 20, 20, false",
            "true, true, true, 39, 20, 20, false",
            "true, true, true, 40, 20, 21, false",
            "true, true, true, 40, 20, 0, false"
    })
    void crouchGrowthRequiresCropCooldownAndSneaking(boolean enabled, boolean crouching, boolean growableCrop,
            long gameTick, long lastGrowthTick, int cooldownTicks, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldGrow(enabled, crouching, growableCrop,
                gameTick, lastGrowthTick, cooldownTicks));
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, true, true, true",
            "false, true, true, true, false",
            "true, false, true, true, false",
            "true, true, false, true, false",
            "true, true, true, false, false"
    })
    void harvestingRequiresAnEnabledMatureEditableCrop(boolean enabled, boolean rightClick,
            boolean matureCrop, boolean mayModifyBlock, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldHarvest(enabled, rightClick, matureCrop, mayModifyBlock));
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, true, true, true",
            "false, true, true, true, false",
            "true, false, true, true, false",
            "true, true, false, true, false",
            "true, true, true, false, false"
    })
    void areaHarvestRequiresAutomationEnabledSatchelMatureCropAndPermission(boolean enabled,
            boolean satchelHeld, boolean matureCrop, boolean mayModifyBlock, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldHarvestArea(enabled, satchelHeld, matureCrop, mayModifyBlock));
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, true, true, true, true",
            "false, true, true, true, true, false",
            "true, false, true, true, true, false",
            "true, true, false, true, true, false",
            "true, true, true, false, true, false",
            "true, true, true, true, false, false"
    })
    void treeFellingRequiresCrouchingAnAxeLogsAndBlockPermission(boolean enabled, boolean crouching,
            boolean axeHeld, boolean logBlock, boolean mayModifyBlock, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldFellTree(enabled, crouching, axeHeld, logBlock, mayModifyBlock));
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, true, true, true",
            "false, true, true, true, false",
            "true, false, true, true, false",
            "true, true, false, true, false",
            "true, true, true, false, false"
    })
    void mobDropCollectionRequiresPlayerKillHeldPouchAndDrops(boolean enabled, boolean playerKill,
            boolean pouchHeld, boolean hasDrops, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldCollectMobDrops(enabled, playerKill, pouchHeld, hasDrops));
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, true, true, true",
            "false, true, true, true, false",
            "true, false, true, true, false",
            "true, true, false, true, false",
            "true, true, true, false, false"
    })
    void cookingRequiresEnabledKitRawFoodAndSufficientFuel(boolean enabled, boolean cookKitHeld,
            boolean hasRawFood, boolean enoughFuel, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldCookFood(enabled, cookKitHeld, hasRawFood, enoughFuel));
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, true, true, true",
            "false, true, true, true, false",
            "true, false, true, true, false",
            "true, true, false, true, false",
            "true, true, true, false, false"
    })
    void portableProcessingRequiresInputAndEnoughPowerForTheBatch(boolean enabled, boolean stationHeld,
            boolean hasInput, boolean enoughPower, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldProcessBatch(enabled, stationHeld, hasInput, enoughPower));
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

    @ParameterizedTest
    @CsvSource({
            "true, false, true",
            "false, true, true",
            "true, true, true",
            "false, false, false"
    })
    void batchCanUseEitherCompleteEnergyOrFuelSupply(boolean enoughEnergy, boolean enoughFuel, boolean expected) {
        assertEquals(expected, FeaturePolicy.hasBatchPower(enoughEnergy, enoughFuel));
    }

    @ParameterizedTest
    @CsvSource({
            "false, false, true",
            "true, true, true",
            "true, false, false"
    })
    void seededHarvestRequiresASeedOnlyWhenReservationIsEnabled(boolean reservationEnabled,
            boolean seedAvailable, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldHarvestWithReservedSeed(reservationEnabled, seedAvailable));
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, true, true, true, true",
            "true, false, true, true, true, false",
            "true, true, true, false, true, false",
            "true, true, true, true, false, false"
    })
    void automaticCombatHonorsPlayerInputReachAndAttackCooldown(boolean enabled, boolean attackHeld,
            boolean hasTarget, boolean targetInReach, boolean attackReady, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldAutoAttack(enabled, attackHeld, hasTarget,
                targetInReach, attackReady));
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, true, false, false, true",
            "true, false, true, false, false, false",
            "true, true, false, false, false, false",
            "true, true, true, false, true, false"
    })
    void shieldOnlyRaisesForThreatWhenShieldCanBeUsed(boolean enabled, boolean shieldAvailable,
            boolean incomingThreat, boolean alreadyUsingShield, boolean usingOtherItem, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldRaiseShield(enabled, shieldAvailable, incomingThreat,
                alreadyUsingShield, usingOtherItem));
    }

    @ParameterizedTest
    @CsvSource({
            "true, true, 200, 100, 100, true",
            "true, false, 200, 100, 100, false",
            "true, true, 199, 100, 100, false",
            "true, true, 200, 100, 0, false"
    })
    void starterAutomationRunsOnlyWhenReadyAndWorkExists(boolean enabled, boolean hasWork,
            long gameTick, long lastRunTick, int intervalTicks, boolean expected) {
        assertEquals(expected, FeaturePolicy.shouldRunAutomation(enabled, hasWork,
                gameTick, lastRunTick, intervalTicks));
    }

    @ParameterizedTest
    @CsvSource({
            "199, 0, false, false",
            "200, 0, false, true",
            "400, 200, true, false",
            "400, 200, false, true"
    })
    void minerScanStartsAtMostEveryTenSecondsAndNeverOverlaps(long gameTime,
            long lastScanStartedAt, boolean scanActive, boolean expected) {
        assertEquals(expected, MinerScanPolicy.shouldStartScan(gameTime, lastScanStartedAt, scanActive));
    }

    @Test
    void minerRecoveryWaitsForStationarityAndSpacesOutRetries() {
        NavigationRecoveryManager recovery = new NavigationRecoveryManager();
        assertFalse(recovery.shouldRecover(0, 0, 0, 0));
        for (int tick = 20; tick < 100; tick += 20) {
            assertFalse(recovery.shouldRecover(tick, 0, 0, 0));
        }
        assertTrue(recovery.shouldRecover(100, 0, 0, 0));
        assertEquals(1, recovery.recordRecovery(100));
        assertFalse(recovery.shouldRecover(180, 0, 0, 0));
        assertTrue(recovery.shouldRecover(200, 0, 0, 0));
    }

    @Test
    void minerRecoveryResetsWhenItMakesProgress() {
        NavigationRecoveryManager recovery = new NavigationRecoveryManager();
        for (int tick = 0; tick <= 100; tick += 20) {
            recovery.shouldRecover(tick, 0, 0, 0);
        }
        assertEquals(1, recovery.recordRecovery(100));
        assertFalse(recovery.shouldRecover(120, 1, 0, 0));
        for (int tick = 140; tick <= 200; tick += 20) {
            assertFalse(recovery.shouldRecover(tick, 1, 0, 0));
        }
        assertTrue(recovery.shouldRecover(220, 1, 0, 0));
    }

    @Test
    void minerRecoveryStopsAfterItsBoundedRetries() {
        NavigationRecoveryManager recovery = new NavigationRecoveryManager();
        recovery.shouldRecover(0, 0, 0, 0);
        for (int tick = 20; tick <= 100; tick += 20) {
            recovery.shouldRecover(tick, 0, 0, 0);
        }
        assertEquals(1, recovery.recordRecovery(100));
        assertTrue(recovery.shouldRecover(200, 0, 0, 0));
        assertEquals(2, recovery.recordRecovery(200));
        assertTrue(recovery.shouldRecover(300, 0, 0, 0));
        assertEquals(3, recovery.recordRecovery(300));
        assertFalse(recovery.shouldRecover(400, 0, 0, 0));
    }

    @Test
    void minerTargetsPrioritizeValueAndBackOffExponentially() {
        assertTrue(MinerNavigationPolicy.targetScore(12, 4, 0)
                > MinerNavigationPolicy.targetScore(8, 2, 0));
        assertTrue(MinerNavigationPolicy.targetScore(8, 2, 0)
                > MinerNavigationPolicy.targetScore(8, 2, 1));
        assertEquals(0, MinerNavigationPolicy.retryDelayTicks(0));
        assertEquals(100, MinerNavigationPolicy.retryDelayTicks(1));
        assertEquals(200, MinerNavigationPolicy.retryDelayTicks(2));
        assertEquals(2400, MinerNavigationPolicy.retryDelayTicks(6));
    }
}