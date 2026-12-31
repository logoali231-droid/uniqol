package dev.uniqol.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GuidebookNavigationTest {
    @Test
    void startsAtFirstPageAndWrapsForwardAndBackward() {
        assertEquals(0, GuidebookNavigation.nextPage(-1, false, 4));
        assertEquals(3, GuidebookNavigation.nextPage(-1, true, 4));
        assertEquals(0, GuidebookNavigation.nextPage(3, false, 4));
        assertEquals(3, GuidebookNavigation.nextPage(0, true, 4));
    }

    @Test
    void emptyBooksHaveNoPage() {
        assertEquals(-1, GuidebookNavigation.nextPage(0, false, 0));
    }
}