package dev.uniqol.core;

import java.util.List;
import java.util.function.ToDoubleFunction;

public final class MinerScanPolicy {
    public static final long SCAN_INTERVAL_TICKS = 200L;

    private MinerScanPolicy() {
    }

    public static boolean shouldStartScan(long currentGameTime, long lastScanStartedAt,
            boolean scanInProgress) {
        return !scanInProgress && currentGameTime - lastScanStartedAt >= SCAN_INTERVAL_TICKS;
    }

    public static boolean isWithinWorkingDistance(double x, double y, double z,
            double anchorX, double anchorY, double anchorZ, double maxDistance) {
        if (maxDistance < 0.0D) {
            return false;
        }
        double dx = x - anchorX;
        double dy = y - anchorY;
        double dz = z - anchorZ;
        return dx * dx + dy * dy + dz * dz <= maxDistance * maxDistance;
    }

    public static <T> void retainBestCandidate(List<T> candidates, T candidate,
            ToDoubleFunction<T> score, int maxCandidates) {
        if (maxCandidates <= 0) {
            return;
        }

        double candidateScore = score.applyAsDouble(candidate);
        int insertionIndex = 0;
        while (insertionIndex < candidates.size()
                && score.applyAsDouble(candidates.get(insertionIndex)) >= candidateScore) {
            insertionIndex++;
        }
        if (insertionIndex >= maxCandidates) {
            return;
        }

        candidates.add(insertionIndex, candidate);
        if (candidates.size() > maxCandidates) {
            candidates.remove(candidates.size() - 1);
        }
    }
}