package dev.uniqol.core;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeatureConfigTest {
    @Test
    void defaultsEnableRequestedQolFeaturesWithConservativeGrowthSettings() {
        FeatureConfig config = FeatureConfig.defaults();

        assertEquals(EnumSet.allOf(Feature.class), config.enabled());
        assertEquals(2, config.growthRadius());
        assertEquals(20, config.growthCooldownTicks());
    }

    @Test
    void featureSetIsDefensivelyCopied() {
        EnumSet<Feature> enabled = EnumSet.of(Feature.RIGHT_CLICK_HARVEST);
        FeatureConfig config = new FeatureConfig(enabled, 2, 20);
        enabled.add(Feature.AUTO_ATTACK);

        assertTrue(config.isEnabled(Feature.RIGHT_CLICK_HARVEST));
        assertFalse(config.isEnabled(Feature.AUTO_ATTACK));
    }

    @Test
    void growthSettingsAreValidated() {
        assertThrows(IllegalArgumentException.class,
                () -> new FeatureConfig(EnumSet.noneOf(Feature.class), 0, 20));
        assertThrows(IllegalArgumentException.class,
                () -> new FeatureConfig(EnumSet.noneOf(Feature.class), 2, 0));
    }
}