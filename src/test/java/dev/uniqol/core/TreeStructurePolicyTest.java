package dev.uniqol.core;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TreeStructurePolicyTest {
    @Test
    void recognizesGroundedTrunkWithNaturalLeafCanopy() {
        Set<TreeStructurePolicy.Position> logs = verticalLogs(0, 64, 5);
        Set<TreeStructurePolicy.Position> result = TreeStructurePolicy.selectNaturalTreeLogs(
                logs, Set.of(position(0, 64, 0)), fourSidedCanopy(0, 68));

        assertEquals(logs, result);
    }

    @Test
    void rejectsWoodenPillarWithoutCanopy() {
        Set<TreeStructurePolicy.Position> logs = verticalLogs(0, 64, 5);

        assertTrue(TreeStructurePolicy.selectNaturalTreeLogs(
                logs, Set.of(position(0, 64, 0)), Set.of()).isEmpty());
    }

    @Test
    void rejectsGroundedWoodenStructureNearLeavesWithoutItsOwnCanopy() {
        Set<TreeStructurePolicy.Position> logs = verticalLogs(0, 64, 4);
        Set<TreeStructurePolicy.Position> nearbyLeaves = new HashSet<>();
        nearbyLeaves.add(position(2, 67, 0));

        assertTrue(TreeStructurePolicy.selectNaturalTreeLogs(
                logs, Set.of(position(0, 64, 0)), nearbyLeaves).isEmpty());
    }

    @Test
    void excludesConnectedStructureLogsFromRecognizedTree() {
        Set<TreeStructurePolicy.Position> logs = verticalLogs(0, 64, 5);
        logs.add(position(3, 66, 0));
        logs.add(position(3, 67, 0));
        logs.add(position(3, 68, 0));

        Set<TreeStructurePolicy.Position> result = TreeStructurePolicy.selectNaturalTreeLogs(
                logs, Set.of(position(0, 64, 0)), fourSidedCanopy(0, 68));

        assertTrue(result.contains(position(0, 64, 0)));
        assertFalse(result.contains(position(3, 66, 0)));
        assertFalse(result.contains(position(3, 67, 0)));
        assertFalse(result.contains(position(3, 68, 0)));
    }

    @Test
    void rejectsTrunksNotRootedOnNaturalGround() {
        Set<TreeStructurePolicy.Position> logs = verticalLogs(0, 64, 5);

        assertTrue(TreeStructurePolicy.selectNaturalTreeLogs(
                logs, Set.of(), fourSidedCanopy(0, 68)).isEmpty());
    }

    private static Set<TreeStructurePolicy.Position> verticalLogs(int x, int y, int height) {
        Set<TreeStructurePolicy.Position> logs = new HashSet<>();
        for (int offset = 0; offset < height; offset++) {
            logs.add(position(x, y + offset, 0));
        }
        return logs;
    }

    private static Set<TreeStructurePolicy.Position> fourSidedCanopy(int x, int y) {
        return Set.of(position(x - 1, y, -1), position(x + 1, y, -1),
                position(x - 1, y, 1), position(x + 1, y, 1));
    }

    private static TreeStructurePolicy.Position position(int x, int y, int z) {
        return new TreeStructurePolicy.Position(x, y, z);
    }
}