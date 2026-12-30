package dev.uniqol.compat;

import java.util.List;

public final class SupportMatrix {
    private static final List<SupportTarget> TARGETS = List.of(
            new SupportTarget(Loader.FABRIC, "1.20.1", 17, "templates/fabric/1.20.1", false),
            new SupportTarget(Loader.FABRIC, "1.21.1", 21, "templates/fabric/1.21.1", false),
            new SupportTarget(Loader.FABRIC, "26.1", 25, "templates/fabric/26.1", false),
            new SupportTarget(Loader.FORGE, "1.20.1", 17,
                    "templates/forge/1.20.1", true),
            new SupportTarget(Loader.FORGE, "1.21.1", 21,
                    "templates/forge/1.21.1", false),
            new SupportTarget(Loader.FORGE, "26.1", 25,
                    "templates/forge/26.1", false),
            new SupportTarget(Loader.NEOFORGE, "1.21.1", 21,
                    "templates/neoforge/1.21.1", false),
            new SupportTarget(Loader.NEOFORGE, "26.1", 25,
                    "templates/neoforge/26.1", false));

    private SupportMatrix() {
    }

    public static List<SupportTarget> targets() {
        return TARGETS;
    }

    public static SupportTarget find(Loader loader, String minecraftVersion) {
        return TARGETS.stream()
                .filter(target -> target.loader() == loader)
                .filter(target -> target.minecraftVersion().equals(minecraftVersion))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported target: " + loader + " " + minecraftVersion));
    }
}