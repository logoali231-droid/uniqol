package dev.uniqol.core;

public final class MinerNavigationPolicy {
    private static final long BASE_RETRY_DELAY_TICKS = 100L;
    private static final long MAX_RETRY_DELAY_TICKS = 2400L;

    private MinerNavigationPolicy() {
    }

    public static double targetScore(double priority, double distance, int failureAttempts) {
        return priority - Math.max(0.0D, distance) - Math.max(0, failureAttempts) * 8.0D;
    }

    public static long retryDelayTicks(int failureAttempts) {
        if (failureAttempts <= 0) {
            return 0L;
        }
        int exponent = Math.min(failureAttempts - 1, 5);
        return Math.min(MAX_RETRY_DELAY_TICKS, BASE_RETRY_DELAY_TICKS << exponent);
    }
}