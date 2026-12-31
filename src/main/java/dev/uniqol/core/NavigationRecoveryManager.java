package dev.uniqol.core;

public final class NavigationRecoveryManager {
    public static final long SAMPLE_INTERVAL_TICKS = 20L;
    public static final int STATIONARY_SAMPLES_BEFORE_RECOVERY = 5;
    public static final long RECOVERY_INTERVAL_TICKS = 100L;
    public static final int MAX_RECOVERIES_PER_DESTINATION = 3;

    private long lastObservationTick = Long.MIN_VALUE;
    private long lastRecoveryTick = Long.MIN_VALUE;
    private double lastX;
    private double lastY;
    private double lastZ;
    private int stationarySamples;
    private int recoveryAttempts;

    public boolean shouldRecover(long gameTime, double x, double y, double z) {
        if (lastObservationTick == Long.MIN_VALUE) {
            rememberPosition(gameTime, x, y, z);
            return false;
        }

        if (gameTime - lastObservationTick >= SAMPLE_INTERVAL_TICKS) {
            double dx = x - lastX;
            double dy = y - lastY;
            double dz = z - lastZ;
            if (dx * dx + dy * dy + dz * dz > 0.0625D) {
                stationarySamples = 0;
                recoveryAttempts = 0;
                lastRecoveryTick = Long.MIN_VALUE;
            } else {
                stationarySamples++;
            }
            rememberPosition(gameTime, x, y, z);
        }

        return stationarySamples >= STATIONARY_SAMPLES_BEFORE_RECOVERY
                && recoveryAttempts < MAX_RECOVERIES_PER_DESTINATION
                && (lastRecoveryTick == Long.MIN_VALUE
                || gameTime - lastRecoveryTick >= RECOVERY_INTERVAL_TICKS);
    }

    public int recordRecovery(long gameTime) {
        recoveryAttempts++;
        lastRecoveryTick = gameTime;
        return recoveryAttempts;
    }

    public void reset() {
        lastObservationTick = Long.MIN_VALUE;
        lastRecoveryTick = Long.MIN_VALUE;
        stationarySamples = 0;
        recoveryAttempts = 0;
    }

    private void rememberPosition(long gameTime, double x, double y, double z) {
        lastObservationTick = gameTime;
        lastX = x;
        lastY = y;
        lastZ = z;
    }
}