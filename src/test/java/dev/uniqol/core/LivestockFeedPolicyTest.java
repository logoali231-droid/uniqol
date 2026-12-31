package dev.uniqol.core;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LivestockFeedPolicyTest {
    @Test
    void skipsAnimalsWithoutMatchingFoodAndFeedsLaterCompatibleAnimals() {
        int[] available = {1, 0};

        List<LivestockFeedPolicy.FeedAssignment> plan = LivestockFeedPolicy.plan(
                available, 2, 4, (animal, slot) -> animal == 1 && slot == 0);

        assertEquals(List.of(new LivestockFeedPolicy.FeedAssignment(1, 0)), plan);
        assertEquals(1, available[0]);
    }

    @Test
    void planRespectsInventoryCountsAndConfiguredLimit() {
        int[] available = {3};

        List<LivestockFeedPolicy.FeedAssignment> plan = LivestockFeedPolicy.plan(
                available, 4, 2, (animal, slot) -> slot == 0);

        assertEquals(List.of(new LivestockFeedPolicy.FeedAssignment(0, 0),
                new LivestockFeedPolicy.FeedAssignment(1, 0)), plan);
        assertEquals(3, available[0]);
    }
}