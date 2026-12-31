package dev.uniqol.core;

public final class GuidebookNavigation {
    private GuidebookNavigation() {
    }

    public static int nextPage(int currentPage, boolean previous, int pageCount) {
        if (pageCount <= 0) {
            return -1;
        }
        if (currentPage < 0 || currentPage >= pageCount) {
            return previous ? pageCount - 1 : 0;
        }
        return previous ? (currentPage + pageCount - 1) % pageCount
                : (currentPage + 1) % pageCount;
    }
}