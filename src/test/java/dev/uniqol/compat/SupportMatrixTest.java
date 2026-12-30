package dev.uniqol.compat;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupportMatrixTest {
    @Test
    void catalogContainsRequestedFabricForgeAndNeoForgeTargets() {
        assertEquals(8, SupportMatrix.targets().size());
        for (String version : new String[]{"1.20.1", "1.21.1", "26.1"}) {
            assertEquals(version, SupportMatrix.find(Loader.FABRIC, version).minecraftVersion());
            assertEquals(version, SupportMatrix.find(Loader.FORGE, version).minecraftVersion());
        }
        assertEquals("1.21.1", SupportMatrix.find(Loader.NEOFORGE, "1.21.1").minecraftVersion());
        assertEquals("26.1", SupportMatrix.find(Loader.NEOFORGE, "26.1").minecraftVersion());
    }

    @Test
    void everyCatalogTargetHasTemplateMetadata() {
        for (SupportTarget target : SupportMatrix.targets()) {
            assertTrue(Files.isRegularFile(Path.of(target.templatePath(), "template.properties")),
                    target.templatePath());
        }
    }

    @Test
    void onlyLegacy1201TargetsUseForgeApiCompatibility() {
        assertTrue(SupportMatrix.find(Loader.FORGE, "1.20.1").legacyForgeApi());
        assertFalse(SupportMatrix.find(Loader.FORGE, "1.21.1").legacyForgeApi());
        assertFalse(SupportMatrix.find(Loader.FORGE, "26.1").legacyForgeApi());
        assertFalse(SupportMatrix.find(Loader.NEOFORGE, "1.21.1").legacyForgeApi());
        assertFalse(SupportMatrix.find(Loader.NEOFORGE, "26.1").legacyForgeApi());
    }

    @Test
    void unsupportedTargetsFailClearly() {
        assertThrows(IllegalArgumentException.class,
                () -> SupportMatrix.find(Loader.FABRIC, "1.20.4"));
        assertThrows(IllegalArgumentException.class,
                () -> SupportMatrix.find(Loader.FORGE, "1.20.4"));
        assertThrows(IllegalArgumentException.class,
                () -> SupportMatrix.find(Loader.NEOFORGE, "1.20.1"));
    }
}