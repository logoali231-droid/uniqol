package dev.uniqol.core;

import java.util.HashSet;
import java.util.Set;

public final class TreeStructurePolicy {
    private static final int MIN_TRUNK_HEIGHT = 3;
    private static final int MAX_TRUNK_HEIGHT = 64;
    private static final int CROWN_RADIUS = 2;
    private static final int MAX_BRANCH_RADIUS = 3;

    private TreeStructurePolicy() {
    }

    public static Set<Position> selectNaturalTreeLogs(Set<Position> connectedLogs,
            Set<Position> groundedLogs, Set<Position> naturalLeaves) {
        Set<Position> selected = new HashSet<>();
        for (Position base : groundedLogs) {
            if (!connectedLogs.contains(base)) {
                continue;
            }

            int height = 0;
            while (height < MAX_TRUNK_HEIGHT
                    && connectedLogs.contains(base.offset(0, height, 0))) {
                height++;
            }
            if (height < MIN_TRUNK_HEIGHT) {
                continue;
            }

            Position top = base.offset(0, height - 1, 0);
            if (!hasCanopy(base, top, naturalLeaves)) {
                continue;
            }

            for (int y = 0; y < height; y++) {
                selected.add(base.offset(0, y, 0));
            }
            for (Position log : connectedLogs) {
                if (log.y() < base.y() + 2 || log.y() > top.y() + 2
                        || Math.abs(log.x() - base.x()) > MAX_BRANCH_RADIUS
                        || Math.abs(log.z() - base.z()) > MAX_BRANCH_RADIUS) {
                    continue;
                }
                if (hasNearbyLeaf(log, naturalLeaves)) {
                    selected.add(log);
                }
            }
        }
        return Set.copyOf(selected);
    }

    private static boolean hasCanopy(Position base, Position top, Set<Position> leaves) {
        boolean northWest = false;
        boolean northEast = false;
        boolean southWest = false;
        boolean southEast = false;
        for (Position leaf : leaves) {
            if (Math.abs(leaf.x() - base.x()) > CROWN_RADIUS
                    || Math.abs(leaf.z() - base.z()) > CROWN_RADIUS
                    || leaf.y() < top.y() - 1 || leaf.y() > top.y() + 3) {
                continue;
            }
            if (leaf.x() <= base.x() && leaf.z() <= base.z()) {
                northWest = true;
            }
            if (leaf.x() >= base.x() && leaf.z() <= base.z()) {
                northEast = true;
            }
            if (leaf.x() <= base.x() && leaf.z() >= base.z()) {
                southWest = true;
            }
            if (leaf.x() >= base.x() && leaf.z() >= base.z()) {
                southEast = true;
            }
        }
        int sectors = (northWest ? 1 : 0) + (northEast ? 1 : 0)
                + (southWest ? 1 : 0) + (southEast ? 1 : 0);
        return sectors >= 3;
    }

    private static boolean hasNearbyLeaf(Position log, Set<Position> leaves) {
        for (Position leaf : leaves) {
            if (Math.abs(leaf.x() - log.x()) <= 1
                    && Math.abs(leaf.y() - log.y()) <= 1
                    && Math.abs(leaf.z() - log.z()) <= 1) {
                return true;
            }
        }
        return false;
    }

    public record Position(int x, int y, int z) {
        public Position offset(int xOffset, int yOffset, int zOffset) {
            return new Position(x + xOffset, y + yOffset, z + zOffset);
        }
    }
}