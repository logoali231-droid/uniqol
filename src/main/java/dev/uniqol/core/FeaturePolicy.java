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