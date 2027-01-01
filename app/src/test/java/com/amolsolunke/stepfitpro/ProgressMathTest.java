package com.amolsolunke.stepfitpro;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class ProgressMathTest {
    @Test public void returnsZeroWhenGoalIsNotConfigured() {
        assertEquals(0, ProgressMath.goalPercent(500, 0));
        assertEquals(0, ProgressMath.goalPercent(500, -1));
    }

    @Test public void clampsNegativeStepsAndCompletedGoals() {
        assertEquals(0, ProgressMath.goalPercent(-5, 1000));
        assertEquals(100, ProgressMath.goalPercent(1000, 1000));
        assertEquals(100, ProgressMath.goalPercent(1500, 1000));
    }

    @Test public void calculatesPartialProgressWithoutIntegerOverflow() {
        assertEquals(50, ProgressMath.goalPercent(500, 1000));
        assertEquals(99, ProgressMath.goalPercent(999, 1000));
        assertEquals(49, ProgressMath.goalPercent(Integer.MAX_VALUE / 2, Integer.MAX_VALUE));
    }
}
