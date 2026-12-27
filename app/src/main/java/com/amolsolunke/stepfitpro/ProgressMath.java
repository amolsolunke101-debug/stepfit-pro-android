package com.amolsolunke.stepfitpro;

/** Pure progress calculations shared by the UI and JVM tests. */
final class ProgressMath {
    private ProgressMath() { }

    /** Returns a bounded whole-number percentage; a non-positive goal means no goal. */
    static int goalPercent(long steps, long goal) {
        if (goal <= 0L || steps <= 0L) return 0;
        if (steps >= goal) return 100;
        return (int) ((steps * 100L) / goal);
    }
}
