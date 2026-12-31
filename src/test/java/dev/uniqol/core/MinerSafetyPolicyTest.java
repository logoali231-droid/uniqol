package dev.uniqol.core;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinerSafetyPolicyTest {
    @Test
    void retainsTheBestCandidatesFoundAcrossTheWholeScan() {
        List<Integer> candidates = new ArrayList<>();
        for (int score = 0; score < 40; score++) {
            MinerScanPolicy.retainBestCandidate(candidates, score, Integer::doubleValue, 32);
        }

        assertEquals(32, candidates.size());
        assertEquals(39, candidates.get(0));
        assertEquals(8, candidates.get(31));
    }

    @Test
    void deploymentRangeIncludesItsBoundaryAndRejectsPositionsOutsideIt() {
        assertTrue(MinerScanPolicy.isWithinWorkingDistance(3, 0, 0, 0, 0, 0, 3));
        assertTrue(MinerScanPolicy.isWithinWorkingDistance(0, 0, 0, 0, 0, 0, 3));
        assertFalse(MinerScanPolicy.isWithinWorkingDistance(3.01, 0, 0, 0, 0, 0, 3));
        assertFalse(MinerScanPolicy.isWithinWorkingDistance(0, 4, 0, 0, 0, 0, 3));
        assertFalse(MinerScanPolicy.isWithinWorkingDistance(0, 0, 0, 0, 0, 0, -1));
    }

    @Test
    void worldQueryBudgetCannotBeExceededAndResetsOnlyForANewTick() {
        MinerWorldQueryBudget budget = new MinerWorldQueryBudget();
        budget.beginTick(10);

        assertTrue(budget.tryConsume(MinerWorldQueryBudget.QUERIES_PER_TICK));
        assertFalse(budget.tryConsume(1));
        budget.beginTick(10);
        assertFalse(budget.tryConsume(1));
        budget.beginTick(11);
        assertTrue(budget.tryConsume(1));
        assertFalse(budget.tryConsume(-1));
    }
}