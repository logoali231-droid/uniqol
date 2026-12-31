package dev.uniqol.core;

public final class MinerScanPolicy {
    public static final long SCAN_INTERVAL_TICKS = 200L;

    private MinerScanPolicy() {
    }

    public static boolean shouldStartScan(long currentGameTime, long lastScanStartedAt,
            boolean scanInProgress) {
        return !scanInProgress && currentGameTime - lastScanStartedAt >= SCAN_INTERVAL_TICKS;
    }
}