package com.amolsolunke.stepfitpro;

/** Pure progress calculations shared by the UI and JVM tests. */
final class ProgressMath {
    private ProgressMath() { }

    /** Returns a bounded whole-number percentage; a non-positive goal means no goal. */
    static int goalPercent(int steps, int goal) {
        if (goal <= 0 || steps <= 0) return 0;
        if (steps >= goal) return 100;
        // Widen before multiplying: Integer.MAX_VALUE * 100 overflows an int.
        return (int) (((long) steps * 100L) / goal);
    }
}
