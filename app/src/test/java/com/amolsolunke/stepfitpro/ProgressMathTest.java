package com.amolsolunke.stepfitpro;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class ProgressMathTest {
    @Test public void returnsZeroWhenGoalIsNotConfigured() {
        assertEquals(0, ProgressMath.goalPercent(500L, 0L));
        assertEquals(0, ProgressMath.goalPercent(500L, -1L));
    }

    @Test public void clampsNegativeStepsAndCompletedGoals() {
        assertEquals(0, ProgressMath.goalPercent(-5L, 1000L));
        assertEquals(100, ProgressMath.goalPercent(1000L, 1000L));
        assertEquals(100, ProgressMath.goalPercent(1500L, 1000L));
    }

    @Test public void calculatesPartialProgressWithoutOverflow() {
        assertEquals(50, ProgressMath.goalPercent(500L, 1000L));
        assertEquals(99, ProgressMath.goalPercent(999L, 1000L));
        assertEquals(50, ProgressMath.goalPercent(Integer.MAX_VALUE, 4_294_967_294L));
    }
}
