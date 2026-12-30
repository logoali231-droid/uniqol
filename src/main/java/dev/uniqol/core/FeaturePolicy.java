package dev.uniqol.core;

public final class FeaturePolicy {
    private FeaturePolicy() {
    }

    public static boolean shouldGrow(boolean enabled, boolean crouching, boolean growableCrop,
            long gameTick, long lastGrowthTick, int cooldownTicks) {
        return enabled && crouching && growableCrop
                && cooldownTicks > 0
                && gameTick >= lastGrowthTick
                && gameTick - lastGrowthTick >= cooldownTicks;
    }

    public static boolean shouldHarvest(boolean enabled, boolean rightClick, boolean matureCrop,
            boolean mayModifyBlock) {
        return enabled && rightClick && matureCrop && mayModifyBlock;
    }

    public static boolean shouldHarvestArea(boolean enabled, boolean satchelHeld,
            boolean matureCrop, boolean mayModifyBlock) {
        return enabled && satchelHeld && matureCrop && mayModifyBlock;
    }

    public static boolean shouldFellTree(boolean enabled, boolean crouching, boolean axeHeld,
            boolean logBlock, boolean mayModifyBlock) {
        return enabled && crouching && axeHeld && logBlock && mayModifyBlock;
    }

    public static boolean shouldCollectMobDrops(boolean enabled, boolean playerKill,
            boolean pouchHeld, boolean hasDrops) {
        return enabled && playerKill && pouchHeld && hasDrops;
    }

    public static boolean shouldCookFood(boolean enabled, boolean cookKitHeld,
            boolean hasRawFood, boolean enoughFuel) {
        return enabled && cookKitHeld && hasRawFood && enoughFuel;
    }

    public static boolean shouldProcessBatch(boolean enabled, boolean stationHeld,
            boolean hasInput, boolean enoughPower) {
        return enabled && stationHeld && hasInput && enoughPower;
    }

    public static int fuelUnitsForBatch(int itemCount, int itemsPerFuel) {
        if (itemCount <= 0 || itemsPerFuel <= 0) {
            return 0;
        }
        return 1 + (itemCount - 1) / itemsPerFuel;
    }

    public static int energyUnitsForBatch(int itemCount, int energyPerItem) {
        if (itemCount <= 0 || energyPerItem <= 0) {
            return 0;
        }
        return Math.multiplyExact(itemCount, energyPerItem);
    }

    public static int boundedBatchCount(int eligibleCount, int availableResources, int configuredLimit) {
        return Math.max(0, Math.min(eligibleCount, Math.min(availableResources, configuredLimit)));
    }

    public static int repairAmount(int currentDamage, int maxDamage) {
        if (currentDamage <= 0 || maxDamage <= 0) {
            return 0;
        }
        return Math.min(currentDamage, Math.max(1, maxDamage / 4));
    }

    public static boolean hasBatchPower(boolean enoughEnergy, boolean enoughFuel) {
        return enoughEnergy || enoughFuel;
    }

    public static boolean shouldHarvestWithReservedSeed(boolean reservationEnabled,
            boolean seedAvailable) {
        return !reservationEnabled || seedAvailable;
    }

    public static boolean shouldAutoAttack(boolean enabled, boolean attackHeld, boolean hasTarget,
            boolean targetInReach, boolean attackReady) {
        return enabled && attackHeld && hasTarget && targetInReach && attackReady;
    }

    public static boolean shouldRaiseShield(boolean enabled, boolean shieldAvailable,
            boolean incomingThreat, boolean alreadyUsingShield, boolean usingOtherItem) {
        return enabled && shieldAvailable && incomingThreat && !alreadyUsingShield && !usingOtherItem;
    }

    public static boolean shouldRunAutomation(boolean enabled, boolean hasWork,
            long gameTick, long lastRunTick, int intervalTicks) {
        return enabled && hasWork && intervalTicks > 0
                && gameTick >= lastRunTick
                && gameTick - lastRunTick >= intervalTicks;
    }
}