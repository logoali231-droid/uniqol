package dev.uniqol.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class LivestockFeedPolicy {
    private LivestockFeedPolicy() {
    }

    public static List<FeedAssignment> plan(int[] availableCounts, int animalCount, int limit,
            FoodMatcher foodMatcher) {
        Objects.requireNonNull(availableCounts);
        Objects.requireNonNull(foodMatcher);

        int[] remaining = availableCounts.clone();
        int maxAssignments = Math.min(Math.max(0, animalCount), Math.max(0, limit));
        List<FeedAssignment> assignments = new ArrayList<>(maxAssignments);
        for (int animalIndex = 0; animalIndex < animalCount && assignments.size() < maxAssignments; animalIndex++) {
            for (int slot = 0; slot < remaining.length; slot++) {
                if (remaining[slot] > 0 && foodMatcher.accepts(animalIndex, slot)) {
                    remaining[slot]--;
                    assignments.add(new FeedAssignment(animalIndex, slot));
                    break;
                }
            }
        }
        return List.copyOf(assignments);
    }

    @FunctionalInterface
    public interface FoodMatcher {
        boolean accepts(int animalIndex, int inventorySlot);
    }

    public record FeedAssignment(int animalIndex, int inventorySlot) {
    }
}