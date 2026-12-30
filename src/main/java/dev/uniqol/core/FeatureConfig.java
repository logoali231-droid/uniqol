package dev.uniqol.core;

import java.util.EnumSet;
import java.util.Set;

public record FeatureConfig(Set<Feature> enabled, int growthRadius, int growthCooldownTicks) {
    public FeatureConfig {
        enabled = Set.copyOf(enabled);
        if (growthRadius < 1 || growthRadius > 8) {
            throw new IllegalArgumentException("growthRadius must be between 1 and 8");
        }
        if (growthCooldownTicks < 1) {
            throw new IllegalArgumentException("growthCooldownTicks must be positive");
        }
    }

    public static FeatureConfig defaults() {
        return new FeatureConfig(EnumSet.allOf(Feature.class), 2, 20);
    }

    public boolean isEnabled(Feature feature) {
        return enabled.contains(feature);
    }
}