package dev.uniqol.compat;

public record SupportTarget(Loader loader, String minecraftVersion, int javaVersion,
        String templatePath, boolean legacyForgeApi) {
    public SupportTarget {
        if (loader == null || minecraftVersion == null || templatePath == null) {
            throw new IllegalArgumentException("Target fields must not be null");
        }
        if (javaVersion < 17) {
            throw new IllegalArgumentException("Minecraft targets require Java 17 or newer");
        }
    }
}