package dev.uniqol.core;

public final class MinerWorldQueryBudget {
    public static final int QUERIES_PER_TICK = 128;

    private long tick = Long.MIN_VALUE;
    private int remainingQueries;

    public void beginTick(long gameTick) {
        if (tick != gameTick) {
            tick = gameTick;
            remainingQueries = QUERIES_PER_TICK;
        }
    }

    public boolean tryConsume(int queryCost) {
        if (queryCost < 0 || queryCost > remainingQueries) {
            return false;
        }
        remainingQueries -= queryCost;
        return true;
    }

    public int remainingQueries() {
        return remainingQueries;
    }
}